package com.luminachess.coach.ui.lesson

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.BoardSide
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.board.BoardDragState
import com.luminachess.coach.ui.board.BoardFrame
import com.luminachess.coach.ui.board.MoveMotion
import com.luminachess.coach.ui.board.PromotionOverlay
import com.luminachess.coach.ui.board.RailLights
import com.luminachess.coach.ui.board.REJECT_MILLIS
import com.luminachess.coach.ui.board.boardGestures
import com.luminachess.coach.ui.board.bumpSample
import com.luminachess.coach.ui.board.captureProgress
import com.luminachess.coach.ui.board.describePosition
import com.luminachess.coach.ui.board.describeSquare
import com.luminachess.coach.ui.board.drawBaseSquares
import com.luminachess.coach.ui.board.drawBoardArrow
import com.luminachess.coach.ui.board.drawLegalTargets
import com.luminachess.coach.ui.board.drawPieceShadow
import com.luminachess.coach.ui.board.drawShadowHighlightedSquare
import com.luminachess.coach.ui.board.drawSquareMarks
import com.luminachess.coach.ui.board.drawStauntonPiece
import com.luminachess.coach.ui.board.motionFor
import com.luminachess.coach.ui.board.motionSample
import com.luminachess.coach.ui.board.parseArrow
import com.luminachess.coach.ui.board.parseSquare
import com.luminachess.coach.ui.board.railLights
import com.luminachess.coach.ui.board.screenPosToSquare
import com.luminachess.coach.ui.board.shadow
import com.luminachess.coach.ui.board.squareTopLeft
import com.luminachess.coach.ui.theme.BoardTheme
import kotlinx.coroutines.delay
import kotlin.math.hypot

/** With animations off a move jumps, and this pause keeps a reply from landing in the same instant. */
private const val STILL_MOVE_PAUSE_MILLIS = 450L
private const val STILL_REJECT_PAUSE_MILLIS = 800L

