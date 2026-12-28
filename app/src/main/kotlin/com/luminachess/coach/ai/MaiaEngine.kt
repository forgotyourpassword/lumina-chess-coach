package com.luminachess.coach.ai

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.util.Log
import com.luminachess.coach.chess.ChessBoard
import com.luminachess.coach.chess.Move
import com.luminachess.coach.chess.PieceColor
import com.luminachess.coach.chess.PieceType
import com.luminachess.coach.chess.SquareUtil
import com.luminachess.coach.chess.TacticalEngine
import java.io.File
import java.nio.FloatBuffer
import kotlin.math.exp
import kotlin.random.Random

data class MaiaMoveCandidate(
  val move: Move,
  val probability: Float,
)

data class MaiaPrediction(
  val chosenMove: Move,
  val topMoves: List<MaiaMoveCandidate>,
  val winProb: Float,
  val drawProb: Float,
  val lossProb: Float,
  val usedNeuralModel: Boolean,
)

/**
 * Exact Maia-3 (ICLR 2026 Chessformer) 4,352-move vocabulary & board tokenizer.
 * Matches CSSLab/maia3 & bqrio/maia3-onnx bit-for-bit.
 */
object Maia3Codec {
  const val VOCAB_SIZE = 4352

  val moveToIndex: Map<String, Int> by lazy {
    val map = HashMap<String, Int>(VOCAB_SIZE * 2)
    var idx = 0
    for (rank in 0..7) {
      for (file in 0..7) {
        val fromAlg = SquareUtil.toAlgebraic(SquareUtil.of(file, rank))
        for (targetRank in 0..7) {
          for (targetFile in 0..7) {
            val toAlg = SquareUtil.toAlgebraic(SquareUtil.of(targetFile, targetRank))
            map[fromAlg + toAlg] = idx++
          }
        }
      }
    }
    val promos = charArrayOf('q', 'r', 'b', 'n')
    for (fileFrom in SquareUtil.FILES) {
      for (fileTo in SquareUtil.FILES) {
        for (p in promos) {
          map["${fileFrom}7${fileTo}8$p"] = idx++
        }
      }
    }
    map
  }

  /**
   * Produces a [1, 64, 12] float32 buffer in side-to-move perspective.
   * When Black is to move, ranks are mirrored (0<->7) and colors are swapped.
   */
  fun tokenizeBoard(board: ChessBoard): FloatArray {
    val tokens = FloatArray(64 * 12)
    val mirror = board.sideToMove == PieceColor.BLACK

    for (sq in 0..63) {
      val piece = board.pieceAt(sq) ?: continue
      val outSq = if (mirror) SquareUtil.mirrorRank(sq) else sq
      val effectiveColor = if (mirror) piece.color.opposite() else piece.color
      val pieceOffset = when (piece.type) {
        PieceType.PAWN -> 0
        PieceType.KNIGHT -> 1
        PieceType.BISHOP -> 2
        PieceType.ROOK -> 3
        PieceType.QUEEN -> 4
        PieceType.KING -> 5
      }
      val channel = pieceOffset + if (effectiveColor == PieceColor.BLACK) 6 else 0
      tokens[outSq * 12 + channel] = 1.0f
    }
    return tokens
  }

  fun legalMoveToVocabIndex(move: Move, sideToMove: PieceColor): Int {
    val uci = if (sideToMove == PieceColor.WHITE) move.toUci() else SquareUtil.mirrorUci(move.toUci())
    return moveToIndex[uci] ?: -1
  }
}

/**
 * On-device Maia-3 23M FP16 ONNX engine powered by ONNX Runtime Android.
 * Falls back gracefully to calibrated TacticalEngine if the session is still initializing.
 */
class MaiaEngine(private val context: Context) {
  companion object {
    private const val TAG = "MaiaEngine"
    private const val MODEL_ASSET_NAME = "maia3-23m.fp16.onnx"
  }

  @Volatile
  private var ortEnv: OrtEnvironment? = null

  @Volatile
  private var ortSession: OrtSession? = null

  @Volatile
  var isLoaded: Boolean = false
    private set

  @Volatile
  var statusMessage: String = "Loading Maia-3 23M..."
    private set

  private val initLock = Any()

