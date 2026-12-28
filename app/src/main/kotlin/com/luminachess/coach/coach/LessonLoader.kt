package com.luminachess.coach.coach

import java.io.FileNotFoundException
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What came of reading one lesson file. */
sealed interface LessonLoad {
  data class Ready(val deck: LessonDeck) : LessonLoad

  /** There is no file for this lesson yet. */
  data object Missing : LessonLoad

  /** The file is there but cannot be played. [reason] is for developers. */
  data class Broken(val reason: String) : LessonLoad
}

/** The position that stands for the lesson in the list: the first board it shows. */
fun LessonDeck.thumbnailClip(): Clip? =
  steps.firstNotNullOfOrNull { (it as? ClipStep)?.clip }
    ?: steps.firstNotNullOfOrNull { (it as? CompareStep)?.left?.clip }
    ?: steps.firstNotNullOfOrNull { (it as? RecapStep)?.points?.firstOrNull()?.clip }

/**
 * Reads assets/lessons/<id>.json off the main thread and caches the result. It never throws: a missing or bad
 * file comes back as [LessonLoad.Missing] or [LessonLoad.Broken].
 *
 * @param open opens a path under assets, throwing [FileNotFoundException] when there is no such file.
 */
class LessonLoader(
  private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
  private val open: (String) -> InputStream,
) {
  private val cache = ConcurrentHashMap<String, LessonLoad>()

  suspend fun load(id: String): LessonLoad =
    cache[id] ?: withContext(dispatcher) { read(id) }.also { cache[id] = it }

  private fun read(id: String): LessonLoad = try {
    val json = open(path(id)).bufferedReader().use { it.readText() }
    val deck = LessonJson.decodeFromString(LessonDeck.serializer(), json)
    val problems = LessonChecks.problems(deck) +
      listOfNotNull("id is '${deck.id}', expected '$id'".takeIf { deck.id != id })
    if (problems.isEmpty()) LessonLoad.Ready(deck) else LessonLoad.Broken(problems.joinToString("; "))
  } catch (e: FileNotFoundException) {
    LessonLoad.Missing
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    LessonLoad.Broken(e.message ?: e.javaClass.simpleName)
  }

  companion object {
    fun path(id: String): String = "lessons/$id.json"
  }
}
