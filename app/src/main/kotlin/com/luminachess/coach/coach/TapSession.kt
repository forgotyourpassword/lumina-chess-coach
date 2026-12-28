package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil

/** The learner's progress on a tap step: which of the [targets] have been found. */
data class TapSession(
  val targets: Set<Int>,
  val need: Int,
  val found: Set<Int> = emptySet(),
  val wrong: Int? = null,
) {
  val solved: Boolean get() = found.size >= need

  fun tap(square: Int): TapSession = when {
    solved -> this
    square in targets -> copy(found = found + square, wrong = null)
    else -> copy(wrong = square)
  }

  companion object {
    fun start(board: ChessBoard, answer: TapAnswer, need: Int): TapSession {
      val targets = targets(board, answer)
      return TapSession(targets = targets, need = need.coerceAtMost(targets.size.coerceAtLeast(1)))
    }

    /** The squares that answer the question on this board. */
    fun targets(board: ChessBoard, answer: TapAnswer): Set<Int> {
      answer.squares?.let { list -> return list.map { SquareUtil.fromAlgebraic(it) }.toSet() }
      answer.reach?.let { return reach(board, SquareUtil.fromAlgebraic(it)) }
      answer.loose?.let { side ->
        val color = if (side == BoardSide.WHITE) PieceColor.WHITE else PieceColor.BLACK
        return board.allPieces(color)
          .filter { (sq, piece) -> piece.type != PieceType.KING && isLoose(board, sq) }
          .map { it.first }
          .toSet()
      }
      return emptySet()
    }

    /** Every square the piece on [from] can legally move to, whoever is to move in [board]. */
    fun reach(board: ChessBoard, from: Int): Set<Int> {
      val piece = board.pieceAt(from) ?: return emptySet()
      return withSideToMove(board, piece.color).legalMovesFrom(from).map { it.to }.toSet()
    }

    /** True when the piece on [square] is attacked and has no defender. */
    fun isLoose(board: ChessBoard, square: Int): Boolean {
      val piece = board.pieceAt(square) ?: return false
      return board.attackersOf(square, piece.color.opposite()).isNotEmpty() &&
        board.attackersOf(square, piece.color).isEmpty()
    }

    /** The same position with [color] to move. */
    fun withSideToMove(board: ChessBoard, color: PieceColor): ChessBoard {
      if (board.sideToMove == color) return board
      val parts = board.toFen().split(' ').toMutableList()
      parts[1] = if (color == PieceColor.WHITE) "w" else "b"
      parts[3] = "-"
      return ChessBoard.fromFen(parts.joinToString(" "))
    }
  }
}
