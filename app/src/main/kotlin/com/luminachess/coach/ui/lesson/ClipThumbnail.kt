package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.ui.board.BoardFrame
import com.luminachess.coach.ui.board.describePosition
import com.luminachess.coach.ui.board.scriptFor
import com.luminachess.coach.ui.board.tellingBeat
import com.luminachess.coach.ui.theme.BoardTheme

/**
 * A still board for the lesson list: one beat of a clip with everything it draws. Without [beat] it is the beat
 * that shows the most.
 */
@Composable
fun ClipThumbnail(clip: Clip, theme: BoardTheme, modifier: Modifier = Modifier, beat: Int? = null) {
  val script = remember(clip) { scriptFor(clip) }
  val index = remember(script, beat) { beat?.coerceIn(0, script.frames.lastIndex) ?: tellingBeat(script) }
  val frame = script.frames[index]
  val description = remember(frame) { describePosition(frame.board, frame.marks) }
  val measurer = rememberTextMeasurer()

  BoardFrame(
    theme = theme,
    flipped = script.flipped,
    modifier = modifier,
    framePadding = 3.dp,
    showCoordinates = false,
    cornerRadius = 8.dp,
    elevation = 4.dp,
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .semantics { contentDescription = description },
    ) {
      drawStillBeat(frame, theme, script.flipped, measurer)
    }
  }
}
