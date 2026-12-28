package com.luminachess.coach.ui.foldable

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.collectLatest

enum class DevicePosture {
  COMPACT_COVER,       // Folded 6.5" cover screen (< 600dp wide)
  UNFOLDED_FLAT,       // Unfolded 8.0" inner display (>= 600dp wide, flat)
  TABLETOP_HALF_OPEN,  // Pixel Fold half-opened horizontally (~95-120 deg)
  BOOK_HALF_OPEN,      // Pixel Fold half-opened vertically
}

/** Where the fold is, in window pixels. */
data class HingeBounds(val left: Int, val top: Int, val right: Int, val bottom: Int)

data class FoldableUiInfo(
  val posture: DevicePosture,
  val isUnfoldedScreen: Boolean,
  val screenWidthDp: Int,
  val screenHeightDp: Int,
  /** The fold as reported by the window, or null on a screen without one. */
  val hinge: HingeBounds? = null,
)

@Composable
fun rememberFoldableUiInfo(): FoldableUiInfo {
  val context = LocalContext.current
  val config = LocalConfiguration.current
  val widthDp = config.screenWidthDp
  val heightDp = config.screenHeightDp

  var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }

  LaunchedEffect(context) {
    val activity = context as? Activity ?: return@LaunchedEffect
    WindowInfoTracker.getOrCreate(activity)
      .windowLayoutInfo(activity)
      .collectLatest { layoutInfo ->
        foldingFeature = layoutInfo.displayFeatures
          .filterIsInstance<FoldingFeature>()
          .firstOrNull()
      }
  }

  val isWide = widthDp >= 600
  val ff = foldingFeature
  val posture = when {
    ff != null && ff.state == FoldingFeature.State.HALF_OPENED &&
      ff.orientation == FoldingFeature.Orientation.HORIZONTAL -> DevicePosture.TABLETOP_HALF_OPEN
    ff != null && ff.state == FoldingFeature.State.HALF_OPENED &&
      ff.orientation == FoldingFeature.Orientation.VERTICAL -> DevicePosture.BOOK_HALF_OPEN
    isWide -> DevicePosture.UNFOLDED_FLAT
    else -> DevicePosture.COMPACT_COVER
  }

  return FoldableUiInfo(
    posture = posture,
    isUnfoldedScreen = isWide || posture == DevicePosture.TABLETOP_HALF_OPEN || posture == DevicePosture.BOOK_HALF_OPEN,
    screenWidthDp = widthDp,
    screenHeightDp = heightDp,
    hinge = ff?.bounds?.let { HingeBounds(it.left, it.top, it.right, it.bottom) },
  )
}
