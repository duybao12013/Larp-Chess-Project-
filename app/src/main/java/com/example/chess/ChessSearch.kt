package com.example.chess

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/*
 * The search behind the bots, hints, the coach and game analysis.
 *
 * ChessEngine stays the rules of the game. This file keeps its own compact board that
 * moves are made and taken back on, which is many times faster than copying a
 * BoardState for every position, so the search can look much further ahead.
 *
 * Squares are numbered row * 8 + col like Square: 0 is a8 and 63 is h1.
 * A piece is its type (1..6), plus 8 when it is black. 0 is an empty square.
 */

private const val PAWN = 1
private const val KNIGHT = 2
private const val BISHOP = 3
private const val ROOK = 4
private const val QUEEN = 5
private const val KING = 6

private const val WHITE = 0
private const val BLACK = 1

private const val WHITE_SHORT = 1
private const val WHITE_LONG = 2
private const val BLACK_SHORT = 4
private const val BLACK_LONG = 8

private const val EN_PASSANT = 1
private const val CASTLE = 2
private const val DOUBLE_PUSH = 3

private const val MAX_PLY = 64
private const val MAX_MOVES = 256
private const val INFINITY = 32000

private fun pieceOf(type: Int, side: Int): Int = type or (side shl 3)

private fun moveOf(from: Int, to: Int, promotion: Int = 0, flag: Int = 0): Int =
    from or (to shl 6) or (promotion shl 12) or (flag shl 15)

private fun typeOf(type: PieceType): Int = when (type) {
    PieceType.PAWN -> PAWN
    PieceType.KNIGHT -> KNIGHT
    PieceType.BISHOP -> BISHOP
    PieceType.ROOK -> ROOK
    PieceType.QUEEN -> QUEEN
    PieceType.KING -> KING
}

/** Board geometry, worked out once. */
private object Geometry {
    private val lines = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val jumps = arrayOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)

    private fun walk(square: Int, step: Pair<Int, Int>, slide: Boolean): IntArray {
        val out = ArrayList<Int>(7)
        var r = (square shr 3) + step.first
        var c = (square and 7) + step.second
        while (r in 0..7 && c in 0..7) {
            out.add(r * 8 + c)
            if (!slide) break
            r += step.first
            c += step.second
        }
        return out.toIntArray()
    }

    /** rays[square][direction]; directions 0..3 are straight, 4..7 diagonal. */
    val rays: Array<Array<IntArray>> = Array(64) { sq -> Array(8) { d -> walk(sq, lines[d], true) } }
    val knight: Array<IntArray> = Array(64) { sq -> jumps.flatMap { walk(sq, it, false).toList() }.toIntArray() }
    val king: Array<IntArray> = Array(64) { sq -> lines.flatMap { walk(sq, it, false).toList() }.toIntArray() }

    /** The king's square and its neighbours as a bit set. */
    val kingZone: LongArray = LongArray(64) { sq -> king[sq].fold(1L shl sq) { set, t -> set or (1L shl t) } }

    /** Castling rights that survive a move from or to each square. */
    val castleMask: IntArray = IntArray(64) { sq ->
        when (sq) {
            60 -> BLACK_SHORT or BLACK_LONG
            63 -> WHITE_LONG or BLACK_SHORT or BLACK_LONG
            56 -> WHITE_SHORT or BLACK_SHORT or BLACK_LONG
            4 -> WHITE_SHORT or WHITE_LONG
            7 -> WHITE_SHORT or WHITE_LONG or BLACK_LONG
            0 -> WHITE_SHORT or WHITE_LONG or BLACK_SHORT
            else -> 15
        }
    }
}

private object Zobrist {
    private val random = java.util.Random(0x1A7C4E55L)
    val pieces: Array<LongArray> = Array(16) { LongArray(64) { random.nextLong() } }
    val black: Long = random.nextLong()
    val castling: LongArray = LongArray(16) { random.nextLong() }
    val enPassant: LongArray = LongArray(8) { random.nextLong() }
}

/**
 * A position that can be moved on in place. [earlier] are the positions the game went
 * through before this one, so that the search can see repetitions coming.
 */
internal class SearchBoard(state: BoardState, earlier: List<BoardState> = emptyList()) {
    val cells = IntArray(64)
    var side = WHITE
        private set
    var castling = 0
        private set
    var epSquare = -1
        private set
    var halfMove = 0
        private set
    var key = 0L
        private set
    val kingSquare = IntArray(2) { -1 }

    private val capacity = earlier.size + MAX_PLY * 3
    private val keys = LongArray(capacity)
    private val undoCaptured = IntArray(capacity)
    private val undoCastling = IntArray(capacity)
    private val undoEp = IntArray(capacity)
    private val undoHalf = IntArray(capacity)
    private var top = 0

    init {
        for (previous in earlier) {
            load(previous)
            keys[top++] = computeKey()
        }
        load(state)
        key = computeKey()
    }

