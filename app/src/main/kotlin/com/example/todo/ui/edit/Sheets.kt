package com.example.todo.ui.edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.todo.data.ListColors
import com.example.todo.data.Sublist
import com.example.todo.data.TodoList
import com.example.todo.ui.components.IconBadge
import com.example.todo.ui.components.ListIcons
import com.example.todo.ui.components.SectionLabel
import com.example.todo.ui.dialogs.ConfirmDialog
import com.example.todo.ui.dialogs.fieldColors
import com.example.todo.ui.theme.OnListColor
import com.example.todo.ui.theme.Palette
import com.example.todo.ui.theme.parseColor

/** Create ([existing] == null) or edit a list: name, color and icon, with a live preview. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListEditorSheet(
  existing: TodoList?,
  onDismiss: () -> Unit,
  onSave: (name: String, color: String, icon: String) -> Unit,
  onDelete: (() -> Unit)? = null,
) {
  val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
  var colorHex by rememberSaveable { mutableStateOf(existing?.color ?: ListColors.first().hex) }
  var icon by rememberSaveable { mutableStateOf(existing?.icon ?: "list") }
  var confirmDelete by rememberSaveable { mutableStateOf(false) }
  val color = parseColor(colorHex)
  val accent by animateColorAsState(color, label = "accent")

  // Not draggable: scrolling the color/icon pickers used to fling the sheet closed.
  // It closes with the back button, a tap outside, or Save.
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = state,
    sheetGesturesEnabled = false,
    dragHandle = null,
    containerColor = Palette.SurfaceHigh,
    properties = DarkSheetProperties,
  ) {
    Column(
      Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 28.dp).navigationBarsPadding().padding(bottom = 16.dp),
    ) {
      Text(if (existing == null) "New list" else "Edit list", style = MaterialTheme.typography.headlineSmall, color = Palette.TextPrimary)
      Spacer(Modifier.height(20.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(ListIcons.get(icon), accent, size = 60.dp)
        Spacer(Modifier.width(16.dp))
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          placeholder = { Text("List name", color = Palette.TextTertiary) },
          singleLine = true,
          colors = fieldColors(accent),
          shape = MaterialTheme.shapes.medium,
          textStyle = MaterialTheme.typography.titleMedium,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(Modifier.height(24.dp))
      SectionLabel("Color")
      Spacer(Modifier.height(8.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ListColors.forEach { c -> ColorSwatch(parseColor(c.hex), selected = c.hex.equals(colorHex, true)) { colorHex = c.hex } }
      }

      Spacer(Modifier.height(24.dp))
      SectionLabel("Icon")
      Spacer(Modifier.height(8.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ListIcons.all.forEach { (key, vector) -> IconTile(vector, accent, selected = key == icon) { icon = key } }
      }

      Spacer(Modifier.height(28.dp))
      Button(
        onClick = { onSave(name.trim(), colorHex, icon) },
        enabled = name.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = OnListColor, disabledContainerColor = Palette.SurfaceHigher),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp),
      ) {
        Text(if (existing == null) "Create list" else "Save", style = MaterialTheme.typography.titleMedium)
      }
      if (onDelete != null) {
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
          Icon(MaterialIcons.Filled.Delete, null, tint = Palette.Danger, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Delete list", color = Palette.Danger)
        }
      }
    }
  }

  if (confirmDelete && existing != null && onDelete != null) {
    ConfirmDialog(
      "Delete “${existing.name}”?",
      "This removes the list, its ${existing.sublists.size} tab(s) and ${existing.total} item(s). This can't be undone.",
      "Delete",
      onDismiss = { confirmDelete = false },
      onConfirm = {
        confirmDelete = false
        onDelete()
      },
      destructive = true,
    )
  }
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
  val ring by animateDpAsState(if (selected) 3.dp else 0.dp, label = "ring")
  Box(
    Modifier
      .size(40.dp)
      .clip(CircleShape)
      .border(ring, Palette.TextPrimary, CircleShape)
      .padding(if (selected) 5.dp else 0.dp)
      .clip(CircleShape)
      .background(color)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    if (selected) Icon(MaterialIcons.Filled.Check, null, tint = OnListColor, modifier = Modifier.size(16.dp))
  }
}

@Composable
private fun IconTile(icon: ImageVector, color: Color, selected: Boolean, onClick: () -> Unit) {
  val bg by animateColorAsState(if (selected) color.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f), label = "bg")
  val tint by animateColorAsState(if (selected) color else Palette.TextSecondary, label = "tint")
  Box(
    Modifier
      .size(46.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(bg)
      .border(1.dp, if (selected) color.copy(alpha = 0.6f) else Color.Transparent, RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
  }
}

/**
 * Sheets live in their own window, which doesn't inherit the activity's dark system bars: on
 * 3-button navigation Android then drew a white bar under the sheet. Force dark bar icons/scrim.
 */
