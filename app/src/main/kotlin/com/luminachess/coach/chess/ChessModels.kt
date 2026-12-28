package com.luminachess.coach.chess

enum class PieceColor {
  WHITE,
  BLACK;

  fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(
  val valueCp: Int,
  val points: Int,
  val displayName: String,
  val sanLetter: String,
  val uciPromo: Char,
) {
  PAWN(100, 1, "Pawn", "", 'p'),
  KNIGHT(320, 3, "Knight", "N", 'n'),
  BISHOP(330, 3, "Bishop", "B", 'b'),
  ROOK(500, 5, "Rook", "R", 'r'),
  QUEEN(900, 9, "Queen", "Q", 'q'),
  KING(20000, 0, "King", "K", 'k'),
}

data class Piece(
  val type: PieceType,
  val color: PieceColor,
) {
  val fenChar: Char
    get() {
      val base = when (type) {
        PieceType.PAWN -> 'p'
        PieceType.KNIGHT -> 'n'
        PieceType.BISHOP -> 'b'
        PieceType.ROOK -> 'r'
        PieceType.QUEEN -> 'q'
        PieceType.KING -> 'k'
      }
      return if (color == PieceColor.WHITE) base.uppercaseChar() else base
    }

  companion object {
    fun fromFenChar(c: Char): Piece? {
      val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
      val type = when (c.lowercaseChar()) {
        'p' -> PieceType.PAWN
        'n' -> PieceType.KNIGHT
        'b' -> PieceType.BISHOP
        'r' -> PieceType.ROOK
        'q' -> PieceType.QUEEN
        'k' -> PieceType.KING
        else -> return null
      }
      return Piece(type, color)
    }
  }
}

object SquareUtil {
  const val FILES = "abcdefgh"

  fun of(file: Int, rank: Int): Int = rank * 8 + file

  fun fileOf(sq: Int): Int = sq and 7

  fun rankOf(sq: Int): Int = sq shr 3

  fun isValid(file: Int, rank: Int): Boolean = file in 0..7 && rank in 0..7

  fun toAlgebraic(sq: Int): String = "${FILES[fileOf(sq)]}${rankOf(sq) + 1}"

  fun fromAlgebraic(alg: String): Int {
    require(alg.length == 2) { "Invalid square: $alg" }
    val file = FILES.indexOf(alg[0].lowercaseChar())
    val rank = alg[1] - '1'
    require(isValid(file, rank)) { "Invalid square: $alg" }
    return of(file, rank)
  }

  fun mirrorRank(sq: Int): Int = of(fileOf(sq), 7 - rankOf(sq))

  fun mirrorUci(uci: String): String {
    if (uci.length < 4) return uci
    val f1 = uci[0]
    val r1 = ('9'.code - uci[1].code + '0'.code).toChar()
    val f2 = uci[2]
    val r2 = ('9'.code - uci[3].code + '0'.code).toChar()
    val promo = if (uci.length > 4) uci.substring(4) else ""
    return "$f1$r1$f2$r2$promo"
  }

  val CENTER_SQUARES = setOf(
    fromAlgebraic("d4"),
    fromAlgebraic("e4"),
    fromAlgebraic("d5"),
    fromAlgebraic("e5"),
  )

  val EXTENDED_CENTER = setOf(
    fromAlgebraic("c3"), fromAlgebraic("d3"), fromAlgebraic("e3"), fromAlgebraic("f3"),
    fromAlgebraic("c4"), fromAlgebraic("d4"), fromAlgebraic("e4"), fromAlgebraic("f4"),
    fromAlgebraic("c5"), fromAlgebraic("d5"), fromAlgebraic("e5"), fromAlgebraic("f5"),
    fromAlgebraic("c6"), fromAlgebraic("d6"), fromAlgebraic("e6"), fromAlgebraic("f6"),
  )
}

data class Move(
  val from: Int,
  val to: Int,
  val promotion: PieceType? = null,
  val isEnPassant: Boolean = false,
  val isCastleKingside: Boolean = false,
  val isCastleQueenside: Boolean = false,
  val capturedPiece: Piece? = null,
) {
  val isCapture: Boolean get() = capturedPiece != null || isEnPassant
  val isCastle: Boolean get() = isCastleKingside || isCastleQueenside

  fun toUci(): String {
    val base = SquareUtil.toAlgebraic(from) + SquareUtil.toAlgebraic(to)
    return if (promotion != null) base + promotion.uciPromo else base
  }
}

data class CastlingRights(
  val whiteKingside: Boolean = true,
  val whiteQueenside: Boolean = true,
  val blackKingside: Boolean = true,
  val blackQueenside: Boolean = true,
) {
  fun toFen(): String {
    val sb = StringBuilder()
    if (whiteKingside) sb.append('K')
    if (whiteQueenside) sb.append('Q')
    if (blackKingside) sb.append('k')
    if (blackQueenside) sb.append('q')
    return if (sb.isEmpty()) "-" else sb.toString()
  }

  companion object {
    val NONE = CastlingRights(false, false, false, false)

    fun fromFen(str: String): CastlingRights = CastlingRights(
      whiteKingside = 'K' in str,
      whiteQueenside = 'Q' in str,
      blackKingside = 'k' in str,
      blackQueenside = 'q' in str,
    )
  }
}

enum class GameStatus {
  IN_PROGRESS,
  CHECK,
  CHECKMATE,
  STALEMATE,
  DRAW_FIFTY_MOVE,
  DRAW_INSUFFICIENT_MATERIAL,
  DRAW_REPETITION,
}
