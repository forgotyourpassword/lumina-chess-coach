package com.luminachess.coach.ui.board

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

// How a move looks while it happens. No drawing and no Android here.

internal const val SLIDE_MILLIS = 420
internal const val KNIGHT_MILLIS = 520
internal const val BUMP_MILLIS = 900
internal const val REJECT_MILLIS = 1000
internal const val BUMP_REACH = 0.28f

/** When a captured piece starts to shrink, as a share of the mover's trip. */
private const val CAPTURE_FROM = 0.55f

internal data class Slide(val piece: Piece, val from: Int, val to: Int)

internal data class Capture(val piece: Piece, val square: Int)

/**
 * Everything that moves in one move. The first slide is the piece the move is named after. [promotion] is
 * the piece that takes its place on landing.
 */
internal data class MoveMotion(val slides: List<Slide>, val capture: Capture?, val promotion: Piece?) {
  val knightArc: Boolean get() = slides.first().piece.type == PieceType.KNIGHT
  val durationMillis: Int get() = if (knightArc) KNIGHT_MILLIS else SLIDE_MILLIS
}

/** The motion that led to [after] by playing [move]. Null when [after] has no piece on the move's end square. */
internal fun motionFor(after: ChessBoard, move: Move): MoveMotion? {
  val landed = after.pieceAt(move.to) ?: return null
  val mover = if (move.promotion != null) Piece(PieceType.PAWN, landed.color) else landed
  val slides = mutableListOf(Slide(mover, move.from, move.to))

  val rank = SquareUtil.rankOf(move.from)
  val fileStep = SquareUtil.fileOf(move.to) - SquareUtil.fileOf(move.from)
  if (mover.type == PieceType.KING && abs(fileStep) == 2) {
    val rookFrom = SquareUtil.of(if (fileStep > 0) 7 else 0, rank)
    val rookTo = SquareUtil.of(if (fileStep > 0) 5 else 3, rank)
    slides.add(Slide(Piece(PieceType.ROOK, mover.color), rookFrom, rookTo))
  }

  val capture = when {
    move.isEnPassant -> Capture(
      piece = move.capturedPiece ?: Piece(PieceType.PAWN, mover.color.opposite()),
      square = SquareUtil.of(SquareUtil.fileOf(move.to), rank),
    )
    move.capturedPiece != null -> Capture(move.capturedPiece, move.to)
    else -> null
  }

  return MoveMotion(slides, capture, if (move.promotion != null) landed else null)
}

internal fun easeInOut(t: Float): Float {
  val x = t.coerceIn(0f, 1f)
  return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).let { it * it * it } / 2f
}

/**
 * Where a moving piece is at time [t] (0 to 1). [travel] is the share of the way along the ground,
 * [rise] how far above it in squares, [scale] its size, [height] how high it looks for the shadow.
 */
internal data class MotionSample(val travel: Float, val rise: Float, val scale: Float, val height: Float)

internal fun motionSample(t: Float, knightArc: Boolean): MotionSample {
  val travel = easeInOut(t)
  val arc = sin(PI * travel).toFloat().coerceAtLeast(0f)
  return if (knightArc) {
    MotionSample(travel, rise = 0.9f * arc, scale = 1f + 0.16f * arc, height = arc)
  } else {
    MotionSample(travel, rise = 0.10f * arc, scale = 1f + 0.08f * arc, height = 0.25f * arc)
  }
}

/** 0 while a captured piece still stands, 1 once it is gone. */
internal fun captureProgress(t: Float): Float = ((t - CAPTURE_FROM) / (1f - CAPTURE_FROM)).coerceIn(0f, 1f)

/**
 * A piece that starts for a square and comes back. [along] is the share of the way towards it,
 * [shake] a sideways offset in squares, [marked] whether the blocked square is flagged yet.
 */
internal data class BumpSample(val along: Float, val shake: Float, val marked: Boolean)

private const val BUMP_GO = 0.30f
private const val BUMP_SHAKE = 0.66f

/** [reach] is how far the piece gets: [BUMP_REACH] for an illegal move, 1 for a rejected drill move. */
internal fun bumpSample(t: Float, reach: Float): BumpSample {
  val x = t.coerceIn(0f, 1f)
  return when {
    x < BUMP_GO -> {
      val p = x / BUMP_GO
      BumpSample(along = reach * (1f - (1f - p) * (1f - p)), shake = 0f, marked = false)
    }
    x < BUMP_SHAKE -> {
      val p = (x - BUMP_GO) / (BUMP_SHAKE - BUMP_GO)
      BumpSample(along = reach, shake = (sin(p * 6 * PI) * (1f - p) * 0.11).toFloat(), marked = true)
    }
    else -> BumpSample(along = reach * (1f - easeInOut((x - BUMP_SHAKE) / (1f - BUMP_SHAKE))), shake = 0f, marked = true)
  }
}
