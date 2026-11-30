package com.example.todo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.todo.ui.theme.OnListColor
import com.example.todo.ui.theme.Palette

/** A list's icon on a soft tinted tile. */
@Composable
fun IconBadge(icon: ImageVector, color: Color, modifier: Modifier = Modifier, size: Dp = 44.dp) {
  Box(
    modifier
      .size(size)
      .clip(RoundedCornerShape(size * 0.32f))
      .background(Brush.linearGradient(listOf(color.copy(alpha = 0.32f), color.copy(alpha = 0.14f))))
      .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(size * 0.32f)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size * 0.5f))
  }
}

/** Circular checkbox that fills with [color] and draws its tick when checked. */
@Composable
fun RoundCheck(checked: Boolean, color: Color, onToggle: () -> Unit, modifier: Modifier = Modifier, size: Dp = 26.dp) {
  val fill by animateFloatAsState(if (checked) 1f else 0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow), label = "fill")
  val tick by animateFloatAsState(if (checked) 1f else 0f, tween(if (checked) 260 else 120, delayMillis = if (checked) 60 else 0), label = "tick")
  val ring by animateColorAsState(if (checked) color else Palette.TextTertiary, label = "ring")
  Box(
    modifier
      .size(size + 14.dp) // larger touch target
      .clip(CircleShape)
      .toggleable(
        value = checked,
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(bounded = false, radius = size * 0.8f, color = color),
        role = Role.Checkbox,
        onValueChange = { onToggle() },
      ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(Modifier.size(size).scale(0.9f + 0.1f * fill)) {
      val r = this.size.minDimension / 2
      val stroke = 2.dp.toPx()
      drawCircle(ring, radius = r - stroke / 2, style = Stroke(stroke))
      if (fill > 0f) drawCircle(color, radius = r * fill.coerceAtMost(1f))
      if (tick > 0f) {
        val w = this.size.width
        val path = Path().apply {
          moveTo(w * 0.28f, w * 0.52f)
          lineTo(w * 0.44f, w * 0.67f)
          lineTo(w * 0.73f, w * 0.36f)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val partial = Path()
        measure.getSegment(0f, measure.length * tick, partial, true)
        drawPath(partial, OnListColor, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
      }
    }
  }
}

/** Screen background with a soft radial glow of [color] behind the header. */
@Composable
fun GlowBackground(color: Color, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
  Box(
    modifier
      .fillMaxSize()
      .background(Palette.Background)
      .drawBehind {
        drawCircle(
          Brush.radialGradient(
            listOf(color.copy(alpha = 0.20f), color.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(size.width * 0.15f, -size.width * 0.05f),
            radius = size.width * 1.0f,
          ),
          radius = size.width * 1.0f,
          center = Offset(size.width * 0.15f, -size.width * 0.05f),
        )
        drawCircle(
          Brush.radialGradient(
            listOf(color.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(size.width * 1.0f, size.height * 0.25f),
            radius = size.width * 0.7f,
          ),
          radius = size.width * 0.7f,
          center = Offset(size.width * 1.0f, size.height * 0.25f),
        )
      },
    content = content,
  )
}

/** Thin rounded progress bar. */
@Composable
fun ProgressLine(progress: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 4.dp) {
  val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(500), label = "progress")
  Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(Color.White.copy(alpha = 0.07f))) {
    if (p > 0f) {
      Box(
        Modifier.fillMaxWidth(p).height(height).clip(CircleShape)
          .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color))),
      )
    }
  }
}

/**
 * Slim scroll thumb in the right gutter of a [LazyColumn][androidx.compose.foundation.lazy.LazyColumn].
 * Only drawn when the content is taller than the screen; faint at rest, brighter and a bit wider
 * while scrolling. Content height is estimated from the average visible item size.
 */
@Composable
fun Modifier.scrollIndicator(state: LazyListState, color: Color): Modifier {
  val scrolling = state.isScrollInProgress
  val active by animateFloatAsState(
    if (scrolling) 1f else 0f,
    tween(if (scrolling) 150 else 500, delayMillis = if (scrolling) 0 else 700),
    label = "scrollThumb",
  )
  return drawWithContent {
    drawContent()
    val info = state.layoutInfo
    val visible = info.visibleItemsInfo
    if (visible.isEmpty()) return@drawWithContent
    val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
    val avg = visible.sumOf { it.size + info.mainAxisItemSpacing }.toFloat() / visible.size
    val content = avg * info.totalItemsCount + info.afterContentPadding
    if (content <= viewport * 1.05f) return@drawWithContent

    val first = visible.first()
    val fraction = ((first.index * avg - first.offset) / (content - viewport)).coerceIn(0f, 1f)
    val margin = 8.dp.toPx()
    val track = size.height - margin * 2
    val thumb = (track * viewport / content).coerceIn(32.dp.toPx(), track)
    val w = 3.dp.toPx() + 1.5f.dp.toPx() * active
    val x = size.width - 6.dp.toPx() - w
    val y = margin + fraction * (track - thumb)
    val a = 0.28f + 0.62f * active
    drawRoundRect(
      Brush.verticalGradient(listOf(color.copy(alpha = a), color.copy(alpha = a * 0.55f)), startY = y, endY = y + thumb),
      topLeft = Offset(x, y),
      size = Size(w, thumb),
      cornerRadius = CornerRadius(w / 2),
    )
  }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = Palette.TextTertiary) {
  Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier.padding(vertical = 4.dp))
}
