package com.luminachess.coach.ui.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette
import kotlin.math.roundToInt

/**
 * The square board frame with its coordinate rails. [content] fills the 8x8 playing area.
 * [activeFiles] and [activeRanks] light up rail letters and numbers. Every board of the app is drawn in one, and
 * it and its content are laid out left to right whatever the system language.
 */
@Composable
internal fun BoardFrame(
  theme: BoardTheme,
  flipped: Boolean,
  modifier: Modifier = Modifier,
  framePadding: Dp = 6.dp,
  coordThickness: Dp = 18.dp,
  showCoordinates: Boolean = true,
  speakCoordinates: Boolean = true,
  activeFiles: Map<Int, ShadowColor> = emptyMap(),
  activeRanks: Map<Int, ShadowColor> = emptyMap(),
  cornerRadius: Dp = 14.dp,
  elevation: Dp = 16.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val ranksOrder = ranksDown(flipped)
  val filesOrder = filesAcross(flipped)
  val railSemantics = if (speakCoordinates) Modifier else Modifier.clearAndSetSemantics {}
  val shape = RoundedCornerShape(cornerRadius)

  // A chessboard reads left to right in every language. Without this, a right-to-left system language mirrors
  // the rails and the squares TalkBack focuses, but not the board drawn under them.
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    FramedBoard(
      theme, filesOrder, ranksOrder, modifier, framePadding, coordThickness, showCoordinates, railSemantics,
      activeFiles, activeRanks, shape, elevation, content,
    )
  }
}

@Composable
private fun FramedBoard(
  theme: BoardTheme,
  filesOrder: List<Int>,
  ranksOrder: List<Int>,
  modifier: Modifier,
  framePadding: Dp,
  coordThickness: Dp,
  showCoordinates: Boolean,
  railSemantics: Modifier,
  activeFiles: Map<Int, ShadowColor>,
  activeRanks: Map<Int, ShadowColor>,
  shape: RoundedCornerShape,
  elevation: Dp,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .aspectRatio(1f)
      .shadow(elevation, shape, ambientColor = Color.Black, spotColor = Color.Black)
      .clip(shape)
      .background(theme.frameBg)
      .border(1.5.dp, theme.frameBorder, shape)
      .padding(framePadding),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        // Left Rank Coordinate Rail (1-8)
        if (showCoordinates) {
          CoordinateRail(
            vertical = true,
            modifier = Modifier
              .width(coordThickness)
              .fillMaxHeight()
              .then(railSemantics),
          ) {
            for (rank in ranksOrder) {
              Coordinate("${rank + 1}", activeRanks[rank], theme, coordThickness)
            }
          }
        }

        // Main 8x8 grid
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp)),
          content = content,
        )
      }

      // Bottom File Coordinate Rail (a-h)
      if (showCoordinates) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(coordThickness)
            .then(railSemantics),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Spacer(modifier = Modifier.width(coordThickness))
          CoordinateRail(
            vertical = false,
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          ) {
            for (file in filesOrder) {
              Coordinate(SquareUtil.FILES[file].toString(), activeFiles[file], theme, coordThickness)
            }
          }
        }
      }
    }
  }
}

/** Puts each of its eight labels at the middle of the square it names, however wide the label is. */
@Composable
private fun CoordinateRail(vertical: Boolean, modifier: Modifier, labels: @Composable () -> Unit) {
  Layout(content = labels, modifier = modifier) { measurables, constraints ->
    val placeables = measurables.map { it.measure(Constraints()) }
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    layout(width, height) {
      placeables.forEachIndexed { i, label ->
        val x = if (vertical) width / 2f else railCentre(i, width.toFloat())
        val y = if (vertical) railCentre(i, height.toFloat()) else height / 2f
        label.place((x - label.width / 2f).roundToInt(), (y - label.height / 2f).roundToInt())
      }
    }
  }
}

/** A file letter or rank number. A lit one is larger, extra bold and sits on a chip of its colour. */
@Composable
private fun Coordinate(text: String, lit: ShadowColor?, theme: BoardTheme, railThickness: Dp) {
  // The rails do not grow, so large system fonts stop at what fits in them.
  val density = LocalDensity.current
  val size = with(density) {
    val wanted = if (lit != null) 14.sp.toPx() else 11.sp.toPx()
    val fits = railThickness.toPx() * if (lit != null) 0.74f else 0.72f
    minOf(wanted, fits).toSp()
  }
  // A lit chip is as tall as the rail, which leaves room under the letter for the tail of a g.
  val line = if (lit != null) with(density) { railThickness.toPx().toSp() } else size * 1.15f
  Text(
    text = text,
    modifier = if (lit != null) {
      Modifier
        .background(ShadowPalette.brightAccent(lit), RoundedCornerShape(50))
        .widthIn(min = railThickness * 0.94f)
    } else {
      Modifier
    },
    color = if (lit != null) Color(0xFF0B0E14) else theme.coordDefault,
    fontSize = size,
    lineHeight = line,
    style = LocalTextStyle.current.copy(
      lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    ),
    fontWeight = if (lit != null) FontWeight.Black else FontWeight.Medium,
    fontFamily = FontFamily.Monospace,
    textAlign = TextAlign.Center,
  )
}

/** Dimmed board with the four promotion choices. Tapping outside cancels. */
@Composable
internal fun PromotionOverlay(
  color: PieceColor,
  onSelect: (PieceType) -> Unit,
  onCancel: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.65f))
      .clickable { onCancel() },
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF171C28),
      tonalElevation = 8.dp,
      modifier = Modifier.border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(16.dp)),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "Promote Pawn To",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach { pt ->
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF252D3F))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                .clickable { onSelect(pt) }
                .semantics { contentDescription = pt.displayName },
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawStauntonPiece(
                  piece = Piece(pt, color),
                  topLeft = Offset.Zero,
                  squareSize = size.width,
                )
              }
            }
          }
        }
      }
    }
  }
}
