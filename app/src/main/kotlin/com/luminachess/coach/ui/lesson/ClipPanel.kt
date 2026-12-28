package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.ui.board.ClipFrame
import com.luminachess.coach.ui.board.ClipScript
import com.luminachess.coach.ui.board.Escape
import com.luminachess.coach.ui.board.POP_MILLIS
import com.luminachess.coach.ui.board.Playback
import com.luminachess.coach.ui.board.StampKind
import com.luminachess.coach.ui.board.attackText
import com.luminachess.coach.ui.board.defendText

/**
 * What goes with a clip's board: the chips for counts and verdicts, the caption, play or pause and one dot per
 * beat. It reserves the room of the tallest beat of every clip in [reserve], and scrolls if it must.
 */
@Composable
internal fun ClipPanel(state: ClipState, reserve: List<ClipScript>, modifier: Modifier = Modifier) {
  val script = state.script
  val index = state.index
  val frame = script.frames[index]

  Column(
    modifier = modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // The counts and verdicts arrive with the overlays, so a verdict never gets ahead of the move.
    ChipArea(reserve, frame) {
      if (state.reducedMotion) {
        1f
      } else {
        val since = state.playback.value.elapsed - script.timeline.startOf(index) - frame.revealStartMillis
        (since.toFloat() / POP_MILLIS).coerceIn(0f, 1f)
      }
    }
    CaptionArea(reserve, frame)
    if (state.reducedMotion) {
      StepButtons(index, script.frames.size, state::show)
    } else {
      PlayControls(
        playback = state.playback,
        script = script,
        current = index,
        paused = state.paused,
        onToggle = state::togglePause,
        onDot = state::show,
      )
    }
    Box(
      Modifier
        .size(1.dp)
        .semantics {
          liveRegion = LiveRegionMode.Polite
          contentDescription = state.announcement
        },
    )
  }
}

/**
 * Every caption that could be shown takes up room, unseen, so the board does not change size from beat to beat
 * and two clips side by side stay level.
 */
@Composable
private fun CaptionArea(reserve: List<ClipScript>, current: ClipFrame) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    reserve.forEach { script ->
      script.frames.forEach { frame -> Caption(frame.beat.say, Modifier.alpha(0f).clearAndSetSemantics {}) }
    }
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

/** Counts and verdicts for the beat. Takes no room when no clip of [reserve] ever has any. */
@Composable
private fun ChipArea(reserve: List<ClipScript>, current: ClipFrame, currentAlpha: () -> Float) {
  val all = remember(reserve) { reserve.flatMap { it.frames }.map { chipsFor(it) }.filter { it.isNotEmpty() } }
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
