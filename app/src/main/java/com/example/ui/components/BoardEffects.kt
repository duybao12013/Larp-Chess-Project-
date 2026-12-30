package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.example.R
import com.example.chess.BoardState
import com.example.chess.ChessEngine
import com.example.chess.ChessPiece
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.LarpStylePack
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/** How long a piece takes to slide to its square. */
internal const val SLIDE_MS = 180

/** What one move changed on the board, so it can be played out instead of jumping. */
internal data class MoveTransition(
    val from: Square,
    val to: Square,
    /** The piece as it was before the move, so a promoting pawn travels as a pawn. */
    val piece: ChessPiece,
    val rookFrom: Square? = null,
    val rookTo: Square? = null,
    val capturedAt: Square? = null,
    val captured: ChessPiece? = null,
    val promoted: Boolean = false,
    /** The square of a king the move put in check. */
    val checkedKing: Square? = null,
    val mate: Boolean = false
) {
    /** Time until the last effect of this move has faded. */
    val durationMs: Int
        get() = when {
            mate -> 1400
            checkedKing != null -> 1100
            promoted -> 900
            capturedAt != null -> 560
            else -> SLIDE_MS
        }
}

/**
 * Returns the move that leads from [before] to [after], or null when [after] is not
 * one move further on (a new game, a take-back or a jump in analysis).
 */
internal fun moveTransition(before: BoardState?, after: BoardState, lastMove: Pair<Square, Square>?): MoveTransition? {
    if (before == null || lastMove == null) return null
    val (from, to) = lastMove
    val piece = before.pieceAt(from) ?: return null
    val arrived = after.pieceAt(to) ?: return null
    if (before.turn != piece.color || after.turn == piece.color) return null
    if (after.pieceAt(from) != null || arrived.color != piece.color) return null
    val promoted = arrived.type != piece.type
    if (promoted && piece.type != PieceType.PAWN) return null

    val capturedAt = when {
        before.pieceAt(to) != null -> to
        // A pawn moving sideways onto an empty square took en passant.
        piece.type == PieceType.PAWN && from.col != to.col -> Square(from.row, to.col)
        else -> null
    }
    val castled = piece.type == PieceType.KING && abs(to.col - from.col) == 2
    val king = if (ChessEngine.isInCheck(after, after.turn)) ChessEngine.findKing(after, after.turn) else null
    return MoveTransition(
        from = from,
        to = to,
        piece = piece,
        rookFrom = if (castled) Square(from.row, if (to.col > from.col) 7 else 0) else null,
        rookTo = if (castled) Square(from.row, (from.col + to.col) / 2) else null,
        capturedAt = capturedAt,
        captured = capturedAt?.let { before.pieceAt(it) },
        promoted = promoted,
        checkedKing = king,
        mate = king != null && ChessEngine.generateLegalMoves(after).isEmpty()
    )
}

/** Effect colour for each style pack. */
internal fun effectTint(pack: LarpStylePack): Color = when (pack) {
    LarpStylePack.WITTY_ALIEN -> Color(0xFF2DE2C8)
    LarpStylePack.BOBBY_FISCHER -> Color(0xFFFF5A4F)
    LarpStylePack.LEVY_ROZMAN -> Color(0xFFF4C430)
    LarpStylePack.HIKARU_NAKAMURA -> Color(0xFFB877FF)
    LarpStylePack.MAGNUS_CARLSEN -> Color(0xFFE8B949)
    LarpStylePack.LE_QUANG_LIEM -> Color(0xFFFFD24A)
    LarpStylePack.NONE -> Color(0xFFFFB347)
}

/** Sideways jolt of the board when a king is mated, in the same unit as [amplitude]. */
internal fun mateShake(transition: MoveTransition?, ms: Float, amplitude: Float): Float {
    if (transition?.mate != true) return 0f
    val t = (ms - SLIDE_MS) / 420f
    if (t <= 0f || t >= 1f) return 0f
    return sin(t * 6f * Math.PI.toFloat()) * amplitude * (1f - t)
}

private fun easeOut(t: Float): Float = 1f - (1f - t) * (1f - t)

/**
 * The layer above the squares while a move plays out: the sliding pieces, the burst of a
 * capture, ripples around a checked king, and the light of a promotion.
 * [clock] is the time since the move in milliseconds and is only read while drawing,
 * except through [sliding], which flips once when the pieces arrive.
 */
