package com.luminachess.coach.ui.board

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** The 64 plain squares. [alpha] below 1 lays them over what is already drawn, for soft fades. */
internal fun DrawScope.drawBaseSquares(theme: BoardTheme, flipped: Boolean, sqSize: Float, alpha: Float = 1f) {
  for (row in 0..7) {
    for (col in 0..7) {
      val sq = screenPosToSquare(col, row, flipped)
      val isLight = (SquareUtil.fileOf(sq) + SquareUtil.rankOf(sq)) % 2 == 1
      drawRect(
        color = if (isLight) theme.lightSquare else theme.darkSquare,
        topLeft = Offset(col * sqSize, row * sqSize),
        size = Size(sqSize, sqSize),
        alpha = alpha,
      )
    }
  }
}

/**
 * Renders a layered, dimensional shadow highlight on a single square:
 * 1. Soft colored radial vignette glowing inward from edges
 * 2. Subtle ambient depth wash so the piece stays crisp
 * 3. Crisp glowing rim border
 */
internal fun DrawScope.drawShadowHighlightedSquare(
  topLeft: Offset,
  sqSize: Float,
  shadowColor: ShadowColor,
  intensity: Float,
) {
  val base = ShadowPalette.primaryColor(shadowColor)
  val rim = ShadowPalette.brightAccent(shadowColor)
  val center = Offset(topLeft.x + sqSize / 2f, topLeft.y + sqSize / 2f)

  // Soft outer ambient wash
  drawRect(
    color = base.copy(alpha = 0.22f * intensity),
    topLeft = topLeft,
    size = Size(sqSize, sqSize),
  )

  // Dimensional inset shadow glow (darker-transparent center, lush luminous shadow edges)
  drawRect(
    brush = Brush.radialGradient(
      colorStops = arrayOf(
        0.0f to Color.Transparent,
        0.52f to base.copy(alpha = 0.16f * intensity),
        0.86f to base.copy(alpha = 0.56f * intensity),
        1.0f to rim.copy(alpha = 0.78f * intensity),
      ),
      center = center,
      radius = sqSize * 0.74f,
    ),
    topLeft = topLeft,
    size = Size(sqSize, sqSize),
  )

  // Crisp inner luminous border
  val strokeW = (sqSize * 0.055f).coerceAtLeast(2.2f)
  drawRect(
    color = rim.copy(alpha = 0.88f * intensity),
    topLeft = Offset(topLeft.x + strokeW / 2f, topLeft.y + strokeW / 2f),
    size = Size(sqSize - strokeW, sqSize - strokeW),
    style = Stroke(width = strokeW),
  )
}

/**
 * The marked squares of a lesson board. Neighbours of one colour join into a single flat band with one
 * outline, so a marked file or rank reads as a line rather than eight glowing boxes.
 */
internal fun DrawScope.drawSquareMarks(
  marks: Map<Int, ShadowColor>,
  sqSize: Float,
  flipped: Boolean,
  intensity: (ShadowColor) -> Float,
) {
  val banded = bandedSquares(marks)
  val edge = (sqSize * 0.065f).coerceAtLeast(2.4f)
  val outlines = LinkedHashMap<ShadowColor, Path>()

  for ((square, color) in marks) {
    val topLeft = squareTopLeft(square, sqSize, flipped)
    if (square !in banded) {
      drawShadowHighlightedSquare(topLeft, sqSize, color, intensity(color))
      continue
    }
    drawRect(ShadowPalette.primaryColor(color), topLeft, Size(sqSize, sqSize), alpha = 0.46f * intensity(color))

    // Sides are named as seen on screen. A step right or down on screen is this far in files and ranks.
    val right = if (flipped) -1 else 1
    val down = if (flipped) 1 else -1
    fun joins(across: Int, along: Int) = sameMark(marks, square, across * right, along * down)

    val path = outlines.getOrPut(color) { Path() }
    for ((dx, dy) in listOf(0 to -1, 0 to 1, -1 to 0, 1 to 0)) {
      if (joins(dx, dy)) continue
      // At an inside corner of an L or a cross the line runs on by its own width, to meet the next one.
      val before = if (dx == 0) joins(-1, 0) && joins(-1, dy) else joins(0, -1) && joins(dx, -1)
      val after = if (dx == 0) joins(1, 0) && joins(1, dy) else joins(0, 1) && joins(dx, 1)
      val from = if (before) -edge else 0f
      val to = sqSize + if (after) edge else 0f
      path.addRect(
        if (dx == 0) {
          val y = topLeft.y + if (dy < 0) 0f else sqSize - edge
          Rect(topLeft.x + from, y, topLeft.x + to, y + edge)
        } else {
          val x = topLeft.x + if (dx < 0) 0f else sqSize - edge
          Rect(x, topLeft.y + from, x + edge, topLeft.y + to)
        },
      )
    }
  }

  for ((color, path) in outlines) {
    drawPath(path, ShadowPalette.brightAccent(color), alpha = 0.95f * intensity(color))
  }
}

