package com.luminachess.coach.ui.board

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.coach.SquareHighlight
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Tactile 120Hz OLED Chessboard with:
 * - Slim outer coordinate frame (a-h, 1-8) with Active Coordinate Illumination
 * - Dimensional shadow-highlighted squares (Emerald / Amber / Crimson / Sapphire)
 * - Coach Spotlight Dimming veil
 * - Translucent explanation arrows & 'See Why' ghost piece animation
 * - Optional 180-deg Black piece rotation for Local PvP Face-to-Face tabletop mode
 */
@Composable
fun LuminaChessBoard(
  board: ChessBoard,
  theme: BoardTheme,
  flipped: Boolean = false,
  selectedSquare: Int? = null,
  legalMoves: List<Move> = emptyList(),
  lastMove: Move? = null,
  inspectedSquare: Int? = null,
  highlights: List<SquareHighlight> = emptyList(),
  arrows: List<BoardArrow> = emptyList(),
  spotlightDimEnabled: Boolean = true,
  ghostMove: Move? = null,
  pendingPromotion: Pair<Int, Int>? = null,
  rotateBlackPiecesForPvp: Boolean = false,
  interactive: Boolean = true,
  framePadding: Dp = 6.dp,
  coordThickness: Dp = 18.dp,
  modifier: Modifier = Modifier,
  onSquareTap: (Int) -> Unit = {},
  onDragMove: (Int, Int) -> Unit = { _, _ -> },
  onPromotionSelect: (PieceType) -> Unit = {},
  onPromotionCancel: () -> Unit = {},
) {
  val haptic = LocalHapticFeedback.current

  // Gentle pulse for Crimson danger shadow highlights
  val infiniteTransition = rememberInfiniteTransition(label = "crimsonPulse")
  val pulseFactor by infiniteTransition.animateFloat(
    initialValue = 0.72f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulseFactor",
  )

  // Drag state
  var dragFromSq by remember { mutableStateOf<Int?>(null) }
  var dragPointer by remember { mutableStateOf<Offset?>(null) }

  // Build map of square -> ShadowColor for fast lookup
  val highlightMap = remember(highlights) {
    highlights.associate { it.square to it.color }
  }
  val legalTargets = remember(legalMoves) {
    legalMoves.associateBy { it.to }
  }

  // Compute active coordinate illuminations (file index 0..7 -> ShadowColor, rank index 0..7 -> ShadowColor)
  val activeFiles = remember(highlightMap, selectedSquare, inspectedSquare) {
    val map = HashMap<Int, ShadowColor>()
    highlightMap.forEach { (sq, color) -> map[SquareUtil.fileOf(sq)] = color }
    selectedSquare?.let { map[SquareUtil.fileOf(it)] = ShadowColor.SAPPHIRE }
    inspectedSquare?.let { map.putIfAbsent(SquareUtil.fileOf(it), ShadowColor.SAPPHIRE) }
    map
  }
  val activeRanks = remember(highlightMap, selectedSquare, inspectedSquare) {
    val map = HashMap<Int, ShadowColor>()
    highlightMap.forEach { (sq, color) -> map[SquareUtil.rankOf(sq)] = color }
    selectedSquare?.let { map[SquareUtil.rankOf(it)] = ShadowColor.SAPPHIRE }
    inspectedSquare?.let { map.putIfAbsent(SquareUtil.rankOf(it), ShadowColor.SAPPHIRE) }
    map
  }

  val ranksOrder = remember(flipped) { if (flipped) (0..7).toList() else (7 downTo 0).toList() }
  val filesOrder = remember(flipped) { if (flipped) (7 downTo 0).toList() else (0..7).toList() }

  val kingInCheckSq = remember(board) {
    if (board.isInCheck(board.sideToMove)) board.findKingSquare(board.sideToMove) else -1
  }

  val hasSpotlight = spotlightDimEnabled && (highlightMap.isNotEmpty() || ghostMove != null)

  Box(
    modifier = modifier
      .aspectRatio(1f)
      .shadow(16.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black, spotColor = Color.Black)
      .clip(RoundedCornerShape(14.dp))
      .background(theme.frameBg)
      .border(1.5.dp, theme.frameBorder, RoundedCornerShape(14.dp))
      .padding(framePadding),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        // Left Rank Coordinate Rail (1-8)
        Column(
          modifier = Modifier
            .width(coordThickness)
            .fillMaxHeight(),
          verticalArrangement = Arrangement.SpaceEvenly,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          for (rank in ranksOrder) {
            val activeShadow = activeRanks[rank]
            val textColor = activeShadow?.let { ShadowPalette.brightAccent(it) } ?: theme.coordDefault
            Text(
              text = "${rank + 1}",
              color = textColor,
              fontSize = 11.sp,
              fontWeight = if (activeShadow != null) FontWeight.ExtraBold else FontWeight.Medium,
              fontFamily = FontFamily.Monospace,
            )
          }
        }

        // Main 8x8 Canvas Grid
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp)),
        ) {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .then(
                if (interactive) {
                  Modifier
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
                            dragFromSq = sq
                            dragPointer = startOffset
                            onSquareTap(sq)
                          }
                        },
                        onDrag = { change, _ ->
                          if (dragFromSq != null) {
                            change.consume()
                            dragPointer = change.position
                          }
                        },
                        onDragEnd = {
                          val from = dragFromSq
                          val ptr = dragPointer
                          dragFromSq = null
                          dragPointer = null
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
                          dragFromSq = null
                          dragPointer = null
                        },
                      )
                    }
                } else Modifier,
              ),
          ) {
            val sqSize = size.width / 8f

            // 1. Draw base 64 squares + subtle last-move tint + spotlight dimming veil
            for (row in 0..7) {
              for (col in 0..7) {
                val sq = screenPosToSquare(col, row, flipped)
                val isLight = (SquareUtil.fileOf(sq) + SquareUtil.rankOf(sq)) % 2 == 1
                val topLeft = Offset(col * sqSize, row * sqSize)

                drawRect(
                  color = if (isLight) theme.lightSquare else theme.darkSquare,
                  topLeft = topLeft,
                  size = Size(sqSize, sqSize),
                )

                // Subtle last-move warmth when no coaching spotlight overrides it
                if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                  drawRect(
                    color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                    topLeft = topLeft,
                    size = Size(sqSize, sqSize),
                  )
                }

                // Selected square soft sapphire tint
                if (sq == selectedSquare) {
                  drawShadowHighlightedSquare(
                    topLeft = topLeft,
                    sqSize = sqSize,
                    shadowColor = ShadowColor.SAPPHIRE,
                    intensity = 0.92f,
                  )
                }

                // King in check radial danger glow
                if (sq == kingInCheckSq) {
                  drawShadowHighlightedSquare(
                    topLeft = topLeft,
                    sqSize = sqSize,
                    shadowColor = ShadowColor.CRIMSON,
                    intensity = pulseFactor,
                  )
                }

                // Spotlight dimming on non-involved squares during Coach explanations
                val isInvolved = highlightMap.containsKey(sq) ||
                  sq == selectedSquare ||
                  sq == inspectedSquare ||
                  sq == ghostMove?.from ||
                  sq == ghostMove?.to
                if (hasSpotlight && !isInvolved) {
                  drawRect(
                    color = Color(0xFF04060B).copy(alpha = 0.40f),
                    topLeft = topLeft,
                    size = Size(sqSize, sqSize),
                  )
                }
              }
            }

            // 2. Draw Dimensional Shadow Highlights (on top of dimming veil so they glow brightly!)
            for ((sq, shadowColor) in highlightMap) {
              val (col, row) = squareToScreenPos(sq, flipped)
              val topLeft = Offset(col * sqSize, row * sqSize)
              val intensity = if (shadowColor == ShadowColor.CRIMSON) pulseFactor else 0.95f
              drawShadowHighlightedSquare(topLeft, sqSize, shadowColor, intensity)
            }

            // Inspected square ring (when tapping an empty square to learn its coordinate)
            if (inspectedSquare != null && !highlightMap.containsKey(inspectedSquare) && inspectedSquare != selectedSquare) {
              val (col, row) = squareToScreenPos(inspectedSquare, flipped)
              drawShadowHighlightedSquare(
                topLeft = Offset(col * sqSize, row * sqSize),
                sqSize = sqSize,
                shadowColor = ShadowColor.SAPPHIRE,
                intensity = 0.72f,
              )
            }

            // 3. Draw Legal Move Dots & Capture Rings
            for ((targetSq, move) in legalTargets) {
              val (col, row) = squareToScreenPos(targetSq, flipped)
              val center = Offset(col * sqSize + sqSize / 2f, row * sqSize + sqSize / 2f)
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

            // 4. Draw Chess Pieces (with optional 'See Why' ghost replay)
            for (row in 0..7) {
              for (col in 0..7) {
                val sq = screenPosToSquare(col, row, flipped)
                if (sq == dragFromSq) continue // Drawn lifted under finger below
                if (ghostMove != null && sq == ghostMove.from) continue
                val piece = board.pieceAt(sq) ?: continue
                val topLeft = Offset(col * sqSize, row * sqSize)
                val rotate = rotateBlackPiecesForPvp && piece.color == PieceColor.BLACK
                drawStauntonPiece(
                  piece = piece,
                  topLeft = topLeft,
                  squareSize = sqSize,
                  rotate180 = rotate,
                )
              }
            }

            // Ghost piece overlay during 'See Why' replay
            if (ghostMove != null) {
              val movingPiece = board.pieceAt(ghostMove.from)
              if (movingPiece != null) {
                val (toCol, toRow) = squareToScreenPos(ghostMove.to, flipped)
                val destTopLeft = Offset(toCol * sqSize, toRow * sqSize)
                drawShadowHighlightedSquare(destTopLeft, sqSize, ShadowColor.CRIMSON, pulseFactor)
                drawStauntonPiece(
                  piece = movingPiece,
                  topLeft = destTopLeft,
                  squareSize = sqSize,
                  alpha = 0.85f,
                  rotate180 = rotateBlackPiecesForPvp && movingPiece.color == PieceColor.BLACK,
                )
              }
            }

            // 5. Draw Smooth Translucent Explanation Arrows
            for (arrow in arrows) {
              drawBoardArrow(arrow, sqSize, flipped)
            }

            // 6. Draw Dragged Piece Elevated Under Finger
            val dFrom = dragFromSq
            val dPtr = dragPointer
            if (dFrom != null && dPtr != null) {
              val draggedPiece = board.pieceAt(dFrom)
              if (draggedPiece != null) {
                drawStauntonPiece(
                  piece = draggedPiece,
                  topLeft = Offset(dPtr.x - sqSize / 2f, dPtr.y - sqSize * 0.62f),
                  squareSize = sqSize,
                  rotate180 = rotateBlackPiecesForPvp && draggedPiece.color == PieceColor.BLACK,
                  lifted = true,
                )
              }
            }
          }

          // Pawn Promotion Modal Overlay
          if (pendingPromotion != null) {
            val promoColor = board.sideToMove
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable { onPromotionCancel() },
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF171C28),
                tonalElevation = 8.dp,
                modifier = Modifier.border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp)),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "Promote Pawn To",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                  )
                  Spacer(Modifier.height(10.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach { pt ->
                      Box(
                        modifier = Modifier
                          .size(56.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .background(Color(0xFF252D3F))
                          .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                          .clickable { onPromotionSelect(pt) },
                      ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                          drawStauntonPiece(
                            piece = Piece(pt, promoColor),
                            topLeft = Offset.Zero,
                            squareSize = size.width,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Bottom File Coordinate Rail (a-h)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(coordThickness),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Spacer(modifier = Modifier.width(coordThickness))
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          for (file in filesOrder) {
            val activeShadow = activeFiles[file]
            val textColor = activeShadow?.let { ShadowPalette.brightAccent(it) } ?: theme.coordDefault
            Text(
              text = SquareUtil.FILES[file].toString(),
              color = textColor,
              fontSize = 11.sp,
              fontWeight = if (activeShadow != null) FontWeight.ExtraBold else FontWeight.Medium,
              fontFamily = FontFamily.Monospace,
            )
          }
        }
      }
    }
  }
}

/**
 * Renders a layered, dimensional shadow highlight on a single square:
 * 1. Soft colored radial vignette glowing inward from edges
 * 2. Subtle ambient depth wash so the piece stays crisp
 * 3. Crisp glowing rim border
 */
private fun DrawScope.drawShadowHighlightedSquare(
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

private fun DrawScope.drawBoardArrow(
  arrow: BoardArrow,
  sqSize: Float,
  flipped: Boolean,
) {
  val (fCol, fRow) = squareToScreenPos(arrow.from, flipped)
  val (tCol, tRow) = squareToScreenPos(arrow.to, flipped)

  val start = Offset(fCol * sqSize + sqSize / 2f, fRow * sqSize + sqSize / 2f)
  val end = Offset(tCol * sqSize + sqSize / 2f, tRow * sqSize + sqSize / 2f)

  val dx = end.x - start.x
  val dy = end.y - start.y
  val dist = hypot(dx, dy)
  if (dist < 1f) return

  val ux = dx / dist
  val uy = dy / dist
  val p1 = Offset(start.x + ux * sqSize * 0.22f, start.y + uy * sqSize * 0.22f)
  val tip = Offset(end.x - ux * sqSize * 0.16f, end.y - uy * sqSize * 0.16f)
  val headLen = sqSize * 0.30f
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

private fun screenPosToSquare(col: Int, row: Int, flipped: Boolean): Int {
  val file = if (flipped) 7 - col else col
  val rank = if (flipped) row else 7 - row
  return SquareUtil.of(file, rank)
}

private fun squareToScreenPos(sq: Int, flipped: Boolean): Pair<Int, Int> {
  val file = SquareUtil.fileOf(sq)
  val rank = SquareUtil.rankOf(sq)
  val col = if (flipped) 7 - file else file
  val row = if (flipped) rank else 7 - rank
  return col to row
}

private fun offsetToSquare(offset: Offset, sqSize: Float, flipped: Boolean): Int? {
  val col = (offset.x / sqSize).toInt()
  val row = (offset.y / sqSize).toInt()
  if (col !in 0..7 || row !in 0..7) return null
  return screenPosToSquare(col, row, flipped)
}
