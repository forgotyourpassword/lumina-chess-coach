package com.luminachess.coach.ui.lesson

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.Grade
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.board.BUMP_MILLIS
import com.luminachess.coach.ui.board.BUMP_REACH
import com.luminachess.coach.ui.board.ClipFrame
import com.luminachess.coach.ui.board.DRAW_MILLIS
import com.luminachess.coach.ui.board.ESCAPE_STEP_MILLIS
import com.luminachess.coach.ui.board.Escape
import com.luminachess.coach.ui.board.POP_MILLIS
import com.luminachess.coach.ui.board.PROMOTION_POP_MILLIS
import com.luminachess.coach.ui.board.REACH_STEP_MILLIS
import com.luminachess.coach.ui.board.Slide
import com.luminachess.coach.ui.board.TALLY_STEP_MILLIS
import com.luminachess.coach.ui.board.TagRequest
import com.luminachess.coach.ui.board.bumpSample
import com.luminachess.coach.ui.board.captureProgress
import com.luminachess.coach.ui.board.drawBaseSquares
import com.luminachess.coach.ui.board.drawBoardArrow
import com.luminachess.coach.ui.board.drawPieceShadow
import com.luminachess.coach.ui.board.drawShadowHighlightedSquare
import com.luminachess.coach.ui.board.drawStauntonPiece
import com.luminachess.coach.ui.board.motionSample
import com.luminachess.coach.ui.board.placeTags
import com.luminachess.coach.ui.board.shadow
import com.luminachess.coach.ui.board.squareCenter
import com.luminachess.coach.ui.board.squareTopLeft
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette
import kotlin.math.abs
import kotlin.math.hypot

// Draws one beat of a clip at one moment. Everything it shows was worked out in ClipScript.

private val Crimson = Color(0xFFEF4444)
private val Emerald = Color(0xFF22C55E)
private val Sapphire = Color(0xFF3B82F6)
private val Amber = Color(0xFFFBBF24)
private val Slate = Color(0xFFCBD5E1)
private val Ink = Color(0xFF0F172A)

private fun ramp(elapsed: Long, millis: Int): Float = (elapsed.toFloat() / millis).coerceIn(0f, 1f)

private fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

private fun checkedKing(board: ChessBoard): Int? {
  val king = board.findKingSquare(board.sideToMove)
  return if (king >= 0 && board.isInCheck()) king else null
}

/** A position standing still, with its marks. For thumbnails. */
internal fun DrawScope.drawStillPosition(board: ChessBoard, theme: BoardTheme, flipped: Boolean, marks: Map<Int, Mark>) {
  val sq = size.width / 8f
  drawBaseSquares(theme, flipped, sq)
  checkedKing(board)?.let { drawShadowHighlightedSquare(squareTopLeft(it, sq, flipped), sq, ShadowColor.CRIMSON, 1f) }
  for ((square, mark) in marks) {
    drawShadowHighlightedSquare(squareTopLeft(square, sq, flipped), sq, mark.shadow(), 0.95f)
  }
  for ((square, piece) in board.allPieces()) {
    drawStauntonPiece(piece, squareTopLeft(square, sq, flipped), sq)
  }
}

/**
 * Draws [frame] as it looks [time] milliseconds into its beat. [fade] below 1 fades all but the empty board.
 * [boardCounts] writes tally counts on the board, for when there is no room for them under it.
 */
