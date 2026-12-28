package com.luminachess.coach.ui.board

// When each beat of a clip happens. No drawing and no Android here.

internal const val HOLD_MILLIS = 1200
internal const val HOLD_PER_WORD_MILLIS = 250
internal const val LAST_BEAT_MILLIS = 1500
internal const val FADE_OUT_MILLIS = 300
internal const val FADE_IN_MILLIS = 250

/** One beat: first the motion and overlays arrive ([actionMillis]), then it holds still to be read. */
internal data class BeatTiming(val actionMillis: Int, val holdMillis: Int) {
  val totalMillis: Int get() = actionMillis + holdMillis
}

internal fun holdMillis(say: String, last: Boolean): Int {
  val words = say.split(Regex("\\s+")).count { it.isNotBlank() }
  return HOLD_MILLIS + HOLD_PER_WORD_MILLIS * words + if (last) LAST_BEAT_MILLIS else 0
}

/** The beats one after another, followed by a fade before starting again. */
internal class ClipTimeline(val beats: List<BeatTiming>) {
  private val starts: List<Long> = beats.runningFold(0L) { total, beat -> total + beat.totalMillis }

  /** When the last beat's hold ends. */
  val holdEndMillis: Long = starts.last()
  val loopMillis: Long = holdEndMillis + FADE_OUT_MILLIS

  fun startOf(beat: Int): Long = starts[beat.coerceIn(0, beats.lastIndex)]

  /** The beat showing at [elapsed]. The fade still shows the last one. */
  fun beatAt(elapsed: Long): Int {
    for (i in beats.indices) if (elapsed < starts[i + 1]) return i
    return beats.lastIndex
  }

  /** 1 is fully shown. Falls at the end of each loop and, from the second loop on, rises at its start. */
  fun fadeAt(elapsed: Long, loops: Int): Float = when {
    elapsed > holdEndMillis -> 1f - (elapsed - holdEndMillis).toFloat() / FADE_OUT_MILLIS
    loops > 0 && elapsed < FADE_IN_MILLIS -> elapsed.toFloat() / FADE_IN_MILLIS
    else -> 1f
  }.coerceIn(0f, 1f)
}

/**
 * Where a clip has got to. [stopAt] plays one beat's action while paused, after a dot is tapped.
 * [finished] counts the times the last hold has ended.
 */
internal data class Playback(
  val elapsed: Long = 0L,
  val paused: Boolean = false,
  val stopAt: Long? = null,
  val loops: Int = 0,
  val finished: Int = 0,
) {
  /** Whether time needs to pass. */
  val running: Boolean get() = !paused || stopAt != null

  fun advance(millis: Long, timeline: ClipTimeline): Playback {
    if (!running || millis <= 0L) return this
    var next = elapsed + millis
    if (stopAt != null) {
      return if (next >= stopAt) copy(elapsed = stopAt, stopAt = null) else copy(elapsed = next)
    }
    var finishedNow = finished
    var loopsNow = loops
    if (elapsed < timeline.holdEndMillis && next >= timeline.holdEndMillis) finishedNow++
    if (next >= timeline.loopMillis) {
      next = (next - timeline.loopMillis).coerceAtMost(timeline.holdEndMillis - 1)
      loopsNow++
    }
    return copy(elapsed = next, loops = loopsNow, finished = finishedNow)
  }

  /** Shows [beat]'s move once, then stays there. */
  fun jumpTo(beat: Int, timeline: ClipTimeline): Playback {
    val index = beat.coerceIn(0, timeline.beats.lastIndex)
    val start = timeline.startOf(index)
    return copy(elapsed = start, paused = true, stopAt = start + timeline.beats[index].actionMillis)
  }

  fun pause(): Playback = copy(paused = true, stopAt = null)

  fun play(): Playback = copy(paused = false, stopAt = null)
}
