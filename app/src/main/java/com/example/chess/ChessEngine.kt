package com.example.chess

import kotlin.math.abs

object ChessEngine {
    const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun initialState(): BoardState = fromFen(START_FEN)

    fun fromFen(fen: String): BoardState {
        val parts = fen.trim().split(Regex("\\s+"))
        val board = Array(8) { arrayOfNulls<ChessPiece>(8) }
        val rows = parts.getOrNull(0)?.split('/') ?: emptyList()
        for (r in 0 until minOf(8, rows.size)) {
            var c = 0
            for (ch in rows[r]) {
                if (ch.isDigit()) {
                    c += ch - '0'
                } else if (c in 0..7) {
                    val type = PieceType.fromChar(ch)
                    if (type != null) {
                        val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                        board[r][c] = ChessPiece(color, type)
                    }
                    c++
                }
            }
        }
        val turn = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
        val castling = CastlingRights.fromFen(parts.getOrNull(2) ?: "-")
        val ep = parts.getOrNull(3)?.let { if (it == "-") null else Square.fromAlgebraic(it) }
        val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val full = parts.getOrNull(5)?.toIntOrNull() ?: 1
        return BoardState(board, turn, castling, ep, half, full)
    }

    fun toFen(state: BoardState): String {
        val sb = StringBuilder()
        for (r in 0..7) {
            var empty = 0
            for (c in 0..7) {
                val p = state.board[r][c]
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.fenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r < 7) sb.append('/')
        }
        val turnChar = if (state.turn == PieceColor.WHITE) 'w' else 'b'
        val epStr = state.enPassantTarget?.toAlgebraic() ?: "-"
        return "$sb $turnChar ${state.castling.toFen()} $epStr ${state.halfMoveClock} ${state.fullMoveNumber}"
    }