internal fun DrawScope.drawClipFrame(
  frame: ClipFrame,
  theme: BoardTheme,
  flipped: Boolean,
  time: Long,
  pulse: Float,
  fade: Float,
  measurer: TextMeasurer,
  reducedMotion: Boolean = false,
  boardCounts: Boolean = false,
) {
  val sq = size.width / 8f
  val motion = frame.motion
  val moveT = if (motion != null) ramp(time, motion.durationMillis) else 1f
  val landed = moveT >= 1f
  // Time since the overlays that describe the new position began to arrive. Negative while still moving.
  val reveal = time - frame.revealStartMillis

  drawBaseSquares(theme, flipped, sq)
  drawDimming(frame, flipped, sq, time, reveal)
  checkedKing(if (landed) frame.board else frame.before)?.let {
    drawShadowHighlightedSquare(squareTopLeft(it, sq, flipped), sq, ShadowColor.CRIMSON, pulse)
  }
  drawMarks(frame, flipped, sq, time, pulse)
  drawEscapeTints(frame, flipped, sq, reveal)
  drawReachTints(frame, flipped, sq, reveal)
  drawTrail(frame, flipped, sq, moveT)
  drawRayBeam(frame, flipped, sq, reveal)
  drawPieces(frame, flipped, sq, time, moveT, reducedMotion)
  drawTallyLines(frame, flipped, sq, reveal)

  if (reveal >= 0) {
    val progress = ramp(reveal, DRAW_MILLIS)
    for (arrow in frame.arrows) {
      drawBoardArrow(BoardArrow(arrow.from, arrow.to, arrow.mark.shadow(), arrow.dashed), sq, flipped, progress)
    }
  }

  drawEscapeGlyphs(frame, flipped, sq, reveal)
  drawReachDots(frame, flipped, sq, reveal)
  drawRayRings(frame, flipped, sq, reveal)
  drawBumpMarker(frame, flipped, sq, time, reducedMotion)
  drawBadges(frame, flipped, sq, time, reveal)
  drawReachCount(frame, flipped, sq, reveal, measurer)
  if (boardCounts) drawTallyCounts(frame, flipped, sq, reveal, measurer)
  drawTags(frame, flipped, sq, reveal, measurer)

  if (fade < 1f) drawBaseSquares(theme, flipped, sq, alpha = 1f - fade)
}

/** Dims the squares that are not part of the point. Reach squares stay dim until their turn to light. */
private fun DrawScope.drawDimming(frame: ClipFrame, flipped: Boolean, sq: Float, time: Long, reveal: Long) {
  if (!frame.dims) return
  val alpha = 0.36f * if (frame.dimsFromStart) 1f else ramp(time, 200)
  val bright = frame.focus
  val waiting = frame.reach?.targets.orEmpty()
    .filterIndexed { i, _ -> reveal < i * REACH_STEP_MILLIS }
    .map { it.square }
  for (square in 0..63) {
    if (square in bright && square !in waiting) continue
    drawRect(Color(0xFF04060B), squareTopLeft(square, sq, flipped), Size(sq, sq), alpha = alpha)
  }
}

private fun DrawScope.drawMarks(frame: ClipFrame, flipped: Boolean, sq: Float, time: Long, pulse: Float) {
  val appear = ramp(time, POP_MILLIS)
  for ((square, mark) in frame.marks) {
    val color = mark.shadow()
    val strength = if (color == ShadowColor.CRIMSON) pulse else 0.95f
    drawShadowHighlightedSquare(squareTopLeft(square, sq, flipped), sq, color, strength * appear)
  }
}

private fun DrawScope.drawTrail(frame: ClipFrame, flipped: Boolean, sq: Float, moveT: Float) {
  val motion = frame.motion ?: return
  val grade = frame.beat.grade
  val color = when (grade) {
    Grade.GOOD -> Emerald
    Grade.MISTAKE -> Crimson
    Grade.REPLY -> Slate
  }
  val alpha = when (grade) {
    Grade.GOOD -> 0.66f
    Grade.MISTAKE -> 0.85f
    Grade.REPLY -> 0.55f
  }
  for (slide in motion.slides) {
    drawRect(color, squareTopLeft(slide.from, sq, flipped), Size(sq, sq), alpha = 0.22f)
    drawRect(color, squareTopLeft(slide.to, sq, flipped), Size(sq, sq), alpha = 0.30f * moveT)
  }
  val travelled = motionSample(moveT, motion.knightArc).travel
  if (travelled <= 0f) return
  for (slide in motion.slides) {
    drawPolyline(trailPoints(slide, motion.knightArc, flipped, sq), travelled, color.copy(alpha = alpha), sq * 0.15f)
  }
}

