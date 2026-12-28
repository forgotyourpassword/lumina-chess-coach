package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.ui.board.BoardFrame
import com.luminachess.coach.ui.board.ClipFrame
import com.luminachess.coach.ui.board.ClipScript
import com.luminachess.coach.ui.board.Escape
import com.luminachess.coach.ui.board.POP_MILLIS
import com.luminachess.coach.ui.board.Playback
import com.luminachess.coach.ui.board.StampKind
import com.luminachess.coach.ui.board.attackText
import com.luminachess.coach.ui.board.defendText
import com.luminachess.coach.ui.board.describeFrame
import com.luminachess.coach.ui.board.describePosition
import com.luminachess.coach.ui.board.scriptFor
import com.luminachess.coach.ui.board.shadow
import com.luminachess.coach.ui.theme.BoardTheme
import kotlin.math.PI
import kotlin.math.cos

private const val LONGEST_FRAME_MILLIS = 100L
private const val PULSE_MILLIS = 2400

/** Plays a clip: board, caption (`say`), play/pause and one dot per beat. Loops. Follows docs/learning-module.md, Motion. */
@Composable
fun ClipPlayer(
  clip: Clip,
  theme: BoardTheme,
  modifier: Modifier = Modifier,
  playing: Boolean = true,
  showControls: Boolean = true,
  onLoopFinished: () -> Unit = {},
) {
  val script = remember(clip) { scriptFor(clip) }
  val reducedMotion = rememberReducedMotion()
  val playback = rememberSaveable(clip, stateSaver = PlaybackSaver) { mutableStateOf(Playback()) }
  // With system animations off the learner steps through the beats instead.
  var stillBeat by rememberSaveable(clip) { mutableIntStateOf(0) }
  var announcement by remember(clip) { mutableStateOf("") }
  val latestFinished by rememberUpdatedState(onLoopFinished)

  val running by remember(playback) { derivedStateOf { playback.value.running } }
  val paused by remember(playback) { derivedStateOf { playback.value.paused } }
  val playingBeat by remember(playback, script) {
    derivedStateOf { script.timeline.beatAt(playback.value.elapsed) }
  }
  val index = when {
    !reducedMotion -> playingBeat
    // A thumbnail cannot be stepped through, so it shows where the clip ends up.
    !showControls -> script.frames.lastIndex
    else -> stillBeat.coerceIn(0, script.frames.lastIndex)
  }
  val frame = script.frames[index]

  val animate = playing && !reducedMotion && running
  LaunchedEffect(playback, script, animate) {
    if (!animate) return@LaunchedEffect
    var last = withFrameMillis { it }
    while (true) {
      val now = withFrameMillis { it }
      val before = playback.value
      val after = before.advance((now - last).coerceIn(0L, LONGEST_FRAME_MILLIS), script.timeline)
      last = now
      playback.value = after
      if (after.finished > before.finished) latestFinished()
    }
  }

  // While it loops, TalkBack hears one unchanging description, so it does not read out each beat.
  val looping = playing && !reducedMotion && !paused
  val description = remember(script, frame, looping) {
    if (looping) "Animation. " + describePosition(script.frames.first().before) else describeFrame(frame)
  }

  if (!showControls) {
    ClipBoard(script, theme, playback, current = index, reducedMotion, description, compact = true, modifier = modifier)
    return
  }

  fun show(beat: Int) {
    val target = beat.coerceIn(0, script.frames.lastIndex)
    if (reducedMotion) stillBeat = target else playback.value = playback.value.jumpTo(target, script.timeline)
    announcement = script.frames[target].beat.say
  }

  BoardAboveRest(
    modifier = modifier,
    board = {
      ClipBoard(
        script = script,
        theme = theme,
        playback = playback,
        current = index,
        reducedMotion = reducedMotion,
        description = description,
        compact = false,
        modifier = if (reducedMotion) {
          Modifier
        } else {
          Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClickLabel = "Pause",
          ) { playback.value = playback.value.pause() }
        },
      )
    },
    rest = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // The counts and verdicts arrive with the overlays, so a verdict never gets ahead of the move.
        ChipArea(script, frame) {
          if (reducedMotion) {
            1f
          } else {
            val since = playback.value.elapsed - script.timeline.startOf(index) - frame.revealStartMillis
            (since.toFloat() / POP_MILLIS).coerceIn(0f, 1f)
          }
        }
        CaptionArea(script, frame)
        if (reducedMotion) {
          StepButtons(index, script.frames.size, ::show)
        } else {
          PlayControls(
            playback = playback,
            script = script,
            current = index,
            paused = paused,
            onToggle = {
              playback.value = if (playback.value.paused) playback.value.play() else playback.value.pause()
            },
            onDot = ::show,
          )
        }
        Box(
          Modifier
            .size(1.dp)
            .semantics {
              liveRegion = LiveRegionMode.Polite
              contentDescription = announcement
            },
        )
      }
    },
  )
}

