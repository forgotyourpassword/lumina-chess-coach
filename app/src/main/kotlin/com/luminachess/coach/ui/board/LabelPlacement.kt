package com.luminachess.coach.ui.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.math.hypot

// Where the little tags go, so that they stay on the board and off the pieces.

/** A tag of [width] by [height] pixels that belongs to [square]. */
internal data class TagRequest(val square: Int, val width: Float, val height: Float)

internal data class TagPlacement(val square: Int, val rect: Rect)

/** The part of a square its piece covers. */
internal fun pieceBox(square: Int, sqSize: Float, flipped: Boolean): Rect {
  val topLeft = squareTopLeft(square, sqSize, flipped)
  return Rect(
    left = topLeft.x + sqSize * 0.16f,
    top = topLeft.y + sqSize * 0.09f,
    right = topLeft.x + sqSize * 0.84f,
    bottom = topLeft.y + sqSize * 0.89f,
  )
}

private fun overlapArea(a: Rect, b: Rect): Float {
  val width = minOf(a.right, b.right) - maxOf(a.left, b.left)
  val height = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
  return if (width <= 0f || height <= 0f) 0f else width * height
}

/**
 * Picks a spot for each tag: on its own square if that is empty, otherwise just above, below or beside it.
 * Covering the tag's own piece is ruled out first, then other tags, then other pieces.
 */
internal fun placeTags(
  requests: List<TagRequest>,
  boardSize: Float,
  occupied: Set<Int>,
  flipped: Boolean,
): List<TagPlacement> {
  val sq = boardSize / 8f
  val placed = mutableListOf<TagPlacement>()
  for (request in requests) {
    val width = request.width.coerceAtMost(boardSize)
    val height = request.height.coerceAtMost(boardSize)
    val topLeft = squareTopLeft(request.square, sq, flipped)
    val center = squareCenter(request.square, sq, flipped)

    val centredX = center.x - width / 2f
    val centredY = center.y - height / 2f
    val above = topLeft.y + sq * 0.07f - height
    val below = topLeft.y + sq * 0.91f
    val leftOf = topLeft.x + sq * 0.14f - width
    val rightOf = topLeft.x + sq * 0.86f

    val spots = buildList {
      if (request.square !in occupied) add(Offset(centredX, centredY))
      add(Offset(centredX, above))
      add(Offset(centredX, below))
      add(Offset(rightOf, centredY))
      add(Offset(leftOf, centredY))
      add(Offset(rightOf, above))
      add(Offset(leftOf, above))
      add(Offset(rightOf, below))
      add(Offset(leftOf, below))
      add(Offset(centredX, above - height))
      add(Offset(centredX, below + height))
    }

    val best = spots
      .map { spot ->
        Rect(
          Offset(spot.x.coerceIn(0f, boardSize - width), spot.y.coerceIn(0f, boardSize - height)),
          Size(width, height),
        )
      }
      .withIndex()
      .minBy { (order, rect) ->
        val own = if (request.square in occupied) overlapArea(rect, pieceBox(request.square, sq, flipped)) else 0f
        val tags = placed.sumOf { overlapArea(rect, it.rect).toDouble() }.toFloat()
        val pieces = occupied
          .filter { it != request.square }
          .sumOf { overlapArea(rect, pieceBox(it, sq, flipped)).toDouble() }.toFloat()
        val away = hypot(rect.center.x - center.x, rect.center.y - center.y)
        own * 10_000f + tags * 100f + pieces + away * sq * 0.02f + order * 0.01f
      }.value
    placed.add(TagPlacement(request.square, best))
  }
  return placed
}
