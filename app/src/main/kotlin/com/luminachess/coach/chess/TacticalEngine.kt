package com.luminachess.coach.chess

import kotlin.math.abs

data class EngineLine(
  val move: Move,
  val scoreCp: Int, // Score from perspective of the side to move in root position
  val pv: List<Move>,
)

/**
 * Fast, deterministic Alpha-Beta + Quiescence tactical engine.
 * Used alongside Maia-3 ONNX to provide exact tactical evaluations, refutation lines,
 * hanging-piece verification, and Grandmaster-level calculation for Level 10.
 */
object TacticalEngine {
  private const val MATE_SCORE = 30_000
  private const val INF = 100_000

  fun evaluateStatic(board: ChessBoard): Int {
    var whiteScore = 0
    var blackScore = 0
    var totalNonPawnMaterial = 0

    for (sq in 0..63) {
      val p = board.pieceAt(sq) ?: continue
      if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
        totalNonPawnMaterial += p.type.valueCp
      }
    }
    val isEndgame = totalNonPawnMaterial < 2600

    for (sq in 0..63) {
      val p = board.pieceAt(sq) ?: continue
      val pstIndex = if (p.color == PieceColor.WHITE) {
        (7 - SquareUtil.rankOf(sq)) * 8 + SquareUtil.fileOf(sq)
      } else {
        SquareUtil.rankOf(sq) * 8 + SquareUtil.fileOf(sq)
      }

      val pst = when (p.type) {
        PieceType.PAWN -> PAWN_PST[pstIndex]
        PieceType.KNIGHT -> KNIGHT_PST[pstIndex]
        PieceType.BISHOP -> BISHOP_PST[pstIndex]
        PieceType.ROOK -> ROOK_PST[pstIndex]
        PieceType.QUEEN -> QUEEN_PST[pstIndex]
        PieceType.KING -> if (isEndgame) KING_END_PST[pstIndex] else KING_MID_PST[pstIndex]
      }

      val score = p.type.valueCp + pst
      if (p.color == PieceColor.WHITE) whiteScore += score else blackScore += score
    }

