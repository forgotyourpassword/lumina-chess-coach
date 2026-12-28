package com.luminachess.coach.ui.board

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.coach.Beat
import com.luminachess.coach.coach.BoardSide
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.Grade
import com.luminachess.coach.coach.Mark

// A clip worked out ahead of playing it: each beat's position, motion and overlays. No Android here.

internal const val POP_MILLIS = 150
internal const val DRAW_MILLIS = 240
internal const val REACH_STEP_MILLIS = 70
internal const val TALLY_STEP_MILLIS = 90
internal const val ESCAPE_STEP_MILLIS = 70
internal const val PROMOTION_POP_MILLIS = 220

private const val EMPTY_FEN = "8/8/8/8/8/8/8/8 w - - 0 1"

internal data class SquareLabel(val square: Int, val text: String)

internal data class BumpMove(val piece: Piece, val from: Int, val to: Int)

internal data class Reach(val from: Int, val targets: List<ReachTarget>)

internal enum class StampKind { CHECK, MATE, STALEMATE, WINS, MISTAKE }

internal data class Stamp(val kind: StampKind, val text: String)

/**
 * One beat, ready to draw. [before] is the position it starts from and [board] the one after its move.
 * A move, bump or overlay that cannot be read is left out.
 */
internal data class ClipFrame(
  val beat: Beat,
  val before: ChessBoard,
  val board: ChessBoard,
  val move: Move? = null,
  val motion: MoveMotion? = null,
  val bump: BumpMove? = null,
  val marks: Map<Int, Mark> = emptyMap(),
  val labels: List<SquareLabel> = emptyList(),
  val arrows: List<ArrowSpec> = emptyList(),
  val reach: Reach? = null,
  val tally: Tally? = null,
  val escape: EscapeMap? = null,
  val ray: Ray? = null,
  val locks: List<Int> = emptyList(),
  val stamps: List<Stamp> = emptyList(),
  /** The beat before was already dimmed, so this one does not fade the dimming in again. */
  val dimsFromStart: Boolean = false,
) {
  /** Overlays that describe the position appear once the move has landed. */
  val revealStartMillis: Int get() = motion?.durationMillis ?: 0

  /** A bump waits for the move, if the beat has one. */
  val bumpStartMillis: Int get() = motion?.durationMillis ?: 0

  private val revealMillis: Int
    get() = maxOf(
      if (marks.isNotEmpty() || labels.isNotEmpty() || locks.isNotEmpty()) POP_MILLIS else 0,
      if (arrows.isNotEmpty() || ray != null) DRAW_MILLIS else 0,
      reach?.targets?.size?.let { staggered(it, REACH_STEP_MILLIS, POP_MILLIS) } ?: 0,
      tally?.let { staggered(it.attackers.size + it.defenders.size, TALLY_STEP_MILLIS, DRAW_MILLIS) } ?: 0,
      escape?.let { staggered(it.squares.size, ESCAPE_STEP_MILLIS, POP_MILLIS) } ?: 0,
      if (motion?.promotion != null) PROMOTION_POP_MILLIS else 0,
    )

  /** How long until everything in the beat has arrived. */
  val actionMillis: Int
    get() = maxOf(
      revealStartMillis + revealMillis,
      if (bump != null) bumpStartMillis + BUMP_MILLIS else 0,
    )

  /** Whether the squares that are not part of the point are dimmed. */
  val dims: Boolean
    get() = marks.isNotEmpty() || reach != null || tally != null || escape != null || ray != null

  /** The squares that stay bright. */
  val focus: Set<Int> by lazy {
    buildSet {
      addAll(marks.keys)
      reach?.let { r -> add(r.from); r.targets.forEach { add(it.square) } }
      tally?.let { add(it.target); addAll(it.attackers); addAll(it.defenders) }
      escape?.let { add(it.king); addAll(it.squares.keys) }
      ray?.let { add(it.from); addAll(it.squares) }
      arrows.forEach { add(it.from); add(it.to) }
      labels.forEach { add(it.square) }
      addAll(locks)
      motion?.slides?.forEach { add(it.from); add(it.to) }
      bump?.let { add(it.from); add(it.to) }
    }
  }

  private fun staggered(count: Int, step: Int, each: Int): Int = if (count == 0) 0 else (count - 1) * step + each
}

internal class ClipScript(val flipped: Boolean, val frames: List<ClipFrame>) {
  val timeline = ClipTimeline(
    frames.mapIndexed { i, frame -> BeatTiming(frame.actionMillis, holdMillis(frame.beat.say, i == frames.lastIndex)) },
  )
}