/** The board the learner touches, for tap and drill steps. [board] is the position after [animatedMove]. */
@Composable
fun LessonBoard(
  board: ChessBoard,
  theme: BoardTheme,
  modifier: Modifier = Modifier,
  view: BoardSide = BoardSide.WHITE,
  marks: Map<String, Mark> = emptyMap(),
  arrows: List<String> = emptyList(),
  selected: Int? = null,
  legalMoves: List<Move> = emptyList(),
  lastMove: Move? = null,
  animatedMove: Move? = null,
  rejectedMove: Move? = null,
  onMoveShown: () -> Unit = {},
  pendingPromotion: Pair<Int, Int>? = null,
  interactive: Boolean = true,
  onSquareTap: (Int) -> Unit = {},
  onDragMove: (Int, Int) -> Unit = { _, _ -> },
  onPromotionSelect: (PieceType) -> Unit = {},
  onPromotionCancel: () -> Unit = {},
) {
  val flipped = view == BoardSide.BLACK
  val reducedMotion = rememberReducedMotion()
  val touchExploration = rememberTouchExploration()
  val haptic = LocalHapticFeedback.current
  val drag = remember { BoardDragState() }
  val latestTap by rememberUpdatedState(onSquareTap)
  val latestDrag by rememberUpdatedState(onDragMove)
  val latestShown by rememberUpdatedState(onMoveShown)

  // A drag cut short by a new position or by the board locking must not leave a piece in the air.
  DisposableEffect(board, interactive) {
    onDispose {
      drag.from = null
      drag.pointer = null
    }
  }

  val squareMarks = remember(marks) {
    marks.entries.mapNotNull { (square, mark) -> parseSquare(square)?.let { it to mark } }.toMap()
  }
  val specs = remember(arrows) { arrows.mapNotNull { parseArrow(it) } }
  val targets = remember(legalMoves) { legalMoves.associateBy { it.to } }

  // The move being slid. Remembering which one has finished stops a fold or rotation from replaying it.
  val motion = remember(board, animatedMove) { animatedMove?.let { motionFor(board, it) } }
  val moveKey = animatedMove?.let { it.toUci() + " " + board.positionKey() }
  var shownKey by rememberSaveable { mutableStateOf<String?>(null) }
  val slide = remember(animatedMove) { Animatable(if (animatedMove == null || reducedMotion || shownKey == moveKey) 1f else 0f) }
  LaunchedEffect(animatedMove) {
    if (animatedMove == null) {
      shownKey = null
      return@LaunchedEffect
    }
    if (shownKey == moveKey) return@LaunchedEffect
    if (reducedMotion) {
      slide.snapTo(1f)
      delay(STILL_MOVE_PAUSE_MILLIS)
    } else if (motion != null) {
      slide.animateTo(1f, tween(motion.durationMillis, easing = LinearEasing))
    }
    shownKey = moveKey
    latestShown()
  }

  val reject = remember(rejectedMove) { Animatable(if (rejectedMove == null) 1f else 0f) }
  LaunchedEffect(rejectedMove) {
    if (rejectedMove == null) return@LaunchedEffect
    if (reducedMotion) {
      delay(STILL_REJECT_PAUSE_MILLIS)
      reject.snapTo(1f)
    } else {
      reject.animateTo(1f, tween(REJECT_MILLIS, easing = LinearEasing))
    }
  }

  val arrowProgress = remember(arrows) { Animatable(if (reducedMotion) 1f else 0f) }
  LaunchedEffect(arrows, reducedMotion) {
    if (reducedMotion) arrowProgress.snapTo(1f) else arrowProgress.animateTo(1f, tween(240))
  }

  val checkSquare = remember(board) {
    val king = board.findKingSquare(board.sideToMove)
    if (king >= 0 && board.isInCheck()) king else null
  }

  val markColors = remember(squareMarks) { squareMarks.mapValues { it.value.shadow() } }
  val lights = remember(markColors, selected) {
    val marked = railLights(markColors)
    if (selected == null) {
      marked
    } else {
      RailLights(
        files = marked.files + (SquareUtil.fileOf(selected) to ShadowColor.SAPPHIRE),
        ranks = marked.ranks + (SquareUtil.rankOf(selected) to ShadowColor.SAPPHIRE),
      )
    }
  }
  val description = remember(board, squareMarks) { describePosition(board, squareMarks) }

  BoardFrame(
    theme = theme,
    flipped = flipped,
    modifier = modifier,
    speakCoordinates = false,
    activeFiles = lights.files,
    activeRanks = lights.ranks,
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .then(
          if (interactive) {
            Modifier.boardGestures(
              flipped = flipped,
              board = board,
              drag = drag,
              haptic = haptic,
              onSquareTap = { latestTap(it) },
              onDragMove = { from, to -> latestDrag(from, to) },
            )
          } else {
            Modifier
          },
        )
        // With touch exploration on, the squares above speak for themselves.
        .then(if (touchExploration) Modifier else Modifier.semantics { contentDescription = description }),
    ) {
      val sq = size.width / 8f
      val sliding = motion != null && slide.value < 1f
      val rejected = rejectedMove?.takeIf { reject.value < 1f && board.pieceAt(it.from) != null }

      drawBaseSquares(theme, flipped, sq)
      if (lastMove != null) {
        for (square in listOf(lastMove.from, lastMove.to)) {
          drawRect(Color(0xFFF59E0B), squareTopLeft(square, sq, flipped), Size(sq, sq), alpha = 0.24f)
        }
      }
      selected?.let { drawShadowHighlightedSquare(squareTopLeft(it, sq, flipped), sq, ShadowColor.SAPPHIRE, 0.92f) }
      checkSquare?.let { drawShadowHighlightedSquare(squareTopLeft(it, sq, flipped), sq, ShadowColor.CRIMSON, 1f) }
      drawSquareMarks(markColors, sq, flipped) { 0.95f }
      if (!sliding) drawLegalTargets(targets, sq, flipped)

      val arriving = if (sliding) motion.slides.map { it.to } else emptyList()
      for ((square, piece) in board.allPieces()) {
        if (square == drag.from || square in arriving || square == rejected?.from) continue
        drawStauntonPiece(piece, squareTopLeft(square, sq, flipped), sq)
      }

      if (sliding) drawSlide(motion, slide.value, sq, flipped)

      if (rejected != null) {
        val from = squareTopLeft(rejected.from, sq, flipped)
        val to = squareTopLeft(rejected.to, sq, flipped)
        // With animations off the piece sits on the refused square, then is back where it was.
        val sample = if (reducedMotion) null else bumpSample(reject.value, reach = 1f)
        val along = sample?.along ?: 1f
        val shake = sample?.shake ?: 0f
        if (sample?.marked != false) {
          drawRect(Color(0xFFEF4444), to, Size(sq, sq), alpha = 0.45f)
        }
        val length = hypot(to.x - from.x, to.y - from.y).coerceAtLeast(1f)
        board.pieceAt(rejected.from)?.let { piece ->
          drawStauntonPiece(
            piece,
            Offset(
              from.x + (to.x - from.x) * along - (to.y - from.y) / length * shake * sq,
              from.y + (to.y - from.y) * along + (to.x - from.x) / length * shake * sq,
            ),
            sq,
          )
        }
      }

      for (arrow in specs) {
        drawBoardArrow(
          BoardArrow(arrow.from, arrow.to, arrow.mark.shadow(), arrow.dashed),
          sq,
          flipped,
          arrowProgress.value,
        )
      }

      val dragged = drag.from?.let { board.pieceAt(it) }
      val pointer = drag.pointer
      if (dragged != null && pointer != null) {
        drawStauntonPiece(dragged, Offset(pointer.x - sq / 2f, pointer.y - sq * 0.62f), sq, lifted = true)
      }
    }

    if (pendingPromotion != null) {
      PromotionOverlay(board.sideToMove, onPromotionSelect, onPromotionCancel)
    } else if (touchExploration) {
      SquareReaders(board, flipped, squareMarks, selected, targets.keys, interactive) { latestTap(it) }
    }
  }
}