  fun ensureInitialized() {
    if (isLoaded) return
    synchronized(initLock) {
      if (isLoaded) return
      try {
        statusMessage = "Preparing Maia-3 23M neural model..."
        val modelFile = File(context.filesDir, MODEL_ASSET_NAME)
        val assetFdSize = runCatching {
          context.assets.openFd(MODEL_ASSET_NAME).use { it.length }
        }.getOrDefault(-1L)

        if (!modelFile.exists() || (assetFdSize > 0 && modelFile.length() != assetFdSize)) {
          context.assets.open(MODEL_ASSET_NAME).use { input ->
            modelFile.outputStream().use { output ->
              input.copyTo(output, bufferSize = 64 * 1024)
            }
          }
        }

        val env = OrtEnvironment.getEnvironment()
        val opts = OrtSession.SessionOptions().apply {
          // CRITICAL: Required by bqrio/maia3-onnx to avoid ORT SimplifiedLayerNormFusion fp16 bug
          setOptimizationLevel(OrtSession.SessionOptions.OptLevel.BASIC_OPT)
          setIntraOpNumThreads(4)
        }
        ortSession = env.createSession(modelFile.absolutePath, opts)
        ortEnv = env
        isLoaded = true
        statusMessage = "Maia-3 23M Active (Offline)"
        Log.i(TAG, "Maia-3 23M ONNX loaded successfully from ${modelFile.absolutePath}")
      } catch (t: Throwable) {
        Log.e(TAG, "Failed to initialize Maia-3 ONNX; using tactical fallback", t)
        statusMessage = "Tactical Engine Mode"
        isLoaded = false
      }
    }
  }

