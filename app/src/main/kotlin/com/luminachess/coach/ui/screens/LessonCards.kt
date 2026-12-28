package com.luminachess.coach.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.CurriculumPhase
import com.luminachess.coach.coach.LessonDeck
import com.luminachess.coach.coach.LessonLoad
import com.luminachess.coach.ui.lesson.ArtView
import com.luminachess.coach.ui.lesson.LessonArt
import com.luminachess.coach.ui.lesson.ClipThumbnail
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors

private val CARD_SHAPE = RoundedCornerShape(20.dp)

/** The lesson to carry on with, over its picture. */
@Composable
fun ContinueCard(
  lesson: CurriculumLesson,
  deck: LessonDeck?,
  savedStep: Int?,
  nothingDoneYet: Boolean,
  onClick: () -> Unit,
) {
  val eyebrow = when {
    savedStep != null -> "Continue"
    nothingDoneYet -> "Start here"
    else -> "Up next"
  }
  // Until the deck is read the step is all that is known.
  val detail = when {
    savedStep != null && deck != null -> "Step ${savedStep + 1} of ${deck.steps.size}"
    savedStep != null -> "Step ${savedStep + 1}"
    deck != null -> stepsAndMinutes(deck)
    else -> ""
  }
  Surface(onClick = onClick, shape = CARD_SHAPE, color = LessonColors.card, modifier = Modifier.fillMaxWidth()) {
    BoxWithConstraints {
      // Close to the picture's own shape on the cover screen, a banner on the inner one.
      val minHeight = minOf(maxWidth * 0.5625f, 260.dp)
      // As wide as the card, or the picture would end where the text does.
      Box(Modifier.fillMaxWidth()) {
        ArtView(
          name = lesson.art,
          contentDescription = null,
          modifier = Modifier.matchParentSize(),
          focusY = LessonArt.CARD_FOCUS,
        )
        Box(
          Modifier
            .matchParentSize()
            .background(
              Brush.horizontalGradient(
                0.0f to LessonColors.page.copy(alpha = 0.92f),
                0.45f to LessonColors.page.copy(alpha = 0.6f),
                0.8f to LessonColors.page.copy(alpha = 0.0f),
              ),
            ),
        )
        Column(
          modifier = Modifier.fillMaxWidth(0.62f).heightIn(min = minHeight).padding(18.dp),
          verticalArrangement = Arrangement.Bottom,
        ) {
          Text(eyebrow, color = LessonColors.accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
          Text(
            text = lesson.title,
            color = LessonColors.text,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
          )
          Box {
            // Holds the room of the longest this line gets, so the card keeps its height when the deck arrives.
            Text("00 steps, about 00 min", fontSize = 15.sp, modifier = Modifier.alpha(0f).clearAndSetSemantics {})
            Text(detail, color = LessonColors.text, fontSize = 15.sp)
          }
        }
      }
    }
  }
}

/** The picture, name and summary of one of the four parts, with how much of it is done. */
@Composable
fun PartHeader(phase: CurriculumPhase, done: Int, total: Int) {
  BoxWithConstraints(
    Modifier
      .fillMaxWidth()
      .padding(top = 14.dp)
      .clip(CARD_SHAPE),
  ) {
    // Tall enough for the heads of the pieces, more so where the header is wide.
    val height = (maxWidth * 0.26f).coerceIn(156.dp, 210.dp)
    Box(Modifier.fillMaxWidth()) {
      ArtView(
        name = phase.art,
        contentDescription = null,
        modifier = Modifier.matchParentSize(),
        focusY = LessonArt.upwardFocus(phase.art),
      )
      Box(
        Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              0.0f to LessonColors.page.copy(alpha = 0.96f),
              0.55f to LessonColors.page.copy(alpha = 0.7f),
              1.0f to LessonColors.page.copy(alpha = 0.05f),
            ),
          ),
      )
      Column(
        modifier = Modifier.fillMaxWidth(0.66f).heightIn(min = height).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Bottom,
      ) {
        Text(phase.label, color = LessonColors.part(phase.phaseNumber), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(phase.title, color = LessonColors.text, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold)
        Text(phase.subtitle, color = LessonColors.text, fontSize = 15.sp, lineHeight = 20.sp)
        Text("$done of $total done", color = LessonColors.textMuted, fontSize = 14.sp)
      }
    }
  }
}

/** One lesson: a position from it, what it is about and how far the learner is. The whole card opens it. */
@Composable
fun LessonCard(
  lesson: CurriculumLesson,
  load: LessonLoad?,
  thumbnail: Clip?,
  theme: BoardTheme,
  isDone: Boolean,
  savedStep: Int?,
  onOpen: () -> Unit,
  onPlay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val deck = (load as? LessonLoad.Ready)?.deck
  Surface(onClick = onOpen, shape = CARD_SHAPE, color = LessonColors.card, modifier = modifier.fillMaxWidth()) {
    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      if (thumbnail != null) {
        ClipThumbnail(clip = thumbnail, theme = theme, modifier = Modifier.size(104.dp))
      } else {
        Box(
          Modifier.size(104.dp).clip(RoundedCornerShape(14.dp)).background(LessonColors.stage),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "${lesson.chapterNumber}",
            color = LessonColors.part(lesson.phase.phaseNumber),
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = lesson.title,
          color = LessonColors.text,
          fontSize = 18.sp,
          lineHeight = 23.sp,
          fontWeight = FontWeight.Bold,
        )
        // Never cut: every subtitle fits two lines at normal text size, and takes more rather than lose words.
        Text(text = lesson.subtitle, color = LessonColors.textMuted, fontSize = 14.sp, lineHeight = 19.sp)
        Text(
          text = when {
            deck != null -> stepsAndMinutes(deck)
            load == null -> ""
            load is LessonLoad.Missing -> "Coming soon"
            else -> "Not available"
          },
          color = LessonColors.textMuted,
          fontSize = 14.sp,
        )
        // In a card made taller by its neighbor, this keeps Play at the bottom.
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(Modifier.weight(1f)) {
            when {
              savedStep != null && deck != null -> StepProgress(savedStep, deck.steps.size, lesson.phase)
              isDone -> DoneMark()
            }
          }
          PlayButton(lesson.title, onPlay)
        }
      }
    }
  }
}

@Composable
private fun StepProgress(savedStep: Int, count: Int, phase: CurriculumPhase) {
  LinearProgressIndicator(
    progress = { (savedStep + 1f) / count },
    modifier = Modifier
      .fillMaxWidth()
      .height(6.dp)
      .clip(RoundedCornerShape(3.dp))
      .semantics { contentDescription = "Step ${savedStep + 1} of $count" },
    color = LessonColors.part(phase.phaseNumber),
    trackColor = LessonColors.track,
    drawStopIndicator = {},
  )
}

@Composable
private fun DoneMark() {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LessonColors.accent, modifier = Modifier.size(18.dp))
    Text("Done", color = LessonColors.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun PlayButton(title: String, onPlay: () -> Unit) {
  FilledTonalButton(
    onClick = onPlay,
    contentPadding = PaddingValues(start = 8.dp, end = 12.dp),
    colors = ButtonDefaults.filledTonalButtonColors(
      containerColor = LessonColors.cardRaised,
      contentColor = LessonColors.accent,
    ),
    modifier = Modifier.semantics { contentDescription = "Play a coached game for $title" },
  ) {
    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
    Text("Play", fontSize = 14.sp, fontWeight = FontWeight.Bold)
  }
}

private fun stepsAndMinutes(deck: LessonDeck): String = "${deck.steps.size} steps, about ${deck.minutes} min"
