package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/** The sizes of the lesson screen on this display. Text needs more room with a larger font. */
@Composable
fun rememberLessonMetrics(): LessonMetrics = with(LocalDensity.current) {
  val font = fontScale.coerceIn(1f, 2f)
  LessonMetrics(
    wideFrom = 600.dp.roundToPx(),
    topBar = 44.dp.roundToPx(),
    margin = 12.dp.roundToPx(),
    hingeGap = 12.dp.roundToPx(),
    caption = (84.dp * font).roundToPx(),
    minBoard = 200.dp.roundToPx(),
    minText = (112.dp * font).roundToPx(),
    bandText = (168.dp * font).roundToPx(),
    buttonColumn = 300.dp.roundToPx(),
    sidePanel = 340.dp.roundToPx(),
    sideGain = 16.dp.roundToPx(),
    shortBelow = 480.dp.roundToPx(),
    minPanel = (120.dp * font).roundToPx(),
    smallBoard = 140.dp.roundToPx(),
  )
}

/**
 * Lays a lesson screen out for the cover screen, the inner screen, tabletop and book posture.
 *
 * All postures share this one layout, so folding the device moves the parts around without rebuilding them: a
 * board keeps its place in its animation and the text keeps its scroll position.
 */
@Composable
fun LessonLayout(
  arrangement: LessonArrangement,
  fold: Fold?,
  metrics: LessonMetrics,
  modifier: Modifier = Modifier,
  topBar: @Composable () -> Unit,
  visual: @Composable () -> Unit,
  panel: @Composable () -> Unit,
  text: @Composable () -> Unit,
  buttons: @Composable () -> Unit,
) {
  Layout(
    contents = listOf(
      { Box { topBar() } },
      { Box(propagateMinConstraints = true) { visual() } },
      { Box(propagateMinConstraints = true) { panel() } },
      { Box { text() } },
      { Box { buttons() } },
    ),
    modifier = modifier,
  ) { (topBarMeasurables, visualMeasurables, panelMeasurables, textMeasurables, buttonsMeasurables), constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val buttonsWidth = LessonGeometry.buttonsWidth(arrangement, width, fold, metrics, height)
    val placedButtons = buttonsMeasurables.first().measure(
      Constraints(minWidth = buttonsWidth, maxWidth = buttonsWidth, maxHeight = height),
    )

    fun measure(room: Room) =
      Constraints(minWidth = room.width, maxWidth = room.width, minHeight = room.minHeight, maxHeight = room.maxHeight)

    val placedPanel = panelMeasurables.first().measure(
      measure(LessonGeometry.panelRoom(arrangement, width, height, fold, placedButtons.height, metrics)),
    )
    val placedVisual = visualMeasurables.first().measure(
      measure(
        LessonGeometry.visualRoom(arrangement, width, height, fold, placedButtons.height, placedPanel.height, metrics),
      ),
    )
    val frames = LessonGeometry.frames(
      arrangement, width, height, fold, placedButtons.height, placedPanel.height, placedVisual.height, metrics,
    )

    val placedTop = topBarMeasurables.first().measure(Constraints.fixed(frames.topBar.width, frames.topBar.height))
    val placedText = textMeasurables.first().measure(Constraints.fixed(frames.text.width, frames.text.height))

    layout(width, height) {
      placedTop.place(frames.topBar.left, frames.topBar.top)
      placedVisual.place(frames.visual.left, frames.visual.top)
      placedPanel.place(frames.panel.left, frames.panel.top)
      placedText.place(frames.text.left, frames.text.top)
      placedButtons.place(frames.buttons.left, frames.buttons.top)
    }
  }
}
