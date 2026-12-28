package com.luminachess.coach.viewmodel

import android.content.SharedPreferences
import com.luminachess.coach.coach.ProgressStore

/** [ProgressStore] in the app's preferences. */
internal class PrefsProgressStore(private val prefs: SharedPreferences) : ProgressStore {
  override fun getInt(key: String): Int? = if (prefs.contains(key)) prefs.getInt(key, 0) else null
  override fun putInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()
  override fun getString(key: String): String? = prefs.getString(key, null)
  override fun putString(key: String, value: String) = prefs.edit().putString(key, value).apply()
  override fun remove(key: String) = prefs.edit().remove(key).apply()

  override fun removeAndAdd(removeKey: String, setKey: String, value: String) {
    // The set that comes back must not be changed, so the new one is a copy.
    val set = prefs.getStringSet(setKey, null).orEmpty() + value
    prefs.edit().remove(removeKey).putStringSet(setKey, set).apply()
  }
}
