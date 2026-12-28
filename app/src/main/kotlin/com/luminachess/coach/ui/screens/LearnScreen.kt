package com.luminachess.coach.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.R
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.CurriculumPhase
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.viewmodel.LuminaUiState

@Composable
fun LearnScreen(
  state: LuminaUiState,
  foldable: FoldableUiInfo,
  onOpenLesson: (CurriculumLesson) -> Unit,
  onCloseLesson: () -> Unit,
  onMarkLessonCompleted: (String) -> Unit,
  onStartChapter: (CurriculumLesson, Boolean) -> Unit,
) {
  val openLesson = state.activeLessonDetail
  if (openLesson != null) {
    LessonDetailScreen(
      lesson = openLesson,
      boardTheme = state.boardTheme,
      foldable = foldable,
      isCompleted = openLesson.id in state.completedChapterIds,
      onBack = onCloseLesson,
      onMarkCompleted = onMarkLessonCompleted,
      onStartCoachedGame = onStartChapter,
    )
    return
  }

  var selectedPhase by remember { mutableStateOf<CurriculumPhase?>(null) }

  val completedCount = state.completedChapterIds.size
  val totalLessons = BeginnerCurriculum.CHAPTERS.size
  val progress = completedCount.toFloat() / totalLessons.toFloat()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 14.dp, vertical = 10.dp),
  ) {
    // Friendly Progress Header with Nano Banana OLED Hero Artwork
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF0B0E14),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF26334A), RoundedCornerShape(18.dp)),
    ) {
      Box(modifier = Modifier.fillMaxWidth()) {
        Image(
          painter = painterResource(id = R.drawable.banner_learn_hero),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          alignment = Alignment.CenterEnd,
          modifier = Modifier
            .matchParentSize()
            .clip(RoundedCornerShape(18.dp)),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.horizontalGradient(
                colorStops = arrayOf(
                  0.0f to Color(0xF50B0E14),
                  0.58f to Color(0xCC0B0E14),
                  1.0f to Color(0x330B0E14),
                ),
              ),
            ),
        )
        Column(modifier = Modifier.padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.School, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
              Text(
                text = "Learn Chess Step by Step",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
            Spacer(Modifier.height(3.dp))
            Text(
              text = "20 friendly lessons from absolute zero to winning real games—clear explanations, live board demos & fun puzzles.",
              fontSize = 12.sp,
              color = Color(0xFF9CA3AF),
              lineHeight = 16.sp,
            )
          }
          Spacer(Modifier.width(10.dp))
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0E3A28),
            modifier = Modifier.border(1.dp, Color(0xFF34D399).copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
          ) {
            Text(
              text = "$completedCount / $totalLessons Done",
              fontSize = 11.sp,
              color = Color(0xFF6EE7B7),
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
          progress = { progress.coerceAtLeast(0.03f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = Color(0xFF34D399),
          trackColor = Color(0xFF1F2937),
        )

        Spacer(Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PhaseFilterChip("All (20)", selectedPhase == null, Modifier.weight(0.9f)) { selectedPhase = null }
          CurriculumPhase.entries.forEach { ph ->
            PhaseFilterChip(ph.label, selectedPhase == ph, Modifier.weight(1f)) { selectedPhase = ph }
          }
        }
      }
      }
    }

    Spacer(Modifier.height(10.dp))

    val phasesToShow = if (selectedPhase == null) CurriculumPhase.entries else listOf(selectedPhase!!)

    LazyColumn(
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      phasesToShow.forEach { phase ->
        val phaseLessons = BeginnerCurriculum.byPhase(phase)
        val phaseDone = phaseLessons.count { it.id in state.completedChapterIds }

        item(key = "header_${phase.name}") {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${phase.label} · ${phase.title}",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF93C5FD),
              )
              Text(
                text = phase.subtitle,
                fontSize = 11.5.sp,
                color = Color(0xFF9CA3AF),
              )
            }
            Text(
              text = "$phaseDone/${phaseLessons.size}",
              fontSize = 12.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = if (phaseDone == phaseLessons.size) Color(0xFF34D399) else Color(0xFF9CA3AF),
            )
          }
        }

        if (foldable.isUnfoldedScreen) {
          val rows = phaseLessons.chunked(2)
          items(rows, key = { "row_${it.first().id}" }) { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              pair.forEach { lesson ->
                LessonCatalogCard(
                  lesson = lesson,
                  isCompleted = lesson.id in state.completedChapterIds,
                  onOpenLesson = { onOpenLesson(lesson) },
                  onPlayCoached = { onStartChapter(lesson, true) },
                  modifier = Modifier.weight(1f),
                )
              }
              if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
          }
        } else {
          items(phaseLessons, key = { it.id }) { lesson ->
            LessonCatalogCard(
              lesson = lesson,
              isCompleted = lesson.id in state.completedChapterIds,
              onOpenLesson = { onOpenLesson(lesson) },
              onPlayCoached = { onStartChapter(lesson, true) },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PhaseFilterChip(
  label: String,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (selected) Color(0xFF2563EB) else Color(0xFF1A2232),
    modifier = modifier
      .border(1.dp, if (selected) Color(0xFF60A5FA) else Color(0xFF29344B), RoundedCornerShape(10.dp))
      .clickable { onClick() },
  ) {
    Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) Color.White else Color(0xFF9CA3AF),
      )
    }
  }
}

@Composable
private fun LessonCatalogCard(
  lesson: CurriculumLesson,
  isCompleted: Boolean,
  onOpenLesson: () -> Unit,
  onPlayCoached: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF131722),
    modifier = modifier
      .border(
        width = 1.dp,
        color = if (isCompleted) Color(0xFF34D399).copy(alpha = 0.55f) else Color(0xFF232B3D),
        shape = RoundedCornerShape(16.dp),
      )
      .clickable { onOpenLesson() },
  ) {
    Column(modifier = Modifier.padding(13.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier = Modifier
              .size(30.dp)
              .clip(CircleShape)
              .background(if (isCompleted) Color(0xFF10B981) else Color(0xFF1B2538)),
            contentAlignment = Alignment.Center,
          ) {
            if (isCompleted) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF042214), modifier = Modifier.size(18.dp))
            } else {
              Text("${lesson.chapterNumber}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF60A5FA))
            }
          }
          Column {
            Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color.White, maxLines = 1)
            Text(
              text = "${lesson.visualSteps.size} Live Demos · ${lesson.drills.size} Challenges · Maia ~${lesson.sparringElo.toInt()}",
              fontSize = 10.5.sp,
              color = Color(0xFF60A5FA),
            )
          }
        }
      }

      Spacer(Modifier.height(6.dp))
      Text(
        text = lesson.subtitle,
        fontSize = 11.5.sp,
        color = Color(0xFF9CA3AF),
        lineHeight = 16.sp,
        maxLines = 2,
      )

      Spacer(Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onOpenLesson,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
          modifier = Modifier.weight(1.25f),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFFFDE68A))
          Spacer(Modifier.width(4.dp))
          Text("Start Lesson", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onPlayCoached,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(0.85f),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF34D399))
          Spacer(Modifier.width(2.dp))
          Text("Play", fontSize = 11.sp, color = Color(0xFF6EE7B7), fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