@OptIn(ExperimentalMaterial3Api::class)
private val DarkSheetProperties = ModalBottomSheetProperties(
  isAppearanceLightStatusBars = false,
  isAppearanceLightNavigationBars = false,
)

/** Settings for one tab: rename, checklist vs plain list, hide-checked behaviour, delete. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SublistSheet(
  sublist: Sublist,
  color: Color,
  canDelete: Boolean,
  onDismiss: () -> Unit,
  onSave: (name: String, hideChecked: Boolean, checklist: Boolean) -> Unit,
  onDelete: () -> Unit,
) {
  val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by rememberSaveable(sublist.id) { mutableStateOf(sublist.name) }
  var hide by rememberSaveable(sublist.id) { mutableStateOf(sublist.hideChecked) }
  var checklist by rememberSaveable(sublist.id) { mutableStateOf(sublist.checklist) }
  var confirmDelete by rememberSaveable { mutableStateOf(false) }

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = Palette.SurfaceHigh, properties = DarkSheetProperties) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).navigationBarsPadding().padding(bottom = 16.dp)) {
      Text("Tab settings", style = MaterialTheme.typography.headlineSmall, color = Palette.TextPrimary)
      Spacer(Modifier.height(20.dp))
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Name") },
        singleLine = true,
        colors = fieldColors(color),
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(16.dp))
      SettingSwitch(
        "Checklist",
        if (checklist) "Items have checkboxes." else "A plain list, no checkboxes.",
        checklist, color,
      ) { checklist = it }
      AnimatedVisibility(checklist) {
        Column {
          Spacer(Modifier.height(8.dp))
          SettingSwitch(
            "Hide checked items",
            if (hide) "Checked items disappear from this tab." else "Checked items stay, under “Completed”.",
            hide, color,
          ) { hide = it }
        }
      }
      Spacer(Modifier.height(8.dp))
      SheetAction(MaterialIcons.Filled.Delete, if (canDelete) "Delete tab" else "Delete tab (a list needs at least one)", Palette.Danger, enabled = canDelete) {
        confirmDelete = true
      }
      Spacer(Modifier.height(16.dp))
      Button(
        onClick = { onSave(name.trim(), hide, checklist) },
        enabled = name.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = OnListColor, disabledContainerColor = Palette.SurfaceHigher),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp),
      ) {
        Text("Save", style = MaterialTheme.typography.titleMedium)
      }
    }
  }

  if (confirmDelete) {
    ConfirmDialog(
      "Delete “${sublist.name}”?",
      "This removes the tab and its ${sublist.items.size} item(s). This can't be undone.",
      "Delete",
      onDismiss = { confirmDelete = false },
      onConfirm = {
        confirmDelete = false
        onDelete()
      },
      destructive = true,
    )
  }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, color: Color, onChange: (Boolean) -> Unit) {
  Row(
    Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .background(Color.White.copy(alpha = 0.04f))
      .clickable { onChange(!checked) }
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
      Spacer(Modifier.height(2.dp))
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
    }
    Spacer(Modifier.width(12.dp))
    Switch(
      checked = checked,
      onCheckedChange = onChange,
      colors = SwitchDefaults.colors(
        checkedTrackColor = color,
        checkedThumbColor = OnListColor,
        uncheckedTrackColor = Palette.SurfaceHigher,
        uncheckedBorderColor = Palette.Outline,
        uncheckedThumbColor = Palette.TextSecondary,
      ),
    )
  }
}

@Composable
private fun SheetAction(icon: ImageVector, label: String, color: Color, enabled: Boolean, onClick: () -> Unit) {
  val c = if (enabled) color else Palette.TextTertiary
  Row(
    Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, null, tint = c, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(14.dp))
    Text(label, style = MaterialTheme.typography.bodyLarge, color = c)
  }
}
