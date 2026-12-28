package com.luminachess.coach.lesson

import com.luminachess.coach.coach.LessonLoad
import com.luminachess.coach.coach.LessonProgress
import com.luminachess.coach.coach.ProgressStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class MapStore : ProgressStore {
  val values = HashMap<String, Any>()
  override fun getInt(key: String): Int? = values[key] as Int?
  override fun putInt(key: String, value: Int) { values[key] = value }
  override fun getString(key: String): String? = values[key] as String?
  override fun putString(key: String, value: String) { values[key] = value }
  override fun remove(key: String) { values.remove(key) }
  /** How many times a lesson was recorded in one write. */
  var combined = 0
  override fun removeAndAdd(removeKey: String, setKey: String, value: String) {
    combined++
    values.remove(removeKey)
    @Suppress("UNCHECKED_CAST")
    values[setKey] = (values[setKey] as Set<String>?).orEmpty() + value
  }
}

class LessonProgressTest {
  private val store = MapStore()
  private val progress = LessonProgress(store)

  @Test
  fun aLessonResumesWhereItWasLeft() {
    assertEquals(0, progress.resumeStep("a", 10))
    assertFalse(progress.onStepShown("a", 4, 10))
    assertEquals(4, store.values["lesson_step_a"])
    assertEquals(4, progress.resumeStep("a", 10))
  }

  @Test
  fun reachingTheLastStepFinishesAndClears() {
    progress.onStepShown("a", 4, 10)
    assertTrue(progress.onStepShown("a", 9, 10))
    assertNull(progress.savedStep("a"))
    // Looking back afterwards does not bring a position back.
    assertFalse(progress.onStepShown("a", 5, 10, alreadyFinished = true))
    assertNull(progress.savedStep("a"))
  }

  @Test
  fun openingNeverFinishesEvenIfTheDeckGotShorter() {
    progress.onStepShown("a", 9, 12)
    assertEquals(6, progress.resumeStep("a", 8))
    assertEquals(0, progress.resumeStep("a", 1))
  }

  @Test
  fun startingAgainForgetsThePosition() {
    progress.onStepShown("a", 3, 10)
    progress.restart("a")
    assertEquals(0, progress.resumeStep("a", 10))
  }

  @Test
  fun finishingRecordsTheLessonInTheSameWriteThatClearsThePosition() {
    store.values["completed_chapters"] = setOf("z", "from_an_older_version")
    progress.markOpened("a")
    progress.onStepShown("a", 4, 10)
    assertEquals(0, store.combined)
    assertEquals(setOf("z", "from_an_older_version"), store.values["completed_chapters"])
    progress.onStepShown("a", 9, 10)
    assertEquals(1, store.combined)
    assertNull(progress.savedStep("a"))
    assertEquals(setOf("z", "from_an_older_version", "a"), store.values["completed_chapters"])
  }

  @Test
  fun theContinueCardIsOfferedBeforeAnyDeckIsRead() {
    val ids = listOf("a", "b", "c")
    assertEquals(ids, LessonProgress.offered(ids, emptyMap()))
    val loads = mapOf("a" to LessonLoad.Missing, "b" to LessonLoad.Broken("x"))
    assertEquals(listOf("c"), LessonProgress.offered(ids, loads))
  }

  @Test
  fun theContinueCardPicksTheRightLesson() {
    val ids = listOf("a", "b", "c")
    fun pick(last: String?, saved: Map<String, Int>, done: Set<String>) =
      LessonProgress.continueLesson(ids, last, saved, done)

    assertEquals("a", pick(null, emptyMap(), emptySet()))
    assertEquals("b", pick("b", emptyMap(), emptySet()))
    assertEquals("c", pick("a", mapOf("c" to 2), setOf("a")))
    assertEquals("a", pick("a", mapOf("a" to 2), setOf("a")))
    assertEquals("b", pick("a", emptyMap(), setOf("a")))
    assertNull(pick("c", emptyMap(), setOf("a", "b", "c")))
    assertEquals("a", pick("missing", emptyMap(), emptySet()))
  }
}
