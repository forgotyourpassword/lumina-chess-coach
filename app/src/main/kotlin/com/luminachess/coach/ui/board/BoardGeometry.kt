package com.luminachess.coach.ui.board

import androidx.compose.ui.geometry.Offset
import com.luminachess.coach.chess.SquareUtil

/** Board square shown in screen column [col] and row [row] (0,0 is top left). */
internal fun screenPosToSquare(col: Int, row: Int, flipped: Boolean): Int {
  val file = if (flipped) 7 - col else col
  val rank = if (flipped) row else 7 - row
  return SquareUtil.of(file, rank)
}

/** Screen column and row of [sq]. */
internal fun squareToScreenPos(sq: Int, flipped: Boolean): Pair<Int, Int> {
  val file = SquareUtil.fileOf(sq)
  val rank = SquareUtil.rankOf(sq)
  val col = if (flipped) 7 - file else file
  val row = if (flipped) rank else 7 - rank
  return col to row
}

/** Square under a touch at [offset], or null outside the board. */
internal fun offsetToSquare(offset: Offset, sqSize: Float, flipped: Boolean): Int? {
  if (offset.x < 0f || offset.y < 0f) return null
  val col = (offset.x / sqSize).toInt()
  val row = (offset.y / sqSize).toInt()
  if (col !in 0..7 || row !in 0..7) return null
  return screenPosToSquare(col, row, flipped)
}

internal fun squareTopLeft(sq: Int, sqSize: Float, flipped: Boolean): Offset {
  val (col, row) = squareToScreenPos(sq, flipped)
  return Offset(col * sqSize, row * sqSize)
}

internal fun squareCenter(sq: Int, sqSize: Float, flipped: Boolean): Offset {
  val (col, row) = squareToScreenPos(sq, flipped)
  return Offset(col * sqSize + sqSize / 2f, row * sqSize + sqSize / 2f)
}
