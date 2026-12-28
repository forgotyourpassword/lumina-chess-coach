package com.luminachess.coach.lesson

import com.luminachess.coach.coach.LessonLoad
import com.luminachess.coach.coach.LessonLoader
import java.io.FileNotFoundException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonLoaderTest {

  private val good = """
    {"id":"x","minutes":1,"steps":[{"kind":"clip","title":"A","text":"B",
      "clip":{"fen":"7k/8/8/8/4N3/8/8/6K1 w - - 0 1","beats":[{"say":"Go.","move":"e4f6"}]}}]}
  """

  private var reads = 0

  private fun loader(vararg files: Pair<String, String>): LessonLoader {
    val byPath = files.associate { LessonLoader.path(it.first) to it.second }
    return LessonLoader(Dispatchers.Unconfined) { path ->
      reads++
      byPath[path]?.byteInputStream() ?: throw FileNotFoundException(path)
    }
  }

  @Test
  fun aGoodFileIsReadOnce() = runTest {
    val loader = loader("x" to good)
    assertTrue(loader.load("x") is LessonLoad.Ready)
    assertTrue(loader.load("x") is LessonLoad.Ready)
    assertEquals(1, reads)
  }

  @Test
  fun aMissingFileIsNotAnError() = runTest {
    assertEquals(LessonLoad.Missing, loader().load("x"))
  }

  @Test
  fun badFilesComeBackAsBroken() = runTest {
    val bad = listOf(
      "not json",
      """{"id":"x","minutes":1,"steps":[]}""",
      good.replace("e4f6", "e4e5"),
      good.replace("\"say\":\"Go.\"", "\"say\":\"Go.\",\"colour\":1"),
      good.replace("7k/8/8/8/4N3/8/8/6K1", "nonsense"),
      good.replace("\"id\":\"x\"", "\"id\":\"y\""),
    )
    for (json in bad) {
      val load = loader("x" to json).load("x")
      assertTrue("$json gave $load", load is LessonLoad.Broken)
    }
  }
}
