package com.luminachess.coach.ui.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType

/**
 * Custom vector Staunton chess pieces rendered directly on Compose Canvas
 * for razor-sharp clarity on high-DPI OLED displays (Pixel 11 Pro Fold 120Hz).
 */
fun DrawScope.drawStauntonPiece(
  piece: Piece,
  topLeft: Offset,
  squareSize: Float,
  alpha: Float = 1f,
  rotate180: Boolean = false,
  lifted: Boolean = false,
  sizeScale: Float = 1f,
  shadow: Boolean = true,
) {
  val cx = topLeft.x + squareSize / 2f
  val cy = topLeft.y + squareSize / 2f
  val scale = (if (lifted) 1.14f else 1.0f) * sizeScale

  val fillMain = if (piece.color == PieceColor.WHITE) Color(0xFFFDF8EE) else Color(0xFF1A1E28)
  val fillShade = if (piece.color == PieceColor.WHITE) Color(0xFFE7DAC2) else Color(0xFF2B3142)
  val strokeColor = if (piece.color == PieceColor.WHITE) Color(0xFF261D17) else Color(0xFFD8DEE9)
  val detailColor = if (piece.color == PieceColor.WHITE) Color(0xFF3E3027) else Color(0xFFA7B3C7)

  withTransform({
    if (rotate180) rotate(180f, pivot = Offset(cx, cy))
    if (scale != 1f) scale(scale, scale, pivot = Offset(cx, cy))
    translate(topLeft.x, topLeft.y)
  }) {
    val s = squareSize
    val stroke = Stroke(
      width = (s * 0.042f).coerceAtLeast(1.6f),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )
    val thinStroke = Stroke(
      width = (s * 0.028f).coerceAtLeast(1.1f),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )

    // Grounded tactile drop shadow
    if (shadow) {
      drawOval(
        color = Color.Black.copy(alpha = (if (lifted) 0.42f else 0.30f) * alpha),
        topLeft = Offset(s * 0.16f, s * (if (lifted) 0.85f else 0.81f)),
        size = Size(s * 0.68f, s * 0.14f),
      )
    }

    when (piece.type) {
      PieceType.PAWN -> drawPawn(s, fillMain, fillShade, strokeColor, stroke, alpha)
      PieceType.ROOK -> drawRook(s, fillMain, fillShade, strokeColor, detailColor, stroke, thinStroke, alpha)
      PieceType.KNIGHT -> drawKnight(s, fillMain, fillShade, strokeColor, detailColor, stroke, thinStroke, alpha)
      PieceType.BISHOP -> drawBishop(s, fillMain, fillShade, strokeColor, detailColor, stroke, thinStroke, alpha)
      PieceType.QUEEN -> drawQueen(s, fillMain, fillShade, strokeColor, detailColor, stroke, thinStroke, alpha)
      PieceType.KING -> drawKing(s, fillMain, fillShade, strokeColor, detailColor, stroke, thinStroke, alpha)
    }
  }
}

/**
 * A shadow on the board on its own, for a piece in the air. [height] from 0 (standing) to 1 (top of a jump)
 * makes it smaller and fainter.
 */
fun DrawScope.drawPieceShadow(topLeft: Offset, squareSize: Float, height: Float, alpha: Float = 1f) {
  val width = squareSize * 0.68f * (1f - 0.35f * height)
  val depth = squareSize * 0.14f * (1f - 0.35f * height)
  drawOval(
    color = Color.Black.copy(alpha = (0.32f - 0.12f * height) * alpha),
    topLeft = Offset(topLeft.x + (squareSize - width) / 2f, topLeft.y + squareSize * 0.88f - depth / 2f),
    size = Size(width, depth),
  )
}

