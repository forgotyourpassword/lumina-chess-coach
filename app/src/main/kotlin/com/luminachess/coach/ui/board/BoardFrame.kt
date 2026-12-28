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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.Piece
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.ShadowPalette

/**
 * The square board frame with its coordinate rails. [content] fills the 8x8 playing area.
 * [activeFiles] and [activeRanks] light up rail letters and numbers.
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
  val ranksOrder = if (flipped) (0..7).toList() else (7 downTo 0).toList()
  val filesOrder = if (flipped) (7 downTo 0).toList() else (0..7).toList()
  val railSemantics = if (speakCoordinates) Modifier else Modifier.clearAndSetSemantics {}
  val shape = RoundedCornerShape(cornerRadius)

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
          Column(
            modifier = Modifier
              .width(coordThickness)
              .fillMaxHeight()
              .then(railSemantics),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            for (rank in ranksOrder) {
              val activeShadow = activeRanks[rank]
              val textColor = activeShadow?.let { ShadowPalette.brightAccent(it) } ?: theme.coordDefault
              Text(
                text = "${rank + 1}",
                color = textColor,
                fontSize = 11.sp,
                fontWeight = if (activeShadow != null) FontWeight.ExtraBold else FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
              )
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
          Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            for (file in filesOrder) {
              val activeShadow = activeFiles[file]
              val textColor = activeShadow?.let { ShadowPalette.brightAccent(it) } ?: theme.coordDefault
              Text(
                text = SquareUtil.FILES[file].toString(),
                color = textColor,
                fontSize = 11.sp,
                fontWeight = if (activeShadow != null) FontWeight.ExtraBold else FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
              )
            }
          }
        }
      }
    }
  }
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
