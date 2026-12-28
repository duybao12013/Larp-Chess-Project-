package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.EloRanks
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class Particle(val angle: Float, val reach: Float, val size: Float, val phase: Float, val sprite: Int)

/** Full screen celebration shown when a player reaches a higher rank. */
@Composable
fun RankUpOverlay(elo: Int, isVi: Boolean, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    val rank = EloRanks.forElo(elo)
    val style = rankStyle(rank)

    val scrim = remember(elo) { Animatable(0f) }
    val beam = remember(elo) { Animatable(0f) }
    val ring = remember(elo) { Animatable(0f) }
    val emblem = remember(elo) { Animatable(0f) }
    val crown = remember(elo) { Animatable(0f) }
    val text = remember(elo) { Animatable(0f) }
    LaunchedEffect(elo) {
        launch { scrim.animateTo(1f, tween(250)) }
        launch { delay(100); ring.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
        launch { delay(200); beam.animateTo(1f, tween(550, easing = FastOutSlowInEasing)) }
        launch { delay(600); emblem.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        launch { delay(950); crown.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) }
        launch { delay(1100); text.animateTo(1f, tween(400)) }
    }

    val loop = rememberInfiniteTransition(label = "rankUp")
    val time by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "particles")
    val pulse by loop.animateFloat(0.94f, 1.06f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulse")

    val particles = remember(elo) {
        val random = Random(elo)
        val sprites = listOf(R.drawable.fx_spark, R.drawable.fx_spark_gold, R.drawable.fx_squares, R.drawable.fx_diamonds)
        List(26) {
            Particle(
                angle = random.nextFloat() * 6.2832f,
                reach = 90f + random.nextFloat() * 170f,
                size = 14f + random.nextFloat() * 24f,
                phase = random.nextFloat(),
                sprite = sprites[random.nextInt(sprites.size)]
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07030F).copy(alpha = 0.93f * scrim.value))
            // swallow touches so the screen underneath cannot be used
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .testTag("rank_up_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.fillMaxWidth().height(440.dp).offset(y = (-50).dp), contentAlignment = Alignment.Center) {
            Image(
                painterResource(style.beam),
                contentDescription = null,
                modifier = Modifier.size(360.dp).offset(y = (-10).dp).graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    scaleY = beam.value
                    alpha = beam.value
                }
            )
            Image(
                painterResource(style.ring),
                contentDescription = null,
                modifier = Modifier.size(320.dp, 200.dp).offset(y = 120.dp).graphicsLayer {
                    val s = (0.2f + 0.8f * ring.value) * pulse
                    scaleX = s
                    scaleY = s
                    alpha = ring.value
                }
            )
            particles.forEach { p ->
                val t = (time + p.phase) % 1f
                Image(
                    painterResource(p.sprite),
                    contentDescription = null,
                    modifier = Modifier.size(p.size.dp).graphicsLayer {
                        translationX = cos(p.angle) * p.reach * t * density
                        translationY = (sin(p.angle) * p.reach * t + 60f * t * t) * density
                        alpha = emblem.value.coerceIn(0f, 1f) * (1f - t)
                        rotationZ = t * 180f
                    }
                )
            }
            RankEmblem(
                rank,
                width = 260.dp,
                modifier = Modifier.graphicsLayer {
                    scaleX = emblem.value * (1f + (pulse - 1f) * 0.4f)
                    scaleY = emblem.value * (1f + (pulse - 1f) * 0.4f)
                    alpha = emblem.value.coerceIn(0f, 1f)
                }
            )
            if (rank.level >= 27) {
                Image(
                    painterResource(R.drawable.fx_crown_gold),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp, 64.dp).offset(y = (-120).dp).graphicsLayer {
                        translationY = (1f - crown.value) * -200f * density
                        alpha = crown.value.coerceIn(0f, 1f)
                    }
                )
            }
        }
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp).graphicsLayer { alpha = text.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(if (isVi) "THĂNG HẠNG!" else "RANK UP!", color = style.color, fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text("${rank.label} • $elo Elo", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = style.color, contentColor = Color(0xFF12061F)),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("rank_up_continue")
            ) {
                Text(if (isVi) "Tiếp tục" else "Continue", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }
    }
}