private fun DrawScope.drawPawn(
  s: Float,
  fill: Color,
  shade: Color,
  strokeColor: Color,
  stroke: Stroke,
  alpha: Float,
) {
  val body = Path().apply {
    moveTo(s * 0.24f, s * 0.84f)
    lineTo(s * 0.76f, s * 0.84f)
    cubicTo(s * 0.76f, s * 0.73f, s * 0.64f, s * 0.68f, s * 0.60f, s * 0.56f)
    cubicTo(s * 0.57f, s * 0.48f, s * 0.60f, s * 0.44f, s * 0.60f, s * 0.42f)
    lineTo(s * 0.40f, s * 0.42f)
    cubicTo(s * 0.40f, s * 0.44f, s * 0.43f, s * 0.48f, s * 0.40f, s * 0.56f)
    cubicTo(s * 0.36f, s * 0.68f, s * 0.24f, s * 0.73f, s * 0.24f, s * 0.84f)
    close()
  }
  drawPath(body, fill, alpha = alpha)
  drawPath(body, strokeColor, alpha = alpha, style = stroke)

  // Collar
  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.34f, s * 0.40f),
    size = Size(s * 0.32f, s * 0.08f),
    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.34f, s * 0.40f),
    size = Size(s * 0.32f, s * 0.08f),
    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
    alpha = alpha,
    style = stroke,
  )

  // Head orb
  drawCircle(fill, radius = s * 0.145f, center = Offset(s * 0.50f, s * 0.28f), alpha = alpha)
  drawCircle(strokeColor, radius = s * 0.145f, center = Offset(s * 0.50f, s * 0.28f), alpha = alpha, style = stroke)

  // Base rim
  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.21f, s * 0.78f),
    size = Size(s * 0.58f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.21f, s * 0.78f),
    size = Size(s * 0.58f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
    alpha = alpha,
    style = stroke,
  )
}

private fun DrawScope.drawRook(
  s: Float,
  fill: Color,
  shade: Color,
  strokeColor: Color,
  detail: Color,
  stroke: Stroke,
  thin: Stroke,
  alpha: Float,
) {
  val tower = Path().apply {
    moveTo(s * 0.22f, s * 0.85f)
    lineTo(s * 0.78f, s * 0.85f)
    lineTo(s * 0.74f, s * 0.74f)
    lineTo(s * 0.67f, s * 0.69f)
    lineTo(s * 0.65f, s * 0.37f)
    lineTo(s * 0.74f, s * 0.31f)
    lineTo(s * 0.74f, s * 0.17f)
    lineTo(s * 0.63f, s * 0.17f)
    lineTo(s * 0.63f, s * 0.24f)
    lineTo(s * 0.56f, s * 0.24f)
    lineTo(s * 0.56f, s * 0.17f)
    lineTo(s * 0.44f, s * 0.17f)
    lineTo(s * 0.44f, s * 0.24f)
    lineTo(s * 0.37f, s * 0.24f)
    lineTo(s * 0.37f, s * 0.17f)
    lineTo(s * 0.26f, s * 0.17f)
    lineTo(s * 0.26f, s * 0.31f)
    lineTo(s * 0.35f, s * 0.37f)
    lineTo(s * 0.33f, s * 0.69f)
    lineTo(s * 0.26f, s * 0.74f)
    close()
  }
  drawPath(tower, fill, alpha = alpha)
  drawPath(tower, strokeColor, alpha = alpha, style = stroke)

  // Architectural bands
  drawLine(detail, Offset(s * 0.34f, s * 0.37f), Offset(s * 0.66f, s * 0.37f), strokeWidth = thin.width, alpha = alpha)
  drawLine(detail, Offset(s * 0.32f, s * 0.69f), Offset(s * 0.68f, s * 0.69f), strokeWidth = thin.width, alpha = alpha)
  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.20f, s * 0.78f),
    size = Size(s * 0.60f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.20f, s * 0.78f),
    size = Size(s * 0.60f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
    style = stroke,
  )
}

