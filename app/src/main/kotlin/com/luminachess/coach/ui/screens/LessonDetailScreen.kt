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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.AviationNotice
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.NoticeSeverity
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.coach.SquareHighlight
import com.luminachess.coach.ui.board.LuminaChessBoard
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette

private enum class LessonSectionTab(val label: String) {
  BRIEFING("1. Aviation Briefing"),
  VISUAL_PROOF("2. Visual Proof"),
  FLIGHT_DRILLS("3. Hands-On Drills"),
}

@Composable
fun LessonDetailScreen(
  lesson: CurriculumLesson,
  boardTheme: BoardTheme,
  foldable: FoldableUiInfo,
  isCompleted: Boolean,
  onBack: () -> Unit,
  onMarkCompleted: (String) -> Unit,
  onStartCoachedGame: (CurriculumLesson, Boolean) -> Unit,
) {
  var activeTab by remember(lesson.id) { mutableStateOf(LessonSectionTab.BRIEFING) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0B0E14))
      .padding(horizontal = 12.dp, vertical = 8.dp),
  ) {
    // Top Header Strip
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Spacer(Modifier.width(4.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF152946)) {
              Text(
                text = "${lesson.phase.code} · ${lesson.code}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF93C5FD),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            if (isCompleted) {
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF0E3A28)) {
                Text(
                  text = "MASTERED ✓",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF6EE7B7),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = lesson.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }

      Button(
        onClick = { onStartCoachedGame(lesson, true) },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(10.dp),
      ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF042214), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Play Game", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF042214))
      }
    }

    Spacer(Modifier.height(8.dp))

    // 3-Stage Lesson Mode Selector
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      LessonSectionTab.entries.forEach { tab ->
        val selected = activeTab == tab
        val icon = when (tab) {
          LessonSectionTab.BRIEFING -> Icons.Rounded.Description
          LessonSectionTab.VISUAL_PROOF -> Icons.Rounded.AutoAwesome
          LessonSectionTab.FLIGHT_DRILLS -> Icons.Rounded.FitnessCenter
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) Color(0xFF1A2F4B) else Color(0xFF131722),
          modifier = Modifier
            .weight(1f)
            .border(1.dp, if (selected) Color(0xFF60A5FA) else Color(0xFF232C3F), RoundedCornerShape(12.dp))
            .clickable { activeTab = tab },
        ) {
          Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (selected) Color(0xFF60A5FA) else Color(0xFF9CA3AF),
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
              text = tab.label,
              fontSize = 11.5.sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              color = if (selected) Color.White else Color(0xFF9CA3AF),
              maxLines = 1,
            )
          }
        }
      }
    }

    Spacer(Modifier.height(10.dp))

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when (activeTab) {
        LessonSectionTab.BRIEFING -> AviationBriefingView(
          lesson = lesson,
          onProceedToVisualProof = { activeTab = LessonSectionTab.VISUAL_PROOF },
        )
        LessonSectionTab.VISUAL_PROOF -> VisualProofWalkthroughView(
          lesson = lesson,
          boardTheme = boardTheme,
          onProceedToDrills = { activeTab = LessonSectionTab.FLIGHT_DRILLS },
        )
        LessonSectionTab.FLIGHT_DRILLS -> InteractiveDrillsView(
          lesson = lesson,
          boardTheme = boardTheme,
          onAllDrillsPassed = { onMarkCompleted(lesson.id) },
          onPlayCoachedGame = { onStartCoachedGame(lesson, true) },
        )
      }
    }
  }
}

