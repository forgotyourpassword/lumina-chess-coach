package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceType

/** How much help the learner has asked for on the current move. */
enum class DrillHelp { NONE, NUDGE, SHOW }

enum class DrillTone { RIGHT, WRONG, HINT }

data class DrillMessage(val text: String, val tone: DrillTone)

/**
 * The state of one drill, as an immutable value: every action returns the next state.
 *
 * A right move goes on the board at once. If the drill has a reply to it, [replyPending] holds it until the board
 * has finished showing the learner's move and [applyReply] is called.
 */
data class DrillSession(
  val drill: Drill,
  val board: ChessBoard,
  val plyIndex: Int = 0,
  val selected: Int? = null,
  val legalMoves: List<Move> = emptyList(),
  val pendingPromotion: Pair<Int, Int>? = null,
  val wrongTries: Int = 0,
  val help: DrillHelp = DrillHelp.NONE,
  val message: DrillMessage? = null,
  val solved: Boolean = false,
  val lastMove: Move? = null,
  val animatedMove: Move? = null,
  val rejectedMove: Move? = null,
  val replyPending: Move? = null,
  /** True after "Show me": the remaining moves are played for the learner. */
  val demonstrating: Boolean = false,
) {
  val ply: DrillPly? get() = drill.plies.getOrNull(plyIndex)

  /** True while a touch on the board may start or finish a move. */
  val canMove: Boolean get() = !solved && !demonstrating && replyPending == null && ply != null

  val canShowMe: Boolean get() = canMove && wrongTries >= TRIES_BEFORE_SHOW_ME

  /** Selects a piece, or moves the selected piece. */
  fun tap(square: Int): DrillSession {
    if (!canMove) return this
    val from = selected
    if (from != null) {
      val matches = legalMoves.filter { it.to == square }
      if (matches.isNotEmpty()) return play(matches)
    }
    val piece = board.pieceAt(square)
    return if (piece != null && piece.color == board.sideToMove) {
      copy(selected = square, legalMoves = board.legalMovesFrom(square), pendingPromotion = null, rejectedMove = null)
    } else {
      copy(selected = null, legalMoves = emptyList(), pendingPromotion = null, rejectedMove = null)
    }
  }

  fun drag(from: Int, to: Int): DrillSession {
    if (!canMove) return this
    val matches = board.legalMovesFrom(from).filter { it.to == to }
    if (matches.isEmpty()) return copy(selected = null, legalMoves = emptyList())
    return copy(selected = from, legalMoves = board.legalMovesFrom(from), rejectedMove = null).play(matches)
  }

  fun promote(type: PieceType): DrillSession {
    val (from, to) = pendingPromotion ?: return this
    val move = board.legalMovesFrom(from).firstOrNull { it.to == to && it.promotion == type }
      ?: return cancelPromotion()
    return copy(pendingPromotion = null).attempt(move)
  }

  fun cancelPromotion(): DrillSession =
    copy(pendingPromotion = null, selected = null, legalMoves = emptyList())

  private fun play(matches: List<Move>): DrillSession =
    if (matches.any { it.promotion != null }) {
      copy(pendingPromotion = matches.first().from to matches.first().to)
    } else {
      attempt(matches.first())
    }

  /** Judges a legal [move]. A wrong one leaves the board as it was and sets [rejectedMove]. */
  fun attempt(move: Move): DrillSession {
    val ply = ply ?: return this
    if (solved) return this
    if (!accepts(board, drill, ply, move)) {
      val text = ply.noFor[move.toUci()] ?: ply.no.ifBlank { "Not that one. Try another move." }
      return copy(
        selected = null,
        legalMoves = emptyList(),
        wrongTries = wrongTries + 1,
        rejectedMove = move,
        message = DrillMessage(text, DrillTone.WRONG),
      )
    }
    val after = board.makeMove(move)
    val reply = ply.reply?.let { after.findLegalMoveByUci(it) }
    val moved = copy(
      board = after,
      selected = null,
      legalMoves = emptyList(),
      pendingPromotion = null,
      lastMove = move,
      animatedMove = move,
      rejectedMove = null,
      replyPending = reply,
      wrongTries = 0,
      help = DrillHelp.NONE,
      message = ply.yes.takeIf { it.isNotBlank() }?.let { DrillMessage(it, DrillTone.RIGHT) },
    )
    return if (reply == null) moved.nextPly() else moved
  }

  /** Plays the other side's move, once the learner's move has been shown. Does nothing if there is none. */
  fun applyReply(): DrillSession {
    val reply = replyPending ?: return this
    return copy(
      board = board.makeMove(reply),
      lastMove = reply,
      animatedMove = reply,
      replyPending = null,
    ).nextPly()
  }

  private fun nextPly(): DrillSession =
    copy(plyIndex = plyIndex + 1, solved = plyIndex + 1 >= drill.plies.size)

  /** First press gives the nudge, the second shows the move. */
  fun askForHelp(): DrillSession {
    if (!canMove) return this
    val ply = ply ?: return this
    val next = if (help == DrillHelp.NONE) DrillHelp.NUDGE else DrillHelp.SHOW
    val text = ply.nudge.text.ifBlank { "Look at the marked squares." }
    return copy(help = next, message = DrillMessage(text, DrillTone.HINT), rejectedMove = null)
  }

  /** Plays the right move for the learner, and every move after it. */
  fun showMe(): DrillSession {
    if (!canMove) return this
    return copy(demonstrating = true, rejectedMove = null).demonstrate()
  }

  /** Plays the next move of a demonstration. */
  fun demonstrate(): DrillSession {
    val ply = ply ?: return this
    if (!demonstrating || solved || replyPending != null) return this
    val move = solutionMove(board, drill, ply) ?: return this
    return attempt(move)
  }

  /** Marks to draw for the help level asked for. */
  fun helpMarks(): Map<String, Mark> {
    val ply = ply ?: return emptyMap()
    if (!canMove) return emptyMap()
    return when (help) {
      DrillHelp.NONE -> emptyMap()
      DrillHelp.NUDGE -> ply.nudge.square?.let { mapOf(it to Mark.PIECE) }.orEmpty()
      DrillHelp.SHOW -> ply.show.marks.ifEmpty {
        solutionMove(board, drill, ply)?.toUci()
          ?.let { mapOf(it.substring(0, 2) to Mark.PIECE, it.substring(2, 4) to Mark.GOOD) }
          .orEmpty()
      }
    }
  }

  fun helpArrows(): List<String> {
    val ply = ply ?: return emptyList()
    if (!canMove || help != DrillHelp.SHOW) return emptyList()
    return ply.show.arrows.ifEmpty {
      solutionMove(board, drill, ply)?.toUci()?.let { listOf("${it.take(4)}:good") }.orEmpty()
    }
  }

  companion object {
    const val TRIES_BEFORE_SHOW_ME = 3

    fun start(drill: Drill): DrillSession = DrillSession(drill = drill, board = ChessBoard.fromFen(drill.fen))

    /** True if [move] solves [ply]: it is listed, or the drill asks for mate and it mates. */
    fun accepts(board: ChessBoard, drill: Drill, ply: DrillPly, move: Move): Boolean =
      move.toUci() in ply.accept || (drill.mate && givesMate(board, move))

    fun solutionMove(board: ChessBoard, drill: Drill, ply: DrillPly): Move? =
      ply.accept.firstNotNullOfOrNull { board.findLegalMoveByUci(it) }
        ?: if (drill.mate) board.generateLegalMoves().firstOrNull { givesMate(board, it) } else null

    private fun givesMate(board: ChessBoard, move: Move): Boolean =
      board.makeMove(move).gameStatus() == GameStatus.CHECKMATE
  }
}
