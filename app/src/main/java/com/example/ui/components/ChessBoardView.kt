package com.example.ui.components

import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import com.example.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BoardState
import com.example.chess.ChessEngine
import com.example.chess.ChessPiece
import com.example.chess.MoveClassification
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.BoardTheme
import com.example.data.LarpStylePack
import com.example.data.PieceStyle
import com.example.ui.theme.BestGreen
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.InaccuracyAmber
import com.example.ui.theme.MistakeOrange
import com.example.ui.theme.colors

fun MoveClassification.badgeColor(): Color = when (this) {
    MoveClassification.BRILLIANT -> BrilliantTeal
    MoveClassification.BEST -> BestGreen
    MoveClassification.GOOD -> BestGreen
    MoveClassification.INACCURACY -> InaccuracyAmber
    MoveClassification.MISTAKE -> MistakeOrange
    MoveClassification.BLUNDER -> BlunderRed
}

@Composable
fun ChessBoardView(
    state: BoardState,
    boardTheme: BoardTheme,
    pieceStyle: PieceStyle,
    flipped: Boolean = false,
    selectedSquare: Square? = null,
    legalTargets: Set<Square> = emptySet(),
    lastMove: Pair<Square, Square>? = null,
    showLegalHints: Boolean = true,
    moveBadge: Pair<Square, MoveClassification>? = null,
    customMoveBadge: Pair<Square, String>? = null,
    customMoveBadgeColor: Color? = null,
    interactive: Boolean = true,
    showCoordinates: Boolean = true,
    activeStylePack: LarpStylePack = LarpStylePack.NONE,
    packPieceVariant: Int = 0,
    premove: Pair<Square, Square>? = null,
    premoveTargets: Set<Square> = emptySet(),
    onSquareClick: (Square) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val starBoard = activeStylePack == LarpStylePack.LE_QUANG_LIEM
    val palette = boardTheme.colors().let {
        if (starBoard) it.copy(light = Color(0xFFF2E4D0), dark = Color(0xFFB3161D)) else it
    }
    val inCheckKingSq = if (ChessEngine.isInCheck(state, state.turn)) {
        ChessEngine.findKing(state, state.turn)
    } else null

    // The position shown before this one, so a single move can be played out rather than jumped to.
    val shown = remember { arrayOfNulls<BoardState>(1) }
    val transition = remember(state) { moveTransition(shown[0], state, lastMove).also { shown[0] = state } }
    val clock = remember(state) { Animatable(0f) }
    LaunchedEffect(clock) {
        val duration = transition?.durationMs ?: return@LaunchedEffect
        clock.animateTo(duration.toFloat(), tween(duration, easing = LinearEasing))
    }
    val sliding by remember(clock) { derivedStateOf { transition != null && clock.value < SLIDE_MS } }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(12.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black, spotColor = Color.Black)
            .testTag("chess_board"),
        shape = RoundedCornerShape(14.dp),
        color = palette.dark
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val sqSize = maxWidth / 8
            Box(Modifier.fillMaxSize().graphicsLayer { translationX = mateShake(transition, clock.value, 5.dp.toPx()) }) {
                Column(
                    modifier = Modifier.fillMaxSize().drawWithContent {
                        drawContent()
                        // Faint enough to leave pieces and highlights readable.
                        if (starBoard) drawStar(center, size.minDimension * 0.24f, Color(0x66FFD24A))
                    }
                ) {
                    for (displayRow in 0..7) {
                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            for (displayCol in 0..7) {
                                val row = if (flipped) 7 - displayRow else displayRow
                                val col = if (flipped) 7 - displayCol else displayCol
                                val sq = Square(row, col)
                                val isLight = (row + col) % 2 == 0
                                val isSelected = selectedSquare == sq
                                val isLast = lastMove != null && (lastMove.first == sq || lastMove.second == sq)
                                val isPremove = premove != null && (premove.first == sq || premove.second == sq)
                                val isPremoveHint = sq in premoveTargets
                                val isLegal = showLegalHints && sq in legalTargets
                                val isChecked = inCheckKingSq == sq
                                val piece = state.pieceAt(sq)

                                val bgColor = when {
                                    isPremove -> if (isLight) Color(0xFFE07A5F) else Color(0xFFC14953)
                                    isSelected || isLast -> if (isLight) palette.highlightLight else palette.highlightDark
                                    else -> if (isLight) palette.light else palette.dark
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .background(bgColor)
                                        .then(
                                            if (interactive) Modifier.clickable { onSquareClick(sq) } else Modifier
                                        )
                                        .semantics {
                                            contentDescription = buildString {
                                                append(sq.toAlgebraic())
                                                if (piece != null) append(" ${piece.color.name.lowercase()} ${piece.type.name.lowercase()}")
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isChecked) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.radialGradient(
                                                        listOf(BlunderRed.copy(alpha = 0.85f), Color.Transparent)
                                                    )
                                                )
                                        )
                                    }

                                    // Rank / file coordinates
                                    if (showCoordinates && displayCol == 0) {
                                        Text(
                                            text = "${8 - row}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) palette.dark else palette.light,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(start = 2.dp, top = 1.dp)
                                        )
                                    }
                                    if (showCoordinates && displayRow == 7) {
                                        Text(
                                            text = "${'a' + col}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) palette.dark else palette.light,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 2.dp, bottom = 0.dp)
                                        )
                                    }

                                    // Piece rendering. A piece still sliding here is drawn by MoveEffects.
                                    val arriving = sliding && (sq == transition?.to || sq == transition?.rookTo)
                                    if (piece != null && !arriving) {
                                        val pieceScale by animateFloatAsState(
                                            targetValue = if (isSelected) 1.12f else 1f,
                                            animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                                            label = "piece_scale"
                                        )
                                        ChessPieceGraphic(
                                            piece = piece,
                                            style = pieceStyle,
                                            size = sqSize * 0.86f,
                                            activeStylePack = activeStylePack,
                                            packPieceVariant = packPieceVariant,
                                            modifier = Modifier.scale(pieceScale)
                                        )
                                    }

                                    // Legal move hint
                                    if (isLegal || isPremoveHint) {
                                        val hintColor = if (isPremoveHint) Color(0xFFF59E0B).copy(alpha = 0.65f) else Color.Black.copy(alpha = 0.28f)
                                        if (piece != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(2.dp)
                                                    .border(
                                                        width = 3.5.dp,
                                                        color = hintColor,
                                                        shape = CircleShape
                                                    )
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(sqSize * 0.30f)
                                                    .clip(CircleShape)
                                                    .background(hintColor)
                                            )
                                        }
                                    }

                                    // Move classification badge (!!, !, ?!, ?, ??, or custom "Tricky?")
                                    val badgeText = when {
                                        customMoveBadge != null && customMoveBadge.first == sq -> customMoveBadge.second
                                        moveBadge != null && moveBadge.first == sq && moveBadge.second.badge.isNotEmpty() -> moveBadge.second.badge
                                        else -> ""
                                    }
                                    if (badgeText.isNotEmpty()) {
                                        val badgeColor = if (customMoveBadge != null && customMoveBadge.first == sq && customMoveBadgeColor != null) {
                                            customMoveBadgeColor
                                        } else {
                                            moveBadge?.second?.badgeColor() ?: BrilliantTeal
                                        }
                                        val isWide = badgeText.length > 2
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = if (isWide) 6.dp else 2.dp, y = (-4).dp)
                                                .then(
                                                    if (isWide) Modifier.clip(RoundedCornerShape(8.dp))
                                                    else Modifier.size(20.dp).clip(CircleShape)
                                                )
                                                .background(badgeColor)
                                                .border(1.5.dp, Color.White, if (isWide) RoundedCornerShape(8.dp) else CircleShape)
                                                .then(if (isWide) Modifier.padding(horizontal = 4.dp, vertical = 2.dp) else Modifier),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = badgeText,
                                                fontSize = if (isWide) 7.5.sp else 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                lineHeight = 9.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (transition != null) {
                    MoveEffects(
                        transition = transition,
                        clock = { clock.value },
                        sliding = sliding,
                        square = sqSize,
                        flipped = flipped,
                        tint = effectTint(activeStylePack)
                    ) { moving, pieceModifier ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            ChessPieceGraphic(
                                piece = moving,
                                style = pieceStyle,
                                size = sqSize * 0.86f,
                                activeStylePack = activeStylePack,
                                packPieceVariant = packPieceVariant,
                                modifier = pieceModifier
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniBoardPreview(
    fen: String,
    boardTheme: BoardTheme,
    pieceStyle: PieceStyle,
    modifier: Modifier = Modifier
) {
    val full = ChessEngine.fromFen(fen)
    val palette = boardTheme.colors()
    // Crop a 4x4 corner around active pieces (bottom-right / center-right matching LarpChess mockup)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0..3) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0..3) {
                        val isLight = (r + c) % 2 == 0
                        val piece = full.board[r * 2][c * 2 + (if (r == 0) 0 else 1).coerceAtMost(7 - c * 2)]
                        val displayPiece = when {
                            r == 1 && c == 1 -> ChessPiece(PieceColor.BLACK, PieceType.PAWN)
                            r == 3 && c == 2 -> ChessPiece(PieceColor.WHITE, PieceType.KING)
                            r == 0 && c == 3 -> ChessPiece(PieceColor.BLACK, PieceType.KING)
                            else -> piece
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(if (isLight) palette.light else palette.dark),
                            contentAlignment = Alignment.Center
                        ) {
                            if (displayPiece != null && (r == 1 && c == 1 || r == 3 && c == 2 || r == 0 && c == 3)) {
                                ChessPieceGraphic(piece = displayPiece, style = pieceStyle, size = 26.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.42f
        val a = Math.toRadians(-90.0 + i * 36.0)
        val x = center.x + r * kotlin.math.cos(a).toFloat()
        val y = center.y + r * kotlin.math.sin(a).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

private fun packSpriteRes(pack: LarpStylePack, piece: ChessPiece): Int? {
    val white = piece.color == PieceColor.WHITE
    return when (pack) {
        LarpStylePack.WITTY_ALIEN -> when (piece.type) {
            PieceType.PAWN -> if (white) R.drawable.pc_witty_white_pawn else R.drawable.pc_witty_black_pawn
            PieceType.ROOK -> if (white) R.drawable.pc_witty_white_rook else R.drawable.pc_witty_black_rook
            PieceType.KNIGHT -> if (white) R.drawable.pc_witty_white_knight else R.drawable.pc_witty_black_knight
            PieceType.BISHOP -> if (white) R.drawable.pc_witty_white_bishop else R.drawable.pc_witty_black_bishop
            PieceType.QUEEN -> if (white) R.drawable.pc_witty_white_queen else R.drawable.pc_witty_black_queen
            PieceType.KING -> if (white) R.drawable.pc_witty_white_king else R.drawable.pc_witty_black_king
        }
        LarpStylePack.LEVY_ROZMAN -> when (piece.type) {
            PieceType.PAWN -> if (white) R.drawable.pc_levy_white_pawn else R.drawable.pc_levy_black_pawn
            PieceType.ROOK -> if (white) R.drawable.pc_levy_white_rook else R.drawable.pc_levy_black_rook
            PieceType.KNIGHT -> if (white) R.drawable.pc_levy_white_knight else R.drawable.pc_levy_black_knight
            PieceType.BISHOP -> if (white) R.drawable.pc_levy_white_bishop else R.drawable.pc_levy_black_bishop
            PieceType.QUEEN -> if (white) R.drawable.pc_levy_white_queen else R.drawable.pc_levy_black_queen
            PieceType.KING -> if (white) R.drawable.pc_levy_white_king else R.drawable.pc_levy_black_king
        }
        LarpStylePack.HIKARU_NAKAMURA -> when (piece.type) {
            PieceType.PAWN -> if (white) R.drawable.pc_hikaru_white_pawn else R.drawable.pc_hikaru_black_pawn
            PieceType.ROOK -> if (white) R.drawable.pc_hikaru_white_rook else R.drawable.pc_hikaru_black_rook
            PieceType.KNIGHT -> if (white) R.drawable.pc_hikaru_white_knight else R.drawable.pc_hikaru_black_knight
            PieceType.BISHOP -> if (white) R.drawable.pc_hikaru_white_bishop else R.drawable.pc_hikaru_black_bishop
            PieceType.QUEEN -> if (white) R.drawable.pc_hikaru_white_queen else R.drawable.pc_hikaru_black_queen
            PieceType.KING -> if (white) R.drawable.pc_hikaru_white_king else R.drawable.pc_hikaru_black_king
        }
        LarpStylePack.MAGNUS_CARLSEN -> when (piece.type) {
            PieceType.PAWN -> if (white) R.drawable.pc_magnus_white_pawn else R.drawable.pc_magnus_black_pawn
            PieceType.ROOK -> if (white) R.drawable.pc_magnus_white_rook else R.drawable.pc_magnus_black_rook
            PieceType.KNIGHT -> if (white) R.drawable.pc_magnus_white_knight else R.drawable.pc_magnus_black_knight
            PieceType.BISHOP -> if (white) R.drawable.pc_magnus_white_bishop else R.drawable.pc_magnus_black_bishop
            PieceType.QUEEN -> if (white) R.drawable.pc_magnus_white_queen else R.drawable.pc_magnus_black_queen
            PieceType.KING -> if (white) R.drawable.pc_magnus_white_king else R.drawable.pc_magnus_black_king
        }
        else -> null
    }
}

/** The piece-set swatches recolour the accents by rotating the hue of the images. */
private fun packVariantFilter(pack: LarpStylePack, variant: Int): ColorFilter? {
    val degrees = when (pack) {
        LarpStylePack.WITTY_ALIEN -> floatArrayOf(0f, 160f, 80f, -60f)
        LarpStylePack.HIKARU_NAKAMURA -> floatArrayOf(0f, -35f, 35f, 65f)
        else -> floatArrayOf(0f, -25f, 170f, 100f)
    }.getOrElse(variant) { 0f }
    if (degrees == 0f) return null
    val rad = Math.toRadians(degrees.toDouble())
    val c = kotlin.math.cos(rad).toFloat()
    val s = kotlin.math.sin(rad).toFloat()
    val r = 0.213f
    val g = 0.715f
    val b = 0.072f
    return ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                r + c * (1 - r) - s * r, g - c * g - s * g, b - c * b + s * (1 - b), 0f, 0f,
                r - c * r + s * 0.143f, g + c * (1 - g) + s * 0.140f, b - c * b - s * 0.283f, 0f, 0f,
                r - c * r - s * (1 - r), g - c * g + s * g, b + c * (1 - b) + s * b, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
}

@Composable
fun ChessPieceGraphic(
    piece: ChessPiece,
    style: PieceStyle,
    size: Dp,
    activeStylePack: LarpStylePack = LarpStylePack.NONE,
    packPieceVariant: Int = 0,
    modifier: Modifier = Modifier
) {
    val fill = when {
        piece.color == PieceColor.WHITE && style == PieceStyle.ROYAL -> Color(0xFFFFF8E1)
        piece.color == PieceColor.WHITE -> Color(0xFFFBFDFB)
        style == PieceStyle.MODERN -> Color(0xFF1A2520)
        style == PieceStyle.ROYAL -> Color(0xFF28201B)
        else -> Color(0xFF2A2E2B)
    }
    val stroke = when {
        piece.color == PieceColor.WHITE -> Color(0xFF1F2722)
        style == PieceStyle.MODERN -> Color(0xFF6AE83A)
        style == PieceStyle.ROYAL -> Color(0xFFD9A640)
        else -> Color(0xFF111412)
    }
    val highlight = if (piece.color == PieceColor.WHITE) Color.White else Color.White.copy(alpha = 0.22f)

    // Creator style packs use pre-rendered piece images.
    val spriteRes = packSpriteRes(activeStylePack, piece)
    if (spriteRes != null) {
        Image(
            painter = painterResource(spriteRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = packVariantFilter(activeStylePack, packPieceVariant),
            modifier = modifier.size(size)
        )
        return
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.055f
        when (activeStylePack) {
            else -> when (piece.type) {
                PieceType.PAWN -> drawPawn(w, h, fill, stroke, highlight, sw)
                PieceType.ROOK -> drawRook(w, h, fill, stroke, highlight, sw)
                PieceType.KNIGHT -> drawKnight(w, h, fill, stroke, highlight, sw)
                PieceType.BISHOP -> drawBishop(w, h, fill, stroke, highlight, sw)
                PieceType.QUEEN -> drawQueen(w, h, fill, stroke, highlight, sw)
                PieceType.KING -> drawKing(w, h, fill, stroke, highlight, sw)
            }
        }
    }
}

private fun DrawScope.drawShapeBoth(path: Path, fill: Color, stroke: Color, sw: Float) {
    drawPath(path, color = fill, style = Fill)
    drawPath(path, color = stroke, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawPawn(w: Float, h: Float, fill: Color, stroke: Color, hi: Color, sw: Float) {
    val body = Path().apply {
        moveTo(w * 0.22f, h * 0.88f)
        lineTo(w * 0.78f, h * 0.88f)
        quadraticTo(w * 0.76f, h * 0.72f, w * 0.62f, h * 0.66f)
        lineTo(w * 0.58f, h * 0.44f)
        lineTo(w * 0.42f, h * 0.44f)
        lineTo(w * 0.38f, h * 0.66f)
        quadraticTo(w * 0.24f, h * 0.72f, w * 0.22f, h * 0.88f)
        close()
    }
    drawShapeBoth(body, fill, stroke, sw)
    drawCircle(color = fill, radius = w * 0.19f, center = Offset(w * 0.5f, h * 0.30f))
    drawCircle(color = stroke, radius = w * 0.19f, center = Offset(w * 0.5f, h * 0.30f), style = Stroke(sw))
    drawCircle(color = hi, radius = w * 0.06f, center = Offset(w * 0.44f, h * 0.24f))
}

private fun DrawScope.drawRook(w: Float, h: Float, fill: Color, stroke: Color, hi: Color, sw: Float) {
    val p = Path().apply {
        moveTo(w * 0.20f, h * 0.88f)
        lineTo(w * 0.80f, h * 0.88f)
        lineTo(w * 0.75f, h * 0.74f)
        lineTo(w * 0.68f, h * 0.74f)
        lineTo(w * 0.66f, h * 0.38f)
        lineTo(w * 0.76f, h * 0.32f)
        lineTo(w * 0.76f, h * 0.16f)
        lineTo(w * 0.62f, h * 0.16f)
        lineTo(w * 0.62f, h * 0.25f)
        lineTo(w * 0.56f, h * 0.25f)
        lineTo(w * 0.56f, h * 0.16f)
        lineTo(w * 0.44f, h * 0.16f)
        lineTo(w * 0.44f, h * 0.25f)
        lineTo(w * 0.38f, h * 0.25f)
        lineTo(w * 0.38f, h * 0.16f)
        lineTo(w * 0.24f, h * 0.16f)
        lineTo(w * 0.24f, h * 0.32f)
        lineTo(w * 0.34f, h * 0.38f)
        lineTo(w * 0.32f, h * 0.74f)
        lineTo(w * 0.25f, h * 0.74f)
        close()
    }
    drawShapeBoth(p, fill, stroke, sw)
    drawLine(hi, Offset(w * 0.40f, h * 0.42f), Offset(w * 0.40f, h * 0.70f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
}

private fun DrawScope.drawKnight(w: Float, h: Float, fill: Color, stroke: Color, hi: Color, sw: Float) {
    val p = Path().apply {
        moveTo(w * 0.20f, h * 0.88f)
        lineTo(w * 0.80f, h * 0.88f)
        lineTo(w * 0.74f, h * 0.74f)
        quadraticTo(w * 0.78f, h * 0.42f, w * 0.60f, h * 0.20f)
        lineTo(w * 0.56f, h * 0.10f)
        lineTo(w * 0.44f, h * 0.18f)
        quadraticTo(w * 0.26f, h * 0.26f, w * 0.20f, h * 0.46f)
        lineTo(w * 0.30f, h * 0.54f)
        lineTo(w * 0.46f, h * 0.46f)
        quadraticTo(w * 0.38f, h * 0.60f, w * 0.26f, h * 0.74f)
        close()
    }
    drawShapeBoth(p, fill, stroke, sw)
    drawCircle(color = stroke, radius = w * 0.04f, center = Offset(w * 0.38f, h * 0.32f))
    drawLine(hi, Offset(w * 0.54f, h * 0.28f), Offset(w * 0.62f, h * 0.50f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBishop(w: Float, h: Float, fill: Color, stroke: Color, hi: Color, sw: Float) {
    val p = Path().apply {
        moveTo(w * 0.22f, h * 0.88f)
        lineTo(w * 0.78f, h * 0.88f)
        quadraticTo(w * 0.72f, h * 0.74f, w * 0.60f, h * 0.70f)
        quadraticTo(w * 0.74f, h * 0.48f, w * 0.54f, h * 0.22f)
        lineTo(w * 0.46f, h * 0.22f)
        quadraticTo(w * 0.26f, h * 0.48f, w * 0.40f, h * 0.70f)
        quadraticTo(w * 0.28f, h * 0.74f, w * 0.22f, h * 0.88f)
        close()
    }
    drawShapeBoth(p, fill, stroke, sw)
    drawCircle(fill, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.16f))
    drawCircle(stroke, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.16f), style = Stroke(sw))
    drawLine(stroke, Offset(w * 0.48f, h * 0.36f), Offset(w * 0.59f, h * 0.48f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
    drawLine(hi, Offset(w * 0.42f, h * 0.40f), Offset(w * 0.40f, h * 0.58f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
}

private fun DrawScope.drawQueen(w: Float, h: Float, fill: Color, stroke: Color, hi: Color, sw: Float) {
    val p = Path().apply {
        moveTo(w * 0.22f, h * 0.88f)
        lineTo(w * 0.78f, h * 0.88f)
        lineTo(w * 0.72f, h * 0.72f)
        lineTo(w * 0.86f, h * 0.30f)
        lineTo(w * 0.64f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.18f)
        lineTo(w * 0.36f, h * 0.52f)
        lineTo(w * 0.14f, h * 0.30f)
        lineTo(w * 0.28f, h * 0.72f)
        close()
    }
    drawShapeBoth(p, fill, stroke, sw)
    listOf(0.14f to 0.26f, 0.50f to 0.14f, 0.86f to 0.26f).forEach { (cx, cy) ->
        drawCircle(fill, radius = w * 0.065f, center = Offset(w * cx, h * cy))
        drawCircle(stroke, radius = w * 0.065f, center = Offset(w * cx, h * cy), style = Stroke(sw * 0.85f))
    }
    drawLine(hi, Offset(w * 0.30f, h * 0.78f), Offset(w * 0.70f, h * 0.78f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
}

private fun DrawScope.drawKing(w: Float, h: Float, fill: Color, stroke: Color, hi: Color, sw: Float) {
    // Cross
    drawLine(stroke, Offset(w * 0.50f, h * 0.09f), Offset(w * 0.50f, h * 0.28f), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
    drawLine(stroke, Offset(w * 0.40f, h * 0.16f), Offset(w * 0.60f, h * 0.16f), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
    val p = Path().apply {
        moveTo(w * 0.22f, h * 0.88f)
        lineTo(w * 0.78f, h * 0.88f)
        lineTo(w * 0.73f, h * 0.70f)
        quadraticTo(w * 0.90f, h * 0.46f, w * 0.70f, h * 0.32f)
        quadraticTo(w * 0.58f, h * 0.26f, w * 0.50f, h * 0.38f)
        quadraticTo(w * 0.42f, h * 0.26f, w * 0.30f, h * 0.32f)
        quadraticTo(w * 0.10f, h * 0.46f, w * 0.27f, h * 0.70f)
        close()
    }
    drawShapeBoth(p, fill, stroke, sw)
    drawLine(hi, Offset(w * 0.30f, h * 0.78f), Offset(w * 0.70f, h * 0.78f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
}
