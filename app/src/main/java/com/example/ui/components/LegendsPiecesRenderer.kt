package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType

private fun DrawScope.drawOutlined(path: Path, fill: Color, stroke: Color, sw: Float) {
    drawPath(path, color = fill, style = Fill)
    drawPath(path, color = stroke, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * Custom Hikaru Nakamura chess pieces matching the white/purple and black/violet
 * pieces with the slanted glowing "H" monogram crest.
 */
internal fun DrawScope.drawHikaruPiece(
    piece: ChessPiece,
    variant: Int,
    w: Float,
    h: Float
) {
    val isWhite = piece.color == PieceColor.WHITE
    val body = when {
        isWhite && variant == 1 -> Color(0xFFF6F2FF)
        isWhite && variant == 2 -> Color(0xFFEDE9FE)
        isWhite && variant == 3 -> Color(0xFFF8FAFC)
        isWhite -> Color(0xFFF7F5FC)
        variant == 1 -> Color(0xFF150E24)
        variant == 2 -> Color(0xFF1E1338)
        variant == 3 -> Color(0xFF18181B)
        else -> Color(0xFF161024)
    }
    val accent = when (variant) {
        1 -> Color(0xFFC084FC)
        2 -> Color(0xFF7C3AED)
        3 -> Color(0xFFA78BFA)
        else -> Color(0xFFA855F7)
    }
    val stroke = if (isWhite) Color(0xFF2B1052) else accent
    val crestColor = if (isWhite) Color(0xFF6D28D9) else Color(0xFFC084FC)
    val sw = w * 0.042f

    // Subtle purple smoke glow under base
    drawOval(
        brush = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.87f),
            radius = w * 0.34f
        ),
        topLeft = Offset(w * 0.16f, h * 0.78f),
        size = Size(w * 0.68f, h * 0.17f)
    )

    drawLegendSilhouette(piece.type, body, stroke, accent, sw, w, h, hasGoldCrown = false)
    drawSlantedHCrest(
        center = Offset(w * 0.50f, crestYFor(piece.type, h)),
        size = crestSizeFor(piece.type, w),
        color = crestColor,
        strokeW = w * 0.042f
    )
}

/**
 * Custom Magnus Carlsen chess pieces matching the ivory/gold and obsidian/gold
 * pieces with the crowned "M" monogram crest.
 */
internal fun DrawScope.drawMagnusPiece(
    piece: ChessPiece,
    variant: Int,
    w: Float,
    h: Float
) {
    val isWhite = piece.color == PieceColor.WHITE
    val body = when {
        isWhite && variant == 1 -> Color(0xFFFFFDF7)
        isWhite && variant == 2 -> Color(0xFFF5F2EA)
        isWhite && variant == 3 -> Color(0xFFFAFAFA)
        isWhite -> Color(0xFFFAF6EE)
        variant == 1 -> Color(0xFF101012)
        variant == 2 -> Color(0xFF181614)
        variant == 3 -> Color(0xFF1B1D21)
        else -> Color(0xFF121214)
    }
    val gold = when (variant) {
        1 -> Color(0xFFF5D06A)
        2 -> Color(0xFFD9A640)
        3 -> Color(0xFFE5C158)
        else -> Color(0xFFE8B949)
    }
    val stroke = if (isWhite) Color(0xFF231F18) else gold
    val crestColor = if (isWhite) Color(0xFF1D1A16) else Color(0xFFF6F2E8)
    val sw = w * 0.042f

    // Warm golden rim aura under base
    drawOval(
        brush = Brush.radialGradient(
            listOf(gold.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.87f),
            radius = w * 0.34f
        ),
        topLeft = Offset(w * 0.16f, h * 0.78f),
        size = Size(w * 0.68f, h * 0.17f)
    )

    drawLegendSilhouette(piece.type, body, stroke, gold, sw, w, h, hasGoldCrown = true)
    drawMagnusMCrest(
        center = Offset(w * 0.50f, crestYFor(piece.type, h)),
        size = crestSizeFor(piece.type, w),
        color = crestColor,
        crownColor = gold,
        strokeW = w * 0.040f
    )
}

