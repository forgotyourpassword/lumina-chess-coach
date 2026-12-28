package com.luminachess.coach.lesson

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.TapSession
import kotlin.math.abs
import kotlin.math.sign

/**
 * Proves the claims of docs/learning-module.md on a position with the app's own rules. `wins:N` needs the whole
 * clip and is left to tools/check_lessons.py.
 */
object LessonClaims {

  /** True if [claim] holds on [board]. Throws for a claim it does not know. */
  fun holds(board: ChessBoard, claim: String): Boolean {
    val parts = claim.split(':')
    fun square(i: Int) = SquareUtil.fromAlgebraic(parts[i])
    return when (parts[0]) {
      "check" -> board.isInCheck()
      "mate" -> board.gameStatus() == GameStatus.CHECKMATE
      "stalemate" -> board.gameStatus() == GameStatus.STALEMATE
      "loose" -> TapSession.isLoose(board, square(1))
      "guarded" -> board.pieceAt(square(1))
        ?.let { board.attackersOf(square(1), it.color).isNotEmpty() } == true
      "tally" -> board.pieceAt(square(1))?.let {
        board.attackersOf(square(1), it.color.opposite()).size == parts[2].toInt() &&
          board.attackersOf(square(1), it.color).size == parts[3].toInt()
      } == true
      "reach" -> TapSession.reach(board, square(1)).size == parts[2].toInt()
      "fork" -> fork(board, square(1), parts[2].split(',').map { SquareUtil.fromAlgebraic(it) })
      "pin" -> pin(board, square(1), square(2))
      "skewer" -> skewer(board, square(1), square(2), square(3))
      else -> error("unknown claim '$claim'")
    }
  }

  private fun fork(board: ChessBoard, from: Int, targets: List<Int>): Boolean {
    val piece = board.pieceAt(from) ?: return false
    val attacksAll = targets.all { target ->
      val other = board.pieceAt(target)
      other != null && other.color != piece.color && from in board.attackersOf(target, piece.color)
    }
    val safe = board.attackersOf(from, piece.color.opposite()).isEmpty() ||
      board.attackersOf(from, piece.color).isNotEmpty()
    return attacksAll && safe
  }

  /** The piece on [pinned] stands alone between the slider on [pinner] and its own king. */
  private fun pin(board: ChessBoard, pinned: Int, pinner: Int): Boolean {
    val piece = board.pieceAt(pinned) ?: return false
    val slider = board.pieceAt(pinner) ?: return false
    if (slider.color == piece.color || !slides(slider.type, pinner, pinned)) return false
    val king = board.findKingSquare(piece.color)
    return king >= 0 && king != pinned && onLineBeyond(pinner, pinned, king) &&
      clear(board, pinner, pinned) && clear(board, pinned, king)
  }

  private fun skewer(board: ChessBoard, from: Int, front: Int, back: Int): Boolean {
    val slider = board.pieceAt(from) ?: return false
    val first = board.pieceAt(front) ?: return false
    val second = board.pieceAt(back) ?: return false
    return first.color != slider.color && second.color == first.color &&
      slides(slider.type, from, front) && onLineBeyond(from, front, back) &&
      clear(board, from, front) && clear(board, front, back)
  }

  private fun fileStep(from: Int, to: Int) = SquareUtil.fileOf(to) - SquareUtil.fileOf(from)
  private fun rankStep(from: Int, to: Int) = SquareUtil.rankOf(to) - SquareUtil.rankOf(from)

  private fun aligned(from: Int, to: Int): Boolean {
    val df = fileStep(from, to)
    val dr = rankStep(from, to)
    return from != to && (df == 0 || dr == 0 || abs(df) == abs(dr))
  }

  private fun slides(type: PieceType, from: Int, to: Int): Boolean {
    if (!aligned(from, to)) return false
    val straight = fileStep(from, to) == 0 || rankStep(from, to) == 0
    return type == PieceType.QUEEN || type == (if (straight) PieceType.ROOK else PieceType.BISHOP)
  }

  /** True when [to] is further along the line that runs from [from] through [through]. */
  private fun onLineBeyond(from: Int, through: Int, to: Int): Boolean =
    aligned(from, to) && aligned(through, to) &&
      fileStep(from, through).sign == fileStep(through, to).sign &&
      rankStep(from, through).sign == rankStep(through, to).sign

  private fun clear(board: ChessBoard, from: Int, to: Int): Boolean {
    var file = SquareUtil.fileOf(from) + fileStep(from, to).sign
    var rank = SquareUtil.rankOf(from) + rankStep(from, to).sign
    while (SquareUtil.of(file, rank) != to) {
      if (board.pieceAt(SquareUtil.of(file, rank)) != null) return false
      file += fileStep(from, to).sign
      rank += rankStep(from, to).sign
    }
    return true
  }
}
