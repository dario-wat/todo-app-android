package com.example.todo

import com.example.todo.data.AppData
import com.example.todo.data.BackupCodec
import com.example.todo.data.DEFAULT_SUBLIST_NAME
import com.example.todo.data.ImportException
import com.example.todo.data.ListColors
import com.example.todo.data.Sublist
import com.example.todo.data.TodoItem
import com.example.todo.data.TodoList
import com.example.todo.data.mergeLists
import com.example.todo.data.planImport
import com.example.todo.data.seedLists
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {
  @Test
  fun roundTripKeepsEverything() {
    val data = AppData(seedLists(1000))
    val decoded = BackupCodec.decode(BackupCodec.encode(data, "2026-11-29T00:00:00Z"))
    assertEquals(data.lists, decoded)
  }

  @Test
  fun handWrittenJsonWithOnlyRequiredFieldsImports() {
    val json = """
      { "lists": [ { "name": "Trip", "sublists": [ { "name": "Pack", "items": [ { "text": "Passport" }, { "text": "  " } ] } ] } ] }
    """
    val lists = BackupCodec.decode(json)
    assertEquals(1, lists.size)
    val list = lists.single()
    assertEquals("Trip", list.name)
    assertEquals(ListColors.first().hex, list.color)
    assertEquals("list", list.icon)
    val sub = list.sublists.single()
    assertFalse(sub.hideChecked)
    assertEquals(listOf("Passport"), sub.items.map { it.text }) // blank item dropped
    assertTrue(list.id.isNotBlank() && sub.id.isNotBlank() && sub.items.single().id.isNotBlank())
  }

  @Test
  fun normalizeFixesBadData() {
    val lists = BackupCodec.normalize(
      listOf(
        TodoList(id = "a", name = "  ", color = "red", sublists = emptyList()),
        TodoList(id = "a", name = "Dup", color = "#abcdef"),
      ),
    )
    assertEquals("List 1", lists[0].name)
    assertEquals(ListColors.first().hex, lists[0].color)
    assertEquals(DEFAULT_SUBLIST_NAME, lists[0].sublists.single().name) // every list gets a tab
    assertEquals("#ABCDEF", lists[1].color)
    assertTrue(lists[0].id != lists[1].id) // duplicate ids are regenerated
  }

  @Test
  fun rejectsForeignAndNewerFiles() {
    assertThrows(ImportException::class.java) { BackupCodec.decode("not json") }
    assertThrows(ImportException::class.java) { BackupCodec.decode("""{ "app": "liftlog", "lists": [] }""") }
    assertThrows(ImportException::class.java) { BackupCodec.decode("""{ "schemaVersion": 99, "lists": [] }""") }
  }

  @Test
  fun mergeReplacesMatchingIdsAndAppendsNewOnes() {
    val a = TodoList(id = "a", name = "A", sublists = listOf(Sublist(name = "x")))
    val b = TodoList(id = "b", name = "B", sublists = listOf(Sublist(name = "x")))
    val a2 = a.copy(name = "A2", sublists = listOf(Sublist(name = "y", items = listOf(TodoItem(text = "t")))))
    val c = TodoList(id = "c", name = "C", sublists = listOf(Sublist(name = "x")))

    val plan = planImport(AppData(listOf(a, b)), listOf(a2, c))
    assertEquals(1, plan.replacing)
    assertEquals(1, plan.adding)
    assertEquals(1, plan.items)
    assertEquals(listOf("A2", "B", "C"), mergeLists(listOf(a, b), listOf(a2, c)).map { it.name })
  }
}
