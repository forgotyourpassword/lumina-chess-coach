package com.luminachess.coach.ui.lesson

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.coach.Beat
import com.luminachess.coach.coach.BoardSide
import com.luminachess.coach.coach.Clip
import com.luminachess.coach.coach.Grade
import com.luminachess.coach.coach.Mark
import com.luminachess.coach.ui.board.BoardFrame
import com.luminachess.coach.ui.board.railLights
import com.luminachess.coach.ui.board.scriptFor
import com.luminachess.coach.ui.board.shadow
import com.luminachess.coach.ui.theme.BoardTheme
import com.luminachess.coach.ui.theme.LuminaChessCoachTheme

// Every overlay and move kind, to look at without a lesson. To run one on a device or emulator:
//   adb shell am start -n com.luminachess.coach/androidx.compose.ui.tooling.PreviewActivity \
//     -e composable com.luminachess.coach.ui.lesson.BoardPreviewsKt.PlayerTourPreview

private const val KINGS_AND_KNIGHT = "4k3/8/8/8/4N3/8/8/4K3 w - - 0 1"

/** One beat of one position, drawn [atMillis] into it, or at rest when null. */
@Composable
private fun Still(title: String, fen: String, beat: Beat, modifier: Modifier = Modifier, atMillis: Long? = null) {
  val script = remember(fen, beat) { scriptFor(Clip(fen, beats = listOf(beat))) }
  val frame = script.frames.first()
  val measurer = rememberTextMeasurer()
  Column(modifier.padding(4.dp)) {
    Text(title, fontSize = 12.sp)
    BoardFrame(theme = BoardTheme.WALNUT, flipped = false, showCoordinates = false, framePadding = 3.dp) {
      Canvas(Modifier.fillMaxSize()) {
        drawClipFrame(
          frame = frame,
          theme = BoardTheme.WALNUT,
          flipped = false,
          time = atMillis ?: frame.actionMillis.toLong(),
          pulse = 1f,
          fade = 1f,
          measurer = measurer,
          boardCounts = true,
        )
      }
    }
  }
}

@Composable
private fun PreviewPage(content: @Composable () -> Unit) {
  LuminaChessCoachTheme {
    Surface(Modifier.fillMaxSize()) {
      Column(
        Modifier
          .verticalScroll(rememberScrollState())
          .padding(8.dp),
      ) { content() }
    }
  }
}

@Composable
private fun SideBySide(left: @Composable (Modifier) -> Unit, right: @Composable (Modifier) -> Unit) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
    left(Modifier.weight(1f))
    right(Modifier.weight(1f))
  }
}

@Preview(widthDp = 400, heightDp = 820)
@Composable
private fun MarksLabelsArrowsPreview() = PreviewPage {
  Still(
    "Marks and labels, including the corners",
    "r3k3/8/8/8/4N3/8/8/4K2R w - - 0 1",
    Beat(
      say = "",
      marks = mapOf("a8" to Mark.TARGET, "h1" to Mark.PIECE, "e4" to Mark.KEY, "f6" to Mark.GOOD, "c5" to Mark.DANGER),
      labels = mapOf("a8" to "no guard", "h1" to "my rook", "e4" to "centre"),
    ),
  )
  Still(
    "Arrows, one of them a threat",
    KINGS_AND_KNIGHT,
    Beat(say = "", arrows = listOf("e4f6:good", "e4c5:key", "e8e2:danger:dashed")),
  )
}

@Preview(widthDp = 400, heightDp = 700)
@Composable
private fun ReachPreview() = PreviewPage {
  SideBySide(
    { Still("Knight in the centre: 8", KINGS_AND_KNIGHT, Beat(say = "", reach = "e4"), it) },
    { Still("Knight in the corner: 2", "4k3/8/8/8/8/8/8/N3K3 w - - 0 1", Beat(say = "", reach = "a1"), it) },
  )
  SideBySide(
    { Still("Rook shut in: 0", "4k3/8/8/8/8/8/PP6/RN2K3 w - - 0 1", Beat(say = "", reach = "a1"), it) },
    { Still("Queen with captures", "4k3/1p3p2/8/8/3Q4/8/8/4K3 w - - 0 1", Beat(say = "", reach = "d4"), it) },
  )
  SideBySide(
    { Still("Lighting up", KINGS_AND_KNIGHT, Beat(say = "", reach = "e4"), it, atMillis = 260) },
    { Still("Padlocks", "4k3/8/8/8/8/8/PPPPPPPP/RNBQKBNR w - - 0 1", Beat(say = "", lock = listOf("a1", "c1", "h1")), it) },
  )
}

