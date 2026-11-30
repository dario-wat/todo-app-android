package com.example.todo.ui.components

import androidx.compose.material.icons.Icons as MaterialIcons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Builds a 24dp filled glyph from SVG path data (Material Icons geometry). */
private fun glyph(name: String, vararg paths: String): ImageVector =
  ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    .apply { paths.forEach { addPath(pathData = addPathNodes(it), fill = SolidColor(Color.Black)) } }
    .build()

/** Glyphs that aren't in material-icons-core (which keeps the APK small). */
object AppIcons {
  val Work by lazy {
    glyph("Work", "M20,6h-4V4c0,-1.11 -0.89,-2 -2,-2h-4c-1.11,0 -2,0.89 -2,2v2H4c-1.11,0 -1.99,0.89 -1.99,2L2,19c0,1.11 0.89,2 2,2h16c1.11,0 2,-0.89 2,-2V8c0,-1.11 -0.89,-2 -2,-2zM14,6h-4V4h4v2z")
  }
  val Book by lazy {
    glyph("Book", "M18,2H6c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM6,4h5v8l-2.5,-1.5L6,12V4z")
  }
  val School by lazy {
    glyph("School", "M5,13.18v4L12,21l7,-3.82v-4L12,17l-7,-3.82zM12,3L1,9l11,6 9,-4.91V17h2V9L12,3z")
  }
  val Idea by lazy {
    glyph("Idea", "M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z")
  }
  val Fitness by lazy {
    glyph("Fitness", "M2.5,9h1.5v6H2.5zM4.8,6.5h2.8v11H4.8zM7.6,11h8.8v2H7.6zM16.4,6.5h2.8v11h-2.8zM20,9h1.5v6H20z")
  }
  val Food by lazy {
    glyph("Food", "M11,9H9V2H7v7H5V2H3v7c0,2.12 1.66,3.84 3.75,3.97V22h2.5v-9.03C11.34,12.84 13,11.12 13,9V2h-2v7zM16,6v8h2.5v8H21V2c-2.76,0 -5,2.24 -5,4z")
  }
  val Coffee by lazy {
    glyph("Coffee", "M20,3H4v10c0,2.21 1.79,4 4,4h6c2.21,0 4,-1.79 4,-4v-3h2c1.11,0 2,-0.9 2,-2V5c0,-1.11 -0.89,-2 -2,-2zM20,8h-2V5h2v3zM2,21h18v-2H2v2z")
  }
  val Music by lazy {
    glyph("Music", "M12,3v10.55c-0.59,-0.34 -1.27,-0.55 -2,-0.55 -2.21,0 -4,1.79 -4,4s1.79,4 4,4 4,-1.79 4,-4V7h4V3h-6z")
  }
  val Travel by lazy {
    glyph("Travel", "M21,16v-2l-8,-5V3.5C13,2.67 12.33,2 11.5,2S10,2.67 10,3.5V9l-8,5v2l8,-2.5V19l-2,1.5V22l3.5,-1 3.5,1v-1.5L13,19v-5.5l8,2.5z")
  }
  val Car by lazy {
    glyph("Car", "M18.92,6.01C18.72,5.42 18.16,5 17.5,5h-11c-0.66,0 -1.21,0.42 -1.42,1.01L3,12v8c0,0.55 0.45,1 1,1h1c0.55,0 1,-0.45 1,-1v-1h12v1c0,0.55 0.45,1 1,1h1c0.55,0 1,-0.45 1,-1v-8l-2.08,-5.99zM6.5,16c-0.83,0 -1.5,-0.67 -1.5,-1.5S5.67,13 6.5,13s1.5,0.67 1.5,1.5S7.33,16 6.5,16zM17.5,16c-0.83,0 -1.5,-0.67 -1.5,-1.5s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5zM5,11l1.5,-4.5h11L19,11H5z")
  }
  val Money by lazy {
    glyph("Money", "M11.8,10.9c-2.27,-0.59 -3,-1.2 -3,-2.15 0,-1.09 1.01,-1.85 2.7,-1.85 1.78,0 2.44,0.85 2.5,2.1h2.21c-0.07,-1.72 -1.12,-3.3 -3.21,-3.81V3h-3v2.16c-1.94,0.42 -3.5,1.68 -3.5,3.61 0,2.31 1.91,3.46 4.7,4.13 2.5,0.6 3,1.48 3,2.41 0,0.69 -0.49,1.79 -2.7,1.79 -2.06,0 -2.87,-0.92 -2.98,-2.1h-2.2c0.12,2.19 1.76,3.42 3.68,3.83V21h3v-2.15c1.95,-0.37 3.5,-1.5 3.5,-3.55 0,-2.84 -2.43,-3.81 -4.7,-4.4z")
  }
  val Leaf by lazy {
    glyph("Leaf", "M17,8C8,10 5.9,16.17 3.82,21.34L5.71,22l0.95,-2.3c0.48,0.17 0.98,0.3 1.34,0.3C19,20 22,3 22,3c-1,2 -8,2.25 -13,3.25S2,11.5 2,13.5s1.75,3.75 1.75,3.75C7,8 17,8 17,8z")
  }
  val Gift by lazy {
    glyph(
      "Gift",
      "M3,8h8v4H3zM13,8h8v4h-8zM4.5,13.5h6.5v7.5H4.5zM13,13.5h6.5v7.5H13z",
      "M11,7.5C9.5,3.5 5.5,4.5 7,7.5zM13,7.5C14.5,3.5 18.5,4.5 17,7.5z",
    )
  }
  val Flag by lazy { glyph("Flag", "M14.4,6L14,4H5v17h2v-7h5.6l0.4,2h7V6z") }

