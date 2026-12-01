package com.example.todo

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.todo.data.AppData
import com.example.todo.data.ImportException
import com.example.todo.data.ImportPlan
import com.example.todo.data.Repository
import com.example.todo.ui.edit.ListEditorSheet
import com.example.todo.ui.home.HomeScreen
import com.example.todo.ui.list.ListScreen
import com.example.todo.ui.settings.SettingsScreen
import com.example.todo.ui.settings.UpdateRow
import com.example.todo.update.Updater
import com.example.todo.ui.theme.Palette
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun MainNavigation(repo: Repository) {
  val data by repo.data.collectAsState()
  val backStack = rememberNavBackStack(HomeKey)
  val d = data ?: run {
    Box(Modifier.fillMaxSize().background(Palette.Background))
    return
  }

  val slide = tween<androidx.compose.ui.unit.IntOffset>(320)
  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    transitionSpec = { (slideInHorizontally(slide) { it / 3 } + fadeIn(tween(240))) togetherWith fadeOut(tween(200)) },
    popTransitionSpec = { fadeIn(tween(240)) togetherWith (slideOutHorizontally(slide) { it / 3 } + fadeOut(tween(200))) },
    predictivePopTransitionSpec = { fadeIn(tween(240)) togetherWith (slideOutHorizontally(slide) { it / 3 } + fadeOut(tween(200))) },
    entryProvider = entryProvider {
      entry<HomeKey> { HomeRoute(d, repo, onOpen = { backStack.add(ListKey(it)) }, onSettings = { backStack.add(SettingsKey) }) }
      entry<ListKey> { key ->
        val list = d.list(key.listId)
        if (list == null) {
          // Deleted (or replaced by an import) while open.
          LaunchedEffect(Unit) { backStack.remove(key) }
          Box(Modifier.fillMaxSize().background(Palette.Background))
        } else {
          ListScreen(
            list, repo,
            onBack = { backStack.removeLastOrNull() },
            onDeleted = {
              backStack.remove(key)
              repo.deleteList(list.id)
            },
          )
        }
      }
      entry<SettingsKey> { SettingsRoute(d, repo) { backStack.removeLastOrNull() } }
    },
  )
}

@Composable
private fun HomeRoute(data: AppData, repo: Repository, onOpen: (String) -> Unit, onSettings: () -> Unit) {
  var creating by rememberSaveable { mutableStateOf(false) }
  var editing by rememberSaveable { mutableStateOf<String?>(null) }
  HomeScreen(data, onOpen = onOpen, onEdit = { editing = it }, onNewList = { creating = true }, onSettings = onSettings)

  if (creating) {
    ListEditorSheet(
      existing = null,
      onDismiss = { creating = false },
      onSave = { n, c, i ->
        creating = false
        onOpen(repo.addList(n, c, i).id)
      },
    )
  }
  editing?.let { id ->
    val list = data.list(id)
    if (list == null) {
      editing = null
    } else {
      ListEditorSheet(
        existing = list,
        onDismiss = { editing = null },
        onSave = { n, c, i ->
          repo.editList(id, n, c, i)
          editing = null
        },
        onDelete = {
          editing = null
          repo.deleteList(id)
        },
      )
    }
  }
}

@Composable
private fun SettingsRoute(data: AppData, repo: Repository, onBack: () -> Unit) {
  val scope = rememberCoroutineScope()
  var busy by remember { mutableStateOf(false) }
  var message by remember { mutableStateOf<String?>(null) }
  var plan by remember { mutableStateOf<ImportPlan?>(null) }

  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      busy = true
      message = runCatching { repo.exportTo(uri) }.fold({ "Exported ${plural(data.lists.size, "list")}." }, { "Export failed: ${it.message}" })
      busy = false
    }
  }
  val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    scope.launch {
      busy = true
      message = null
      try {
        val p = repo.prepareImport(uri)
        if (p.incoming.isEmpty()) message = "That file has no lists in it." else plan = p
      } catch (e: ImportException) {
        message = e.message
      } catch (e: Exception) {
        message = "Import failed: ${e.message}"
      }
      busy = false
    }
  }

  val updater = (LocalContext.current.applicationContext as TodoApp).updater
  val updateState by updater.state.collectAsState()
  val items = data.lists.sumOf { it.total }

  SettingsScreen(
    stats = "${plural(data.lists.size, "list")} · ${plural(items, "item")}",
    busy = busy,
    message = message,
    onBack = onBack,
    onExport = { exportLauncher.launch("todo-${LocalDate.now()}.json") },
    onImport = { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
    update = updateRow(updater, updateState),
    onUpdate = updater::onAction,
  )

  plan?.let { p ->
    AlertDialog(
      onDismissRequest = { plan = null },
      containerColor = Palette.SurfaceHigh,
      title = { Text("Import lists?", style = MaterialTheme.typography.headlineSmall) },
      text = {
        Text(
          "Found ${plural(p.incoming.size, "list")} with ${plural(p.items, "item")}." +
            (if (p.replacing > 0) "\n\n${plural(p.replacing, "list")} already exist here and will be updated." else "") +
            "\n\nMerge keeps your other lists. Replace all deletes everything you have first.",
          color = Palette.TextSecondary,
        )
      },
      confirmButton = {
        TextButton(onClick = {
          repo.applyImport(p, replaceAll = false)
          message = "Imported ${plural(p.incoming.size, "list")}."
          plan = null
        }) { Text("Merge", color = Palette.Accent) }
      },
      dismissButton = {
        TextButton(onClick = {
          repo.applyImport(p, replaceAll = true)
          message = "Replaced everything with ${plural(p.incoming.size, "list")}."
          plan = null
        }) { Text("Replace all", color = Palette.Danger) }
        TextButton(onClick = { plan = null }) { Text("Cancel", color = Palette.TextSecondary) }
      },
    )
  }
}

private fun updateRow(updater: Updater, state: Updater.State): UpdateRow {
  val v = updater.currentVersion
  if (!updater.canUpdate) return UpdateRow("Check for updates", "Development build: install updates from the computer.", enabled = false)
  return when (state) {
    Updater.State.Idle -> UpdateRow("Check for updates", "Version $v")
    Updater.State.Checking -> UpdateRow("Checking for updates…", "Version $v", busy = true)
    Updater.State.UpToDate -> UpdateRow("Check for updates", "You're on the latest version ($v).")
    is Updater.State.Available ->
      UpdateRow("Update to ${state.version}", "Tap to download (%.1f MB) and install. Your lists stay.".format(Locale.US, state.bytes / 1_048_576.0))
    is Updater.State.Downloading -> UpdateRow("Downloading ${state.version}…", "${state.percent}%", busy = true)
    Updater.State.Installing -> UpdateRow("Installing…", "Confirm the update when Android asks.", busy = true)
    is Updater.State.Failed ->
      UpdateRow(if (state.message == Updater.PLAY_PROTECT_HINT) "Update blocked" else "Check for updates", state.message)
  }
}

private fun plural(n: Int, word: String) = "$n $word" + if (n == 1) "" else "s"