private fun DrawScope.drawKnight(
  s: Float,
  fill: Color,
  shade: Color,
  strokeColor: Color,
  detail: Color,
  stroke: Stroke,
  thin: Stroke,
  alpha: Float,
) {
  val horse = Path().apply {
    moveTo(s * 0.24f, s * 0.84f)
    lineTo(s * 0.78f, s * 0.84f)
    cubicTo(s * 0.78f, s * 0.66f, s * 0.76f, s * 0.44f, s * 0.68f, s * 0.30f)
    cubicTo(s * 0.62f, s * 0.20f, s * 0.54f, s * 0.16f, s * 0.46f, s * 0.17f)
    // Ear
    lineTo(s * 0.43f, s * 0.11f)
    lineTo(s * 0.38f, s * 0.19f)
    // Forehead & muzzle
    cubicTo(s * 0.31f, s * 0.24f, s * 0.23f, s * 0.36f, s * 0.21f, s * 0.46f)
    cubicTo(s * 0.20f, s * 0.51f, s * 0.25f, s * 0.55f, s * 0.31f, s * 0.53f)
    cubicTo(s * 0.37f, s * 0.51f, s * 0.42f, s * 0.46f, s * 0.46f, s * 0.44f)
    // Throat & chest
    cubicTo(s * 0.46f, s * 0.55f, s * 0.32f, s * 0.64f, s * 0.26f, s * 0.75f)
    close()
  }
  drawPath(horse, fill, alpha = alpha)
  drawPath(horse, strokeColor, alpha = alpha, style = stroke)

  // Eye & mane ridge
  drawCircle(detail, radius = s * 0.032f, center = Offset(s * 0.37f, s * 0.31f), alpha = alpha)
  val mane = Path().apply {
    moveTo(s * 0.52f, s * 0.23f)
    cubicTo(s * 0.63f, s * 0.35f, s * 0.66f, s * 0.54f, s * 0.64f, s * 0.74f)
  }
  drawPath(mane, detail, alpha = alpha, style = thin)

  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.20f, s * 0.78f),
    size = Size(s * 0.60f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.20f, s * 0.78f),
    size = Size(s * 0.60f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
    style = stroke,
  )
}

private fun DrawScope.drawBishop(
  s: Float,
  fill: Color,
  shade: Color,
  strokeColor: Color,
  detail: Color,
  stroke: Stroke,
  thin: Stroke,
  alpha: Float,
) {
  val mitre = Path().apply {
    moveTo(s * 0.24f, s * 0.84f)
    lineTo(s * 0.76f, s * 0.84f)
    cubicTo(s * 0.74f, s * 0.72f, s * 0.63f, s * 0.66f, s * 0.61f, s * 0.56f)
    cubicTo(s * 0.68f, s * 0.44f, s * 0.64f, s * 0.28f, s * 0.50f, s * 0.19f)
    cubicTo(s * 0.36f, s * 0.28f, s * 0.32f, s * 0.44f, s * 0.39f, s * 0.56f)
    cubicTo(s * 0.37f, s * 0.66f, s * 0.26f, s * 0.72f, s * 0.24f, s * 0.84f)
    close()
  }
  drawPath(mitre, fill, alpha = alpha)
  drawPath(mitre, strokeColor, alpha = alpha, style = stroke)

  // Top finial orb, big enough for its fill to show inside the outline
  drawCircle(fill, radius = s * 0.068f, center = Offset(s * 0.50f, s * 0.14f), alpha = alpha)
  drawCircle(strokeColor, radius = s * 0.068f, center = Offset(s * 0.50f, s * 0.14f), alpha = alpha, style = stroke)

  // Mitre diagonal slash + cross
  drawLine(detail, Offset(s * 0.50f, s * 0.30f), Offset(s * 0.50f, s * 0.46f), strokeWidth = thin.width, alpha = alpha)
  drawLine(detail, Offset(s * 0.42f, s * 0.38f), Offset(s * 0.58f, s * 0.38f), strokeWidth = thin.width, alpha = alpha)
  drawLine(detail, Offset(s * 0.37f, s * 0.58f), Offset(s * 0.63f, s * 0.58f), strokeWidth = thin.width, alpha = alpha)

  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.20f, s * 0.78f),
    size = Size(s * 0.60f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.20f, s * 0.78f),
    size = Size(s * 0.60f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
    style = stroke,
  )
}

