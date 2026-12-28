package com.luminachess.coach.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotationAlt
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.ui.board.LuminaChessBoard
import com.luminachess.coach.viewmodel.LuminaUiState

/**
 * Dedicated Local PvP Tabletop Screen engineered specifically for the
 * Google Pixel 11 Pro Fold's 8.0" near-square (2076 x 2152) inner OLED screen.
 *
 * - Enters immersive full-screen mode (hides system bars) so the board fills ~92-95% of the display.
 * - Optional 180-deg Face-to-Face Tabletop Mode rotates Black's pieces & top indicator
 *   so two players can set the unfolded Pixel Fold flat between them like a real board.
 * - Ultra-slim player/control bars guarantee maximum square size with crisp a-h / 1-8 grid labels.
 */
@Composable
fun LocalPvpScreen(
  state: LuminaUiState,
  onSquareTap: (Int) -> Unit,
  onDragMove: (Int, Int) -> Unit,
  onPromotionSelect: (PieceType) -> Unit,
  onPromotionCancel: () -> Unit,
  onUndo: () -> Unit,
  onToggleFaceToFace: () -> Unit,
  onCycleTheme: () -> Unit,
  onRestart: () -> Unit,
  onExitPvp: () -> Unit,
) {
  // Enable immersive full-screen mode while in Local PvP so the board fills nearly every pixel!
  val view = LocalView.current
  DisposableEffect(view) {
    val window = (view.context as? Activity)?.window
    val controller = window?.let { WindowCompat.getInsetsController(it, view) }
    controller?.apply {
      systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      hide(WindowInsetsCompat.Type.systemBars())
    }
    onDispose {
      controller?.show(WindowInsetsCompat.Type.systemBars())
    }
  }

  val status = state.board.gameStatus()
  val isBlackTurn = state.board.sideToMove == PieceColor.BLACK

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF07090E))
      .padding(horizontal = 4.dp, vertical = 4.dp),
  ) {
    // Reserve only razor-thin 34dp top & bottom strips so the square board expands to fill nearly all of the inner screen!
    val stripHeight = 34.dp
    val availableBoardHeight = (maxHeight - stripHeight * 2 - 8.dp).coerceAtLeast(240.dp)
    val boardSize = minOf(maxWidth - 4.dp, availableBoardHeight)

    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // TOP STRIP — Black Player (rotated 180° in Face-to-Face mode so Black reads it upright!)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(stripHeight)
          .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.rotate(if (state.pvpFaceToFace) 180f else 0f),
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(if (isBlackTurn && !state.board.isGameOver()) Color(0xFF34D399) else Color(0xFF374151)),
          )
          Text(
            text = if (isBlackTurn && !state.board.isGameOver()) "BLACK'S TURN" else "Black",
            fontSize = 12.sp,
            fontWeight = if (isBlackTurn) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isBlackTurn) Color(0xFF6EE7B7) else Color(0xFF9CA3AF),
          )
          if (state.blackCaptures.isNotEmpty()) {
            Text(
              text = state.blackCaptures.sortedByDescending { it.points }.joinToString("") { pieceSymbol(it) },
              fontSize = 12.sp,
              color = Color(0xFFD1D5DB),
            )
          }
        }

        // Minimal translucent utility pills tucked neatly in the top-right margin
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PvpMiniPill(
            icon = Icons.Rounded.ScreenRotationAlt,
            label = if (state.pvpFaceToFace) "Face-to-Face" else "Upright",
            active = state.pvpFaceToFace,
            onClick = onToggleFaceToFace,
          )
          PvpMiniPill(
            icon = Icons.Rounded.Palette,
            label = null,
            active = false,
            onClick = onCycleTheme,
          )
        }
      }

      // CENTER — FULL-CANVAS PIXEL 11 PRO FOLD CHESSBOARD
      Box(
        modifier = Modifier.size(boardSize),
        contentAlignment = Alignment.Center,
      ) {
        LuminaChessBoard(
          board = state.board,
          theme = state.boardTheme,
          flipped = false,
          selectedSquare = state.selectedSquare,
          legalMoves = state.legalMovesForSelected,
          lastMove = state.lastMove,
          inspectedSquare = state.inspectedSquare,
          highlights = emptyList(),
          arrows = emptyList(),
          spotlightDimEnabled = false,
          pendingPromotion = state.pendingPromotion,
          rotateBlackPiecesForPvp = state.pvpFaceToFace,
          framePadding = 4.dp,
          coordThickness = 15.dp,
          modifier = Modifier.fillMaxSize(),
          onSquareTap = onSquareTap,
          onDragMove = onDragMove,
          onPromotionSelect = onPromotionSelect,
          onPromotionCancel = onPromotionCancel,
        )

        // Centered Game Over Pill Overlay (only when match concludes)
        if (state.board.isGameOver()) {
          val msg = when (status) {
            GameStatus.CHECKMATE -> if (isBlackTurn) "White Wins by Checkmate!" else "Black Wins by Checkmate!"
            GameStatus.STALEMATE -> "Draw — Stalemate"
            else -> "Draw"
          }
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xEE111827),
            modifier = Modifier.border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(18.dp)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(msg, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.White)
              Spacer(Modifier.height(10.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color(0xFF10B981),
                  modifier = Modifier.clickable { onRestart() },
                ) {
                  Text(
                    "Rematch",
                    color = Color(0xFF042214),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                  )
                }
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color(0xFF1F2937),
                  modifier = Modifier.clickable { onExitPvp() },
                ) {
                  Text(
                    "Exit PvP",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }
        }
      }

      // BOTTOM STRIP — White Player + Minimal Controls
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(stripHeight)
          .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(if (!isBlackTurn && !state.board.isGameOver()) Color(0xFF34D399) else Color(0xFF374151)),
          )
          Text(
            text = if (!isBlackTurn && !state.board.isGameOver()) "WHITE'S TURN" else "White",
            fontSize = 12.sp,
            fontWeight = if (!isBlackTurn) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (!isBlackTurn) Color(0xFF6EE7B7) else Color(0xFF9CA3AF),
          )
          if (state.whiteCaptures.isNotEmpty()) {
            Text(
              text = state.whiteCaptures.sortedByDescending { it.points }.joinToString("") { pieceSymbol(it) },
              fontSize = 12.sp,
              color = Color(0xFFD1D5DB),
            )
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PvpMiniPill(icon = Icons.AutoMirrored.Rounded.Undo, label = "Undo", active = false, onClick = onUndo)
          PvpMiniPill(icon = Icons.Rounded.Refresh, label = null, active = false, onClick = onRestart)
          PvpMiniPill(icon = Icons.AutoMirrored.Rounded.ExitToApp, label = "Exit", active = false, onClick = onExitPvp)
        }
      }
    }
  }
}

@Composable
private fun PvpMiniPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String?,
  active: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = if (active) Color(0xFF0E3A28) else Color(0xFF151B27),
    modifier = Modifier
      .border(1.dp, if (active) Color(0xFF34D399).copy(alpha = 0.6f) else Color(0xFF283144), RoundedCornerShape(20.dp))
      .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (active) Color(0xFF6EE7B7) else Color(0xFFD1D5DB),
        modifier = Modifier.size(14.dp),
      )
      if (label != null) {
        Text(
          text = label,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = if (active) Color(0xFF6EE7B7) else Color(0xFFE5E7EB),
        )
      }
    }
  }
}

private fun pieceSymbol(type: PieceType): String = when (type) {
  PieceType.QUEEN -> "♛"
  PieceType.ROOK -> "♜"
  PieceType.BISHOP -> "♝"
  PieceType.KNIGHT -> "♞"
  PieceType.PAWN -> "♟"
  PieceType.KING -> ""
}
