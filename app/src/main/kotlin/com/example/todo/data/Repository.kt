package com.example.todo.data

import android.content.Context
import android.net.Uri
import androidx.core.util.AtomicFile
import java.io.File
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Single source of truth. The dataset is tiny, so it lives in memory as an immutable [AppData]
 * snapshot; every mutation updates the snapshot immediately and the whole tree is then written to
 * one JSON file (atomically) on a serial background dispatcher.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class Repository(private val context: Context) {
  private val file = AtomicFile(File(context.filesDir, "todo.json"))
  private val io = Dispatchers.IO.limitedParallelism(1)
  private val scope = CoroutineScope(SupervisorJob() + io)

  private val _data = MutableStateFlow<AppData?>(null)
  /** Null until the first load completes. */
  val data: StateFlow<AppData?> = _data.asStateFlow()

  init {
    scope.launch {
      val loaded = runCatching { AppData(BackupCodec.decode(String(file.readFully(), Charsets.UTF_8))) }.getOrNull()
      if (loaded == null && !file.baseFile.exists()) {
        _data.value = AppData(seedLists(System.currentTimeMillis()))
        save()
      } else {
        _data.value = loaded ?: AppData.EMPTY
      }
    }
  }

  private val current get() = _data.value ?: AppData.EMPTY

  private fun publish(lists: List<TodoList>) {
    _data.value = AppData(lists)
    scope.launch { save() }
  }

  /** Writes the latest snapshot (runs on the serial dispatcher, so writes never interleave). */
  private fun save() {
    val text = BackupCodec.encode(current, Instant.now().toString())
    val out = file.startWrite()
    try {
      out.write(text.toByteArray())
      file.finishWrite(out)
    } catch (e: Exception) {
      file.failWrite(out)
    }
  }

  private fun updateList(listId: String, f: (TodoList) -> TodoList) =
    publish(current.lists.map { if (it.id == listId) f(it) else it })

  private fun updateSub(listId: String, subId: String, f: (Sublist) -> Sublist) =
    updateList(listId) { l -> l.copy(sublists = l.sublists.map { if (it.id == subId) f(it) else it }) }

  private fun updateItems(listId: String, subId: String, f: (List<TodoItem>) -> List<TodoItem>) =
    updateSub(listId, subId) { it.copy(items = f(it.items)) }

  // ---- lists -------------------------------------------------------------------------------

  fun addList(name: String, color: String, icon: String): TodoList {
    val list = TodoList(name = name.trim(), color = color, icon = icon, sublists = listOf(Sublist(name = DEFAULT_SUBLIST_NAME)))
    publish(current.lists + list)
    return list
  }

  fun editList(listId: String, name: String, color: String, icon: String) =
    updateList(listId) { it.copy(name = name.trim(), color = color, icon = icon) }

  fun deleteList(listId: String) = publish(current.lists.filterNot { it.id == listId })

  fun moveList(from: Int, to: Int) {
    val l = current.lists.toMutableList()
    if (from !in l.indices || to !in l.indices) return
    l.add(to, l.removeAt(from))
    publish(l)
  }

  // ---- sublists (tabs) ---------------------------------------------------------------------

  fun addSublist(listId: String, name: String): Sublist {
    val sub = Sublist(name = name.trim())
    updateList(listId) { it.copy(sublists = it.sublists + sub) }
    return sub
  }

  fun editSublist(listId: String, subId: String, name: String, hideChecked: Boolean, checklist: Boolean) =
    updateSub(listId, subId) { it.copy(name = name.trim(), hideChecked = hideChecked, checklist = checklist) }

  /** The last remaining tab can't be deleted. */
  fun deleteSublist(listId: String, subId: String) =
    updateList(listId) { l -> if (l.sublists.size <= 1) l else l.copy(sublists = l.sublists.filterNot { it.id == subId }) }

  fun clearChecked(listId: String, subId: String) = updateItems(listId, subId) { items -> items.filterNot { it.checked } }

  // ---- items -------------------------------------------------------------------------------

  fun addItem(listId: String, subId: String, text: String) {
    val t = text.trim()
    if (t.isEmpty()) return
    updateItems(listId, subId) { it + TodoItem(text = t, createdAt = System.currentTimeMillis()) }
  }

  fun toggleItem(listId: String, subId: String, itemId: String) =
    updateItems(listId, subId) { items -> items.map { if (it.id == itemId) it.copy(checked = !it.checked) else it } }

  fun editItem(listId: String, subId: String, itemId: String, text: String) {
    val t = text.trim()
    if (t.isEmpty()) return
    updateItems(listId, subId) { items -> items.map { if (it.id == itemId) it.copy(text = t) else it } }
  }

  /** Returns what was removed (and where) so the UI can offer undo. */
  fun deleteItem(listId: String, subId: String, itemId: String): Pair<TodoItem, Int>? {
    val items = current.list(listId)?.sublists?.firstOrNull { it.id == subId }?.items ?: return null
    val index = items.indexOfFirst { it.id == itemId }
    if (index < 0) return null
    val removed = items[index]
    updateItems(listId, subId) { it.filterNot { i -> i.id == itemId } }
    return removed to index
  }

  /**
   * Puts a deleted item back. It gets a fresh id: the UI keeps per-row state (like the swipe
   * position) keyed by id, and reusing the old id would bring the row back already "swiped away".
   */
  fun restoreItem(listId: String, subId: String, item: TodoItem, index: Int) =
    updateItems(listId, subId) { items -> items.toMutableList().apply { add(index.coerceIn(0, size), item.copy(id = newId())) } }

  // ---- UI memory ---------------------------------------------------------------------------

  private val prefs = context.getSharedPreferences("ui", Context.MODE_PRIVATE)

  /** The tab that was open last time this list was viewed. */
  fun lastTab(listId: String): String? = prefs.getString("tab:$listId", null)

  fun setLastTab(listId: String, subId: String) = prefs.edit().putString("tab:$listId", subId).apply()

  // ---- import / export ---------------------------------------------------------------------

  suspend fun exportTo(uri: Uri) =
    withContext(io) {
      val text = BackupCodec.encode(current, Instant.now().toString())
      context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(text.toByteArray()) }
    }

  suspend fun prepareImport(uri: Uri): ImportPlan =
    withContext(io) {
      val bytes =
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
          ?: throw ImportException("Couldn't open that file.")
      planImport(current, BackupCodec.decode(String(bytes, Charsets.UTF_8)))
    }

  fun applyImport(plan: ImportPlan, replaceAll: Boolean) =
    publish(if (replaceAll) plan.incoming else mergeLists(current.lists, plan.incoming))
}