/** A dot on each square a selected piece can move to, a ring on each piece it can take. */
internal fun DrawScope.drawLegalTargets(targets: Map<Int, Move>, sqSize: Float, flipped: Boolean) {
  for ((targetSq, move) in targets) {
    val center = squareCenter(targetSq, sqSize, flipped)
    if (move.isCapture) {
      drawCircle(
        color = Color(0xFF10B981).copy(alpha = 0.78f),
        radius = sqSize * 0.44f,
        center = center,
        style = Stroke(width = sqSize * 0.085f),
      )
    } else {
      drawCircle(
        color = Color.Black.copy(alpha = 0.28f),
        radius = sqSize * 0.16f,
        center = center,
      )
      drawCircle(
        color = Color(0xFF34D399).copy(alpha = 0.75f),
        radius = sqSize * 0.12f,
        center = center,
      )
    }
  }
}

/** Translucent explanation arrow. [progress] from 0 to 1 draws it outward from its start square. */
internal fun DrawScope.drawBoardArrow(
  arrow: BoardArrow,
  sqSize: Float,
  flipped: Boolean,
  progress: Float = 1f,
) {
  if (progress <= 0f) return
  val start = squareCenter(arrow.from, sqSize, flipped)
  val end = squareCenter(arrow.to, sqSize, flipped)

  val dx = end.x - start.x
  val dy = end.y - start.y
  val dist = hypot(dx, dy)
  if (dist < 1f) return

  val ux = dx / dist
  val uy = dy / dist
  val p1 = Offset(start.x + ux * sqSize * 0.22f, start.y + uy * sqSize * 0.22f)
  val fullTip = Offset(end.x - ux * sqSize * 0.16f, end.y - uy * sqSize * 0.16f)
  val t = progress.coerceAtMost(1f)
  val tip = Offset(p1.x + (fullTip.x - p1.x) * t, p1.y + (fullTip.y - p1.y) * t)
  val headLen = (sqSize * 0.30f).coerceAtMost(hypot(tip.x - p1.x, tip.y - p1.y))
  val lineEnd = Offset(tip.x - ux * headLen * 0.72f, tip.y - uy * headLen * 0.72f)

  val color = ShadowPalette.primaryColor(arrow.color).copy(alpha = 0.86f)
  val shaftWidth = (sqSize * 0.13f).coerceAtLeast(5f)
  val dash = if (arrow.dashed) PathEffect.dashPathEffect(floatArrayOf(sqSize * 0.18f, sqSize * 0.12f), 0f) else null

  // Subtle dark shadow beneath arrow for contrast on both light & dark squares
  drawLine(
    color = Color.Black.copy(alpha = 0.35f),
    start = Offset(p1.x, p1.y + 2.5f),
    end = Offset(lineEnd.x, lineEnd.y + 2.5f),
    strokeWidth = shaftWidth + 2f,
    cap = StrokeCap.Round,
    pathEffect = dash,
  )

  drawLine(
    color = color,
    start = p1,
    end = lineEnd,
    strokeWidth = shaftWidth,
    cap = StrokeCap.Round,
    pathEffect = dash,
  )

  // Arrowhead triangle
  val angle = atan2(dy, dx)
  val spread = 0.56f
  val left = Offset(
    tip.x - headLen * cos(angle - spread),
    tip.y - headLen * sin(angle - spread),
  )
  val right = Offset(
    tip.x - headLen * cos(angle + spread),
    tip.y - headLen * sin(angle + spread),
  )
  val headPath = Path().apply {
    moveTo(tip.x, tip.y)
    lineTo(left.x, left.y)
    lineTo(right.x, right.y)
    close()
  }
  drawPath(headPath, color = color)
}

/** The piece being dragged: where it came from and where the finger is now. */
@Stable
internal class BoardDragState {
  var from by mutableStateOf<Int?>(null)
  var pointer by mutableStateOf<Offset?>(null)
}

/** Tap a square, or drag one of the side to move's pieces onto another square. */
internal fun Modifier.boardGestures(
  flipped: Boolean,
  board: ChessBoard,
  drag: BoardDragState,
  haptic: HapticFeedback,
  onSquareTap: (Int) -> Unit,
  onDragMove: (Int, Int) -> Unit,
): Modifier = this
  .pointerInput(flipped, board) {
    detectTapGestures { offset ->
      val sqSize = size.width / 8f
      val sq = offsetToSquare(offset, sqSize, flipped)
      if (sq != null) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSquareTap(sq)
      }
    }
  }
  .pointerInput(flipped, board) {
    detectDragGestures(
      onDragStart = { startOffset ->
        val sqSize = size.width / 8f
        val sq = offsetToSquare(startOffset, sqSize, flipped)
        if (sq != null && board.pieceAt(sq)?.color == board.sideToMove) {
          drag.from = sq
          drag.pointer = startOffset
          onSquareTap(sq)
        }
      },
      onDrag = { change, _ ->
        if (drag.from != null) {
          change.consume()
          drag.pointer = change.position
        }
      },
      onDragEnd = {
        val from = drag.from
        val ptr = drag.pointer
        drag.from = null
        drag.pointer = null
        if (from != null && ptr != null) {
          val sqSize = size.width / 8f
          val toSq = offsetToSquare(ptr, sqSize, flipped)
          if (toSq != null && toSq != from) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onDragMove(from, toSq)
          }
        }
      },
      onDragCancel = {
        drag.from = null
        drag.pointer = null
      },
    )
  }
