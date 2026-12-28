package com.luminachess.coach.ui.lesson

/** A rectangle in pixels, relative to the lesson screen. */
data class Frame(val left: Int, val top: Int, val width: Int, val height: Int) {
  val right: Int get() = left + width
  val bottom: Int get() = top + height
}

/** How the parts of a lesson screen are placed. */
enum class LessonArrangement { COVER, STACKED, SIDE_BY_SIDE, TABLETOP, BOOK }

/** The fold of a half open device, relative to the lesson screen. */
data class Fold(val left: Int, val top: Int, val right: Int, val bottom: Int, val horizontal: Boolean)

/**
 * The visual is the board or picture. The panel goes with a clip's board (chips, caption, controls) and is empty
 * on other steps.
 */
data class LessonFrames(val topBar: Frame, val visual: Frame, val panel: Frame, val text: Frame, val buttons: Frame)

/** The space a part may be measured in: exactly [width] wide, and between the two heights. */
data class Room(val width: Int, val minHeight: Int, val maxHeight: Int)

/** Sizes in pixels. The values that hold text already include the font scale. */
data class LessonMetrics(
  val wideFrom: Int,
  val topBar: Int,
  val margin: Int,
  val hingeGap: Int,
  /** An allowance under a clip's board, for choosing between the two inner screen arrangements. */
  val caption: Int,
  /** The panel scrolls before the board gets smaller than this. */
  val minBoard: Int,
  val minText: Int,
  val bandText: Int,
  val buttonColumn: Int,
  val sidePanel: Int,
  /** How much larger the board must get before the text moves beside it. */
  val sideGain: Int,
)

