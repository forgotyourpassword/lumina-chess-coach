package com.luminachess.coach.ui.lesson

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.luminachess.coach.coach.ArtStep
import com.luminachess.coach.coach.ClipStep
import com.luminachess.coach.coach.CompareStep
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.DrillSession
import com.luminachess.coach.coach.DrillStep
import com.luminachess.coach.coach.LessonChecks
import com.luminachess.coach.coach.LessonDeck
import com.luminachess.coach.coach.LessonStep
import com.luminachess.coach.coach.RecapStep
import com.luminachess.coach.coach.ScaleStep
import com.luminachess.coach.coach.TapSession
import com.luminachess.coach.coach.TapStep
import com.luminachess.coach.ui.foldable.DevicePosture
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LessonColors
import com.luminachess.coach.viewmodel.LessonPlayerState

/** What the lesson screen can ask for. */
class LessonActions(
  val onClose: () -> Unit,
  val onGoTo: (Int) -> Unit,
  val onStartAgain: () -> Unit,
  val onDrill: (Int, (DrillSession) -> DrillSession) -> Unit,
  val onResetDrill: (Int) -> Unit,
  val onTap: (Int, Int) -> Unit,
  val onPlayCoached: () -> Unit,
  /** Null after the last lesson. */
  val onNextLesson: (() -> Unit)?,
)

/**
 * Plays one lesson as a deck of steps. System back goes to the previous step, then out of the lesson.
 * Swiping moves between steps, except on boards that can be touched.
 */
@Composable
fun LessonPlayerScreen(
  lesson: CurriculumLesson,
  player: LessonPlayerState?,
  theme: BoardTheme,
  foldable: FoldableUiInfo,
  actions: LessonActions,
  modifier: Modifier = Modifier,
) {
  // For a moment after switching lessons the state still belongs to the previous one.
  val state = player?.takeIf { it.lessonId == lesson.id }
  val deck = state?.deck

  BackHandler {
    if (deck != null && state.step > 0) actions.onGoTo(state.step - 1) else actions.onClose()
  }

  Box(modifier.fillMaxSize().background(LessonColors.page)) {
    if (deck == null || deck.steps.isEmpty()) {
      LessonUnavailable(lesson, state?.load, actions)
    } else {
      DeckView(lesson, deck, state, theme, foldable, actions)
    }
  }
}

@Composable
private fun DeckView(
  lesson: CurriculumLesson,
  deck: LessonDeck,
  state: LessonPlayerState,
  theme: BoardTheme,
  foldable: FoldableUiInfo,
  actions: LessonActions,
) {
  val index = state.step.coerceIn(0, deck.steps.lastIndex)
  val step = deck.steps[index]
  val isLast = index == deck.steps.lastIndex

  val freshDrill = remember(step) { (step as? DrillStep)?.let { DrillSession.start(it.drill) } }
  val drill = state.drills[index] ?: freshDrill
  val tapBoard = remember(step) { (step as? TapStep)?.let { LessonChecks.parseFen(it.fen) } }
  val freshTap = remember(step) {
    if (step is TapStep && tapBoard != null) TapSession.start(tapBoard, step.answer, step.need) else null
  }
  val tap = state.taps[index] ?: freshTap

  val touchable = step is TapStep || step is DrillStep
  val solved = when (step) {
    is TapStep -> tap?.solved == true
    is DrillStep -> drill?.solved == true
    else -> true
  }
  val act: ((DrillSession) -> DrillSession) -> Unit = { action -> actions.onDrill(index, action) }

  // Where the screen sits in the window, to find the hinge on it.
  var origin by remember { mutableStateOf(IntOffset.Zero) }
  val metrics = rememberLessonMetrics()
  BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInWindow().round() }) {
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    val fold = foldOnScreen(foldable, origin)
    val arrangement = LessonGeometry.arrangement(width, height, fold, metrics)
    val tabletop = arrangement == LessonArrangement.TABLETOP
    val visualWidth = with(LocalDensity.current) {
      LessonGeometry.visualWidth(arrangement, width, fold, metrics, height).toDp()
    }
    // The boards and their panel are placed apart, so their clips are held here.
    val clips = key(lesson.id, index) { rememberStepClips(step, visualWidth >= COMPARE_SIDE_BY_SIDE_WIDTH) }

    LessonLayout(
      arrangement = arrangement,
      fold = fold,
      metrics = metrics,
      modifier = Modifier
        .fillMaxSize()
        .then(if (touchable) Modifier else swipeBetweenSteps(index, deck.steps.lastIndex, actions.onGoTo)),
      topBar = {
        LessonTopBar(
          step = index,
          count = deck.steps.size,
          maxStep = state.maxStep,
          onLeave = actions.onClose,
          onSelectStep = actions.onGoTo,
          onStartAgain = actions.onStartAgain,
        )
      },
      visual = {
        key(lesson.id, index) {
          when (step) {
            is ArtStep -> ArtVisual(step)
            is ClipStep -> BoardSquare(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
              ClipBoard(clips.states.single(), theme, it)
            }
            is CompareStep -> CompareVisual(step, theme, clips, tabletop)
            is ScaleStep -> ScaleVisual(step)
            is TapStep -> if (tapBoard != null && tap != null) {
              TapVisual(step, tapBoard, tap, theme) { square -> actions.onTap(index, square) }
            }
            is DrillStep -> if (drill != null) DrillVisual(drill, theme, act)
            is RecapStep -> RecapVisual(step, theme)
          }
        }
      },
      panel = {
        key(lesson.id, index) {
          when (step) {
            is ClipStep -> clips.states.single().let { clip ->
              ClipPanel(clip, listOf(clip.script), Modifier.padding(horizontal = 8.dp))
            }
            is CompareStep -> ComparePanel(step, clips, tabletop)
            else -> Unit
          }
        }
      },
      text = {
        key(lesson.id, index) {
          LessonTextPanel(title = step.title, resetKey = drill?.message to tap?.let { it.found to it.wrong }) {
            when {
              step is TapStep && tap != null -> TapBody(step, tap)
              step is DrillStep && drill != null -> DrillBody(step.text, drill)
              else -> {
                if (isLast && state.finished) {
                  FeedbackNote("Lesson ${lesson.chapterNumber} done.", LessonColors.accentSoft, LessonColors.accent)
                }
                BodyText(step.text)
              }
            }
            if (state.resumedAt == index) {
              QuietButton("Picked up where you left off. Start again", actions.onStartAgain)
            }
          }
        }
      },
      buttons = {
        StepButtons(step, index, isLast, solved, drill, actions)
      },
    )
  }
}

