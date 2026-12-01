package com.example.todo.ui.list

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todo.data.Repository
import com.example.todo.data.Sublist
import com.example.todo.data.TodoItem
import com.example.todo.data.TodoList
import com.example.todo.ui.components.AppIcons
import com.example.todo.ui.components.GlowBackground
import com.example.todo.ui.components.IconBadge
import com.example.todo.ui.components.ListIcons
import com.example.todo.ui.components.linkify
import com.example.todo.ui.components.ProgressLine
import com.example.todo.ui.components.RoundCheck
import com.example.todo.ui.components.SectionLabel
import com.example.todo.ui.components.scrollIndicator
import com.example.todo.ui.dialogs.ConfirmDialog
import com.example.todo.ui.dialogs.TextInputDialog
import com.example.todo.ui.edit.ListEditorSheet
import com.example.todo.ui.edit.SublistSheet
import com.example.todo.ui.theme.OnListColor
import com.example.todo.ui.theme.Palette
import com.example.todo.ui.theme.parseColor
import kotlinx.coroutines.launch

@Composable
fun ListScreen(list: TodoList, repo: Repository, onBack: () -> Unit, onDeleted: () -> Unit) {
  val accent by animateColorAsState(parseColor(list.color), label = "accent")
  val subs = list.sublists
  val initial = remember(list.id) { subs.indexOfFirst { it.id == repo.lastTab(list.id) }.coerceAtLeast(0) }
  val pager = rememberPagerState(initialPage = initial) { subs.size }
  val scope = rememberCoroutineScope()
  val snackbar = remember { SnackbarHostState() }

  var editList by rememberSaveable { mutableStateOf(false) }
  var confirmDelete by rememberSaveable { mutableStateOf(false) }
  var newTab by rememberSaveable { mutableStateOf(false) }
  var tabSettings by rememberSaveable { mutableStateOf<String?>(null) }
  var editingItem by rememberSaveable { mutableStateOf<String?>(null) }
  var selectTab by remember { mutableStateOf<String?>(null) }

  val page = pager.currentPage.coerceIn(0, subs.lastIndex)
  val current = subs[page]
  LaunchedEffect(current.id) { repo.setLastTab(list.id, current.id) }
  // Jump to a tab that was just created, once it exists in the pager.
  LaunchedEffect(selectTab, subs.size) {
    val i = subs.indexOfFirst { it.id == selectTab }
    if (i >= 0) {
      pager.animateScrollToPage(i)
      selectTab = null
    }
  }

  fun delete(sub: Sublist, item: TodoItem) {
    val (removed, index) = repo.deleteItem(list.id, sub.id, item.id) ?: return
    scope.launch {
      snackbar.currentSnackbarData?.dismiss()
      val r = snackbar.showSnackbar("“${removed.text}” deleted", "Undo", duration = SnackbarDuration.Long)
      if (r == SnackbarResult.ActionPerformed) repo.restoreItem(list.id, sub.id, removed, index)
    }
  }

  GlowBackground(accent) {
    Column(Modifier.fillMaxSize()) {
      TopBar(
        list, accent, onBack,
        onEdit = { editList = true },
        onNewTab = { newTab = true },
        onDelete = { confirmDelete = true },
      )
      TabsRow(
        subs, page, accent,
        onSelect = { scope.launch { pager.animateScrollToPage(it) } },
        onSettings = { tabSettings = it },
        onAdd = { newTab = true },
      )
      HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth(), key = { subs.getOrNull(it)?.id ?: it }, beyondViewportPageCount = 1) { i ->
        val sub = subs.getOrNull(i) ?: return@HorizontalPager
        SublistPage(
          sub, accent,
          onToggle = { repo.toggleItem(list.id, sub.id, it.id) },
          onEdit = { editingItem = it.id },
          onDelete = { delete(sub, it) },
          onSettings = { tabSettings = sub.id },
          onClearChecked = { repo.clearChecked(list.id, sub.id) },
        )
      }
      InputBar(current.name, accent) { repo.addItem(list.id, current.id, it) }
    }

    SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding().padding(bottom = 76.dp)) {
      Snackbar(it, containerColor = Palette.SurfaceHigher, contentColor = Palette.TextPrimary, actionColor = accent, shape = RoundedCornerShape(16.dp))
    }
  }

  // ---- sheets & dialogs ----

  if (editList) {
    ListEditorSheet(
      existing = list,
      onDismiss = { editList = false },
      onSave = { n, c, i ->
        repo.editList(list.id, n, c, i)
        editList = false
      },
      onDelete = {
        editList = false
        onDeleted()
      },
    )
  }
  if (confirmDelete) {
    ConfirmDialog(
      "Delete “${list.name}”?",
      "This removes the list, its ${subs.size} tab(s) and ${list.total} item(s). This can't be undone.",
      "Delete",
      onDismiss = { confirmDelete = false },
      onConfirm = {
        confirmDelete = false
        onDeleted()
      },
      destructive = true,
    )
  }
  if (newTab) {
    TextInputDialog(
      "New tab", "", "Add", accent,
      placeholder = "e.g. This week",
      onDismiss = { newTab = false },
      onConfirm = {
        selectTab = repo.addSublist(list.id, it).id
        newTab = false
      },
    )
  }
  tabSettings?.let { id ->
    val sub = subs.firstOrNull { it.id == id }
    if (sub == null) {
      tabSettings = null
    } else {
      SublistSheet(
        sub, accent, canDelete = subs.size > 1,
        onDismiss = { tabSettings = null },
        onSave = { n, hide, checklist ->
          repo.editSublist(list.id, sub.id, n, hide, checklist)
          tabSettings = null
        },
        onDelete = {
          repo.deleteSublist(list.id, sub.id)
          tabSettings = null
        },
      )
    }
  }
  editingItem?.let { id ->
    val sub = subs.firstOrNull { s -> s.items.any { it.id == id } }
    val item = sub?.items?.firstOrNull { it.id == id }
    if (sub == null || item == null) {
      editingItem = null
    } else {
      TextInputDialog(
        "Edit item", item.text, "Save", accent,
        onDismiss = { editingItem = null },
        onConfirm = {
          repo.editItem(list.id, sub.id, id, it)
          editingItem = null
        },
        extraAction = {
          TextButton(onClick = {
            editingItem = null
            delete(sub, item)
          }) { Text("Delete", color = Palette.Danger) }
        },
      )
    }
  }
}

