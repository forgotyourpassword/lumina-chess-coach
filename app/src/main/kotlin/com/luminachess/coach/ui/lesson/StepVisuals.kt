package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.coach.ArtStep
import com.luminachess.coach.coach.ComparePane
import com.luminachess.coach.coach.CompareStep
import com.luminachess.coach.coach.RecapStep
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors

/** The narrowest the opener picture is cropped to, so that its subject stays whole. */
private const val OPENER_MIN_ASPECT = 1.2f

/** The opener picture. */
@Composable
fun ArtVisual(step: ArtStep) {
  BoxWithConstraints(
    Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    ArtView(
      name = step.art,
      contentDescription = step.alt,
      modifier = Modifier
        .fillMaxWidth()
        .height(minOf(maxHeight, maxWidth / OPENER_MIN_ASPECT))
        .clip(RoundedCornerShape(20.dp))
        .background(LessonColors.stage),
    )
  }
}

/** Two boards side by side where there is room, otherwise one board and a two way switch. */
@Composable
fun CompareVisual(step: CompareStep, theme: BoardTheme) {
  BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)) {
    if (maxWidth >= 560.dp) {
      Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(step.left, step.right).forEach { pane ->
          Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            PaneLabel(pane, selected = true, modifier = Modifier.fillMaxWidth())
            ClipPlayer(clip = pane.clip, theme = theme, modifier = Modifier.weight(1f).fillMaxWidth())
          }
        }
      }
    } else {
      SwitchedCompare(step, theme)
    }
  }
}

@Composable
private fun SwitchedCompare(step: CompareStep, theme: BoardTheme) {
  var selected by rememberSaveable { mutableIntStateOf(0) }
  // The second board comes up by itself once, unless the learner has already chosen.
  var movedOn by rememberSaveable { mutableStateOf(false) }
  val panes = listOf(step.left, step.right)

  Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      panes.forEachIndexed { index, pane ->
        PaneLabel(
          pane = pane,
          selected = index == selected,
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab) {
              selected = index
              movedOn = true
            }
            .semantics { this.selected = index == selected },
        )
      }
    }
    key(selected) {
      ClipPlayer(
        clip = panes[selected].clip,
        theme = theme,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        onLoopFinished = {
          if (!movedOn && selected == 0) {
            movedOn = true
            selected = 1
          }
        },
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
      .padding(bottom = 6.dp)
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

/** Three small looping boards, each with the thing to remember. */
@Composable
fun RecapVisual(step: RecapStep, theme: BoardTheme) {
  BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp)) {
    val count = step.points.size.coerceAtLeast(1)
    val gap = 10.dp
    if (maxWidth >= 480.dp && maxWidth > maxHeight * 1.1f) {
      val board = minOf((maxWidth - gap * (count - 1)) / count, maxHeight * 0.7f)
      Row(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(gap),
      ) {
        step.points.forEach { point ->
          Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            ClipPlayer(clip = point.clip, theme = theme, modifier = Modifier.size(board), showControls = false)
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
            ClipPlayer(clip = point.clip, theme = theme, modifier = Modifier.size(board), showControls = false)
            RecapText(point.text, Modifier.weight(1f).padding(start = 14.dp), TextAlign.Start)
          }
        }
      }
    }
  }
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