@Preview(widthDp = 400, heightDp = 700)
@Composable
private fun TallyRayEscapePreview() = PreviewPage {
  SideBySide(
    { Still("Tally: 2 against 1", "4k3/8/4p3/3p4/8/2N5/8/3RK3 w - - 0 1", Beat(say = "", tally = "d5"), it) },
    { Still("Ray: skewer", "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1", Beat(say = "", move = "a1a8", ray = "a8h8"), it) },
  )
  SideBySide(
    { Still("Back rank mate", "3R2k1/5ppp/8/8/8/8/8/6K1 b - - 0 1", Beat(say = "", escape = true), it) },
    { Still("Smothered mate", "6rk/5Npp/8/8/8/8/8/6K1 b - - 0 1", Beat(say = "", escape = true), it) },
  )
  SideBySide(
    { Still("Stalemate", "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1", Beat(say = "", escape = true), it) },
    { Still("Some squares open", "8/8/8/3k4/8/8/3R4/4K3 b - - 0 1", Beat(say = "", escape = true), it) },
  )
}

@Preview(widthDp = 400, heightDp = 900)
@Composable
private fun MoveKindsPreview() = PreviewPage {
  val knight = "4k3/8/8/8/8/8/8/1N2K3 w - - 0 1"
  val castle = "4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1"
  val enPassant = "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1"
  val promotion = "8/P3k3/8/8/8/8/8/4K3 w - - 0 1"
  val blunder = "4k3/8/5p2/8/8/8/1B6/4K3 w - - 0 1"
  val pinned = "4k3/4n3/8/8/8/8/8/4R1K1 b - - 0 1"
  SideBySide(
    { Still("Knight in the air", knight, Beat(say = "", move = "b1c3"), it, atMillis = 260) },
    { Still("Castling under way", castle, Beat(say = "", move = "e1g1"), it, atMillis = 210) },
  )
  SideBySide(
    { Still("En passant, pawn going", enPassant, Beat(say = "", move = "e5d6"), it, atMillis = 320) },
    { Still("Promotion lands", promotion, Beat(say = "", move = "a7a8q"), it, atMillis = 480) },
  )
  SideBySide(
    { Still("Mistake", blunder, Beat(say = "", move = "b2e5", grade = Grade.MISTAKE), it) },
    { Still("Reply", blunder, Beat(say = "", move = "e1d2", grade = Grade.REPLY), it) },
  )
  SideBySide(
    { Still("Bump, shaking", pinned, Beat(say = "", bump = "e7c6", ray = "e1e8"), it, atMillis = 420) },
    { Still("Bump, back home", pinned, Beat(say = "", bump = "e7c6", ray = "e1e8"), it) },
  )
}

private fun line(squares: List<String>, mark: Mark) = squares.associateWith { mark }

private val dFile = line((1..8).map { "d$it" }, Mark.PIECE)
private val fourthRank = line(('a'..'h').map { "${it}4" }, Mark.KEY)

private val coordinateClip = Clip(
  fen = "4k3/8/8/8/8/8/8/4K3 w - - 0 1",
  beats = listOf(
    Beat("A letter names a file.", marks = dFile),
    Beat("A number names a rank.", marks = fourthRank),
    Beat("They cross on one square.", marks = dFile + fourthRank + ("d4" to Mark.GOOD), labels = mapOf("d4" to "d4")),
  ),
)

/** A still board with its coordinates, lit as the player lights them. */
@Composable
private fun CoordinateStill(title: String, beat: Beat, flipped: Boolean = false, modifier: Modifier = Modifier) {
  val script = remember(beat, flipped) {
    scriptFor(Clip(coordinateClip.fen, if (flipped) BoardSide.BLACK else BoardSide.WHITE, listOf(beat)))
  }
  val frame = script.frames.first()
  val lights = railLights(frame.marks.mapValues { it.value.shadow() })
  val measurer = rememberTextMeasurer()
  Column(modifier.padding(4.dp)) {
    Text(title, fontSize = 12.sp)
    BoardFrame(theme = BoardTheme.WALNUT, flipped = flipped, activeFiles = lights.files, activeRanks = lights.ranks) {
      Canvas(Modifier.fillMaxSize()) {
        drawClipFrame(frame, BoardTheme.WALNUT, flipped, frame.actionMillis.toLong(), 1f, 1f, measurer)
      }
    }
  }
}