private fun crestYFor(type: PieceType, h: Float): Float = when (type) {
    PieceType.PAWN -> h * 0.70f
    PieceType.ROOK -> h * 0.58f
    PieceType.KNIGHT -> h * 0.67f
    PieceType.BISHOP -> h * 0.68f
    PieceType.QUEEN -> h * 0.61f
    PieceType.KING -> h * 0.59f
}

private fun crestSizeFor(type: PieceType, w: Float): Float = when (type) {
    PieceType.PAWN -> w * 0.21f
    PieceType.ROOK -> w * 0.24f
    PieceType.KNIGHT -> w * 0.18f
    PieceType.BISHOP -> w * 0.19f
    PieceType.QUEEN -> w * 0.24f
    PieceType.KING -> w * 0.26f
}

private fun DrawScope.drawLegendSilhouette(
    type: PieceType,
    body: Color,
    stroke: Color,
    trim: Color,
    sw: Float,
    w: Float,
    h: Float,
    hasGoldCrown: Boolean
) {
    when (type) {
        PieceType.PAWN -> {
            val base = Path().apply {
                moveTo(w * 0.24f, h * 0.88f)
                lineTo(w * 0.76f, h * 0.88f)
                quadraticTo(w * 0.72f, h * 0.70f, w * 0.60f, h * 0.60f)
                lineTo(w * 0.57f, h * 0.44f)
                lineTo(w * 0.43f, h * 0.44f)
                lineTo(w * 0.40f, h * 0.60f)
                quadraticTo(w * 0.28f, h * 0.70f, w * 0.24f, h * 0.88f)
                close()
            }
            drawOutlined(base, body, stroke, sw)
            drawRoundRect(trim, Offset(w * 0.27f, h * 0.80f), Size(w * 0.46f, h * 0.042f), CornerRadius(5f, 5f))
            drawRoundRect(trim, Offset(w * 0.37f, h * 0.43f), Size(w * 0.26f, h * 0.04f), CornerRadius(4f, 4f))
            drawCircle(body, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.30f))
            drawCircle(stroke, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.30f), style = Stroke(sw))
            if (hasGoldCrown) {
                drawCircle(trim, radius = w * 0.042f, center = Offset(w * 0.50f, h * 0.12f))
            }
        }

        PieceType.ROOK -> {
            val p = Path().apply {
                moveTo(w * 0.19f, h * 0.88f)
                lineTo(w * 0.81f, h * 0.88f)
                lineTo(w * 0.75f, h * 0.75f)
                lineTo(w * 0.69f, h * 0.70f)
                lineTo(w * 0.67f, h * 0.36f)
                lineTo(w * 0.78f, h * 0.29f)
                lineTo(w * 0.78f, h * 0.17f)
                lineTo(w * 0.64f, h * 0.17f)
                lineTo(w * 0.64f, h * 0.25f)
                lineTo(w * 0.57f, h * 0.25f)
                lineTo(w * 0.57f, h * 0.17f)
                lineTo(w * 0.43f, h * 0.17f)
                lineTo(w * 0.43f, h * 0.25f)
                lineTo(w * 0.36f, h * 0.25f)
                lineTo(w * 0.36f, h * 0.17f)
                lineTo(w * 0.22f, h * 0.17f)
                lineTo(w * 0.22f, h * 0.29f)
                lineTo(w * 0.33f, h * 0.36f)
                lineTo(w * 0.31f, h * 0.70f)
                lineTo(w * 0.25f, h * 0.75f)
                close()
            }
            drawOutlined(p, body, stroke, sw)
            drawRoundRect(trim, Offset(w * 0.23f, h * 0.79f), Size(w * 0.54f, h * 0.048f), CornerRadius(5f, 5f))
            drawRoundRect(trim, Offset(w * 0.30f, h * 0.34f), Size(w * 0.40f, h * 0.044f), CornerRadius(4f, 4f))
            if (hasGoldCrown) {
                drawLine(trim, Offset(w * 0.24f, h * 0.18f), Offset(w * 0.76f, h * 0.18f), strokeWidth = sw * 1.1f)
            } else {
                drawLine(trim, Offset(w * 0.50f, h * 0.17f), Offset(w * 0.50f, h * 0.09f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
                drawLine(trim, Offset(w * 0.43f, h * 0.12f), Offset(w * 0.57f, h * 0.12f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            }
        }

        PieceType.KNIGHT -> {
            val base = Path().apply {
                moveTo(w * 0.20f, h * 0.88f)
                lineTo(w * 0.80f, h * 0.88f)
                lineTo(w * 0.75f, h * 0.73f)
                quadraticTo(w * 0.82f, h * 0.40f, w * 0.60f, h * 0.18f)
                lineTo(w * 0.55f, h * 0.09f)
                lineTo(w * 0.44f, h * 0.17f)
                quadraticTo(w * 0.24f, h * 0.25f, w * 0.19f, h * 0.45f)
                lineTo(w * 0.29f, h * 0.53f)
                lineTo(w * 0.46f, h * 0.46f)
                quadraticTo(w * 0.36f, h * 0.62f, w * 0.25f, h * 0.73f)
                close()
            }
            drawOutlined(base, body, stroke, sw)
            drawRoundRect(trim, Offset(w * 0.23f, h * 0.79f), Size(w * 0.54f, h * 0.048f), CornerRadius(5f, 5f))
            // Sculpted accent mane ridge
            val mane = Path().apply {
                moveTo(w * 0.58f, h * 0.18f)
                quadraticTo(w * 0.79f, h * 0.38f, w * 0.71f, h * 0.66f)
            }
            drawPath(mane, color = trim, style = Stroke(width = sw * 1.35f, cap = StrokeCap.Round))
            drawCircle(trim, radius = w * 0.036f, center = Offset(w * 0.38f, h * 0.31f))
        }

        PieceType.BISHOP -> {
            val p = Path().apply {
                moveTo(w * 0.22f, h * 0.88f)
                lineTo(w * 0.78f, h * 0.88f)
                quadraticTo(w * 0.72f, h * 0.72f, w * 0.61f, h * 0.66f)
                quadraticTo(w * 0.75f, h * 0.45f, w * 0.54f, h * 0.20f)
                lineTo(w * 0.46f, h * 0.20f)
                quadraticTo(w * 0.25f, h * 0.45f, w * 0.39f, h * 0.66f)
                quadraticTo(w * 0.28f, h * 0.72f, w * 0.22f, h * 0.88f)
                close()
            }
            drawOutlined(p, body, stroke, sw)
            drawRoundRect(trim, Offset(w * 0.26f, h * 0.80f), Size(w * 0.48f, h * 0.044f), CornerRadius(5f, 5f))
            drawCircle(trim, radius = w * 0.068f, center = Offset(w * 0.50f, h * 0.14f))
            // Glowing diamond inlay on mitre
            val gem = Path().apply {
                moveTo(w * 0.50f, h * 0.30f)
                lineTo(w * 0.58f, h * 0.42f)
                lineTo(w * 0.50f, h * 0.53f)
                lineTo(w * 0.42f, h * 0.42f)
                close()
            }
            drawPath(gem, color = trim)
        }

        PieceType.QUEEN -> {
            val bodyPath = Path().apply {
                moveTo(w * 0.20f, h * 0.88f)
                lineTo(w * 0.80f, h * 0.88f)
                lineTo(w * 0.74f, h * 0.74f)
                lineTo(w * 0.67f, h * 0.68f)
                lineTo(w * 0.65f, h * 0.41f)
                lineTo(w * 0.35f, h * 0.41f)
                lineTo(w * 0.33f, h * 0.68f)
                lineTo(w * 0.26f, h * 0.74f)
                close()
            }
            drawOutlined(bodyPath, body, stroke, sw)
            drawRoundRect(trim, Offset(w * 0.24f, h * 0.79f), Size(w * 0.52f, h * 0.048f), CornerRadius(5f, 5f))
            // Regal crown top
            val crown = Path().apply {
                moveTo(w * 0.32f, h * 0.42f)
                lineTo(w * 0.18f, h * 0.20f)
                lineTo(w * 0.36f, h * 0.31f)
                lineTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.64f, h * 0.31f)
                lineTo(w * 0.82f, h * 0.20f)
                lineTo(w * 0.68f, h * 0.42f)
                close()
            }
            drawOutlined(crown, if (hasGoldCrown) trim else body, stroke, sw * 0.9f)
            listOf(0.18f to 0.18f, 0.50f to 0.10f, 0.82f to 0.18f).forEach { (cx, cy) ->
                drawCircle(trim, radius = w * 0.048f, center = Offset(w * cx, h * cy))
            }
            drawCircle(trim, radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.34f))
        }

        PieceType.KING -> {
            val base = Path().apply {
                moveTo(w * 0.19f, h * 0.88f)
                lineTo(w * 0.81f, h * 0.88f)
                lineTo(w * 0.75f, h * 0.72f)
                lineTo(w * 0.68f, h * 0.66f)
                lineTo(w * 0.69f, h * 0.38f)
                lineTo(w * 0.76f, h * 0.28f)
                quadraticTo(w * 0.62f, h * 0.22f, w * 0.50f, h * 0.26f)
                quadraticTo(w * 0.38f, h * 0.22f, w * 0.24f, h * 0.28f)
                lineTo(w * 0.31f, h * 0.38f)
                lineTo(w * 0.32f, h * 0.66f)
                lineTo(w * 0.25f, h * 0.72f)
                close()
            }
            drawOutlined(base, body, stroke, sw)
            drawRoundRect(trim, Offset(w * 0.23f, h * 0.79f), Size(w * 0.54f, h * 0.05f), CornerRadius(5f, 5f))
            drawRoundRect(trim, Offset(w * 0.28f, h * 0.36f), Size(w * 0.44f, h * 0.044f), CornerRadius(4f, 4f))
            // Bold King Cross
            drawLine(trim, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.26f), strokeWidth = sw * 1.65f, cap = StrokeCap.Round)
            drawLine(trim, Offset(w * 0.40f, h * 0.15f), Offset(w * 0.60f, h * 0.15f), strokeWidth = sw * 1.55f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawSlantedHCrest(center: Offset, size: Float, color: Color, strokeW: Float) {
    val hw = size * 0.44f
    val hh = size * 0.50f
    val slant = size * 0.14f
    // Left vertical bar
    drawLine(
        color = color,
        start = Offset(center.x - hw + slant, center.y - hh),
        end = Offset(center.x - hw - slant, center.y + hh),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    // Right vertical bar
    drawLine(
        color = color,
        start = Offset(center.x + hw + slant, center.y - hh),
        end = Offset(center.x + hw - slant, center.y + hh),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    // Crossbar
    drawLine(
        color = color,
        start = Offset(center.x - hw, center.y),
        end = Offset(center.x + hw, center.y),
        strokeWidth = strokeW * 0.9f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawMagnusMCrest(
    center: Offset,
    size: Float,
    color: Color,
    crownColor: Color,
    strokeW: Float
) {
    val hw = size * 0.48f
    val hh = size * 0.44f
    val mPath = Path().apply {
        moveTo(center.x - hw, center.y + hh)
        lineTo(center.x - hw * 0.68f, center.y - hh * 0.65f)
        lineTo(center.x, center.y + hh * 0.28f)
        lineTo(center.x + hw * 0.68f, center.y - hh * 0.65f)
        lineTo(center.x + hw, center.y + hh)
    }
    drawPath(mPath, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Tiny floating crown above M
    val cw = size * 0.52f
    val ch = size * 0.22f
    val cy = center.y - hh - ch * 0.35f
    val cPath = Path().apply {
        moveTo(center.x - cw * 0.42f, cy + ch * 0.5f)
        lineTo(center.x - cw * 0.52f, cy - ch * 0.35f)
        lineTo(center.x - cw * 0.18f, cy + ch * 0.08f)
        lineTo(center.x, cy - ch * 0.55f)
        lineTo(center.x + cw * 0.18f, cy + ch * 0.08f)
        lineTo(center.x + cw * 0.52f, cy - ch * 0.35f)
        lineTo(center.x + cw * 0.42f, cy + ch * 0.5f)
        close()
    }
    drawPath(cPath, color = crownColor)
}
