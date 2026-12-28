package com.luminachess.coach.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.R
import com.luminachess.coach.ai.DifficultyLevel
import com.luminachess.coach.ai.DifficultyLevels
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.ui.foldable.FoldableUiInfo
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.viewmodel.LuminaUiState
import kotlin.random.Random

@Composable
fun FreePlaySetupScreen(
  state: LuminaUiState,
  foldable: FoldableUiInfo,
  onSelectLevel: (DifficultyLevel) -> Unit,
  onSelectTheme: (BoardTheme) -> Unit,
  onStartFreePlay: (DifficultyLevel, PieceColor, Boolean) -> Unit,
) {
  var playAsChoice by remember { mutableStateOf("WHITE") } // WHITE, BLACK, RANDOM
  var liveCoachOn by remember { mutableStateOf(true) }
  val selected = state.selectedLevel

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Hero Banner with Nano Banana Artwork
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF0E131E),
      modifier = Modifier
        .fillMaxWidth()
        .height(112.dp)
        .border(1.dp, Color(0xFF26334A), RoundedCornerShape(18.dp)),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Image(
          painter = painterResource(id = R.drawable.banner_freeplay_hero),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          alignment = Alignment.CenterEnd,
          modifier = Modifier
            .matchParentSize()
            .clip(RoundedCornerShape(18.dp)),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.horizontalGradient(
                colorStops = arrayOf(
                  0.0f to Color(0xF50E131E),
                  0.55f to Color(0xCC0E131E),
                  1.0f to Color(0x220E131E),
                ),
              ),
            ),
        )
        Column(
          modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(0.68f),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Psychology, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(20.dp))
            Text(
              text = "Free Play — 10 Levels",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Human-like Maia-3 sparring from Absolute Beginner (~400) to Grandmaster Core (2200+).",
            fontSize = 12.sp,
            color = Color(0xFFD1D5DB),
            lineHeight = 16.sp,
          )
        }
      }
    }

    // 10-Level Selector Grid (5 x 2)
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF131722),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFF232C3F), RoundedCornerShape(18.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Select Difficulty Level (1 – 10)",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFFD1D5DB),
        )

        val rows = DifficultyLevels.ALL.chunked(5)
        rows.forEach { rowLevels ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowLevels.forEach { lv ->
              val isSel = lv.level == selected.level
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSel) Color(0xFF10B981) else Color(0xFF1B2233),
                modifier = Modifier
                  .weight(1f)
                  .border(
                    width = 1.dp,
                    color = if (isSel) Color(0xFF6EE7B7) else Color(0xFF2A344B),
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable { onSelectLevel(lv) },
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "Lv ${lv.level}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = if (isSel) Color(0xFF042214) else Color.White,
                  )
                  Text(
                    text = lv.eloLabel.replace(" Elo", ""),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (isSel) Color(0xFF064E3B) else Color(0xFF9CA3AF),
                  )
                }
              }
            }
          }
        }

        // Selected Persona Detail Card
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFF0D111B),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF25324B), RoundedCornerShape(14.dp)),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Level ${selected.level}: ${selected.name}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF152946)) {
                  Text(
                    text = selected.eloLabel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF93C5FD),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF0E3A28)) {
                  Text(
                    text = selected.tag,
                    fontSize = 11.sp,
                    color = Color(0xFF6EE7B7),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = selected.description,
              fontSize = 12.sp,
              lineHeight = 18.sp,
              color = Color(0xFFCBD5E1),
            )
          }
        }
      }
    }

    // Match Options Row (Adaptive 2-column on unfolded, stacked on cover)
    val optionsBlock: @Composable () -> Unit = {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF131722),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color(0xFF232C3F), RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // Play As
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Play As", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("WHITE" to "White ♔", "RANDOM" to "Random", "BLACK" to "Black ♚").forEach { (key, label) ->
                val active = playAsChoice == key
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (active) Color(0xFF2563EB) else Color(0xFF1B2233),
                  modifier = Modifier.clickable { playAsChoice = key },
                ) {
                  Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }

          // Live Coach Toggle
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Live Coach Shadow Explanations", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
              Text(
                text = "Explain good moves & blunders with shadow-highlighted squares while playing",
                fontSize = 11.sp,
                color = Color(0xFF9CA3AF),
              )
            }
            Switch(
              checked = liveCoachOn,
              onCheckedChange = { liveCoachOn = it },
              colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF042214), checkedTrackColor = Color(0xFF34D399)),
            )
          }

          // Board Theme Picker
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Board Theme", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              BoardTheme.entries.forEach { theme ->
                val isSelected = theme == state.boardTheme
                Row(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(
                      width = if (isSelected) 2.5.dp else 1.dp,
                      color = if (isSelected) Color(0xFF34D399) else Color.White.copy(alpha = 0.2f),
                      shape = CircleShape,
                    )
                    .clickable { onSelectTheme(theme) },
                ) {
                  Box(Modifier.weight(1f).fillMaxSize().background(theme.lightSquare))
                  Box(Modifier.weight(1f).fillMaxSize().background(theme.darkSquare))
                }
              }
            }
          }
        }
      }
    }
    optionsBlock()

    // Launch CTA
    Button(
      onClick = {
        val color = when (playAsChoice) {
          "BLACK" -> PieceColor.BLACK
          "RANDOM" -> if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
          else -> PieceColor.WHITE
        }
        onStartFreePlay(selected, color, liveCoachOn)
      },
      shape = RoundedCornerShape(14.dp),
      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp),
    ) {
      Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF042214))
      Spacer(Modifier.width(6.dp))
      Text(
        text = "Start Level ${selected.level}: ${selected.name} (${selected.eloLabel})",
        color = Color(0xFF042214),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
      )
    }

    Spacer(Modifier.height(12.dp))
  }
}
