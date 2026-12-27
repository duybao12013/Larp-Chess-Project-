package com.example.chess

import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object ChessAiAndAnalyzer {

    private val pawnPst = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5,  5, 10, 27, 27, 10,  5,  5,
        0,  0,  0, 24, 24,  0,  0,  0,
        5, -5,-10,  0,  0,-10, -5,  5,
        5, 10, 10,-20,-20, 10, 10,  5,
        0,  0,  0,  0,  0,  0,  0,  0
    )

    private val knightPst = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -30,  0, 10, 15, 15, 10,  0,-30,
        -30,  5, 15, 20, 20, 15,  5,-30,
        -30,  0, 15, 20, 20, 15,  0,-30,
        -30,  5, 10, 15, 15, 10,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )

    private val bishopPst = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5, 10, 10,  5,  0,-10,
        -10,  5,  5, 10, 10,  5,  5,-10,
        -10,  0, 10, 10, 10, 10,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  5,  0,  0,  0,  0,  5,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )

    private val rookPst = intArrayOf(
        0,  0,  0,  0,  0,  0,  0,  0,
        5, 10, 10, 10, 10, 10, 10,  5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        0,  0,  0,  5,  5,  0,  0,  0
    )

    private val queenPst = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
        -5,  0,  5,  5,  5,  5,  0, -5,
        0,  0,  5,  5,  5,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )

    private val kingPst = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
        20, 20,  0,  0,  0,  0, 20, 20,
        20, 30, 10,  0,  0, 10, 30, 20
    )

    /** Evaluation from White's perspective in centipawns. */
    fun evaluateBoard(state: BoardState): Int {
        var score = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c] ?: continue
                val idx = if (p.color == PieceColor.WHITE) r * 8 + c else (7 - r) * 8 + c
                val pst = when (p.type) {
                    PieceType.PAWN -> pawnPst[idx]
                    PieceType.KNIGHT -> knightPst[idx]
                    PieceType.BISHOP -> bishopPst[idx]
                    PieceType.ROOK -> rookPst[idx]
                    PieceType.QUEEN -> queenPst[idx]
                    PieceType.KING -> kingPst[idx]
                }
                val pieceScore = p.type.value + pst
                score += if (p.color == PieceColor.WHITE) pieceScore else -pieceScore
            }
        }
        return score
    }

    private fun orderMoves(state: BoardState, moves: List<ChessMove>): List<ChessMove> =
        moves.sortedByDescending { move ->
            var s = 0
            if (move.isCapture) {
                val victim = state.pieceAt(move.to)?.type?.value ?: 100
                val attacker = state.pieceAt(move.from)?.type?.value ?: 100
                s += 10 * victim - attacker
            }
            if (move.promotion != null) s += move.promotion.value
            if (move.isCastleKingSide || move.isCastleQueenSide) s += 60
            s
        }

    private fun negamax(state: BoardState, depth: Int, alphaInit: Int, beta: Int, qDepth: Int = 4): Int {
        if (depth <= 0) return quiescence(state, alphaInit, beta, qDepth)
        var alpha = alphaInit
        var best = -30000
        var anyLegal = false
        // Pseudo-legal moves checked after applying: each move is applied once.
        for (move in orderMoves(state, ChessEngine.generatePseudoMoves(state))) {
            val next = ChessEngine.applyMove(state, move)
            if (ChessEngine.isInCheck(next, state.turn)) continue
            anyLegal = true
            val score = -negamax(next, depth - 1, -beta, -alpha, qDepth)
            if (score > best) best = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        if (!anyLegal) return if (ChessEngine.isInCheck(state, state.turn)) -29000 - depth else 0
        return best
    }

    /** Plays out captures so a half-finished exchange is not scored as won material. */
    private fun quiescence(state: BoardState, alphaInit: Int, beta: Int, depth: Int): Int {
        val raw = evaluateBoard(state)
        val standPat = if (state.turn == PieceColor.WHITE) raw else -raw
        if (standPat >= beta || depth == 0) return standPat
        var alpha = maxOf(alphaInit, standPat)
        for (move in orderMoves(state, ChessEngine.generatePseudoMoves(state).filter { it.isCapture })) {
            val next = ChessEngine.applyMove(state, move)
            if (ChessEngine.isInCheck(next, state.turn)) continue
            val score = -quiescence(next, -beta, -alpha, depth - 1)
            if (score >= beta) return score
            if (score > alpha) alpha = score
        }
        return alpha
    }

    fun pickBestMove(state: BoardState, difficulty: AiDifficulty): ChessMove? {
        val legal = ChessEngine.generateLegalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()

        val scored = orderMoves(state, legal).map { move ->
            val next = ChessEngine.applyMove(state, move)
            val rawScore = -negamax(next, difficulty.depth - 1, -30000, 30000, qDepth = 0)
            val jitter = if (difficulty.jitterCp > 0) Random.nextInt(-difficulty.jitterCp, difficulty.jitterCp + 1) else 0
            move to (rawScore + jitter)
        }.sortedByDescending { it.second }

        return scored.firstOrNull()?.first
    }

    /** Picks a move shaped by a BotProfile's Elo strength and playstyle bonuses. */
    fun pickBestMoveForBot(state: BoardState, bot: BotProfile): ChessMove? {
        val legal = ChessEngine.generateLegalMoves(state)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal.first()

        val scored = orderMoves(state, legal).map { move ->
            val next = ChessEngine.applyMove(state, move)
            val rawScore = -negamax(next, bot.depth - 1, -30000, 30000, qDepth = 0)
            var styleBonus = 0
            if (move.isCapture) styleBonus += bot.style.captureBonus
            if (move.to.row in 2..5 && move.to.col in 2..5) styleBonus += bot.style.centerBonus
            if (bot.style == BotStyle.AGGRESSIVE && ChessEngine.isInCheck(next, next.turn)) styleBonus += 45
            val jitter = if (bot.jitterCp > 0) Random.nextInt(-bot.jitterCp, bot.jitterCp + 1) else 0
            move to (rawScore + styleBonus + jitter)
        }.sortedByDescending { it.second }

        return scored.firstOrNull()?.first
    }

    /** Lightweight evaluation of a single played move for live sideline coaching. */
    fun evaluateSingleMove(before: BoardState, move: ChessMove): Pair<MoveClassification, String?> {
        val playedBy = before.turn
        val (bestMove, bestWhiteEval) = findBestMoveAndEval(before, depth = 2)
        val bestSan = bestMove?.let { ChessEngine.toSan(before, it) }

        val after = ChessEngine.applyMove(before, move)
        val evalAfterRaw = evaluateBoard(after)
        val (_, evalAfterWhite) = findBestMoveAndEval(after, depth = 1)
        val combinedAfter = if (abs(evalAfterWhite) > 20000) evalAfterWhite else (evalAfterRaw + evalAfterWhite) / 2

        val advBefore = if (playedBy == PieceColor.WHITE) bestWhiteEval else -bestWhiteEval
        val advAfter = if (playedBy == PieceColor.WHITE) combinedAfter else -combinedAfter
        val cpLoss = max(0, advBefore - advAfter)

        val isSac = isMaterialSacrifice(before, move, combinedAfter, playedBy)
        val classification = when {
            bestMove != null && move.toUci() == bestMove.toUci() && isSac -> MoveClassification.BRILLIANT
            cpLoss <= 22 || (bestMove != null && move.toUci() == bestMove.toUci()) -> MoveClassification.BEST
            cpLoss <= 70 -> MoveClassification.GOOD
            cpLoss <= 150 -> MoveClassification.INACCURACY
            cpLoss <= 285 -> MoveClassification.MISTAKE
            else -> MoveClassification.BLUNDER
        }
        return classification to if (classification == MoveClassification.BEST || classification == MoveClassification.BRILLIANT) null else bestSan
    }

    fun findBestMoveAndEval(state: BoardState, depth: Int = 2): Pair<ChessMove?, Int> {
        val legal = ChessEngine.generateLegalMoves(state)
        if (legal.isEmpty()) {
            val eval = if (ChessEngine.isInCheck(state, state.turn)) {
                if (state.turn == PieceColor.WHITE) -29000 else 29000
            } else 0
            return null to eval
        }
        var bestMove: ChessMove? = null
        var bestScore = -30000
        for (move in orderMoves(state, legal)) {
            val next = ChessEngine.applyMove(state, move)
            val score = -negamax(next, depth - 1, -30000, -bestScore)
            if (score > bestScore) {
                bestScore = score
                bestMove = move
            }
        }
        val whitePerspective = if (state.turn == PieceColor.WHITE) bestScore else -bestScore
        return bestMove to whitePerspective
    }

    fun analyzeMovesSan(movesSan: List<String>, startFen: String = ChessEngine.START_FEN): GameAnalysisResult {
        val states = mutableListOf(ChessEngine.fromFen(startFen))
        val played = mutableListOf<Pair<String, ChessMove>>()
        for (rawSan in movesSan) {
            val clean = rawSan.trim()
            if (clean.isEmpty()) continue
            val move = findMoveBySan(states.last(), clean) ?: break
            played.add(clean to move)
            states.add(ChessEngine.applyMove(states.last(), move))
        }

        // Each position is searched once, spread over the phone's CPU cores.
        val pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors().coerceIn(1, 6))
        val evals = try {
            pool.invokeAll(states.map { s -> Callable { findBestMoveAndEval(s, depth = 3) } }).map { it.get() }
        } finally {
            pool.shutdown()
        }

        val evaluated = mutableListOf<EvaluatedMove>()
        var whiteLossSum = 0
        var blackLossSum = 0
        var whiteMoves = 0
        var blackMoves = 0

        for ((index, entry) in played.withIndex()) {
            val (clean, move) = entry
            val state = states[index]
            val next = states[index + 1]
            val fenBefore = ChessEngine.toFen(state)
            val fenAfter = ChessEngine.toFen(next)
            val playedBy = state.turn
            val (bestMove, bestWhiteEval) = evals[index]
            val bestSan = bestMove?.let { ChessEngine.toSan(state, it) }
            val combinedAfter = evals[index + 1].second

            val playedAdvantageBefore = if (playedBy == PieceColor.WHITE) bestWhiteEval else -bestWhiteEval
            val playedAdvantageAfter = if (playedBy == PieceColor.WHITE) combinedAfter else -combinedAfter
            val cpLoss = if (bestMove != null && move.toUci() == bestMove.toUci()) 0
                else max(0, playedAdvantageBefore - playedAdvantageAfter)

            val isSacrifice = isMaterialSacrifice(state, move, combinedAfter, playedBy)
            val classification = when {
                bestMove != null && move.toUci() == bestMove.toUci() && isSacrifice -> MoveClassification.BRILLIANT
                cpLoss <= 20 || (bestMove != null && move.toUci() == bestMove.toUci()) -> MoveClassification.BEST
                cpLoss <= 65 -> MoveClassification.GOOD
                cpLoss <= 145 -> MoveClassification.INACCURACY
                cpLoss <= 280 -> MoveClassification.MISTAKE
                else -> MoveClassification.BLUNDER
            }

            if (playedBy == PieceColor.WHITE) {
                whiteMoves++
                whiteLossSum += min(cpLoss, 500)
            } else {
                blackMoves++
                blackLossSum += min(cpLoss, 500)
            }

            evaluated.add(
                EvaluatedMove(
                    moveIndex = index,
                    san = clean,
                    uci = move.toUci(),
                    fenBefore = fenBefore,
                    fenAfter = fenAfter,
                    playedBy = playedBy,
                    evalBeforeCp = bestWhiteEval,
                    evalAfterCp = combinedAfter,
                    cpLoss = cpLoss,
                    classification = classification,
                    bestMoveUci = bestMove?.toUci(),
                    bestMoveSan = bestSan
                )
            )
        }

        val accW = if (whiteMoves == 0) 100 else (100 - (whiteLossSum / whiteMoves) / 4.2).toInt().coerceIn(22, 99)
        val accB = if (blackMoves == 0) 100 else (100 - (blackLossSum / blackMoves) / 4.2).toInt().coerceIn(22, 99)

        return GameAnalysisResult(
            moves = evaluated,
            accuracyWhite = accW,
            accuracyBlack = accB,
            brilliantCount = evaluated.count { it.classification == MoveClassification.BRILLIANT },
            bestCount = evaluated.count { it.classification == MoveClassification.BEST },
            inaccuracyCount = evaluated.count { it.classification == MoveClassification.INACCURACY },
            mistakeCount = evaluated.count { it.classification == MoveClassification.MISTAKE },
            blunderCount = evaluated.count { it.classification == MoveClassification.BLUNDER }
        )
    }

    private fun isMaterialSacrifice(
        before: BoardState,
        move: ChessMove,
        evalAfterWhite: Int,
        playedBy: PieceColor
    ): Boolean {
        val moving = before.pieceAt(move.from) ?: return false
        if (moving.type == PieceType.PAWN || moving.type == PieceType.KING) return false
        val captured = before.pieceAt(move.to)?.type?.value ?: 0
        if (moving.type.value <= captured + 100) return false
        val after = ChessEngine.applyMove(before, move)
        val isAttacked = ChessEngine.isSquareAttacked(after, move.to, playedBy.opposite())
        val winning = if (playedBy == PieceColor.WHITE) evalAfterWhite > 120 else evalAfterWhite < -120
        return isAttacked && winning
    }

    fun findMoveBySan(state: BoardState, san: String): ChessMove? {
        val stripped = san.replace("+", "").replace("#", "").replace("!", "").replace("?", "")
        val legal = ChessEngine.generateLegalMoves(state)
        return legal.firstOrNull { move ->
            val candidate = ChessEngine.toSan(state, move).replace("+", "").replace("#", "")
            candidate == stripped || move.toUci() == stripped
        }
    }

    /** Formats centipawn evaluation for UI bar (+1.4, M2, -0.8). */
    fun formatEval(cp: Int): String {
        if (abs(cp) >= 20000) {
            return if (cp > 0) "+M" else "-M"
        }
        val pawns = cp / 100.0
        return if (pawns >= 0) "+%.1f".format(pawns) else "%.1f".format(pawns)
    }

    /** Maps centipawn score to [0..1] White share for evaluation bar. */
    fun evalToWhiteFraction(cp: Int): Float {
        if (cp >= 20000) return 0.98f
        if (cp <= -20000) return 0.02f
        val clamped = cp.coerceIn(-1000, 1000)
        return (0.5f + clamped / 2200f).coerceIn(0.05f, 0.95f)
    }
}
