package com.luminachess.coach.lesson

import android.content.SharedPreferences
import com.luminachess.coach.coach.LessonProgress
import com.luminachess.coach.viewmodel.PrefsProgressStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Preferences in memory that count how often they are written. */
private class FakePreferences(initial: Map<String, Any>) : SharedPreferences {
  val values = HashMap(initial)
  var writes = 0

  override fun getAll(): Map<String, *> = values
  override fun getString(key: String, defValue: String?) = values[key] as String? ?: defValue
  @Suppress("UNCHECKED_CAST")
  override fun getStringSet(key: String, defValues: Set<String>?) = values[key] as Set<String>? ?: defValues
  override fun getInt(key: String, defValue: Int) = values[key] as Int? ?: defValue
  override fun getLong(key: String, defValue: Long) = values[key] as Long? ?: defValue
  override fun getFloat(key: String, defValue: Float) = values[key] as Float? ?: defValue
  override fun getBoolean(key: String, defValue: Boolean) = values[key] as Boolean? ?: defValue
  override fun contains(key: String) = key in values
  override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) = Unit
  override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) = Unit

  /** Changes are held until they are applied, all together, as the real editor does. */
  override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
    private val changes = ArrayList<() -> Unit>()
    private fun change(action: () -> Unit) = apply { changes.add(action) }
    override fun putString(key: String, value: String?) = change { values[key] = value!! }
    override fun putStringSet(key: String, value: Set<String>?) = change { values[key] = value!! }
    override fun putInt(key: String, value: Int) = change { values[key] = value }
    override fun putLong(key: String, value: Long) = change { values[key] = value }
    override fun putFloat(key: String, value: Float) = change { values[key] = value }
    override fun putBoolean(key: String, value: Boolean) = change { values[key] = value }
    override fun remove(key: String) = change { values.remove(key) }
    override fun clear() = change { values.clear() }
    override fun commit(): Boolean {
      apply()
      return true
    }
    override fun apply() {
      writes++
      changes.forEach { it() }
      changes.clear()
    }
  }
}

class PrefsProgressStoreTest {

  @Test
  fun finishingALessonIsOneWriteAndKeepsWhatWasCompleted() {
    val completed = setOf("gs_01_board", "some_old_id")
    val prefs = FakePreferences(mapOf("completed_chapters" to completed, "lesson_step_a" to 8, "board_theme" to "slate"))

    LessonProgress(PrefsProgressStore(prefs)).onStepShown("a", 9, 10)

    assertEquals(1, prefs.writes)
    assertFalse("lesson_step_a" in prefs.values)
    assertEquals(setOf("gs_01_board", "some_old_id", "a"), prefs.values["completed_chapters"])
    assertEquals("slate", prefs.values["board_theme"])
    // The set that was read is left as it was.
    assertEquals(setOf("gs_01_board", "some_old_id"), completed)
  }
}
