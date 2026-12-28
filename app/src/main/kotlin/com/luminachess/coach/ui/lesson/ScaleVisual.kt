package com.luminachess.coach.ui.lesson

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.coach.ScaleMath
import com.luminachess.coach.coach.ScaleStep
import com.luminachess.coach.ui.board.drawStauntonPiece
import com.luminachess.coach.ui.theme.LessonColors
import kotlin.math.cos
import kotlin.math.sin

/** A balance that tips as the pieces land on it, with the points on each side. Tapping it runs it again. */
@Composable
fun ScaleVisual(step: ScaleStep) {
  val left = remember(step) { step.left.mapNotNull { ScaleMath.piece(it) } }
  val right = remember(step) { step.right.mapNotNull { ScaleMath.piece(it) } }
  val reducedMotion = rememberReducedMotion()
  var run by remember(step) { mutableIntStateOf(0) }

  // How far each piece has fallen, 0 (not yet shown) to 1 (on its pan).
  val leftDrops = remember(step, run) { List(left.size) { Animatable(0f) } }
  val rightDrops = remember(step, run) { List(right.size) { Animatable(0f) } }
  val tilt = remember(step, run) { Animatable(0f) }
  // Counted from the pieces on the pans, so a total can never run ahead of them or be added twice.
  val leftPoints by remember(step, run) {
    derivedStateOf { ScaleMath.landedPoints(left, leftDrops.map { it.value }) }
  }
  val rightPoints by remember(step, run) {
    derivedStateOf { ScaleMath.landedPoints(right, rightDrops.map { it.value }) }
  }

  // Starts over whenever it restarts, also when the system's animation setting changes while it is open.
  LaunchedEffect(step, run, reducedMotion) {
    if (reducedMotion) {
      leftDrops.forEach { it.snapTo(1f) }
      rightDrops.forEach { it.snapTo(1f) }
      tilt.snapTo(ScaleMath.tilt(leftPoints, rightPoints))
      return@LaunchedEffect
    }
    leftDrops.forEach { it.snapTo(0f) }
    rightDrops.forEach { it.snapTo(0f) }
    tilt.snapTo(0f)
    for ((isLeft, index) in ScaleMath.dropOrder(left.size, right.size)) {
      val drop = if (isLeft) leftDrops[index] else rightDrops[index]
      drop.animateTo(1f, tween(durationMillis = 360, easing = FastOutLinearInEasing))
      tilt.animateTo(
        ScaleMath.tilt(leftPoints, rightPoints),
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
      )
    }
  }

  val heavier = when {
    ScaleMath.points(step.left) > ScaleMath.points(step.right) -> "The left side is heavier."
    ScaleMath.points(step.left) < ScaleMath.points(step.right) -> "The right side is heavier."
    else -> "The two sides are equal."
  }
  val spoken = "Balance. Left: ${ScaleMath.describe(step.left)}, ${ScaleMath.points(step.left)} points. " +
    "Right: ${ScaleMath.describe(step.right)}, ${ScaleMath.points(step.right)} points. $heavier"

  BoxWithConstraints(Modifier.fillMaxWidth()) {
    // No taller than it is wide, so the text follows right under it on a narrow screen.
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .height(minOf(maxHeight, maxWidth))
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(20.dp))
        // Light enough behind the pieces that both colours stand out.
        .background(Brush.verticalGradient(listOf(LessonColors.scaleTop, LessonColors.scaleBottom)))
        .clickable(onClickLabel = "Weigh again") { run++ }
        .semantics { contentDescription = spoken }
        .padding(8.dp),
    ) {
      Canvas(Modifier.fillMaxWidth().weight(1f)) {
        drawBalance(
          tiltDegrees = tilt.value,
          left = left,
          leftDrops = leftDrops.map { it.value },
          right = right,
          rightDrops = rightDrops.map { it.value },
        )
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PanTotal(step.leftLabel, leftPoints, Modifier.weight(1f))
        PanTotal(step.rightLabel, rightPoints, Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun PanTotal(label: String, points: Int, modifier: Modifier) {
  Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = "$points ${if (points == 1) "point" else "points"}",
      color = LessonColors.hint,
      fontSize = 24.sp,
      fontWeight = FontWeight.ExtraBold,
      textAlign = TextAlign.Center,
    )
    if (label.isNotBlank()) {
      Text(text = label, color = LessonColors.text, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
  }
}

private fun DrawScope.drawBalance(
  tiltDegrees: Float,
  left: List<Piece>,
  leftDrops: List<Float>,
  right: List<Piece>,
  rightDrops: List<Float>,
) {
  val w = size.width
  val h = size.height
  val reach = minOf(w * 0.27f, h * 0.75f)
  val pivot = Offset(w / 2f, h * 0.24f)
  val hang = h * 0.46f
  val panWidth = minOf(reach * 1.6f, w * 0.44f)
  val radians = Math.toRadians(tiltDegrees.toDouble())
  val dx = (reach * cos(radians)).toFloat()
  val dy = (reach * sin(radians)).toFloat()
  val leftEnd = Offset(pivot.x - dx, pivot.y - dy)
  val rightEnd = Offset(pivot.x + dx, pivot.y + dy)
  val thick = (h * 0.022f).coerceAtLeast(6f)

  // Stand
  val footY = h * 0.94f
  drawLine(LessonColors.stand, pivot, Offset(pivot.x, footY), strokeWidth = thick * 1.4f, cap = StrokeCap.Round)
  drawRoundRect(
    color = LessonColors.stand,
    topLeft = Offset(pivot.x - w * 0.11f, footY - thick),
    size = Size(w * 0.22f, thick * 2f),
    cornerRadius = CornerRadius(thick, thick),
  )

  // Beam
  drawLine(LessonColors.beam, leftEnd, rightEnd, strokeWidth = thick, cap = StrokeCap.Round)
  val pointer = Path().apply {
    moveTo(pivot.x, pivot.y - thick * 0.4f)
    lineTo(pivot.x - thick * 1.5f, pivot.y + thick * 2.4f)
    lineTo(pivot.x + thick * 1.5f, pivot.y + thick * 2.4f)
    close()
  }
  drawPath(pointer, LessonColors.stand)
  drawCircle(LessonColors.beam, radius = thick * 0.9f, center = pivot)

  drawPan(leftEnd, hang, panWidth, thick, left, leftDrops)
  drawPan(rightEnd, hang, panWidth, thick, right, rightDrops)
}

private fun DrawScope.drawPan(
  end: Offset,
  hang: Float,
  panWidth: Float,
  thick: Float,
  pieces: List<Piece>,
  drops: List<Float>,
) {
  val floor = end.y + hang
  val half = panWidth / 2f
  val string = (thick * 0.3f).coerceAtLeast(2f)
  // Up to four pieces in a row, sized to the pan and to the height under the beam.
  val perRow = pieces.size.coerceIn(1, 4)
  val rows = ((pieces.size + perRow - 1) / perRow).coerceAtLeast(1)
  val square = minOf(panWidth / maxOf(perRow, 2), hang * 0.8f / rows)

  // A warm pool of light behind the pieces on this pan, under everything else that is drawn here.
  if (pieces.isNotEmpty()) {
    val centre = Offset(end.x, floor - square * 0.45f)
    val radius = maxOf(half, square) * 1.05f
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(LessonColors.scaleGlow, LessonColors.scaleGlow.copy(alpha = 0f)),
        center = centre,
        radius = radius,
      ),
      radius = radius,
      center = centre,
    )
  }

  drawLine(LessonColors.pan, end, Offset(end.x - half, floor), strokeWidth = string)
  drawLine(LessonColors.pan, end, Offset(end.x + half, floor), strokeWidth = string)
  drawRoundRect(
    color = LessonColors.pan,
    topLeft = Offset(end.x - half - thick, floor),
    size = Size(panWidth + thick * 2f, thick),
    cornerRadius = CornerRadius(thick / 2f, thick / 2f),
  )

  pieces.forEachIndexed { index, piece ->
    val drop = drops.getOrElse(index) { 0f }
    if (drop <= 0f) return@forEachIndexed
    val row = index / perRow
    val inRow = minOf(perRow, pieces.size - row * perRow)
    val x = end.x - inRow * square / 2f + (index % perRow) * square
    // A piece square has its base at about 0.87 of its height.
    val restY = floor - square * 0.87f - row * square * 0.72f
    drawStauntonPiece(
      piece = piece,
      topLeft = Offset(x, restY - (1f - drop) * hang * 0.9f),
      squareSize = square,
      alpha = (drop * 3f).coerceAtMost(1f),
    )
  }
}
