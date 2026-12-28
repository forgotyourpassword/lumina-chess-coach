package com.luminachess.coach.ui.lesson

/** A rectangle in pixels, relative to the lesson screen. */
data class Frame(val left: Int, val top: Int, val width: Int, val height: Int) {
  val right: Int get() = left + width
  val bottom: Int get() = top + height
}

/** How the four parts of a lesson screen are placed. */
enum class LessonArrangement { COVER, STACKED, SIDE_BY_SIDE, TABLETOP, BOOK }

/** The fold of a half open device, relative to the lesson screen. */
data class Fold(val left: Int, val top: Int, val right: Int, val bottom: Int, val horizontal: Boolean)

data class LessonFrames(val topBar: Frame, val visual: Frame, val text: Frame, val buttons: Frame)

/** Sizes in pixels. The values that hold text already include the font scale. */
data class LessonMetrics(
  val wideFrom: Int,
  val topBar: Int,
  val margin: Int,
  val hingeGap: Int,
  /** Room for a clip's caption and controls under its board. */
  val caption: Int,
  val minText: Int,
  val bandText: Int,
  val buttonColumn: Int,
  val sidePanel: Int,
  /** How much larger the board must get before the text moves beside it. */
  val sideGain: Int,
)

/**
 * Places the top bar, the visual, the text and the buttons. The buttons keep their place at the bottom; the
 * visual takes what it can and the text scrolls in the rest.
 */
object LessonGeometry {

  fun arrangement(width: Int, height: Int, fold: Fold?, m: LessonMetrics): LessonArrangement {
    if (fold != null) {
      if (fold.horizontal && fold.top > m.topBar && fold.bottom < height) return LessonArrangement.TABLETOP
      if (!fold.horizontal && fold.left > 0 && fold.right < width) return LessonArrangement.BOOK
    }
    if (width < m.wideFrom) return LessonArrangement.COVER
    val stacked = minOf(width, height - m.topBar - bandHeight(height, 0, m) - m.caption)
    val side = minOf(width - m.sidePanel, height - m.topBar - m.caption)
    return if (side > stacked + m.sideGain) LessonArrangement.SIDE_BY_SIDE else LessonArrangement.STACKED
  }

  /** The width to measure the buttons with. */
  fun buttonsWidth(arrangement: LessonArrangement, width: Int, fold: Fold?, m: LessonMetrics): Int = when (arrangement) {
    LessonArrangement.COVER -> width - 2 * m.margin
    LessonArrangement.STACKED -> m.buttonColumn
    LessonArrangement.SIDE_BY_SIDE -> m.sidePanel - m.margin
    LessonArrangement.TABLETOP -> if (width < m.wideFrom) width - 2 * m.margin else m.buttonColumn
    LessonArrangement.BOOK -> width - (fold?.right ?: (width / 2)) - m.hingeGap - m.margin
  }.coerceAtLeast(0)

  fun frames(
    arrangement: LessonArrangement,
    width: Int,
    height: Int,
    fold: Fold?,
    buttonsHeight: Int,
    m: LessonMetrics,
  ): LessonFrames {
    val buttonsWidth = buttonsWidth(arrangement, width, fold, m)
    val buttonsTop = height - buttonsHeight - m.margin
    return when (arrangement) {
      LessonArrangement.COVER -> {
        val room = buttonsTop - m.topBar
        val visualHeight = minOf(width + m.caption, room - m.minText).coerceAtLeast(0)
        val textTop = m.topBar + visualHeight
        LessonFrames(
          topBar = Frame(0, 0, width, m.topBar),
          visual = Frame(0, m.topBar, width, visualHeight),
          text = frame(m.margin, textTop, width - 2 * m.margin, buttonsTop - textTop),
          buttons = Frame(m.margin, buttonsTop, buttonsWidth, buttonsHeight),
        )
      }
      LessonArrangement.STACKED -> {
        val band = bandHeight(height, buttonsHeight, m)
        val visualHeight = minOf(width + m.caption, height - m.topBar - band).coerceAtLeast(0)
        val textTop = m.topBar + visualHeight
        LessonFrames(
          topBar = Frame(0, 0, width, m.topBar),
          visual = Frame(0, m.topBar, width, visualHeight),
          text = frame(m.margin, textTop, width - buttonsWidth - 3 * m.margin, height - textTop),
          buttons = Frame(width - buttonsWidth - m.margin, buttonsTop, buttonsWidth, buttonsHeight),
        )
      }
      LessonArrangement.SIDE_BY_SIDE -> {
        val panelLeft = width - m.sidePanel
        LessonFrames(
          topBar = Frame(0, 0, width, m.topBar),
          visual = frame(0, m.topBar, panelLeft, height - m.topBar),
          text = frame(panelLeft, m.topBar, buttonsWidth, buttonsTop - m.topBar),
          buttons = Frame(panelLeft, buttonsTop, buttonsWidth, buttonsHeight),
        )
      }
      LessonArrangement.TABLETOP -> {
        val above = fold!!.top - m.hingeGap
        val below = fold.bottom + m.hingeGap
        val wide = width >= m.wideFrom
        val textWidth = if (wide) width - buttonsWidth - 3 * m.margin else width - 2 * m.margin
        val textBottom = if (wide) height else buttonsTop
        LessonFrames(
          topBar = Frame(0, 0, width, m.topBar),
          visual = frame(0, m.topBar, width, above - m.topBar),
          text = frame(m.margin, below, textWidth, textBottom - below),
          buttons = Frame(width - buttonsWidth - m.margin, maxOf(buttonsTop, below), buttonsWidth, buttonsHeight),
        )
      }
      LessonArrangement.BOOK -> {
        val leftPage = fold!!.left - m.hingeGap
        val rightStart = fold.right + m.hingeGap
        LessonFrames(
          topBar = frame(0, 0, leftPage, m.topBar),
          visual = frame(0, m.topBar, leftPage, height - m.topBar),
          text = frame(rightStart, m.topBar, buttonsWidth, buttonsTop - m.topBar),
          buttons = Frame(rightStart, buttonsTop, buttonsWidth, buttonsHeight),
        )
      }
    }
  }

  private fun bandHeight(height: Int, buttonsHeight: Int, m: LessonMetrics): Int =
    maxOf(buttonsHeight + m.margin, minOf(m.bandText, height * 2 / 5))

  private fun frame(left: Int, top: Int, width: Int, height: Int): Frame =
    Frame(left, top, width.coerceAtLeast(0), height.coerceAtLeast(0))
}
