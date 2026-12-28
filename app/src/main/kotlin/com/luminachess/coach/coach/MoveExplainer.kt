package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.chess.TacticalEngine
import kotlin.math.abs

/**
 * Deterministic Beginner Chess Pedagogy Explanation Engine.
 * Translates engine evaluations + board geometry into plain-English coaching,
 * shadow-highlighted squares, translucent arrows, and 'See Why' ghost replays.
 */
object MoveExplainer {

  fun evaluateAndExplain(
    boardBefore: ChessBoard,
    playedMove: Move,
    boardAfter: ChessBoard,
    moveSan: String,
    chapterFocusTag: String? = null,
  ): CoachFeedback {
    val moverColor = boardBefore.sideToMove
    val oppColor = moverColor.opposite()
    val movedPiece = boardBefore.pieceAt(playedMove.from)

    val topBefore = TacticalEngine.analyzeTopMoves(boardBefore, depth = 3, multiPv = 3, maxMillis = 180L)
    val bestBefore = topBefore.firstOrNull()
    val bestCpBefore = bestBefore?.scoreCp ?: TacticalEngine.evaluateStatic(boardBefore)

    val oppReplyLines = TacticalEngine.analyzeTopMoves(boardAfter, depth = 2, multiPv = 2, maxMillis = 140L)
    val bestReply = oppReplyLines.firstOrNull()
    val playedCp = if (boardAfter.gameStatus() == GameStatus.CHECKMATE) {
      30_000
    } else if (boardAfter.gameStatus() == GameStatus.STALEMATE) {
      0
    } else {
      -(bestReply?.scoreCp ?: TacticalEngine.evaluateStatic(boardAfter))
    }

    val cpLoss = (bestCpBefore - playedCp).coerceAtLeast(0)
    val evalWhite = if (moverColor == PieceColor.WHITE) playedCp else -playedCp
    val evalLabel = formatEvalLabel(evalWhite, moverColor)

    val toAlg = SquareUtil.toAlgebraic(playedMove.to)
    val fromAlg = SquareUtil.toAlgebraic(playedMove.from)
    val pieceName = movedPiece?.type?.displayName ?: "Piece"

    // 1. CHECKMATE DELIVERED
    if (boardAfter.gameStatus() == GameStatus.CHECKMATE) {
      val oppKingSq = boardAfter.findKingSquare(oppColor)
      return CoachFeedback(
        verdict = MoveVerdict.BRILLIANT,
        conceptTag = "Checkmate!",
        moveSan = moveSan,
        evalLabel = "Checkmate",
        evalCpWhite = if (moverColor == PieceColor.WHITE) 30_000 else -30_000,
        explanation = "Checkmate! Your $pieceName on $toAlg attacks the opponent's King and leaves zero safe escape squares. Game over — well played!",
        highlights = listOfNotNull(
          SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Winning $pieceName"),
          if (oppKingSq >= 0) SquareHighlight(oppKingSq, ShadowColor.CRIMSON, "${SquareUtil.toAlgebraic(oppKingSq)}: Trapped King") else null,
        ),
        arrows = if (oppKingSq >= 0) listOf(BoardArrow(playedMove.to, oppKingSq, ShadowColor.EMERALD)) else emptyList(),
      )
    }

    // 2. STALEMATE BLUNDER WHEN WINNING
    if (boardAfter.gameStatus() == GameStatus.STALEMATE && bestCpBefore > 250) {
      val oppKingSq = boardAfter.findKingSquare(oppColor)
      return CoachFeedback(
        verdict = MoveVerdict.BLUNDER,
        conceptTag = "Stalemate Trap",
        moveSan = moveSan,
        evalLabel = "Draw (Stalemate)",
        evalCpWhite = 0,
        explanation = "Careful! $moveSan left your opponent with no legal moves while NOT in check, turning a winning position into a draw (Stalemate). Always give check or leave them a square when ahead!",
        highlights = listOfNotNull(
          SquareHighlight(playedMove.to, ShadowColor.CRIMSON, "$toAlg: Caused Stalemate"),
          if (oppKingSq >= 0) SquareHighlight(oppKingSq, ShadowColor.AMBER, "${SquareUtil.toAlgebraic(oppKingSq)}: No Legal Moves") else null,
        ),
        arrows = emptyList(),
        betterMove = bestBefore?.move,
        canTryAgain = true,
      )
    }

    // 3. MISSED MATE IN 1
    if (bestBefore != null && bestCpBefore > 20_000 && playedCp < 20_000) {
      val mateSan = boardBefore.toSan(bestBefore.move)
      return CoachFeedback(
        verdict = MoveVerdict.BLUNDER,
        conceptTag = "Missed Checkmate",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "You had an immediate checkmate on the board! Playing $mateSan would have ended the game right away. Remember your CCA habit: always scan Checks first!",
        highlights = listOf(
          SquareHighlight(playedMove.to, ShadowColor.CRIMSON, "$toAlg: Played Move"),
          SquareHighlight(bestBefore.move.from, ShadowColor.SAPPHIRE, "${SquareUtil.toAlgebraic(bestBefore.move.from)}: Mating Piece"),
          SquareHighlight(bestBefore.move.to, ShadowColor.EMERALD, "${SquareUtil.toAlgebraic(bestBefore.move.to)}: Checkmate Square"),
        ),
        arrows = listOf(BoardArrow(bestBefore.move.from, bestBefore.move.to, ShadowColor.EMERALD, dashed = true)),
        ghostSteps = listOf(GhostStep(bestBefore.move, "$mateSan delivers immediate checkmate!")),
        betterMove = bestBefore.move,
        canTryAgain = true,
      )
    }

    // 4. HANGING PIECE / BLUNDER CHECK
    if (cpLoss >= 220) {
      val hangingAfter = boardAfter.findHangingPieces(moverColor)
      val movedPieceHanging = playedMove.to in hangingAfter
      val otherHanging = hangingAfter.firstOrNull { it != playedMove.to }

      if (movedPieceHanging && bestReply != null && bestReply.move.to == playedMove.to) {
        val attackerSq = bestReply.move.from
        val attackerName = boardAfter.pieceAt(attackerSq)?.type?.displayName ?: "piece"
        val attackerAlg = SquareUtil.toAlgebraic(attackerSq)
        val replySan = boardAfter.toSan(bestReply.move)
        return CoachFeedback(
          verdict = MoveVerdict.BLUNDER,
          conceptTag = "Hanging Piece (CCA)",
          moveSan = moveSan,
          evalLabel = evalLabel,
          evalCpWhite = evalWhite,
          explanation = "Watch out! Moving your $pieceName to $toAlg puts it directly in danger. Opponent's $attackerName on $attackerAlg can capture it ($replySan). Before letting go of a piece, check if the destination square is safely defended!",
          highlights = listOf(
            SquareHighlight(playedMove.to, ShadowColor.CRIMSON, "$toAlg: Vulnerable $pieceName"),
            SquareHighlight(attackerSq, ShadowColor.SAPPHIRE, "$attackerAlg: Attacker ($attackerName)"),
          ),
          arrows = listOf(BoardArrow(attackerSq, playedMove.to, ShadowColor.CRIMSON)),
          ghostSteps = listOf(GhostStep(bestReply.move, "Opponent plays $replySan and captures your $pieceName!")),
          betterMove = bestBefore?.move,
          canTryAgain = true,
        )
      }

      if (otherHanging != null) {
        val loosePiece = boardAfter.pieceAt(otherHanging)
        val looseAlg = SquareUtil.toAlgebraic(otherHanging)
        val attackerSq = boardAfter.attackersOf(otherHanging, oppColor).firstOrNull()
        val attackerAlg = attackerSq?.let { SquareUtil.toAlgebraic(it) }
        val attackerName = attackerSq?.let { boardAfter.pieceAt(it)?.type?.displayName } ?: "piece"
        val punishMove = bestReply?.move
        val punishSan = punishMove?.let { boardAfter.toSan(it) }
        return CoachFeedback(
          verdict = MoveVerdict.BLUNDER,
          conceptTag = "Undefended Piece",
          moveSan = moveSan,
          evalLabel = evalLabel,
          evalCpWhite = evalWhite,
          explanation = "Careful! Playing $moveSan left your ${loosePiece?.type?.displayName ?: "piece"} on $looseAlg undefended. ${if (attackerAlg != null) "Your opponent's $attackerName on $attackerAlg is threatening to take it" else "It can be captured for free"}! Use the CCA blunder check to scan for loose pieces.",
          highlights = listOfNotNull(
            SquareHighlight(playedMove.to, ShadowColor.AMBER, "$toAlg: Your Move"),
            SquareHighlight(otherHanging, ShadowColor.CRIMSON, "$looseAlg: Loose ${loosePiece?.type?.displayName ?: "Piece"}"),
            attackerSq?.let { SquareHighlight(it, ShadowColor.SAPPHIRE, "$attackerAlg: Threatening $attackerName") },
          ),
          arrows = listOfNotNull(attackerSq?.let { BoardArrow(it, otherHanging, ShadowColor.CRIMSON) }),
          ghostSteps = if (punishMove != null && punishSan != null) {
            listOf(GhostStep(punishMove, "Opponent punishes with $punishSan!"))
          } else {
            emptyList()
          },
          betterMove = bestBefore?.move,
          canTryAgain = true,
        )
      }

      // Missed free capture or strong tactic
      if (bestBefore != null && bestBefore.move.isCapture && !playedMove.isCapture) {
        val capName = bestBefore.move.capturedPiece?.type?.displayName ?: "piece"
        val capAlg = SquareUtil.toAlgebraic(bestBefore.move.to)
        val bestSan = boardBefore.toSan(bestBefore.move)
        return CoachFeedback(
          verdict = MoveVerdict.MISTAKE,
          conceptTag = "Missed Capture",
          moveSan = moveSan,
          evalLabel = evalLabel,
          evalCpWhite = evalWhite,
          explanation = "You had a strong capture available! Instead of $moveSan, capturing the $capName on $capAlg with $bestSan wins valuable material. Remember the second C in CCA: always scan Captures!",
          highlights = listOf(
            SquareHighlight(playedMove.to, ShadowColor.AMBER, "$toAlg: Played"),
            SquareHighlight(bestBefore.move.from, ShadowColor.SAPPHIRE, "${SquareUtil.toAlgebraic(bestBefore.move.from)}: Attacker"),
            SquareHighlight(bestBefore.move.to, ShadowColor.EMERALD, "$capAlg: Target $capName"),
          ),
          arrows = listOf(BoardArrow(bestBefore.move.from, bestBefore.move.to, ShadowColor.EMERALD, dashed = true)),
          ghostSteps = listOf(GhostStep(bestBefore.move, "$bestSan wins the $capName on $capAlg!")),
          betterMove = bestBefore.move,
          canTryAgain = true,
        )
      }

      // Generic blunder with tactical refutation
      val replyMove = bestReply?.move
      val replySan = replyMove?.let { boardAfter.toSan(it) }
      val bestSan = bestBefore?.move?.let { boardBefore.toSan(it) }
      return CoachFeedback(
        verdict = if (cpLoss >= 320) MoveVerdict.BLUNDER else MoveVerdict.MISTAKE,
        conceptTag = "Tactical Risk",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = buildString {
          append("$moveSan runs into trouble. ")
          if (replySan != null) append("Your opponent can respond strongly with $replySan. ")
          if (bestSan != null) append("A safer, stronger choice here was $bestSan.")
        },
        highlights = listOfNotNull(
          SquareHighlight(playedMove.to, ShadowColor.CRIMSON, "$toAlg: Risky Square"),
          replyMove?.let { SquareHighlight(it.from, ShadowColor.SAPPHIRE, "${SquareUtil.toAlgebraic(it.from)}: Opponent Counter") },
          bestBefore?.move?.let { SquareHighlight(it.to, ShadowColor.EMERALD, "${SquareUtil.toAlgebraic(it.to)}: Safer Idea") },
        ),
        arrows = listOfNotNull(
          replyMove?.let { BoardArrow(it.from, it.to, ShadowColor.CRIMSON) },
          bestBefore?.move?.let { BoardArrow(it.from, it.to, ShadowColor.EMERALD, dashed = true) },
        ),
        ghostSteps = if (replyMove != null && replySan != null) {
          listOf(GhostStep(replyMove, "Opponent counters with $replySan!"))
        } else {
          emptyList()
        },
        betterMove = bestBefore?.move,
        canTryAgain = true,
      )
    }

    // 5. DETECT FORK / DOUBLE ATTACK LANDED BY PLAYER!
    val forkedTargets = detectForkTargets(boardAfter, playedMove.to, moverColor)
    if (forkedTargets.size >= 2 && cpLoss < 90) {
      val t1 = forkedTargets[0]
      val t2 = forkedTargets[1]
      val t1Name = boardAfter.pieceAt(t1)?.type?.displayName ?: "piece"
      val t2Name = boardAfter.pieceAt(t2)?.type?.displayName ?: "piece"
      val t1Alg = SquareUtil.toAlgebraic(t1)
      val t2Alg = SquareUtil.toAlgebraic(t2)
      return CoachFeedback(
        verdict = MoveVerdict.BRILLIANT,
        conceptTag = "Double Attack / Fork!",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "Fantastic tactical vision! Your $pieceName on $toAlg attacks the $t1Name on $t1Alg and the $t2Name on $t2Alg at the exact same time. Your opponent can only save one!",
        highlights = listOf(
          SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Forking $pieceName"),
          SquareHighlight(t1, ShadowColor.CRIMSON, "$t1Alg: Target $t1Name"),
          SquareHighlight(t2, ShadowColor.CRIMSON, "$t2Alg: Target $t2Name"),
        ),
        arrows = listOf(
          BoardArrow(playedMove.to, t1, ShadowColor.CRIMSON),
          BoardArrow(playedMove.to, t2, ShadowColor.CRIMSON),
        ),
      )
    }

    // 6. INACCURACY (100..219 cp loss)
    if (cpLoss in 100..219 && bestBefore != null && bestBefore.move != playedMove) {
      val bestSan = boardBefore.toSan(bestBefore.move)
      val bestToAlg = SquareUtil.toAlgebraic(bestBefore.move.to)
      val reason = when {
        bestBefore.move.isCastle -> "Castling ($bestSan) tucks your King behind a pawn shield and activates your Rook."
        bestBefore.move.to in SquareUtil.CENTER_SQUARES -> "$bestSan claims key central space ($bestToAlg) and keeps your pieces active."
        bestBefore.move.isCapture -> "$bestSan wins a clean capture on $bestToAlg."
        else -> "$bestSan puts your piece on a more active square ($bestToAlg)."
      }
      return CoachFeedback(
        verdict = MoveVerdict.INACCURACY,
        conceptTag = chapterFocusTag ?: "Stronger Option",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "$moveSan is playable, though a bit slow. $reason",
        highlights = listOf(
          SquareHighlight(playedMove.to, ShadowColor.AMBER, "$toAlg: Played Move"),
          SquareHighlight(bestBefore.move.from, ShadowColor.SAPPHIRE, "${SquareUtil.toAlgebraic(bestBefore.move.from)}: Suggested Piece"),
          SquareHighlight(bestBefore.move.to, ShadowColor.EMERALD, "$bestToAlg: Stronger Square"),
        ),
        arrows = listOf(BoardArrow(bestBefore.move.from, bestBefore.move.to, ShadowColor.EMERALD, dashed = true)),
        ghostSteps = listOf(GhostStep(bestBefore.move, "$bestSan improves your position cleanly.")),
        betterMove = bestBefore.move,
        canTryAgain = true,
      )
    }

    // 7. GREAT / GOOD POSITIVE REINFORCEMENT EXPLANATIONS!
    // Castling
    if (playedMove.isCastle) {
      val rookTo = if (playedMove.isCastleKingside) {
        if (moverColor == PieceColor.WHITE) 5 else 61
      } else {
        if (moverColor == PieceColor.WHITE) 3 else 59
      }
      return CoachFeedback(
        verdict = MoveVerdict.GREAT,
        conceptTag = "King Safety",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "Great move! Castling tucks your King safely behind a wall of pawns on $toAlg and brings your Rook into the game on ${SquareUtil.toAlgebraic(rookTo)} in one turn.",
        highlights = listOf(
          SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Safe King"),
          SquareHighlight(rookTo, ShadowColor.SAPPHIRE, "${SquareUtil.toAlgebraic(rookTo)}: Activated Rook"),
        ),
        arrows = listOf(BoardArrow(playedMove.from, playedMove.to, ShadowColor.EMERALD)),
      )
    }

    // Winning / Good Capture
    if (playedMove.isCapture && playedMove.capturedPiece != null) {
      val capName = playedMove.capturedPiece.type.displayName
      val capPts = playedMove.capturedPiece.type.points
      return CoachFeedback(
        verdict = if (cpLoss <= 30) MoveVerdict.GREAT else MoveVerdict.GOOD,
        conceptTag = "Material Gain",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "Nice capture! Your $pieceName takes the $capName (+$capPts pts) on $toAlg cleanly without losing material in return.",
        highlights = listOf(
          SquareHighlight(playedMove.from, ShadowColor.SAPPHIRE, "$fromAlg: Origin"),
          SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Captured $capName"),
        ),
        arrows = listOf(BoardArrow(playedMove.from, playedMove.to, ShadowColor.EMERALD)),
      )
    }

    // Opening Center Control & Development (first 10 full moves)
    val isEarlyGame = boardBefore.fullMoveNumber <= 10
    val isDevelopment = movedPiece != null &&
      (movedPiece.type == PieceType.KNIGHT || movedPiece.type == PieceType.BISHOP) &&
      ((moverColor == PieceColor.WHITE && SquareUtil.rankOf(playedMove.from) == 0) ||
        (moverColor == PieceColor.BLACK && SquareUtil.rankOf(playedMove.from) == 7))

    if (isEarlyGame && isDevelopment) {
      val controlledCenter = SquareUtil.CENTER_SQUARES.filter { sq ->
        boardAfter.attackersOf(sq, moverColor).contains(playedMove.to)
      }
      val hl = mutableListOf(
        SquareHighlight(playedMove.from, ShadowColor.SAPPHIRE, "$fromAlg: Developed From"),
        SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Active $pieceName"),
      )
      val arrows = mutableListOf(BoardArrow(playedMove.from, playedMove.to, ShadowColor.EMERALD))
      for (csq in controlledCenter.take(2)) {
        hl.add(SquareHighlight(csq, ShadowColor.AMBER, "${SquareUtil.toAlgebraic(csq)}: Center Control"))
        arrows.add(BoardArrow(playedMove.to, csq, ShadowColor.AMBER, dashed = true))
      }
      val centerPhrase = if (controlledCenter.isNotEmpty()) {
        " and exerts pressure on the center (${controlledCenter.joinToString(", ") { SquareUtil.toAlgebraic(it) }})"
      } else {
        " and helps clear your back rank for castling"
      }
      return CoachFeedback(
        verdict = MoveVerdict.GREAT,
        conceptTag = "Opening Development",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "Excellent opening principle! Developing your $pieceName to $toAlg brings a new piece into the fight$centerPhrase.",
        highlights = hl,
        arrows = arrows,
      )
    }

    // Center Pawn Claim
    if (isEarlyGame && movedPiece?.type == PieceType.PAWN && playedMove.to in SquareUtil.CENTER_SQUARES) {
      return CoachFeedback(
        verdict = MoveVerdict.GREAT,
        conceptTag = "Center Control",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "Strong central move! Placing your pawn on $toAlg stakes a claim in the center of the board and opens diagonal lanes for your Bishop and Queen.",
        highlights = listOf(
          SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Center Pawn"),
        ) + SquareUtil.CENTER_SQUARES.filter { it != playedMove.to }.take(2).map {
          SquareHighlight(it, ShadowColor.AMBER, "${SquareUtil.toAlgebraic(it)}: Center Zone")
        },
        arrows = listOf(BoardArrow(playedMove.from, playedMove.to, ShadowColor.EMERALD)),
      )
    }

    // Giving Check safely
    if (boardAfter.isInCheck(oppColor)) {
      val oppKingSq = boardAfter.findKingSquare(oppColor)
      return CoachFeedback(
        verdict = MoveVerdict.GREAT,
        conceptTag = "Forcing Check",
        moveSan = moveSan,
        evalLabel = evalLabel,
        evalCpWhite = evalWhite,
        explanation = "Good forcing check! $moveSan puts the opponent's King in check, forcing them to defend immediately instead of carrying out their own plan.",
        highlights = listOfNotNull(
          SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Checking $pieceName"),
          if (oppKingSq >= 0) SquareHighlight(oppKingSq, ShadowColor.CRIMSON, "${SquareUtil.toAlgebraic(oppKingSq)}: King in Check") else null,
        ),
        arrows = if (oppKingSq >= 0) listOf(BoardArrow(playedMove.to, oppKingSq, ShadowColor.CRIMSON)) else emptyList(),
      )
    }

    // Default Solid / Good move
    return CoachFeedback(
      verdict = if (cpLoss <= 25) MoveVerdict.GREAT else MoveVerdict.GOOD,
      conceptTag = chapterFocusTag ?: "Solid Positioning",
      moveSan = moveSan,
      evalLabel = evalLabel,
      evalCpWhite = evalWhite,
      explanation = if (cpLoss <= 25) {
        "Strong, accurate move! Moving your $pieceName to $toAlg keeps your pieces coordinated and avoids tactical weaknesses."
      } else {
        "Solid move. Your $pieceName safely relocates to $toAlg without hanging material. Keep scanning Checks, Captures, and Attacks next turn."
      },
      highlights = listOf(
        SquareHighlight(playedMove.from, ShadowColor.SAPPHIRE, "$fromAlg: From"),
        SquareHighlight(playedMove.to, ShadowColor.EMERALD, "$toAlg: Safe $pieceName"),
      ),
      arrows = listOf(BoardArrow(playedMove.from, playedMove.to, ShadowColor.EMERALD)),
    )
  }

