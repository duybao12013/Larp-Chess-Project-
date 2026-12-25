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

private fun DrawScope.drawFilledOutlined(path: Path, fill: Color, stroke: Color, sw: Float) {
    drawPath(path, color = fill, style = Fill)
    drawPath(path, color = stroke, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * Custom Witty Aliens chess piece art matching the neon-green white set
 * and neon-purple black set from the creator showcase sheet.
 */
internal fun DrawScope.drawWittyAlienPiece(
    piece: ChessPiece,
    variant: Int,
    w: Float,
    h: Float
) {
    val isWhite = piece.color == PieceColor.WHITE
    val body = when {
        isWhite && variant == 1 -> Color(0xFFF3FDF0)
        isWhite && variant == 2 -> Color(0xFFEAF7F5)
        isWhite && variant == 3 -> Color(0xFFFFFCEB)
        isWhite -> Color(0xFFF4FAF6)
        else -> Color(0xFF1A1228)
    }
    val glow = when {
        isWhite && variant == 2 -> Color(0xFF22D3EE)
        isWhite && variant == 3 -> Color(0xFFFACC15)
        isWhite -> Color(0xFF7BFF2B)
        variant == 1 -> Color(0xFFC084FC)
        variant == 2 -> Color(0xFF38BDF8)
        variant == 3 -> Color(0xFFE879F9)
        else -> Color(0xFFB44CFF)
    }
    val stroke = if (isWhite) Color(0xFF152414) else glow.copy(alpha = 0.85f)
    val eyeColor = if (isWhite) Color(0xFF0A140A) else glow
    val robeColor = if (isWhite) glow.copy(alpha = 0.24f) else Color(0xFF2C1946)
    val sw = w * 0.042f

    // Glowing alien hover base aura
    drawOval(
        brush = Brush.radialGradient(
            listOf(glow.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.86f),
            radius = w * 0.36f
        ),
        topLeft = Offset(w * 0.14f, h * 0.77f),
        size = Size(w * 0.72f, h * 0.18f)
    )

    when (piece.type) {
        PieceType.PAWN -> {
            val base = Path().apply {
                moveTo(w * 0.23f, h * 0.88f)
                lineTo(w * 0.77f, h * 0.88f)
                quadraticTo(w * 0.72f, h * 0.68f, w * 0.60f, h * 0.62f)
                lineTo(w * 0.56f, h * 0.50f)
                lineTo(w * 0.44f, h * 0.50f)
                lineTo(w * 0.40f, h * 0.62f)
                quadraticTo(w * 0.28f, h * 0.68f, w * 0.23f, h * 0.88f)
                close()
            }
            drawFilledOutlined(base, body, stroke, sw)
            drawRoundRect(glow, Offset(w * 0.26f, h * 0.80f), Size(w * 0.48f, h * 0.045f), CornerRadius(6f, 6f))
            // Glowing alien orb head
            val head = Path().apply {
                moveTo(w * 0.50f, h * 0.16f)
                cubicTo(w * 0.74f, h * 0.16f, w * 0.74f, h * 0.42f, w * 0.50f, h * 0.56f)
                cubicTo(w * 0.26f, h * 0.42f, w * 0.26f, h * 0.16f, w * 0.50f, h * 0.16f)
                close()
            }
            drawFilledOutlined(head, body, stroke, sw)
            drawAlienEyes(w, h * 0.34f, eyeColor, glow, scale = 0.82f)
            drawCircle(glow, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.69f))
        }

        PieceType.ROOK -> {
            val p = Path().apply {
                moveTo(w * 0.19f, h * 0.88f)
                lineTo(w * 0.81f, h * 0.88f)
                lineTo(w * 0.75f, h * 0.74f)
                lineTo(w * 0.68f, h * 0.70f)
                lineTo(w * 0.66f, h * 0.40f)
                lineTo(w * 0.77f, h * 0.32f)
                lineTo(w * 0.77f, h * 0.18f)
                lineTo(w * 0.62f, h * 0.18f)
                lineTo(w * 0.62f, h * 0.26f)
                lineTo(w * 0.56f, h * 0.26f)
                lineTo(w * 0.56f, h * 0.18f)
                lineTo(w * 0.44f, h * 0.18f)
                lineTo(w * 0.44f, h * 0.26f)
                lineTo(w * 0.38f, h * 0.26f)
                lineTo(w * 0.38f, h * 0.18f)
                lineTo(w * 0.23f, h * 0.18f)
                lineTo(w * 0.23f, h * 0.32f)
                lineTo(w * 0.34f, h * 0.40f)
                lineTo(w * 0.32f, h * 0.70f)
                lineTo(w * 0.25f, h * 0.74f)
                close()
            }
            drawFilledOutlined(p, body, stroke, sw)
            // Antennae orbs on rook turret
            drawLine(stroke, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.10f), strokeWidth = sw)
            drawCircle(glow, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.09f))
            drawCircle(glow, radius = w * 0.032f, center = Offset(w * 0.26f, h * 0.15f))
            drawCircle(glow, radius = w * 0.032f, center = Offset(w * 0.74f, h * 0.15f))
            // Vertical neon energy core window + base ring
            drawRoundRect(glow, Offset(w * 0.44f, h * 0.44f), Size(w * 0.12f, h * 0.21f), CornerRadius(8f, 8f))
            drawRoundRect(Color.White.copy(alpha = 0.65f), Offset(w * 0.475f, h * 0.47f), Size(w * 0.05f, h * 0.15f), CornerRadius(4f, 4f))
            drawRoundRect(glow, Offset(w * 0.25f, h * 0.80f), Size(w * 0.50f, h * 0.05f), CornerRadius(6f, 6f))
            drawRoundRect(glow, Offset(w * 0.33f, h * 0.34f), Size(w * 0.34f, h * 0.04f), CornerRadius(4f, 4f))
        }

        PieceType.KNIGHT -> {
            val p = Path().apply {
                moveTo(w * 0.19f, h * 0.88f)
                lineTo(w * 0.81f, h * 0.88f)
                lineTo(w * 0.75f, h * 0.74f)
                quadraticTo(w * 0.80f, h * 0.40f, w * 0.62f, h * 0.19f)
                lineTo(w * 0.57f, h * 0.11f)
                lineTo(w * 0.43f, h * 0.19f)
                quadraticTo(w * 0.24f, h * 0.25f, w * 0.18f, h * 0.44f)
                lineTo(w * 0.29f, h * 0.53f)
                lineTo(w * 0.45f, h * 0.46f)
                quadraticTo(w * 0.36f, h * 0.60f, w * 0.25f, h * 0.74f)
                close()
            }
            drawFilledOutlined(p, body, stroke, sw)
            // Antennae crest orb
            drawCircle(glow, radius = w * 0.045f, center = Offset(w * 0.62f, h * 0.10f))
            drawLine(glow, Offset(w * 0.56f, h * 0.15f), Offset(w * 0.62f, h * 0.10f), strokeWidth = sw * 0.9f)
            // Glowing slanted alien knight eye
            val eye = Path().apply {
                moveTo(w * 0.30f, h * 0.30f)
                quadraticTo(w * 0.40f, h * 0.27f, w * 0.44f, h * 0.36f)
                quadraticTo(w * 0.34f, h * 0.39f, w * 0.30f, h * 0.30f)
                close()
            }
            drawPath(eye, color = eyeColor)
            drawPath(eye, color = glow, style = Stroke(w * 0.018f))
            // Glowing neck energy seam + base ring
            drawLine(glow, Offset(w * 0.56f, h * 0.46f), Offset(w * 0.58f, h * 0.71f), strokeWidth = sw * 1.15f, cap = StrokeCap.Round)
            drawRoundRect(glow, Offset(w * 0.25f, h * 0.80f), Size(w * 0.50f, h * 0.05f), CornerRadius(6f, 6f))
        }

        PieceType.BISHOP -> {
            val p = Path().apply {
                moveTo(w * 0.21f, h * 0.88f)
                lineTo(w * 0.79f, h * 0.88f)
                quadraticTo(w * 0.73f, h * 0.73f, w * 0.61f, h * 0.68f)
                quadraticTo(w * 0.75f, h * 0.44f, w * 0.54f, h * 0.19f)
                lineTo(w * 0.46f, h * 0.19f)
                quadraticTo(w * 0.25f, h * 0.44f, w * 0.39f, h * 0.68f)
                quadraticTo(w * 0.27f, h * 0.73f, w * 0.21f, h * 0.88f)
                close()
            }
            drawFilledOutlined(p, body, stroke, sw)
            drawCircle(glow, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.13f))
            drawCircle(stroke, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.13f), style = Stroke(sw * 0.7f))
            drawAlienEyes(w, h * 0.37f, eyeColor, glow, scale = 0.78f)
            // Diamond energy core on robe
            drawDiamond(Offset(w * 0.50f, h * 0.61f), w * 0.07f, h * 0.08f, glow)
            drawRoundRect(glow, Offset(w * 0.27f, h * 0.80f), Size(w * 0.46f, h * 0.05f), CornerRadius(6f, 6f))
        }

        PieceType.QUEEN -> {
            // Hooded alien cloak shoulders
            val cloak = Path().apply {
                moveTo(w * 0.20f, h * 0.88f)
                lineTo(w * 0.80f, h * 0.88f)
                quadraticTo(w * 0.76f, h * 0.56f, w * 0.63f, h * 0.46f)
                lineTo(w * 0.37f, h * 0.46f)
                quadraticTo(w * 0.24f, h * 0.56f, w * 0.20f, h * 0.88f)
                close()
            }
            drawFilledOutlined(cloak, robeColor, stroke, sw)
            // Inner body tunic
            val tunic = Path().apply {
                moveTo(w * 0.35f, h * 0.88f)
                lineTo(w * 0.65f, h * 0.88f)
                lineTo(w * 0.59f, h * 0.50f)
                lineTo(w * 0.41f, h * 0.50f)
                close()
            }
            drawFilledOutlined(tunic, body, glow, sw * 0.7f)
            // 5-orb cosmic crown
            val crown = Path().apply {
                moveTo(w * 0.29f, h * 0.28f)
                lineTo(w * 0.24f, h * 0.14f)
                lineTo(w * 0.39f, h * 0.23f)
                lineTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.61f, h * 0.23f)
                lineTo(w * 0.76f, h * 0.14f)
                lineTo(w * 0.71f, h * 0.28f)
                close()
            }
            drawFilledOutlined(crown, body, stroke, sw * 0.8f)
            listOf(0.24f to 0.13f, 0.50f to 0.09f, 0.76f to 0.13f).forEach { (cx, cy) ->
                drawCircle(glow, radius = w * 0.042f, center = Offset(w * cx, h * cy))
            }
            // Alien head
            val head = Path().apply {
                moveTo(w * 0.50f, h * 0.20f)
                cubicTo(w * 0.72f, h * 0.20f, w * 0.71f, h * 0.42f, w * 0.50f, h * 0.51f)
                cubicTo(w * 0.29f, h * 0.42f, w * 0.28f, h * 0.20f, w * 0.50f, h * 0.20f)
                close()
            }
            drawFilledOutlined(head, body, stroke, sw * 0.85f)
            drawAlienEyes(w, h * 0.34f, eyeColor, glow, scale = 0.80f)
            drawDiamond(Offset(w * 0.50f, h * 0.62f), w * 0.065f, h * 0.07f, glow)
            drawRoundRect(glow, Offset(w * 0.25f, h * 0.81f), Size(w * 0.50f, h * 0.048f), CornerRadius(6f, 6f))
        }

        PieceType.KING -> {
            // Regal hooded cloak
            val cloak = Path().apply {
                moveTo(w * 0.16f, h * 0.88f)
                lineTo(w * 0.76f, h * 0.88f)
                quadraticTo(w * 0.73f, h * 0.50f, w * 0.61f, h * 0.44f)
                lineTo(w * 0.33f, h * 0.44f)
                quadraticTo(w * 0.20f, h * 0.52f, w * 0.16f, h * 0.88f)
                close()
            }
            drawFilledOutlined(cloak, robeColor, stroke, sw)
            val tunic = Path().apply {
                moveTo(w * 0.32f, h * 0.88f)
                lineTo(w * 0.62f, h * 0.88f)
                lineTo(w * 0.57f, h * 0.47f)
                lineTo(w * 0.37f, h * 0.47f)
                close()
            }
            drawFilledOutlined(tunic, body, glow, sw * 0.75f)
            // Crown
            val crown = Path().apply {
                moveTo(w * 0.27f, h * 0.26f)
                lineTo(w * 0.21f, h * 0.12f)
                lineTo(w * 0.36f, h * 0.21f)
                lineTo(w * 0.47f, h * 0.07f)
                lineTo(w * 0.58f, h * 0.21f)
                lineTo(w * 0.72f, h * 0.12f)
                lineTo(w * 0.66f, h * 0.26f)
                close()
            }
            drawFilledOutlined(crown, body, stroke, sw * 0.8f)
            listOf(0.21f to 0.11f, 0.47f to 0.07f, 0.72f to 0.11f).forEach { (cx, cy) ->
                drawCircle(glow, radius = w * 0.044f, center = Offset(w * cx, h * cy))
            }
            // Alien King head
            val head = Path().apply {
                moveTo(w * 0.47f, h * 0.19f)
                cubicTo(w * 0.68f, h * 0.19f, w * 0.67f, h * 0.41f, w * 0.47f, h * 0.49f)
                cubicTo(w * 0.27f, h * 0.41f, w * 0.26f, h * 0.19f, w * 0.47f, h * 0.19f)
                close()
            }
            drawFilledOutlined(head, body, stroke, sw * 0.85f)
            drawAlienEyes(w * 0.94f, h * 0.33f, eyeColor, glow, scale = 0.78f)
            drawDiamond(Offset(w * 0.47f, h * 0.60f), w * 0.07f, h * 0.075f, glow)
            // Iconic Cosmic Ringed-Planet Staff on the right!
            drawLine(stroke, Offset(w * 0.80f, h * 0.87f), Offset(w * 0.80f, h * 0.29f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            drawOval(glow, Offset(w * 0.68f, h * 0.22f), Size(w * 0.24f, h * 0.08f), style = Stroke(sw * 0.75f))
            drawCircle(glow, radius = w * 0.08f, center = Offset(w * 0.80f, h * 0.26f))
            drawCircle(Color.White.copy(alpha = 0.75f), radius = w * 0.03f, center = Offset(w * 0.775f, h * 0.235f))
            drawRoundRect(glow, Offset(w * 0.22f, h * 0.81f), Size(w * 0.52f, h * 0.048f), CornerRadius(6f, 6f))
        }
    }
}

