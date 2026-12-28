package com.luminachess.coach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.CurriculumPhase
import com.luminachess.coach.coach.LessonLoad
import com.luminachess.coach.coach.LessonProgress
import com.luminachess.coach.coach.thumbnailClip
import com.luminachess.coach.ui.foldable.DevicePosture
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors
import com.luminachess.coach.viewmodel.LessonListState

/** The course: where to carry on, then the four parts with a card for each lesson. */
@Composable
fun LearnScreen(
  list: LessonListState,
  completedIds: Set<String>,
  boardTheme: BoardTheme,
  foldable: FoldableUiInfo,
  listState: LazyListState,
  onOpenLesson: (CurriculumLesson) -> Unit,
  onPlayCoached: (CurriculumLesson) -> Unit,
) {
  val lessons = BeginnerCurriculum.CHAPTERS
  val thumbnails = remember(list.loads) {
    list.loads.mapValues { (_, load) -> (load as? LessonLoad.Ready)?.deck?.thumbnailClip() }
  }
  val doneCount = lessons.count { it.id in completedIds }
  // Chosen from the saved progress at once; the decks only add the step count.
  val offered = LessonProgress.offered(lessons.map { it.id }, list.loads)
  val continueId = LessonProgress.continueLesson(offered, list.lastLessonId, list.savedSteps, completedIds)
  val continueLesson = continueId?.let { BeginnerCurriculum.byId(it) }
  val columns = if (foldable.isUnfoldedScreen) 2 else 1
  // In book posture the gap between the two columns sits over the fold.
  val columnGap = if (foldable.posture == DevicePosture.BOOK_HALF_OPEN) 32.dp else 12.dp

  LazyColumn(
    state = listState,
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "title") { CourseHeading(doneCount, lessons.size) }

    if (continueLesson != null) {
      item(key = "continue") {
        ContinueCard(
          lesson = continueLesson,
          deck = (list.loads[continueLesson.id] as? LessonLoad.Ready)?.deck,
          savedStep = list.savedSteps[continueLesson.id],
          nothingDoneYet = doneCount == 0,
          onClick = { onOpenLesson(continueLesson) },
        )
      }
    }

    CurriculumPhase.entries.forEach { phase ->
      val phaseLessons = BeginnerCurriculum.byPhase(phase)
      item(key = "part_${phase.name}") {
        PartHeader(phase, phaseLessons.count { it.id in completedIds }, phaseLessons.size)
      }
      items(phaseLessons.chunked(columns), key = { "row_${it.first().id}" }) { row ->
        // Cards side by side are as tall as the taller of the two.
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .then(if (columns > 1) Modifier.height(IntrinsicSize.Max) else Modifier),
          horizontalArrangement = Arrangement.spacedBy(columnGap),
        ) {
          row.forEach { lesson ->
            LessonCard(
              lesson = lesson,
              load = list.loads[lesson.id],
              thumbnail = thumbnails[lesson.id],
              theme = boardTheme,
              isDone = lesson.id in completedIds,
              savedStep = list.savedSteps[lesson.id],
              onOpen = { onOpenLesson(lesson) },
              onPlay = { onPlayCoached(lesson) },
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
          repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
      }
    }
  }
}

@Composable
private fun CourseHeading(done: Int, total: Int) {
  Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
    Text("Learn chess", color = LessonColors.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
    Text("$done of $total lessons done", color = LessonColors.textMuted, fontSize = 16.sp)
    LinearProgressIndicator(
      progress = { done.toFloat() / total },
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 10.dp)
        .height(8.dp)
        .clip(RoundedCornerShape(4.dp)),
      color = LessonColors.accent,
      trackColor = LessonColors.track,
      drawStopIndicator = {},
    )
  }
}
