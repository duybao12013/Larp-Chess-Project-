package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/** Shrinks slightly while pressed, then springs back. Does not consume the click. */
fun Modifier.pressBounce(): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f),
        label = "pressBounce"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                waitForUpOrCancellation()
                pressed = false
            }
        }
}

/** Progress from 0 to 1 that restarts each time the screen opens or [key] changes. */
@Composable
fun rememberEntrance(key: Any): Animatable<Float, *> {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { progress.animateTo(1f, tween(850, easing = LinearEasing)) }
    return progress
}

/** Staggered fade and slide-up; [index] sets the order. */
fun Modifier.riseIn(progress: Animatable<Float, *>, index: Int): Modifier = graphicsLayer {
    val p = (progress.value * 1.8f - index * 0.16f).coerceIn(0f, 1f)
    val eased = 1f - (1f - p) * (1f - p) * (1f - p)
    alpha = eased
    translationY = (1f - eased) * 36.dp.toPx()
}

/** A light band that sweeps across the content every few seconds. */
fun Modifier.shimmerSweep(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val t by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX"
    )
    drawWithContent {
        drawContent()
        val x = size.width * t
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent),
                start = Offset(x, 0f),
                end = Offset(x + size.width * 0.22f, size.height)
            )
        )
    }
}

/** Fade and zoom in for a whole themed screen. */
@Composable
fun PackEnterEffect(key: Any, content: @Composable () -> Unit) {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { progress.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress.value
            scaleX = 0.95f + 0.05f * progress.value
            scaleY = 0.95f + 0.05f * progress.value
        }
    ) { content() }
}