/**
 * A square board as large as fits, with [rest] under it. [rest] keeps the height it needs, so the board
 * gives way first, down to a smallest size after which [rest] scrolls.
 */
@Composable
private fun BoardAboveRest(modifier: Modifier, board: @Composable () -> Unit, rest: @Composable () -> Unit) {
  Layout(contents = listOf(board, rest), modifier = modifier) { (boards, rests), constraints ->
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth else 360.dp.roundToPx()
    val bounded = constraints.hasBoundedHeight
    val smallest = minOf(width, 200.dp.roundToPx())
    // The part below scrolls, so it needs a height limit even when the parent gives none.
    val room = if (bounded) (constraints.maxHeight - smallest).coerceAtLeast(0) else width * 3
    val restPlaceable = rests.first().measure(Constraints(minWidth = width, maxWidth = width, maxHeight = room))
    val side = if (bounded) {
      minOf(width, constraints.maxHeight - restPlaceable.height).coerceAtLeast(0)
    } else {
      width
    }
    val boardPlaceable = boards.first().measure(Constraints.fixed(side, side))
    val used = side + restPlaceable.height
    val height = used.coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(width, height) {
      val top = ((height - used) / 2).coerceAtLeast(0)
      boardPlaceable.place((width - side) / 2, top)
      restPlaceable.place(0, top + side)
    }
  }
}

@Composable
private fun ClipBoard(
  script: ClipScript,
  theme: BoardTheme,
  playback: State<Playback>,
  current: Int,
  reducedMotion: Boolean,
  description: String,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val measurer = rememberTextMeasurer()
  // The rails light up for the marked squares of the beat on screen.
  val marks = script.frames[current].marks
  val activeFiles = remember(marks) { marks.entries.associate { SquareUtil.fileOf(it.key) to it.value.shadow() } }
  val activeRanks = remember(marks) { marks.entries.associate { SquareUtil.rankOf(it.key) to it.value.shadow() } }

  BoardFrame(
    theme = theme,
    flipped = script.flipped,
    modifier = modifier,
    framePadding = if (compact) 3.dp else 6.dp,
    showCoordinates = !compact,
    speakCoordinates = false,
    activeFiles = activeFiles,
    activeRanks = activeRanks,
    cornerRadius = if (compact) 8.dp else 14.dp,
    elevation = if (compact) 4.dp else 16.dp,
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .semantics { contentDescription = description },
    ) {
      if (reducedMotion) {
        val frame = script.frames[current]
        drawClipFrame(
          frame = frame,
          theme = theme,
          flipped = script.flipped,
          time = frame.actionMillis.toLong(),
          pulse = 1f,
          fade = 1f,
          measurer = measurer,
          reducedMotion = true,
          boardCounts = compact,
        )
      } else {
        // Read here, so that each tick redraws the board without recomposing it.
        val now = playback.value
        val beat = script.timeline.beatAt(now.elapsed)
        val phase = (now.elapsed % PULSE_MILLIS).toFloat() / PULSE_MILLIS
        drawClipFrame(
          frame = script.frames[beat],
          theme = theme,
          flipped = script.flipped,
          time = now.elapsed - script.timeline.startOf(beat),
          pulse = 0.86f + 0.14f * cos(2 * PI.toFloat() * phase),
          fade = if (now.paused) 1f else script.timeline.fadeAt(now.elapsed, now.loops),
          measurer = measurer,
          boardCounts = compact,
        )
      }
    }
  }
}

/** Every caption takes up room, unseen, so the board does not change size from beat to beat. */
@Composable
private fun CaptionArea(script: ClipScript, current: ClipFrame) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    script.frames.forEach { frame -> Caption(frame.beat.say, Modifier.alpha(0f).clearAndSetSemantics {}) }
    Caption(current.beat.say)
  }
}

@Composable
private fun Caption(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.onSurface,
    fontSize = 17.sp,
    lineHeight = 24.sp,
    textAlign = TextAlign.Center,
  )
}

private data class Chip(val icon: ImageVector, val text: String, val color: Color)

