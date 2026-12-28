package com.luminachess.coach.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.CoachFeedback
import com.luminachess.coach.coach.CoachingIntensity
import com.luminachess.coach.coach.MoveVerdict
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.coach.SquareHighlight
import com.luminachess.coach.ui.board.LuminaChessBoard
import com.luminachess.coach.ui.foldable.DevicePosture
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.ShadowPalette
import com.luminachess.coach.viewmodel.LuminaUiState
import com.luminachess.coach.viewmodel.PlayMode

/**
 * Adaptive Live Coach & Game Screen engineered to maximize chessboard dimensions
 * on the Pixel 11 Pro Fold's 8.0" near-square (2076 x 2152) inner OLED screen.
 */
@Composable
fun PlayCoachScreen(
  state: LuminaUiState,
  foldable: FoldableUiInfo,
  onSquareTap: (Int) -> Unit,
  onDragMove: (Int, Int) -> Unit,
  onPromotionSelect: (PieceType) -> Unit,
  onPromotionCancel: () -> Unit,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onSeeWhy: () -> Unit,
  onToggleCca: () -> Unit,
  onToggleSpotlight: () -> Unit,
  onFlipBoard: () -> Unit,
  onCycleTheme: () -> Unit,
  onIntensityChange: (CoachingIntensity) -> Unit,
  onRestart: () -> Unit,
) {
  val activeHighlights = if (state.ccaRadarActive) {
    state.ccaHighlights
  } else {
    state.coachFeedback?.highlights.orEmpty()
  }
  val activeArrows = if (state.ccaRadarActive) emptyList() else state.coachFeedback?.arrows.orEmpty()

  when (foldable.posture) {
    // Half-Opened 105° Tabletop Mode: Top = Illuminated Board, Hinge Gap, Bottom = Wide Coach Console
    DevicePosture.TABLETOP_HALF_OPEN -> {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        BoxWithConstraints(
          modifier = Modifier
            .weight(0.54f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          val boardDp = minOf(maxWidth - 4.dp, (maxHeight - 52.dp).coerceAtLeast(180.dp))
          BoardWithCompactStrips(
            state = state,
            boardSize = boardDp,
            activeHighlights = activeHighlights,
            activeArrows = activeArrows,
            onSquareTap = onSquareTap,
            onDragMove = onDragMove,
            onPromotionSelect = onPromotionSelect,
            onPromotionCancel = onPromotionCancel,
          )
        }
        Spacer(Modifier.height(12.dp))
        Box(
          modifier = Modifier
            .weight(0.46f)
            .fillMaxWidth(),
        ) {
          WideHorizontalCoachDock(
            state = state,
            onUndo = onUndo,
            onHint = onHint,
            onSeeWhy = onSeeWhy,
            onToggleCca = onToggleCca,
            onToggleSpotlight = onToggleSpotlight,
            onFlipBoard = onFlipBoard,
            onCycleTheme = onCycleTheme,
            onIntensityChange = onIntensityChange,
            onRestart = onRestart,
          )
        }
      }
    }

    // Unfolded 8.0" Inner Screen: Auto-Maximizing Board Geometry Solver!
    // Compares Top-Board + Wide Bottom Coach Dock vs Side-by-Side and picks whichever produces the BIGGEST board!
    DevicePosture.UNFOLDED_FLAT, DevicePosture.BOOK_HALF_OPEN -> {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 8.dp, vertical = 4.dp),
      ) {
        val stripsHeight = 52.dp
        val bottomDockHeight = 178.dp
        val minSidePanelWidth = 276.dp

        val boardIfTopBottom = minOf(
          maxWidth - 4.dp,
          (maxHeight - stripsHeight - bottomDockHeight - 6.dp).coerceAtLeast(240.dp),
        )
        val boardIfSideBySide = minOf(
          (maxHeight - stripsHeight - 4.dp).coerceAtLeast(240.dp),
          (maxWidth - minSidePanelWidth - 12.dp).coerceAtLeast(240.dp),
        )

        // Pick whichever layout yields the strictly larger square chessboard!
        val useSideBySide = boardIfSideBySide > boardIfTopBottom + 16.dp

        if (useSideBySide) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BoardWithCompactStrips(
              state = state,
              boardSize = boardIfSideBySide,
              activeHighlights = activeHighlights,
              activeArrows = activeArrows,
              onSquareTap = onSquareTap,
              onDragMove = onDragMove,
              onPromotionSelect = onPromotionSelect,
              onPromotionCancel = onPromotionCancel,
            )
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
              VerticalCoachStudioPanel(
                state = state,
                scrollable = true,
                onUndo = onUndo,
                onHint = onHint,
                onSeeWhy = onSeeWhy,
                onToggleCca = onToggleCca,
                onToggleSpotlight = onToggleSpotlight,
                onFlipBoard = onFlipBoard,
                onCycleTheme = onCycleTheme,
                onIntensityChange = onIntensityChange,
                onRestart = onRestart,
              )
            }
          }
        } else {
          // Near-Square Pixel 11 Pro Fold Winner: Giant ~600dp+ Board on Top + Full-Width 2-Column Coach Dock Below!
          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            BoardWithCompactStrips(
              state = state,
              boardSize = boardIfTopBottom,
              activeHighlights = activeHighlights,
              activeArrows = activeArrows,
              onSquareTap = onSquareTap,
              onDragMove = onDragMove,
              onPromotionSelect = onPromotionSelect,
              onPromotionCancel = onPromotionCancel,
            )
            Spacer(Modifier.height(6.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            ) {
              WideHorizontalCoachDock(
                state = state,
                onUndo = onUndo,
                onHint = onHint,
                onSeeWhy = onSeeWhy,
                onToggleCca = onToggleCca,
                onToggleSpotlight = onToggleSpotlight,
                onFlipBoard = onFlipBoard,
                onCycleTheme = onCycleTheme,
                onIntensityChange = onIntensityChange,
                onRestart = onRestart,
              )
            }
          }
        }
      }
    }

    // Folded 6.5" Cover Display: Edge-to-Edge Board + Scrollable Coach Card below
    DevicePosture.COMPACT_COVER -> {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val boardDp = (maxWidth - 12.dp).coerceAtLeast(240.dp)
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BoardWithCompactStrips(
            state = state,
            boardSize = boardDp,
            activeHighlights = activeHighlights,
            activeArrows = activeArrows,
            onSquareTap = onSquareTap,
            onDragMove = onDragMove,
            onPromotionSelect = onPromotionSelect,
            onPromotionCancel = onPromotionCancel,
          )
          VerticalCoachStudioPanel(
            state = state,
            scrollable = false,
            onUndo = onUndo,
            onHint = onHint,
            onSeeWhy = onSeeWhy,
            onToggleCca = onToggleCca,
            onToggleSpotlight = onToggleSpotlight,
            onFlipBoard = onFlipBoard,
            onCycleTheme = onCycleTheme,
            onIntensityChange = onIntensityChange,
            onRestart = onRestart,
          )
        }
      }
    }
  }
}

