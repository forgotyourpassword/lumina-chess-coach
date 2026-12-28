package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.ui.theme.LessonColors

/** The way out of the lesson, one progress segment for each step (tap a finished one to return to it) and the step count. */
@Composable
fun LessonTopBar(
  step: Int,
  count: Int,
  maxStep: Int,
  onLeave: () -> Unit,
  onSelectStep: (Int) -> Unit,
  onStartAgain: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onLeave) {
      Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "All lessons", tint = LessonColors.text)
    }
    Row(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(count) { index ->
        val color = when {
          index == step -> LessonColors.accent
          index <= maxStep -> LessonColors.accent.copy(alpha = 0.45f)
          else -> LessonColors.track
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(enabled = index != step && index <= maxStep, role = Role.Button) { onSelectStep(index) }
            .semantics { contentDescription = "Step ${index + 1}" },
          contentAlignment = Alignment.Center,
        ) {
          Box(
            Modifier
              .fillMaxWidth()
              .height(if (index == step) 8.dp else 5.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(color),
          )
        }
      }
    }
    if (count > 0) {
      Text(
        text = "${step + 1}/$count",
        color = LessonColors.textMuted,
        fontSize = 14.sp,
        maxLines = 1,
        modifier = Modifier.padding(horizontal = 8.dp),
      )
    }
    if (step > 0) {
      IconButton(onClick = onStartAgain) {
        Icon(Icons.Rounded.RestartAlt, contentDescription = "Start again", tint = LessonColors.textMuted)
      }
    }
  }
}

/**
 * The title of a step and what follows it. It scrolls if it must, and goes back to the top whenever
 * [resetKey] changes, so new feedback is never left out of sight.
 */
@Composable
fun LessonTextPanel(title: String, resetKey: Any?, content: @Composable ColumnScope.() -> Unit) {
  val scroll = rememberScrollState()
  LaunchedEffect(resetKey) { scroll.scrollTo(0) }
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(scroll)
      .padding(vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = title,
      color = LessonColors.text,
      fontSize = 22.sp,
      lineHeight = 28.sp,
      fontWeight = FontWeight.Bold,
    )
    content()
  }
}

@Composable
fun BodyText(text: String) {
  Text(text = text, color = LessonColors.text, fontSize = 18.sp, lineHeight = 26.sp)
}

/** A short piece of feedback on a coloured ground. */
@Composable
fun FeedbackNote(text: String, background: Color, accent: Color) {
  Text(
    text = text,
    color = accent,
    fontSize = 17.sp,
    lineHeight = 24.sp,
    fontWeight = FontWeight.SemiBold,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(background)
      .padding(horizontal = 14.dp, vertical = 10.dp),
  )
}

/** A quiet link-like button for the text panel. */
@Composable
fun QuietButton(label: String, onClick: () -> Unit) {
  TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 4.dp)) {
    Text(label, color = LessonColors.info, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
  }
}

/**
 * The buttons at the bottom. Back and the forward button keep their place on every step; [extra] adds a row
 * above them (drill help, or what to do after the last step).
 */
@Composable
fun LessonButtons(
  backEnabled: Boolean,
  onBack: () -> Unit,
  nextLabel: String,
  nextEmphasised: Boolean,
  onNext: () -> Unit,
  extra: (@Composable RowScope.() -> Unit)? = null,
) {
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (extra != null) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = extra,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      SecondaryButton("Back", onBack, Modifier.weight(0.8f), enabled = backEnabled)
      if (nextEmphasised) {
        PrimaryButton(nextLabel, onNext, Modifier.weight(1.2f))
      } else {
        SecondaryButton(nextLabel, onNext, Modifier.weight(1.2f))
      }
    }
  }
}

@Composable
fun PrimaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  Button(
    onClick = onClick,
    modifier = modifier.heightIn(min = 52.dp),
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    colors = ButtonDefaults.buttonColors(containerColor = LessonColors.accent, contentColor = LessonColors.onAccent),
  ) {
    Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
  }
}

@Composable
fun SecondaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier.heightIn(min = 52.dp),
    shape = RoundedCornerShape(14.dp),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    colors = ButtonDefaults.outlinedButtonColors(
      contentColor = LessonColors.text,
      disabledContentColor = LessonColors.textMuted.copy(alpha = 0.5f),
    ),
  ) {
    Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
  }
}
