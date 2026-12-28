package com.luminachess.coach.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.luminachess.coach.ai.DifficultyLevel
import com.luminachess.coach.ai.DifficultyLevels
import com.luminachess.coach.ai.MaiaEngine
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.GameStatus
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.coach.BeginnerCurriculum
import com.luminachess.coach.coach.BoardArrow
import com.luminachess.coach.coach.CoachFeedback
import com.luminachess.coach.coach.CoachingIntensity
import com.luminachess.coach.coach.CurriculumLesson
import com.luminachess.coach.coach.LessonProgress
import com.luminachess.coach.coach.MoveExplainer
import com.luminachess.coach.coach.MoveVerdict
import com.luminachess.coach.coach.ShadowColor
import com.luminachess.coach.coach.SquareHighlight
import com.luminachess.coach.ui.theme.BoardTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
  LEARN,
  PLAY,
  FREE_PLAY_SETUP,
  LOCAL_PVP,
}

enum class PlayMode {
  GUIDED_LESSON,
  FREE_PLAY,
  LOCAL_PVP,
}

data class GameSnapshot(
  val board: ChessBoard,
  val lastMove: Move?,
  val moveSan: String?,
  val whiteCaptures: List<PieceType>,
  val blackCaptures: List<PieceType>,
  val coachFeedback: CoachFeedback?,
)

data class LuminaUiState(
  val activeTab: AppTab = AppTab.LEARN,
  val playMode: PlayMode = PlayMode.GUIDED_LESSON,
  val board: ChessBoard = ChessBoard.initial(),
  val history: List<GameSnapshot> = emptyList(),
  val moveSanHistory: List<String> = emptyList(),
  val playerColor: PieceColor = PieceColor.WHITE,
  val boardFlipped: Boolean = false,
  val selectedSquare: Int? = null,
  val legalMovesForSelected: List<Move> = emptyList(),
  val pendingPromotion: Pair<Int, Int>? = null,
  val lastMove: Move? = null,
  val inspectedSquare: Int? = null,
  val whiteCaptures: List<PieceType> = emptyList(),
  val blackCaptures: List<PieceType> = emptyList(),
  val coachFeedback: CoachFeedback? = null,
  val spotlightDimEnabled: Boolean = true,
  val coachEnabled: Boolean = true,
  val coachingIntensity: CoachingIntensity = CoachingIntensity.FULL_GUIDE,
  val ccaRadarActive: Boolean = false,
  val ccaHighlights: List<SquareHighlight> = emptyList(),
  val ghostMoveActive: Move? = null,
  val ghostCaption: String? = null,
  val isAiThinking: Boolean = false,
  val maiaStatus: String = "Initializing Maia-3 23M...",
  val selectedLevel: DifficultyLevel = DifficultyLevels.byNumber(3),
  val activeChapter: CurriculumLesson? = BeginnerCurriculum.CHAPTERS.first(),
  val activeLessonDetail: CurriculumLesson? = null,
  val completedChapterIds: Set<String> = emptySet(),
  val boardTheme: BoardTheme = BoardTheme.WALNUT,
  // Local PvP options
  val pvpFaceToFace: Boolean = true,
  val pvpShowPostGameAnalysis: Boolean = false,
)

class ChessGameViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = application.getSharedPreferences("lumina_chess_prefs", Context.MODE_PRIVATE)
  private val maiaEngine = MaiaEngine(application.applicationContext)

  private val _uiState = MutableStateFlow(
    LuminaUiState(
      boardTheme = BoardTheme.byId(prefs.getString("board_theme", BoardTheme.WALNUT.id)),
      completedChapterIds = prefs.getStringSet(LessonProgress.COMPLETED_KEY, emptySet())?.toSet() ?: emptySet(),
    ),
  )
  val uiState: StateFlow<LuminaUiState> = _uiState.asStateFlow()

  private var aiJob: Job? = null
  private var ghostJob: Job? = null

  init {
    viewModelScope.launch(Dispatchers.IO) {
      maiaEngine.ensureInitialized()
      _uiState.update { it.copy(maiaStatus = maiaEngine.statusMessage) }
    }
  }

  fun selectTab(tab: AppTab) {
    stopGhost()
    if (tab == AppTab.LOCAL_PVP && _uiState.value.playMode != PlayMode.LOCAL_PVP) {
      startLocalPvp()
      return
    }
    _uiState.update { it.copy(activeTab = tab, activeLessonDetail = null) }
  }

  fun openLessonDetail(chapter: CurriculumLesson) {
    _uiState.update { it.copy(activeLessonDetail = chapter) }
  }

  fun closeLessonDetail() {
    _uiState.update { it.copy(activeLessonDetail = null) }
  }

  /** The learner reached the last step of a lesson. It is saved already; this brings the screen up to date. */
  fun completeLesson(chapterId: String) {
    if (chapterId !in _uiState.value.completedChapterIds) markChapterCompleted(chapterId)
  }

  fun setBoardTheme(theme: BoardTheme) {
    prefs.edit().putString("board_theme", theme.id).apply()
    _uiState.update { it.copy(boardTheme = theme) }
  }

  fun setCoachingIntensity(intensity: CoachingIntensity) {
    _uiState.update { it.copy(coachingIntensity = intensity) }
  }

  fun toggleSpotlightDim() {
    _uiState.update { it.copy(spotlightDimEnabled = !it.spotlightDimEnabled) }
  }

  fun toggleCoachEnabled() {
    _uiState.update { it.copy(coachEnabled = !it.coachEnabled) }
  }

  fun toggleBoardFlip() {
    _uiState.update { it.copy(boardFlipped = !it.boardFlipped) }
  }

  fun togglePvpFaceToFace() {
    _uiState.update { it.copy(pvpFaceToFace = !it.pvpFaceToFace) }
  }

  fun selectDifficultyLevel(level: DifficultyLevel) {
    _uiState.update { it.copy(selectedLevel = level) }
  }

  fun toggleCcaRadar() {
    val cur = _uiState.value
    val next = !cur.ccaRadarActive
    val highlights = if (next) computeCcaRadar(cur.board) else emptyList()
    _uiState.update { it.copy(ccaRadarActive = next, ccaHighlights = highlights) }
  }

  fun startGuidedChapter(chapter: CurriculumLesson, useDrillPosition: Boolean = false) {
    aiJob?.cancel()
    stopGhost()
    val startFen = if (useDrillPosition) chapter.realGameFen else ChessBoard.STARTING_FEN
    val board = ChessBoard.fromFen(startFen)
    val welcomeFeedback = CoachFeedback(
      verdict = MoveVerdict.LESSON_TIP,
      conceptTag = "Lesson ${chapter.chapterNumber}: ${chapter.conceptTag}",
      moveSan = chapter.title,
      evalLabel = "Ready",
      evalCpWhite = 0,
      explanation = if (useDrillPosition) chapter.realGameGoal else "Coached game against Maia-3 (about ${chapter.sparringElo.toInt()} Elo). Focus on the lesson \"${chapter.title}\". I'll point out good moves and mistakes as you play.",
      highlights = openingHighlights(board, startFen),
      arrows = emptyList(),
    )
    val humanColor = board.sideToMove
    _uiState.update {
      it.copy(
        activeTab = AppTab.PLAY,
        playMode = PlayMode.GUIDED_LESSON,
        activeChapter = chapter,
        activeLessonDetail = null,
        board = board,
        history = emptyList(),
        moveSanHistory = emptyList(),
        playerColor = humanColor,
        boardFlipped = humanColor == PieceColor.BLACK,
        selectedSquare = null,
        legalMovesForSelected = emptyList(),
        pendingPromotion = null,
        lastMove = null,
        inspectedSquare = null,
        whiteCaptures = emptyList(),
        blackCaptures = emptyList(),
        coachFeedback = welcomeFeedback,
        coachEnabled = true,
        ccaRadarActive = false,
        ccaHighlights = emptyList(),
        isAiThinking = false,
      )
    }
  }

  fun startFreePlay(
    level: DifficultyLevel,
    playAs: PieceColor,
    withLiveCoach: Boolean,
  ) {
    aiJob?.cancel()
    stopGhost()
    val board = ChessBoard.initial()
    val intro = if (withLiveCoach) {
      CoachFeedback(
        verdict = MoveVerdict.LESSON_TIP,
        conceptTag = "Level ${level.level} · ${level.name}",
        moveSan = "Maia-3 (${level.eloLabel})",
        evalLabel = "0.0 Even",
        evalCpWhite = 0,
        explanation = "Free Play started against ${level.name} (${level.eloLabel}). Live Coach is ON—make your move and I'll shadow-highlight great plays and mistakes!",
        highlights = emptyList(),
        arrows = emptyList(),
      )
    } else {
      null
    }

    _uiState.update {
      it.copy(
        activeTab = AppTab.PLAY,
        playMode = PlayMode.FREE_PLAY,
        selectedLevel = level,
        activeChapter = null,
        board = board,
        history = emptyList(),
        moveSanHistory = emptyList(),
        playerColor = playAs,
        boardFlipped = playAs == PieceColor.BLACK,
        selectedSquare = null,
        legalMovesForSelected = emptyList(),
        pendingPromotion = null,
        lastMove = null,
        inspectedSquare = null,
        whiteCaptures = emptyList(),
        blackCaptures = emptyList(),
        coachFeedback = intro,
        coachEnabled = withLiveCoach,
        ccaRadarActive = false,
        ccaHighlights = emptyList(),
        isAiThinking = false,
      )
    }

    if (playAs == PieceColor.BLACK) {
      triggerAiTurn()
    }
  }

  fun startLocalPvp() {
    aiJob?.cancel()
    stopGhost()
    val board = ChessBoard.initial()
    _uiState.update {
      it.copy(
        activeTab = AppTab.LOCAL_PVP,
        playMode = PlayMode.LOCAL_PVP,
        board = board,
        history = emptyList(),
        moveSanHistory = emptyList(),
        playerColor = PieceColor.WHITE,
        boardFlipped = false,
        selectedSquare = null,
        legalMovesForSelected = emptyList(),
        pendingPromotion = null,
        lastMove = null,
        inspectedSquare = null,
        whiteCaptures = emptyList(),
        blackCaptures = emptyList(),
        coachFeedback = null,
        ccaRadarActive = false,
        ccaHighlights = emptyList(),
        isAiThinking = false,
        pvpShowPostGameAnalysis = false,
      )
    }
  }

  fun onSquareTapped(sq: Int) {
    val st = _uiState.value
    if (st.isAiThinking || st.board.isGameOver()) return
    stopGhost()

    // Check if player is allowed to move on this turn
    if (st.playMode != PlayMode.LOCAL_PVP && st.board.sideToMove != st.playerColor) {
      _uiState.update { it.copy(inspectedSquare = sq) }
      return
    }

    // Check if tapping a legal target for already-selected square
    val currentSelected = st.selectedSquare
    if (currentSelected != null) {
      val matchingMoves = st.legalMovesForSelected.filter { it.to == sq }
      if (matchingMoves.isNotEmpty()) {
        if (matchingMoves.size > 1 && matchingMoves.any { it.promotion != null }) {
          _uiState.update { it.copy(pendingPromotion = currentSelected to sq) }
        } else {
          executeHumanMove(matchingMoves.first())
        }
        return
      }
    }

    // Selecting a friendly piece
    val tappedPiece = st.board.pieceAt(sq)
    if (tappedPiece != null && tappedPiece.color == st.board.sideToMove) {
      val legal = st.board.legalMovesFrom(sq)
      _uiState.update {
        it.copy(
          selectedSquare = sq,
          legalMovesForSelected = legal,
          inspectedSquare = sq,
        )
      }
    } else {
      _uiState.update {
        it.copy(
          selectedSquare = null,
          legalMovesForSelected = emptyList(),
          inspectedSquare = if (st.inspectedSquare == sq) null else sq,
        )
      }
    }
  }

  fun onDragMove(fromSq: Int, toSq: Int) {
    val st = _uiState.value
    if (st.isAiThinking || st.board.isGameOver()) return
    if (st.playMode != PlayMode.LOCAL_PVP && st.board.sideToMove != st.playerColor) return
    val legal = st.board.legalMovesFrom(fromSq).filter { it.to == toSq }
    if (legal.isEmpty()) return
    if (legal.size > 1 && legal.any { it.promotion != null }) {
      _uiState.update {
        it.copy(
          selectedSquare = fromSq,
          legalMovesForSelected = st.board.legalMovesFrom(fromSq),
          pendingPromotion = fromSq to toSq,
        )
      }
    } else {
      executeHumanMove(legal.first())
    }
  }

  fun confirmPromotion(pieceType: PieceType) {
    val st = _uiState.value
    val pair = st.pendingPromotion ?: return
    val move = st.board.legalMovesFrom(pair.first)
      .firstOrNull { it.to == pair.second && it.promotion == pieceType }
    _uiState.update { it.copy(pendingPromotion = null) }
    if (move != null) executeHumanMove(move)
  }

  fun cancelPromotion() {
    _uiState.update { it.copy(pendingPromotion = null) }
  }

  private fun executeHumanMove(move: Move) {
    val st = _uiState.value
    val boardBefore = st.board
    val san = boardBefore.toSan(move)
    val boardAfter = boardBefore.makeMove(move)

    val snapshot = GameSnapshot(
      board = boardBefore,
      lastMove = st.lastMove,
      moveSan = san,
      whiteCaptures = st.whiteCaptures,
      blackCaptures = st.blackCaptures,
      coachFeedback = st.coachFeedback,
    )

    val nextWhiteCaps = if (move.capturedPiece != null && boardBefore.sideToMove == PieceColor.WHITE) {
      st.whiteCaptures + move.capturedPiece.type
    } else st.whiteCaptures

    val nextBlackCaps = if (move.capturedPiece != null && boardBefore.sideToMove == PieceColor.BLACK) {
      st.blackCaptures + move.capturedPiece.type
    } else st.blackCaptures

    val shouldAnalyze = st.playMode != PlayMode.LOCAL_PVP &&
      st.coachEnabled &&
      st.coachingIntensity != CoachingIntensity.POST_GAME_ONLY

    _uiState.update {
      it.copy(
        board = boardAfter,
        history = it.history + snapshot,
        moveSanHistory = it.moveSanHistory + san,
        selectedSquare = null,
        legalMovesForSelected = emptyList(),
        pendingPromotion = null,
        lastMove = move,
        inspectedSquare = null,
        whiteCaptures = nextWhiteCaps,
        blackCaptures = nextBlackCaps,
        ccaHighlights = if (it.ccaRadarActive) computeCcaRadar(boardAfter) else emptyList(),
        ghostMoveActive = null,
        ghostCaption = null,
      )
    }

    // Mark chapter completed if user wins a guided game/drill!
    if (st.playMode == PlayMode.GUIDED_LESSON &&
      boardAfter.gameStatus() == GameStatus.CHECKMATE &&
      st.activeChapter != null
    ) {
      markChapterCompleted(st.activeChapter.id)
    }

    if (st.playMode == PlayMode.LOCAL_PVP) return

    aiJob?.cancel()
    aiJob = viewModelScope.launch {
      if (shouldAnalyze) {
        val feedback = withContext(Dispatchers.Default) {
          MoveExplainer.evaluateAndExplain(
            boardBefore = boardBefore,
            playedMove = move,
            boardAfter = boardAfter,
            moveSan = san,
            chapterFocusTag = st.activeChapter?.conceptTag,
          )
        }
        val showFeedback = when (st.coachingIntensity) {
          CoachingIntensity.FULL_GUIDE -> true
          CoachingIntensity.SMART_COACH -> feedback.verdict != MoveVerdict.GOOD
          CoachingIntensity.POST_GAME_ONLY -> false
        }
        if (showFeedback) {
          _uiState.update { it.copy(coachFeedback = feedback) }
        }
      }

      if (!boardAfter.isGameOver()) {
        // Give user a short visual beat to see their move & highlight before Maia replies
        delay(360L)
        triggerAiTurn()
      }
    }
  }

  private fun triggerAiTurn() {
    val currentBoard = _uiState.value.board
    if (currentBoard.isGameOver()) return

    _uiState.update { it.copy(isAiThinking = true) }

    aiJob = viewModelScope.launch {
      val st = _uiState.value
      val prediction = withContext(Dispatchers.Default) {
        if (st.playMode == PlayMode.GUIDED_LESSON && st.activeChapter != null) {
          maiaEngine.predictMove(
            board = currentBoard,
            selfElo = st.activeChapter.sparringElo,
            oppoElo = st.activeChapter.sparringElo,
            temperature = st.activeChapter.sparringTemp,
            topP = 0.85f,
          )
        } else {
          maiaEngine.chooseMoveForLevel(currentBoard, st.selectedLevel)
        }
      }

      if (prediction == null) {
        _uiState.update { it.copy(isAiThinking = false) }
        return@launch
      }

      val aiMove = prediction.chosenMove
      val san = currentBoard.toSan(aiMove)
      val nextBoard = currentBoard.makeMove(aiMove)

      val snapshot = GameSnapshot(
        board = currentBoard,
        lastMove = st.lastMove,
        moveSan = san,
        whiteCaptures = st.whiteCaptures,
        blackCaptures = st.blackCaptures,
        coachFeedback = st.coachFeedback,
      )

      val nextWhiteCaps = if (aiMove.capturedPiece != null && currentBoard.sideToMove == PieceColor.WHITE) {
        st.whiteCaptures + aiMove.capturedPiece.type
      } else st.whiteCaptures

      val nextBlackCaps = if (aiMove.capturedPiece != null && currentBoard.sideToMove == PieceColor.BLACK) {
        st.blackCaptures + aiMove.capturedPiece.type
      } else st.blackCaptures

      _uiState.update {
        it.copy(
          board = nextBoard,
          history = it.history + snapshot,
          moveSanHistory = it.moveSanHistory + san,
          lastMove = aiMove,
          whiteCaptures = nextWhiteCaps,
          blackCaptures = nextBlackCaps,
          isAiThinking = false,
          maiaStatus = maiaEngine.statusMessage,
          ccaHighlights = if (it.ccaRadarActive) computeCcaRadar(nextBoard) else emptyList(),
        )
      }
    }
  }

  fun requestHint() {
    val st = _uiState.value
    if (st.isAiThinking || st.board.isGameOver()) return
    stopGhost()
    viewModelScope.launch {
      val hint = withContext(Dispatchers.Default) {
        MoveExplainer.buildHint(st.board)
      }
      if (hint != null) {
        _uiState.update { it.copy(coachFeedback = hint, coachEnabled = true) }
      }
    }
  }

  fun playSeeWhyAnimation() {
    val st = _uiState.value
    val feedback = st.coachFeedback ?: return
    val steps = feedback.ghostSteps
    if (steps.isEmpty()) {
      // If there's a betterMove, animate that!
      val alt = feedback.betterMove ?: return
      startGhostAnimation(listOf(alt to "Suggested strong move: ${SquareUtil.toAlgebraic(alt.from)} → ${SquareUtil.toAlgebraic(alt.to)}"))
      return
    }
    startGhostAnimation(steps.map { it.move to it.caption })
  }

  private fun startGhostAnimation(steps: List<Pair<Move, String>>) {
    stopGhost()
    ghostJob = viewModelScope.launch {
      for ((mv, cap) in steps) {
        _uiState.update { it.copy(ghostMoveActive = mv, ghostCaption = cap) }
        delay(1750L)
      }
      _uiState.update { it.copy(ghostMoveActive = null, ghostCaption = null) }
    }
  }

  fun stopGhost() {
    ghostJob?.cancel()
    ghostJob = null
    if (_uiState.value.ghostMoveActive != null) {
      _uiState.update { it.copy(ghostMoveActive = null, ghostCaption = null) }
    }
  }

  /**
   * Undoes the last full turn in AI games (so the user can immediately 'Try Again')
   * or the last single half-move in Local PvP.
   */
  fun undoMove() {
    aiJob?.cancel()
    stopGhost()
    val st = _uiState.value
    if (st.history.isEmpty()) return

    val targetIndex = if (st.playMode == PlayMode.LOCAL_PVP) {
      st.history.lastIndex
    } else {
      // Step back to the most recent turn where it was the player's turn to move
      var idx = st.history.lastIndex
      while (idx > 0 && st.history[idx].board.sideToMove != st.playerColor) {
        idx--
      }
      idx
    }

    val snap = st.history[targetIndex]
    _uiState.update {
      it.copy(
        board = snap.board,
        history = st.history.take(targetIndex),
        moveSanHistory = st.moveSanHistory.take(targetIndex),
        lastMove = snap.lastMove,
        whiteCaptures = snap.whiteCaptures,
        blackCaptures = snap.blackCaptures,
        coachFeedback = snap.coachFeedback,
        selectedSquare = null,
        legalMovesForSelected = emptyList(),
        pendingPromotion = null,
        isAiThinking = false,
        ccaHighlights = if (it.ccaRadarActive) computeCcaRadar(snap.board) else emptyList(),
      )
    }
  }

  fun dismissCoachOverlay() {
    stopGhost()
    _uiState.update { it.copy(coachFeedback = null) }
  }

  private fun computeCcaRadar(board: ChessBoard): List<SquareHighlight> {
    val result = ArrayList<SquareHighlight>()
    val myColor = board.sideToMove
    val oppColor = myColor.opposite()

    // Highlight my hanging pieces in Crimson
    for (sq in board.findHangingPieces(myColor)) {
      result.add(SquareHighlight(sq, ShadowColor.CRIMSON, "${SquareUtil.toAlgebraic(sq)}: Protect!"))
    }
    // Highlight opponent's hanging pieces in Emerald (free captures!)
    for (sq in board.findHangingPieces(oppColor)) {
      result.add(SquareHighlight(sq, ShadowColor.EMERALD, "${SquareUtil.toAlgebraic(sq)}: Free Capture!"))
    }
    return result
  }

  /**
   * What to light up when a coached game starts: the centre on the opening position, and otherwise any piece
   * that is free to take or needs protecting.
   */
  private fun openingHighlights(board: ChessBoard, fen: String): List<SquareHighlight> =
    if (fen == ChessBoard.STARTING_FEN) {
      SquareUtil.CENTER_SQUARES.map {
        SquareHighlight(it, ShadowColor.AMBER, "${SquareUtil.toAlgebraic(it)}: Center")
      }
    } else {
      computeCcaRadar(board)
    }

  private fun markChapterCompleted(chapterId: String) {
    // The lesson screens write this set too, so what is stored is added to, never replaced.
    val stored = prefs.getStringSet(LessonProgress.COMPLETED_KEY, null).orEmpty()
    val nextSet = stored + _uiState.value.completedChapterIds + chapterId
    prefs.edit().putStringSet(LessonProgress.COMPLETED_KEY, nextSet).apply()
    _uiState.update { it.copy(completedChapterIds = nextSet) }
  }

  override fun onCleared() {
    super.onCleared()
    maiaEngine.close()
  }
}