    fun findKing(state: BoardState, color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(state: BoardState, target: Square, byColor: PieceColor): Boolean {
        val b = state.board
        val tr = target.row
        val tc = target.col

        // Pawn attacks
        val pawnRow = if (byColor == PieceColor.WHITE) tr + 1 else tr - 1
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val pc = tc + dc
                if (pc in 0..7) {
                    val p = b[pawnRow][pc]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        val knightOffsets = arrayOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )
        for ((dr, dc) in knightOffsets) {
            val r = tr + dr
            val c = tc + dc
            if (r in 0..7 && c in 0..7) {
                val p = b[r][c]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = tr + dr
                val c = tc + dc
                if (r in 0..7 && c in 0..7) {
                    val p = b[r][c]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Orthogonal (Rook / Queen)
        val orthoDirs = arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in orthoDirs) {
            var r = tr + dr
            var c = tc + dc
            while (r in 0..7 && c in 0..7) {
                val p = b[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }

        // Diagonal (Bishop / Queen)
        val diagDirs = arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diagDirs) {
            var r = tr + dr
            var c = tc + dc
            while (r in 0..7 && c in 0..7) {
                val p = b[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }
        return false
    }

    fun isInCheck(state: BoardState, color: PieceColor): Boolean {
        val kingSq = findKing(state, color) ?: return false
        return isSquareAttacked(state, kingSq, color.opposite())
    }

    fun generateLegalMoves(state: BoardState): List<ChessMove> {
        val pseudo = generatePseudoMoves(state)
        val color = state.turn
        return pseudo.filter { move ->
            val next = applyMove(state, move)
            !isInCheck(next, color)
        }
    }

    fun generateLegalMovesForSquare(state: BoardState, from: Square): List<ChessMove> {
        val p = state.pieceAt(from) ?: return emptyList()
        if (p.color != state.turn) return emptyList()
        return generateLegalMoves(state).filter { it.from == from }
    }

    internal fun generatePseudoMoves(state: BoardState): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        val color = state.turn
        val opp = color.opposite()
        val b = state.board

        for (r in 0..7) {
            for (c in 0..7) {
                val p = b[r][c] ?: continue
                if (p.color != color) continue
                val from = Square(r, c)
                when (p.type) {
                    PieceType.PAWN -> {
                        val dir = if (color == PieceColor.WHITE) -1 else 1
                        val startRow = if (color == PieceColor.WHITE) 6 else 1
                        val promoRow = if (color == PieceColor.WHITE) 0 else 7
                        val oneRow = r + dir
                        if (oneRow in 0..7 && b[oneRow][c] == null) {
                            if (oneRow == promoRow) {
                                for (pt in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                                    moves.add(ChessMove(from, Square(oneRow, c), promotion = pt))
                                }
                            } else {
                                moves.add(ChessMove(from, Square(oneRow, c)))
                                val twoRow = r + dir * 2
                                if (r == startRow && twoRow in 0..7 && b[twoRow][c] == null) {
                                    moves.add(ChessMove(from, Square(twoRow, c)))
                                }
                            }
                        }
                        for (dc in listOf(-1, 1)) {
                            val nc = c + dc
                            if (oneRow in 0..7 && nc in 0..7) {
                                val target = b[oneRow][nc]
                                if (target != null && target.color == opp) {
                                    if (oneRow == promoRow) {
                                        for (pt in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                                            moves.add(ChessMove(from, Square(oneRow, nc), promotion = pt, isCapture = true))
                                        }
                                    } else {
                                        moves.add(ChessMove(from, Square(oneRow, nc), isCapture = true))
                                    }
                                } else if (state.enPassantTarget == Square(oneRow, nc)) {
                                    moves.add(ChessMove(from, Square(oneRow, nc), isCapture = true, isEnPassant = true))
                                }
                            }
                        }
                    }

                    PieceType.KNIGHT -> {
                        val offsets = arrayOf(
                            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                            1 to -2, 1 to 2, 2 to -1, 2 to 1
                        )
                        for ((dr, dc) in offsets) {
                            val nr = r + dr
                            val nc = c + dc
                            if (nr in 0..7 && nc in 0..7) {
                                val target = b[nr][nc]
                                if (target == null || target.color == opp) {
                                    moves.add(ChessMove(from, Square(nr, nc), isCapture = target != null))
                                }
                            }
                        }
                    }

                    PieceType.BISHOP -> addSlidingMoves(b, from, color, arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1), moves)
                    PieceType.ROOK -> addSlidingMoves(b, from, color, arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1), moves)
                    PieceType.QUEEN -> addSlidingMoves(
                        b, from, color,
                        arrayOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1),
                        moves
                    )

                    PieceType.KING -> {
                        for (dr in -1..1) {
                            for (dc in -1..1) {
                                if (dr == 0 && dc == 0) continue
                                val nr = r + dr
                                val nc = c + dc
                                if (nr in 0..7 && nc in 0..7) {
                                    val target = b[nr][nc]
                                    if (target == null || target.color == opp) {
                                        moves.add(ChessMove(from, Square(nr, nc), isCapture = target != null))
                                    }
                                }
                            }
                        }
                        // Castling
                        if (!isSquareAttacked(state, from, opp)) {
                            if (color == PieceColor.WHITE && r == 7 && c == 4) {
                                if (state.castling.whiteKingSide &&
                                    b[7][5] == null && b[7][6] == null &&
                                    b[7][7]?.let { it.color == PieceColor.WHITE && it.type == PieceType.ROOK } == true &&
                                    !isSquareAttacked(state, Square(7, 5), opp) &&
                                    !isSquareAttacked(state, Square(7, 6), opp)
                                ) {
                                    moves.add(ChessMove(from, Square(7, 6), isCastleKingSide = true))
                                }
                                if (state.castling.whiteQueenSide &&
                                    b[7][3] == null && b[7][2] == null && b[7][1] == null &&
                                    b[7][0]?.let { it.color == PieceColor.WHITE && it.type == PieceType.ROOK } == true &&
                                    !isSquareAttacked(state, Square(7, 3), opp) &&
                                    !isSquareAttacked(state, Square(7, 2), opp)
                                ) {
                                    moves.add(ChessMove(from, Square(7, 2), isCastleQueenSide = true))
                                }
                            } else if (color == PieceColor.BLACK && r == 0 && c == 4) {
                                if (state.castling.blackKingSide &&
                                    b[0][5] == null && b[0][6] == null &&
                                    b[0][7]?.let { it.color == PieceColor.BLACK && it.type == PieceType.ROOK } == true &&
                                    !isSquareAttacked(state, Square(0, 5), opp) &&
                                    !isSquareAttacked(state, Square(0, 6), opp)
                                ) {
                                    moves.add(ChessMove(from, Square(0, 6), isCastleKingSide = true))
                                }
                                if (state.castling.blackQueenSide &&
                                    b[0][3] == null && b[0][2] == null && b[0][1] == null &&
                                    b[0][0]?.let { it.color == PieceColor.BLACK && it.type == PieceType.ROOK } == true &&
                                    !isSquareAttacked(state, Square(0, 3), opp) &&
                                    !isSquareAttacked(state, Square(0, 2), opp)
                                ) {
                                    moves.add(ChessMove(from, Square(0, 2), isCastleQueenSide = true))
                                }
                            }
                        }
                    }
                }
            }
        }
        return moves
    }

    private fun addSlidingMoves(
        b: Array<Array<ChessPiece?>>,
        from: Square,
        color: PieceColor,
        dirs: Array<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        val opp = color.opposite()
        for ((dr, dc) in dirs) {
            var nr = from.row + dr
            var nc = from.col + dc
            while (nr in 0..7 && nc in 0..7) {
                val target = b[nr][nc]
                if (target == null) {
                    out.add(ChessMove(from, Square(nr, nc)))
                } else {
                    if (target.color == opp) {
                        out.add(ChessMove(from, Square(nr, nc), isCapture = true))
                    }
                    break
                }
                nr += dr
                nc += dc
            }
        }
    }

    fun applyMove(state: BoardState, move: ChessMove): BoardState {
        val nb = state.copyBoard()
        val moving = nb[move.from.row][move.from.col] ?: return state
        val captured = nb[move.to.row][move.to.col]
        nb[move.from.row][move.from.col] = null

        if (move.isEnPassant) {
            nb[move.from.row][move.to.col] = null
        }

        val placedPiece = if (move.promotion != null) ChessPiece(moving.color, move.promotion) else moving
        nb[move.to.row][move.to.col] = placedPiece

        if (move.isCastleKingSide) {
            nb[move.from.row][5] = nb[move.from.row][7]
            nb[move.from.row][7] = null
        } else if (move.isCastleQueenSide) {
            nb[move.from.row][3] = nb[move.from.row][0]
            nb[move.from.row][0] = null
        }

        var c = state.castling
        if (moving.type == PieceType.KING) {
            c = if (moving.color == PieceColor.WHITE) {
                c.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                c.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) c = c.copy(whiteQueenSide = false)
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) c = c.copy(whiteKingSide = false)
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) c = c.copy(blackQueenSide = false)
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) c = c.copy(blackKingSide = false)

        val newEp = if (moving.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val halfClock = if (moving.type == PieceType.PAWN || captured != null || move.isEnPassant) 0 else state.halfMoveClock + 1
        val fullNum = if (state.turn == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber
        return BoardState(nb, state.turn.opposite(), c, newEp, halfClock, fullNum)
    }

    fun moveFromUci(state: BoardState, uci: String): ChessMove? {
        if (uci.length < 4) return null
        val from = Square.fromAlgebraic(uci.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(uci.substring(2, 4)) ?: return null
        val promo = uci.getOrNull(4)?.let { PieceType.fromChar(it) }
        return generateLegalMoves(state).firstOrNull {
            it.from == from && it.to == to && (it.promotion == promo || (promo == null && it.promotion == PieceType.QUEEN))
        }
    }

    fun toSan(state: BoardState, move: ChessMove): String {
        if (move.isCastleKingSide) return withCheckSuffix(state, move, "O-O")
        if (move.isCastleQueenSide) return withCheckSuffix(state, move, "O-O-O")
        val piece = state.pieceAt(move.from) ?: return move.toUci()
        val sb = StringBuilder()
        if (piece.type == PieceType.PAWN) {
            if (move.isCapture) sb.append(move.from.toAlgebraic()[0])
        } else {
            sb.append(piece.type.symbol)
            val others = generateLegalMoves(state).filter {
                it.from != move.from && it.to == move.to && state.pieceAt(it.from)?.type == piece.type
            }
            if (others.isNotEmpty()) {
                if (others.none { it.from.col == move.from.col }) sb.append(move.from.toAlgebraic()[0])
                else if (others.none { it.from.row == move.from.row }) sb.append(move.from.toAlgebraic()[1])
                else sb.append(move.from.toAlgebraic())
            }
        }
        if (move.isCapture) sb.append('x')
        sb.append(move.to.toAlgebraic())
        if (move.promotion != null) {
            sb.append('=').append(move.promotion.symbol)
        }
        return withCheckSuffix(state, move, sb.toString())
    }

    private fun withCheckSuffix(state: BoardState, move: ChessMove, base: String): String {
        val next = applyMove(state, move)
        return when (gameStatus(next)) {
            GameStatus.CHECKMATE_WHITE_WINS, GameStatus.CHECKMATE_BLACK_WINS -> "$base#"
            GameStatus.CHECK -> "$base+"
            else -> base
        }
    }

    fun gameStatus(state: BoardState): GameStatus {
        val legal = generateLegalMoves(state)
        val inCheck = isInCheck(state, state.turn)
        if (legal.isEmpty()) {
            return if (inCheck) {
                if (state.turn == PieceColor.WHITE) GameStatus.CHECKMATE_BLACK_WINS
                else GameStatus.CHECKMATE_WHITE_WINS
            } else {
                GameStatus.STALEMATE
            }
        }
        if (state.halfMoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
        if (isInsufficientMaterial(state)) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        return if (inCheck) GameStatus.CHECK else GameStatus.ACTIVE
    }

    private fun isInsufficientMaterial(state: BoardState): Boolean {
        val pieces = mutableListOf<ChessPiece>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c]
                if (p != null && p.type != PieceType.KING) pieces.add(p)
            }
        }
        if (pieces.isEmpty()) return true
        if (pieces.size == 1 && (pieces[0].type == PieceType.KNIGHT || pieces[0].type == PieceType.BISHOP)) return true
        return false
    }

    fun capturedPieces(movesUci: List<String>, startFen: String = START_FEN): Pair<List<ChessPiece>, List<ChessPiece>> {
        var state = fromFen(startFen)
        val capturedByWhite = mutableListOf<ChessPiece>()
        val capturedByBlack = mutableListOf<ChessPiece>()
        for (uci in movesUci) {
            val move = moveFromUci(state, uci) ?: break
            val target = if (move.isEnPassant) {
                state.board[move.from.row][move.to.col]
            } else {
                state.pieceAt(move.to)
            }
            if (target != null) {
                if (state.turn == PieceColor.WHITE) capturedByWhite.add(target)
                else capturedByBlack.add(target)
            }
            state = applyMove(state, move)
        }
        return capturedByWhite.sortedByDescending { it.type.value } to capturedByBlack.sortedByDescending { it.type.value }
    }

    fun materialAdvantage(state: BoardState): Int {
        var white = 0
        var black = 0
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c] ?: continue
                if (p.type == PieceType.KING) continue
                if (p.color == PieceColor.WHITE) white += p.type.value / 100
                else black += p.type.value / 100
            }
        }
        return white - black
    }
}