  fun predictMove(
    board: ChessBoard,
    selfElo: Float,
    oppoElo: Float,
    temperature: Float,
    topP: Float,
  ): MaiaPrediction? {
    val legalMoves = board.generateLegalMoves()
    if (legalMoves.isEmpty()) return null
    if (legalMoves.size == 1) {
      return MaiaPrediction(legalMoves[0], listOf(MaiaMoveCandidate(legalMoves[0], 1f)), 0.33f, 0.34f, 0.33f, isLoaded)
    }

    if (!isLoaded) ensureInitialized()
    val env = ortEnv
    val session = ortSession
    if (env == null || session == null) {
      return fallbackPrediction(board, selfElo)
    }

    return try {
      val tokenData = Maia3Codec.tokenizeBoard(board)
      val tokensTensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(tokenData), longArrayOf(1L, 64L, 12L))
      val selfTensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(floatArrayOf(selfElo)), longArrayOf(1L))
      val oppoTensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(floatArrayOf(oppoElo)), longArrayOf(1L))

      val inputs = mapOf(
        "tokens" to tokensTensor,
        "elo_self" to selfTensor,
        "elo_oppo" to oppoTensor,
      )

      session.run(inputs).use { results ->
        @Suppress("UNCHECKED_CAST")
        val moveLogits = (results[0].value as Array<FloatArray>)[0]

        @Suppress("UNCHECKED_CAST")
        val valueLogits = (results[1].value as Array<FloatArray>)[0]

        val wdlProbs = softmax(valueLogits)
        val lossProb = wdlProbs[0]
        val drawProb = wdlProbs[1]
        val winProb = wdlProbs[2]

        val scoredLegal = legalMoves.map { mv ->
          val idx = Maia3Codec.legalMoveToVocabIndex(mv, board.sideToMove)
          val logit = if (idx in moveLogits.indices) moveLogits[idx] else -100f
          mv to logit
        }.sortedByDescending { it.second }

        val rawProbs = softmax(scoredLegal.map { it.second }.toFloatArray())
        val topCandidates = scoredLegal.take(5).mapIndexed { i, pair ->
          MaiaMoveCandidate(pair.first, rawProbs[i])
        }

        val chosen = sampleMove(scoredLegal, temperature, topP)
        MaiaPrediction(
          chosenMove = chosen,
          topMoves = topCandidates,
          winProb = winProb,
          drawProb = drawProb,
          lossProb = lossProb,
          usedNeuralModel = true,
        )
      }.also {
        tokensTensor.close()
        selfTensor.close()
        oppoTensor.close()
      }
    } catch (t: Throwable) {
      Log.e(TAG, "Maia-3 inference failed; using fallback", t)
      fallbackPrediction(board, selfElo)
    }
  }

  /**
   * Selects a move for the given 1..10 Free Play difficulty level, combining
   * Maia-3 human-like move alignment with tactical search on top levels.
   */
  fun chooseMoveForLevel(board: ChessBoard, level: DifficultyLevel): MaiaPrediction? {
    val legal = board.generateLegalMoves()
    if (legal.isEmpty()) return null

    // Level 10 ("Grandmaster Core"): combine Maia-3 2600 intuition with deep tactical search
    if (level.level == 10) {
      val tactical = TacticalEngine.analyzeTopMoves(board, depth = 4, multiPv = 2, maxMillis = 450L)
      val maia = predictMove(board, selfElo = 2600f, oppoElo = 2600f, temperature = 0.0f, topP = 1.0f)
      val bestTactical = tactical.firstOrNull()
      if (bestTactical != null) {
        val chosen = if (maia != null && bestTactical.scoreCp < 20000) {
          // If Maia's top move is tactically sound (within 40cp of best tactical move), prefer Maia's natural style
          val maiaMoveScore = TacticalEngine.analyzeTopMoves(board.makeMove(maia.chosenMove), depth = 2, multiPv = 1, maxMillis = 80L)
            .firstOrNull()?.let { -it.scoreCp } ?: -9999
          if (bestTactical.scoreCp - maiaMoveScore <= 45) maia.chosenMove else bestTactical.move
        } else {
          bestTactical.move
        }
        return MaiaPrediction(
          chosenMove = chosen,
          topMoves = maia?.topMoves ?: listOf(MaiaMoveCandidate(chosen, 1f)),
          winProb = maia?.winProb ?: 0.5f,
          drawProb = maia?.drawProb ?: 0.25f,
          lossProb = maia?.lossProb ?: 0.25f,
          usedNeuralModel = maia?.usedNeuralModel ?: false,
        )
      }
    }

    // Levels 1..9: Maia-3 conditioned directly on target human Elo with level-appropriate temperature
    val prediction = predictMove(
      board = board,
      selfElo = level.maiaElo,
      oppoElo = level.maiaElo,
      temperature = level.temperature,
      topP = level.topP,
    )

    // Level 9 safety check: prevent rare 1-move tactical blunders
    if (level.level == 9 && prediction != null) {
      val bestTac = TacticalEngine.analyzeTopMoves(board, depth = 3, multiPv = 1, maxMillis = 250L).firstOrNull()
      if (bestTac != null) {
        val afterMaia = TacticalEngine.analyzeTopMoves(board.makeMove(prediction.chosenMove), depth = 2, multiPv = 1, maxMillis = 80L)
          .firstOrNull()?.let { -it.scoreCp } ?: 0
        if (bestTac.scoreCp - afterMaia > 180) {
          return prediction.copy(chosenMove = bestTac.move)
        }
      }
    }

    return prediction
  }

  private fun sampleMove(
    scoredLegal: List<Pair<Move, Float>>,
    temperature: Float,
    topP: Float,
  ): Move {
    if (temperature <= 0.05f) return scoredLegal.first().first

    val scaled = FloatArray(scoredLegal.size) { i -> scoredLegal[i].second / temperature }
    val probs = softmax(scaled)

    // Nucleus (Top-P) filtering
    var cum = 0f
    val kept = ArrayList<Pair<Move, Float>>()
    for (i in scoredLegal.indices) {
      kept.add(scoredLegal[i].first to probs[i])
      cum += probs[i]
      if (cum >= topP && kept.isNotEmpty()) break
    }

    val total = kept.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(1e-6f)
    var r = Random.nextFloat() * total
    for ((mv, p) in kept) {
      r -= p
      if (r <= 0f) return mv
    }
    return kept.first().first
  }

  private fun softmax(logits: FloatArray): FloatArray {
    if (logits.isEmpty()) return FloatArray(0)
    val max = logits.max()
    val exps = FloatArray(logits.size)
    var sum = 0.0
    for (i in logits.indices) {
      val v = exp((logits[i] - max).toDouble())
      exps[i] = v.toFloat()
      sum += v
    }
    val inv = (1.0 / sum.coerceAtLeast(1e-9)).toFloat()
    for (i in exps.indices) exps[i] *= inv
    return exps
  }

  private fun fallbackPrediction(board: ChessBoard, targetElo: Float): MaiaPrediction? {
    val lines = TacticalEngine.analyzeTopMoves(board, depth = 3, multiPv = 5, maxMillis = 180L)
    if (lines.isEmpty()) return null
    val pickIdx = when {
      targetElo < 700 -> Random.nextInt(lines.size)
      targetElo < 1100 -> Random.nextInt(minOf(3, lines.size))
      targetElo < 1500 -> Random.nextInt(minOf(2, lines.size))
      else -> 0
    }
    val chosen = lines[pickIdx].move
    return MaiaPrediction(
      chosenMove = chosen,
      topMoves = lines.mapIndexed { idx, l -> MaiaMoveCandidate(l.move, 1f / (idx + 1)) },
      winProb = 0.45f,
      drawProb = 0.15f,
      lossProb = 0.40f,
      usedNeuralModel = false,
    )
  }

  fun close() {
    runCatching { ortSession?.close() }
    ortSession = null
    isLoaded = false
  }
}