    private fun load(state: BoardState) {
        cells.fill(0)
        kingSquare.fill(-1)
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c] ?: continue
                val color = if (p.color == PieceColor.WHITE) WHITE else BLACK
                val type = typeOf(p.type)
                cells[r * 8 + c] = pieceOf(type, color)
                if (type == KING) kingSquare[color] = r * 8 + c
            }
        }
        side = if (state.turn == PieceColor.WHITE) WHITE else BLACK
        castling = 0
        if (state.castling.whiteKingSide) castling = castling or WHITE_SHORT
        if (state.castling.whiteQueenSide) castling = castling or WHITE_LONG
        if (state.castling.blackKingSide) castling = castling or BLACK_SHORT
        if (state.castling.blackQueenSide) castling = castling or BLACK_LONG
        halfMove = state.halfMoveClock
        epSquare = -1
        val ep = state.enPassantTarget
        if (ep != null) {
            // The square only matters when a pawn of the side to move can take on it.
            val fromRow = if (side == WHITE) ep.row + 1 else ep.row - 1
            val pawn = pieceOf(PAWN, side)
            if (fromRow in 0..7 &&
                ((ep.col > 0 && cells[fromRow * 8 + ep.col - 1] == pawn) ||
                    (ep.col < 7 && cells[fromRow * 8 + ep.col + 1] == pawn))
            ) {
                epSquare = ep.row * 8 + ep.col
            }
        }
    }

    private fun computeKey(): Long {
        var k = Zobrist.castling[castling]
        for (sq in 0..63) if (cells[sq] != 0) k = k xor Zobrist.pieces[cells[sq]][sq]
        if (side == BLACK) k = k xor Zobrist.black
        if (epSquare >= 0) k = k xor Zobrist.enPassant[epSquare and 7]
        return k
    }

    fun encode(move: ChessMove): Int {
        val from = move.from.row * 8 + move.from.col
        val to = move.to.row * 8 + move.to.col
        val flag = when {
            move.isEnPassant -> EN_PASSANT
            move.isCastleKingSide || move.isCastleQueenSide -> CASTLE
            (cells[from] and 7) == PAWN && abs(to - from) == 16 -> DOUBLE_PUSH
            else -> 0
        }
        return moveOf(from, to, move.promotion?.let { typeOf(it) } ?: 0, flag)
    }

    fun attacked(square: Int, by: Int): Boolean {
        val pawn = pieceOf(PAWN, by)
        val col = square and 7
        if (by == WHITE) {
            if (square < 56) {
                if (col > 0 && cells[square + 7] == pawn) return true
                if (col < 7 && cells[square + 9] == pawn) return true
            }
        } else if (square >= 8) {
            if (col > 0 && cells[square - 9] == pawn) return true
            if (col < 7 && cells[square - 7] == pawn) return true
        }
        val knight = pieceOf(KNIGHT, by)
        for (t in Geometry.knight[square]) if (cells[t] == knight) return true
        val king = pieceOf(KING, by)
        for (t in Geometry.king[square]) if (cells[t] == king) return true
        val rays = Geometry.rays[square]
        for (d in 0..7) {
            for (t in rays[d]) {
                val p = cells[t]
                if (p == 0) continue
                if ((p shr 3) == by) {
                    val type = p and 7
                    if (type == QUEEN || type == (if (d < 4) ROOK else BISHOP)) return true
                }
                break
            }
        }
        return false
    }

    fun inCheck(color: Int): Boolean = kingSquare[color] >= 0 && attacked(kingSquare[color], color xor 1)

    /** Writes the pseudo-legal moves into [out] and returns how many there are. */
    fun generate(out: IntArray, capturesOnly: Boolean): Int {
        var n = 0
        val us = side
        for (from in 0..63) {
            val p = cells[from]
            if (p == 0 || (p shr 3) != us) continue
            when (p and 7) {
                PAWN -> n = pawnMoves(from, out, n, capturesOnly)
                KNIGHT -> for (t in Geometry.knight[from]) {
                    val q = cells[t]
                    if (if (q == 0) !capturesOnly else (q shr 3) != us) out[n++] = moveOf(from, t)
                }
                KING -> {
                    for (t in Geometry.king[from]) {
                        val q = cells[t]
                        if (if (q == 0) !capturesOnly else (q shr 3) != us) out[n++] = moveOf(from, t)
                    }
                    if (!capturesOnly) n = castleMoves(from, out, n)
                }
                else -> {
                    val type = p and 7
                    val first = if (type == BISHOP) 4 else 0
                    val last = if (type == ROOK) 3 else 7
                    for (d in first..last) {
                        for (t in Geometry.rays[from][d]) {
                            val q = cells[t]
                            if (q == 0) {
                                if (!capturesOnly) out[n++] = moveOf(from, t)
                            } else {
                                if ((q shr 3) != us) out[n++] = moveOf(from, t)
                                break
                            }
                        }
                    }
                }
            }
        }
        return n
    }

    private fun pawnMoves(from: Int, out: IntArray, start: Int, capturesOnly: Boolean): Int {
        var n = start
        val us = side
        val step = if (us == WHITE) -8 else 8
        val one = from + step
        if (one !in 0..63) return n
        val promotes = (one shr 3) == (if (us == WHITE) 0 else 7)

        fun add(to: Int, flag: Int = 0) {
            if (promotes) {
                out[n++] = moveOf(from, to, QUEEN)
                // Under-promotions are never worth a look when only checking captures.
                if (!capturesOnly) {
                    out[n++] = moveOf(from, to, KNIGHT)
                    out[n++] = moveOf(from, to, ROOK)
                    out[n++] = moveOf(from, to, BISHOP)
                }
            } else {
                out[n++] = moveOf(from, to, 0, flag)
            }
        }

        if (cells[one] == 0 && (promotes || !capturesOnly)) {
            add(one)
            val startRow = if (us == WHITE) 6 else 1
            if ((from shr 3) == startRow && cells[one + step] == 0 && !capturesOnly) add(one + step, DOUBLE_PUSH)
        }
        val col = from and 7
        for (flank in intArrayOf(-1, 1)) {
            if (col + flank !in 0..7) continue
            val to = one + flank
            val q = cells[to]
            if (q != 0) {
                if ((q shr 3) != us) add(to)
            } else if (to == epSquare) {
                add(to, EN_PASSANT)
            }
        }
        return n
    }

    private fun castleMoves(from: Int, out: IntArray, start: Int): Int {
        var n = start
        val us = side
        val home = if (us == WHITE) 60 else 4
        if (from != home) return n
        val them = us xor 1
        val short = if (us == WHITE) WHITE_SHORT else BLACK_SHORT
        val long = if (us == WHITE) WHITE_LONG else BLACK_LONG
        if (castling and (short or long) == 0 || attacked(home, them)) return n
        val rook = pieceOf(ROOK, us)
        if (castling and short != 0 && cells[home + 1] == 0 && cells[home + 2] == 0 && cells[home + 3] == rook &&
            !attacked(home + 1, them) && !attacked(home + 2, them)
        ) {
            out[n++] = moveOf(home, home + 2, 0, CASTLE)
        }
        if (castling and long != 0 && cells[home - 1] == 0 && cells[home - 2] == 0 && cells[home - 3] == 0 &&
            cells[home - 4] == rook && !attacked(home - 1, them) && !attacked(home - 2, them)
        ) {
            out[n++] = moveOf(home, home - 2, 0, CASTLE)
        }
        return n
    }

    fun make(move: Int) {
        val from = move and 63
        val to = (move shr 6) and 63
        val promotion = (move shr 12) and 7
        val flag = (move shr 15) and 3
        val us = side
        val piece = cells[from]
        var captured = cells[to]

        keys[top] = key
        undoCastling[top] = castling
        undoEp[top] = epSquare
        undoHalf[top] = halfMove

        var k = key xor Zobrist.castling[castling]
        if (epSquare >= 0) k = k xor Zobrist.enPassant[epSquare and 7]

        cells[from] = 0
        k = k xor Zobrist.pieces[piece][from]
        if (flag == EN_PASSANT) {
            val victim = if (us == WHITE) to + 8 else to - 8
            captured = cells[victim]
            cells[victim] = 0
            k = k xor Zobrist.pieces[captured][victim]
        } else if (captured != 0) {
            k = k xor Zobrist.pieces[captured][to]
        }
        undoCaptured[top] = captured
        top++

        val placed = if (promotion != 0) pieceOf(promotion, us) else piece
        cells[to] = placed
        k = k xor Zobrist.pieces[placed][to]
        if (flag == CASTLE) {
            val rookFrom = if (to > from) from + 3 else from - 4
            val rookTo = if (to > from) from + 1 else from - 1
            val rook = cells[rookFrom]
            cells[rookFrom] = 0
            cells[rookTo] = rook
            k = k xor Zobrist.pieces[rook][rookFrom] xor Zobrist.pieces[rook][rookTo]
        }
        if ((piece and 7) == KING) kingSquare[us] = to

        castling = castling and Geometry.castleMask[from] and Geometry.castleMask[to]
        k = k xor Zobrist.castling[castling]

        epSquare = -1
        if (flag == DOUBLE_PUSH) {
            val enemyPawn = pieceOf(PAWN, us xor 1)
            if (((to and 7) > 0 && cells[to - 1] == enemyPawn) || ((to and 7) < 7 && cells[to + 1] == enemyPawn)) {
                epSquare = (from + to) / 2
                k = k xor Zobrist.enPassant[epSquare and 7]
            }
        }
        halfMove = if ((piece and 7) == PAWN || captured != 0) 0 else halfMove + 1
        side = us xor 1
        key = k xor Zobrist.black
    }

    fun unmake(move: Int) {
        val from = move and 63
        val to = (move shr 6) and 63
        val promotion = (move shr 12) and 7
        val flag = (move shr 15) and 3
        top--
        side = side xor 1
        val us = side
        val piece = if (promotion != 0) pieceOf(PAWN, us) else cells[to]
        cells[from] = piece
        val captured = undoCaptured[top]
        if (flag == EN_PASSANT) {
            cells[to] = 0
            cells[if (us == WHITE) to + 8 else to - 8] = captured
        } else {
            cells[to] = captured
        }
        if (flag == CASTLE) {
            val rookFrom = if (to > from) from + 3 else from - 4
            val rookTo = if (to > from) from + 1 else from - 1
            cells[rookFrom] = cells[rookTo]
            cells[rookTo] = 0
        }
        if ((piece and 7) == KING) kingSquare[us] = from
        castling = undoCastling[top]
        epSquare = undoEp[top]
        halfMove = undoHalf[top]
        key = keys[top]
    }

    /** Passes the turn, used to prune positions that are winning even after doing nothing. */
    fun makePass() {
        keys[top] = key
        undoEp[top] = epSquare
        undoHalf[top] = halfMove
        top++
        if (epSquare >= 0) key = key xor Zobrist.enPassant[epSquare and 7]
        epSquare = -1
        halfMove = 0
        side = side xor 1
        key = key xor Zobrist.black
    }

    fun unmakePass() {
        top--
        side = side xor 1
        epSquare = undoEp[top]
        halfMove = undoHalf[top]
        key = keys[top]
    }

    /** True when this position already happened since the last capture or pawn move. */
    fun repeated(): Boolean {
        var back = 2
        while (back <= halfMove && back <= top) {
            if (keys[top - back] == key) return true
            back += 2
        }
        return false
    }

    fun hasPieces(color: Int): Boolean {
        for (sq in 0..63) {
            val p = cells[sq]
            if (p != 0 && (p shr 3) == color && (p and 7) != PAWN && (p and 7) != KING) return true
        }
        return false
    }

    fun hasLegalMove(buffer: IntArray): Boolean {
        val us = side
        val n = generate(buffer, capturesOnly = false)
        for (i in 0 until n) {
            make(buffer[i])
            val legal = !inCheck(us)
            unmake(buffer[i])
            if (legal) return true
        }
        return false
    }
}

