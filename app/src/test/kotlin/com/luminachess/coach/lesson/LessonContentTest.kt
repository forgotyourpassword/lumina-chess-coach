package com.luminachess.coach.lesson

import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.coach.ArtStep
import com.luminachess.coach.coach.Beat
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.ClipStep
import com.luminachess.coach.coach.CompareStep
import com.luminachess.coach.coach.CurriculumPhase
import com.luminachess.coach.coach.DrillSession
import com.luminachess.coach.coach.DrillStep
import com.luminachess.coach.coach.LessonChecks
import com.luminachess.coach.coach.LessonDeck
import com.luminachess.coach.coach.LessonJson
import com.luminachess.coach.coach.LessonStep
import com.luminachess.coach.coach.RecapStep
import com.luminachess.coach.coach.ScaleStep
import com.luminachess.coach.coach.TapSession
import com.luminachess.coach.coach.TapStep
import com.luminachess.coach.ui.board.scriptFor
import com.luminachess.coach.ui.lesson.LessonArt
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every lesson of the curriculum needs its file. */
private const val REQUIRE_ALL_LESSONS = true

/** Checks every lesson file under the app's own rules. */
class LessonContentTest {

  private val folder: File = listOf("src/main/assets/lessons", "app/src/main/assets/lessons")
    .map(::File)
    .first { it.isDirectory }

  private val files: List<File> = folder.listFiles { file -> file.extension == "json" }!!.sortedBy { it.name }

  private val decks: List<Pair<String, LessonDeck>> by lazy {
    files.map { file ->
      val deck = try {
        LessonJson.decodeFromString(LessonDeck.serializer(), file.readText())
      } catch (e: Exception) {
        throw AssertionError("${file.name} does not parse: ${e.message}")
      }
      file.nameWithoutExtension to deck
    }
  }

  private fun report(failures: List<String>) =
    assertTrue("Lesson problems:\n${failures.joinToString("\n")}", failures.isEmpty())

  private fun words(text: String) = text.split(Regex("\\s+")).count { it.isNotBlank() }

  private fun sentences(text: String) = text.split(Regex("[.!?]+(\\s+|$)")).count { it.isNotBlank() }

  private fun clips(step: LessonStep): List<Pair<String, Clip>> = when (step) {
    is ClipStep -> listOf("clip" to step.clip)
    is CompareStep -> listOf("left" to step.left.clip, "right" to step.right.clip)
    is RecapStep -> step.points.mapIndexed { i, point -> "point ${i + 1}" to point.clip }
    else -> emptyList()
  }

  /** Runs [check] on every step of every lesson, with a label for messages. */
  private fun eachStep(check: (at: String, step: LessonStep, failures: MutableList<String>) -> Unit) {
    val failures = mutableListOf<String>()
    for ((name, deck) in decks) {
      deck.steps.forEachIndexed { i, step -> check("$name step ${i + 1}", step, failures) }
    }
    report(failures)
  }

  @Test
  fun filesBelongToTheCurriculum() {
    val ids = BeginnerCurriculum.CHAPTERS.map { it.id }
    val failures = mutableListOf<String>()
    for ((name, deck) in decks) {
      if (deck.id != name) failures.add("$name.json has id '${deck.id}'")
      if (name !in ids) failures.add("$name.json is not a curriculum lesson")
    }
    if (REQUIRE_ALL_LESSONS) {
      (ids - decks.map { it.first }.toSet()).forEach { failures.add("no file for $it") }
    }
    assertFalse("no lesson files found in ${folder.absolutePath}", decks.isEmpty())
    report(failures)
  }

  @Test
  fun appAcceptsEveryLesson() {
    report(decks.flatMap { (name, deck) -> LessonChecks.problems(deck).map { "$name: $it" } })
  }

  @Test
  fun decksHaveTheRightShape() {
    val failures = mutableListOf<String>()
    for ((name, deck) in decks) {
      if (deck.minutes < 1) failures.add("$name: minutes")
      if (deck.steps.size !in 8..12) failures.add("$name: ${deck.steps.size} steps")
      deck.steps.forEachIndexed { i, step ->
        if (step is ArtStep && i != 0) failures.add("$name: art step ${i + 1} is not first")
        if (step is RecapStep && i != deck.steps.lastIndex) failures.add("$name: recap ${i + 1} is not last")
        if (step is RecapStep && step.points.size != 3) failures.add("$name: recap needs 3 points")
      }
      if (deck.steps.lastOrNull() !is RecapStep) failures.add("$name: does not end with a recap")
      val touches = deck.steps.sumOf { step ->
        when (step) {
          is TapStep -> step.need
          is DrillStep -> step.drill.plies.size
          else -> 0
        }
      }
      if (touches < 3) failures.add("$name: the board is touched only $touches times")
    }
    report(failures)
  }

