package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.ui.board.ClipScript
import com.luminachess.coach.ui.board.Playback
import com.luminachess.coach.ui.board.scriptFor
import com.luminachess.coach.ui.theme.BoardTheme

private const val LONGEST_FRAME_MILLIS = 100L

/**
 * One clip being played. Its board and the panel under it can be placed apart (in tabletop they sit on either
 * side of the hinge), so both work from this.
 */
@Stable
internal class ClipState(
  val script: ClipScript,
  val playback: MutableState<Playback>,
  /** With system animations off the learner steps through the beats instead, and this is where they are. */
  private val stillBeat: MutableIntState,
  private val spoken: MutableState<String>,
  val reducedMotion: Boolean,
  val playing: Boolean,
) {
  private val playingBeat by derivedStateOf { script.timeline.beatAt(playback.value.elapsed) }

  /** The beat on screen. */
  val index: Int
    get() = if (reducedMotion) stillBeat.intValue.coerceIn(0, script.frames.lastIndex) else playingBeat

  val paused: Boolean by derivedStateOf { playback.value.paused }

  /** What TalkBack is told after the learner picks a beat. */
  val announcement: String get() = spoken.value

  fun show(beat: Int) {
    val target = beat.coerceIn(0, script.frames.lastIndex)
    if (reducedMotion) stillBeat.intValue = target else playback.value = playback.value.jumpTo(target, script.timeline)
    spoken.value = script.frames[target].beat.say
  }

  fun togglePause() {
    playback.value = if (playback.value.paused) playback.value.play() else playback.value.pause()
  }

  fun pause() {
    playback.value = playback.value.pause()
  }

  /** Back to the first beat, playing. */
  fun restart() {
    playback.value = Playback()
    stillBeat.intValue = 0
  }
}

/** The state of [clip], moving on while [playing] is true. Saved across posture changes and rotation. */
@Composable
internal fun rememberClipState(clip: Clip, playing: Boolean = true, onLoopFinished: () -> Unit = {}): ClipState {
  val script = remember(clip) { scriptFor(clip) }
  val reducedMotion = rememberReducedMotion()
  val playback = rememberSaveable(clip, stateSaver = PlaybackSaver) { mutableStateOf(Playback()) }
  val stillBeat = rememberSaveable(clip) { mutableIntStateOf(0) }
  val spoken = remember(clip) { mutableStateOf("") }
  val latestFinished by rememberUpdatedState(onLoopFinished)

  val running by remember(playback) { derivedStateOf { playback.value.running } }
  val animate = playing && !reducedMotion && running
  LaunchedEffect(playback, script, animate) {
    if (!animate) return@LaunchedEffect
    var last = withFrameMillis { it }
    while (true) {
      val now = withFrameMillis { it }
      val before = playback.value
      val after = before.advance((now - last).coerceIn(0L, LONGEST_FRAME_MILLIS), script.timeline)
      last = now
      playback.value = after
      if (after.finished > before.finished) latestFinished()
    }
  }

  return remember(script, playback, stillBeat, spoken, reducedMotion, playing) {
    ClipState(script, playback, stillBeat, spoken, reducedMotion, playing)
  }
}

/**
 * A clip on its own: the board, and under it (unless [showControls] is false) the caption, play or pause and one
 * dot per beat. It loops. Follows docs/learning-module.md, Motion.
 *
 * The lesson player places [ClipBoard] and [ClipPanel] itself; this is for thumbnails and previews.
 */
@Composable
fun ClipPlayer(
  clip: Clip,
  theme: BoardTheme,
  modifier: Modifier = Modifier,
  playing: Boolean = true,
  showControls: Boolean = true,
  onLoopFinished: () -> Unit = {},
) {
  val state = rememberClipState(clip, playing, onLoopFinished)
  if (!showControls) {
    // A thumbnail cannot be stepped through, so with animations off it shows where the clip ends up.
    val index = if (state.reducedMotion) state.script.frames.lastIndex else state.index
    ClipBoard(state, theme, modifier, compact = true, index = index)
    return
  }
  Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    BoxWithConstraints(Modifier.weight(1f, fill = false), contentAlignment = Alignment.Center) {
      ClipBoard(state, theme, Modifier.size(minOf(maxWidth, maxHeight)))
    }
    ClipPanel(state, reserve = listOf(state.script))
  }
}

private val PlaybackSaver: Saver<Playback, Any> = listSaver(
  save = { listOf(it.elapsed, if (it.paused) 1L else 0L, it.stopAt ?: -1L, it.loops.toLong(), it.finished.toLong()) },
  restore = {
    Playback(
      elapsed = it[0],
      paused = it[1] == 1L,
      stopAt = it[2].takeIf { stop -> stop >= 0 },
      loops = it[3].toInt(),
      finished = it[4].toInt(),
    )
  },
)
