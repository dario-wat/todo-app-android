package com.example.todo.data

import java.util.UUID
import kotlinx.serialization.Serializable

fun newId(): String = UUID.randomUUID().toString()

/**
 * The whole dataset is a small tree: lists → sublists (tabs) → items. It is kept in memory as an
 * immutable snapshot and serialized as one JSON document, which is also the export format.
 *
 * Every field has a default so hand-written JSON can omit ids, timestamps and settings.
 */
@Serializable
data class TodoItem(
  val id: String = newId(),
  val text: String,
  val checked: Boolean = false,
  val createdAt: Long = 0,
)

@Serializable
data class Sublist(
  val id: String = newId(),
  val name: String,
  /** When true, checked items disappear from the list instead of moving to "Completed". */
  val hideChecked: Boolean = false,
  /**
   * False makes this a plain list: no checkboxes, every item always shown. Items keep their
   * checked flag so switching back restores the previous state.
   */
  val checklist: Boolean = true,
  val items: List<TodoItem> = emptyList(),
) {
  /** Open to-dos; plain lists have none. */
  val remaining get() = if (checklist) items.count { !it.checked } else 0
  val done get() = if (checklist) items.count { it.checked } else 0
}

@Serializable
data class TodoList(
  val id: String = newId(),
  val name: String,
  /** "#RRGGBB" */
  val color: String = ListColors.first().hex,
  /** Key into [com.example.todo.ui.components.ListIcons]. */
  val icon: String = "list",
  val sublists: List<Sublist> = emptyList(),
) {
  val remaining get() = sublists.sumOf { it.remaining }
  val total get() = sublists.sumOf { it.items.size }
  /** Items in checklist tabs, i.e. ones that can be "done". */
  val checkable get() = sublists.filter { it.checklist }.sumOf { it.items.size }
}

data class AppData(val lists: List<TodoList>) {
  fun list(id: String) = lists.firstOrNull { it.id == id }

  companion object {
    val EMPTY = AppData(emptyList())
  }
}

data class ListColor(val name: String, val hex: String)

/** Hand-picked hues that read well on the dark background. */
val ListColors = listOf(
  ListColor("Violet", "#9B87FF"),
  ListColor("Indigo", "#6E8BFF"),
  ListColor("Sky", "#4FB3FF"),
  ListColor("Teal", "#2CC9BE"),
  ListColor("Mint", "#4ADE80"),
  ListColor("Lime", "#B5E550"),
  ListColor("Amber", "#FFC94D"),
  ListColor("Tangerine", "#FF9F4A"),
  ListColor("Coral", "#FF7468"),
  ListColor("Rose", "#FF6FAE"),
  ListColor("Orchid", "#D77CFF"),
  ListColor("Slate", "#94A3B8"),
)

const val DEFAULT_SUBLIST_NAME = "Tasks"
