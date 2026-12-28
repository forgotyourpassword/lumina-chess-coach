package com.luminachess.coach.ui.lesson

// Stand-ins for the board composables that are built on another branch. Delete this file when they are joined.

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.BoardSide
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.coach.SquareHighlight
import com.luminachess.coach.ui.board.LuminaChessBoard
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors

private fun Mark.shadow(): ShadowColor = when (this) {
  Mark.PIECE -> ShadowColor.SAPPHIRE
  Mark.GOOD -> ShadowColor.EMERALD
  Mark.KEY -> ShadowColor.AMBER
  Mark.TARGET, Mark.DANGER -> ShadowColor.CRIMSON
}

private fun highlights(marks: Map<String, Mark>): List<SquareHighlight> =
  marks.map { (square, mark) -> SquareHighlight(SquareUtil.fromAlgebraic(square), mark.shadow()) }

private fun boardArrows(arrows: List<String>): List<BoardArrow> = arrows.map {
  BoardArrow(
    from = SquareUtil.fromAlgebraic(it.substring(0, 2)),
    to = SquareUtil.fromAlgebraic(it.substring(2, 4)),
    color = ShadowColor.EMERALD,
    dashed = it.endsWith(":dashed"),
  )
}

private fun positionAfter(clip: Clip, beat: Int): ChessBoard =
  clip.beats.take(beat + 1).fold(ChessBoard.fromFen(clip.fen)) { board, b ->
    b.move?.let { board.makeUciMove(it) } ?: board
  }

@Composable
fun ClipPlayer(
  clip: Clip,
  theme: BoardTheme,
  modifier: Modifier = Modifier,
  playing: Boolean = true,
  showControls: Boolean = true,
  onLoopFinished: () -> Unit = {},
) {
  Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    BoxWithConstraints(Modifier.weight(1f), contentAlignment = Alignment.Center) {
      ClipThumbnail(clip, theme, Modifier.size(minOf(maxWidth, maxHeight)))
    }
    if (showControls) Text(clip.beats.lastOrNull()?.say.orEmpty(), color = LessonColors.textMuted)
  }
}

@Composable
fun ClipThumbnail(clip: Clip, theme: BoardTheme, modifier: Modifier = Modifier, beat: Int = clip.beats.lastIndex) {
  val board = remember(clip, beat) { positionAfter(clip, beat) }
  LuminaChessBoard(
    board = board,
    theme = theme,
    flipped = clip.view == BoardSide.BLACK,
    highlights = highlights(clip.beats.getOrNull(beat)?.marks.orEmpty()),
    interactive = false,
    spotlightDimEnabled = false,
    framePadding = 2.dp,
    coordThickness = 0.dp,
    modifier = modifier,
  )
}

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
  LaunchedEffect(animatedMove) { if (animatedMove != null) onMoveShown() }
  Box(modifier) {
    LuminaChessBoard(
      board = board,
      theme = theme,
      flipped = view == BoardSide.BLACK,
      highlights = highlights(marks),
      arrows = boardArrows(arrows),
      selectedSquare = selected,
      legalMoves = legalMoves,
      lastMove = lastMove,
      pendingPromotion = pendingPromotion,
      interactive = interactive,
      spotlightDimEnabled = false,
      onSquareTap = onSquareTap,
      onDragMove = onDragMove,
      onPromotionSelect = onPromotionSelect,
      onPromotionCancel = onPromotionCancel,
    )
  }
}

@Composable
fun rememberReducedMotion(): Boolean = false
