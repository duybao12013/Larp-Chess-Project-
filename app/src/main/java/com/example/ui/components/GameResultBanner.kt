package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Short wording for how a game ended; [reason] is a GameStatus name or an online result reason. */
fun resultReasonText(reason: String, isVi: Boolean): String = when {
    reason.startsWith("CHECKMATE") -> if (isVi) "Chiếu hết" else "Checkmate"
    reason == "TIMEOUT" -> if (isVi) "Hết giờ" else "Time out"
    reason == "RESIGNATION" -> if (isVi) "Đầu hàng" else "Resignation"
    reason == "DRAW_AGREED" -> if (isVi) "Hai bên đồng ý hòa" else "Draw agreed"
    reason == "STALEMATE" -> if (isVi) "Hết nước đi" else "Stalemate"
    reason == "DRAW_FIFTY_MOVE" -> if (isVi) "Luật 50 nước" else "Fifty-move rule"
    reason == "DRAW_INSUFFICIENT_MATERIAL" -> if (isVi) "Không đủ quân để chiếu hết" else "Insufficient material"
    else -> ""
}

private class Flake(val x: Float, val delay: Float, val speed: Float, val spin: Float, val size: Float, val color: Color)

/**
 * Announces the result over the board when a game ends, then leaves by itself (or on a tap).
 * [outcome] is 1 for a win, 0 for a draw and -1 for a loss.
 */
@Composable
fun GameResultBanner(outcome: Int, title: String, detail: String, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(true) }
    val enter = remember { Animatable(0f) }
    val fall = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        // Let the last move play out first.
        delay(750)
        launch { enter.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) }
        launch { fall.animateTo(1f, tween(2800, easing = LinearEasing)) }
        delay(3000)
        visible = false
    }
    if (!visible) return

    val accent = when {
        outcome > 0 -> Color(0xFFFFD24A)
        outcome < 0 -> Color(0xFFFF6B5E)
        else -> Color(0xFF8FC7FF)
    }
    val flakes = remember {
        val random = Random(42)
        val colors = listOf(Color(0xFFFFD24A), Color(0xFFFFF1B8), Color(0xFFB877FF), Color(0xFF4FD8FF))
        List(48) {
            Flake(
                x = random.nextFloat(),
                delay = random.nextFloat() * 0.35f,
                speed = 0.9f + random.nextFloat() * 0.8f,
                spin = random.nextFloat() * 720f - 360f,
                size = 0.018f + random.nextFloat() * 0.022f,
                color = colors[random.nextInt(colors.size)]
            )
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { visible = false }
            .testTag("game_result_banner"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = enter.value.coerceIn(0f, 1f) }
                .background(Color(0xFF07030F).copy(alpha = 0.62f))
        )
        Image(
            painter = painterResource(
                when {
                    outcome > 0 -> R.drawable.fx_beam_gold
                    outcome < 0 -> R.drawable.fx_ring_silver
                    else -> R.drawable.fx_ring_blue
                }
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f)
                .graphicsLayer {
                    val s = 0.6f + 0.4f * enter.value
                    scaleX = s
                    scaleY = s
                    alpha = enter.value.coerceIn(0f, 1f) * (if (outcome > 0) 0.85f else 0.55f)
                }
        )
        if (outcome > 0) {
            Canvas(Modifier.fillMaxSize()) {
                val t = fall.value
                if (t <= 0f || t >= 1f) return@Canvas
                for (f in flakes) {
                    val local = (t - f.delay) * f.speed * 1.5f
                    if (local <= 0f || local >= 1.15f) continue
                    val side = f.size * size.width
                    val at = Offset(f.x * size.width + sin(local * 9f + f.spin) * side, local * size.height - side)
                    rotate(degrees = f.spin * local, pivot = at) {
                        drawRect(f.color, topLeft = Offset(at.x - side / 2f, at.y - side / 2f), size = Size(side, side * 0.7f))
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .padding(16.dp)
                .graphicsLayer {
                    val s = 0.5f + 0.5f * enter.value
                    scaleX = s
                    scaleY = s
                    alpha = enter.value.coerceIn(0f, 1f)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (outcome > 0) {
                Image(painterResource(R.drawable.fx_crown_gold), contentDescription = null, modifier = Modifier.size(110.dp, 70.dp))
            }
            Text(
                text = title,
                color = accent,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    shadow = Shadow(Color.Black, Offset(0f, 4f), blurRadius = 12f)
                )
            )
            Text(
                text = detail,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(Color.Black, Offset(0f, 2f), blurRadius = 8f)
                )
            )
        }
    }
}