@Composable
private fun TopBar(list: TodoList, color: Color, onBack: () -> Unit, onEdit: () -> Unit, onNewTab: () -> Unit, onDelete: () -> Unit) {
  var menu by remember { mutableStateOf(false) }
  Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 4.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    IconButton(onClick = onBack) { Icon(MaterialIcons.AutoMirrored.Filled.ArrowBack, "Back", tint = Palette.TextPrimary) }
    IconBadge(ListIcons.get(list.icon), color, size = 42.dp, modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onEdit))
    Spacer(Modifier.width(12.dp))
    Text(
      list.name,
      style = MaterialTheme.typography.headlineSmall,
      color = Palette.TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Box {
      IconButton(onClick = { menu = true }) { Icon(MaterialIcons.Filled.MoreVert, "More", tint = Palette.TextSecondary) }
      DropdownMenu(menu, onDismissRequest = { menu = false }, containerColor = Palette.SurfaceHigher, shape = RoundedCornerShape(16.dp)) {
        MenuItem("Edit list", MaterialIcons.Filled.Edit, Palette.TextPrimary) { menu = false; onEdit() }
        MenuItem("New tab", MaterialIcons.Filled.Add, Palette.TextPrimary) { menu = false; onNewTab() }
        MenuItem("Delete list", MaterialIcons.Filled.Delete, Palette.Danger) { menu = false; onDelete() }
      }
    }
  }
}

