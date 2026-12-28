package com.luminachess.coach.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.DrillSession
import com.luminachess.coach.coach.DrillStep
import com.luminachess.coach.coach.LessonChecks
import com.luminachess.coach.coach.LessonDeck
import com.luminachess.coach.coach.LessonLoad
import com.luminachess.coach.coach.LessonLoader
import com.luminachess.coach.coach.LessonProgress
import com.luminachess.coach.coach.ProgressStore
import com.luminachess.coach.coach.TapSession
import com.luminachess.coach.coach.TapStep
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the lesson list needs: the decks read so far and where the learner is. */
data class LessonListState(
  val loads: Map<String, LessonLoad> = emptyMap(),
  val savedSteps: Map<String, Int> = emptyMap(),
  val lastLessonId: String? = null,
)

/** The open lesson. Held here so that posture changes and rotation keep the step and the boards. */
data class LessonPlayerState(
  val lessonId: String,
  /** Null while the file is being read. */
  val load: LessonLoad? = null,
  val step: Int = 0,
  /** The furthest step seen in this visit. */
  val maxStep: Int = 0,
  /** The step this visit opened on, when that was part way through. */
  val resumedAt: Int? = null,
  /** True once the last step has been reached. */
  val finished: Boolean = false,
  val drills: Map<Int, DrillSession> = emptyMap(),
  val taps: Map<Int, TapSession> = emptyMap(),
) {
  val deck: LessonDeck? get() = (load as? LessonLoad.Ready)?.deck
}

private class PrefsProgressStore(private val prefs: SharedPreferences) : ProgressStore {
  override fun getInt(key: String): Int? = if (prefs.contains(key)) prefs.getInt(key, 0) else null
  override fun putInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()
  override fun getString(key: String): String? = prefs.getString(key, null)
  override fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()
  override fun remove(key: String) = prefs.edit().remove(key).apply()
}

class LessonViewModel(application: Application) : AndroidViewModel(application) {
  private val loader = LessonLoader { path -> application.assets.open(path) }
  private val progress = LessonProgress(
    PrefsProgressStore(application.getSharedPreferences("lumina_chess_prefs", Context.MODE_PRIVATE)),
  )

  private val _list = MutableStateFlow(LessonListState())
  val list: StateFlow<LessonListState> = _list.asStateFlow()

  private val _player = MutableStateFlow<LessonPlayerState?>(null)
  val player: StateFlow<LessonPlayerState?> = _player.asStateFlow()

  private var openJob: Job? = null

  init {
    refreshProgress()
    viewModelScope.launch {
      val loads = BeginnerCurriculum.CHAPTERS.associate { it.id to loader.load(it.id) }
      _list.update { it.copy(loads = loads) }
    }
  }

  /** Opens a lesson where the learner left it. Does nothing if it is already open. */
  fun open(lessonId: String) {
    if (_player.value?.lessonId == lessonId) return
    openJob?.cancel()
    progress.markOpened(lessonId)
    refreshProgress()
    _player.value = LessonPlayerState(lessonId)
    openJob = viewModelScope.launch {
      val load = loader.load(lessonId)
      var state = LessonPlayerState(lessonId, load = load)
      val deck = state.deck
      if (deck != null) {
        val step = progress.resumeStep(lessonId, deck.steps.size)
        val finished = progress.onStepShown(lessonId, step, deck.steps.size)
        state = state.copy(step = step, maxStep = step, resumedAt = step.takeIf { it > 0 }, finished = finished)
      }
      _player.value = state
      refreshProgress()
    }
  }

  fun close() {
    openJob?.cancel()
    _player.value = null
  }

  fun goTo(step: Int) {
    val state = _player.value ?: return
    val count = state.deck?.steps?.size ?: return
    val target = step.coerceIn(0, count - 1)
    val finished = progress.onStepShown(state.lessonId, target, count, alreadyFinished = state.finished)
    _player.value = state.copy(
      step = target,
      maxStep = maxOf(state.maxStep, target),
      finished = state.finished || finished,
    )
    refreshProgress()
  }

  fun next() {
    _player.value?.let { goTo(it.step + 1) }
  }

  fun back() {
    _player.value?.let { goTo(it.step - 1) }
  }

  fun startAgain() {
    val state = _player.value ?: return
    progress.restart(state.lessonId)
    _player.value = LessonPlayerState(state.lessonId, load = state.load)
    refreshProgress()
  }

  /** Applies a learner action to the drill on [step]. */
  fun drill(step: Int, action: (DrillSession) -> DrillSession) {
    _player.update { state ->
      val drill = (state?.deck?.steps?.getOrNull(step) as? DrillStep)?.drill ?: return@update state
      state.copy(drills = state.drills + (step to action(state.drills[step] ?: DrillSession.start(drill))))
    }
  }

  /** Forgets the drill on [step] so that it can be played again. */
  fun resetDrill(step: Int) {
    _player.update { it?.copy(drills = it.drills - step) }
  }

  fun tap(step: Int, square: Int) {
    _player.update { state ->
      val tap = state?.deck?.steps?.getOrNull(step) as? TapStep ?: return@update state
      val session = state.taps[step] ?: startTap(tap) ?: return@update state
      state.copy(taps = state.taps + (step to session.tap(square)))
    }
  }

  private fun startTap(step: TapStep): TapSession? =
    LessonChecks.parseFen(step.fen)?.let { TapSession.start(it, step.answer, step.need) }

  private fun refreshProgress() {
    _list.update { state ->
      state.copy(
        savedSteps = BeginnerCurriculum.CHAPTERS
          .mapNotNull { lesson -> progress.savedStep(lesson.id)?.let { lesson.id to it } }
          .toMap(),
        lastLessonId = progress.lastLessonId,
      )
    }
  }
}
