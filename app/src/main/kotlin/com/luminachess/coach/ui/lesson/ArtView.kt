package com.luminachess.coach.ui.lesson

import android.content.Context
import android.content.res.Resources
import android.graphics.Matrix
import android.graphics.ImageDecoder
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Widest a picture is decoded to; the art is 1344 pixels wide. */
private const val MAX_DECODE_WIDTH = 1344

/** The art has its subject right of centre and a dark left third, so a crop leans to the right. */
private const val ART_FOCUS_X = 0.75f

/**
 * A lesson picture, still or animated WebP, cropped to fill [modifier]. An animation runs only while it is on
 * screen, the app is in front, [playing] is true and the system's animations are on.
 */
@Composable
fun ArtView(
  name: String,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  playing: Boolean = true,
  focusY: Float = 0.5f,
) {
  val resources = LocalContext.current.resources
  val resId = LessonArt.drawableFor(name)
  val drawable by produceState<Drawable?>(initialValue = null, resId) {
    value = withContext(Dispatchers.IO) { decode(resources, resId) }
  }
  val reducedMotion = rememberReducedMotion()
  val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
  val animate = playing && !reducedMotion && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

  AndroidView(
    modifier = modifier.clipToBounds(),
    factory = { context -> FocusCropImageView(context) },
    update = { view ->
      if (view.drawable !== drawable || view.focusY != focusY) {
        view.setImageDrawable(drawable)
        view.focusY = focusY
        view.crop()
      }
      view.contentDescription = contentDescription
      view.importantForAccessibility = if (contentDescription.isNullOrBlank()) {
        View.IMPORTANT_FOR_ACCESSIBILITY_NO
      } else {
        View.IMPORTANT_FOR_ACCESSIBILITY_YES
      }
      (drawable as? Animatable)?.let { if (animate) it.start() else it.stop() }
    },
    onRelease = { view ->
      (view.drawable as? Animatable)?.stop()
      view.setImageDrawable(null)
    },
  )
}

/**
 * Fills the view like centre crop, but leans toward [ART_FOCUS_X] across and [focusY] down (0 keeps the top of
 * the picture, 1 the bottom).
 */
private class FocusCropImageView(context: Context) : ImageView(context) {
  var focusY = 0.5f

  init {
    scaleType = ScaleType.MATRIX
  }

  override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
    super.onSizeChanged(w, h, oldw, oldh)
    crop()
  }

  fun crop() {
    val picture = drawable ?: return
    val pictureWidth = picture.intrinsicWidth
    val pictureHeight = picture.intrinsicHeight
    if (width == 0 || height == 0 || pictureWidth <= 0 || pictureHeight <= 0) return
    val scale = maxOf(width / pictureWidth.toFloat(), height / pictureHeight.toFloat())
    imageMatrix = Matrix().apply {
      setScale(scale, scale)
      postTranslate((width - pictureWidth * scale) * ART_FOCUS_X, (height - pictureHeight * scale) * focusY)
    }
  }
}

private fun decode(resources: Resources, resId: Int): Drawable? = try {
  ImageDecoder.decodeDrawable(ImageDecoder.createSource(resources, resId)) { decoder, info, _ ->
    val sample = info.size.width / MAX_DECODE_WIDTH
    if (sample > 1) decoder.setTargetSampleSize(sample)
  }
} catch (e: Exception) {
  // A picture that cannot be decoded leaves its space empty; the lesson still works.
  null
}
