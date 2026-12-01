package com.example.todo

import com.example.todo.data.BackupCodec
import com.example.todo.ui.components.findLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinksTest {
  private fun urls(text: String) = findLinks(text).map { it.second }

  @Test fun findsSchemeAndWwwLinks() {
    assertEquals(listOf("https://example.com/a?b=1"), urls("see https://example.com/a?b=1 later"))
    assertEquals(listOf("https://www.youtube.com/watch?v=x"), urls("www.youtube.com/watch?v=x"))
    assertEquals(listOf("http://a.io", "https://b.io"), urls("http://a.io and https://b.io"))
  }

  @Test fun trimsTrailingPunctuationButKeepsBalancedParens() {
    assertEquals(listOf("https://example.com"), urls("Go to https://example.com."))
    assertEquals(listOf("https://example.com"), urls("(https://example.com)"))
    assertEquals(listOf("https://en.wikipedia.org/wiki/Foo_(bar)"), urls("https://en.wikipedia.org/wiki/Foo_(bar)"))
  }

  @Test fun ignoresPlainText() {
    assertTrue(urls("buy milk, eggs. call mom").isEmpty())
  }

  @Test fun rangeCoversVisibleText() {
    val text = "read https://x.dev/post!"
    val (range, _) = findLinks(text).single()
    assertEquals("https://x.dev/post", text.substring(range))
  }

  @Test fun checklistDefaultsToTrueAndRoundTrips() {
    val json = """{"lists":[{"name":"L","sublists":[{"name":"A"},{"name":"B","checklist":false}]}]}"""
    val subs = BackupCodec.decode(json).single().sublists
    assertTrue(subs[0].checklist)
    assertFalse(subs[1].checklist)
    val again = BackupCodec.decode(BackupCodec.encode(com.example.todo.data.AppData(BackupCodec.decode(json)), "")).single().sublists
    assertFalse(again[1].checklist)
  }
}