/** A straight line, or for a knight the two-and-one corner it is taught as. */
private fun trailPoints(slide: Slide, knight: Boolean, flipped: Boolean, sq: Float): List<Offset> {
  val from = squareCenter(slide.from, sq, flipped)
  val to = squareCenter(slide.to, sq, flipped)
  if (!knight) return listOf(from, to)
  val fileStep = abs(SquareUtil.fileOf(slide.to) - SquareUtil.fileOf(slide.from))
  val corner = if (fileStep == 2) Offset(to.x, from.y) else Offset(from.x, to.y)
  return listOf(from, corner, to)
}

private fun DrawScope.drawPolyline(points: List<Offset>, share: Float, color: Color, width: Float) {
  val lengths = points.zipWithNext { a, b -> hypot(b.x - a.x, b.y - a.y) }
  var left = lengths.sum() * share
  for ((i, length) in lengths.withIndex()) {
    if (left <= 0f || length <= 0f) break
    drawLine(color, points[i], lerp(points[i], points[i + 1], (left / length).coerceAtMost(1f)), width, StrokeCap.Round)
    left -= length
  }
}

private fun DrawScope.drawPieces(
  frame: ClipFrame,
  flipped: Boolean,
  sq: Float,
  time: Long,
  moveT: Float,
  reducedMotion: Boolean,
) {
  val motion = frame.motion
  val moving = motion != null && moveT < 1f
  val bump = frame.bump
  val bumpT = ramp(time - frame.bumpStartMillis, BUMP_MILLIS)
  val bumping = !reducedMotion && bump != null && time >= frame.bumpStartMillis && bumpT < 1f
  val arriving = if (moving) motion.slides.map { it.to } else emptyList()

  for ((square, piece) in frame.board.allPieces()) {
    if (square in arriving) continue
    if (bumping && square == bump.from) continue
    var scale = 1f
    val promoted = motion?.promotion != null && square == motion.slides.first().to
    if (promoted) {
      val pop = ramp(time - motion.durationMillis, PROMOTION_POP_MILLIS)
      scale = 1f + 0.35f * (1f - pop)
      if (pop < 1f) {
        drawCircle(Amber.copy(alpha = 1f - pop), sq * (0.35f + 0.45f * pop), squareCenter(square, sq, flipped), style = Stroke(sq * 0.08f))
      }
    }
    drawStauntonPiece(piece, squareTopLeft(square, sq, flipped), sq, sizeScale = scale)
  }

  if (moving) {
    motion.capture?.let {
      val gone = captureProgress(moveT)
      drawStauntonPiece(
        it.piece,
        squareTopLeft(it.square, sq, flipped),
        sq,
        alpha = 1f - gone,
        sizeScale = 1f - 0.6f * gone,
      )
    }
    val sample = motionSample(moveT, motion.knightArc)
    for (slide in motion.slides) {
      val ground = lerp(squareTopLeft(slide.from, sq, flipped), squareTopLeft(slide.to, sq, flipped), sample.travel)
      drawPieceShadow(ground, sq, sample.height)
      drawStauntonPiece(
        slide.piece,
        Offset(ground.x, ground.y - sample.rise * sq),
        sq,
        sizeScale = sample.scale,
        shadow = false,
      )
    }
  }

  if (bumping) {
    val from = squareTopLeft(bump.from, sq, flipped)
    val to = squareTopLeft(bump.to, sq, flipped)
    val sample = bumpSample(bumpT, BUMP_REACH)
    val length = hypot(to.x - from.x, to.y - from.y)
    val across = Offset(-(to.y - from.y) / length, (to.x - from.x) / length)
    val at = lerp(from, to, sample.along)
    drawStauntonPiece(
      bump.piece,
      Offset(at.x + across.x * sample.shake * sq, at.y + across.y * sample.shake * sq),
      sq,
    )
  }
}

