package com.luminachess.coach.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.luminachess.coach.R
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.ui.foldable.rememberFoldableUiInfo
import com.luminachess.coach.ui.lesson.LessonActions
import com.luminachess.coach.ui.lesson.LessonPlayerScreen
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors
import com.luminachess.coach.viewmodel.AppTab
import com.luminachess.coach.viewmodel.ChessGameViewModel
import com.luminachess.coach.viewmodel.LessonViewModel
import com.luminachess.coach.viewmodel.PlayMode

private data class NavDest(
  val tab: AppTab,
  val label: String,
  val icon: ImageVector,
)

private val NAV_DESTINATIONS = listOf(
  NavDest(AppTab.LEARN, "Learn", Icons.Rounded.School),
  NavDest(AppTab.PLAY, "Coach", Icons.Rounded.SportsEsports),
  NavDest(AppTab.FREE_PLAY_SETUP, "10 Levels", Icons.Rounded.Psychology),
  NavDest(AppTab.LOCAL_PVP, "Local PvP", Icons.Rounded.Groups),
)

@Composable
fun LuminaApp(
  viewModel: ChessGameViewModel = viewModel(),
  lessonViewModel: LessonViewModel = viewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val lessonList by lessonViewModel.list.collectAsStateWithLifecycle()
  val lessonPlayer by lessonViewModel.player.collectAsStateWithLifecycle()
  val foldable = rememberFoldableUiInfo()
  // Held here so the list is where it was left after a lesson or a game.
  val lessonListScroll = rememberLazyGridState()

  val openLesson = state.activeLessonDetail?.takeIf { state.activeTab == AppTab.LEARN }
  LaunchedEffect(openLesson?.id) {
    if (openLesson == null) lessonViewModel.close() else lessonViewModel.open(openLesson.id)
  }
  val finishedLesson = lessonPlayer?.takeIf { it.finished }?.lessonId
  LaunchedEffect(finishedLesson) {
    finishedLesson?.let(viewModel::completeLesson)
  }

  val cycleTheme: () -> Unit = {
    val themes = BoardTheme.entries
    val next = themes[(themes.indexOf(state.boardTheme) + 1) % themes.size]
    viewModel.setBoardTheme(next)
  }

  // Dedicated Full-Canvas Local PvP takes over 100% of the Pixel 11 Pro Fold inner screen!
  if (state.activeTab == AppTab.LOCAL_PVP) {
    LocalPvpScreen(
      state = state,
      onSquareTap = viewModel::onSquareTapped,
      onDragMove = viewModel::onDragMove,
      onPromotionSelect = viewModel::confirmPromotion,
      onPromotionCancel = viewModel::cancelPromotion,
      onUndo = viewModel::undoMove,
      onToggleFaceToFace = viewModel::togglePvpFaceToFace,
      onCycleTheme = cycleTheme,
      onRestart = viewModel::startLocalPvp,
      onExitPvp = { viewModel.selectTab(AppTab.LEARN) },
    )
    return
  }

  // An open lesson has the whole screen: no rail and no bottom bar.
  if (openLesson != null) {
    val chapters = BeginnerCurriculum.CHAPTERS
    val next = chapters.getOrNull(chapters.indexOfFirst { it.id == openLesson.id } + 1)
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(LessonColors.page)
        .safeDrawingPadding(),
    ) {
      LessonPlayerScreen(
        lesson = openLesson,
        player = lessonPlayer,
        theme = state.boardTheme,
        foldable = foldable,
        actions = LessonActions(
          onClose = viewModel::closeLessonDetail,
          onGoTo = lessonViewModel::goTo,
          onStartAgain = lessonViewModel::startAgain,
          onDrill = lessonViewModel::drill,
          onResetDrill = lessonViewModel::resetDrill,
          onTap = lessonViewModel::tap,
          onPlayCoached = { viewModel.startGuidedChapter(openLesson, true) },
          onNextLesson = next?.let { { viewModel.openLessonDetail(it) } },
        ),
      )
    }
    return
  }

  val content: @Composable (Modifier) -> Unit = { mod ->
    Box(modifier = mod.background(Color(0xFF0B0E14))) {
      when (state.activeTab) {
        AppTab.LEARN -> LearnScreen(
          list = lessonList,
          completedIds = state.completedChapterIds,
          boardTheme = state.boardTheme,
          foldable = foldable,
          gridState = lessonListScroll,
          onOpenLesson = viewModel::openLessonDetail,
          onPlayCoached = { viewModel.startGuidedChapter(it, true) },
        )

        AppTab.FREE_PLAY_SETUP -> FreePlaySetupScreen(
          state = state,
          foldable = foldable,
          onSelectLevel = viewModel::selectDifficultyLevel,
          onSelectTheme = viewModel::setBoardTheme,
          onStartFreePlay = viewModel::startFreePlay,
        )

        AppTab.PLAY, AppTab.LOCAL_PVP -> PlayCoachScreen(
          state = state,
          foldable = foldable,
          onSquareTap = viewModel::onSquareTapped,
          onDragMove = viewModel::onDragMove,
          onPromotionSelect = viewModel::confirmPromotion,
          onPromotionCancel = viewModel::cancelPromotion,
          onUndo = viewModel::undoMove,
          onHint = viewModel::requestHint,
          onSeeWhy = viewModel::playSeeWhyAnimation,
          onToggleCca = viewModel::toggleCcaRadar,
          onToggleSpotlight = viewModel::toggleSpotlightDim,
          onFlipBoard = viewModel::toggleBoardFlip,
          onCycleTheme = cycleTheme,
          onIntensityChange = viewModel::setCoachingIntensity,
          onRestart = {
            if (state.playMode == PlayMode.GUIDED_LESSON && state.activeChapter != null) {
              viewModel.startGuidedChapter(state.activeChapter!!, useDrillPosition = false)
            } else {
              viewModel.startFreePlay(state.selectedLevel, state.playerColor, state.coachEnabled)
            }
          },
        )
      }
    }
  }

  // Adaptive Navigation: Sleek 64dp NavigationRail on Pixel 11 Pro Fold Unfolded 8.0" (leaves max canvas for board!), BottomBar on 6.5" Cover!
  if (foldable.isUnfoldedScreen) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF0B0E14))
        .safeDrawingPadding(),
    ) {
      NavigationRail(
        containerColor = Color(0xFF0E131D),
        contentColor = Color.White,
        modifier = Modifier
          .width(64.dp)
          .fillMaxHeight(),
      ) {
        Spacer(Modifier.height(10.dp))
        Image(
          painter = painterResource(id = R.drawable.ic_launcher_foreground_art),
          contentDescription = "Lumina Chess",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF34D399).copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
        )
        Spacer(Modifier.height(12.dp))
        NAV_DESTINATIONS.forEach { dest ->
          val selected = state.activeTab == dest.tab
          NavigationRailItem(
            selected = selected,
            onClick = { viewModel.selectTab(dest.tab) },
            icon = { Icon(dest.icon, contentDescription = dest.label) },
            label = { Text(dest.label, fontSize = 10.sp) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = Color(0xFF042214),
              selectedTextColor = Color(0xFF34D399),
              indicatorColor = Color(0xFF34D399),
              unselectedIconColor = Color(0xFF9CA3AF),
              unselectedTextColor = Color(0xFF9CA3AF),
            ),
          )
        }
      }
      content(Modifier.weight(1f).fillMaxHeight())
    }
  } else {
    Scaffold(
      containerColor = Color(0xFF0B0E14),
      bottomBar = {
        NavigationBar(containerColor = Color(0xFF0E131D)) {
          NAV_DESTINATIONS.forEach { dest ->
            val selected = state.activeTab == dest.tab
            NavigationBarItem(
              selected = selected,
              onClick = { viewModel.selectTab(dest.tab) },
              icon = { Icon(dest.icon, contentDescription = dest.label) },
              label = { Text(dest.label, fontSize = 11.sp) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF042214),
                selectedTextColor = Color(0xFF34D399),
                indicatorColor = Color(0xFF34D399),
                unselectedIconColor = Color(0xFF9CA3AF),
                unselectedTextColor = Color(0xFF9CA3AF),
              ),
            )
          }
        }
      },
    ) { innerPadding ->
      content(Modifier.fillMaxSize().padding(innerPadding))
    }
  }
}
