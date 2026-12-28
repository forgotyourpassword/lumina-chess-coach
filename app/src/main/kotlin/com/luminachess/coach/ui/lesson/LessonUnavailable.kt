package com.luminachess.coach.ui.lesson

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.LessonLoad
import com.luminachess.coach.coach.LessonLoader
import com.luminachess.coach.ui.theme.LessonColors

/** Shown while a lesson is being read, and when there is no lesson to play. */
@Composable
fun LessonUnavailable(lesson: CurriculumLesson, load: LessonLoad?, actions: LessonActions) {
  val debuggable = LocalContext.current.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
  ) {
    if (load == null || load is LessonLoad.Ready) {
      CircularProgressIndicator(color = LessonColors.accent)
      return@Column
    }
    ArtView(
      name = lesson.art,
      contentDescription = null,
      modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().height(200.dp).clip(RoundedCornerShape(20.dp)),
    )
    Text(
      text = lesson.title,
      color = LessonColors.text,
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center,
    )
    Text(
      text = if (load is LessonLoad.Missing) "Coming soon." else "This lesson could not be opened.",
      color = LessonColors.textMuted,
      fontSize = 18.sp,
      textAlign = TextAlign.Center,
    )
    if (debuggable) {
      Text(
        text = when (load) {
          is LessonLoad.Broken -> load.reason
          else -> "No file at assets/${LessonLoader.path(lesson.id)}"
        },
        color = LessonColors.hint,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
      )
    }
    Row(Modifier.widthIn(max = 520.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      SecondaryButton("All lessons", actions.onClose, Modifier.weight(1f))
      PrimaryButton("Play against Maia", actions.onPlayCoached, Modifier.weight(1f))
    }
  }
}
