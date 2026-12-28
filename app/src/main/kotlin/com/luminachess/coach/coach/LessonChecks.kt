package com.luminachess.coach.coach

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil

/**
 * Structural checks for a [LessonDeck]: everything that would make the lesson screens crash or stall
 * (bad squares, bad positions, illegal moves). The writing limits are checked by the tests, not here.
 */
object LessonChecks {

  /** Human readable problems, empty when the deck can be played. */
  fun problems(deck: LessonDeck): List<String> {
    val out = ArrayList<String>()
    if (deck.steps.isEmpty()) out.add("no steps")
    deck.steps.forEachIndexed { index, step ->
      val at = "step ${index + 1}"
      try {
        checkStep(step, at, out)
      } catch (e: Exception) {
        out.add("$at: ${e.message ?: e.javaClass.simpleName}")
      }
    }
    return out
  }

  private fun checkStep(step: LessonStep, at: String, out: MutableList<String>) {
    when (step) {
      is ArtStep -> Unit
      is ClipStep -> checkClip(step.clip, at, out)
      is CompareStep -> {
        checkClip(step.left.clip, "$at left", out)
        checkClip(step.right.clip, "$at right", out)
      }
      is ScaleStep -> (step.left + step.right).forEach {
        if (ScaleMath.piece(it) == null) out.add("$at: unknown piece letter '$it'")
      }
      is TapStep -> {
        val board = parseFen(step.fen)
        if (board == null) {
          out.add("$at: bad fen ${step.fen}")
          return
        }
        val targets = TapSession.targets(board, step.answer)
        if (targets.isEmpty()) out.add("$at: tap step has no squares to find")
        if (step.need !in 1..maxOf(1, targets.size)) out.add("$at: need ${step.need} of ${targets.size} squares")
      }
      is DrillStep -> checkDrill(step.drill, at, out)
      is RecapStep -> {
        if (step.points.isEmpty()) out.add("$at: recap has no points")
        step.points.forEachIndexed { i, point -> checkClip(point.clip, "$at point ${i + 1}", out) }
      }
    }
  }

  private fun checkClip(clip: Clip, at: String, out: MutableList<String>) {
    var board = parseFen(clip.fen)
    if (board == null) {
      out.add("$at: bad fen ${clip.fen}")
      return
    }
    if (clip.beats.isEmpty()) out.add("$at: clip has no beats")
    clip.beats.forEachIndexed { i, beat ->
      val here = "$at beat ${i + 1}"
      beat.bump?.let { checkUci(it, here, out) }
      val move = beat.move
      if (move != null) {
        val legal = board!!.findLegalMoveByUci(move)
        if (legal == null) {
          out.add("$here: illegal move $move")
          return
        }
        board = board!!.makeMove(legal)
      }
      (beat.marks.keys + beat.labels.keys + beat.lock).forEach { SquareUtil.fromAlgebraic(it) }
      listOfNotNull(beat.reach, beat.tally).forEach { SquareUtil.fromAlgebraic(it) }
      (beat.arrows + listOfNotNull(beat.ray)).forEach { checkUci(it.substringBefore(':'), here, out) }
    }
  }

  private fun checkUci(uci: String, at: String, out: MutableList<String>) {
    if (uci.length !in 4..5) {
      out.add("$at: bad move or arrow '$uci'")
      return
    }
    SquareUtil.fromAlgebraic(uci.substring(0, 2))
    SquareUtil.fromAlgebraic(uci.substring(2, 4))
  }

  private fun checkDrill(drill: Drill, at: String, out: MutableList<String>) {
    var board = parseFen(drill.fen)
    if (board == null) {
      out.add("$at: bad fen ${drill.fen}")
      return
    }
    if (drill.plies.isEmpty()) out.add("$at: drill has no moves")
    drill.plies.forEachIndexed { i, ply ->
      val here = "$at move ${i + 1}"
      ply.nudge.square?.let { SquareUtil.fromAlgebraic(it) }
      ply.show.marks.keys.forEach { SquareUtil.fromAlgebraic(it) }
      ply.show.arrows.forEach { checkUci(it.substringBefore(':'), here, out) }
      val current = board ?: return
      if (ply.accept.isEmpty() && !drill.mate) out.add("$here: no accepted move")
      ply.accept.filter { current.findLegalMoveByUci(it) == null }.forEach { out.add("$here: illegal accepted move $it") }
      // The line continues from the first accepted move and its reply.
      val first = DrillSession.solutionMove(current, drill, ply) ?: return
      var next = current.makeMove(first)
      val reply = ply.reply
      if (reply != null) {
        val legal = next.findLegalMoveByUci(reply)
        if (legal == null) {
          out.add("$here: illegal reply $reply")
          return
        }
        next = next.makeMove(legal)
      }
      board = next
    }
  }

  /** The position for [fen], or null when it is malformed or has no king for one side. */
  fun parseFen(fen: String): ChessBoard? = try {
    val board = ChessBoard.fromFen(fen)
    val kings = board.allPieces().filter { it.second.type == PieceType.KING }.map { it.second.color }
    if (kings.toSet().size == 2 && kings.size == 2) board else null
  } catch (e: Exception) {
    null
  }
}
