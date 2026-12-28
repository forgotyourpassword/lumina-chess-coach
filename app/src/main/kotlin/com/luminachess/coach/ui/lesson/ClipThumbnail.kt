package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.ui.board.BoardFrame
import com.luminachess.coach.ui.board.describePosition
import com.luminachess.coach.ui.board.scriptFor
import com.luminachess.coach.ui.theme.BoardTheme

/** A still board: the clip's position after beat `beat`, with that beat's marks. For the lesson list. */
@Composable
fun ClipThumbnail(clip: Clip, theme: BoardTheme, modifier: Modifier = Modifier, beat: Int = clip.beats.lastIndex) {
  val script = remember(clip) { scriptFor(clip) }
  val frame = script.frames[beat.coerceIn(0, script.frames.lastIndex)]
  val description = remember(frame) { describePosition(frame.board, frame.marks) }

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
      drawStillPosition(frame.board, theme, script.flipped, frame.marks)
    }
  }
}
