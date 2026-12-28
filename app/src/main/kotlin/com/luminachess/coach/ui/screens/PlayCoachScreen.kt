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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.automirrored.rounded.Undo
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.CoachFeedback
import com.luminachess.coach.coach.CoachingIntensity
import com.luminachess.coach.coach.MoveVerdict
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.board.LuminaChessBoard
import com.luminachess.coach.ui.foldable.DevicePosture
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette
import com.luminachess.coach.viewmodel.LuminaUiState
import com.luminachess.coach.viewmodel.PlayMode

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
    // Pixel 11 Pro Fold Half-Opened Tabletop Mode: Top = Illuminated Board, Bottom = Coach Console
    DevicePosture.TABLETOP_HALF_OPEN -> {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .weight(0.52f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          BoardWithPlayerStrips(
            state = state,
            activeHighlights = activeHighlights,
            activeArrows = activeArrows,
            compactStrips = true,
            onSquareTap = onSquareTap,
            onDragMove = onDragMove,
            onPromotionSelect = onPromotionSelect,
            onPromotionCancel = onPromotionCancel,
          )
        }
        // Hinge safety gap
        Spacer(Modifier.height(14.dp))
        Box(
          modifier = Modifier
            .weight(0.48f)
            .fillMaxWidth(),
        ) {
          CoachStudioPanel(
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

    // Pixel 11 Pro Fold Unfolded 8.0" Inner Display: Side-by-Side Studio!
    DevicePosture.UNFOLDED_FLAT, DevicePosture.BOOK_HALF_OPEN -> {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .weight(1.22f)
            .fillMaxHeight(),
          contentAlignment = Alignment.Center,
        ) {
          BoardWithPlayerStrips(
            state = state,
            activeHighlights = activeHighlights,
            activeArrows = activeArrows,
            compactStrips = false,
            onSquareTap = onSquareTap,
            onDragMove = onDragMove,
            onPromotionSelect = onPromotionSelect,
            onPromotionCancel = onPromotionCancel,
          )
        }
        Box(
          modifier = Modifier
            .weight(0.88f)
            .fillMaxHeight(),
        ) {
          CoachStudioPanel(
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

    // Folded 6.5" Cover Display: Edge-to-Edge Board + Scrollable Coach Card below
    DevicePosture.COMPACT_COVER -> {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        BoardWithPlayerStrips(
          state = state,
          activeHighlights = activeHighlights,
          activeArrows = activeArrows,
          compactStrips = true,
          onSquareTap = onSquareTap,
          onDragMove = onDragMove,
          onPromotionSelect = onPromotionSelect,
          onPromotionCancel = onPromotionCancel,
        )
        CoachStudioPanel(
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

@Composable
private fun BoardWithPlayerStrips(
  state: LuminaUiState,
  activeHighlights: List<com.luminachess.coach.coach.SquareHighlight>,
  activeArrows: List<com.luminachess.coach.coach.BoardArrow>,
  compactStrips: Boolean,
  onSquareTap: (Int) -> Unit,
  onDragMove: (Int, Int) -> Unit,
  onPromotionSelect: (PieceType) -> Unit,
  onPromotionCancel: () -> Unit,
) {
  val opponentTitle = when (state.playMode) {
    PlayMode.GUIDED_LESSON -> {
      val ch = state.activeChapter
      if (ch != null) "Maia-3 · Ch. ${ch.chapterNumber} (~${ch.sparringElo.toInt()} Elo)" else "Maia-3 Sparring"
    }
    PlayMode.FREE_PLAY -> "Lv ${state.selectedLevel.level}: ${state.selectedLevel.name} (${state.selectedLevel.eloLabel})"
    PlayMode.LOCAL_PVP -> "Black"
  }

  val topIsBlack = !state.boardFlipped
  val topCaptures = if (topIsBlack) state.blackCaptures else state.whiteCaptures
  val bottomCaptures = if (topIsBlack) state.whiteCaptures else state.blackCaptures

  BoxWithConstraints(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = Alignment.Center,
  ) {
    val maxBoardDp = if (maxHeight.value.isFinite() && maxHeight > 120.dp) {
      minOf(maxWidth, maxHeight - (if (compactStrips) 66.dp else 88.dp))
    } else {
      maxWidth
    }.coerceAtLeast(220.dp)

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.width(maxBoardDp),
    ) {
      // Top Player Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = if (compactStrips) 3.dp else 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(Color(0xFF1D2942)),
            contentAlignment = Alignment.Center,
          ) {
            Text("AI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
          }
          Text(
            text = opponentTitle,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (state.isAiThinking) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp, color = Color(0xFF60A5FA))
            Text("Maia thinking...", fontSize = 11.sp, color = Color(0xFF93C5FD))
          }
        } else {
          CapturesBadge(captures = topCaptures)
        }
      }

      // Main Shadow-Highlighted Chessboard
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
        modifier = Modifier.size(maxBoardDp),
        onSquareTap = onSquareTap,
        onDragMove = onDragMove,
        onPromotionSelect = onPromotionSelect,
        onPromotionCancel = onPromotionCancel,
      )

      // Bottom Player Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp, vertical = if (compactStrips) 3.dp else 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(Color(0xFF0E3A28)),
            contentAlignment = Alignment.Center,
          ) {
            Text("YOU", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF6EE7B7))
          }
          val inspectedText = state.inspectedSquare?.let { "Square ${SquareUtil.toAlgebraic(it)}" }
            ?: if (state.board.sideToMove == state.playerColor) "Your turn" else "Waiting..."
          Text(
            text = "You (${if (state.playerColor == PieceColor.WHITE) "White" else "Black"}) · $inspectedText",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFFD1D5DB),
          )
        }
        CapturesBadge(captures = bottomCaptures)
      }
    }
  }
}