private fun DrawScope.drawBumpMarker(frame: ClipFrame, flipped: Boolean, sq: Float, time: Long, reducedMotion: Boolean) {
  val bump = frame.bump ?: return
  val since = time - frame.bumpStartMillis
  if (since < 0 || !bumpSample(ramp(since, BUMP_MILLIS), BUMP_REACH).marked) return

  val from = squareCenter(bump.from, sq, flipped)
  val to = squareCenter(bump.to, sq, flipped)
  // Without the shake, a dashed line shows which move was tried.
  if (reducedMotion) {
    drawLine(
      Crimson,
      lerp(from, to, 0.2f),
      lerp(from, to, 0.82f),
      strokeWidth = sq * 0.09f,
      cap = StrokeCap.Round,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(sq * 0.16f, sq * 0.14f)),
    )
  }

  val occupied = frame.board.pieceAt(bump.to) != null
  val at = if (occupied) Offset(to.x + sq * 0.28f, to.y - sq * 0.28f) else to
  val r = sq * if (occupied) 0.18f else 0.24f
  drawCircle(Color.White, r * 1.18f, at)
  drawCircle(Crimson, r, at)
  drawLine(Color.White, Offset(at.x - r * 0.55f, at.y), Offset(at.x + r * 0.55f, at.y), r * 0.36f, StrokeCap.Round)
}

private fun DrawScope.drawBadges(frame: ClipFrame, flipped: Boolean, sq: Float, time: Long, reveal: Long) {
  val motion = frame.motion
  if (motion != null && frame.beat.grade == Grade.MISTAKE && time >= motion.durationMillis) {
    val corner = squareTopLeft(motion.slides.first().to, sq, flipped)
    val pop = ramp(time - motion.durationMillis, POP_MILLIS)
    drawMarkBadge(Offset(corner.x + sq * 0.82f, corner.y + sq * 0.18f), sq * 0.19f * (0.6f + 0.4f * pop), Escape.ATTACKED)
  }
  if (reveal < 0) return
  val pop = ramp(reveal, POP_MILLIS)
  for (square in frame.locks) {
    val corner = squareTopLeft(square, sq, flipped)
    drawPadlock(Offset(corner.x + sq * 0.20f, corner.y + sq * 0.20f), sq * 0.19f * (0.6f + 0.4f * pop))
  }
}

/** A round badge with a tick, a cross or a block, so that the three differ by shape and not just colour. */
private fun DrawScope.drawMarkBadge(center: Offset, r: Float, kind: Escape) {
  val color = when (kind) {
    Escape.OPEN -> Color(0xFF15803D)
    Escape.ATTACKED -> Color(0xFFDC2626)
    Escape.OWN_PIECE -> Color(0xFF475569)
  }
  drawCircle(Color.White, r * 1.16f, center)
  drawCircle(color, r, center)
  drawGlyph(center, r * 0.5f, kind, Color.White, r * 0.28f)
}

private fun DrawScope.drawGlyph(center: Offset, half: Float, kind: Escape, color: Color, width: Float) {
  when (kind) {
    Escape.OPEN -> {
      val bend = Offset(center.x - half * 0.3f, center.y + half * 0.7f)
      drawLine(color, Offset(center.x - half, center.y), bend, width, StrokeCap.Round)
      drawLine(color, bend, Offset(center.x + half, center.y - half * 0.6f), width, StrokeCap.Round)
    }
    Escape.ATTACKED -> {
      drawLine(color, Offset(center.x - half, center.y - half), Offset(center.x + half, center.y + half), width, StrokeCap.Round)
      drawLine(color, Offset(center.x + half, center.y - half), Offset(center.x - half, center.y + half), width, StrokeCap.Round)
    }
    Escape.OWN_PIECE -> drawRoundRect(
      color,
      topLeft = Offset(center.x - half * 0.8f, center.y - half * 0.8f),
      size = Size(half * 1.6f, half * 1.6f),
      cornerRadius = CornerRadius(half * 0.25f, half * 0.25f),
    )
  }
}