/** The hinge in the lesson screen's own pixels, while the device is half open. */
private fun foldOnScreen(foldable: FoldableUiInfo, origin: IntOffset): Fold? {
  val halfOpen = foldable.posture == DevicePosture.TABLETOP_HALF_OPEN ||
    foldable.posture == DevicePosture.BOOK_HALF_OPEN
  val hinge = foldable.hinge?.takeIf { halfOpen } ?: return null
  return Fold(
    left = hinge.left - origin.x,
    top = hinge.top - origin.y,
    right = hinge.right - origin.x,
    bottom = hinge.bottom - origin.y,
    horizontal = foldable.posture == DevicePosture.TABLETOP_HALF_OPEN,
  )
}

@Composable
private fun StepButtons(
  step: LessonStep,
  index: Int,
  isLast: Boolean,
  solved: Boolean,
  drill: DrillSession?,
  actions: LessonActions,
) {
  val onBack = { actions.onGoTo(index - 1) }
  val nextLesson = actions.onNextLesson
  if (isLast) {
    LessonButtons(
      backEnabled = index > 0,
      onBack = onBack,
      nextLabel = if (nextLesson != null) "Next lesson" else "All lessons",
      nextEmphasised = true,
      onNext = nextLesson ?: actions.onClose,
      extra = {
        SecondaryButton("Play against Maia", actions.onPlayCoached, Modifier.weight(1f))
        if (nextLesson != null) SecondaryButton("All lessons", actions.onClose, Modifier.weight(1f))
      },
    )
  } else {
    LessonButtons(
      backEnabled = index > 0,
      onBack = onBack,
      nextLabel = "Next",
      nextEmphasised = solved,
      onNext = { actions.onGoTo(index + 1) },
      extra = if (step is DrillStep && drill != null) {
        {
          DrillHelpButtons(
            session = drill,
            onAction = { action -> actions.onDrill(index, action) },
            onReset = { actions.onResetDrill(index) },
          )
        }
      } else {
        null
      },
    )
  }
}

/** Swipe left for the next step, right for the one before. */
@Composable
private fun swipeBetweenSteps(index: Int, lastIndex: Int, onGoTo: (Int) -> Unit): Modifier {
  val goTo by rememberUpdatedState(onGoTo)
  return Modifier.pointerInput(index, lastIndex) {
    val threshold = 56.dp.toPx()
    var total = 0f
    detectHorizontalDragGestures(
      onDragStart = { total = 0f },
      onDragEnd = {
        if (total <= -threshold && index < lastIndex) goTo(index + 1)
        if (total >= threshold && index > 0) goTo(index - 1)
      },
    ) { change, amount ->
      total += amount
      change.consume()
    }
  }
}