@Composable
private fun AviationBriefingView(
  lesson: CurriculumLesson,
  onProceedToVisualProof: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. OBJECTIVE & COMPLETION STANDARD (FAA / ACS Format)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF121A28),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF283956), RoundedCornerShape(16.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("OBJECTIVE", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF60A5FA), letterSpacing = 1.sp)
        Text(lesson.objective, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, lineHeight = 19.sp)
        Spacer(Modifier.height(2.dp))
        Text("COMPLETION STANDARD", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF34D399), letterSpacing = 1.sp)
        Text(lesson.completionStandard, fontSize = 12.5.sp, color = Color(0xFFD1D5DB), lineHeight = 18.sp)
      }
    }

    // 2. PRECEDING SAFETY NOTICES (WARNING / CAUTION / NOTE)
    if (lesson.notices.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        lesson.notices.forEach { notice ->
          AviationNoticeBanner(notice)
        }
      }
    }

    // 3. GROUND SCHOOL DETAILED BRIEFING
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF131722),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF232C3F), RoundedCornerShape(16.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("TECHNICAL BRIEFING & PRINCIPLE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF93C5FD), letterSpacing = 0.8.sp)
        lesson.briefingParagraphs.forEach { paragraph ->
          Text(
            text = paragraph,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = Color(0xFFE5E7EB),
          )
        }
      }
    }

    // 4. STEP-BY-STEP OPERATIONAL PROCEDURE (ASD-STE100 Numbered Checklist)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF101C19),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF1F4B3B), RoundedCornerShape(16.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("OPERATIONAL PROCEDURE (CHECKLIST)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF34D399), letterSpacing = 0.8.sp)
        lesson.procedureSteps.forEachIndexed { idx, step ->
          Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xFF0E3A28)),
              contentAlignment = Alignment.Center,
            ) {
              Text("${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6EE7B7))
            }
            Text(step, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFFF3F4F6), modifier = Modifier.weight(1f))
          }
        }
      }
    }

    // 5. COMMON ERRORS & CORRECTIVE ACTIONS
    if (lesson.commonErrors.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1A1418),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color(0xFF4B232B), RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("COMMON ERRORS & CORRECTIVE ACTIONS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF87171), letterSpacing = 0.8.sp)
          lesson.commonErrors.forEach { ce ->
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.25f))
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text("Error: ${ce.error}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFCA5A5))
              Text("Consequence: ${ce.consequence}", fontSize = 12.sp, color = Color(0xFFD1D5DB))
              Text("Corrective Action: ${ce.correctiveAction}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF6EE7B7))
            }
          }
        }
      }
    }

    Button(
      onClick = onProceedToVisualProof,
      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
      Text("Watch Visual Proof on Board", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
      Spacer(Modifier.width(6.dp))
      Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }

    Spacer(Modifier.height(16.dp))
  }
}

@Composable
private fun AviationNoticeBanner(notice: AviationNotice) {
  val (bg, border, textAccent) = when (notice.severity) {
    NoticeSeverity.WARNING -> Triple(Color(0xFF2B0D12), Color(0xFFEF4444), Color(0xFFFCA5A5))
    NoticeSeverity.CAUTION -> Triple(Color(0xFF261B08), Color(0xFFF59E0B), Color(0xFFFDE68A))
    NoticeSeverity.NOTE -> Triple(Color(0xFF0D1B2E), Color(0xFF3B82F6), Color(0xFFBFDBFE))
  }
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.2.dp, border.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(Icons.Rounded.Warning, contentDescription = null, tint = border, modifier = Modifier.size(18.dp))
      Column {
        Text(
          text = notice.severity.prefix,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          color = border,
          letterSpacing = 0.8.sp,
        )
        Text(
          text = notice.text,
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = textAccent,
        )
      }
    }
  }
}

/**
 * Interactive Multi-Step Visual Proof:
 * Maximizes the board on Pixel 11 Pro Fold and argues visually step-by-step,
 * allowing the user to preview the exact recommended move on the board!
 */
