package com.luminachess.coach.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.ui.board.LuminaChessBoard
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette
import com.luminachess.coach.viewmodel.LuminaUiState

@Composable
fun LearnScreen(
  state: LuminaUiState,
  foldable: FoldableUiInfo,
  onOpenSpark: (CurriculumLesson) -> Unit,
  onCloseSpark: () -> Unit,
  onStartChapter: (CurriculumLesson, Boolean) -> Unit,
  onQuickStartGame: () -> Unit,
) {
  val completedCount = state.completedChapterIds.size
  val totalChapters = BeginnerCurriculum.CHAPTERS.size
  val progress = completedCount.toFloat() / totalChapters.toFloat()
  val columns = if (foldable.isUnfoldedScreen) 2 else 1

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp),
  ) {
    // Header Banner
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF131A26),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF26334A), RoundedCornerShape(18.dp)),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.School, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
              Text(
                text = "Beginner Guided Path",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Learn progressively through visual spotlights, mini-games, and real games with Maia-3 live coaching.",
              fontSize = 12.sp,
              color = Color(0xFF9CA3AF),
              lineHeight = 17.sp,
            )
          }
          Spacer(Modifier.width(12.dp))
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0E3A28),
            modifier = Modifier.border(1.dp, Color(0xFF34D399).copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
          ) {
            Text(
              text = state.maiaStatus,
              fontSize = 11.sp,
              color = Color(0xFF6EE7B7),
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Spacer(Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "$completedCount of $totalChapters Chapters Mastered",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFD1D5DB),
          )
          Text(
            text = "${(progress * 100).toInt()}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF34D399),
          )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
          progress = { progress.coerceAtLeast(0.06f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = Color(0xFF34D399),
          trackColor = Color(0xFF1F2937),
        )
      }
    }

    Spacer(Modifier.height(12.dp))

    // 6-Chapter Grid
    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      contentPadding = PaddingValues(bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      items(BeginnerCurriculum.CHAPTERS, key = { it.id }) { chapter ->
        ChapterCard(
          chapter = chapter,
          isCompleted = chapter.id in state.completedChapterIds,
          onOpenSpark = { onOpenSpark(chapter) },
          onPlayDrill = { onStartChapter(chapter, true) },
          onPlayRealGame = { onStartChapter(chapter, false) },
        )
      }
    }
  }

  // Visual Spark Interactive Spotlight Modal
  val sparkChapter = state.sparkPreviewChapter
  if (sparkChapter != null) {
    VisualSparkDialog(
      chapter = sparkChapter,
      boardTheme = state.boardTheme,
      onDismiss = onCloseSpark,
      onStartDrill = { onStartChapter(sparkChapter, true) },
      onStartRealGame = { onStartChapter(sparkChapter, false) },
    )
  }
}

@Composable
private fun ChapterCard(
  chapter: CurriculumLesson,
  isCompleted: Boolean,
  onOpenSpark: () -> Unit,
  onPlayDrill: () -> Unit,
  onPlayRealGame: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color(0xFF131722),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = if (isCompleted) Color(0xFF34D399).copy(alpha = 0.5f) else Color(0xFF232B3D),
        shape = RoundedCornerShape(16.dp),
      ),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(CircleShape)
              .background(if (isCompleted) Color(0xFF10B981) else Color(0xFF1E293B)),
            contentAlignment = Alignment.Center,
          ) {
            if (isCompleted) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF042214), modifier = Modifier.size(20.dp))
            } else {
              Text(
                text = "${chapter.chapterNumber}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF60A5FA),
              )
            }
          }
          Column {
            Text(
              text = chapter.title,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = Color.White,
            )
            Text(
              text = "Maia Sparring ~${chapter.sparringElo.toInt()} Elo",
              fontSize = 11.sp,
              color = Color(0xFF60A5FA),
            )
          }
        }
      }

      Spacer(Modifier.height(8.dp))
      Text(
        text = chapter.subtitle,
        fontSize = 12.sp,
        color = Color(0xFF9CA3AF),
        lineHeight = 17.sp,
      )

      Spacer(Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onOpenSpark,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFFBBF24))
          Spacer(Modifier.width(4.dp))
          Text("Visual Spark", fontSize = 11.sp, color = Color(0xFFFDE68A))
        }
        Button(
          onClick = onPlayDrill,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
          modifier = Modifier.weight(1f),
        ) {
          Text("Mini-Game", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Button(
          onClick = onPlayRealGame,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF042214))
          Text("Real Game", fontSize = 11.sp, color = Color(0xFF042214), fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun VisualSparkDialog(
  chapter: CurriculumLesson,
  boardTheme: BoardTheme,
  onDismiss: () -> Unit,
  onStartDrill: () -> Unit,
  onStartRealGame: () -> Unit,
) {
  val sparkBoard = remember(chapter.sparkFen) { ChessBoard.fromFen(chapter.sparkFen) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = Color(0xFF111622),
      modifier = Modifier
        .padding(16.dp)
        .widthIn(max = 520.dp)
        .border(1.dp, Color(0xFF2E3A54), RoundedCornerShape(22.dp)),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CHAPTER ${chapter.chapterNumber} · 60-SEC VISUAL SPARK",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFBBF24),
            )
            Text(
              text = chapter.sparkTitle,
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF9CA3AF))
          }
        }

        Spacer(Modifier.height(10.dp))

        LuminaChessBoard(
          board = sparkBoard,
          theme = boardTheme,
          highlights = chapter.sparkHighlights,
          arrows = chapter.sparkArrows,
          spotlightDimEnabled = true,
          interactive = false,
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp),
        )

        Spacer(Modifier.height(12.dp))

        // Shadow Legend Chips
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          chapter.sparkHighlights.take(3).forEach { hl ->
            val accent = ShadowPalette.brightAccent(hl.color)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = ShadowPalette.cardBg(hl.color),
              modifier = Modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
            ) {
              Text(
                text = hl.legendLabel ?: "",
                fontSize = 11.sp,
                color = accent,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        Text(
          text = chapter.sparkExplanation,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color(0xFFE5E7EB),
        )

        Spacer(Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onStartDrill,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Practice Mini-Game", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
          }
          Button(
            onClick = onStartRealGame,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text("Play Coached Game", color = Color(0xFF042214), fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }
    }
  }
}