/** Scores a position: material, piece placement, pawns, mobility and king safety. */
internal class Evaluator {
    // Index is color * 10 + file + 1, so the files off either edge read as empty.
    private val pawnsOnFile = IntArray(20)
    private val frontBlack = IntArray(10)
    private val frontWhite = IntArray(10)
    private val material = IntArray(2)
    private val pawns = IntArray(2)
    private val minors = IntArray(2)
    private val majors = IntArray(2)
    private val bishops = IntArray(2)
    private val attackers = IntArray(2)
    private val pressure = IntArray(2)

    /** Centipawns from the point of view of the side to move. */
    fun evaluate(board: SearchBoard): Int {
        val cells = board.cells
        pawnsOnFile.fill(0)
        frontBlack.fill(8)
        frontWhite.fill(-1)
        material.fill(0)
        pawns.fill(0)
        minors.fill(0)
        majors.fill(0)
        bishops.fill(0)
        attackers.fill(0)
        pressure.fill(0)

        for (sq in 0..63) {
            val p = cells[sq]
            if ((p and 7) != PAWN) continue
            val color = p shr 3
            val file = (sq and 7) + 1
            val row = sq shr 3
            pawnsOnFile[color * 10 + file]++
            if (color == WHITE) frontWhite[file] = max(frontWhite[file], row)
            else frontBlack[file] = min(frontBlack[file], row)
        }

        var mg = 0
        var eg = 0
        var phase = 0
        for (sq in 0..63) {
            val p = cells[sq]
            if (p == 0) continue
            val type = p and 7
            val color = p shr 3
            val index = if (color == WHITE) sq else sq xor 56
            var m = MG_VALUE[type] + MG_TABLE[type][index]
            var e = EG_VALUE[type] + EG_TABLE[type][index]
            if (type != KING) material[color] += MG_VALUE[type]
            val enemyKing = board.kingSquare[color xor 1]
            val zone = if (enemyKing >= 0) Geometry.kingZone[enemyKing] else 0L
            var hits = 0
            when (type) {
                PAWN -> {
                    pawns[color]++
                    val file = (sq and 7) + 1
                    val row = sq shr 3
                    val own = color * 10
                    if (pawnsOnFile[own + file] > 1) {
                        m -= 8
                        e -= 16
                    }
                    if (pawnsOnFile[own + file - 1] == 0 && pawnsOnFile[own + file + 1] == 0) {
                        m -= 12
                        e -= 10
                    }
                    val passed = if (color == WHITE) {
                        frontBlack[file - 1] >= row && frontBlack[file] >= row && frontBlack[file + 1] >= row
                    } else {
                        frontWhite[file - 1] <= row && frontWhite[file] <= row && frontWhite[file + 1] <= row
                    }
                    if (passed) {
                        val advance = (if (color == WHITE) 6 - row else row - 1).coerceIn(0, 5)
                        m += PASSED_MG[advance]
                        e += PASSED_EG[advance]
                    }
                }
                KNIGHT -> {
                    minors[color]++
                    var mobility = 0
                    for (t in Geometry.knight[sq]) {
                        val q = cells[t]
                        if (q == 0 || (q shr 3) != color) {
                            mobility++
                            if (zone and (1L shl t) != 0L) hits++
                        }
                    }
                    m += 4 * (mobility - 4)
                    e += 4 * (mobility - 4)
                }
                BISHOP, ROOK, QUEEN -> {
                    val first = if (type == BISHOP) 4 else 0
                    val last = if (type == ROOK) 3 else 7
                    var mobility = 0
                    for (d in first..last) {
                        for (t in Geometry.rays[sq][d]) {
                            val q = cells[t]
                            if (q != 0 && (q shr 3) == color) break
                            mobility++
                            if (zone and (1L shl t) != 0L) hits++
                            if (q != 0) break
                        }
                    }
                    when (type) {
                        BISHOP -> {
                            minors[color]++
                            bishops[color]++
                            m += 4 * (mobility - 6)
                            e += 4 * (mobility - 6)
                        }
                        ROOK -> {
                            majors[color]++
                            m += 2 * (mobility - 7)
                            e += 4 * (mobility - 7)
                            val file = (sq and 7) + 1
                            if (pawnsOnFile[color * 10 + file] == 0) {
                                m += if (pawnsOnFile[(color xor 1) * 10 + file] == 0) 25 else 12
                                e += 8
                            }
                        }
                        else -> {
                            majors[color]++
                            m += mobility - 14
                            e += 2 * (mobility - 14)
                        }
                    }
                }
            }
            if (hits > 0) {
                attackers[color]++
                pressure[color] += hits * PRESSURE[type]
            }
            phase += PHASE[type]
            if (color == WHITE) {
                mg += m
                eg += e
            } else {
                mg -= m
                eg -= e
            }
        }

        val noPawns = pawns[WHITE] + pawns[BLACK] == 0
        if (noPawns && majors[WHITE] + majors[BLACK] == 0 && minors[WHITE] <= 1 && minors[BLACK] <= 1) return 0

        for (color in WHITE..BLACK) {
            val sign = if (color == WHITE) 1 else -1
            if (bishops[color] >= 2) {
                mg += sign * 30
                eg += sign * 45
            }
            // A lone attacker rarely threatens anything.
            if (attackers[color] >= 2) mg += sign * min(pressure[color], 130)
            mg -= sign * shieldPenalty(board, color)

            // With the other side down to pieces only, drive its king to the edge to mate it.
            val other = color xor 1
            val loser = board.kingSquare[other]
            val winner = board.kingSquare[color]
            if (pawns[other] == 0 && material[color] - material[other] >= 400 && loser >= 0 && winner >= 0) {
                val row = loser shr 3
                val col = loser and 7
                val fromCentre = max(3 - row, row - 4) + max(3 - col, col - 4)
                val between = abs(row - (winner shr 3)) + abs(col - (winner and 7))
                eg += sign * (fromCentre * 12 + (14 - between) * 5)
            }
        }

        val p = min(phase, 24)
        var score = (mg * p + eg * (24 - p)) / 24
        // Without pawns a small material edge seldom wins.
        if (noPawns && abs(material[WHITE] - material[BLACK]) < 400) score /= 4
        return (if (board.side == WHITE) score else -score) + 12
    }