/**
 * Places the top bar, the visual, the clip panel, the text and the buttons. The buttons keep their place at the
 * bottom. The panel is measured first so that it keeps its height, then the board takes what it can, and the
 * text scrolls in the rest. In tabletop only the top bar and the visual are above the hinge.
 *
 * Measure in this order: the buttons at [buttonsWidth], the panel in [panelRoom], the visual in [visualRoom],
 * then place everything with [frames].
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

  /** The width of the visual and of the panel under it. */
  fun visualWidth(arrangement: LessonArrangement, width: Int, fold: Fold?, m: LessonMetrics): Int = when (arrangement) {
    LessonArrangement.COVER, LessonArrangement.STACKED, LessonArrangement.TABLETOP -> width
    LessonArrangement.SIDE_BY_SIDE -> width - m.sidePanel
    LessonArrangement.BOOK -> (fold?.left ?: (width / 2)) - m.hingeGap
  }.coerceAtLeast(0)

  fun panelRoom(
    arrangement: LessonArrangement,
    width: Int,
    height: Int,
    fold: Fold?,
    buttonsHeight: Int,
    m: LessonMetrics,
  ): Room {
    val buttonsTop = height - buttonsHeight - m.margin
    val most = when (arrangement) {
      LessonArrangement.COVER -> buttonsTop - m.topBar - m.minBoard - m.minText
      LessonArrangement.STACKED -> height - m.topBar - bandHeight(height, buttonsHeight, m) - m.minBoard
      LessonArrangement.SIDE_BY_SIDE, LessonArrangement.BOOK -> height - m.topBar - m.minBoard
      LessonArrangement.TABLETOP -> {
        val below = fold!!.bottom + m.hingeGap
        // With the text beside the buttons the panel only has to end above them; otherwise the text needs room too.
        if (width >= m.wideFrom) {
          minOf(buttonsTop - below, height - below - m.minText)
        } else {
          buttonsTop - below - m.minText
        }
      }
    }
    return Room(visualWidth(arrangement, width, fold, m), 0, most.coerceAtLeast(0))
  }

  fun visualRoom(
    arrangement: LessonArrangement,
    width: Int,
    height: Int,
    fold: Fold?,
    buttonsHeight: Int,
    panelHeight: Int,
    m: LessonMetrics,
  ): Room {
    val buttonsTop = height - buttonsHeight - m.margin
    var least = 0
    val most = when (arrangement) {
      LessonArrangement.COVER -> buttonsTop - m.topBar - panelHeight - m.minText
      LessonArrangement.STACKED -> height - m.topBar - bandHeight(height, buttonsHeight, m) - panelHeight
      LessonArrangement.SIDE_BY_SIDE, LessonArrangement.BOOK -> height - m.topBar - panelHeight
      LessonArrangement.TABLETOP -> {
        // The whole half above the hinge is the visual's.
        least = fold!!.top - m.hingeGap - m.topBar
        least
      }
    }.coerceAtLeast(0)
    return Room(visualWidth(arrangement, width, fold, m), least.coerceAtLeast(0), most)
  }

  fun frames(
    arrangement: LessonArrangement,
    width: Int,
    height: Int,
    fold: Fold?,
    buttonsHeight: Int,
    panelHeight: Int,
    visualHeight: Int,
    m: LessonMetrics,
  ): LessonFrames {
    val buttonsWidth = buttonsWidth(arrangement, width, fold, m)
    val visualWidth = visualWidth(arrangement, width, fold, m)
    val buttonsTop = height - buttonsHeight - m.margin
    return when (arrangement) {
      LessonArrangement.COVER, LessonArrangement.STACKED -> {
        val panelTop = m.topBar + visualHeight
        val textTop = panelTop + panelHeight
        val stacked = arrangement == LessonArrangement.STACKED
        LessonFrames(
          topBar = Frame(0, 0, width, m.topBar),
          visual = Frame(0, m.topBar, width, visualHeight),
          panel = Frame(0, panelTop, width, panelHeight),
          text = if (stacked) {
            frame(m.margin, textTop, width - buttonsWidth - 3 * m.margin, height - textTop)
          } else {
            frame(m.margin, textTop, width - 2 * m.margin, buttonsTop - textTop)
          },
          buttons = Frame(
            if (stacked) width - buttonsWidth - m.margin else m.margin,
            buttonsTop,
            buttonsWidth,
            buttonsHeight,
          ),
        )
      }
      LessonArrangement.SIDE_BY_SIDE, LessonArrangement.BOOK -> {
        val book = arrangement == LessonArrangement.BOOK
        val textLeft = if (book) fold!!.right + m.hingeGap else visualWidth
        // The board and its panel sit together in the middle of their column.
        val top = m.topBar + ((height - m.topBar - visualHeight - panelHeight) / 2).coerceAtLeast(0)
        LessonFrames(
          topBar = Frame(0, 0, if (book) visualWidth else width, m.topBar),
          visual = Frame(0, top, visualWidth, visualHeight),
          panel = Frame(0, top + visualHeight, visualWidth, panelHeight),
          text = frame(textLeft, m.topBar, buttonsWidth, buttonsTop - m.topBar),
          buttons = Frame(textLeft, buttonsTop, buttonsWidth, buttonsHeight),
        )
      }
      LessonArrangement.TABLETOP -> {
        val below = fold!!.bottom + m.hingeGap
        val wide = width >= m.wideFrom
        val textTop = below + panelHeight
        val textWidth = if (wide) width - buttonsWidth - 3 * m.margin else width - 2 * m.margin
        val textBottom = if (wide) height else buttonsTop
        LessonFrames(
          topBar = Frame(0, 0, width, m.topBar),
          visual = Frame(0, m.topBar, width, visualHeight),
          panel = Frame(0, below, width, panelHeight),
          text = frame(m.margin, textTop, textWidth, textBottom - textTop),
          buttons = Frame(width - buttonsWidth - m.margin, maxOf(buttonsTop, below), buttonsWidth, buttonsHeight),
        )
      }
    }
  }

  private fun bandHeight(height: Int, buttonsHeight: Int, m: LessonMetrics): Int =
    maxOf(buttonsHeight + m.margin, minOf(m.bandText, height * 2 / 5))

  private fun frame(left: Int, top: Int, width: Int, height: Int): Frame =
    Frame(left, top, width.coerceAtLeast(0), height.coerceAtLeast(0))
}