  /**
   * Builds a live Coach Hint showing the strongest move with emerald shadow highlight.
   */
  fun buildHint(board: ChessBoard): CoachFeedback? {
    val best = TacticalEngine.analyzeTopMoves(board, depth = 3, multiPv = 1, maxMillis = 200L).firstOrNull()
      ?: return null
    val piece = board.pieceAt(best.move.from)
    val san = board.toSan(best.move)
    val fromAlg = SquareUtil.toAlgebraic(best.move.from)
    val toAlg = SquareUtil.toAlgebraic(best.move.to)
    val reason = when {
      best.move.isCastle -> "Castling keeps your King safe and brings your Rook into play."
      best.move.isCapture -> "Look closely at the capture on $toAlg—it wins material!"
      board.makeMove(best.move).isInCheck(board.sideToMove.opposite()) -> "This forcing check puts immediate pressure on your opponent's King."
      best.move.to in SquareUtil.CENTER_SQUARES -> "This move fights for the crucial central squares."
      else -> "This puts your ${piece?.type?.displayName ?: "piece"} on a much more active, well-defended square."
    }
    return CoachFeedback(
      verdict = MoveVerdict.LESSON_TIP,
      conceptTag = "Coach Hint",
      moveSan = "Try $san",
      evalLabel = formatEvalLabel(
        if (board.sideToMove == PieceColor.WHITE) best.scoreCp else -best.scoreCp,
        board.sideToMove,
      ),
      evalCpWhite = if (board.sideToMove == PieceColor.WHITE) best.scoreCp else -best.scoreCp,
      explanation = "Consider moving your ${piece?.type?.displayName ?: "piece"} from $fromAlg to $toAlg ($san). $reason",
      highlights = listOf(
        SquareHighlight(best.move.from, ShadowColor.SAPPHIRE, "$fromAlg: Move This Piece"),
        SquareHighlight(best.move.to, ShadowColor.EMERALD, "$toAlg: Target Square"),
      ),
      arrows = listOf(BoardArrow(best.move.from, best.move.to, ShadowColor.EMERALD, dashed = true)),
      betterMove = best.move,
    )
  }