@Composable
private fun BoardWithCompactStrips(
  state: LuminaUiState,
  boardSize: Dp,
  activeHighlights: List<SquareHighlight>,
  activeArrows: List<BoardArrow>,
  onSquareTap: (Int) -> Unit,
  onDragMove: (Int, Int) -> Unit,
  onPromotionSelect: (PieceType) -> Unit,
  onPromotionCancel: () -> Unit,
) {
  val opponentTitle = when (state.playMode) {
    PlayMode.GUIDED_LESSON -> {
      val ch = state.activeChapter
      if (ch != null) "Maia-3 · Lesson ${ch.chapterNumber}: ${ch.title} (~${ch.sparringElo.toInt()})" else "Maia-3 Sparring"
    }
    PlayMode.FREE_PLAY -> "Lv ${state.selectedLevel.level}: ${state.selectedLevel.name} (${state.selectedLevel.eloLabel})"
    PlayMode.LOCAL_PVP -> "Black"
  }

  val topIsBlack = !state.boardFlipped
  val topCaptures = if (topIsBlack) state.blackCaptures else state.whiteCaptures
  val bottomCaptures = if (topIsBlack) state.whiteCaptures else state.blackCaptures

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.width(boardSize),
  ) {
    // Ultra-slim Top Opponent Strip (26dp)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(26.dp)
        .padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color(0xFF1D2942)),
          contentAlignment = Alignment.Center,
        ) {
          Text("AI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
        }
        Text(
          text = opponentTitle,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (state.isAiThinking) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
          CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Color(0xFF60A5FA))
          Text("Maia...", fontSize = 11.sp, color = Color(0xFF93C5FD))
        }
      } else {
        CapturesBadge(captures = topCaptures)
      }
    }

    // Maximized Shadow-Highlighted Chessboard
    LuminaChessBoard(
      board = state.board,
      theme = state.boardTheme,
      flipped = state.boardFlipped,
      selectedSquare = state.selectedSquare,
      legalMoves = state.legalMovesForSelected,
      lastMove = state.lastMove,
      inspectedSquare = state.inspectedSquare,
      highlights = activeHighlights,
      arrows = activeArrows,
      spotlightDimEnabled = state.spotlightDimEnabled,
      ghostMove = state.ghostMoveActive,
      pendingPromotion = state.pendingPromotion,
      framePadding = 5.dp,
      coordThickness = 16.dp,
      modifier = Modifier.size(boardSize),
      onSquareTap = onSquareTap,
      onDragMove = onDragMove,
      onPromotionSelect = onPromotionSelect,
      onPromotionCancel = onPromotionCancel,
    )

    // Ultra-slim Bottom Player Strip (26dp)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(26.dp)
        .padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
          modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color(0xFF0E3A28)),
          contentAlignment = Alignment.Center,
        ) {
          Text("YOU", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6EE7B7))
        }
        val inspectedText = state.inspectedSquare?.let { "Sq ${SquareUtil.toAlgebraic(it)}" }
          ?: if (state.board.sideToMove == state.playerColor) "Your turn" else "Waiting..."
        Text(
          text = "You (${if (state.playerColor == PieceColor.WHITE) "White" else "Black"}) · $inspectedText",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Medium,
          color = Color(0xFFD1D5DB),
        )
      }
      CapturesBadge(captures = bottomCaptures)
    }
  }
}

