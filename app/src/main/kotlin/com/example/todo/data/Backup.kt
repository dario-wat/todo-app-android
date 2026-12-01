package com.example.todo.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// ---------------------------------------------------------------------------------------------
// JSON format (schemaVersion 1). Used both for the app's own storage file and for export/import.
//
// {
//   "app": "todo", "schemaVersion": 1, "exportedAt": "2026-11-29T12:00:00Z",
//   "lists": [
//     { "id": "...", "name": "Groceries", "color": "#4ADE80", "icon": "cart",
//       "sublists": [
//         { "id": "...", "name": "Supermarket", "hideChecked": true, "checklist": true,
//           "items": [ { "id": "...", "text": "Milk", "checked": false, "createdAt": 0 } ] } ] } ]
// }
//
// Only "name" (lists, sublists) and "text" (items) are required; everything else has a default.
// "checklist": false makes a tab a plain list (no checkboxes).
// ---------------------------------------------------------------------------------------------

@Serializable
data class BackupFile(
  val app: String = APP_ID,
  val schemaVersion: Int = SCHEMA_VERSION,
  val exportedAt: String = "",
  val lists: List<TodoList> = emptyList(),
)

const val APP_ID = "todo"
const val SCHEMA_VERSION = 1

class ImportException(message: String) : Exception(message)

object BackupCodec {
  private val json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  fun encode(data: AppData, exportedAt: String): String =
    json.encodeToString(BackupFile.serializer(), BackupFile(exportedAt = exportedAt, lists = data.lists))

  /** Parses and cleans up a backup. Throws [ImportException] with a readable message. */
  fun decode(text: String): List<TodoList> {
    val file =
      try {
        json.decodeFromString(BackupFile.serializer(), text)
      } catch (e: Exception) {
        throw ImportException("This file isn't a valid todo backup.")
      }
    if (file.app != APP_ID) throw ImportException("This file isn't a todo backup.")
    if (file.schemaVersion > SCHEMA_VERSION) throw ImportException("This backup is from a newer version of the app.")
    return normalize(file.lists)
  }

  /**
   * Makes imported data safe to use: trims names, drops blank items, fixes bad colors,
   * guarantees every list has a tab and that ids are unique.
   */
  fun normalize(lists: List<TodoList>): List<TodoList> {
    val seen = HashSet<String>()
    fun unique(id: String) = if (id.isNotBlank() && seen.add(id)) id else newId().also { seen += it }
    return lists.mapIndexed { i, l ->
      val sublists = l.sublists.map { s ->
        s.copy(
          id = unique(s.id),
          name = s.name.trim().ifEmpty { DEFAULT_SUBLIST_NAME },
          items = s.items
            .filter { it.text.isNotBlank() }
            .map { it.copy(id = unique(it.id), text = it.text.trim()) },
        )
      }.ifEmpty { listOf(Sublist(id = unique(newId()), name = DEFAULT_SUBLIST_NAME)) }
      l.copy(
        id = unique(l.id),
        name = l.name.trim().ifEmpty { "List ${i + 1}" },
        color = l.color.takeIf { isHexColor(it) }?.uppercase() ?: ListColors.first().hex,
        sublists = sublists,
      )
    }
  }

  private fun isHexColor(s: String) = s.length == 7 && s[0] == '#' && s.drop(1).all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
}

/** What an import would do, shown to the user before applying it. */
data class ImportPlan(val incoming: List<TodoList>, val replacing: Int) {
  val adding get() = incoming.size - replacing
  val items get() = incoming.sumOf { it.total }
}

fun planImport(current: AppData, incoming: List<TodoList>): ImportPlan {
  val ids = current.lists.mapTo(HashSet()) { it.id }
  return ImportPlan(incoming, incoming.count { it.id in ids })
}

/** Merge: lists with a matching id are replaced in place, new lists are appended. */
fun mergeLists(current: List<TodoList>, incoming: List<TodoList>): List<TodoList> {
  val byId = incoming.associateBy { it.id }
  val existingIds = current.mapTo(HashSet()) { it.id }
  return current.map { byId[it.id] ?: it } + incoming.filter { it.id !in existingIds }
}

/** First-launch content, so the app doesn't open on an empty screen. */
fun seedLists(now: Long): List<TodoList> = listOf(
  TodoList(
    name = "Personal",
    color = "#9B87FF",
    icon = "star",
    sublists = listOf(
      Sublist(
        name = "Today",
        items = listOf(
          TodoItem(text = "Swipe an item to delete it", createdAt = now),
          TodoItem(text = "Long-press an item to edit it", createdAt = now + 1),
          TodoItem(text = "Tap the circle to check things off", checked = true, createdAt = now + 2),
        ),
      ),
      Sublist(name = "Someday", items = listOf(TodoItem(text = "Learn to make sourdough", createdAt = now + 3))),
    ),
  ),
  TodoList(
    name = "Groceries",
    color = "#4ADE80",
    icon = "cart",
    sublists = listOf(
      Sublist(
        name = "Supermarket",
        hideChecked = true,
        items = listOf("Oat milk", "Avocados", "Coffee beans").mapIndexed { i, t -> TodoItem(text = t, createdAt = now + 10 + i) },
      ),
      Sublist(name = "Pharmacy", hideChecked = true),
    ),
  ),
  TodoList(
    name = "Work",
    color = "#4FB3FF",
    icon = "work",
    sublists = listOf(Sublist(name = "This week"), Sublist(name = "Ideas")),
  ),
)
