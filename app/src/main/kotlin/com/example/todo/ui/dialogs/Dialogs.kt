package com.example.todo.ui.dialogs

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import com.example.todo.ui.theme.Palette

@Composable
fun fieldColors(accent: Color = Palette.Accent): TextFieldColors =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = Palette.Outline,
    cursorColor = accent,
    focusedLabelColor = accent,
    focusedContainerColor = Palette.Background,
    unfocusedContainerColor = Palette.Background,
  )

@Composable
fun ConfirmDialog(
  title: String,
  text: String,
  confirm: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
  destructive: Boolean = false,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Palette.SurfaceHigh,
    title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
    text = { Text(text, color = Palette.TextSecondary) },
    confirmButton = {
      TextButton(onClick = onConfirm) { Text(confirm, color = if (destructive) Palette.Danger else Palette.Accent) }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Palette.TextSecondary) } },
  )
}

/** Single text field dialog (new tab, edit item). Confirm is disabled while the text is blank. */
@Composable
fun TextInputDialog(
  title: String,
  initial: String,
  confirm: String,
  accent: Color,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
  placeholder: String = "",
  extraAction: (@Composable () -> Unit)? = null,
) {
  var value by rememberSaveable(stateSaver = TextFieldValue.Saver) {
    mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))
  }
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { focus.requestFocus() }
  val ok = value.text.isNotBlank()
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Palette.SurfaceHigh,
    title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
    text = {
      OutlinedTextField(
        value = value,
        onValueChange = { value = it },
        placeholder = { Text(placeholder, color = Palette.TextTertiary) },
        singleLine = false,
        maxLines = 4,
        colors = fieldColors(accent),
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (ok) onConfirm(value.text.trim()) }),
        modifier = Modifier.focusRequester(focus),
      )
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(value.text.trim()) }, enabled = ok) {
        Text(confirm, color = if (ok) accent else Palette.TextTertiary)
      }
    },
    dismissButton = {
      extraAction?.invoke()
      TextButton(onClick = onDismiss) { Text("Cancel", color = Palette.TextSecondary) }
    },
  )
}
