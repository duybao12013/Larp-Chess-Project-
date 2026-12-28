package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay

private val liemEmojis = listOf(R.drawable.lql_emoji_1, R.drawable.lql_emoji_2, R.drawable.lql_emoji_3, R.drawable.lql_emoji_4)

/** The pack's four stickers; [onPick] shows one over the board. */
@Composable
fun LiemEmojiButton(onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }, modifier = Modifier.testTag("liem_emoji_button")) {
        Image(painterResource(liemEmojis[0]), contentDescription = "Emoji", modifier = Modifier.size(34.dp).clip(androidx.compose.foundation.shape.CircleShape))
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        liemEmojis.forEach { res ->
            DropdownMenuItem(
                text = { Image(painterResource(res), contentDescription = null, modifier = Modifier.size(64.dp)) },
                onClick = { open = false; onPick(res) }
            )
        }
    }
}

/** A sticker that pops in and leaves after two seconds. */
@Composable
fun BoxStickerPop(res: Int, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val scale = remember(res) { Animatable(0f) }
    LaunchedEffect(res) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        delay(1700)
        onDone()
    }
    Image(
        painterResource(res),
        contentDescription = null,
        modifier = modifier.size(130.dp).graphicsLayer { scaleX = scale.value; scaleY = scale.value }
    )
}

/** Flag, star crown and fire ring over the board after a win. */
@Composable
fun LiemVictory(modifier: Modifier = Modifier) {
    val pop = remember { Animatable(0f) }
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow))
        delay(2600)
        visible = false
    }
    if (!visible) return
    Box(modifier.fillMaxSize().graphicsLayer { alpha = pop.value.coerceIn(0f, 1f) }, contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.lql_ring), contentDescription = null, modifier = Modifier.size(300.dp).graphicsLayer { rotationZ = pop.value * 200f })
        Image(painterResource(R.drawable.lql_flag), contentDescription = null, modifier = Modifier.size(180.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value })
        Image(painterResource(R.drawable.lql_crown), contentDescription = null, modifier = Modifier.size(96.dp).graphicsLayer { translationY = -120.dp.toPx() * pop.value })
    }
}