@Preview(widthDp = 420, heightDp = 1500)
@Composable
private fun CoordinatesPreview() = PreviewPage {
  val (file, rank, crossing) = coordinateClip.beats
  CoordinateStill("A file", file)
  CoordinateStill("A rank", rank)
  CoordinateStill("The crossing square", crossing)
  CoordinateStill(
    "One colour, seen from Black's side",
    Beat(say = "", marks = line((1..8).map { "b$it" } + ('a'..'h').map { "${it}7" }, Mark.PIECE)),
    flipped = true,
  )
  SideBySide(
    { CoordinateStill("Single squares", Beat(say = "", marks = mapOf("e4" to Mark.KEY, "g6" to Mark.GOOD)), modifier = it) },
    {
      CoordinateStill(
        "A diagonal and an L",
        Beat(say = "", marks = line((1..8).map { n -> "${'a' + n - 1}$n" }, Mark.GOOD) + line(listOf("f2", "g2", "g3"), Mark.DANGER)),
        modifier = it,
      )
    },
  )
}

@Preview(widthDp = 380, heightDp = 640)
@Composable
private fun CoordinatesPlayerPreview() = PreviewPage {
  ClipPlayer(coordinateClip, BoardTheme.WALNUT, Modifier.height(600.dp))
}

private val skewerClip = Clip(
  fen = "4k2r/8/8/8/8/8/8/R5K1 w - - 0 1",
  beats = listOf(
    Beat("The king stands in front of the rook.", marks = mapOf("e8" to Mark.KEY, "h8" to Mark.TARGET)),
    Beat("The rook checks along the rank.", move = "a1a8", ray = "a8h8"),
    Beat("The king has to step off the rank.", move = "e8d7", grade = Grade.REPLY),
    Beat("Now the rook behind it is free.", move = "a8h8", claims = listOf("wins:5")),
  ),
)

private val tourClip = Clip(
  fen = "r3k2r/8/8/8/4N3/8/PP6/R3K2R w KQkq - 0 1",
  beats = listOf(
    Beat("The knight can reach all of these.", reach = "e4"),
    Beat("It jumps in and gives check.", move = "e4f6", labels = mapOf("e8" to "in check")),
    Beat("The king steps up.", move = "e8e7", grade = Grade.REPLY),
    Beat("Count who attacks the knight.", tally = "f6"),
    Beat("White castles long, moving two pieces.", move = "e1c1", arrows = listOf("d1d8:key:dashed")),
    Beat("Every square around the king, checked.", move = "h8h1", grade = Grade.REPLY, escape = true),
  ),
)

@Preview(widthDp = 380, heightDp = 640)
@Composable
private fun PlayerSkewerPreview() = PreviewPage {
  ClipPlayer(skewerClip, BoardTheme.WALNUT, Modifier.height(600.dp))
}

@Preview(widthDp = 380, heightDp = 640)
@Composable
private fun PlayerTourPreview() = PreviewPage {
  ClipPlayer(tourClip, BoardTheme.SLATE, Modifier.height(600.dp))
}

@Preview(widthDp = 400, heightDp = 300)
@Composable
private fun SmallBoardsPreview() = PreviewPage {
  SideBySide(
    { ClipPlayer(tourClip, BoardTheme.EMERALD, it, showControls = false) },
    { ClipThumbnail(skewerClip, BoardTheme.OBSIDIAN, it, beat = 0) },
  )
}

/** Tap a white piece and then a square. Captures are refused, so the shake can be seen too. */
@Preview(widthDp = 380, heightDp = 480)
@Composable
private fun LessonBoardPreview() = PreviewPage {
  val start = "4k3/P7/8/3p4/8/2N5/8/R3K2R w KQ - 0 1"
  var board by remember { mutableStateOf(ChessBoard.fromFen(start)) }
  var selected by remember { mutableStateOf<Int?>(null) }
  var shown by remember { mutableStateOf<Move?>(null) }
  var refused by remember { mutableStateOf<Move?>(null) }
  var last by remember { mutableStateOf<Move?>(null) }

  fun play(from: Int, to: Int) {
    val move = board.legalMovesFrom(from).firstOrNull { it.to == to } ?: return
    selected = null
    if (move.capturedPiece != null) {
      refused = move
      return
    }
    board = board.makeMove(move)
    shown = move
    refused = null
    last = move
  }

  LessonBoard(
    board = board,
    theme = BoardTheme.WALNUT,
    marks = mapOf("d5" to Mark.TARGET),
    arrows = listOf("c3d5:danger:dashed"),
    selected = selected,
    legalMoves = selected?.let { board.legalMovesFrom(it) }.orEmpty(),
    lastMove = last,
    animatedMove = shown,
    rejectedMove = refused,
    onSquareTap = { square ->
      val from = selected
      if (from != null && board.legalMovesFrom(from).any { it.to == square }) {
        play(from, square)
      } else {
        selected = square.takeIf { board.pieceAt(it)?.color == board.sideToMove }
      }
    },
    onDragMove = ::play,
  )
  TextButton(
    onClick = {
      board = ChessBoard.fromFen(start)
      selected = null
      shown = null
      refused = null
      last = null
    },
  ) { Text("Start again") }
}
