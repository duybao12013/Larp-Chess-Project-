package com.example.chess

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: Char, val value: Int) {
    PAWN('P', 100),
    KNIGHT('N', 320),
    BISHOP('B', 330),
    ROOK('R', 500),
    QUEEN('Q', 900),
    KING('K', 20000);

    companion object {
        fun fromChar(c: Char): PieceType? = when (c.uppercaseChar()) {
            'P' -> PAWN
            'N' -> KNIGHT
            'B' -> BISHOP
            'R' -> ROOK
            'Q' -> QUEEN
            'K' -> KING
            else -> null
        }
    }
}

data class ChessPiece(
    val color: PieceColor,
    val type: PieceType
) {
    fun fenChar(): Char {
        val c = type.symbol
        return if (color == PieceColor.WHITE) c else c.lowercaseChar()
    }

    fun unicodeGlyph(): String = when (color) {
        PieceColor.WHITE -> when (type) {
            PieceType.KING -> "\u2654"
            PieceType.QUEEN -> "\u2655"
            PieceType.ROOK -> "\u2656"
            PieceType.BISHOP -> "\u2657"
            PieceType.KNIGHT -> "\u2658"
            PieceType.PAWN -> "\u2659"
        }
        PieceColor.BLACK -> when (type) {
            PieceType.KING -> "\u265A"
            PieceType.QUEEN -> "\u265B"
            PieceType.ROOK -> "\u265C"
            PieceType.BISHOP -> "\u265D"
            PieceType.KNIGHT -> "\u265E"
            PieceType.PAWN -> "\u265F"
        }
    }
}

data class Square(val row: Int, val col: Int) {
    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }

    companion object {
        fun fromAlgebraic(s: String): Square? {
            if (s.length < 2) return null
            val col = s[0] - 'a'
            val row = 8 - (s[1] - '0')
            val sq = Square(row, col)
            return if (sq.isValid()) sq else null
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCapture: Boolean = false,
    val isEnPassant: Boolean = false,
    val isCastleKingSide: Boolean = false,
    val isCastleQueenSide: Boolean = false
) {
    fun toUci(): String {
        val promo = when (promotion) {
            PieceType.QUEEN -> "q"
            PieceType.ROOK -> "r"
            PieceType.BISHOP -> "b"
            PieceType.KNIGHT -> "n"
            else -> ""
        }
        return "${from.toAlgebraic()}${to.toAlgebraic()}$promo"
    }
}

enum class GameStatus {
    ACTIVE,
    CHECK,
    CHECKMATE_WHITE_WINS,
    CHECKMATE_BLACK_WINS,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT_MATERIAL;

    val isGameOver: Boolean
        get() = this != ACTIVE && this != CHECK
}

enum class MoveClassification(val badge: String, val labelEn: String, val labelVi: String) {
    BRILLIANT("!!", "Brilliant", "Nước đi thiên tài"),
    BEST("!", "Best", "Tốt nhất"),
    GOOD("", "Good", "Tốt"),
    INACCURACY("?!", "Inaccuracy", "Chưa chính xác"),
    MISTAKE("?", "Mistake", "Sai lầm"),
    BLUNDER("??", "Blunder", "Sai lầm nghiêm trọng")
}

data class EvaluatedMove(
    val moveIndex: Int,
    val san: String,
    val uci: String,
    val fenBefore: String,
    val fenAfter: String,
    val playedBy: PieceColor,
    val evalBeforeCp: Int,
    val evalAfterCp: Int,
    val cpLoss: Int,
    val classification: MoveClassification,
    val bestMoveUci: String?,
    val bestMoveSan: String?
)

data class GameAnalysisResult(
    val moves: List<EvaluatedMove>,
    val accuracyWhite: Int,
    val accuracyBlack: Int,
    val brilliantCount: Int,
    val bestCount: Int,
    val inaccuracyCount: Int,
    val mistakeCount: Int,
    val blunderCount: Int
)

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFen(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    companion object {
        fun fromFen(s: String): CastlingRights = CastlingRights(
            whiteKingSide = 'K' in s,
            whiteQueenSide = 'Q' in s,
            blackKingSide = 'k' in s,
            blackQueenSide = 'q' in s
        )
    }
}

data class BoardState(
    val board: Array<Array<ChessPiece?>>,
    val turn: PieceColor = PieceColor.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1
) {
    fun pieceAt(sq: Square): ChessPiece? = if (sq.isValid()) board[sq.row][sq.col] else null

    fun copyBoard(): Array<Array<ChessPiece?>> = Array(8) { r -> board[r].copyOf() }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BoardState) return false
        return turn == other.turn &&
            castling == other.castling &&
            enPassantTarget == other.enPassantTarget &&
            halfMoveClock == other.halfMoveClock &&
            fullMoveNumber == other.fullMoveNumber &&
            board.contentDeepEquals(other.board)
    }

    override fun hashCode(): Int {
        var result = board.contentDeepHashCode()
        result = 31 * result + turn.hashCode()
        result = 31 * result + castling.hashCode()
        result = 31 * result + (enPassantTarget?.hashCode() ?: 0)
        result = 31 * result + halfMoveClock
        result = 31 * result + fullMoveNumber
        return result
    }
}

enum class AiDifficulty(val depth: Int, val jitterCp: Int, val elo: Int, val labelEn: String, val labelVi: String) {
    BEGINNER(1, 220, 600, "Beginner", "Mới chơi"),
    CASUAL(2, 95, 1000, "Casual", "Cơ bản"),
    CLUB(2, 20, 1400, "Club", "Câu lạc bộ"),
    MASTER(3, 0, 1850, "Master", "Kiện tướng")
}
