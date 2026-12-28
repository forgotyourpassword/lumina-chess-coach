package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.luminachess.coach.ui.board.BoardFrame
import com.luminachess.coach.ui.board.describeFrame
import com.luminachess.coach.ui.board.describePosition
import com.luminachess.coach.ui.board.railLights
import com.luminachess.coach.ui.board.shadow
import com.luminachess.coach.ui.theme.BoardTheme
import kotlin.math.PI
import kotlin.math.cos

private const val PULSE_MILLIS = 2400

/** The board of a clip. Tapping it pauses. [compact] is the small board without coordinates or tapping. */
@Composable
internal fun ClipBoard(
  state: ClipState,
  theme: BoardTheme,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  index: Int = state.index,
) {
  val script = state.script
  val frame = script.frames[index]
  val playback = state.playback
  val reducedMotion = state.reducedMotion
  val measurer = rememberTextMeasurer()
  // The rails light up for the marked squares of the beat on screen.
  val marks = frame.marks
  val lights = remember(marks) { railLights(marks.mapValues { it.value.shadow() }) }

  // While it loops, TalkBack hears one unchanging description, so it does not read out each beat.
  val looping = state.playing && !reducedMotion && !state.paused
  val description = remember(script, frame, looping) {
    if (looping) "Animation. " + describePosition(script.frames.first().before) else describeFrame(frame)
  }

  val tap = if (compact || reducedMotion) {
    Modifier
  } else {
    Modifier.clickable(
      interactionSource = remember { MutableInteractionSource() },
      indication = null,
      onClickLabel = "Pause",
    ) { state.pause() }
  }

  BoardFrame(
    theme = theme,
    flipped = script.flipped,
    modifier = modifier.then(tap),
    framePadding = if (compact) 3.dp else 6.dp,
    showCoordinates = !compact,
    speakCoordinates = false,
    activeFiles = lights.files,
    activeRanks = lights.ranks,
    cornerRadius = if (compact) 8.dp else 14.dp,
    elevation = if (compact) 4.dp else 16.dp,
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .semantics { contentDescription = description },
    ) {
      if (reducedMotion) {
        drawClipFrame(
          frame = frame,
          theme = theme,
          flipped = script.flipped,
          time = frame.actionMillis.toLong(),
          pulse = 1f,
          fade = 1f,
          measurer = measurer,
          reducedMotion = true,
          boardCounts = compact,
        )
      } else {
        // Read here, so that each tick redraws the board without recomposing it.
        val now = playback.value
        val beat = script.timeline.beatAt(now.elapsed)
        val phase = (now.elapsed % PULSE_MILLIS).toFloat() / PULSE_MILLIS
        drawClipFrame(
          frame = script.frames[beat],
          theme = theme,
          flipped = script.flipped,
          time = now.elapsed - script.timeline.startOf(beat),
          pulse = 0.86f + 0.14f * cos(2 * PI.toFloat() * phase),
          fade = if (now.paused) 1f else script.timeline.fadeAt(now.elapsed, now.loops),
          measurer = measurer,
          boardCounts = compact,
        )
      }
    }
  }
}
