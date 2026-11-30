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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.filled.Add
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
import com.example.todo.ui.components.ProgressLine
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
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 8.dp, bottom = 120.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      item(span = { GridItemSpan(maxLineSpan) }) { Header(data, onSettings) }
      if (data.lists.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) { EmptyState() }
      }
      items(data.lists, key = { it.id }) { list ->
        ListCard(list, onClick = { onOpen(list.id) }, onLongClick = { onEdit(list.id) }, modifier = Modifier.animateItem())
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
private fun Header(data: AppData, onSettings: () -> Unit) {
  val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))
  val left = data.lists.sumOf { it.remaining }
  Column(Modifier.padding(start = 4.dp, bottom = 12.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(date.uppercase(), style = MaterialTheme.typography.labelMedium, color = Palette.AccentSoft.copy(alpha = 0.8f), modifier = Modifier.weight(1f))
      IconButton(onClick = onSettings) { Icon(MaterialIcons.Filled.Settings, "Settings", tint = Palette.TextSecondary) }
    }
    Text("My Lists", style = MaterialTheme.typography.displaySmall, color = Palette.TextPrimary)
    Spacer(Modifier.height(6.dp))
    Text(
      when {
        data.lists.isEmpty() -> "Nothing here yet"
        left == 0 -> "All done. Enjoy the calm."
        left == 1 -> "1 thing left to do"
        else -> "$left things left to do"
      },
      style = MaterialTheme.typography.bodyLarge,
      color = Palette.TextSecondary,
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListCard(list: TodoList, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
  val color = parseColor(list.color)
  val haptic = LocalHapticFeedback.current
  val shape = RoundedCornerShape(24.dp)
  val total = list.total
  val done = total - list.remaining
  Box(
    modifier
      .fillMaxWidth()
      .height(164.dp)
      .clip(shape)
      .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.20f), Palette.Surface.copy(alpha = 0.92f))))
      .border(1.dp, Brush.verticalGradient(listOf(color.copy(alpha = 0.35f), Color.White.copy(alpha = 0.04f))), shape)
      .combinedClickable(
        onClick = onClick,
        onLongClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onLongClick()
        },
        onLongClickLabel = "Edit list",
      )
      .padding(16.dp),
  ) {
    Column(Modifier.fillMaxSize()) {
      Row(verticalAlignment = Alignment.Top) {
        IconBadge(ListIcons.get(list.icon), color, size = 42.dp)
        Spacer(Modifier.weight(1f))
        if (list.remaining > 0) {
          Box(
            Modifier.clip(RoundedCornerShape(10.dp)).background(color).padding(horizontal = 8.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text("${list.remaining}", style = MaterialTheme.typography.labelLarge, color = OnListColor, textAlign = TextAlign.Center)
          }
        }
      }
      Spacer(Modifier.weight(1f))
      Text(list.name, style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Spacer(Modifier.height(2.dp))
      Text(
        when {
          total == 0 -> "Empty"
          done == total -> "All done"
          else -> "$done of $total done"
        },
        style = MaterialTheme.typography.bodySmall,
        color = Palette.TextSecondary,
        maxLines = 1,
      )
      Spacer(Modifier.height(10.dp))
      ProgressLine(if (total == 0) 0f else done.toFloat() / total, color)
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