/**
 * Full-width 2-column horizontal Coach Console tailored for Pixel 11 Pro Fold's
 * unfolded 8.0" inner display—maximizing vertical room for a giant chessboard above!
 */
@Composable
private fun WideHorizontalCoachDock(
  state: LuminaUiState,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onSeeWhy: () -> Unit,
  onToggleCca: () -> Unit,
  onToggleSpotlight: () -> Unit,
  onFlipBoard: () -> Unit,
  onCycleTheme: () -> Unit,
  onIntensityChange: (CoachingIntensity) -> Unit,
  onRestart: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxSize(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Left 60%: Live Coach Explanation Card (or Game Over Banner)
    Box(
      modifier = Modifier
        .weight(1.45f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState()),
    ) {
      if (state.board.isGameOver()) {
        GameOverCard(state = state, onRestart = onRestart)
      } else {
        CoachFeedbackCard(
          feedback = state.coachFeedback,
          ghostCaption = state.ghostCaption,
          ccaRadarActive = state.ccaRadarActive,
          compact = true,
          onSeeWhy = onSeeWhy,
          onTryAgain = onUndo,
        )
      }
    }

    // Right 40%: Compact Control Deck (Hint, CCA, Undo, Spotlight, Theme, Guidance, Moves)
    Column(
      modifier = Modifier
        .weight(0.95f)
        .fillMaxHeight()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ActionChipButton(Icons.Rounded.Lightbulb, "Hint", Color(0xFFFBBF24), false, onHint, Modifier.weight(1f), compact = true)
        ActionChipButton(Icons.Rounded.Shield, if (state.ccaRadarActive) "CCA ON" else "CCA", Color(0xFF34D399), state.ccaRadarActive, onToggleCca, Modifier.weight(1f), compact = true)
        ActionChipButton(Icons.AutoMirrored.Rounded.Undo, "Undo", Color(0xFF93C5FD), false, onUndo, Modifier.weight(1f), compact = true)
      }

      // Utility Strip: Spotlight + Theme + Flip + Restart
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF131722),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color(0xFF232B3D), RoundedCornerShape(10.dp)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 3.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable { onToggleSpotlight() }
              .padding(horizontal = 6.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = if (state.spotlightDimEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
              contentDescription = null,
              tint = if (state.spotlightDimEnabled) Color(0xFF34D399) else Color(0xFF6B7280),
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(if (state.spotlightDimEnabled) "Spot" else "Off", fontSize = 10.5.sp, color = Color.White)
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable { onCycleTheme() }
              .padding(horizontal = 6.dp, vertical = 4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(state.boardTheme.darkSquare)
                .border(1.dp, state.boardTheme.lightSquare, CircleShape),
            )
            Spacer(Modifier.width(4.dp))
            Text("Theme", fontSize = 10.5.sp, color = Color(0xFFD1D5DB))
          }

          Row {
            IconButton(onClick = onFlipBoard, modifier = Modifier.size(28.dp)) {
              Icon(Icons.Rounded.SwapVert, contentDescription = "Flip", tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onRestart, modifier = Modifier.size(28.dp)) {
              Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      // Guidance Mode Pill Row
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        CoachingIntensity.entries.forEach { mode ->
          val active = state.coachingIntensity == mode
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (active) Color(0xFF1E3A5F) else Color(0xFF161C29),
            modifier = Modifier
              .weight(1f)
              .border(1.dp, if (active) Color(0xFF60A5FA) else Color(0xFF232B3D), RoundedCornerShape(8.dp))
              .clickable { onIntensityChange(mode) },
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 5.dp, horizontal = 3.dp)) {
              Text(
                text = when (mode) {
                  CoachingIntensity.FULL_GUIDE -> "Full"
                  CoachingIntensity.SMART_COACH -> "Smart"
                  CoachingIntensity.POST_GAME_ONLY -> "Quiet"
                },
                fontSize = 10.5.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color.White else Color(0xFF9CA3AF),
              )
            }
          }
        }
      }

      // Compact Move History Strip
      if (state.moveSanHistory.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFF11151F),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF1F2738), RoundedCornerShape(8.dp)),
        ) {
          Row(
            modifier = Modifier
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            state.moveSanHistory.chunked(2).forEachIndexed { idx, pair ->
              Text(
                text = "${idx + 1}.${pair.joinToString(" ")}",
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFCBD5E1),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VerticalCoachStudioPanel(
  state: LuminaUiState,
  scrollable: Boolean = true,
  onUndo: () -> Unit,
  onHint: () -> Unit,
  onSeeWhy: () -> Unit,
  onToggleCca: () -> Unit,
  onToggleSpotlight: () -> Unit,
  onFlipBoard: () -> Unit,
  onCycleTheme: () -> Unit,
  onIntensityChange: (CoachingIntensity) -> Unit,
  onRestart: () -> Unit,
) {
  val colModifier = if (scrollable) {
    Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
  } else {
    Modifier.fillMaxWidth()
  }

  Column(
    modifier = colModifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (state.board.isGameOver()) {
      GameOverCard(state = state, onRestart = onRestart)
    }

    CoachFeedbackCard(
      feedback = state.coachFeedback,
      ghostCaption = state.ghostCaption,
      ccaRadarActive = state.ccaRadarActive,
      compact = false,
      onSeeWhy = onSeeWhy,
      onTryAgain = onUndo,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ActionChipButton(Icons.Rounded.Lightbulb, "Hint", Color(0xFFFBBF24), false, onHint, Modifier.weight(1f))
      ActionChipButton(Icons.Rounded.Shield, if (state.ccaRadarActive) "CCA: ON" else "CCA Scan", Color(0xFF34D399), state.ccaRadarActive, onToggleCca, Modifier.weight(1f))
      ActionChipButton(Icons.AutoMirrored.Rounded.Undo, "Undo", Color(0xFF93C5FD), false, onUndo, Modifier.weight(1f))
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFF131722),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF232B3D), RoundedCornerShape(14.dp)),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggleSpotlight() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
          Icon(
            imageVector = if (state.spotlightDimEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
            contentDescription = null,
            tint = if (state.spotlightDimEnabled) Color(0xFF34D399) else Color(0xFF6B7280),
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = if (state.spotlightDimEnabled) "Spotlight ON" else "Spotlight OFF",
            fontSize = 11.sp,
            color = if (state.spotlightDimEnabled) Color.White else Color(0xFF9CA3AF),
            fontWeight = FontWeight.Medium,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCycleTheme() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
          Box(
            modifier = Modifier
              .size(14.dp)
              .clip(CircleShape)
              .background(state.boardTheme.darkSquare)
              .border(1.dp, state.boardTheme.lightSquare, CircleShape),
          )
          Spacer(Modifier.width(5.dp))
          Text(state.boardTheme.displayName, fontSize = 11.sp, color = Color(0xFFD1D5DB))
        }

        Row {
          IconButton(onClick = onFlipBoard, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.SwapVert, contentDescription = "Flip Board", tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = onRestart, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFF131722),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF232B3D), RoundedCornerShape(14.dp)),
    ) {
      Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Coaching Guidance", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF9CA3AF))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          CoachingIntensity.entries.forEach { mode ->
            val active = state.coachingIntensity == mode
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (active) Color(0xFF1E3A5F) else Color(0xFF1A202E),
              modifier = Modifier
                .weight(1f)
                .border(1.dp, if (active) Color(0xFF60A5FA) else Color.Transparent, RoundedCornerShape(8.dp))
                .clickable { onIntensityChange(mode) },
            ) {
              Text(
                text = mode.title,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color.White else Color(0xFF9CA3AF),
                modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    if (state.moveSanHistory.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF11151F),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color(0xFF1F2738), RoundedCornerShape(12.dp)),
      ) {
        Row(
          modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          state.moveSanHistory.chunked(2).forEachIndexed { idx, pair ->
            Text(
              text = "${idx + 1}. ${pair.joinToString(" ")}",
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = Color(0xFFCBD5E1),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GameOverCard(
  state: LuminaUiState,
  onRestart: () -> Unit,
) {
  val status = state.board.gameStatus()
  val bannerTitle = when (status) {
    GameStatus.CHECKMATE -> if (state.board.sideToMove != state.playerColor) "Victory — Checkmate!" else "Checkmate — Good Effort!"
    GameStatus.STALEMATE -> "Draw by Stalemate"
    else -> "Draw"
  }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFF0E3A28),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(14.dp)),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(bannerTitle, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.White)
        Text("Tap Play Again to keep practicing.", fontSize = 11.5.sp, color = Color(0xFFA7F3D0))
      }
      Button(
        onClick = onRestart,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
        shape = RoundedCornerShape(10.dp),
      ) {
        Text("Play Again", color = Color(0xFF042214), fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun CoachFeedbackCard(
  feedback: CoachFeedback?,
  ghostCaption: String?,
  ccaRadarActive: Boolean,
  compact: Boolean,
  onSeeWhy: () -> Unit,
  onTryAgain: () -> Unit,
) {
  val pad = if (compact) 11.dp else 14.dp

  if (ccaRadarActive) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFF0E2420),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.5.dp, Color(0xFF34D399).copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
    ) {
      Column(modifier = Modifier.padding(pad), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("CCA Blunder-Check Radar Active", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF6EE7B7))
        Text(
          text = "Crimson shadows flag your undefended pieces. Emerald shadows highlight enemy pieces you can capture for free!",
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = Color(0xFFE5E7EB),
        )
      }
    }
    return
  }

  if (feedback == null) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFF131722),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF232B3D), RoundedCornerShape(14.dp)),
    ) {
      Column(modifier = Modifier.padding(pad)) {
        Text("Live Chess Coach Ready", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        Spacer(Modifier.height(3.dp))
        Text(
          text = "Make a move on the board! I'll shadow-highlight great plays, blunders, and exact tactical rays.",
          fontSize = 12.sp,
          color = Color(0xFF9CA3AF),
          lineHeight = 17.sp,
        )
      }
    }
    return
  }

  val semanticColor = when (feedback.verdict) {
    MoveVerdict.BRILLIANT, MoveVerdict.GREAT, MoveVerdict.GOOD -> ShadowColor.EMERALD
    MoveVerdict.INACCURACY -> ShadowColor.AMBER
    MoveVerdict.MISTAKE, MoveVerdict.BLUNDER -> ShadowColor.CRIMSON
    MoveVerdict.LESSON_TIP -> ShadowColor.SAPPHIRE
  }
  val accent = ShadowPalette.brightAccent(semanticColor)
  val bg = ShadowPalette.cardBg(semanticColor)

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bg,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
  ) {
    Column(modifier = Modifier.padding(pad)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(if (compact) 24.dp else 28.dp)
              .clip(CircleShape)
              .background(accent),
            contentAlignment = Alignment.Center,
          ) {
            Text(feedback.verdict.badgeSymbol, fontWeight = FontWeight.Black, fontSize = if (compact) 12.sp else 14.sp, color = Color(0xFF0A0D12))
          }
          Column {
            Text(feedback.verdict.label, fontWeight = FontWeight.Bold, fontSize = if (compact) 13.sp else 14.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
              text = "${feedback.moveSan} · ${feedback.evalLabel}",
              fontSize = 10.5.sp,
              fontFamily = FontFamily.Monospace,
              color = accent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = accent.copy(alpha = 0.16f),
          modifier = Modifier.border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
        ) {
          Text(
            text = feedback.conceptTag,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          )
        }
      }

      Spacer(Modifier.height(6.dp))

      Text(
        text = ghostCaption ?: feedback.explanation,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = if (ghostCaption != null) Color(0xFFFDE68A) else Color(0xFFF3F4F6),
        fontWeight = if (ghostCaption != null) FontWeight.SemiBold else FontWeight.Normal,
      )

      val labeled = feedback.highlights.mapNotNull { hl -> hl.legendLabel?.let { hl.color to it } }
      val hasReplay = feedback.ghostSteps.isNotEmpty() || feedback.betterMove != null
      if (labeled.isNotEmpty() || hasReplay || feedback.canTryAgain) {
        Spacer(Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (hasReplay) {
            Button(
              onClick = onSeeWhy,
              colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f)),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.height(30.dp),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
              Spacer(Modifier.width(3.dp))
              Text("See Why", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
          }
          if (feedback.canTryAgain) {
            OutlinedButton(
              onClick = onTryAgain,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.height(30.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
              Spacer(Modifier.width(3.dp))
              Text("Try Again", fontSize = 11.sp, color = Color.White)
            }
          }
          if (labeled.isNotEmpty()) {
            Row(
              modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              labeled.forEach { (col, label) ->
                val chipAccent = ShadowPalette.brightAccent(col)
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = Color.Black.copy(alpha = 0.28f),
                  modifier = Modifier.border(1.dp, chipAccent.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                ) {
                  Text(label, fontSize = 10.sp, color = chipAccent, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActionChipButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accent: Color,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (active) accent.copy(alpha = 0.22f) else Color(0xFF161C29),
    modifier = modifier
      .border(1.dp, if (active) accent else Color(0xFF283247), RoundedCornerShape(10.dp))
      .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(vertical = if (compact) 7.dp else 10.dp, horizontal = 6.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(if (compact) 14.dp else 16.dp))
      Spacer(Modifier.width(4.dp))
      Text(label, fontSize = if (compact) 11.sp else 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
    }
  }
}

@Composable
private fun CapturesBadge(captures: List<PieceType>) {
  if (captures.isEmpty()) return
  val text = captures.sortedByDescending { it.points }.joinToString("") {
    when (it) {
      PieceType.QUEEN -> "♛"
      PieceType.ROOK -> "♜"
      PieceType.BISHOP -> "♝"
      PieceType.KNIGHT -> "♞"
      PieceType.PAWN -> "♟"
      PieceType.KING -> ""
    }
  }
  Text(text = text, fontSize = 11.5.sp, color = Color(0xFF9CA3AF))
}