  private fun detectForkTargets(boardAfter: ChessBoard, attackerSq: Int, attackerColor: PieceColor): List<Int> {
    val attacker = boardAfter.pieceAt(attackerSq) ?: return emptyList()
    val oppColor = attackerColor.opposite()
    val targets = ArrayList<Int>()
    for ((sq, piece) in boardAfter.allPieces(oppColor)) {
      val valuable = piece.type == PieceType.KING ||
        piece.type.points >= attacker.type.points ||
        boardAfter.attackersOf(sq, oppColor).isEmpty()
      if (valuable && attackerSq in boardAfter.attackersOf(sq, attackerColor)) {
        targets.add(sq)
      }
    }
    return targets.sortedByDescending { boardAfter.pieceAt(it)?.type?.valueCp ?: 0 }
  }

  fun formatEvalLabel(evalCpWhite: Int, perspective: PieceColor): String {
    val pov = if (perspective == PieceColor.WHITE) evalCpWhite else -evalCpWhite
    if (abs(pov) > 20_000) return if (pov > 0) "Mate Ahead" else "Mate Threat"
    val pawns = pov / 100.0
    val sign = if (pawns > 0.15) "+" else ""
    val word = when {
      pawns >= 2.0 -> "Winning"
      pawns >= 0.6 -> "Better"
      pawns > -0.6 -> "Balanced"
      pawns > -2.0 -> "Behind"
      else -> "Danger"
    }
    return "$sign${"%.1f".format(pawns)} $word"
  }
}
