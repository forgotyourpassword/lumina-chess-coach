package com.luminachess.coach.ui.lesson

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.luminachess.coach.coach.ClipStep
import com.luminachess.coach.coach.CompareStep
import com.luminachess.coach.coach.LessonStep

/** The clips of the step being shown, shared by the boards and the panel that goes with them. */
internal class StepClips(
  val states: List<ClipState>,
  /** True when a comparison has room for both boards. */
  val sideBySide: Boolean,
  /** The board of a comparison that shows when there is room for only one. */
  val selected: Int,
  val select: (Int) -> Unit,
)

@Composable
internal fun rememberStepClips(step: LessonStep, sideBySide: Boolean): StepClips {
  var selected by rememberSaveable { mutableIntStateOf(0) }
  // The second board of a comparison comes up by itself once, unless the learner has already chosen.
  var movedOn by rememberSaveable { mutableStateOf(false) }

  val states = when (step) {
    is ClipStep -> listOf(rememberClipState(step.clip))
    is CompareStep -> listOf(step.left, step.right).mapIndexed { i, pane ->
      // It has not played while the first one was up, so it starts at its beginning. With animations off no
      // loop ever finishes, and the learner switches by hand.
      rememberClipState(pane.clip, playing = sideBySide || selected == i) {
        if (i == 0 && !sideBySide && !movedOn) {
          movedOn = true
          selected = 1
        }
      }
    }
    else -> emptyList()
  }
  return StepClips(states, sideBySide, selected) { chosen ->
    if (chosen != selected) states.getOrNull(chosen)?.restart()
    selected = chosen
    movedOn = true
  }
}