/** How much a beat draws over the board. */
private val ClipFrame.overlayWeight: Int
  get() = (reach?.targets?.size ?: 0) +
    (tally?.let { 1 + 2 * (it.attackers.size + it.defenders.size) } ?: 0) +
    (escape?.squares?.size ?: 0) +
    (ray?.squares?.size ?: 0) +
    3 * arrows.size +
    marks.size +
    locks.size +
    (if (bump != null) 2 else 0) +
    (if (move != null) 1 else 0)

/** The beat that shows the most, for a still picture of the clip. Of two that show as much, the later one. */
internal fun tellingBeat(script: ClipScript): Int =
  script.frames.indices.maxWith(compareBy<Int> { script.frames[it].overlayWeight }.thenBy { it })

/** The position, or an empty board when the text is not a position. */
internal fun boardFromFen(fen: String): ChessBoard =
  runCatching { ChessBoard.fromFen(fen) }.getOrElse { ChessBoard.fromFen(EMPTY_FEN) }

/** Plays through the clip once. Never throws on bad lesson data. */
internal fun scriptFor(clip: Clip): ClipScript {
  val start = boardFromFen(clip.fen)
  var board = start
  var dimmed = false
  val frames = clip.beats.ifEmpty { listOf(Beat(say = "")) }.map { beat ->
    val frame = frameFor(beat, start, board).copy(dimsFromStart = dimmed)
    board = frame.board
    dimmed = frame.dims
    frame
  }
  return ClipScript(flipped = clip.view == BoardSide.BLACK, frames = frames)
}

private fun frameFor(beat: Beat, start: ChessBoard, before: ChessBoard): ClipFrame {
  val move = beat.move?.let { before.findLegalMoveByUci(it) }
  val after = if (move != null) before.makeMove(move) else before
  val bump = parseSquarePair(beat.bump)?.let { (from, to) ->
    after.pieceAt(from)?.let { BumpMove(it, from, to) }
  }
  val reach = parseSquare(beat.reach)
    ?.takeIf { after.pieceAt(it) != null }
    ?.let { Reach(it, reachTargets(after, it)) }
  return ClipFrame(
    beat = beat,
    before = before,
    board = after,
    move = move,
    motion = move?.let { motionFor(after, it) },
    bump = bump,
    marks = beat.marks.entries.mapNotNull { (square, mark) -> parseSquare(square)?.let { it to mark } }.toMap(),
    labels = beat.labels.entries.mapNotNull { (square, text) ->
      parseSquare(square)?.takeIf { text.isNotBlank() }?.let { SquareLabel(it, text) }
    },
    arrows = beat.arrows.mapNotNull { parseArrow(it) },
    reach = reach,
    tally = parseSquare(beat.tally)?.let { tallyFor(after, it) },
    escape = if (beat.escape) escapeMap(after) else null,
    ray = rayFor(after, beat.ray),
    locks = beat.lock.mapNotNull { parseSquare(it) },
    stamps = stampsFor(beat, start, after, played = move != null),
  )
}

/** Verdicts for the chip row. Each one is checked against the position, not taken from the lesson file. */
private fun stampsFor(beat: Beat, start: ChessBoard, after: ChessBoard, played: Boolean): List<Stamp> {
  val stamps = mutableListOf<Stamp>()
  if (played && beat.grade == Grade.MISTAKE) stamps.add(Stamp(StampKind.MISTAKE, "Mistake"))

  if (after.findKingSquare(after.sideToMove) >= 0) {
    val inCheck = after.isInCheck()
    val stuck = after.generateLegalMoves().isEmpty()
    when {
      stuck && inCheck -> stamps.add(Stamp(StampKind.MATE, "Checkmate"))
      stuck -> stamps.add(Stamp(StampKind.STALEMATE, "Stalemate"))
      inCheck -> stamps.add(Stamp(StampKind.CHECK, "Check"))
    }
  }

  if (beat.claims.any { it.startsWith("wins:") }) {
    val learner = start.sideToMove
    fun balance(board: ChessBoard) = board.materialPoints(learner) - board.materialPoints(learner.opposite())
    val gain = balance(after) - balance(start)
    if (gain > 0) stamps.add(Stamp(StampKind.WINS, if (gain == 1) "+1 point" else "+$gain points"))
  }
  return stamps
}