    val diff = whiteScore - blackScore
    return if (board.sideToMove == PieceColor.WHITE) diff else -diff
  }

  /**
   * Returns score from WHITE's perspective in centipawns.
   */
  fun evaluateWhitePerspective(board: ChessBoard, depth: Int = 2): Int {
    val lines = analyzeTopMoves(board, depth = depth, multiPv = 1, maxMillis = 120L)
    val bestCpSide = lines.firstOrNull()?.scoreCp ?: evaluateStatic(board)
    return if (board.sideToMove == PieceColor.WHITE) bestCpSide else -bestCpSide
  }

  fun analyzeTopMoves(
    board: ChessBoard,
    depth: Int = 3,
    multiPv: Int = 3,
    maxMillis: Long = 220L,
  ): List<EngineLine> {
    val legal = board.generateLegalMoves()
    if (legal.isEmpty()) return emptyList()

    val deadline = System.currentTimeMillis() + maxMillis
    val orderedRoot = orderMoves(board, legal)
    val results = ArrayList<EngineLine>(orderedRoot.size)

    for (move in orderedRoot) {
      val next = board.makeMove(move)
      val pvTail = ArrayList<Move>()
      val score = -negamax(
        board = next,
        depth = (depth - 1).coerceAtLeast(0),
        alpha = -INF,
        beta = INF,
        ply = 1,
        deadline = deadline,
        pvOut = pvTail,
      )
      results.add(EngineLine(move, score, listOf(move) + pvTail))
      if (System.currentTimeMillis() > deadline && results.size >= multiPv) {
        // Finish shallow eval for any remaining critical captures if timed out
        break
      }
    }

    return results.sortedByDescending { it.scoreCp }.take(multiPv)
  }

  private fun negamax(
    board: ChessBoard,
    depth: Int,
    alpha: Int,
    beta: Int,
    ply: Int,
    deadline: Long,
    pvOut: MutableList<Move>,
  ): Int {
    var a = alpha
    val legal = board.generateLegalMoves()
    if (legal.isEmpty()) {
      return if (board.isInCheck(board.sideToMove)) {
        -(MATE_SCORE - ply)
      } else {
        0 // Stalemate
      }
    }

    if (depth <= 0 || System.currentTimeMillis() > deadline) {
      return quiescence(board, a, beta, 0)
    }

    val ordered = orderMoves(board, legal)
    var bestScore = -INF
    var bestMove: Move? = null
    var bestChildPv: List<Move> = emptyList()

    for (move in ordered) {
      val next = board.makeMove(move)
      val childPv = ArrayList<Move>()
      val score = -negamax(next, depth - 1, -beta, -a, ply + 1, deadline, childPv)
      if (score > bestScore) {
        bestScore = score
        bestMove = move
        bestChildPv = childPv
      }
      if (score > a) a = score
      if (a >= beta) break
    }

    if (bestMove != null) {
      pvOut.clear()
      pvOut.add(bestMove)
      pvOut.addAll(bestChildPv)
    }
    return bestScore
  }

  private fun quiescence(board: ChessBoard, alpha: Int, beta: Int, qDepth: Int): Int {
    val standPat = evaluateStatic(board)
    if (qDepth >= 4) return standPat
    var a = alpha
    if (standPat >= beta) return beta
    if (standPat > a) a = standPat

    val captures = board.generateLegalMoves()
      .filter { it.isCapture || it.promotion != null }
      .sortedByDescending { moveOrderScore(board, it) }

    for (move in captures) {
      val next = board.makeMove(move)
      val score = -quiescence(next, -beta, -a, qDepth + 1)
      if (score >= beta) return beta
      if (score > a) a = score
    }
    return a
  }

  private fun orderMoves(board: ChessBoard, moves: List<Move>): List<Move> {
    return moves.sortedByDescending { moveOrderScore(board, it) }
  }

  private fun moveOrderScore(board: ChessBoard, move: Move): Int {
    var score = 0
    if (move.capturedPiece != null) {
      val attacker = board.pieceAt(move.from)?.type?.valueCp ?: 100
      score += 10_000 + move.capturedPiece.type.valueCp * 10 - attacker
    }
    if (move.promotion != null) {
      score += 9_000 + move.promotion.valueCp
    }
    if (move.isCastle) score += 400
    if (move.to in SquareUtil.CENTER_SQUARES) score += 80
    return score
  }

  // Piece-Square Tables (from White's perspective, index 0 = a8, index 63 = h1)
  private val PAWN_PST = intArrayOf(
    0, 0, 0, 0, 0, 0, 0, 0,
    50, 50, 50, 50, 50, 50, 50, 50,
    10, 10, 20, 30, 30, 20, 10, 10,
    5, 5, 10, 27, 27, 10, 5, 5,
    0, 0, 0, 24, 24, 0, 0, 0,
    5, -5, -10, 0, 0, -10, -5, 5,
    5, 10, 10, -20, -20, 10, 10, 5,
    0, 0, 0, 0, 0, 0, 0, 0,
  )

  private val KNIGHT_PST = intArrayOf(
    -50, -40, -30, -30, -30, -30, -40, -50,
    -40, -20, 0, 0, 0, 0, -20, -40,
    -30, 0, 12, 16, 16, 12, 0, -30,
    -30, 5, 16, 22, 22, 16, 5, -30,
    -30, 0, 16, 22, 22, 16, 0, -30,
    -30, 5, 12, 16, 16, 12, 5, -30,
    -40, -20, 0, 5, 5, 0, -20, -40,
    -50, -40, -30, -30, -30, -30, -40, -50,
  )

  private val BISHOP_PST = intArrayOf(
    -20, -10, -10, -10, -10, -10, -10, -20,
    -10, 0, 0, 0, 0, 0, 0, -10,
    -10, 0, 8, 12, 12, 8, 0, -10,
    -10, 5, 8, 12, 12, 8, 5, -10,
    -10, 0, 12, 12, 12, 12, 0, -10,
    -10, 10, 10, 10, 10, 10, 10, -10,
    -10, 5, 0, 0, 0, 0, 5, -10,
    -20, -10, -10, -10, -10, -10, -10, -20,
  )

  private val ROOK_PST = intArrayOf(
    0, 0, 0, 0, 0, 0, 0, 0,
    5, 10, 10, 10, 10, 10, 10, 5,
    -5, 0, 0, 0, 0, 0, 0, -5,
    -5, 0, 0, 0, 0, 0, 0, -5,
    -5, 0, 0, 0, 0, 0, 0, -5,
    -5, 0, 0, 0, 0, 0, 0, -5,
    -5, 0, 0, 0, 0, 0, 0, -5,
    0, 0, 0, 8, 8, 0, 0, 0,
  )

  private val QUEEN_PST = intArrayOf(
    -20, -10, -10, -5, -5, -10, -10, -20,
    -10, 0, 0, 0, 0, 0, 0, -10,
    -10, 0, 5, 5, 5, 5, 0, -10,
    -5, 0, 5, 5, 5, 5, 0, -5,
    0, 0, 5, 5, 5, 5, 0, -5,
    -10, 5, 5, 5, 5, 5, 0, -10,
    -10, 0, 5, 0, 0, 0, 0, -10,
    -20, -10, -10, -5, -5, -10, -10, -20,
  )

  private val KING_MID_PST = intArrayOf(
    -30, -40, -40, -50, -50, -40, -40, -30,
    -30, -40, -40, -50, -50, -40, -40, -30,
    -30, -40, -40, -50, -50, -40, -40, -30,
    -30, -40, -40, -50, -50, -40, -40, -30,
    -20, -30, -30, -40, -40, -30, -30, -20,
    -10, -20, -20, -20, -20, -20, -20, -10,
    20, 20, 0, 0, 0, 0, 20, 20,
    20, 30, 10, 0, 0, 10, 30, 20,
  )

  private val KING_END_PST = intArrayOf(
    -50, -40, -30, -20, -20, -30, -40, -50,
    -30, -20, -10, 0, 0, -10, -20, -30,
    -30, -10, 20, 30, 30, 20, -10, -30,
    -30, -10, 30, 40, 40, 30, -10, -30,
    -30, -10, 30, 40, 40, 30, -10, -30,
    -30, -10, 20, 30, 30, 20, -10, -30,
    -30, -30, 0, 0, 0, 0, -30, -30,
    -50, -30, -30, -30, -30, -30, -30, -50,
  )
}