private fun DrawScope.drawPadlock(center: Offset, r: Float) {
  drawCircle(Color.White, r * 1.14f, center)
  drawCircle(Ink, r, center)
  val shackle = r * 0.30f
  drawArc(
    Amber,
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = false,
    topLeft = Offset(center.x - shackle, center.y - r * 0.58f),
    size = Size(shackle * 2f, shackle * 2f),
    style = Stroke(r * 0.17f),
  )
  drawLine(Amber, Offset(center.x - shackle, center.y - r * 0.28f), Offset(center.x - shackle, center.y), r * 0.17f)
  drawLine(Amber, Offset(center.x + shackle, center.y - r * 0.28f), Offset(center.x + shackle, center.y), r * 0.17f)
  drawRoundRect(
    Amber,
    topLeft = Offset(center.x - r * 0.52f, center.y - r * 0.08f),
    size = Size(r * 1.04f, r * 0.72f),
    cornerRadius = CornerRadius(r * 0.14f, r * 0.14f),
  )
}

private fun DrawScope.drawEscapeTints(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val map = frame.escape ?: return
  if (reveal < 0) return
  var index = 0
  for ((square, kind) in map.squares) {
    val p = ramp(reveal - index++ * ESCAPE_STEP_MILLIS, POP_MILLIS)
    if (p <= 0f) continue
    val topLeft = squareTopLeft(square, sq, flipped)
    val size = Size(sq, sq)
    when (kind) {
      Escape.OPEN -> drawRect(Emerald, topLeft, size, alpha = 0.50f * p)
      Escape.ATTACKED -> drawRect(Crimson, topLeft, size, alpha = 0.50f * p)
      Escape.OWN_PIECE -> {
        drawRect(Color(0xFF334155), topLeft, size, alpha = 0.45f * p)
        clipRect(topLeft.x, topLeft.y, topLeft.x + sq, topLeft.y + sq) {
          for (i in -3..3) {
            val x = topLeft.x + i * sq * 0.28f
            drawLine(Slate, Offset(x, topLeft.y + sq), Offset(x + sq, topLeft.y), sq * 0.05f, alpha = 0.55f * p)
          }
        }
      }
    }
  }
}

private fun DrawScope.drawEscapeGlyphs(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val map = frame.escape ?: return
  if (reveal < 0) return
  var index = 0
  for ((square, kind) in map.squares) {
    val p = ramp(reveal - index++ * ESCAPE_STEP_MILLIS, POP_MILLIS)
    if (p <= 0f) continue
    val scale = 0.6f + 0.4f * p
    val center = squareCenter(square, sq, flipped)
    if (frame.board.pieceAt(square) == null && kind != Escape.OWN_PIECE) {
      drawGlyph(center, sq * 0.21f * scale, kind, Ink, sq * 0.17f * scale)
      drawGlyph(center, sq * 0.21f * scale, kind, Color.White, sq * 0.09f * scale)
    } else {
      drawMarkBadge(Offset(center.x + sq * 0.31f, center.y + sq * 0.31f), sq * 0.16f * scale, kind)
    }
  }
}

private fun DrawScope.drawReachTints(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val reach = frame.reach ?: return
  if (reveal < 0) return
  reach.targets.forEachIndexed { i, target ->
    val p = ramp(reveal - i * REACH_STEP_MILLIS, POP_MILLIS)
    if (p > 0f) {
      drawRect(if (target.isCapture) Crimson else Emerald, squareTopLeft(target.square, sq, flipped), Size(sq, sq), alpha = 0.34f * p)
    }
  }
}

private fun DrawScope.drawReachDots(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val reach = frame.reach ?: return
  if (reveal < 0) return
  reach.targets.forEachIndexed { i, target ->
    val p = ramp(reveal - i * REACH_STEP_MILLIS, POP_MILLIS)
    if (p <= 0f) return@forEachIndexed
    val center = squareCenter(target.square, sq, flipped)
    val scale = 0.5f + 0.5f * p
    if (target.isCapture) {
      drawCircle(Color.White, sq * 0.43f * scale, center, alpha = p, style = Stroke(sq * 0.12f))
      drawCircle(Crimson, sq * 0.43f * scale, center, alpha = p, style = Stroke(sq * 0.07f))
    } else {
      drawCircle(Ink, sq * 0.18f * scale, center, alpha = 0.75f * p)
      drawCircle(Color(0xFF4ADE80), sq * 0.13f * scale, center, alpha = p)
    }
  }
}

