package com.luminachess.coach.ui.lesson

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private fun animationsOff(resolver: ContentResolver): Boolean =
  runCatching { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    .getOrDefault(false)

/** True when the system's animator scale is 0. Updates if the setting changes. */
@Composable
fun rememberReducedMotion(): Boolean {
  val resolver = LocalContext.current.contentResolver
  var reduced by remember(resolver) { mutableStateOf(animationsOff(resolver)) }

  DisposableEffect(resolver) {
    val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
      override fun onChange(selfChange: Boolean) {
        reduced = animationsOff(resolver)
      }
    }
    // Previews have a content resolver that cannot register observers.
    val registered = runCatching {
      resolver.registerContentObserver(
        Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
        false,
        observer,
      )
      reduced = animationsOff(resolver)
    }.isSuccess
    onDispose { if (registered) resolver.unregisterContentObserver(observer) }
  }
  return reduced
}
