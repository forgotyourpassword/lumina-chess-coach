package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.DrillHelp
import com.luminachess.coach.coach.DrillSession
import com.luminachess.coach.coach.DrillTone
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.coach.TapSession
import com.luminachess.coach.coach.TapStep
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors
import kotlinx.coroutines.delay

/** The longest to wait for the board to say a move has been shown, before carrying on without it. */
private const val MOVE_SHOWN_TIMEOUT_MS = 2000L
private const val REPLY_PAUSE_MS = 450L
private const val SHAKE_MS = 900L

/** The board of a tap step: found squares in green, a wrong tap in amber. */
@Composable
fun TapVisual(step: TapStep, board: ChessBoard, session: TapSession, theme: BoardTheme, onTap: (Int) -> Unit) {
  val marks = remember(step, session) {
    buildMap {
      session.wrong?.let { put(SquareUtil.toAlgebraic(it), Mark.KEY) }
      // The piece in question is marked from the start, and stays marked if it is tapped.
      step.answer.reach?.let { put(it, Mark.PIECE) }
      session.found.forEach { put(SquareUtil.toAlgebraic(it), Mark.GOOD) }
    }
  }
  BoardSquare(Modifier.padding(8.dp)) { modifier ->
    LessonBoard(
      board = board,
      theme = theme,
      modifier = modifier,
      view = step.view,
      marks = marks,
      interactive = !session.solved,
      onSquareTap = onTap,
    )
  }
}

/** The task of a tap step, or once the learner has tapped, what the tap meant in its place. */
@Composable
fun TapBody(step: TapStep, session: TapSession) {
  when {
    session.solved -> FeedbackNote(step.done, LessonColors.accentSoft, LessonColors.accent)
    session.wrong != null -> FeedbackNote(
      "${step.wrong} (${session.found.size} of ${session.need} found)",
      LessonColors.hintSoft,
      LessonColors.hint,
    )
    session.found.isNotEmpty() -> FeedbackNote(
      "${session.found.size} of ${session.need} found. Keep going.",
      LessonColors.accentSoft,
      LessonColors.accent,
    )
    else -> BodyText(step.text)
  }
}

/** The board of a drill. It plays the other side's reply once the learner's move has been shown. */
@Composable
fun DrillVisual(
  session: DrillSession,
  theme: BoardTheme,
  onAction: ((DrillSession) -> DrillSession) -> Unit,
) {
  val act by rememberUpdatedState(onAction)
  var moveShown by remember(session.animatedMove) { mutableStateOf(false) }
  // The board only reacts to a change, so it sees "no move" before a wrong move, even the same one again.
  var shaking by remember { mutableStateOf<Move?>(null) }

  LaunchedEffect(session.replyPending, session.demonstrating, session.plyIndex, moveShown) {
    val waiting = session.replyPending != null || (session.demonstrating && !session.solved)
    if (!waiting) return@LaunchedEffect
    delay(if (moveShown) REPLY_PAUSE_MS else MOVE_SHOWN_TIMEOUT_MS)
    if (session.replyPending != null) act { it.applyReply() } else act { it.demonstrate() }
  }
  LaunchedEffect(session.wrongTries, session.rejectedMove) {
    shaking = null
    val rejected = session.rejectedMove ?: return@LaunchedEffect
    withFrameNanos { }
    shaking = rejected
    delay(SHAKE_MS)
    act { it.copy(rejectedMove = null) }
  }

  BoardSquare(Modifier.padding(8.dp)) { modifier ->
    LessonBoard(
      board = session.board,
      theme = theme,
      modifier = modifier,
      view = session.drill.view,
      marks = session.helpMarks(),
      arrows = session.helpArrows(),
      selected = session.selected,
      legalMoves = session.legalMoves,
      lastMove = session.lastMove,
      animatedMove = session.animatedMove,
      rejectedMove = shaking,
      onMoveShown = { moveShown = true },
      pendingPromotion = session.pendingPromotion,
      interactive = session.canMove,
      onSquareTap = { square -> act { it.tap(square) } },
      onDragMove = { from, to -> act { it.drag(from, to) } },
      onPromotionSelect = { type -> act { it.promote(type) } },
      onPromotionCancel = { act { it.cancelPromotion() } },
    )
  }
}

/**
 * The task of a drill, or once there is feedback or a hint, that in its place. After the first of two moves it
 * says to go on.
 */
@Composable
fun DrillBody(task: String, session: DrillSession) {
  val message = session.message
  when {
    message != null -> {
      val (ground, accent) = when (message.tone) {
        DrillTone.RIGHT -> LessonColors.accentSoft to LessonColors.accent
        DrillTone.WRONG -> LessonColors.wrongSoft to LessonColors.wrong
        DrillTone.HINT -> LessonColors.hintSoft to LessonColors.hint
      }
      FeedbackNote(message.text, ground, accent)
    }
    session.solved -> FeedbackNote("Solved.", LessonColors.accentSoft, LessonColors.accent)
    else -> BodyText(task)
  }
  if (session.plyIndex > 0 && !session.solved && !session.demonstrating) BodyText("Now find the next move.")
}

/**
 * The help buttons of a drill. The row has two places that stay put, so the labels do not move or wrap
 * differently as "Show me" arrives, and it stays when the drill is solved, so the board does not change size.
 */
@Composable
fun RowScope.DrillHelpButtons(
  session: DrillSession,
  onAction: ((DrillSession) -> DrillSession) -> Unit,
  onReset: () -> Unit,
) {
  if (session.solved) {
    SecondaryButton("Play it again", onReset, Modifier.weight(1f))
    return
  }
  SecondaryButton(
    label = if (session.help == DrillHelp.NONE) "Hint" else "Show where",
    onClick = { onAction { it.askForHelp() } },
    modifier = Modifier.weight(1f),
    enabled = session.canMove && session.help != DrillHelp.SHOW,
  )
  if (session.canShowMe) {
    SecondaryButton("Show me", { onAction { it.showMe() } }, Modifier.weight(1f))
  } else {
    Spacer(Modifier.weight(1f))
  }
}