@Composable
private fun VisualProofWalkthroughView(
  lesson: CurriculumLesson,
  boardTheme: BoardTheme,
  onProceedToDrills: () -> Unit,
) {
  var stepIndex by remember(lesson.id) { mutableIntStateOf(0) }
  var showMovePlayed by remember(lesson.id, stepIndex) { mutableStateOf(false) }

  val steps = lesson.visualSteps
  if (steps.isEmpty()) return
  val currentStep = steps[stepIndex.coerceIn(0, steps.lastIndex)]
  val baseBoard = remember(currentStep.fen) { ChessBoard.fromFen(currentStep.fen) }
  val recMove = remember(baseBoard, currentStep.recommendedMoveUci) {
    currentStep.recommendedMoveUci?.let { baseBoard.findLegalMoveByUci(it) }
  }
  val displayBoard = remember(baseBoard, recMove, showMovePlayed) {
    if (showMovePlayed && recMove != null) baseBoard.makeMove(recMove) else baseBoard
  }
  val flipped = baseBoard.sideToMove == PieceColor.BLACK

  // Auto-maximizing board geometry solver for Pixel 11 Pro Fold inner screen!
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val minConsoleHeight = 200.dp
    val minSideWidth = 280.dp
    val boardIfTopBottom = minOf(maxWidth - 8.dp, (maxHeight - minConsoleHeight - 8.dp).coerceAtLeast(200.dp))
    val boardIfSideBySide = minOf(maxHeight - 8.dp, (maxWidth - minSideWidth - 14.dp).coerceAtLeast(200.dp))
    val useSideBySide = boardIfSideBySide > boardIfTopBottom && maxWidth >= 680.dp
    val boardSize = if (useSideBySide) boardIfSideBySide else boardIfTopBottom

    val boardComposable: @Composable () -> Unit = {
      LuminaChessBoard(
        board = displayBoard,
        theme = boardTheme,
        flipped = flipped,
        lastMove = if (showMovePlayed) recMove else null,
        highlights = currentStep.highlights,
        arrows = if (showMovePlayed) emptyList() else currentStep.arrows,
        spotlightDimEnabled = true,
        interactive = false,
        modifier = Modifier.size(boardSize),
      )
    }

    val argumentCard: @Composable (Modifier) -> Unit = { mod ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF131824),
        modifier = mod.border(1.dp, Color(0xFF28354D), RoundedCornerShape(16.dp)),
      ) {
        Column(
          modifier = Modifier
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = currentStep.stepTitle,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.weight(1f),
            )
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF1E293B)) {
              Text(
                text = "Step ${stepIndex + 1} / ${steps.size}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF93C5FD),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }

          Text(
            text = currentStep.argumentText,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFE5E7EB),
          )

          // Shadow Legend Chips
          val labeled = currentStep.highlights.mapNotNull { hl -> hl.legendLabel?.let { hl.color to it } }
          if (labeled.isNotEmpty()) {
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              labeled.forEach { (col, label) ->
                val accent = ShadowPalette.brightAccent(col)
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = ShadowPalette.cardBg(col),
                  modifier = Modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                ) {
                  Text(label, fontSize = 11.sp, color = accent, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                }
              }
            }
          }

          // Interactive Preview Move + Step Navigation
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (recMove != null) {
              val san = remember(baseBoard, recMove) { baseBoard.toSan(recMove) }
              Button(
                onClick = { showMovePlayed = !showMovePlayed },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (showMovePlayed) Color(0xFF334155) else Color(0xFF10B981),
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(
                  imageVector = if (showMovePlayed) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint = if (showMovePlayed) Color.White else Color(0xFF042214),
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text = if (showMovePlayed) "Reset ($san)" else "Animate $san",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (showMovePlayed) Color.White else Color(0xFF042214),
                )
              }
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
              onClick = { if (stepIndex > 0) stepIndex-- },
              enabled = stepIndex > 0,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              shape = RoundedCornerShape(10.dp),
            ) {
              Text("Prev", fontSize = 12.sp)
            }

            if (stepIndex < steps.lastIndex) {
              Button(
                onClick = { stepIndex++ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Next Step", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
              }
            } else {
              Button(
                onClick = onProceedToDrills,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
              ) {
                Text("Start Drills →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF042214))
              }
            }
          }
        }
      }
    }

    if (useSideBySide) {
      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        boardComposable()
        argumentCard(Modifier.weight(1f).fillMaxHeight())
      }
    } else {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        boardComposable()
        argumentCard(Modifier.fillMaxWidth().weight(1f))
      }
    }
  }
}

/**
 * Hands-On Playable Flight Drills:
 * User executes the required moves directly on the maximized board with immediate
 * shadow-highlighted pass/fail coaching and optional visual solution hints.
 */
