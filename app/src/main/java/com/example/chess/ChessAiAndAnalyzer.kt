package com.example.chess

import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/** How a bot of a given rating thinks: how far ahead, for how long and how often it slips. */
internal data class BotStrength(
    /** Plies to look ahead. A fraction is the chance of looking one further on a given move. */
    val depth: Double,
    val timeMs: Long,
    /** Random amount added to or taken from each move's score, in centipawns. */
    val noiseCp: Int,
    /** Chance of playing any legal move without a second thought. */
    val slipChance: Double,
    /** Chance of following captures to the end. Without it the bot misjudges exchanges. */
    val quiescenceChance: Double
)

/** Reads a value off a line drawn through (rating, value) points. */
private fun ramp(elo: Int, vararg points: Pair<Int, Double>): Double {
    var (x0, y0) = points.first()
    for ((x1, y1) in points) {
        if (elo <= x1) return if (x1 == x0) y1 else y0 + (y1 - y0) * (elo - x0).coerceAtLeast(0) / (x1 - x0)
        x0 = x1
        y0 = y1
    }
    return y0
}

internal fun botStrength(elo: Int): BotStrength = BotStrength(
    depth = if (elo >= 2650) 40.0 else ramp(elo, 700 to 1.0, 1000 to 1.3, 1250 to 1.9, 1500 to 2.3, 1850 to 3.0, 2150 to 4.0, 2400 to 5.0, 2600 to 7.0),
    timeMs = ramp(elo, 900 to 200.0, 1800 to 500.0, 2400 to 900.0, 2650 to 1300.0, 2750 to 1800.0).toLong(),
    noiseCp = ramp(elo, 250 to 330.0, 450 to 270.0, 700 to 210.0, 950 to 135.0, 1200 to 90.0, 1500 to 50.0, 1800 to 30.0, 2100 to 16.0, 2400 to 8.0, 2600 to 0.0).toInt(),
    slipChance = ramp(elo, 250 to 0.35, 450 to 0.25, 700 to 0.15, 950 to 0.08, 1200 to 0.04, 1500 to 0.01, 1700 to 0.0),
    quiescenceChance = ramp(elo, 550 to 0.0, 1100 to 1.0)
)

object ChessAiAndAnalyzer {

    private const val CHECK_BONUS = 45

    /** A little variety in the first moves, so strong bots do not repeat one opening forever. */
    private const val OPENING_MOVES = 6
    private const val OPENING_NOISE = 18

    /**
     * Picks a move shaped by a bot's Elo strength and playing style.
     * [earlier] are the game's previous positions and [clockMs] the bot's time left, if it is timed.
     */
    fun pickBestMoveForBot(
        state: BoardState,
        bot: BotProfile,
        earlier: List<BoardState> = emptyList(),
        clockMs: Long = -1L,
        random: Random = Random.Default
    ): ChessMove? {
        val legal = ChessEngine.generateLegalMoves(state)
        if (legal.size <= 1) return legal.firstOrNull()

        val strength = botStrength(bot.elo)
        // A bot short of time moves faster, like a player would.
        val budget = if (clockMs < 0) strength.timeMs else min(strength.timeMs, max(40L, clockMs / 30))
        val noise = if (state.fullMoveNumber <= OPENING_MOVES) max(strength.noiseCp, OPENING_NOISE) else strength.noiseCp
        // Style counts for less the stronger the bot is.
        val styleWeight = when {
            bot.elo < 1800 -> 1.0
            bot.elo < 2400 -> 0.5
            else -> 0.25
        }
        val styleReach = max(0, bot.style.captureBonus) + bot.style.centerBonus + CHECK_BONUS
        val margin = 2 * noise + (styleReach * styleWeight).toInt()
        val whole = strength.depth.toInt()
        val depth = if (random.nextDouble() < strength.depth - whole) whole + 1 else whole
        val limits = SearchLimits(depth, budget, quiescence = random.nextDouble() < strength.quiescenceChance)
        val result = ChessSearch.search(state, limits, earlier, margin) ?: return null

        // Beginners can slip even with a mate on the board; everyone else plays a mate they have seen.
        if (random.nextDouble() < strength.slipChance) return result.moves.random(random)
        if (result.score > ChessSearch.MATE_BOUND) return result.best

        val chosen = result.moves.indices
            .filter { result.scores[it] >= result.score - margin }
            .maxByOrNull { i ->
                val jitter = if (noise > 0) random.nextInt(-noise, noise + 1) else 0
                result.scores[i] + (styleBonus(state, result.moves[i], bot.style) * styleWeight).toInt() + jitter
            }
        return chosen?.let { result.moves[it] } ?: result.best
    }

    private fun styleBonus(state: BoardState, move: ChessMove, style: BotStyle): Int {
        var bonus = 0
        if (move.isCapture) bonus += style.captureBonus
        if (move.to.row in 2..5 && move.to.col in 2..5) bonus += style.centerBonus
        if (style == BotStyle.AGGRESSIVE) {
            val next = ChessEngine.applyMove(state, move)
            if (ChessEngine.isInCheck(next, next.turn)) bonus += CHECK_BONUS
        }
        return bonus
    }

    /** Lightweight evaluation of a single played move for live sideline coaching. */
    fun evaluateSingleMove(before: BoardState, move: ChessMove): Pair<MoveClassification, String?> {
        val playedBy = before.turn
        val (bestMove, bestWhiteEval) = findBestMoveAndEval(before, depth = 7, maxNodes = 80_000, timeMs = 500)
        val bestSan = bestMove?.let { ChessEngine.toSan(before, it) }

        val after = ChessEngine.applyMove(before, move)
        val (_, evalAfterWhite) = findBestMoveAndEval(after, depth = 6, maxNodes = 80_000, timeMs = 500)

        val advBefore = if (playedBy == PieceColor.WHITE) bestWhiteEval else -bestWhiteEval
        val advAfter = if (playedBy == PieceColor.WHITE) evalAfterWhite else -evalAfterWhite
        val cpLoss = max(0, advBefore - advAfter)

        val isSac = isMaterialSacrifice(before, move, evalAfterWhite, playedBy)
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

    /** The best move and the evaluation from White's point of view. */
    fun findBestMoveAndEval(
        state: BoardState,
        depth: Int = 8,
        maxNodes: Long = 200_000,
        timeMs: Long = 900
    ): Pair<ChessMove?, Int> {
        val result = ChessSearch.search(state, SearchLimits(depth, timeMs, maxNodes))
        if (result == null) {
            val eval = when {
                !ChessEngine.isInCheck(state, state.turn) -> 0
                state.turn == PieceColor.WHITE -> -ChessSearch.MATE
                else -> ChessSearch.MATE
            }
            return null to eval
        }
        val whitePerspective = if (state.turn == PieceColor.WHITE) result.score else -result.score
        return result.best to whitePerspective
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
        // Node limits rather than time limits, so the same game gets the same report every time.
        val evals = try {
            pool.invokeAll(states.map { s -> Callable { findBestMoveAndEval(s, depth = 8, maxNodes = 12_000, timeMs = 3_000) } }).map { it.get() }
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