  @Test
  fun textIsShortEnough() = eachStep { at, step, failures ->
    if (words(step.title) !in 1..7) failures.add("$at: title has ${words(step.title)} words")
    if (words(step.text) !in 1..35) failures.add("$at: text has ${words(step.text)} words")
    if (step is CompareStep) {
      listOf(step.left.label, step.right.label)
        .filter { words(it) !in 1..5 }
        .forEach { failures.add("$at: pane label '$it'") }
    }
    if (step is ScaleStep) {
      listOf(step.leftLabel, step.rightLabel)
        .filter { words(it) > 5 }
        .forEach { failures.add("$at: scale label '$it'") }
    }
    if (step is TapStep) {
      listOf("wrong" to step.wrong, "done" to step.done).forEach { (field, value) ->
        if (words(value) !in 1..25) failures.add("$at: $field has ${words(value)} words")
        if (sentences(value) !in 1..2) failures.add("$at: $field has ${sentences(value)} sentences")
      }
    }
    for ((where, clip) in clips(step)) {
      if (clip.beats.size !in 1..6) failures.add("$at $where: ${clip.beats.size} beats")
      clip.beats.forEachIndexed { i, beat ->
        if (words(beat.say) !in 1..14) failures.add("$at $where beat ${i + 1}: say has ${words(beat.say)} words")
        if (beat.labels.size > 3) failures.add("$at $where beat ${i + 1}: ${beat.labels.size} labels")
        beat.labels.values.filter { words(it) > 2 }.forEach { failures.add("$at $where: label '$it'") }
      }
    }
  }

  @Test
  fun clipMovesAreLegalAndBumpsAreNot() = eachStep { at, step, failures ->
    for ((where, clip) in clips(step)) {
      var board = ChessBoard.fromFen(clip.fen)
      for ((i, beat) in clip.beats.withIndex()) {
        beat.bump?.let {
          if (board.findLegalMoveByUci(it) != null) failures.add("$at $where beat ${i + 1}: bump $it is legal")
          if (board.pieceAt(it.take(2)) == null) failures.add("$at $where beat ${i + 1}: bump $it has no piece")
        }
        val uci = beat.move ?: continue
        val move = board.findLegalMoveByUci(uci)
        if (move == null) {
          failures.add("$at $where beat ${i + 1}: illegal move $uci")
          break
        }
        board = board.makeMove(move)
      }
    }
  }

  /** The claims of [clip] that are false, each as "beat N: claim". */
  private fun falseClaims(clip: Clip): List<String> {
    val start = ChessBoard.fromFen(clip.fen)
    val learner = LessonClaims.learner(clip)
    var board = start
    val failures = mutableListOf<String>()
    for ((i, beat) in clip.beats.withIndex()) {
      beat.move?.let { board = board.makeUciMove(it) ?: board }
      for (claim in beat.claims) {
        if (claim.startsWith("wins:")) {
          val claimed = claim.substringAfter(':').toIntOrNull()
          val gain = LessonClaims.materialGain(board, start, learner)
          if (claimed == null || gain < claimed) failures.add("beat ${i + 1}: '$claim' is false, the gain is $gain")
        } else if (!LessonClaims.holds(board, claim)) {
          failures.add("beat ${i + 1}: '$claim' is false")
        }
      }
    }
    return failures
  }

  @Test
  fun claimsHold() = eachStep { at, step, failures ->
    for ((where, clip) in clips(step)) falseClaims(clip).forEach { failures.add("$at $where $it") }
  }

  @Test
  fun aClaimOfPointsNotWonFails() {
    // The queen takes a pawn that another pawn guards: one point up for a moment, then eight down.
    fun queenTakes(claim: String) = Clip(
      fen = "4k3/8/2p5/3p4/8/8/8/3QK3 w - - 0 1",
      beats = listOf(Beat("The queen takes.", move = "d1d5", claims = listOf(claim))),
    )
    assertFalse(falseClaims(queenTakes("wins:1")).isEmpty())
    assertFalse(falseClaims(queenTakes("wins:100")).isEmpty())

    // The same capture with no guard wins the pawn, and no more than the pawn.
    fun free(claim: String) = Clip(
      fen = "4k3/8/8/3p4/8/8/8/3QK3 w - - 0 1",
      beats = listOf(Beat("The queen takes.", move = "d1d5", claims = listOf(claim))),
    )
    assertEquals(emptyList<String>(), falseClaims(free("wins:1")))
    assertFalse(falseClaims(free("wins:2")).isEmpty())
    assertFalse(falseClaims(free("wins:100")).isEmpty())
  }