/** A pill with [layout] centred on [center], kept on the board. */
private fun DrawScope.drawPill(layout: TextLayoutResult, center: Offset, fill: Color, rim: Color, alpha: Float = 1f) {
  val height = layout.size.height + 4.dp.toPx()
  val width = maxOf(layout.size.width + 10.dp.toPx(), height)
  val left = (center.x - width / 2f).coerceIn(0f, (size.width - width).coerceAtLeast(0f))
  val top = (center.y - height / 2f).coerceIn(0f, (size.height - height).coerceAtLeast(0f))
  val corner = CornerRadius(height / 2f, height / 2f)
  drawRoundRect(fill, Offset(left, top), Size(width, height), corner, alpha = alpha)
  drawRoundRect(rim, Offset(left, top), Size(width, height), corner, alpha = alpha, style = Stroke(1.5.dp.toPx()))
  drawText(
    layout,
    topLeft = Offset(left + (width - layout.size.width) / 2f, top + (height - layout.size.height) / 2f),
    alpha = alpha,
  )
}

/** Text that follows the system font size, shrunk only when the board is very small. */
private fun DrawScope.measureTag(measurer: TextMeasurer, text: String, sizeSp: Float, sq: Float): TextLayoutResult {
  val shrink = (sq / 36.dp.toPx()).coerceIn(0.6f, 1f)
  return measurer.measure(
    text = text,
    style = TextStyle(color = Color.White, fontSize = (sizeSp * shrink).sp, fontWeight = FontWeight.Bold),
    maxLines = 1,
  )
}

private fun DrawScope.drawReachCount(
  frame: ClipFrame,
  flipped: Boolean,
  sq: Float,
  reveal: Long,
  measurer: TextMeasurer,
) {
  val reach = frame.reach ?: return
  if (reveal < 0) return
  val lit = reach.targets.indices.count { reveal - it * REACH_STEP_MILLIS >= 0 }
  val corner = squareTopLeft(reach.from, sq, flipped)
  drawPill(
    layout = measureTag(measurer, lit.toString(), 15f, sq),
    center = Offset(corner.x + sq * 0.86f, corner.y + sq * 0.86f),
    fill = if (reach.targets.isEmpty()) Color(0xFFB91C1C) else Color(0xFF166534),
    rim = Color.White,
  )
}

private fun DrawScope.drawTags(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long, measurer: TextMeasurer) {
  if (frame.labels.isEmpty() || reveal < 0) return
  val alpha = ramp(reveal, POP_MILLIS)
  val layouts = frame.labels.map { measureTag(measurer, it.text, 12f, sq) }
  val padX = 6.dp.toPx()
  val padY = 2.dp.toPx()
  val places = placeTags(
    requests = frame.labels.mapIndexed { i, label ->
      TagRequest(label.square, layouts[i].size.width + 2 * padX, layouts[i].size.height + 2 * padY)
    },
    boardSize = size.width,
    occupied = frame.board.allPieces().map { it.first }.toSet(),
    flipped = flipped,
  )
  places.forEachIndexed { i, place ->
    val mark = frame.marks[place.square]
    val rim = mark?.let { ShadowPalette.brightAccent(it.shadow()) } ?: Color.White
    // An outline ties the tag to its square when the square has no mark of its own.
    if (mark == null) {
      drawRect(rim, squareTopLeft(place.square, sq, flipped), Size(sq, sq), alpha = 0.9f * alpha, style = Stroke(sq * 0.05f))
    }
    val rect = place.rect
    val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    drawRoundRect(Ink, rect.topLeft, rect.size, corner, alpha = 0.94f * alpha)
    drawRoundRect(rim, rect.topLeft, rect.size, corner, alpha = alpha, style = Stroke(1.5.dp.toPx()))
    val text = layouts[i]
    drawText(
      text,
      topLeft = Offset(rect.center.x - text.size.width / 2f, rect.center.y - text.size.height / 2f),
      alpha = alpha,
    )
  }
}

