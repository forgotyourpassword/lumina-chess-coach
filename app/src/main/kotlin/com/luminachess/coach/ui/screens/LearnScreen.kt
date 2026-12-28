package com.luminachess.coach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
  gridState: LazyGridState,
  onOpenLesson: (CurriculumLesson) -> Unit,
  onPlayCoached: (CurriculumLesson) -> Unit,
) {
  val lessons = BeginnerCurriculum.CHAPTERS
  val thumbnails = remember(list.loads) {
    list.loads.mapValues { (_, load) -> (load as? LessonLoad.Ready)?.deck?.thumbnailClip() }
  }
  val doneCount = lessons.count { it.id in completedIds }
  val playable = lessons.map { it.id }.filter { list.loads[it] is LessonLoad.Ready }
  val continueId = LessonProgress.continueLesson(playable, list.lastLessonId, list.savedSteps, completedIds)
  val continueLesson = continueId?.let { BeginnerCurriculum.byId(it) }
  val columns = if (foldable.isUnfoldedScreen) 2 else 1
  // In book posture the gap between the two columns sits over the fold.
  val columnGap = if (foldable.posture == DevicePosture.BOOK_HALF_OPEN) 32.dp else 12.dp

  LazyVerticalGrid(
    columns = GridCells.Fixed(columns),
    state = gridState,
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
    horizontalArrangement = Arrangement.spacedBy(columnGap),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item(key = "title", span = { GridItemSpan(maxLineSpan) }) {
      CourseHeading(doneCount, lessons.size)
    }

    if (continueLesson != null) {
      item(key = "continue", span = { GridItemSpan(maxLineSpan) }) {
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
      item(key = "part_${phase.name}", span = { GridItemSpan(maxLineSpan) }) {
        PartHeader(phase, phaseLessons.count { it.id in completedIds }, phaseLessons.size)
      }
      items(phaseLessons, key = { it.id }) { lesson ->
        LessonCard(
          lesson = lesson,
          load = list.loads[lesson.id],
          thumbnail = thumbnails[lesson.id],
          theme = boardTheme,
          isDone = lesson.id in completedIds,
          savedStep = list.savedSteps[lesson.id],
          onOpen = { onOpenLesson(lesson) },
          onPlay = { onPlayCoached(lesson) },
        )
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
