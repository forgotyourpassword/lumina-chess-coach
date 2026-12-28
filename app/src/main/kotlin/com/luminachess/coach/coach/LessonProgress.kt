package com.luminachess.coach.coach

/** Where step positions are remembered. The app backs it with SharedPreferences, tests with a map. */
interface ProgressStore {
  fun getInt(key: String): Int?
  fun putInt(key: String, value: Int)
  fun getString(key: String): String?
  fun putString(key: String, value: String)
  fun remove(key: String)
}

/**
 * Where the learner is in each lesson, in the pref `lesson_step_<id>` (the step index, from 0).
 * Finished lessons are a separate set (`completed_chapters`) that this class never touches.
 */
class LessonProgress(private val store: ProgressStore) {

  fun savedStep(id: String): Int? = store.getInt(stepKey(id))

  /**
   * The step to open the lesson on. A saved position past the end (the deck got shorter) is pulled back to the
   * step before the last, so that opening a lesson never finishes it.
   */
  fun resumeStep(id: String, stepCount: Int): Int =
    (savedStep(id) ?: 0).coerceIn(0, (stepCount - 2).coerceAtLeast(0))

  val lastLessonId: String? get() = store.getString(LAST_LESSON_KEY)

  fun markOpened(id: String) = store.putString(LAST_LESSON_KEY, id)

  /**
   * Remembers that [step] of [stepCount] is on screen. Reaching the last step finishes the lesson and clears the
   * saved position; returns true in that case. Step 0 is the same as no saved position.
   * After the lesson has been [alreadyFinished] in this visit, going back does not save a position again.
   */
  fun onStepShown(id: String, step: Int, stepCount: Int, alreadyFinished: Boolean = false): Boolean {
    val finished = stepCount > 0 && step >= stepCount - 1
    if (finished || alreadyFinished || step <= 0) store.remove(stepKey(id)) else store.putInt(stepKey(id), step)
    return finished
  }

  fun restart(id: String) = store.remove(stepKey(id))

  companion object {
    const val LAST_LESSON_KEY = "last_lesson"

    fun stepKey(id: String): String = "lesson_step_$id"

    /**
     * The lesson for the "Continue" card: the last one opened if it is part way or not finished, else the first one
     * that is part way, else the first unfinished one. Null when everything is finished and nothing is part way.
     */
    fun continueLesson(
      ids: List<String>,
      lastLessonId: String?,
      savedSteps: Map<String, Int>,
      completed: Set<String>,
    ): String? {
      if (lastLessonId in ids && (lastLessonId in savedSteps || lastLessonId !in completed)) return lastLessonId
      return ids.firstOrNull { it in savedSteps } ?: ids.firstOrNull { it !in completed }
    }
  }
}
