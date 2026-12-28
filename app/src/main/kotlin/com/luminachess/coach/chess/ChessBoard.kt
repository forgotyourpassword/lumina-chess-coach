package com.luminachess.coach.chess

class ChessBoard private constructor(
  private val squares: Array<Piece?>,
  val sideToMove: PieceColor,
  val castlingRights: CastlingRights,
  val enPassantSquare: Int?,
  val halfMoveClock: Int,
  val fullMoveNumber: Int,
  val positionCounts: Map<String, Int>,
) {
  fun pieceAt(sq: Int): Piece? = if (sq in 0..63) squares[sq] else null

  fun pieceAt(alg: String): Piece? = pieceAt(SquareUtil.fromAlgebraic(alg))

  fun allPieces(color: PieceColor? = null): List<Pair<Int, Piece>> {
    val result = ArrayList<Pair<Int, Piece>>(32)
    for (sq in 0..63) {
      val p = squares[sq]
      if (p != null && (color == null || p.color == color)) {
        result.add(sq to p)
      }
    }
    return result
  }

  fun findKingSquare(color: PieceColor): Int {
    for (sq in 0..63) {
      val p = squares[sq]
      if (p != null && p.color == color && p.type == PieceType.KING) return sq
    }
    return -1
  }

  fun materialPoints(color: PieceColor): Int {
    var sum = 0
    for (sq in 0..63) {
      val p = squares[sq]
      if (p != null && p.color == color) sum += p.type.points
    }
    return sum
  }

  fun positionKey(): String {
    val sb = StringBuilder(72)
    for (rank in 7 downTo 0) {
      var empty = 0
      for (file in 0..7) {
        val p = squares[SquareUtil.of(file, rank)]
        if (p == null) {
          empty++
        } else {
          if (empty > 0) {
            sb.append(empty)
            empty = 0
          }
          sb.append(p.fenChar)
        }
      }
      if (empty > 0) sb.append(empty)
      if (rank > 0) sb.append('/')
    }
    sb.append(' ')
    sb.append(if (sideToMove == PieceColor.WHITE) 'w' else 'b')
    sb.append(' ')
    sb.append(castlingRights.toFen())
    sb.append(' ')
    sb.append(enPassantSquare?.let { SquareUtil.toAlgebraic(it) } ?: "-")
    return sb.toString()
  }

  fun toFen(): String = "${positionKey()} $halfMoveClock $fullMoveNumber"

  fun isSquareAttacked(targetSq: Int, byColor: PieceColor): Boolean {
    return attackersOf(targetSq, byColor).isNotEmpty()
  }

  fun attackersOf(targetSq: Int, byColor: PieceColor): List<Int> {
    val attackers = ArrayList<Int>(4)
    val tf = SquareUtil.fileOf(targetSq)
    val tr = SquareUtil.rankOf(targetSq)

    // Pawn attackers
    val pawnSourceRank = if (byColor == PieceColor.WHITE) tr - 1 else tr + 1
    if (pawnSourceRank in 0..7) {
      if (tf - 1 >= 0) {
        val sq = SquareUtil.of(tf - 1, pawnSourceRank)
        val p = squares[sq]
        if (p != null && p.color == byColor && p.type == PieceType.PAWN) attackers.add(sq)
      }
      if (tf + 1 <= 7) {
        val sq = SquareUtil.of(tf + 1, pawnSourceRank)
        val p = squares[sq]
        if (p != null && p.color == byColor && p.type == PieceType.PAWN) attackers.add(sq)
      }
    }

    // Knight attackers
    for (offset in KNIGHT_OFFSETS) {
      val nf = tf + offset[0]
      val nr = tr + offset[1]
      if (SquareUtil.isValid(nf, nr)) {
        val sq = SquareUtil.of(nf, nr)
        val p = squares[sq]
        if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) attackers.add(sq)
      }
    }

    // King attackers
    for (offset in KING_OFFSETS) {
      val kf = tf + offset[0]
      val kr = tr + offset[1]
      if (SquareUtil.isValid(kf, kr)) {
        val sq = SquareUtil.of(kf, kr)
        val p = squares[sq]
        if (p != null && p.color == byColor && p.type == PieceType.KING) attackers.add(sq)
      }
    }

    // Sliding straight (Rook / Queen)
    for (dir in ORTHO_DIRS) {
      var cf = tf + dir[0]
      var cr = tr + dir[1]
      while (SquareUtil.isValid(cf, cr)) {
        val sq = SquareUtil.of(cf, cr)
        val p = squares[sq]
        if (p != null) {
          if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
            attackers.add(sq)
          }
          break
        }
        cf += dir[0]
        cr += dir[1]
      }
    }

    // Sliding diagonal (Bishop / Queen)
    for (dir in DIAG_DIRS) {
      var cf = tf + dir[0]
      var cr = tr + dir[1]
      while (SquareUtil.isValid(cf, cr)) {
        val sq = SquareUtil.of(cf, cr)
        val p = squares[sq]
        if (p != null) {
          if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
            attackers.add(sq)
          }
          break
        }
        cf += dir[0]
        cr += dir[1]
      }
    }

    return attackers
  }

  fun isInCheck(color: PieceColor = sideToMove): Boolean {
    val kingSq = findKingSquare(color)
    if (kingSq < 0) return false
    return isSquareAttacked(kingSq, color.opposite())
  }

  fun generateLegalMoves(): List<Move> {
    val pseudo = generatePseudoLegalMoves(sideToMove)
    val legal = ArrayList<Move>(pseudo.size)
    for (move in pseudo) {
      val next = applyMoveUnchecked(move)
      if (!next.isInCheck(sideToMove)) {
        legal.add(move)
      }
    }
    return legal
  }

  fun legalMovesFrom(fromSq: Int): List<Move> {
    val p = squares[fromSq] ?: return emptyList()
    if (p.color != sideToMove) return emptyList()
    return generateLegalMoves().filter { it.from == fromSq }
  }

  fun findLegalMoveByUci(uci: String): Move? {
    val normalized = uci.lowercase()
    return generateLegalMoves().firstOrNull { it.toUci() == normalized }
  }

  fun makeMove(move: Move): ChessBoard = applyMoveUnchecked(move)

  fun makeUciMove(uci: String): ChessBoard? {
    val move = findLegalMoveByUci(uci) ?: return null
    return applyMoveUnchecked(move)
  }

  fun gameStatus(): GameStatus {
    val legal = generateLegalMoves()
    val inCheck = isInCheck(sideToMove)
    if (legal.isEmpty()) {
      return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
    }
    if (halfMoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
    if ((positionCounts[positionKey()] ?: 0) >= 3) return GameStatus.DRAW_REPETITION
    if (isInsufficientMaterial()) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
    return if (inCheck) GameStatus.CHECK else GameStatus.IN_PROGRESS
  }

  fun isGameOver(): Boolean {
    val st = gameStatus()
    return st != GameStatus.IN_PROGRESS && st != GameStatus.CHECK
  }

  private fun isInsufficientMaterial(): Boolean {
    val whitePieces = allPieces(PieceColor.WHITE).filter { it.second.type != PieceType.KING }
    val blackPieces = allPieces(PieceColor.BLACK).filter { it.second.type != PieceType.KING }
    if (whitePieces.isEmpty() && blackPieces.isEmpty()) return true
    if (whitePieces.size == 1 && blackPieces.isEmpty()) {
      val t = whitePieces[0].second.type
      if (t == PieceType.KNIGHT || t == PieceType.BISHOP) return true
    }
    if (blackPieces.size == 1 && whitePieces.isEmpty()) {
      val t = blackPieces[0].second.type
      if (t == PieceType.KNIGHT || t == PieceType.BISHOP) return true
    }
    if (whitePieces.size == 1 && blackPieces.size == 1 &&
      whitePieces[0].second.type == PieceType.BISHOP &&
      blackPieces[0].second.type == PieceType.BISHOP
    ) {
      val c1 = (SquareUtil.fileOf(whitePieces[0].first) + SquareUtil.rankOf(whitePieces[0].first)) % 2
      val c2 = (SquareUtil.fileOf(blackPieces[0].first) + SquareUtil.rankOf(blackPieces[0].first)) % 2
      if (c1 == c2) return true
    }
    return false
  }

  fun toSan(move: Move): String {
    val movingPiece = pieceAt(move.from) ?: return move.toUci()
    val sb = StringBuilder()

    if (move.isCastleKingside) {
      sb.append("O-O")
    } else if (move.isCastleQueenside) {
      sb.append("O-O-O")
    } else {
      if (movingPiece.type != PieceType.PAWN) {
        sb.append(movingPiece.type.sanLetter)
        val ambiguous = generateLegalMoves().filter {
          it.from != move.from &&
            it.to == move.to &&
            pieceAt(it.from)?.type == movingPiece.type
        }
        if (ambiguous.isNotEmpty()) {
          val sameFile = ambiguous.any { SquareUtil.fileOf(it.from) == SquareUtil.fileOf(move.from) }
          val sameRank = ambiguous.any { SquareUtil.rankOf(it.from) == SquareUtil.rankOf(move.from) }
          if (!sameFile) {
            sb.append(SquareUtil.FILES[SquareUtil.fileOf(move.from)])
          } else if (!sameRank) {
            sb.append(SquareUtil.rankOf(move.from) + 1)
          } else {
            sb.append(SquareUtil.toAlgebraic(move.from))
          }
        }
      } else if (move.isCapture) {
        sb.append(SquareUtil.FILES[SquareUtil.fileOf(move.from)])
      }

      if (move.isCapture) sb.append('x')
      sb.append(SquareUtil.toAlgebraic(move.to))
      if (move.promotion != null) {
        sb.append('=').append(move.promotion.sanLetter)
      }
    }

    val next = applyMoveUnchecked(move)
    val status = next.gameStatus()
    if (status == GameStatus.CHECKMATE) sb.append('#')
    else if (status == GameStatus.CHECK) sb.append('+')

    return sb.toString()
  }

  /**
   * Returns squares occupied by pieces of [color] that are attacked by the opponent
   * and either completely undefended or attacked by a strictly lower-value piece.
   */
  fun findHangingPieces(color: PieceColor): List<Int> {
    val opp = color.opposite()
    val hanging = ArrayList<Int>()
    for ((sq, piece) in allPieces(color)) {
      if (piece.type == PieceType.KING) continue
      val attackers = attackersOf(sq, opp)
      if (attackers.isEmpty()) continue
      val defenders = attackersOf(sq, color)
      val lowestAttackerVal = attackers.minOf { pieceAt(it)?.type?.points ?: 99 }
      if (defenders.isEmpty() || lowestAttackerVal < piece.type.points) {
        hanging.add(sq)
      }
    }
    return hanging
  }

  private fun generatePseudoLegalMoves(color: PieceColor): List<Move> {
    val moves = ArrayList<Move>(48)
    val opp = color.opposite()

    for (sq in 0..63) {
      val p = squares[sq] ?: continue
      if (p.color != color) continue
      val f = SquareUtil.fileOf(sq)
      val r = SquareUtil.rankOf(sq)

      when (p.type) {
        PieceType.PAWN -> {
          val dir = if (color == PieceColor.WHITE) 1 else -1
          val startRank = if (color == PieceColor.WHITE) 1 else 6
          val promoRank = if (color == PieceColor.WHITE) 7 else 0

          val oneRank = r + dir
          if (oneRank in 0..7) {
            val oneSq = SquareUtil.of(f, oneRank)
            if (squares[oneSq] == null) {
              if (oneRank == promoRank) {
                for (pt in PROMO_TYPES) moves.add(Move(sq, oneSq, promotion = pt))
              } else {
                moves.add(Move(sq, oneSq))
                if (r == startRank) {
                  val twoSq = SquareUtil.of(f, r + 2 * dir)
                  if (squares[twoSq] == null) {
                    moves.add(Move(sq, twoSq))
                  }
                }
              }
            }

            // Captures & En Passant
            for (df in intArrayOf(-1, 1)) {
              val cf = f + df
              if (cf in 0..7) {
                val capSq = SquareUtil.of(cf, oneRank)
                val target = squares[capSq]
                if (target != null && target.color == opp) {
                  if (oneRank == promoRank) {
                    for (pt in PROMO_TYPES) {
                      moves.add(Move(sq, capSq, promotion = pt, capturedPiece = target))
                    }
                  } else {
                    moves.add(Move(sq, capSq, capturedPiece = target))
                  }
                } else if (enPassantSquare != null && capSq == enPassantSquare) {
                  val epCapSq = SquareUtil.of(cf, r)
                  val epTarget = squares[epCapSq]
                  if (epTarget != null && epTarget.color == opp && epTarget.type == PieceType.PAWN) {
                    moves.add(Move(sq, capSq, isEnPassant = true, capturedPiece = epTarget))
                  }
                }
              }
            }
          }
        }

        PieceType.KNIGHT -> {
          for (off in KNIGHT_OFFSETS) {
            val nf = f + off[0]
            val nr = r + off[1]
            if (SquareUtil.isValid(nf, nr)) {
              val toSq = SquareUtil.of(nf, nr)
              val target = squares[toSq]
              if (target == null || target.color == opp) {
                moves.add(Move(sq, toSq, capturedPiece = target))
              }
            }
          }
        }

        PieceType.BISHOP -> addSlidingMoves(sq, f, r, DIAG_DIRS, opp, moves)
        PieceType.ROOK -> addSlidingMoves(sq, f, r, ORTHO_DIRS, opp, moves)
        PieceType.QUEEN -> {
          addSlidingMoves(sq, f, r, ORTHO_DIRS, opp, moves)
          addSlidingMoves(sq, f, r, DIAG_DIRS, opp, moves)
        }

        PieceType.KING -> {
          for (off in KING_OFFSETS) {
            val nf = f + off[0]
            val nr = r + off[1]
            if (SquareUtil.isValid(nf, nr)) {
              val toSq = SquareUtil.of(nf, nr)
              val target = squares[toSq]
              if (target == null || target.color == opp) {
                moves.add(Move(sq, toSq, capturedPiece = target))
              }
            }
          }

          // Castling
          if (color == PieceColor.WHITE && sq == 4 && !isSquareAttacked(4, PieceColor.BLACK)) {
            if (castlingRights.whiteKingside &&
              squares[5] == null && squares[6] == null &&
              squares[7]?.type == PieceType.ROOK && squares[7]?.color == PieceColor.WHITE &&
              !isSquareAttacked(5, PieceColor.BLACK) && !isSquareAttacked(6, PieceColor.BLACK)
            ) {
              moves.add(Move(4, 6, isCastleKingside = true))
            }
            if (castlingRights.whiteQueenside &&
              squares[3] == null && squares[2] == null && squares[1] == null &&
              squares[0]?.type == PieceType.ROOK && squares[0]?.color == PieceColor.WHITE &&
              !isSquareAttacked(3, PieceColor.BLACK) && !isSquareAttacked(2, PieceColor.BLACK)
            ) {
              moves.add(Move(4, 2, isCastleQueenside = true))
            }
          } else if (color == PieceColor.BLACK && sq == 60 && !isSquareAttacked(60, PieceColor.WHITE)) {
            if (castlingRights.blackKingside &&
              squares[61] == null && squares[62] == null &&
              squares[63]?.type == PieceType.ROOK && squares[63]?.color == PieceColor.BLACK &&
              !isSquareAttacked(61, PieceColor.WHITE) && !isSquareAttacked(62, PieceColor.WHITE)
            ) {
              moves.add(Move(60, 62, isCastleKingside = true))
            }
            if (castlingRights.blackQueenside &&
              squares[59] == null && squares[58] == null && squares[57] == null &&
              squares[56]?.type == PieceType.ROOK && squares[56]?.color == PieceColor.BLACK &&
              !isSquareAttacked(59, PieceColor.WHITE) && !isSquareAttacked(58, PieceColor.WHITE)
            ) {
              moves.add(Move(60, 58, isCastleQueenside = true))
            }
          }
        }
      }
    }

    return moves
  }

  private fun addSlidingMoves(
    fromSq: Int,
    f: Int,
    r: Int,
    dirs: Array<IntArray>,
    opp: PieceColor,
    out: MutableList<Move>,
  ) {
    for (dir in dirs) {
      var cf = f + dir[0]
      var cr = r + dir[1]
      while (SquareUtil.isValid(cf, cr)) {
        val toSq = SquareUtil.of(cf, cr)
        val target = squares[toSq]
        if (target == null) {
          out.add(Move(fromSq, toSq))
        } else {
          if (target.color == opp) {
            out.add(Move(fromSq, toSq, capturedPiece = target))
          }
          break
        }
        cf += dir[0]
        cr += dir[1]
      }
    }
  }

  private fun applyMoveUnchecked(move: Move): ChessBoard {
    val nextSquares = squares.copyOf()
    val movingPiece = nextSquares[move.from]
      ?: throw IllegalStateException("No piece at ${SquareUtil.toAlgebraic(move.from)}")

    nextSquares[move.from] = null
    if (move.isEnPassant) {
      val capSq = SquareUtil.of(SquareUtil.fileOf(move.to), SquareUtil.rankOf(move.from))
      nextSquares[capSq] = null
    }
    nextSquares[move.to] = if (move.promotion != null) {
      Piece(move.promotion, movingPiece.color)
    } else {
      movingPiece
    }

    if (move.isCastleKingside) {
      if (movingPiece.color == PieceColor.WHITE) {
        nextSquares[5] = nextSquares[7]
        nextSquares[7] = null
      } else {
        nextSquares[61] = nextSquares[63]
        nextSquares[63] = null
      }
    } else if (move.isCastleQueenside) {
      if (movingPiece.color == PieceColor.WHITE) {
        nextSquares[3] = nextSquares[0]
        nextSquares[0] = null
      } else {
        nextSquares[59] = nextSquares[56]
        nextSquares[56] = null
      }
    }

    var wk = castlingRights.whiteKingside
    var wq = castlingRights.whiteQueenside
    var bk = castlingRights.blackKingside
    var bq = castlingRights.blackQueenside

    if (move.from == 4 || move.to == 4) { wk = false; wq = false }
    if (move.from == 60 || move.to == 60) { bk = false; bq = false }
    if (move.from == 7 || move.to == 7) wk = false
    if (move.from == 0 || move.to == 0) wq = false
    if (move.from == 63 || move.to == 63) bk = false
    if (move.from == 56 || move.to == 56) bq = false

    val nextEp = if (movingPiece.type == PieceType.PAWN &&
      kotlin.math.abs(SquareUtil.rankOf(move.to) - SquareUtil.rankOf(move.from)) == 2
    ) {
      SquareUtil.of(
        SquareUtil.fileOf(move.from),
        (SquareUtil.rankOf(move.from) + SquareUtil.rankOf(move.to)) / 2,
      )
    } else {
      null
    }

    val nextHalfMove = if (movingPiece.type == PieceType.PAWN || move.isCapture) 0 else halfMoveClock + 1
    val nextFullMove = if (sideToMove == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber

    val tempBoard = ChessBoard(
      squares = nextSquares,
      sideToMove = sideToMove.opposite(),
      castlingRights = CastlingRights(wk, wq, bk, bq),
      enPassantSquare = nextEp,
      halfMoveClock = nextHalfMove,
      fullMoveNumber = nextFullMove,
      positionCounts = positionCounts,
    )
    val key = tempBoard.positionKey()
    val updatedCounts = positionCounts.toMutableMap()
    updatedCounts[key] = (updatedCounts[key] ?: 0) + 1

    return ChessBoard(
      squares = nextSquares,
      sideToMove = sideToMove.opposite(),
      castlingRights = CastlingRights(wk, wq, bk, bq),
      enPassantSquare = nextEp,
      halfMoveClock = nextHalfMove,
      fullMoveNumber = nextFullMove,
      positionCounts = updatedCounts,
    )
  }

  companion object {
    const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    private val PROMO_TYPES = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)

    private val KNIGHT_OFFSETS = arrayOf(
      intArrayOf(1, 2), intArrayOf(2, 1), intArrayOf(2, -1), intArrayOf(1, -2),
      intArrayOf(-1, -2), intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, 2),
    )

    private val KING_OFFSETS = arrayOf(
      intArrayOf(-1, -1), intArrayOf(0, -1), intArrayOf(1, -1),
      intArrayOf(-1, 0), intArrayOf(1, 0),
      intArrayOf(-1, 1), intArrayOf(0, 1), intArrayOf(1, 1),
    )

    private val ORTHO_DIRS = arrayOf(
      intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1),
    )

    private val DIAG_DIRS = arrayOf(
      intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1),
    )

    fun initial(): ChessBoard = fromFen(STARTING_FEN)

    fun fromFen(fen: String): ChessBoard {
      val parts = fen.trim().split(Regex("\\s+"))
      require(parts.size >= 2) { "Invalid FEN: $fen" }
      val squares = arrayOfNulls<Piece>(64)
      val ranks = parts[0].split('/')
      require(ranks.size == 8) { "Invalid FEN board: $fen" }

      for (rIdx in 0..7) {
        val rank = 7 - rIdx
        var file = 0
        for (ch in ranks[rIdx]) {
          if (ch.isDigit()) {
            file += ch - '0'
          } else {
            val piece = Piece.fromFenChar(ch)
            if (piece != null && file in 0..7) {
              squares[SquareUtil.of(file, rank)] = piece
            }
            file++
          }
        }
      }

      val turn = if (parts[1] == "b") PieceColor.BLACK else PieceColor.WHITE
      val castling = if (parts.size > 2) CastlingRights.fromFen(parts[2]) else CastlingRights.NONE
      val ep = if (parts.size > 3 && parts[3] != "-") SquareUtil.fromAlgebraic(parts[3]) else null
      val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
      val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

      val board = ChessBoard(squares, turn, castling, ep, halfMove, fullMove, emptyMap())
      return ChessBoard(squares, turn, castling, ep, halfMove, fullMove, mapOf(board.positionKey() to 1))
    }
  }
}