@Composable
private fun InteractiveDrillsView(
  lesson: CurriculumLesson,
  boardTheme: BoardTheme,
  onAllDrillsPassed: () -> Unit,
  onPlayCoachedGame: () -> Unit,
) {
  val drills = lesson.drills
  if (drills.isEmpty()) return

  var drillIdx by remember(lesson.id) { mutableIntStateOf(0) }
  val drill = drills[drillIdx.coerceIn(0, drills.lastIndex)]

  var board by remember(drill.id) { mutableStateOf(ChessBoard.fromFen(drill.fen)) }
  var selectedSq by remember(drill.id) { mutableStateOf<Int?>(null) }
  var legalMoves by remember(drill.id) { mutableStateOf<List<Move>>(emptyList()) }
  var pendingPromotion by remember(drill.id) { mutableStateOf<Pair<Int, Int>?>(null) }
  var solved by remember(drill.id) { mutableStateOf(false) }
  var wrongAttemptSq by remember(drill.id) { mutableStateOf<Int?>(null) }
  var feedbackText by remember(drill.id) { mutableStateOf<String?>(null) }
  var showHint by remember(drill.id) { mutableStateOf(false) }
  var lastMove by remember(drill.id) { mutableStateOf<Move?>(null) }

  val initialSide = remember(drill.fen) { ChessBoard.fromFen(drill.fen).sideToMove }
  val flipped = initialSide == PieceColor.BLACK

  fun tryDrillMove(move: Move) {
    if (solved) return
    val uci = move.toUci()
    val nextBoard = board.makeMove(move)
    val isMateWin = drill.requireCheckmate && nextBoard.gameStatus() == com.luminachess.coach.chess.GameStatus.CHECKMATE
    val isAccepted = uci in drill.acceptedMovesUci || isMateWin
    if (isAccepted) {
      board = nextBoard
      lastMove = move
      selectedSq = null
      legalMoves = emptyList()
      wrongAttemptSq = null
      showHint = false
      solved = true
      feedbackText = drill.successExplanation
      if (drillIdx == drills.lastIndex) {
        onAllDrillsPassed()
      }
    } else {
      wrongAttemptSq = move.to
      selectedSq = null
      legalMoves = emptyList()
      feedbackText = "Not quite (${board.toSan(move)}). ${drill.wrongMoveGuidance}"
    }
  }

  val activeHighlights = buildList {
    if (solved && lastMove != null) {
      add(SquareHighlight(lastMove!!.from, ShadowColor.SAPPHIRE, "${SquareUtil.toAlgebraic(lastMove!!.from)}: Origin"))
      add(SquareHighlight(lastMove!!.to, ShadowColor.EMERALD, "${SquareUtil.toAlgebraic(lastMove!!.to)}: Correct Move!"))
    } else if (showHint) {
      addAll(drill.hintHighlights)
    } else if (wrongAttemptSq != null) {
      add(SquareHighlight(wrongAttemptSq!!, ShadowColor.CRIMSON, "Try a stronger square"))
    }
  }
  val activeArrows = if (!solved && showHint) drill.hintArrows else emptyList()

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val minConsoleHeight = 190.dp
    val minSideWidth = 280.dp
    val boardIfTopBottom = minOf(maxWidth - 8.dp, (maxHeight - minConsoleHeight - 8.dp).coerceAtLeast(200.dp))
    val boardIfSideBySide = minOf(maxHeight - 8.dp, (maxWidth - minSideWidth - 14.dp).coerceAtLeast(200.dp))
    val useSideBySide = boardIfSideBySide > boardIfTopBottom && maxWidth >= 680.dp
    val boardSize = if (useSideBySide) boardIfSideBySide else boardIfTopBottom

    val boardComposable: @Composable () -> Unit = {
      LuminaChessBoard(
        board = board,
        theme = boardTheme,
        flipped = flipped,
        selectedSquare = selectedSq,
        legalMoves = legalMoves,
        lastMove = lastMove,
        highlights = activeHighlights,
        arrows = activeArrows,
        spotlightDimEnabled = solved || showHint,
        pendingPromotion = pendingPromotion,
        interactive = !solved,
        modifier = Modifier.size(boardSize),
        onSquareTap = { sq ->
          val curSel = selectedSq
          if (curSel != null) {
            val matching = legalMoves.filter { it.to == sq }
            if (matching.isNotEmpty()) {
              if (matching.size > 1 && matching.any { it.promotion != null }) {
                pendingPromotion = curSel to sq
              } else {
                tryDrillMove(matching.first())
              }
              return@LuminaChessBoard
            }
          }
          val p = board.pieceAt(sq)
          if (p != null && p.color == board.sideToMove) {
            selectedSq = sq
            legalMoves = board.legalMovesFrom(sq)
          } else {
            selectedSq = null
            legalMoves = emptyList()
          }
        },
        onDragMove = { fromSq, toSq ->
          val matching = board.legalMovesFrom(fromSq).filter { it.to == toSq }
          if (matching.isNotEmpty()) {
            if (matching.size > 1 && matching.any { it.promotion != null }) {
              pendingPromotion = fromSq to toSq
            } else {
              tryDrillMove(matching.first())
            }
          }
        },
        onPromotionSelect = { pt ->
          val pair = pendingPromotion
          pendingPromotion = null
          if (pair != null) {
            board.legalMovesFrom(pair.first).firstOrNull { it.to == pair.second && it.promotion == pt }?.let {
              tryDrillMove(it)
            }
          }
        },
        onPromotionCancel = { pendingPromotion = null },
      )
    }

    val drillConsole: @Composable (Modifier) -> Unit = { mod ->
      val borderColor = when {
        solved -> Color(0xFF22C55E)
        wrongAttemptSq != null -> Color(0xFFEF4444)
        else -> Color(0xFF2B3852)
      }
      val bgColor = when {
        solved -> Color(0xFF0A2416)
        wrongAttemptSq != null -> Color(0xFF241016)
        else -> Color(0xFF131824)
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = mod.border(1.5.dp, borderColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
      ) {
        Column(
          modifier = Modifier
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              if (solved) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
              }
              Text(
                text = if (solved) "Drill Mastered!" else "Flight Drill ${drillIdx + 1} of ${drills.size}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (solved) Color(0xFF4ADE80) else Color.White,
              )
            }
            Text(
              text = if (initialSide == PieceColor.WHITE) "Play as White" else "Play as Black",
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = Color(0xFF93C5FD),
            )
          }

          Text(
            text = drill.prompt,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 19.sp,
            color = Color.White,
          )

          if (feedbackText != null) {
            Text(
              text = feedbackText!!,
              fontSize = 12.5.sp,
              lineHeight = 18.sp,
              color = if (solved) Color(0xFFA7F3D0) else Color(0xFFFCA5A5),
            )
          } else if (showHint) {
            Text(
              text = "Hint: ${drill.hintText}",
              fontSize = 12.5.sp,
              lineHeight = 18.sp,
              color = Color(0xFFFDE68A),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (!solved) {
              OutlinedButton(
                onClick = { showHint = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                shape = RoundedCornerShape(10.dp),
              ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Show Visual Hint", fontSize = 12.sp, color = Color(0xFFFDE68A))
              }
            } else {
              if (drillIdx < drills.lastIndex) {
                Button(
                  onClick = { drillIdx++ },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text("Next Drill →", fontWeight = FontWeight.Bold, color = Color(0xFF042214), fontSize = 12.sp)
                }
              } else {
                Button(
                  onClick = onPlayCoachedGame,
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF042214), modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Apply in Coached Real Game!", fontWeight = FontWeight.Bold, color = Color(0xFF042214), fontSize = 12.sp)
                }
              }
            }
          }
        }
      }
    }

    if (useSideBySide) {
      Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        boardComposable()
        drillConsole(Modifier.weight(1f).fillMaxHeight())
      }
    } else {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        boardComposable()
        drillConsole(Modifier.fillMaxWidth().weight(1f))
      }
    }
  }
}