private fun DrawScope.drawSlide(motion: MoveMotion, t: Float, sq: Float, flipped: Boolean) {
  motion.capture?.let {
    val gone = captureProgress(t)
    drawStauntonPiece(
      it.piece,
      squareTopLeft(it.square, sq, flipped),
      sq,
      alpha = 1f - gone,
      sizeScale = 1f - 0.6f * gone,
    )
  }
  val sample = motionSample(t, motion.knightArc)
  for (slide in motion.slides) {
    val from = squareTopLeft(slide.from, sq, flipped)
    val to = squareTopLeft(slide.to, sq, flipped)
    val ground = Offset(from.x + (to.x - from.x) * sample.travel, from.y + (to.y - from.y) * sample.travel)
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

/** Sixty-four invisible squares that TalkBack can focus, read and tap. */
@Composable
private fun SquareReaders(
  board: ChessBoard,
  flipped: Boolean,
  marks: Map<Int, Mark>,
  selected: Int?,
  targets: Set<Int>,
  interactive: Boolean,
  onTap: (Int) -> Unit,
) {
  Column(Modifier.fillMaxSize()) {
    for (row in 0..7) {
      Row(
        Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        for (col in 0..7) {
          val square = screenPosToSquare(col, row, flipped)
          val text = describeSquare(
            square = square,
            piece = board.pieceAt(square),
            selected = square == selected,
            canMoveHere = square in targets,
            mark = marks[square],
          )
          Box(
            Modifier
              .weight(1f)
              .fillMaxHeight()
              .semantics {
                contentDescription = text
                if (interactive) {
                  role = Role.Button
                  onClick {
                    onTap(square)
                    true
                  }
                }
              },
          )
        }
      }
    }
  }
}

/** True while a screen reader is exploring by touch. */
@Composable
private fun rememberTouchExploration(): Boolean {
  val context = LocalContext.current
  val manager = remember(context) { context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager }
  var exploring by remember(manager) { mutableStateOf(manager?.isTouchExplorationEnabled == true) }
  DisposableEffect(manager) {
    val listener = AccessibilityManager.TouchExplorationStateChangeListener { exploring = it }
    manager?.addTouchExplorationStateChangeListener(listener)
    onDispose { manager?.removeTouchExplorationStateChangeListener(listener) }
  }
  return exploring
}