    /** Missing pawns in front of a king that has castled. */
    private fun shieldPenalty(board: SearchBoard, color: Int): Int {
        val king = board.kingSquare[color]
        if (king < 0) return 0
        val row = king shr 3
        val col = king and 7
        val home = if (color == WHITE) row >= 6 else row <= 1
        if (!home || col in 3..4) return 0
        val step = if (color == WHITE) -8 else 8
        val pawn = pieceOf(PAWN, color)
        var penalty = 0
        for (file in max(0, col - 1)..min(7, col + 1)) {
            val one = row * 8 + file + step
            val two = one + step
            val covered = (one in 0..63 && board.cells[one] == pawn) || (two in 0..63 && board.cells[two] == pawn)
            if (!covered) penalty += if (pawnsOnFile[color * 10 + file + 1] == 0) 22 else 12
        }
        return penalty
    }

    private companion object {
        private val MG_VALUE = intArrayOf(0, 100, 320, 330, 500, 900, 0)
        private val EG_VALUE = intArrayOf(0, 120, 300, 320, 530, 940, 0)
        private val PHASE = intArrayOf(0, 0, 1, 1, 2, 4, 0)
        private val PRESSURE = intArrayOf(0, 0, 8, 8, 10, 14, 0)
        private val PASSED_MG = intArrayOf(0, 5, 10, 20, 35, 60)
        private val PASSED_EG = intArrayOf(10, 18, 30, 50, 80, 125)

        // Placement tables read from White's side, a8 first.
        private val PAWN_MG = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            50, 50, 50, 50, 50, 50, 50, 50,
            10, 10, 20, 30, 30, 20, 10, 10,
            5, 5, 10, 27, 27, 10, 5, 5,
            0, 0, 0, 24, 24, 0, 0, 0,
            5, -5, -10, 0, 0, -10, -5, 5,
            5, 10, 10, -20, -20, 10, 10, 5,
            0, 0, 0, 0, 0, 0, 0, 0
        )
        private val PAWN_EG = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            60, 60, 60, 60, 60, 60, 60, 60,
            35, 35, 35, 35, 35, 35, 35, 35,
            20, 20, 20, 20, 20, 20, 20, 20,
            10, 10, 10, 10, 10, 10, 10, 10,
            4, 4, 4, 4, 4, 4, 4, 4,
            0, 0, 0, 0, 0, 0, 0, 0,
            0, 0, 0, 0, 0, 0, 0, 0
        )
        private val KNIGHT_TABLE = intArrayOf(
            -50, -40, -30, -30, -30, -30, -40, -50,
            -40, -20, 0, 0, 0, 0, -20, -40,
            -30, 0, 10, 15, 15, 10, 0, -30,
            -30, 5, 15, 20, 20, 15, 5, -30,
            -30, 0, 15, 20, 20, 15, 0, -30,
            -30, 5, 10, 15, 15, 10, 5, -30,
            -40, -20, 0, 5, 5, 0, -20, -40,
            -50, -40, -30, -30, -30, -30, -40, -50
        )
        private val BISHOP_TABLE = intArrayOf(
            -20, -10, -10, -10, -10, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 10, 10, 5, 0, -10,
            -10, 5, 5, 10, 10, 5, 5, -10,
            -10, 0, 10, 10, 10, 10, 0, -10,
            -10, 10, 10, 10, 10, 10, 10, -10,
            -10, 5, 0, 0, 0, 0, 5, -10,
            -20, -10, -10, -10, -10, -10, -10, -20
        )
        private val ROOK_TABLE = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            5, 10, 10, 10, 10, 10, 10, 5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            -5, 0, 0, 0, 0, 0, 0, -5,
            0, 0, 0, 5, 5, 0, 0, 0
        )
        private val QUEEN_TABLE = intArrayOf(
            -20, -10, -10, -5, -5, -10, -10, -20,
            -10, 0, 0, 0, 0, 0, 0, -10,
            -10, 0, 5, 5, 5, 5, 0, -10,
            -5, 0, 5, 5, 5, 5, 0, -5,
            0, 0, 5, 5, 5, 5, 0, -5,
            -10, 5, 5, 5, 5, 5, 0, -10,
            -10, 0, 5, 0, 0, 0, 0, -10,
            -20, -10, -10, -5, -5, -10, -10, -20
        )
        private val KING_MG = intArrayOf(
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -30, -40, -40, -50, -50, -40, -40, -30,
            -20, -30, -30, -40, -40, -30, -30, -20,
            -10, -20, -20, -20, -20, -20, -20, -10,
            20, 20, 0, 0, 0, 0, 20, 20,
            20, 30, 10, 0, 0, 10, 30, 20
        )
        private val KING_EG = intArrayOf(
            -50, -40, -30, -20, -20, -30, -40, -50,
            -30, -20, -10, 0, 0, -10, -20, -30,
            -30, -10, 20, 30, 30, 20, -10, -30,
            -30, -10, 30, 40, 40, 30, -10, -30,
            -30, -10, 30, 40, 40, 30, -10, -30,
            -30, -10, 20, 30, 30, 20, -10, -30,
            -30, -30, 0, 0, 0, 0, -30, -30,
            -50, -30, -30, -30, -30, -30, -30, -50
        )
        private val NONE = IntArray(64)
        private val MG_TABLE = arrayOf(NONE, PAWN_MG, KNIGHT_TABLE, BISHOP_TABLE, ROOK_TABLE, QUEEN_TABLE, KING_MG)
        private val EG_TABLE = arrayOf(NONE, PAWN_EG, KNIGHT_TABLE, BISHOP_TABLE, ROOK_TABLE, QUEEN_TABLE, KING_EG)
    }
}