private fun chipsFor(frame: ClipFrame): List<Chip> = buildList {
  frame.tally?.let {
    add(Chip(Icons.Rounded.GpsFixed, attackText(it.attackers.size), Color(0xFFF87171)))
    add(Chip(Icons.Rounded.Shield, defendText(it.defenders.size), Color(0xFF60A5FA)))
  }
  frame.escape?.let { map ->
    val own = map.count(Escape.OWN_PIECE)
    add(Chip(Icons.Rounded.CheckCircle, "${map.count(Escape.OPEN)} open", Color(0xFF4ADE80)))
    add(Chip(Icons.Rounded.Cancel, "${map.count(Escape.ATTACKED)} attacked", Color(0xFFF87171)))
    add(Chip(Icons.Rounded.Stop, if (own == 1) "1 own piece" else "$own own pieces", Color(0xFFCBD5E1)))
  }
  for (stamp in frame.stamps) {
    add(
      when (stamp.kind) {
        StampKind.MISTAKE -> Chip(Icons.Rounded.Cancel, stamp.text, Color(0xFFF87171))
        StampKind.CHECK -> Chip(Icons.Rounded.Warning, stamp.text, Color(0xFFFBBF24))
        StampKind.MATE -> Chip(Icons.Rounded.Flag, stamp.text, Color(0xFFFBBF24))
        StampKind.STALEMATE -> Chip(Icons.Rounded.PauseCircle, stamp.text, Color(0xFFCBD5E1))
        StampKind.WINS -> Chip(Icons.Rounded.EmojiEvents, stamp.text, Color(0xFF4ADE80))
      },
    )
  }
}

/** Counts and verdicts for the beat. Takes no room in clips that never have any. */
@Composable
private fun ChipArea(script: ClipScript, current: ClipFrame, currentAlpha: () -> Float) {
  val all = remember(script) { script.frames.map { chipsFor(it) }.filter { it.isNotEmpty() } }
  if (all.isEmpty()) return
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(start = 8.dp, end = 8.dp, top = 8.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    all.forEach { ChipRow(it, Modifier.alpha(0f).clearAndSetSemantics {}) }
    ChipRow(chipsFor(current), Modifier.graphicsLayer { alpha = currentAlpha() })
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(chips: List<Chip>, modifier: Modifier = Modifier) {
  FlowRow(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    for (chip in chips) {
      Row(
        modifier = Modifier
          .background(chip.color.copy(alpha = 0.16f), RoundedCornerShape(50))
          .border(1.dp, chip.color.copy(alpha = 0.7f), RoundedCornerShape(50))
          .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(chip.icon, contentDescription = null, tint = chip.color, modifier = Modifier.size(16.dp))
        Text(chip.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, lineHeight = 20.sp)
      }
    }
  }
}

@Composable
private fun PlayControls(
  playback: State<Playback>,
  script: ClipScript,
  current: Int,
  paused: Boolean,
  onToggle: () -> Unit,
  onDot: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(onClick = onToggle, modifier = Modifier.size(48.dp)) {
      Icon(
        imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
        contentDescription = if (paused) "Play" else "Pause",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(28.dp),
      )
    }
    val count = script.frames.size
    for (i in 0 until count) {
      Box(
        modifier = Modifier
          .weight(1f, fill = false)
          .width(48.dp)
          .height(48.dp)
          .selectable(selected = i == current, role = Role.Tab) { onDot(i) }
          .semantics { contentDescription = "Step ${i + 1} of $count" },
        contentAlignment = Alignment.Center,
      ) {
        Dot(playback, script, i, current)
      }
    }
  }
}

/** A dot for each beat. The current one is longer and fills up as its beat plays. */
@Composable
private fun Dot(playback: State<Playback>, script: ClipScript, beat: Int, current: Int) {
  val active = beat == current
  val on = MaterialTheme.colorScheme.primary
  val off = if (beat < current) on.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
  Canvas(Modifier.size(width = if (active) 28.dp else 10.dp, height = 10.dp)) {
    val corner = CornerRadius(size.height / 2f, size.height / 2f)
    drawRoundRect(off, cornerRadius = corner)
    if (active) {
      val total = script.timeline.beats[beat].totalMillis
      val share = ((playback.value.elapsed - script.timeline.startOf(beat)).toFloat() / total).coerceIn(0f, 1f)
      val width = size.height + (size.width - size.height) * share
      drawRoundRect(on, Offset.Zero, Size(width, size.height), corner)
    }
  }
}

@Composable
private fun StepButtons(current: Int, count: Int, onShow: (Int) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedButton(onClick = { onShow(current - 1) }, enabled = current > 0, modifier = Modifier.heightIn(min = 48.dp)) {
      Text("Back")
    }
    Text(
      text = "${current + 1} of $count",
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 16.dp),
    )
    Button(onClick = { onShow(current + 1) }, enabled = current < count - 1, modifier = Modifier.heightIn(min = 48.dp)) {
      Text("Next")
    }
  }
}

private val PlaybackSaver: Saver<Playback, Any> = listSaver(
  save = { listOf(it.elapsed, if (it.paused) 1L else 0L, it.stopAt ?: -1L, it.loops.toLong(), it.finished.toLong()) },
  restore = {
    Playback(
      elapsed = it[0],
      paused = it[1] == 1L,
      stopAt = it[2].takeIf { stop -> stop >= 0 },
      loops = it[3].toInt(),
      finished = it[4].toInt(),
    )
  },
)
