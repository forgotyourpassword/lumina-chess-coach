package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.luminachess.coach.ui.foldable.DevicePosture
import com.luminachess.coach.ui.foldable.FoldableUiInfo

/**
 * Lays a lesson screen out for the cover screen, the inner screen, tabletop and book posture.
 *
 * All postures share this one layout, so folding the device moves the parts around without rebuilding them: a
 * board keeps its place in its animation and the text keeps its scroll position.
 */
@Composable
fun LessonLayout(
  foldable: FoldableUiInfo,
  modifier: Modifier = Modifier,
  topBar: @Composable () -> Unit,
  visual: @Composable () -> Unit,
  text: @Composable () -> Unit,
  buttons: @Composable () -> Unit,
) {
  val density = LocalDensity.current
  var origin by remember { mutableStateOf(IntOffset.Zero) }

  val metrics = with(density) {
    // Text needs more room with a larger font.
    val font = fontScale.coerceIn(1f, 2f)
    LessonMetrics(
      wideFrom = 600.dp.roundToPx(),
      topBar = 44.dp.roundToPx(),
      margin = 12.dp.roundToPx(),
      hingeGap = 12.dp.roundToPx(),
      caption = (84.dp * font).roundToPx(),
      minText = (112.dp * font).roundToPx(),
      bandText = (168.dp * font).roundToPx(),
      buttonColumn = 300.dp.roundToPx(),
      sidePanel = 340.dp.roundToPx(),
      sideGain = 16.dp.roundToPx(),
    )
  }
  val halfOpen = foldable.posture == DevicePosture.TABLETOP_HALF_OPEN ||
    foldable.posture == DevicePosture.BOOK_HALF_OPEN
  val hinge = foldable.hinge?.takeIf { halfOpen }

  Layout(
    contents = listOf(
      { Box { topBar() } },
      { Box { visual() } },
      { Box { text() } },
      { Box { buttons() } },
    ),
    modifier = modifier.onGloballyPositioned { origin = it.positionInWindow().round() },
  ) { (topBarMeasurables, visualMeasurables, textMeasurables, buttonsMeasurables), constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val fold = hinge?.let {
      Fold(
        left = it.left - origin.x,
        top = it.top - origin.y,
        right = it.right - origin.x,
        bottom = it.bottom - origin.y,
        horizontal = foldable.posture == DevicePosture.TABLETOP_HALF_OPEN,
      )
    }
    val arrangement = LessonGeometry.arrangement(width, height, fold, metrics)
    val buttonsWidth = LessonGeometry.buttonsWidth(arrangement, width, fold, metrics)
    val placedButtons = buttonsMeasurables.first().measure(
      Constraints(minWidth = buttonsWidth, maxWidth = buttonsWidth, maxHeight = height),
    )
    val frames = LessonGeometry.frames(arrangement, width, height, fold, placedButtons.height, metrics)

    fun fixed(frame: Frame) = Constraints.fixed(frame.width, frame.height)
    val placedTop = topBarMeasurables.first().measure(fixed(frames.topBar))
    val placedVisual = visualMeasurables.first().measure(fixed(frames.visual))
    val placedText = textMeasurables.first().measure(fixed(frames.text))

    layout(width, height) {
      placedTop.place(frames.topBar.left, frames.topBar.top)
      placedVisual.place(frames.visual.left, frames.visual.top)
      placedText.place(frames.text.left, frames.text.top)
      placedButtons.place(frames.buttons.left, frames.buttons.top)
    }
  }
}