  // ---- UI glyphs ----
  val Tune by lazy {
    glyph("Tune", "M3,17v2h6v-2H3zM3,5v2h10V5H3zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zM21,13v-2H11v2h10zM15,9h2V7h4V5h-4V3h-2v6z")
  }
  val Download by lazy { glyph("Download", "M19,9h-4V3H9v6H5l7,7 7,-7zM5,18v2h14v-2H5z") }
  val Upload by lazy { glyph("Upload", "M9,16h6v-6h4l-7,-7 -7,7h4zM5,18h14v2H5z") }
  val ClearAll by lazy { glyph("ClearAll", "M5,13h14v-2H5v2zM3,17h14v-2H3v2zM7,7v2h14V7H7z") }
}

/** Icons a list can pick, keyed by the stable name stored in JSON. Order = picker order. */
object ListIcons {
  val all: List<Pair<String, ImageVector>> by lazy {
    listOf(
      "list" to MaterialIcons.AutoMirrored.Filled.List,
      "star" to MaterialIcons.Filled.Star,
      "heart" to MaterialIcons.Filled.Favorite,
      "home" to MaterialIcons.Filled.Home,
      "cart" to MaterialIcons.Filled.ShoppingCart,
      "work" to AppIcons.Work,
      "book" to AppIcons.Book,
      "school" to AppIcons.School,
      "idea" to AppIcons.Idea,
      "fitness" to AppIcons.Fitness,
      "food" to AppIcons.Food,
      "coffee" to AppIcons.Coffee,
      "music" to AppIcons.Music,
      "travel" to AppIcons.Travel,
      "car" to AppIcons.Car,
      "money" to AppIcons.Money,
      "nature" to AppIcons.Leaf,
      "gift" to AppIcons.Gift,
      "flag" to AppIcons.Flag,
      "build" to MaterialIcons.Filled.Build,
      "person" to MaterialIcons.Filled.Person,
      "face" to MaterialIcons.Filled.Face,
      "mail" to MaterialIcons.Filled.Email,
      "phone" to MaterialIcons.Filled.Phone,
      "place" to MaterialIcons.Filled.Place,
      "calendar" to MaterialIcons.Filled.DateRange,
      "bell" to MaterialIcons.Filled.Notifications,
      "lock" to MaterialIcons.Filled.Lock,
      "thumb" to MaterialIcons.Filled.ThumbUp,
      "settings" to MaterialIcons.Filled.Settings,
    )
  }
  private val byKey by lazy { all.toMap() }

  fun get(key: String): ImageVector = byKey[key] ?: MaterialIcons.AutoMirrored.Filled.List
}