/**
 * Custom Levy Rozman (GothamChess) chess pieces matching the uploaded sheet:
 * ivory/white or obsidian/purple pieces with Levy's rectangular glasses,
 * GothamChess crown emblem, flowing cape, and crowned scepter.
 */
internal fun DrawScope.drawLevyRozmanPiece(
    piece: ChessPiece,
    variant: Int,
    w: Float,
    h: Float
) {
    val isWhite = piece.color == PieceColor.WHITE
    val body = when {
        isWhite && variant == 1 -> Color(0xFFF6F2FF)
        isWhite && variant == 3 -> Color(0xFFFFFAEB)
        isWhite -> Color(0xFFFAF7FC)
        else -> Color(0xFF1F1929)
    }
    val purple = when (variant) {
        2 -> Color(0xFFC084FC)
        3 -> Color(0xFFFBBF24)
        else -> Color(0xFF8B5CF6)
    }
    val stroke = if (isWhite) Color(0xFF181320) else Color(0xFFC4B5FD).copy(alpha = 0.75f)
    val glassFrame = if (isWhite) Color(0xFF111116) else Color(0xFFF4F0FF)
    val hairColor = Color(0xFF281F26)
    val skin = Color(0xFFF2D3BA)
    val sw = w * 0.044f

    when (piece.type) {
        PieceType.PAWN -> {
            val base = Path().apply {
                moveTo(w * 0.22f, h * 0.88f)
                lineTo(w * 0.78f, h * 0.88f)
                quadraticTo(w * 0.74f, h * 0.70f, w * 0.62f, h * 0.64f)
                lineTo(w * 0.57f, h * 0.44f)
                lineTo(w * 0.43f, h * 0.44f)
                lineTo(w * 0.38f, h * 0.64f)
                quadraticTo(w * 0.26f, h * 0.70f, w * 0.22f, h * 0.88f)
                close()
            }
            drawFilledOutlined(base, body, stroke, sw)
            drawRoundRect(purple, Offset(w * 0.27f, h * 0.79f), Size(w * 0.46f, h * 0.055f), CornerRadius(6f, 6f))
            drawCircle(body, radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.30f))
            drawCircle(stroke, radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.30f), style = Stroke(sw))
            drawLevyGlasses(w * 0.50f, h * 0.30f, w * 0.34f, glassFrame, sw * 0.65f)
            drawMiniCrown(Offset(w * 0.50f, h * 0.64f), w * 0.16f, h * 0.08f, purple)
        }

        PieceType.ROOK -> {
            val p = Path().apply {
                moveTo(w * 0.19f, h * 0.88f)
                lineTo(w * 0.81f, h * 0.88f)
                lineTo(w * 0.76f, h * 0.74f)
                lineTo(w * 0.69f, h * 0.72f)
                lineTo(w * 0.66f, h * 0.36f)
                lineTo(w * 0.77f, h * 0.30f)
                lineTo(w * 0.77f, h * 0.14f)
                lineTo(w * 0.62f, h * 0.14f)
                lineTo(w * 0.62f, h * 0.24f)
                lineTo(w * 0.56f, h * 0.24f)
                lineTo(w * 0.56f, h * 0.14f)
                lineTo(w * 0.44f, h * 0.14f)
                lineTo(w * 0.44f, h * 0.24f)
                lineTo(w * 0.38f, h * 0.24f)
                lineTo(w * 0.38f, h * 0.14f)
                lineTo(w * 0.23f, h * 0.14f)
                lineTo(w * 0.23f, h * 0.30f)
                lineTo(w * 0.34f, h * 0.36f)
                lineTo(w * 0.31f, h * 0.72f)
                lineTo(w * 0.24f, h * 0.74f)
                close()
            }
            drawFilledOutlined(p, body, stroke, sw)
            drawRoundRect(purple, Offset(w * 0.24f, h * 0.79f), Size(w * 0.52f, h * 0.055f), CornerRadius(6f, 6f))
            // Signature GothamChess crown emblem on the Rook!
            drawMiniCrown(Offset(w * 0.50f, h * 0.53f), w * 0.24f, h * 0.13f, purple)
        }

        PieceType.KNIGHT -> {
            val p = Path().apply {
                moveTo(w * 0.19f, h * 0.88f)
                lineTo(w * 0.81f, h * 0.88f)
                lineTo(w * 0.74f, h * 0.74f)
                quadraticTo(w * 0.79f, h * 0.42f, w * 0.60f, h * 0.19f)
                lineTo(w * 0.56f, h * 0.10f)
                lineTo(w * 0.44f, h * 0.18f)
                quadraticTo(w * 0.25f, h * 0.26f, w * 0.20f, h * 0.46f)
                lineTo(w * 0.30f, h * 0.54f)
                lineTo(w * 0.46f, h * 0.46f)
                quadraticTo(w * 0.38f, h * 0.60f, w * 0.26f, h * 0.74f)
                close()
            }
            drawFilledOutlined(p, body, stroke, sw)
            drawRoundRect(purple, Offset(w * 0.24f, h * 0.80f), Size(w * 0.52f, h * 0.05f), CornerRadius(6f, 6f))
            // Levy's glasses on the Knight!
            drawLevyGlasses(w * 0.39f, h * 0.32f, w * 0.26f, glassFrame, sw * 0.65f)
            drawMiniCrown(Offset(w * 0.56f, h * 0.62f), w * 0.17f, h * 0.09f, purple)
        }

        PieceType.BISHOP -> {
            val p = Path().apply {
                moveTo(w * 0.21f, h * 0.88f)
                lineTo(w * 0.79f, h * 0.88f)
                quadraticTo(w * 0.73f, h * 0.73f, w * 0.60f, h * 0.69f)
                quadraticTo(w * 0.74f, h * 0.46f, w * 0.54f, h * 0.21f)
                lineTo(w * 0.46f, h * 0.21f)
                quadraticTo(w * 0.26f, h * 0.46f, w * 0.40f, h * 0.69f)
                quadraticTo(w * 0.27f, h * 0.73f, w * 0.21f, h * 0.88f)
                close()
            }
            drawFilledOutlined(p, body, stroke, sw)
            drawCircle(purple, radius = w * 0.075f, center = Offset(w * 0.50f, h * 0.14f))
            drawCircle(stroke, radius = w * 0.075f, center = Offset(w * 0.50f, h * 0.14f), style = Stroke(sw * 0.75f))
            drawLine(purple, Offset(w * 0.50f, h * 0.23f), Offset(w * 0.50f, h * 0.46f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            drawLevyGlasses(w * 0.50f, h * 0.60f, w * 0.24f, glassFrame, sw * 0.6f)
            drawRoundRect(purple, Offset(w * 0.26f, h * 0.80f), Size(w * 0.48f, h * 0.05f), CornerRadius(6f, 6f))
        }

        PieceType.QUEEN -> {
            // Purple-lined flowing Gotham cape
            val cape = Path().apply {
                moveTo(w * 0.18f, h * 0.88f)
                lineTo(w * 0.82f, h * 0.88f)
                quadraticTo(w * 0.78f, h * 0.52f, w * 0.62f, h * 0.44f)
                lineTo(w * 0.38f, h * 0.44f)
                quadraticTo(w * 0.22f, h * 0.52f, w * 0.18f, h * 0.88f)
                close()
            }
            drawFilledOutlined(cape, purple, stroke, sw)
            // Hoodie tunic center
            val tunic = Path().apply {
                moveTo(w * 0.35f, h * 0.88f)
                lineTo(w * 0.65f, h * 0.88f)
                lineTo(w * 0.60f, h * 0.49f)
                lineTo(w * 0.40f, h * 0.49f)
                close()
            }
            drawFilledOutlined(tunic, body, stroke, sw * 0.75f)
            drawMiniCrown(Offset(w * 0.50f, h * 0.66f), w * 0.18f, h * 0.10f, purple)
            // Curly hair silhouette
            drawCircle(hairColor, radius = w * 0.19f, center = Offset(w * 0.50f, h * 0.31f))
            drawCircle(hairColor, radius = w * 0.10f, center = Offset(w * 0.36f, h * 0.25f))
            drawCircle(hairColor, radius = w * 0.10f, center = Offset(w * 0.64f, h * 0.25f))
            // Face + glasses
            drawOval(skin, Offset(w * 0.35f, h * 0.28f), Size(w * 0.30f, h * 0.22f))
            drawOval(stroke, Offset(w * 0.35f, h * 0.28f), Size(w * 0.30f, h * 0.22f), style = Stroke(sw * 0.65f))
            drawLevyGlasses(w * 0.50f, h * 0.37f, w * 0.28f, Color(0xFF141118), sw * 0.62f)
            // Crown on top
            drawMiniCrown(Offset(w * 0.50f, h * 0.14f), w * 0.34f, h * 0.15f, body, outline = stroke, gem = purple)
            drawRoundRect(stroke, Offset(w * 0.24f, h * 0.81f), Size(w * 0.52f, h * 0.045f), CornerRadius(6f, 6f))
        }

        PieceType.KING -> {
            // Royal Gotham purple cape
            val cape = Path().apply {
                moveTo(w * 0.15f, h * 0.88f)
                lineTo(w * 0.76f, h * 0.88f)
                quadraticTo(w * 0.73f, h * 0.50f, w * 0.60f, h * 0.43f)
                lineTo(w * 0.32f, h * 0.43f)
                quadraticTo(w * 0.19f, h * 0.50f, w * 0.15f, h * 0.88f)
                close()
            }
            drawFilledOutlined(cape, purple, stroke, sw)
            val tunic = Path().apply {
                moveTo(w * 0.31f, h * 0.88f)
                lineTo(w * 0.61f, h * 0.88f)
                lineTo(w * 0.56f, h * 0.47f)
                lineTo(w * 0.36f, h * 0.47f)
                close()
            }
            drawFilledOutlined(tunic, if (isWhite) body else Color(0xFF171320), stroke, sw * 0.75f)
            drawMiniCrown(Offset(w * 0.46f, h * 0.66f), w * 0.17f, h * 0.09f, purple)
            // Head + hair + beard
            drawCircle(hairColor, radius = w * 0.18f, center = Offset(w * 0.46f, h * 0.29f))
            drawOval(skin, Offset(w * 0.32f, h * 0.26f), Size(w * 0.28f, h * 0.23f))
            drawOval(stroke, Offset(w * 0.32f, h * 0.26f), Size(w * 0.28f, h * 0.23f), style = Stroke(sw * 0.65f))
            // Subtle beard curve
            drawArc(
                color = hairColor,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.36f),
                size = Size(w * 0.24f, h * 0.13f),
                style = Stroke(width = sw * 1.15f, cap = StrokeCap.Round)
            )
            drawLevyGlasses(w * 0.46f, h * 0.35f, w * 0.27f, Color(0xFF111116), sw * 0.62f)
            // King Crown
            drawMiniCrown(Offset(w * 0.46f, h * 0.12f), w * 0.36f, h * 0.16f, body, outline = stroke, gem = purple)
            // Crowned Scepter on the right!
            drawLine(Color(0xFFC084FC), Offset(w * 0.80f, h * 0.87f), Offset(w * 0.80f, h * 0.30f), strokeWidth = sw * 1.05f, cap = StrokeCap.Round)
            drawMiniCrown(Offset(w * 0.80f, h * 0.25f), w * 0.22f, h * 0.12f, purple, outline = stroke, gem = Color.White)
            drawRoundRect(stroke, Offset(w * 0.22f, h * 0.81f), Size(w * 0.50f, h * 0.045f), CornerRadius(6f, 6f))
        }
    }
}