@Composable
private fun CoachStudioPanel(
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
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Game Over Banner
    val status = state.board.gameStatus()
    if (state.board.isGameOver()) {
      val bannerTitle = when (status) {
        GameStatus.CHECKMATE -> if (state.board.sideToMove != state.playerColor) "Victory — Checkmate!" else "Checkmate — Good Effort!"
        GameStatus.STALEMATE -> "Draw by Stalemate"
        else -> "Draw"
      }
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E3A28),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp)),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(bannerTitle, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.White)
            Text("Tap Play Again to keep practicing.", fontSize = 12.sp, color = Color(0xFFA7F3D0))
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

    // Live Coach Explanation Card
    CoachFeedbackCard(
      feedback = state.coachFeedback,
      ghostCaption = state.ghostCaption,
      ccaRadarActive = state.ccaRadarActive,
      onSeeWhy = onSeeWhy,
      onTryAgain = onUndo,
    )

    // Primary Interactive Coaching Controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ActionChipButton(
        icon = Icons.Rounded.Lightbulb,
        label = "Hint",
        accent = Color(0xFFFBBF24),
        active = false,
        onClick = onHint,
        modifier = Modifier.weight(1f),
      )
      ActionChipButton(
        icon = Icons.Rounded.Shield,
        label = if (state.ccaRadarActive) "CCA: ON" else "CCA Scan",
        accent = Color(0xFF34D399),
        active = state.ccaRadarActive,
        onClick = onToggleCca,
        modifier = Modifier.weight(1f),
      )
      ActionChipButton(
        icon = Icons.AutoMirrored.Rounded.Undo,
        label = "Undo",
        accent = Color(0xFF93C5FD),
        active = false,
        onClick = onUndo,
        modifier = Modifier.weight(1f),
      )
    }

    // Visual & Board Utility Strip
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
        // Spotlight Toggle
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

        // Theme Cycle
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

    // Coaching Intensity Selector ("Training Wheels")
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

    // Move History Strip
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
private fun CoachFeedbackCard(
  feedback: CoachFeedback?,
  ghostCaption: String?,
  ccaRadarActive: Boolean,
  onSeeWhy: () -> Unit,
  onTryAgain: () -> Unit,
) {
  if (ccaRadarActive) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF0E2420),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.5.dp, Color(0xFF34D399).copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("CCA Blunder-Check Radar Active", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF6EE7B7))
        Text(
          text = "Crimson shadows highlight your pieces that need protection. Emerald shadows highlight opponent pieces you can capture for free!",
          fontSize = 12.sp,
          lineHeight = 18.sp,
          color = Color(0xFFE5E7EB),
        )
      }
    }
    return
  }

  if (feedback == null) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF131722),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF232B3D), RoundedCornerShape(16.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Text("Live Chess Coach Ready", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Text(
          text = "Make a move on the board! I'll explain why your move was strong or risky and shadow-highlight the key squares.",
          fontSize = 12.sp,
          color = Color(0xFF9CA3AF),
          lineHeight = 18.sp,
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
    shape = RoundedCornerShape(16.dp),
    color = bg,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(accent),
            contentAlignment = Alignment.Center,
          ) {
            Text(feedback.verdict.badgeSymbol, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF0A0D12))
          }
          Column {
            Text(feedback.verdict.label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
            Text(
              text = "${feedback.moveSan} · ${feedback.evalLabel}",
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = accent,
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      Text(
        text = ghostCaption ?: feedback.explanation,
        fontSize = 12.5.sp,
        lineHeight = 18.5.sp,
        color = if (ghostCaption != null) Color(0xFFFDE68A) else Color(0xFFF3F4F6),
        fontWeight = if (ghostCaption != null) FontWeight.SemiBold else FontWeight.Normal,
      )

      // Shadow Highlight Legend Chips
      val labeled = feedback.highlights.mapNotNull { hl -> hl.legendLabel?.let { hl.color to it } }
      if (labeled.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          labeled.forEach { (col, label) ->
            val chipAccent = ShadowPalette.brightAccent(col)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color.Black.copy(alpha = 0.28f),
              modifier = Modifier.border(1.dp, chipAccent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
            ) {
              Text(
                text = label,
                fontSize = 10.5.sp,
                color = chipAccent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
              )
            }
          }
        }
      }

      // See Why / Try Again Action Buttons
      val hasReplay = feedback.ghostSteps.isNotEmpty() || feedback.betterMove != null
      if (hasReplay || feedback.canTryAgain) {
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (hasReplay) {
            Button(
              onClick = onSeeWhy,
              colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f)),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              shape = RoundedCornerShape(10.dp),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("See Why", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
          }
          if (feedback.canTryAgain) {
            OutlinedButton(
              onClick = onTryAgain,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              shape = RoundedCornerShape(10.dp),
            ) {
              Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(4.dp))
              Text("Try Again", fontSize = 12.sp, color = Color.White)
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
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (active) accent.copy(alpha = 0.22f) else Color(0xFF161C29),
    modifier = modifier
      .border(1.dp, if (active) accent else Color(0xFF283247), RoundedCornerShape(12.dp))
      .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(5.dp))
      Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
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
  Text(text = text, fontSize = 12.sp, color = Color(0xFF9CA3AF))
}
