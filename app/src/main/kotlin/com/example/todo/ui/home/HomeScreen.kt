package com.example.todo.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.todo.data.AppData
import com.example.todo.data.TodoList
import com.example.todo.ui.components.GlowBackground
import com.example.todo.ui.components.IconBadge
import com.example.todo.ui.components.ListIcons
import com.example.todo.ui.components.scrollIndicator
import com.example.todo.ui.theme.OnListColor
import com.example.todo.ui.theme.Palette
import com.example.todo.ui.theme.parseColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
  data: AppData,
  onOpen: (String) -> Unit,
  onEdit: (String) -> Unit,
  onNewList: () -> Unit,
  onSettings: () -> Unit,
) {
  GlowBackground(Palette.Accent) {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val state = rememberLazyListState()
    LazyColumn(
      state = state,
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 8.dp, bottom = 120.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize().scrollIndicator(state, Palette.Accent),
    ) {
      item(key = "header") { Header(onSettings) }
      if (data.lists.isEmpty()) {
        item(key = "empty") { EmptyState() }
      }
      items(data.lists, key = { it.id }) { list ->
        ListRow(list, onClick = { onOpen(list.id) }, onLongClick = { onEdit(list.id) }, modifier = Modifier.animateItem())
      }
    }

    ExtendedFloatingActionButton(
      onClick = onNewList,
      containerColor = Palette.Accent,
      contentColor = Palette.OnAccent,
      shape = RoundedCornerShape(20.dp),
      icon = { Icon(MaterialIcons.Filled.Add, null) },
      text = { Text("New list", style = MaterialTheme.typography.titleMedium) },
      modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(20.dp),
    )
  }
}

@Composable
private fun Header(onSettings: () -> Unit) {
  val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
  Column(Modifier.padding(start = 4.dp, bottom = 14.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(date.uppercase(), style = MaterialTheme.typography.labelMedium, color = Palette.AccentSoft.copy(alpha = 0.8f), modifier = Modifier.weight(1f))
      IconButton(onClick = onSettings) { Icon(MaterialIcons.Filled.Settings, "Settings", tint = Palette.TextSecondary) }
    }
    Text("My Lists", style = MaterialTheme.typography.displaySmall, color = Palette.TextPrimary)
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListRow(list: TodoList, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
  val color = parseColor(list.color)
  val haptic = LocalHapticFeedback.current
  val shape = RoundedCornerShape(20.dp)
  val total = list.checkable
  Row(
    modifier
      .fillMaxWidth()
      .clip(shape)
      .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.16f), Palette.Surface.copy(alpha = 0.92f))))
      .border(1.dp, Brush.horizontalGradient(listOf(color.copy(alpha = 0.32f), Color.White.copy(alpha = 0.04f))), shape)
      .combinedClickable(
        onClick = onClick,
        onLongClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
        onLongClickLabel = "Edit list",
      )
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconBadge(ListIcons.get(list.icon), color, size = 44.dp)
    Spacer(Modifier.width(14.dp))
    Text(
      list.name,
      style = MaterialTheme.typography.titleMedium,
      color = Palette.TextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(16.dp))
    Box(Modifier.width(44.dp), contentAlignment = Alignment.CenterEnd) {
      when {
        list.remaining > 0 -> Box(
          Modifier.clip(RoundedCornerShape(10.dp)).background(color).padding(horizontal = 9.dp, vertical = 3.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text("${list.remaining}", style = MaterialTheme.typography.labelLarge, color = OnListColor, textAlign = TextAlign.Center)
        }
        total > 0 -> Box(Modifier.size(26.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
          Icon(MaterialIcons.Filled.Check, "All done", tint = color, modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}

@Composable
private fun EmptyState() {
  Column(Modifier.fillMaxWidth().padding(top = 64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    IconBadge(ListIcons.get("list"), Palette.Accent, size = 72.dp)
    Spacer(Modifier.height(20.dp))
    Text("Create your first list", style = MaterialTheme.typography.titleLarge, color = Palette.TextPrimary)
    Spacer(Modifier.height(6.dp))
    Text(
      "Give it a color and an icon,\nthen split it into tabs.",
      style = MaterialTheme.typography.bodyMedium,
      color = Palette.TextSecondary,
      textAlign = TextAlign.Center,
    )
  }
}
