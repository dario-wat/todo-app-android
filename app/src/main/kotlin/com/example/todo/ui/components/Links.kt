package com.example.todo.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink

/** `http(s)://…` or `www.…` up to the next whitespace. */
private val UrlRegex = Regex("""(?i)\b(?:https?://|www\.)[^\s<>"]+""")

/** Punctuation that usually ends a sentence rather than the URL. */
private const val TRAILING = ".,;:!?)]}'\""

/** Finds URLs in [text] and returns (range, url-to-open) pairs. */
fun findLinks(text: String): List<Pair<IntRange, String>> =
  UrlRegex.findAll(text).mapNotNull { m ->
    var end = m.range.last
    while (end > m.range.first && text[end] in TRAILING) {
      // Keep a closing paren that has a matching opening one inside the URL, e.g. Wikipedia links.
      if (text[end] == ')' && text.substring(m.range.first, end).count { it == '(' } > text.substring(m.range.first, end).count { it == ')' }) break
      end--
    }
    val raw = text.substring(m.range.first, end + 1)
    if (raw.length < 5) return@mapNotNull null
    val url = if (raw.startsWith("www.", ignoreCase = true)) "https://$raw" else raw
    (m.range.first..end) to url
  }.toList()

/**
 * [text] with every URL turned into a tappable link (opened in the browser by the platform's
 * UriHandler). Taps outside a link fall through to the surrounding clickable.
 */
fun linkify(text: String, color: Color): AnnotatedString {
  val links = findLinks(text)
  if (links.isEmpty()) return AnnotatedString(text)
  val style = TextLinkStyles(SpanStyle(color = color, textDecoration = TextDecoration.Underline))
  return buildAnnotatedString {
    var pos = 0
    for ((range, url) in links) {
      append(text, pos, range.first)
      withLink(LinkAnnotation.Url(url, style)) { append(text, range.first, range.last + 1) }
      pos = range.last + 1
    }
    append(text, pos, text.length)
  }
}