private fun DrawScope.drawTallyLines(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val tally = frame.tally ?: return
  if (reveal < 0) return
  val target = squareCenter(tally.target, sq, flipped)
  drawCircle(Amber, sq * 0.45f, target, alpha = ramp(reveal, POP_MILLIS), style = Stroke(sq * 0.07f))

  val lines = tally.attackers.map { it to Crimson } + tally.defenders.map { it to Sapphire }
  lines.forEachIndexed { i, (square, color) ->
    val p = ramp(reveal - i * TALLY_STEP_MILLIS, DRAW_MILLIS)
    if (p <= 0f) return@forEachIndexed
    val source = squareCenter(square, sq, flipped)
    val length = hypot(target.x - source.x, target.y - source.y)
    if (length < 1f) return@forEachIndexed
    val start = lerp(source, target, (sq * 0.40f / length).coerceAtMost(0.45f))
    val end = lerp(source, target, 1f - (sq * 0.45f / length).coerceAtMost(0.45f))
    val tip = lerp(start, end, p)
    drawCircle(color, sq * 0.42f, source, alpha = p, style = Stroke(sq * 0.06f))
    drawLine(Color.White, start, tip, sq * 0.13f, StrokeCap.Round, alpha = 0.85f)
    drawLine(color, start, tip, sq * 0.085f, StrokeCap.Round)
    drawCircle(Color.White, sq * 0.11f, tip)
    drawCircle(color, sq * 0.08f, tip)
  }
}

private fun DrawScope.drawTallyCounts(
  frame: ClipFrame,
  flipped: Boolean,
  sq: Float,
  reveal: Long,
  measurer: TextMeasurer,
) {
  val tally = frame.tally ?: return
  if (reveal < 0) return
  val corner = squareTopLeft(tally.target, sq, flipped)
  drawPill(measureTag(measurer, "${tally.attackers.size}", 13f, sq), Offset(corner.x, corner.y), Crimson, Color.White)
  drawPill(measureTag(measurer, "${tally.defenders.size}", 13f, sq), Offset(corner.x + sq, corner.y), Sapphire, Color.White)
}

private fun DrawScope.drawRayBeam(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val ray = frame.ray ?: return
  if (reveal < 0) return
  val p = ramp(reveal, DRAW_MILLIS)
  if (p <= 0f) return
  val from = squareCenter(ray.from, sq, flipped)
  val tip = lerp(from, squareCenter(ray.to, sq, flipped), p)
  drawLine(Color(0xFF38BDF8), from, tip, sq * 0.56f, StrokeCap.Round, alpha = 0.55f)
  drawLine(Color(0xFFE0F2FE), from, tip, sq * 0.20f, StrokeCap.Round, alpha = 0.85f)
}

/** Rings the first piece the beam meets and the one behind it, as the beam reaches them. */
private fun DrawScope.drawRayRings(frame: ClipFrame, flipped: Boolean, sq: Float, reveal: Long) {
  val ray = frame.ray ?: return
  if (reveal < 0) return
  val drawn = ramp(reveal, DRAW_MILLIS)
  listOfNotNull(ray.front?.let { it to Crimson }, ray.back?.let { it to Color(0xFFF59E0B) }).forEach { (square, color) ->
    if (drawn * ray.squares.size < ray.squares.indexOf(square) + 1) return@forEach
    val center = squareCenter(square, sq, flipped)
    drawCircle(Color.White, sq * 0.45f, center, style = Stroke(sq * 0.11f))
    drawCircle(color, sq * 0.45f, center, style = Stroke(sq * 0.07f))
  }
}