/** How hard to think. The search stops at whichever limit comes first. */
internal class SearchLimits(
    val maxDepth: Int,
    val timeMs: Long,
    val maxNodes: Long = Long.MAX_VALUE,
    /** Play out captures at the end of each line. Without it the engine miscounts exchanges. */
    val quiescence: Boolean = true
)

internal object ChessSearch {
    const val MATE = 29000
    const val MATE_BOUND = 28000

    class Result(
        val moves: List<ChessMove>,
        /** Score of each move for the side making it. Exact within the margin, otherwise an upper bound. */
        val scores: IntArray,
        val bestIndex: Int,
        val depth: Int,
        val nodes: Long
    ) {
        val best: ChessMove get() = moves[bestIndex]
        val score: Int get() = scores[bestIndex]
    }

    /**
     * Searches the legal moves of [state], or returns null when there are none.
     * Moves scoring within [margin] of the best get exact scores, so a caller can
     * choose between near-equal moves.
     */
    fun search(
        state: BoardState,
        limits: SearchLimits,
        earlier: List<BoardState> = emptyList(),
        margin: Int = 0
    ): Result? {
        val legal = ChessEngine.generateLegalMoves(state)
        if (legal.isEmpty()) return null
        val board = SearchBoard(state, earlier)
        val moves = IntArray(legal.size) { board.encode(legal[it]) }
        return Searcher(board, limits).run(legal, moves, margin)
    }
}

