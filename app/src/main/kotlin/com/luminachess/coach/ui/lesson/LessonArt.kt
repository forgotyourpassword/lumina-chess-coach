package com.luminachess.coach.ui.lesson

import com.luminachess.coach.R

/**
 * The pictures of the lesson openers (l01 to l20) and part headers (p1 to p4), by the name used in the lesson
 * files and the curriculum. A name without a line here shows the general banner.
 */
object LessonArt {
  val FALLBACK: Int = R.drawable.banner_learn_hero

  private val DRAWABLES: Map<String, Int> = mapOf(
    "l01_board" to R.drawable.l01_board,
    "l02_rook" to R.drawable.l02_rook,
    "l03_bishop" to R.drawable.l03_bishop,
    "l04_queen" to R.drawable.l04_queen,
    "l05_king" to R.drawable.l05_king,
    "l06_knight" to R.drawable.l06_knight,
    "l07_pawn" to R.drawable.l07_pawn,
    "l08_values" to R.drawable.l08_values,
    "l09_guards" to R.drawable.l09_guards,
    "l10_check" to R.drawable.l10_check,
    "l11_checkmate" to R.drawable.l11_checkmate,
    "l12_castling" to R.drawable.l12_castling,
    "l13_opening" to R.drawable.l13_opening,
    "l14_trap" to R.drawable.l14_trap,
    "l15_scan" to R.drawable.l15_scan,
    "l16_seventh" to R.drawable.l16_seventh,
    "l17_fork" to R.drawable.l17_fork,
    "l18_pin" to R.drawable.l18_pin,
    "l19_discovered" to R.drawable.l19_discovered,
    "l20_endgame" to R.drawable.l20_endgame,
    "p1_pieces" to R.drawable.p1_pieces,
    "p2_captures" to R.drawable.p2_captures,
    "p3_habits" to R.drawable.p3_habits,
    "p4_tactics" to R.drawable.p4_tactics,
  )

  fun drawableFor(name: String): Int = DRAWABLES[name] ?: FALLBACK

  /**
   * Where a wide, low crop of a picture is cut from, 0 being the top: part headers, and lesson openers in
   * tabletop. The heads are high in most pictures; the first part's row of pieces sits lower.
   */
  fun upwardFocus(name: String): Float = when (name) {
    "p1_pieces" -> 0.25f
    "p3_habits" -> 0.12f
    else -> 0.04f
  }

  /** The same for the taller Continue card. */
  const val CARD_FOCUS = 0.15f
}
