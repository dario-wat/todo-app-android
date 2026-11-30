package com.example.todo.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.todo.ui.components.AppIcons
import com.example.todo.ui.components.GlowBackground
import com.example.todo.ui.components.IconBadge
import com.example.todo.ui.components.SectionLabel
import com.example.todo.ui.theme.Palette

/** What the "Check for updates" row shows; built from the updater's state in Navigation. */
data class UpdateRow(val title: String, val subtitle: String, val busy: Boolean = false, val enabled: Boolean = true)

@Composable
fun SettingsScreen(
  stats: String,
  busy: Boolean,
  message: String?,
  onBack: () -> Unit,
  onExport: () -> Unit,
  onImport: () -> Unit,
  update: UpdateRow,
  onUpdate: () -> Unit,
) {
  GlowBackground(Palette.Accent) {
    Column(Modifier.statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())) {
      Row(Modifier.padding(start = 4.dp, top = 8.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(MaterialIcons.AutoMirrored.Filled.ArrowBack, "Back", tint = Palette.TextPrimary) }
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = Palette.TextPrimary)
      }
      Column(Modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        SectionLabel("Backup", Modifier.padding(start = 8.dp))
        Spacer(Modifier.height(4.dp))
        Card {
          SettingsRow(AppIcons.Upload, Color(0xFF4FB3FF), "Export to JSON", "Save every list to a file you choose.", enabled = !busy, onClick = onExport)
          Divider()
          SettingsRow(AppIcons.Download, Color(0xFF4ADE80), "Import from JSON", "Add lists from a backup file.", enabled = !busy, onClick = onImport)
        }
        if (busy || message != null) {
          Spacer(Modifier.height(12.dp))
          Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (busy) {
              CircularProgressIndicator(Modifier.size(16.dp), color = Palette.Accent, strokeWidth = 2.dp)
              Spacer(Modifier.width(10.dp))
            }
            Text(if (busy) "Working…" else message.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
          }
        }

        Spacer(Modifier.height(28.dp))
        SectionLabel("About", Modifier.padding(start = 8.dp))
        Spacer(Modifier.height(4.dp))
        Card {
          SettingsRow(
            MaterialIcons.Filled.Refresh, Palette.Accent, update.title, update.subtitle,
            enabled = update.enabled && !update.busy, busy = update.busy, onClick = onUpdate,
          )
          Divider()
          InfoRow("Your data", stats)
        }
        Spacer(Modifier.height(16.dp))
        Text(
          "Everything stays on this phone; the app only goes online when you check for updates. " +
            "Exports are plain JSON, so you can also write or edit a file by hand: " +
            "only list names, tab names and item text are required.",
          style = MaterialTheme.typography.bodySmall,
          color = Palette.TextTertiary,
          modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(24.dp))
      }
    }
  }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
  Column(
    Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .background(Palette.Surface)
      .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(22.dp)),
  ) { content() }
}

@Composable
private fun Divider() {
  Box(Modifier.fillMaxWidth().padding(start = 72.dp).height(1.dp).background(Color.White.copy(alpha = 0.05f)))
}

@Composable
private fun SettingsRow(
  icon: ImageVector,
  tint: Color,
  title: String,
  subtitle: String,
  enabled: Boolean,
  busy: Boolean = false,
  onClick: () -> Unit,
) {
  Row(
    Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconBadge(icon, tint, size = 40.dp)
    Spacer(Modifier.width(16.dp))
    Column(Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleMedium, color = if (enabled || busy) Palette.TextPrimary else Palette.TextTertiary)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
    }
    if (busy) {
      Spacer(Modifier.width(12.dp))
      CircularProgressIndicator(Modifier.size(20.dp), color = tint, strokeWidth = 2.dp)
    }
  }
}

@Composable
private fun InfoRow(label: String, value: String) {
  Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
    Text(label, style = MaterialTheme.typography.bodyLarge, color = Palette.TextPrimary, modifier = Modifier.weight(1f))
    Text(value, style = MaterialTheme.typography.bodyMedium, color = Palette.TextSecondary)
  }
}