/** One search: iterative deepening alpha-beta with a transposition table. Not shared between threads. */
private class Searcher(private val board: SearchBoard, private val limits: SearchLimits) {
    private val evaluator = Evaluator()

    private val tableSize = tableSizeFor(limits)
    private val tableKeys = LongArray(tableSize)
    private val tableMoves = IntArray(tableSize)
    private val tableScores = IntArray(tableSize)
    private val tableDepths = IntArray(tableSize)
    private val tableBounds = IntArray(tableSize)

    private val moveStack = Array(MAX_PLY) { IntArray(MAX_MOVES) }
    private val orderStack = Array(MAX_PLY) { IntArray(MAX_MOVES) }
    private val spare = IntArray(MAX_MOVES)
    private val killers = IntArray(MAX_PLY * 2)
    private val history = IntArray(16 * 64)

    private var nodes = 0L
    private var deadline = 0L
    private var rootDepth = 1
    private var mayStop = false
    private var stopped = false

    fun run(legal: List<ChessMove>, moves: IntArray, margin: Int): ChessSearch.Result {
        val start = System.nanoTime()
        deadline = start + limits.timeMs * 1_000_000L
        val n = moves.size
        var order = (0 until n).sortedByDescending { captureValue(moves[it]) }
        val current = IntArray(n)
        val scores = IntArray(n)
        var bestIndex = order[0]
        var reached = 0

        for (depth in 1..limits.maxDepth.coerceIn(1, MAX_PLY - 16)) {
            rootDepth = depth
            // The first pass always finishes, so there is a searched move to play.
            mayStop = depth > 1
            var best = -INFINITY
            var bestAt = -1
            for (i in order) {
                val move = moves[i]
                board.make(move)
                val floor = if (bestAt < 0) -INFINITY else best - margin - 1
                var score = -negamax(depth - 1, -INFINITY, -floor, 1, passAllowed = true)
                // Mate and stalemate on the move itself are always noticed, however shallow the search.
                if (!board.hasLegalMove(spare)) score = if (board.inCheck(board.side)) ChessSearch.MATE - 1 else 0
                board.unmake(move)
                if (stopped) break
                current[i] = score
                if (score > best) {
                    best = score
                    bestAt = i
                }
            }
            if (stopped) break
            current.copyInto(scores)
            bestIndex = bestAt
            reached = depth
            order = order.sortedWith(compareByDescending<Int> { it == bestAt }.thenByDescending { scores[it] })
            if (abs(best) > ChessSearch.MATE_BOUND && depth >= 4) break
            // A deeper pass takes several times longer; do not start one that cannot finish.
            if (System.nanoTime() - start > limits.timeMs * 500_000L || nodes > limits.maxNodes / 2) break
        }
        return ChessSearch.Result(legal, scores, bestIndex, reached, nodes)
    }

