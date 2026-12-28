package com.luminachess.coach.ui.board

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.coach.ShadowColor
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sign

// What a lesson overlay shows, worked out from the rules engine. No drawing and no Android here.

/** "e4" to a square index, or null when it is not a square. */
internal fun parseSquare(text: String?): Int? {
  if (text == null || text.length != 2) return null
  val file = SquareUtil.FILES.indexOf(text[0].lowercaseChar())
  val rank = text[1] - '1'
  return if (SquareUtil.isValid(file, rank)) SquareUtil.of(file, rank) else null
}

/** The two squares of "e2e4" (a promotion letter is ignored), or null. */
internal fun parseSquarePair(text: String?): Pair<Int, Int>? {
  if (text == null || text.length !in 4..5) return null
  val from = parseSquare(text.substring(0, 2)) ?: return null
  val to = parseSquare(text.substring(2, 4)) ?: return null
  return if (from == to) null else from to to
}

/** The highlight colour of a lesson mark. */
internal fun Mark.shadow(): ShadowColor = when (this) {
  Mark.PIECE -> ShadowColor.SAPPHIRE
  Mark.GOOD -> ShadowColor.EMERALD
  Mark.KEY -> ShadowColor.AMBER
  Mark.TARGET, Mark.DANGER -> ShadowColor.CRIMSON
}

internal data class ArrowSpec(val from: Int, val to: Int, val mark: Mark, val dashed: Boolean)

/** Reads "c4f7:danger" or "c4f7:danger:dashed". The colour defaults to good. */
internal fun parseArrow(text: String): ArrowSpec? {
  val parts = text.trim().split(':')
  val (from, to) = parseSquarePair(parts[0]) ?: return null
  var mark = Mark.GOOD
  var dashed = false
  for (part in parts.drop(1)) {
    if (part.equals("dashed", ignoreCase = true)) {
      dashed = true
    } else {
      mark = Mark.entries.firstOrNull { it.name.equals(part, ignoreCase = true) } ?: return null
    }
  }
  return ArrowSpec(from, to, mark, dashed)
}

/** The same position with [color] to move, so a piece's moves can be asked for out of turn. */
internal fun ChessBoard.withSideToMove(color: PieceColor): ChessBoard {
  if (sideToMove == color) return this
  val parts = toFen().split(' ').toMutableList()
  parts[1] = if (color == PieceColor.WHITE) "w" else "b"
  parts[3] = "-"
  return ChessBoard.fromFen(parts.joinToString(" "))
}

internal data class ReachTarget(val square: Int, val isCapture: Boolean)

/** Every square the piece on [square] can move to, nearest first (then clockwise from the top). */
internal fun reachTargets(board: ChessBoard, square: Int): List<ReachTarget> {
  val piece = board.pieceAt(square) ?: return emptyList()
  val file = SquareUtil.fileOf(square)
  val rank = SquareUtil.rankOf(square)
  return board.withSideToMove(piece.color)
    .legalMovesFrom(square)
    .distinctBy { it.to }
    .map { ReachTarget(it.to, it.isCapture) }
    .sortedWith(
      compareBy<ReachTarget>(
        {
          val df = SquareUtil.fileOf(it.square) - file
          val dr = SquareUtil.rankOf(it.square) - rank
          df * df + dr * dr
        },
        { clockwiseAngle(SquareUtil.fileOf(it.square) - file, SquareUtil.rankOf(it.square) - rank) },
      ),
    )
}

/** 0 straight up the board, growing clockwise. */
private fun clockwiseAngle(df: Int, dr: Int): Double {
  val angle = atan2(df.toDouble(), dr.toDouble())
  return if (angle < 0) angle + 2 * Math.PI else angle
}

/** Who attacks and who defends one square. Only direct lines count, never a piece behind another. */
internal data class Tally(val target: Int, val attackers: List<Int>, val defenders: List<Int>)

/** The count for [square]. An empty square is counted for the side to move. */
internal fun tallyFor(board: ChessBoard, square: Int): Tally {
  val owner = board.pieceAt(square)?.color ?: board.sideToMove
  return Tally(
    target = square,
    attackers = board.attackersOf(square, owner.opposite()),
    defenders = board.attackersOf(square, owner),
  )
}

internal fun attackText(count: Int): String = if (count == 1) "1 attacks" else "$count attack"

internal fun defendText(count: Int): String = if (count == 1) "1 defends" else "$count defend"

internal enum class Escape {
  /** The king may step here. */
  OPEN,

  /** The other side covers it. */
  ATTACKED,

  /** One of the king's own pieces stands on it. */
  OWN_PIECE,
}

/** The squares around the king of the side to move, clockwise from the top. */
internal data class EscapeMap(val king: Int, val squares: Map<Int, Escape>) {
  fun count(kind: Escape): Int = squares.values.count { it == kind }
}

/** Null when the side to move has no king. */
internal fun escapeMap(board: ChessBoard): EscapeMap? {
  val king = board.findKingSquare(board.sideToMove)
  if (king < 0) return null
  // Legal moves already allow for a line that runs through the king and for guarded pieces next to it.
  val open = board.legalMovesFrom(king).filterNot { it.isCastle }.map { it.to }.toSet()
  val file = SquareUtil.fileOf(king)
  val rank = SquareUtil.rankOf(king)
  val around = listOf(0 to 1, 1 to 1, 1 to 0, 1 to -1, 0 to -1, -1 to -1, -1 to 0, -1 to 1)
  val result = LinkedHashMap<Int, Escape>()
  for ((df, dr) in around) {
    if (!SquareUtil.isValid(file + df, rank + dr)) continue
    val sq = SquareUtil.of(file + df, rank + dr)
    result[sq] = when {
      sq in open -> Escape.OPEN
      board.pieceAt(sq)?.color == board.sideToMove -> Escape.OWN_PIECE
      else -> Escape.ATTACKED
    }
  }
  return EscapeMap(king, result)
}

/**
 * A straight beam from [from] to [to]. [squares] runs from the square after [from] up to [to].
 * [front] and [back] are the first two pieces the beam meets.
 */
internal data class Ray(val from: Int, val to: Int, val squares: List<Int>, val front: Int?, val back: Int?)

/** Reads "e1e8". Null unless the two squares share a file, a rank or a diagonal. */
internal fun rayFor(board: ChessBoard, spec: String?): Ray? {
  val (from, to) = parseSquarePair(spec) ?: return null
  val df = SquareUtil.fileOf(to) - SquareUtil.fileOf(from)
  val dr = SquareUtil.rankOf(to) - SquareUtil.rankOf(from)
  if (df != 0 && dr != 0 && abs(df) != abs(dr)) return null
  val squares = (1..maxOf(abs(df), abs(dr))).map { step ->
    SquareUtil.of(SquareUtil.fileOf(from) + df.sign * step, SquareUtil.rankOf(from) + dr.sign * step)
  }
  val pieces = squares.filter { board.pieceAt(it) != null }
  return Ray(from, to, squares, pieces.getOrNull(0), pieces.getOrNull(1))
}