@Composable
internal fun MoveEffects(
    transition: MoveTransition,
    clock: () -> Float,
    sliding: Boolean,
    square: Dp,
    flipped: Boolean,
    tint: Color,
    pieceContent: @Composable (ChessPiece, Modifier) -> Unit
) {
    fun column(sq: Square) = if (flipped) 7 - sq.col else sq.col
    fun row(sq: Square) = if (flipped) 7 - sq.row else sq.row
    fun progress(): Float = easeOut((clock() / SLIDE_MS).coerceIn(0f, 1f))

    Box(Modifier.fillMaxSize().testTag("move_effects")) {
        if (sliding) {
            val captured = transition.captured
            val capturedAt = transition.capturedAt
            if (captured != null && capturedAt != null) {
                Box(
                    Modifier
                        .offset(x = square * column(capturedAt), y = square * row(capturedAt))
                        .size(square)
                        .graphicsLayer {
                            val p = progress()
                            alpha = 1f - p * p
                            scaleX = 1f - 0.4f * p
                            scaleY = 1f - 0.4f * p
                        }
                ) { pieceContent(captured, Modifier) }
            }

            SlidingPiece(
                square = square,
                startColumn = column(transition.from),
                startRow = row(transition.from),
                endColumn = column(transition.to),
                endRow = row(transition.to),
                progress = ::progress
            ) { pieceContent(transition.piece, Modifier) }

            // Castling carries the rook across at the same time.
            val rookFrom = transition.rookFrom
            val rookTo = transition.rookTo
            if (rookFrom != null && rookTo != null) {
                SlidingPiece(
                    square = square,
                    startColumn = column(rookFrom),
                    startRow = row(rookFrom),
                    endColumn = column(rookTo),
                    endRow = row(rookTo),
                    progress = ::progress
                ) { pieceContent(ChessPiece(transition.piece.color, PieceType.ROOK), Modifier) }
            }
        }

        if (transition.promoted) {
            // A pillar of light rising from the new piece.
            Image(
                painter = painterResource(R.drawable.fx_beam_gold),
                contentDescription = null,
                modifier = Modifier
                    .offset(
                        x = square * column(transition.to) - square * 0.75f,
                        y = square * row(transition.to) - square * 1.1f
                    )
                    .size(width = square * 2.5f, height = square * 2.1f)
                    .graphicsLayer {
                        val t = ((clock() - SLIDE_MS * 0.8f) / 700f).coerceIn(0f, 1f)
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleY = easeOut(t)
                        alpha = if (t <= 0f) 0f else 1f - t * t * t
                    }
            )
        }

        Canvas(Modifier.fillMaxSize()) {
            val ms = clock()
            val side = square.toPx()
            fun centre(sq: Square) = Offset((column(sq) + 0.5f) * side, (row(sq) + 0.5f) * side)

            transition.capturedAt?.let {
                burst(centre(it), side, (ms - SLIDE_MS * 0.7f) / 420f, tint, pieces = 14, seed = it.row * 8 + it.col)
            }
            if (transition.promoted) {
                burst(centre(transition.to), side, (ms - SLIDE_MS * 0.8f) / 650f, Color(0xFFFFD24A), pieces = 18, seed = 3)
            }
            transition.checkedKing?.let { king ->
                if (transition.mate) {
                    shockwave(centre(king), side, (ms - SLIDE_MS) / 1200f)
                    burst(centre(king), side * 1.6f, (ms - SLIDE_MS) / 900f, Color(0xFFFF5A4F), pieces = 24, seed = 11)
                } else {
                    ripples(centre(king), side, (ms - SLIDE_MS) / 900f)
                }
            }
        }
    }
}

/** One piece travelling between two squares, given as columns and rows on screen. */
@Composable
private fun SlidingPiece(
    square: Dp,
    startColumn: Int,
    startRow: Int,
    endColumn: Int,
    endRow: Int,
    progress: () -> Float,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .size(square)
            .offset {
                val side = square.toPx()
                val p = progress()
                IntOffset(
                    ((startColumn + (endColumn - startColumn) * p) * side).roundToInt(),
                    ((startRow + (endRow - startRow) * p) * side).roundToInt()
                )
            }
            .graphicsLayer {
                // A small lift in mid-flight.
                val lift = 1f + 0.1f * sin(progress() * Math.PI.toFloat())
                scaleX = lift
                scaleY = lift
            }
    ) { content() }
}

/** A flash, a widening ring and tumbling shards. [t] runs from 0 to 1. */
private fun DrawScope.burst(centre: Offset, side: Float, t: Float, tint: Color, pieces: Int, seed: Int) {
    if (t <= 0f || t >= 1f) return
    val out = easeOut(t)
    val fade = 1f - t
    val flash = max(0f, 1f - t * 3f)
    if (flash > 0f) drawCircle(Color.White.copy(alpha = 0.75f * flash), radius = side * (0.25f + 0.45f * out), center = centre)
    drawCircle(
        tint.copy(alpha = fade),
        radius = side * (0.3f + 0.75f * out),
        center = centre,
        style = Stroke(width = side * 0.09f * fade)
    )
    for (i in 0 until pieces) {
        val angle = i * 6.2832f / pieces + seed * 0.37f
        val reach = side * (0.55f + 0.6f * ((i * 7 + seed) % 5) / 4f)
        val at = Offset(
            centre.x + cos(angle) * reach * out,
            // A little gravity, so the shards fall as they fly.
            centre.y + sin(angle) * reach * out + side * 0.35f * t * t
        )
        val edge = side * 0.14f * (1f - 0.6f * t)
        rotate(degrees = t * 360f + i * 37f, pivot = at) {
            drawRect(
                color = if (i % 3 == 0) Color.White else tint,
                topLeft = Offset(at.x - edge / 2f, at.y - edge / 2f),
                size = Size(edge, edge),
                alpha = fade
            )
        }
    }
}

/** Two red rings running out from a king in check. */
private fun DrawScope.ripples(centre: Offset, side: Float, t: Float) {
    if (t <= 0f || t >= 1f) return
    for (ring in 0..1) {
        val local = t * 2f - ring
        if (local <= 0f || local >= 1f) continue
        drawCircle(
            Color(0xFFFF3B30).copy(alpha = (1f - local) * 0.95f),
            radius = side * (0.35f + 0.75f * easeOut(local)),
            center = centre,
            style = Stroke(width = side * 0.11f * (1f - local * 0.6f))
        )
    }
}

/** Three waves sweeping the whole board from the mated king. */
private fun DrawScope.shockwave(centre: Offset, side: Float, t: Float) {
    if (t <= 0f || t >= 1f) return
    for (ring in 0..2) {
        val local = (t - ring * 0.16f) / 0.62f
        if (local <= 0f || local >= 1f) continue
        drawCircle(
            (if (ring == 1) Color(0xFFFFD24A) else Color(0xFFFF3B30)).copy(alpha = (1f - local) * 0.9f),
            radius = side * (0.4f + 6.5f * easeOut(local)),
            center = centre,
            style = Stroke(width = side * 0.22f * (1f - local))
        )
    }
}
