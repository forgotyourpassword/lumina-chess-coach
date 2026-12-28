package com.luminachess.coach.coach

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** One lesson as stored in assets/lessons/<id>.json. The format is described in docs/learning-module.md. */
@Serializable
data class LessonDeck(val id: String, val minutes: Int, val steps: List<LessonStep>)

/** One idea on one screen. Every kind carries a visual, so a text-only step cannot be written. */
@Serializable
sealed interface LessonStep {
  val title: String
  val text: String
}

@Serializable
@SerialName("art")
data class ArtStep(
  override val title: String,
  override val text: String,
  val art: String,
  val alt: String,
) : LessonStep

@Serializable
@SerialName("clip")
data class ClipStep(
  override val title: String,
  override val text: String,
  val clip: Clip,
) : LessonStep

@Serializable
@SerialName("compare")
data class CompareStep(
  override val title: String,
  override val text: String,
  val left: ComparePane,
  val right: ComparePane,
) : LessonStep

@Serializable
@SerialName("scale")
data class ScaleStep(
  override val title: String,
  override val text: String,
  val left: List<String>,
  val right: List<String>,
  val leftLabel: String = "",
  val rightLabel: String = "",
) : LessonStep

@Serializable
@SerialName("tap")
data class TapStep(
  override val title: String,
  override val text: String,
  val fen: String,
  val answer: TapAnswer,
  val need: Int,
  val wrong: String,
  val done: String,
  val view: BoardSide = BoardSide.WHITE,
) : LessonStep

@Serializable
@SerialName("drill")
data class DrillStep(
  override val title: String,
  override val text: String,
  val drill: Drill,
) : LessonStep

@Serializable
@SerialName("recap")
data class RecapStep(
  override val title: String,
  override val text: String,
  val points: List<RecapPoint>,
) : LessonStep

@Serializable
enum class BoardSide {
  @SerialName("white") WHITE,
  @SerialName("black") BLACK,
}

@Serializable
enum class Mark {
  @SerialName("piece") PIECE,
  @SerialName("good") GOOD,
  @SerialName("key") KEY,
  @SerialName("target") TARGET,
  @SerialName("danger") DANGER,
}

@Serializable
enum class Grade {
  @SerialName("good") GOOD,
  @SerialName("mistake") MISTAKE,
  @SerialName("reply") REPLY,
}

@Serializable
data class ComparePane(val label: String, val good: Boolean, val clip: Clip)

@Serializable
data class RecapPoint(val text: String, val clip: Clip)

@Serializable
data class Clip(val fen: String, val view: BoardSide = BoardSide.WHITE, val beats: List<Beat>)

@Serializable
data class Beat(
  val say: String,
  val move: String? = null,
  val grade: Grade = Grade.GOOD,
  val bump: String? = null,
  val marks: Map<String, Mark> = emptyMap(),
  val labels: Map<String, String> = emptyMap(),
  val arrows: List<String> = emptyList(),
  val reach: String? = null,
  val tally: String? = null,
  val escape: Boolean = false,
  val ray: String? = null,
  val lock: List<String> = emptyList(),
  val claims: List<String> = emptyList(),
)

@Serializable
data class TapAnswer(
  val reach: String? = null,
  val squares: List<String>? = null,
  val loose: BoardSide? = null,
)

@Serializable
data class Drill(
  val id: String,
  val fen: String,
  val view: BoardSide = BoardSide.WHITE,
  val mate: Boolean = false,
  val plies: List<DrillPly>,
)

@Serializable
data class DrillPly(
  val accept: List<String>,
  val nudge: Nudge = Nudge(),
  val show: ShowHint = ShowHint(),
  val yes: String = "",
  val no: String = "",
  val noFor: Map<String, String> = emptyMap(),
  val reply: String? = null,
)

@Serializable
data class Nudge(val square: String? = null, val text: String = "")

@Serializable
data class ShowHint(val marks: Map<String, Mark> = emptyMap(), val arrows: List<String> = emptyList())

val LessonJson = Json {
  classDiscriminator = "kind"
  ignoreUnknownKeys = false
}
