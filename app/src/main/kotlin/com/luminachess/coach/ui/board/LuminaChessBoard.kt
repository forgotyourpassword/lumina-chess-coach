package com.luminachess.coach.ui.board

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.coach.SquareHighlight
import com.luminachess.coach.ui.lesson.rememberReducedMotion
import com.luminachess.coach.ui.theme.BoardTheme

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

  // Gentle pulse for Crimson danger shadow highlights, held still when system animations are off
  val pulse: State<Float> = if (rememberReducedMotion()) {
    remember { mutableFloatStateOf(1f) }
  } else {
    rememberInfiniteTransition(label = "crimsonPulse").animateFloat(
      initialValue = 0.72f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse,
      ),
      label = "pulseFactor",
    )
  }
  val pulseFactor by pulse

  // Drag state
  val drag = remember { BoardDragState() }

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

  val kingInCheckSq = remember(board) {
    if (board.isInCheck(board.sideToMove)) board.findKingSquare(board.sideToMove) else -1
  }

  val hasSpotlight = spotlightDimEnabled && (highlightMap.isNotEmpty() || ghostMove != null)

  BoardFrame(
    theme = theme,
    flipped = flipped,
    modifier = modifier,
    framePadding = framePadding,
    coordThickness = coordThickness,
    activeFiles = activeFiles,
    activeRanks = activeRanks,
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .then(
          if (interactive) {
            Modifier.boardGestures(flipped, board, drag, haptic, onSquareTap, onDragMove)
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
      drawLegalTargets(legalTargets, sqSize, flipped)

      // 4. Draw Chess Pieces (with optional 'See Why' ghost replay)
      for (row in 0..7) {
        for (col in 0..7) {
          val sq = screenPosToSquare(col, row, flipped)
          if (sq == drag.from) continue // Drawn lifted under finger below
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
      val dFrom = drag.from
      val dPtr = drag.pointer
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
      PromotionOverlay(board.sideToMove, onPromotionSelect, onPromotionCancel)
    }
  }
}
