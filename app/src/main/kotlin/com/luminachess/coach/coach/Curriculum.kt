package com.luminachess.coach.coach

object BeginnerCurriculum {
  val CHAPTERS: List<CurriculumLesson> =
    CurriculumPhase1GroundSchool.LESSONS +
      CurriculumPhase2Combat.LESSONS +
      CurriculumPhase3Strategy.LESSONS +
      CurriculumPhase4TacticsEndgames.LESSONS

  fun byPhase(phase: CurriculumPhase): List<CurriculumLesson> =
    CHAPTERS.filter { it.phase == phase }

  fun byId(id: String): CurriculumLesson? =
    CHAPTERS.firstOrNull { it.id == id }
}