@Composable
private fun MenuItem(text: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
  DropdownMenuItem(
    text = { Text(text, color = color) },
    leadingIcon = { Icon(icon, null, tint = color) },
    onClick = onClick,
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TabsRow(subs: List<Sublist>, selected: Int, color: Color, onSelect: (Int) -> Unit, onSettings: (String) -> Unit, onAdd: () -> Unit) {
  val state = rememberLazyListState()
  LaunchedEffect(selected) {
    val visible = state.layoutInfo.visibleItemsInfo.map { it.index }
    if (selected !in visible.drop(1).dropLast(1)) state.animateScrollToItem((selected - 1).coerceAtLeast(0))
  }
  val haptic = LocalHapticFeedback.current
  LazyRow(
    state = state,
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    itemsIndexed(subs, key = { _, s -> s.id }) { i, s ->
      val isSelected = i == selected
      val bg by animateColorAsState(if (isSelected) color else Color.White.copy(alpha = 0.06f), label = "tabBg")
      val fg by animateColorAsState(if (isSelected) OnListColor else Palette.TextSecondary, label = "tabFg")
      Row(
        Modifier
          .animateItem()
          .height(40.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(bg)
          .combinedClickable(
            onClick = { if (isSelected) onSettings(s.id) else onSelect(i) },
            onLongClick = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              onSettings(s.id)
            },
            onClickLabel = if (isSelected) "Tab settings" else "Open tab",
          )
          .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(s.name, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
        if (s.remaining > 0) {
          Spacer(Modifier.width(8.dp))
          Box(
            Modifier.clip(CircleShape).background(if (isSelected) OnListColor.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.08f)).padding(horizontal = 7.dp, vertical = 1.dp),
          ) {
            Text("${s.remaining}", style = MaterialTheme.typography.labelMedium, color = fg)
          }
        }
      }
    }
    item(key = "add") {
      Box(
        Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(14.dp))
          .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
          .clickable(onClick = onAdd, onClickLabel = "New tab"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(MaterialIcons.Filled.Add, "New tab", tint = Palette.TextSecondary, modifier = Modifier.size(20.dp))
      }
    }
  }
}

@Composable
private fun SublistPage(
  sub: Sublist,
  color: Color,
  onToggle: (TodoItem) -> Unit,
  onEdit: (TodoItem) -> Unit,
  onDelete: (TodoItem) -> Unit,
  onSettings: () -> Unit,
  onClearChecked: () -> Unit,
) {
  val open = sub.items.filter { !it.checked }
  val done = sub.items.filter { it.checked }
  val state = rememberLazyListState()
  // Keep a newly added item in view.
  var lastCount by remember(sub.id) { mutableIntStateOf(sub.items.size) }
  LaunchedEffect(sub.items.size) {
    if (sub.items.size > lastCount) state.animateScrollToItem(if (sub.checklist) open.size else sub.items.size)
    lastCount = sub.items.size
  }

  LazyColumn(
    state = state,
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
    modifier = Modifier.fillMaxSize().scrollIndicator(state, color),
  ) {
    item(key = "header") { PageHeader(sub, color, onSettings) }
    if (sub.items.isEmpty()) item(key = "empty") { EmptyPage(sub, color, Modifier.animateItem()) }
    if (!sub.checklist) {
      // Plain list: every item, in order, no checkboxes.
      items(sub.items, key = { it.id }) { item ->
        ItemRow(item, color, { onToggle(item) }, { onEdit(item) }, { onDelete(item) }, Modifier.animateItem(), checklist = false)
      }
      return@LazyColumn
    }
    items(open, key = { it.id }) { item ->
      ItemRow(item, color, { onToggle(item) }, { onEdit(item) }, { onDelete(item) }, Modifier.animateItem())
    }
    if (open.isEmpty() && done.isNotEmpty()) item(key = "alldone") { AllDone(color, Modifier.animateItem()) }
    if (done.isNotEmpty()) {
      if (sub.hideChecked) {
        item(key = "hidden") { HiddenFooter(done.size, onClearChecked, Modifier.animateItem()) }
      } else {
        item(key = "done-header") {
          Row(Modifier.animateItem().fillMaxWidth().padding(top = 12.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Completed · ${done.size}", Modifier.weight(1f))
            TextButton(onClick = onClearChecked) { Text("Clear", color = Palette.TextSecondary, style = MaterialTheme.typography.labelLarge) }
          }
        }
        items(done, key = { it.id }) { item ->
          ItemRow(item, color, { onToggle(item) }, { onEdit(item) }, { onDelete(item) }, Modifier.animateItem())
        }
      }
    }
  }
}

@Composable
private fun PageHeader(sub: Sublist, color: Color, onSettings: () -> Unit) {
  val total = sub.items.size
  Column(Modifier.padding(start = 4.dp, bottom = 6.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        when {
          total == 0 -> "No items"
          !sub.checklist -> if (total == 1) "1 item" else "$total items"
          else -> "${sub.done} of $total done"
        },
        style = MaterialTheme.typography.labelMedium,
        color = Palette.TextSecondary,
      )
      if (sub.checklist && sub.hideChecked) {
        Spacer(Modifier.width(8.dp))
        Text(
          "Hiding checked",
          style = MaterialTheme.typography.labelSmall,
          color = color,
          modifier = Modifier.clip(CircleShape).background(color.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
      Spacer(Modifier.weight(1f))
      IconButton(onClick = onSettings, modifier = Modifier.size(36.dp)) {
        Icon(AppIcons.Tune, "Tab settings", tint = Palette.TextTertiary, modifier = Modifier.size(20.dp))
      }
    }
    if (sub.checklist) ProgressLine(if (total == 0) 0f else sub.done.toFloat() / total, color, modifier = Modifier.padding(end = 4.dp))
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ItemRow(
  item: TodoItem,
  color: Color,
  onToggle: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
  checklist: Boolean = true,
) {
  val dismiss = rememberSwipeToDismissBoxState()
  val haptic = LocalHapticFeedback.current
  val shape = RoundedCornerShape(14.dp)
  SwipeToDismissBox(
    state = dismiss,
    modifier = modifier,
    enableDismissFromStartToEnd = false,
    onDismiss = { if (it == SwipeToDismissBoxValue.EndToStart) onDelete() },
    backgroundContent = {
      if (dismiss.dismissDirection == SwipeToDismissBoxValue.Settled) return@SwipeToDismissBox
      val active = dismiss.targetValue == SwipeToDismissBoxValue.EndToStart
      val bg by animateColorAsState(if (active) Palette.Danger else Palette.Danger.copy(alpha = 0.25f), label = "swipeBg")
      Box(Modifier.fillMaxSize().clip(shape).background(bg).padding(end = 22.dp), contentAlignment = Alignment.CenterEnd) {
        Icon(MaterialIcons.Filled.Delete, "Delete", tint = if (active) OnListColor else Palette.Danger)
      }
    },
  ) {
    val checked = checklist && item.checked
    val textColor by animateColorAsState(if (checked) Palette.TextTertiary else Palette.TextPrimary, label = "text")
    val text = remember(item.text, color) { linkify(item.text, color) }
    Row(
      Modifier
        .fillMaxWidth()
        .heightIn(min = 44.dp)
        .clip(shape)
        .background(Palette.Surface)
        .border(1.dp, if (checked) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.06f), shape)
        .combinedClickable(
          // In a plain list there's nothing to toggle, so a tap edits.
          onClick = if (checklist) onToggle else onEdit,
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onEdit()
          },
          onLongClickLabel = "Edit",
        )
        .padding(start = 2.dp, end = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (checklist) {
        RoundCheck(item.checked, color, onToggle, size = 21.dp)
        Spacer(Modifier.width(2.dp))
      } else {
        Box(Modifier.padding(start = 16.dp, end = 14.dp).size(7.dp).clip(CircleShape).background(color.copy(alpha = 0.85f)))
      }
      Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = textColor,
        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
        modifier = Modifier.weight(1f).padding(vertical = 9.dp),
      )
    }
  }
}

@Composable
private fun EmptyPage(sub: Sublist, color: Color, modifier: Modifier = Modifier) {
  Column(modifier.fillMaxWidth().padding(top = 72.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Box(Modifier.size(84.dp).clip(CircleShape).background(color.copy(alpha = 0.10f)), contentAlignment = Alignment.Center) {
      Box(Modifier.size(56.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Icon(MaterialIcons.Filled.Add, null, tint = color, modifier = Modifier.size(28.dp))
      }
    }
    Spacer(Modifier.height(20.dp))
    Text("“${sub.name}” is empty", style = MaterialTheme.typography.titleLarge, color = Palette.TextPrimary, textAlign = TextAlign.Center)
    Spacer(Modifier.height(6.dp))
    Text("Add your first item below.", style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
  }
}

@Composable
private fun AllDone(color: Color, modifier: Modifier = Modifier) {
  Column(modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Box(Modifier.size(64.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
      Icon(MaterialIcons.Filled.Done, null, tint = OnListColor, modifier = Modifier.size(32.dp))
    }
    Spacer(Modifier.height(16.dp))
    Text("All done!", style = MaterialTheme.typography.titleLarge, color = Palette.TextPrimary)
    Spacer(Modifier.height(4.dp))
    Text("Nothing left on this tab.", style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
  }
}

@Composable
private fun HiddenFooter(count: Int, onClear: () -> Unit, modifier: Modifier = Modifier) {
  Row(modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
    Text(
      if (count == 1) "1 checked item hidden" else "$count checked items hidden",
      style = MaterialTheme.typography.bodySmall,
      color = Palette.TextTertiary,
    )
    TextButton(onClick = onClear) { Text("Clear", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary) }
  }
}

/** Pill-shaped input pinned above the keyboard. Enter adds the item and keeps the keyboard open. */
@Composable
private fun InputBar(sublistName: String, color: Color, onAdd: (String) -> Unit) {
  var text by rememberSaveable { mutableStateOf("") }
  val focus = remember { FocusRequester() }
  val submit = {
    if (text.isNotBlank()) {
      onAdd(text)
      text = ""
    }
  }
  Box(
    Modifier
      .fillMaxWidth()
      .background(Brush.verticalGradient(listOf(Color.Transparent, Palette.Background.copy(alpha = 0.9f), Palette.Background)))
      .navigationBarsPadding()
      .imePadding()
      .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
  ) {
    Row(
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(Palette.SurfaceHigh)
        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(24.dp))
        .clickable { focus.requestFocus() }
        .padding(start = 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
        if (text.isEmpty()) {
          Text("Add to $sublistName…", style = MaterialTheme.typography.bodyLarge, color = Palette.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        BasicTextField(
          value = text,
          onValueChange = { v ->
            // A pasted or hardware newline means "add this item".
            if (v.contains('\n')) {
              text = v.replace('\n', ' ')
              submit()
            } else {
              text = v
            }
          },
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = Palette.TextPrimary),
          cursorBrush = SolidColor(color),
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
          keyboardActions = KeyboardActions(onSend = { submit() }),
          modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
      }
      Spacer(Modifier.width(8.dp))
      val ready = text.isNotBlank()
      val bg by animateColorAsState(if (ready) color else Color.White.copy(alpha = 0.06f), label = "sendBg")
      val fg by animateColorAsState(if (ready) OnListColor else Palette.TextTertiary, label = "sendFg")
      val scale by animateFloatAsState(if (ready) 1f else 0.88f, label = "sendScale")
      Box(
        Modifier.size(44.dp).scale(scale).clip(CircleShape).background(bg).clickable(enabled = ready, onClickLabel = "Add item") { submit() },
        contentAlignment = Alignment.Center,
      ) {
        Icon(MaterialIcons.Filled.KeyboardArrowUp, "Add", tint = fg, modifier = Modifier.size(26.dp))
      }
    }
  }
}