private fun DrawScope.drawAlienEyes(cxBase: Float, cy: Float, eyeColor: Color, glow: Color, scale: Float) {
    val dx = cxBase * 0.095f * scale
    val rx = cxBase * 0.068f * scale
    val ry = cxBase * 0.042f * scale
    val left = Path().apply {
        moveTo(cxBase * 0.50f - dx - rx, cy - ry * 0.4f)
        quadraticTo(cxBase * 0.50f - dx, cy - ry * 0.9f, cxBase * 0.50f - dx + rx, cy + ry * 0.45f)
        quadraticTo(cxBase * 0.50f - dx - rx * 0.2f, cy + ry * 0.9f, cxBase * 0.50f - dx - rx, cy - ry * 0.4f)
        close()
    }
    val right = Path().apply {
        moveTo(cxBase * 0.50f + dx + rx, cy - ry * 0.4f)
        quadraticTo(cxBase * 0.50f + dx, cy - ry * 0.9f, cxBase * 0.50f + dx - rx, cy + ry * 0.45f)
        quadraticTo(cxBase * 0.50f + dx + rx * 0.2f, cy + ry * 0.9f, cxBase * 0.50f + dx + rx, cy - ry * 0.4f)
        close()
    }
    drawPath(left, color = eyeColor)
    drawPath(right, color = eyeColor)
    drawPath(left, color = glow.copy(alpha = 0.7f), style = Stroke(cxBase * 0.012f))
    drawPath(right, color = glow.copy(alpha = 0.7f), style = Stroke(cxBase * 0.012f))
}