private fun DrawScope.drawQueen(
  s: Float,
  fill: Color,
  shade: Color,
  strokeColor: Color,
  detail: Color,
  stroke: Stroke,
  thin: Stroke,
  alpha: Float,
) {
  val crown = Path().apply {
    moveTo(s * 0.22f, s * 0.84f)
    lineTo(s * 0.78f, s * 0.84f)
    lineTo(s * 0.73f, s * 0.70f)
    lineTo(s * 0.82f, s * 0.31f)
    lineTo(s * 0.64f, s * 0.52f)
    lineTo(s * 0.64f, s * 0.24f)
    lineTo(s * 0.50f, s * 0.48f)
    lineTo(s * 0.36f, s * 0.24f)
    lineTo(s * 0.36f, s * 0.52f)
    lineTo(s * 0.18f, s * 0.31f)
    lineTo(s * 0.27f, s * 0.70f)
    close()
  }
  drawPath(crown, fill, alpha = alpha)
  drawPath(crown, strokeColor, alpha = alpha, style = stroke)

  // Crown pearls
  val tips = listOf(
    Offset(s * 0.18f, s * 0.27f),
    Offset(s * 0.36f, s * 0.20f),
    Offset(s * 0.50f, s * 0.18f),
    Offset(s * 0.64f, s * 0.20f),
    Offset(s * 0.82f, s * 0.27f),
  )
  for (pt in tips) {
    drawCircle(fill, radius = s * 0.052f, center = pt, alpha = alpha)
    drawCircle(strokeColor, radius = s * 0.052f, center = pt, alpha = alpha, style = thin)
  }

  drawLine(detail, Offset(s * 0.28f, s * 0.70f), Offset(s * 0.72f, s * 0.70f), strokeWidth = thin.width, alpha = alpha)
  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.19f, s * 0.78f),
    size = Size(s * 0.62f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.19f, s * 0.78f),
    size = Size(s * 0.62f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
    style = stroke,
  )
}

private fun DrawScope.drawKing(
  s: Float,
  fill: Color,
  shade: Color,
  strokeColor: Color,
  detail: Color,
  stroke: Stroke,
  thin: Stroke,
  alpha: Float,
) {
  // Royal Cross: filled like the body and rimmed in the outline colour, so that it shows on any square.
  // Both rims go down first, so no outline crosses the middle.
  val arms = listOf(
    Offset(s * 0.50f, s * 0.09f) to Offset(s * 0.50f, s * 0.36f),
    Offset(s * 0.40f, s * 0.17f) to Offset(s * 0.60f, s * 0.17f),
  )
  val core = s * 0.058f
  for ((from, to) in arms) {
    drawLine(strokeColor, from, to, strokeWidth = core + stroke.width * 1.6f, cap = StrokeCap.Round, alpha = alpha)
  }
  for ((from, to) in arms) {
    drawLine(fill, from, to, strokeWidth = core, cap = StrokeCap.Round, alpha = alpha)
  }

  val body = Path().apply {
    moveTo(s * 0.22f, s * 0.84f)
    lineTo(s * 0.78f, s * 0.84f)
    lineTo(s * 0.74f, s * 0.69f)
    cubicTo(s * 0.84f, s * 0.52f, s * 0.82f, s * 0.30f, s * 0.64f, s * 0.29f)
    cubicTo(s * 0.56f, s * 0.29f, s * 0.52f, s * 0.34f, s * 0.50f, s * 0.38f)
    cubicTo(s * 0.48f, s * 0.34f, s * 0.44f, s * 0.29f, s * 0.36f, s * 0.29f)
    cubicTo(s * 0.18f, s * 0.30f, s * 0.16f, s * 0.52f, s * 0.26f, s * 0.69f)
    close()
  }
  drawPath(body, fill, alpha = alpha)
  drawPath(body, strokeColor, alpha = alpha, style = stroke)

  drawLine(detail, Offset(s * 0.50f, s * 0.38f), Offset(s * 0.50f, s * 0.68f), strokeWidth = thin.width, alpha = alpha)
  drawLine(detail, Offset(s * 0.28f, s * 0.69f), Offset(s * 0.72f, s * 0.69f), strokeWidth = thin.width, alpha = alpha)

  drawRoundRect(
    color = shade,
    topLeft = Offset(s * 0.19f, s * 0.78f),
    size = Size(s * 0.62f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
  )
  drawRoundRect(
    color = strokeColor,
    topLeft = Offset(s * 0.19f, s * 0.78f),
    size = Size(s * 0.62f, s * 0.09f),
    cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
    alpha = alpha,
    style = stroke,
  )
}