    private fun outOfBudget(): Boolean {
        nodes++
        if (!stopped && mayStop &&
            (nodes >= limits.maxNodes || ((nodes and 1023L) == 0L && System.nanoTime() >= deadline))
        ) {
            stopped = true
        }
        return stopped
    }

    private fun negamax(depthIn: Int, alphaIn: Int, betaIn: Int, ply: Int, passAllowed: Boolean): Int {
        if (outOfBudget()) return 0
        if (board.halfMove >= 100 || board.repeated()) return 0
        val us = board.side
        val checked = board.inCheck(us)
        var depth = depthIn
        // Look one ply further while in check, so forcing lines are not cut off midway.
        if (checked && limits.quiescence && ply < rootDepth * 2) depth++
        if (depth <= 0) {
            return if (limits.quiescence) quiesce(alphaIn, betaIn, ply, 0) else evaluator.evaluate(board)
        }
        if (ply >= MAX_PLY - 8) return evaluator.evaluate(board)

        var alpha = max(alphaIn, -ChessSearch.MATE + ply)
        val beta = min(betaIn, ChessSearch.MATE - ply - 1)
        if (alpha >= beta) return alpha

        val key = board.key
        val slot = (key and (tableSize - 1).toLong()).toInt()
        var tableMove = 0
        if (tableKeys[slot] == key) {
            tableMove = tableMoves[slot]
            if (tableDepths[slot] >= depth) {
                val score = fromTable(tableScores[slot], ply)
                val bound = tableBounds[slot]
                if (bound == EXACT || (bound == LOWER && score >= beta) || (bound == UPPER && score <= alpha)) return score
            }
        }

        if (passAllowed && !checked && depth >= 3 && beta < ChessSearch.MATE_BOUND &&
            board.hasPieces(us) && evaluator.evaluate(board) >= beta
        ) {
            board.makePass()
            val score = -negamax(depth - 3, -beta, -beta + 1, ply + 1, passAllowed = false)
            board.unmakePass()
            if (stopped) return 0
            if (score >= beta) return beta
        }

        val moves = moveStack[ply]
        val order = orderStack[ply]
        val n = board.generate(moves, capturesOnly = false)
        rank(moves, order, n, tableMove, ply)

        var legal = 0
        var best = -INFINITY
        var bestMove = 0
        var bound = UPPER
        for (i in 0 until n) {
            val move = pick(moves, order, n, i)
            val quiet = isQuiet(move)
            board.make(move)
            if (board.inCheck(us)) {
                board.unmake(move)
                continue
            }
            legal++
            var score: Int
            if (legal == 1) {
                score = -negamax(depth - 1, -beta, -alpha, ply + 1, passAllowed = true)
            } else {
                // Late quiet moves are searched shallower first; most of them go nowhere.
                var cut = 0
                if (depth >= 3 && legal > 4 && quiet && !checked && !board.inCheck(board.side)) {
                    cut = if (legal > 12 && depth >= 5) 2 else 1
                }
                score = -negamax(depth - 1 - cut, -alpha - 1, -alpha, ply + 1, passAllowed = true)
                if (cut > 0 && score > alpha) {
                    score = -negamax(depth - 1, -alpha - 1, -alpha, ply + 1, passAllowed = true)
                }
                if (score > alpha && score < beta) {
                    score = -negamax(depth - 1, -beta, -alpha, ply + 1, passAllowed = true)
                }
            }
            board.unmake(move)
            if (stopped) return 0
            if (score > best) {
                best = score
                bestMove = move
            }
            if (score > alpha) {
                alpha = score
                bound = EXACT
            }
            if (alpha >= beta) {
                bound = LOWER
                if (quiet) remember(move, depth, ply)
                break
            }
        }
        if (legal == 0) return if (checked) -ChessSearch.MATE + ply else 0

        tableKeys[slot] = key
        tableMoves[slot] = bestMove
        tableDepths[slot] = depth
        tableScores[slot] = toTable(best, ply)
        tableBounds[slot] = bound
        return best
    }