  @Test
  fun drillMovesAreLegalAndMateDrillsMate() = eachStep { at, step, failures ->
    if (step !is DrillStep) return@eachStep
    val drill = step.drill
    if (drill.plies.size !in 1..2) failures.add("$at: ${drill.plies.size} learner moves")
    var board = ChessBoard.fromFen(drill.fen)
    for ((i, ply) in drill.plies.withIndex()) {
      val here = "$at move ${i + 1}"
      for (uci in ply.accept) {
        val move = board.findLegalMoveByUci(uci)
        if (move == null) {
          failures.add("$here: illegal accepted move $uci")
          continue
        }
        val after = board.makeMove(move)
        if (drill.mate && i == drill.plies.lastIndex && after.gameStatus() != GameStatus.CHECKMATE) {
          failures.add("$here: $uci does not mate")
        }
        ply.reply?.let { if (after.findLegalMoveByUci(it) == null) failures.add("$here: reply $it illegal after $uci") }
      }
      for (uci in ply.noFor.keys) {
        if (board.findLegalMoveByUci(uci) == null) failures.add("$here: noFor $uci is not a legal move")
        if (uci in ply.accept) failures.add("$here: noFor $uci is also accepted")
      }
      val solution = DrillSession.solutionMove(board, drill, ply)
      if (solution == null) {
        failures.add("$here: nothing solves it")
        break
      }
      board = board.makeMove(solution)
      ply.reply?.let { board = board.makeUciMove(it) ?: board }
    }
  }

  /** The claims are proved with the tap rules; this proves the animated board lights the same squares. */
  @Test
  fun theBoardLightsAsManyReachSquaresAsClaimed() = eachStep { at, step, failures ->
    for ((where, clip) in clips(step)) {
      val frames = scriptFor(clip).frames
      clip.beats.forEachIndexed { i, beat ->
        val from = beat.reach ?: return@forEachIndexed
        val lit = frames[i].reach?.targets?.size
        beat.claims.filter { it.startsWith("reach:$from:") }
          .map { it.substringAfterLast(':').toInt() }
          .filter { it != lit }
          .forEach { failures.add("$at $where beat ${i + 1}: claims $it squares from $from, the board lights $lit") }
        if (lit == null) failures.add("$at $where beat ${i + 1}: no piece on $from to show the reach of")
      }
    }
  }

  @Test
  fun tapAnswersCanBeFound() = eachStep { at, step, failures ->
    if (step !is TapStep) return@eachStep
    val targets = TapSession.targets(ChessBoard.fromFen(step.fen), step.answer)
    if (step.need !in 1..targets.size) failures.add("$at: need ${step.need} of ${targets.size}")
    if (listOfNotNull(step.answer.reach, step.answer.squares, step.answer.loose).size != 1) {
      failures.add("$at: answer must be exactly one of reach, squares, loose")
    }
  }

  @Test
  fun scalePiecesAreRealPieces() = eachStep { at, step, failures ->
    if (step !is ScaleStep) return@eachStep
    (step.left + step.right)
      .filter { it.length != 1 || it.single().lowercaseChar() !in "pnbrqk" }
      .forEach { failures.add("$at: '$it' is not a piece letter") }
  }

  @Test
  fun everyPictureNameIsSwitchedOn() {
    val names = BeginnerCurriculum.CHAPTERS.map { it.art } +
      CurriculumPhase.entries.map { it.art } +
      decks.flatMap { (_, deck) -> deck.steps.filterIsInstance<ArtStep>().map { it.art } }
    report(
      names.distinct()
        .filter { LessonArt.drawableFor(it) == LessonArt.FALLBACK }
        .map { "no picture for '$it'" },
    )
  }

  @Test
  fun claimCheckerRejectsFalseClaims() {
    val pinned = ChessBoard.fromFen("4k3/4q3/8/8/8/8/8/4RK2 b - - 0 1")
    assertTrue(LessonClaims.holds(pinned, "pin:e7:e1"))
    assertTrue(LessonClaims.holds(pinned, "guarded:e1"))
    assertFalse(LessonClaims.holds(pinned, "loose:e1"))
    assertFalse(LessonClaims.holds(pinned, "pin:e1:e7"))

    val skewered = ChessBoard.fromFen("R3k2r/8/8/8/8/8/8/6K1 b - - 0 1")
    assertTrue(LessonClaims.holds(skewered, "check"))
    assertTrue(LessonClaims.holds(skewered, "skewer:a8:e8:h8"))
    assertFalse(LessonClaims.holds(skewered, "skewer:a8:h8:e8"))
    assertFalse(LessonClaims.holds(skewered, "mate"))

    val knight = ChessBoard.fromFen("r3k3/2N5/8/8/8/8/8/6K1 b - - 0 1")
    assertTrue(LessonClaims.holds(knight, "fork:c7:e8,a8"))
    assertFalse(LessonClaims.holds(knight, "fork:c7:e8,h8"))
    assertTrue(LessonClaims.holds(knight, "tally:c7:0:0"))
    assertFalse(LessonClaims.holds(knight, "reach:c7:8"))
  }
}
