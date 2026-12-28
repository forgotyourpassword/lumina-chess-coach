package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.coach.ArtStep
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.ComparePane
import com.luminachess.coach.coach.CompareStep
import com.luminachess.coach.coach.RecapStep
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors

/** A comparison shows both boards when the visual is at least this wide. */
internal val COMPARE_SIDE_BY_SIDE_WIDTH = 560.dp

/** The narrowest the opener picture is cropped to, so that its subject stays whole. */
private const val OPENER_MIN_ASPECT = 1.2f

/** The tallest the recap is, against its width, so that the text under it keeps its room on the cover screen. */
private const val RECAP_MAX_HEIGHT = 1.2f

/**
 * A square board as large as the space allows. It takes no more height than the board needs, so what follows
 * sits right under it, unless a minimum height is asked for, and then the board sits in the middle.
 */
@Composable
internal fun BoardSquare(modifier: Modifier = Modifier, content: @Composable (Modifier) -> Unit) {
  BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    val side = if (constraints.hasBoundedHeight) minOf(maxWidth, maxHeight) else maxWidth
    content(Modifier.size(side))
  }
}

/** The opener picture. */
@Composable
fun ArtVisual(step: ArtStep) {
  BoxWithConstraints(
    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    ArtView(
      name = step.art,
      contentDescription = step.alt,
      // In tabletop the box is wide and low, and the heads must stay in it.
      focusY = LessonArt.upwardFocus(step.art),
      modifier = Modifier
        .fillMaxWidth()
        .height(minOf(maxHeight, maxWidth / OPENER_MIN_ASPECT))
        .clip(RoundedCornerShape(20.dp))
        .background(LessonColors.stage),
    )
  }
}

/**
 * The boards of a comparison: both side by side where there is room, otherwise one with a two way switch.
 * In tabletop only the boards are above the hinge, so the labels go with the captions.
 */
@Composable
internal fun CompareVisual(step: CompareStep, theme: BoardTheme, clips: StepClips, tabletop: Boolean) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (clips.sideBySide) {
      if (!tabletop) PaneLabels(step)
      Row(Modifier.weight(1f, fill = false), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        clips.states.forEach { state ->
          BoardSquare(Modifier.weight(1f)) { ClipBoard(state, theme, it) }
        }
      }
    } else {
      PaneTabs(step, clips)
      BoardSquare(Modifier.weight(1f, fill = false)) { ClipBoard(clips.states[clips.selected], theme, it) }
    }
  }
}

/** What goes with the boards of a comparison. Both sides reserve the same room, so the boards stay level. */
@Composable
internal fun ComparePanel(step: CompareStep, clips: StepClips, tabletop: Boolean) {
  val reserve = clips.states.map { it.script }
  if (!clips.sideBySide) {
    ClipPanel(clips.states[clips.selected], reserve, Modifier.padding(horizontal = 8.dp))
    return
  }
  Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
    if (tabletop) PaneLabels(step)
    Row(Modifier.weight(1f, fill = false), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      clips.states.forEach { ClipPanel(it, reserve, Modifier.weight(1f)) }
    }
  }
}

/** The two names over their boards, the same height however they wrap. */
@Composable
private fun PaneLabels(step: CompareStep) {
  Row(
    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    listOf(step.left, step.right).forEach { pane ->
      PaneLabel(pane, selected = true, modifier = Modifier.weight(1f).fillMaxHeight())
    }
  }
}

@Composable
private fun PaneTabs(step: CompareStep, clips: StepClips) {
  Row(
    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf(step.left, step.right).forEachIndexed { index, pane ->
      PaneLabel(
        pane = pane,
        selected = index == clips.selected,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .clickable(role = Role.Tab) { clips.select(index) }
          .semantics { this.selected = index == clips.selected },
      )
    }
  }
}

@Composable
private fun PaneLabel(pane: ComparePane, selected: Boolean, modifier: Modifier = Modifier) {
  val accent = if (pane.good) LessonColors.accent else LessonColors.wrong
  val ground = when {
    !selected -> LessonColors.card
    pane.good -> LessonColors.accentSoft
    else -> LessonColors.wrongSoft
  }
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(ground)
      .heightIn(min = 44.dp)
      .padding(horizontal = 10.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (pane.good) Icons.Rounded.Check else Icons.Rounded.Close,
      contentDescription = if (pane.good) "Good" else "Not good",
      tint = accent,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = pane.label,
      color = if (selected) accent else LessonColors.textMuted,
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )
  }
}

/** Three small looping boards, each with the thing to remember, in the middle of the space. */
@Composable
fun RecapVisual(step: RecapStep, theme: BoardTheme) {
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    val height = minOf(maxHeight, maxWidth * RECAP_MAX_HEIGHT)
    RecapBoards(step, theme, Modifier.fillMaxWidth().height(height).padding(horizontal = 12.dp, vertical = 4.dp))
  }
}

@Composable
private fun RecapBoards(step: RecapStep, theme: BoardTheme, modifier: Modifier) {
  BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
    val count = step.points.size.coerceAtLeast(1)
    val gap = 10.dp
    if (maxWidth >= 480.dp && maxWidth > maxHeight * 1.1f) {
      val board = minOf((maxWidth - gap * (count - 1)) / count, maxHeight * 0.7f)
      // No taller than its columns, so it sits in the middle; the columns hang from one line, so the boards are
      // level however the texts under them wrap.
      Row(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.Top,
      ) {
        step.points.forEach { point ->
          Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            RecapBoard(point.clip, theme, Modifier.size(board))
            RecapText(point.text, Modifier.padding(top = 8.dp), TextAlign.Center)
          }
        }
      }
    } else {
      val board = minOf(maxWidth * 0.42f, maxOf(96.dp, (maxHeight - gap * (count - 1)) / count))
      Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically),
      ) {
        step.points.forEach { point ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            RecapBoard(point.clip, theme, Modifier.size(board))
            RecapText(point.text, Modifier.weight(1f).padding(start = 14.dp), TextAlign.Start)
          }
        }
      }
    }
  }
}

/** A small looping board that stands still while it is scrolled out of view. */
@Composable
private fun RecapBoard(clip: Clip, theme: BoardTheme, modifier: Modifier) {
  var inView by remember { mutableStateOf(true) }
  ClipPlayer(
    clip = clip,
    theme = theme,
    // The bounds are clipped by the scrolling parent, so nothing is left of them once the board is out of sight.
    modifier = modifier.onGloballyPositioned { inView = !it.boundsInWindow().isEmpty },
    playing = inView,
    showControls = false,
  )
}

@Composable
private fun RecapText(text: String, modifier: Modifier, align: TextAlign) {
  Text(
    text = text,
    color = LessonColors.text,
    fontSize = 17.sp,
    lineHeight = 23.sp,
    fontWeight = FontWeight.Medium,
    textAlign = align,
    modifier = modifier,
  )
}
