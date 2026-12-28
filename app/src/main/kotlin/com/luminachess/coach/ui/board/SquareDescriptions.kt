package com.luminachess.coach.ui.board

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.Mark

// What TalkBack says about the board.

private fun Piece.spoken(): String = "${color.name.lowercase()} ${type.displayName.lowercase()}"

private fun Mark.spoken(): String = when (this) {
  Mark.PIECE -> "highlighted"
  Mark.GOOD -> "marked good"
  Mark.KEY -> "marked important"
  Mark.TARGET -> "marked as the target"
  Mark.DANGER -> "marked dangerous"
}

/** One square on a board the learner touches, such as "d5, black queen, can be taken". */
internal fun describeSquare(
  square: Int,
  piece: Piece?,
  selected: Boolean = false,
  canMoveHere: Boolean = false,
  mark: Mark? = null,
): String = buildList {
  add(SquareUtil.toAlgebraic(square))
  add(piece?.spoken() ?: "empty")
  if (selected) add("selected")
  if (canMoveHere) add(if (piece != null) "can be taken" else "can move here")
  if (mark != null) add(mark.spoken())
}.joinToString(", ")

private fun names(squares: Iterable<Int>): String = squares.joinToString(", ") { SquareUtil.toAlgebraic(it) }

/** The pieces on the board and any marks, side by side, kings first. */
internal fun describePosition(board: ChessBoard, marks: Map<Int, Mark> = emptyMap()): String = buildString {
  append("Chess board.")
  for (color in PieceColor.entries) {
    val pieces = board.allPieces(color).sortedByDescending { (_, p) -> if (p.type == PieceType.KING) 100 else p.type.points }
    if (pieces.isEmpty()) continue
    append(' ')
    append(color.name.lowercase().replaceFirstChar { it.uppercase() })
    append(": ")
    append(pieces.joinToString(", ") { (sq, p) -> "${p.type.displayName.lowercase()} ${SquareUtil.toAlgebraic(sq)}" })
    append('.')
  }
  for ((mark, entries) in marks.entries.groupBy { it.value }) {
    append(' ')
    append(mark.spoken().replaceFirstChar { it.uppercase() })
    append(": ")
    append(names(entries.map { it.key }))
    append('.')
  }
}

/** A beat's position and everything drawn on it. */
internal fun describeFrame(frame: ClipFrame): String = buildString {
  append(describePosition(frame.board, frame.marks))
  for (label in frame.labels) append(" ${SquareUtil.toAlgebraic(label.square)} is labelled ${label.text}.")
  for (arrow in frame.arrows) {
    val kind = if (arrow.dashed) "Dashed arrow" else "Arrow"
    append(" $kind from ${SquareUtil.toAlgebraic(arrow.from)} to ${SquareUtil.toAlgebraic(arrow.to)}.")
  }
  frame.reach?.let { reach ->
    append(" The piece on ${SquareUtil.toAlgebraic(reach.from)} reaches ${reach.targets.size} squares")
    if (reach.targets.isNotEmpty()) append(": ${names(reach.targets.map { it.square })}")
    append('.')
  }
  frame.tally?.let {
    append(" On ${SquareUtil.toAlgebraic(it.target)}, ${attackText(it.attackers.size)} and ${defendText(it.defenders.size)}.")
  }
  frame.escape?.let { map ->
    val open = map.squares.filterValues { it == Escape.OPEN }.keys
    append(" Squares open to the king: ${if (open.isEmpty()) "none" else names(open)}.")
  }
  frame.ray?.let { append(" A line runs from ${SquareUtil.toAlgebraic(it.from)} to ${SquareUtil.toAlgebraic(it.to)}.") }
  if (frame.locks.isNotEmpty()) append(" Locked: ${names(frame.locks)}.")
  frame.bump?.let {
    append(" The ${it.piece.spoken()} on ${SquareUtil.toAlgebraic(it.from)} cannot move to ${SquareUtil.toAlgebraic(it.to)}.")
  }
  for (stamp in frame.stamps) append(" ${stamp.text}.")
}