    /** Follows captures until the position is calm, so half-finished exchanges are not miscounted. */
    private fun quiesce(alphaIn: Int, beta: Int, ply: Int, depth: Int): Int {
        if (outOfBudget()) return 0
        val us = board.side
        val checked = depth < 4 && board.inCheck(us)
        var alpha = alphaIn
        var standPat = 0
        if (!checked) {
            standPat = evaluator.evaluate(board)
            if (standPat >= beta || ply >= MAX_PLY - 1) return standPat
            if (standPat > alpha) alpha = standPat
        } else if (ply >= MAX_PLY - 1) {
            return evaluator.evaluate(board)
        }

        val moves = moveStack[ply]
        val order = orderStack[ply]
        val n = board.generate(moves, capturesOnly = !checked)
        rank(moves, order, n, 0, ply)
        var legal = 0
        for (i in 0 until n) {
            val move = pick(moves, order, n, i)
            // Skip captures that cannot lift the score back up to alpha.
            if (!checked && (move shr 12) and 7 == 0 && standPat + captureValue(move) + 200 <= alpha) continue
            board.make(move)
            if (board.inCheck(us)) {
                board.unmake(move)
                continue
            }
            legal++
            val score = -quiesce(-beta, -alpha, ply + 1, depth + 1)
            board.unmake(move)
            if (stopped) return 0
            if (score >= beta) return score
            if (score > alpha) alpha = score
        }
        return if (checked && legal == 0) -ChessSearch.MATE + ply else alpha
    }

    private fun captureValue(move: Int): Int {
        val to = (move shr 6) and 63
        val victim = if ((move shr 15) and 3 == EN_PASSANT) PAWN else board.cells[to] and 7
        return VALUE[victim] + VALUE[(move shr 12) and 7]
    }

    private fun isQuiet(move: Int): Boolean =
        board.cells[(move shr 6) and 63] == 0 && (move shr 12) and 7 == 0 && (move shr 15) and 3 != EN_PASSANT

    /** Best guesses first: the remembered move, then good captures, then moves that cut off before. */
    private fun rank(moves: IntArray, order: IntArray, n: Int, tableMove: Int, ply: Int) {
        for (i in 0 until n) {
            val move = moves[i]
            val from = move and 63
            val to = (move shr 6) and 63
            val promotion = (move shr 12) and 7
            val victim = if ((move shr 15) and 3 == EN_PASSANT) PAWN else board.cells[to] and 7
            order[i] = when {
                move == tableMove -> 3_000_000
                victim != 0 -> 2_000_000 + victim * 16 - (board.cells[from] and 7) + promotion
                promotion == QUEEN -> 1_900_000
                move == killers[ply * 2] -> 1_000_001
                move == killers[ply * 2 + 1] -> 1_000_000
                else -> history[board.cells[from] * 64 + to]
            }
        }
    }

    private fun pick(moves: IntArray, order: IntArray, n: Int, start: Int): Int {
        var best = start
        for (i in start + 1 until n) if (order[i] > order[best]) best = i
        val move = moves[best]
        val rank = order[best]
        moves[best] = moves[start]
        order[best] = order[start]
        moves[start] = move
        order[start] = rank
        return move
    }

    private fun remember(move: Int, depth: Int, ply: Int) {
        if (killers[ply * 2] != move) {
            killers[ply * 2 + 1] = killers[ply * 2]
            killers[ply * 2] = move
        }
        val index = board.cells[move and 63] * 64 + ((move shr 6) and 63)
        history[index] += depth * depth
        if (history[index] > 500_000) for (i in history.indices) history[i] /= 2
    }

    // Mate scores are stored relative to the position, not to the root of the search.
    private fun toTable(score: Int, ply: Int): Int =
        if (score > ChessSearch.MATE_BOUND) score + ply else if (score < -ChessSearch.MATE_BOUND) score - ply else score

    private fun fromTable(score: Int, ply: Int): Int =
        if (score > ChessSearch.MATE_BOUND) score - ply else if (score < -ChessSearch.MATE_BOUND) score + ply else score

    private companion object {
        private const val EXACT = 0
        private const val LOWER = 1
        private const val UPPER = 2
        private val VALUE = intArrayOf(0, 100, 320, 330, 500, 900, 20000)

        private fun tableSizeFor(limits: SearchLimits): Int = when {
            limits.maxDepth <= 2 -> 1 shl 10
            limits.maxDepth <= 4 || limits.maxNodes <= 50_000 -> 1 shl 14
            else -> 1 shl 17
        }
    }
}
