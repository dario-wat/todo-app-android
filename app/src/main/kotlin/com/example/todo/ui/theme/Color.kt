package com.example.todo.ui.theme

import androidx.compose.ui.graphics.Color

object Palette {
  val Background = Color(0xFF0B0C10)
  val Surface = Color(0xFF15171E)
  val SurfaceHigh = Color(0xFF1C1F28)
  val SurfaceHigher = Color(0xFF252935)
  val Outline = Color(0xFF2A2E3B)
  val TextPrimary = Color(0xFFF3F4F8)
  val TextSecondary = Color(0xFF9097A8)
  val TextTertiary = Color(0xFF5C6375)
  val Accent = Color(0xFF9B87FF)
  val AccentSoft = Color(0xFFC4B8FF)
  val OnAccent = Color(0xFF120D24)
  val Danger = Color(0xFFFF6B6B)
}

/** Parses "#RRGGBB"; falls back to the accent color. */
fun parseColor(hex: String): Color =
  runCatching { Color(0xFF000000 or hex.removePrefix("#").toLong(16)) }.getOrDefault(Palette.Accent)

/** Dark text/icons on top of a (bright) list color. */
val OnListColor = Color(0xFF0E0F14)
