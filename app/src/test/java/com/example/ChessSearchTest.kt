package com.example

import com.example.chess.BotCatalog
import com.example.chess.ChessAiAndAnalyzer
import com.example.chess.ChessEngine
import com.example.chess.ChessSearch
import com.example.chess.MoveClassification
import com.example.chess.SearchBoard
import com.example.chess.SearchLimits
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Checks the bot engine against published move counts, the rules engine and known tactics. */
class ChessSearchTest {

    private fun perft(board: SearchBoard, depth: Int, stack: Array<IntArray>): Long {
        if (depth == 0) return 1L
        val moves = stack[depth]
        val us = board.side
        var total = 0L
        for (i in 0 until board.generate(moves, capturesOnly = false)) {
            board.make(moves[i])
            if (!board.inCheck(us)) total += perft(board, depth - 1, stack)
            board.unmake(moves[i])
        }
        return total
    }

    private fun assertPerft(fen: String, vararg expected: Long) {
        val board = SearchBoard(ChessEngine.fromFen(fen))
        val stack = Array(expected.size + 1) { IntArray(256) }
        val key = board.key
        val cells = board.cells.copyOf()
        expected.forEachIndexed { i, count -> assertEquals("$fen depth ${i + 1}", count, perft(board, i + 1, stack)) }
        assertEquals("taking moves back restores the position", key, board.key)
        assertArrayEquals(cells, board.cells)
    }

    @Test
    fun moveCounts_startPosition() = assertPerft(ChessEngine.START_FEN, 20, 400, 8902, 197281)

    @Test
    fun moveCounts_castlingAndPins() =
        assertPerft("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1", 48, 2039, 97862)

    @Test
    fun moveCounts_enPassantPins() = assertPerft("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1", 14, 191, 2812, 43238)

    @Test
    fun moveCounts_promotions() {
        assertPerft("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1", 6, 264, 9467)
        assertPerft("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8", 44, 1486, 62379)
    }

    @Test
    fun randomGames_matchTheRulesEngine() {
        val random = Random(7)
        repeat(40) {
            var state = ChessEngine.initialState()
            val board = SearchBoard(state)
            for (ply in 0 until 60) {
                val legal = ChessEngine.generateLegalMoves(state)
                if (legal.isEmpty()) break
                val move = legal.random(random)
                board.make(board.encode(move))
                state = ChessEngine.applyMove(state, move)
                val fresh = SearchBoard(state)
                val fen = ChessEngine.toFen(state)
                assertArrayEquals(fen, fresh.cells, board.cells)
                assertEquals(fen, fresh.key, board.key)
            }
        }
    }

    private fun bestMove(fen: String, depth: Int = 6): String =
        ChessSearch.search(ChessEngine.fromFen(fen), SearchLimits(depth, timeMs = 20_000))!!.best.toUci()

    @Test
    fun findsMateInOne() {
        assertEquals("a1a8", bestMove("6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1"))
        assertEquals("d8h4", bestMove("rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2"))
    }

    @Test
    fun findsMateInTwo() {
        val result = ChessSearch.search(
            ChessEngine.fromFen("r2qkb1r/pp2nppp/3p4/2pNN1B1/2BnP3/3P4/PPP2PPP/R2bK2R w KQkq - 1 0"),
            SearchLimits(5, timeMs = 20_000)
        )!!
        assertEquals("d5f6", result.best.toUci())
        assertTrue(result.score > ChessSearch.MATE_BOUND)
    }

    @Test
    fun takesAFreeQueenAndKeepsItsOwn() {
        assertEquals("d1d5", bestMove("4k3/8/8/3q4/8/8/8/3QK3 w - - 0 1", depth = 4))
        // The queen is attacked by the pawn on d5 and must move away.
        assertTrue(!bestMove("4k3/8/8/3p4/4Q3/8/8/4K3 w - - 0 1", depth = 4).startsWith("e1"))
    }

    @Test
    fun convertsQueenAndRookEndgames() {
        for (fen in listOf("8/8/8/4k3/8/8/8/3QK3 w - - 0 1", "8/8/8/4k3/8/8/8/R3K3 w - - 0 1")) {
            var state = ChessEngine.fromFen(fen)
            val earlier = mutableListOf<com.example.chess.BoardState>()
            var plies = 0
            while (!ChessEngine.gameStatus(state).isGameOver && plies < 100) {
                val move = ChessSearch.search(state, SearchLimits(30, timeMs = 60_000, maxNodes = 60_000), earlier)!!.best
                earlier.add(state)
                state = ChessEngine.applyMove(state, move)
                plies++
            }
            assertEquals(fen, com.example.chess.GameStatus.CHECKMATE_WHITE_WINS, ChessEngine.gameStatus(state))
        }
    }

    @Test
    fun stopsNearTheTimeLimit() {
        val start = System.currentTimeMillis()
        ChessSearch.search(
            ChessEngine.fromFen("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1"),
            SearchLimits(40, timeMs = 300)
        )
        // Generous, so that a slow build machine does not fail the run.
        assertTrue(System.currentTimeMillis() - start < 5_000)
    }

    @Test
    fun botsOfEveryRatingPlayLegalMoves() {
        val state = ChessEngine.fromFen("r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3")
        val legal = ChessEngine.generateLegalMoves(state)
        for (bot in BotCatalog.bots.distinctBy { it.elo }) {
            val move = ChessAiAndAnalyzer.pickBestMoveForBot(state, bot, clockMs = 3_000, random = Random(bot.elo))
            assertTrue(bot.id, move in legal)
        }
    }

    @Test
    fun strongBotPlaysTheMate() {
        val state = ChessEngine.fromFen("6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 30")
        val strongest = BotCatalog.bots.maxByOrNull { it.elo }!!
        assertEquals("a1a8", ChessAiAndAnalyzer.pickBestMoveForBot(state, strongest)!!.toUci())
    }

    @Test
    fun coachTellsGoodMovesFromBlunders() {
        fun label(fen: String, uci: String): MoveClassification {
            val state = ChessEngine.fromFen(fen)
            return ChessAiAndAnalyzer.evaluateSingleMove(state, ChessEngine.moveFromUci(state, uci)!!).first
        }
        assertEquals(MoveClassification.BEST, label(ChessEngine.START_FEN, "e2e4"))
        // Qh4 walks the queen into the knight on f3.
        assertEquals(
            MoveClassification.BLUNDER,
            label("rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2", "d8h4")
        )
    }

    @Test
    fun analysisFlagsTheBlunderedQueen() {
        val report = ChessAiAndAnalyzer.analyzeMovesSan(listOf("e4", "e5", "Nf3", "Qh4", "Nxh4"))
        assertEquals(5, report.moves.size)
        assertEquals(MoveClassification.BLUNDER, report.moves[3].classification)
        assertTrue(report.accuracyWhite > report.accuracyBlack)
    }
}