private fun DrawScope.drawDiamond(center: Offset, rx: Float, ry: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - ry)
        lineTo(center.x + rx, center.y)
        lineTo(center.x, center.y + ry)
        lineTo(center.x - rx, center.y)
        close()
    }
    drawPath(p, color = color)
    drawCircle(Color.White.copy(alpha = 0.7f), radius = rx * 0.28f, center = Offset(center.x - rx * 0.12f, center.y - ry * 0.22f))
}

private fun DrawScope.drawLevyGlasses(cx: Float, cy: Float, totalW: Float, frame: Color, strokeW: Float) {
    val lensW = totalW * 0.40f
    val lensH = totalW * 0.27f
    val gap = totalW * 0.12f
    val leftX = cx - gap / 2f - lensW
    val rightX = cx + gap / 2f
    val topY = cy - lensH / 2f
    drawRoundRect(Color.White.copy(alpha = 0.28f), Offset(leftX, topY), Size(lensW, lensH), CornerRadius(3f, 3f))
    drawRoundRect(Color.White.copy(alpha = 0.28f), Offset(rightX, topY), Size(lensW, lensH), CornerRadius(3f, 3f))
    drawRoundRect(frame, Offset(leftX, topY), Size(lensW, lensH), CornerRadius(3f, 3f), style = Stroke(strokeW))
    drawRoundRect(frame, Offset(rightX, topY), Size(lensW, lensH), CornerRadius(3f, 3f), style = Stroke(strokeW))
    drawLine(frame, Offset(leftX + lensW, cy), Offset(rightX, cy), strokeWidth = strokeW)
}

private fun DrawScope.drawMiniCrown(
    center: Offset,
    width: Float,
    height: Float,
    fill: Color,
    outline: Color? = null,
    gem: Color? = null
) {
    val hw = width / 2f
    val hh = height / 2f
    val p = Path().apply {
        moveTo(center.x - hw * 0.85f, center.y + hh)
        lineTo(center.x + hw * 0.85f, center.y + hh)
        lineTo(center.x + hw, center.y - hh * 0.55f)
        lineTo(center.x + hw * 0.42f, center.y + hh * 0.05f)
        lineTo(center.x, center.y - hh)
        lineTo(center.x - hw * 0.42f, center.y + hh * 0.05f)
        lineTo(center.x - hw, center.y - hh * 0.55f)
        close()
    }
    drawPath(p, color = fill)
    if (outline != null) {
        drawPath(p, color = outline, style = Stroke(width = width * 0.08f, join = StrokeJoin.Round))
    }
    if (gem != null) {
        drawCircle(gem, radius = width * 0.11f, center = Offset(center.x, center.y + hh * 0.28f))
    }
}
