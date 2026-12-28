package com.luminachess.coach.coach

import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceType

/** The arithmetic behind the balance in a scale step. */
object ScaleMath {
  /** How far the beam can tip, in degrees. */
  const val MAX_TILT = 14f

  /** A piece from its FEN letter (upper case is white, lower case is black), or null. */
  fun piece(letter: String): Piece? = letter.singleOrNull()?.let { Piece.fromFenChar(it) }

  fun points(letters: List<String>): Int = letters.sumOf { piece(it)?.type?.points ?: 0 }

  /** The points of the pieces that have landed. [drops] says how far each has fallen, 1 being on the pan. */
  fun landedPoints(pieces: List<Piece>, drops: List<Float>): Int =
    pieces.indices.sumOf { if (drops.getOrElse(it) { 0f } >= 1f) pieces[it].type.points else 0 }

  /** Positive tips the right pan down, negative the left pan. Level when the sides are worth the same. */
  fun tilt(leftPoints: Int, rightPoints: Int): Float {
    val diff = rightPoints - leftPoints
    if (diff == 0) return 0f
    // Even a one point difference has to be easy to see.
    val size = (5f + 1.8f * (kotlin.math.abs(diff) - 1)).coerceAtMost(MAX_TILT)
    return if (diff > 0) size else -size
  }

  /** The order the pieces land in: left, right, left, right, then whatever is left over. */
  fun dropOrder(leftCount: Int, rightCount: Int): List<Pair<Boolean, Int>> = buildList {
    for (i in 0 until maxOf(leftCount, rightCount)) {
      if (i < leftCount) add(true to i)
      if (i < rightCount) add(false to i)
    }
  }

  /** The names of the pieces, for screen readers: "1 queen" or "3 pawns". */
  fun describe(letters: List<String>): String = letters.mapNotNull { piece(it)?.type }
    .groupingBy { it }
    .eachCount()
    .entries
    .joinToString(" and ") { (type: PieceType, n) ->
      "$n ${type.displayName.lowercase()}${if (n > 1) "s" else ""}"
    }
}
