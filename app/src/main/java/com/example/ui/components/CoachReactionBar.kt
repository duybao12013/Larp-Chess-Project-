package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.CoachMood
import com.example.chess.CoachProfile
import com.example.ui.theme.BestGreen
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InaccuracyAmber
import com.example.ui.theme.MistakeOrange
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.delay

@Composable
fun rememberLocalImageBitmap(path: String): androidx.compose.ui.graphics.ImageBitmap? {
    return remember(path) {
        if (path.isBlank()) return@remember null
        val file = java.io.File(path)
        if (!file.exists() || file.length() == 0L) return@remember null
        try {
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) {
                sample *= 2
            }
            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
            android.graphics.BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun coachMoodColor(mood: CoachMood): Color {
    val primary = MaterialTheme.colorScheme.primary
    return when (mood) {
        CoachMood.BRILLIANT -> BrilliantTeal
        CoachMood.HAPPY -> BestGreen
        CoachMood.ENCOURAGING -> primary
        CoachMood.WARNING -> InaccuracyAmber
        CoachMood.SURPRISED -> MistakeOrange
        CoachMood.TRICKY -> Color(0xFFA855F7)
        CoachMood.SAD -> BlunderRed
        CoachMood.VICTORY -> ChampGold
        CoachMood.DEFEAT -> ElectricBlue
        CoachMood.THINKING -> MaterialTheme.colorScheme.onSurfaceVariant
        CoachMood.NEUTRAL -> primary.copy(alpha = 0.75f)
    }
}

@Composable
fun AvatarImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    size: Dp = 44.dp,
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
    borderWidth: Dp = 1.5.dp,
    shape: Shape = CircleShape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(borderWidth, borderColor, shape)
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun CustomOrDefaultLogo(
    customIconPath: String,
    @DrawableRes fallbackRes: Int,
    contentDescription: String?,
    size: Dp,
    circular: Boolean = false,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val bmp = rememberLocalImageBitmap(customIconPath)
    val shape = if (circular) CircleShape else RoundedCornerShape(14.dp)
    if (bmp != null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .then(
                    if (borderColor != null) Modifier.border(2.dp, borderColor, shape) else Modifier
                )
        ) {
            Image(
                bitmap = bmp,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Image(
            painter = painterResource(fallbackRes),
            contentDescription = contentDescription,
            contentScale = if (circular) ContentScale.Crop else ContentScale.Fit,
            modifier = modifier
                .size(size)
                .then(if (circular) Modifier.clip(CircleShape) else Modifier)
        )
    }
}

@Composable
fun CoachReactionBar(
    coach: CoachProfile,
    mood: CoachMood,
    message: String,
    isVi: Boolean,
    modifier: Modifier = Modifier,
    onSwitchCoach: (() -> Unit)? = null,
    onHideCoach: (() -> Unit)? = null,
    compact: Boolean = false
) {
    val moodColor = coachMoodColor(mood)
    var pulseTarget by remember { mutableFloatStateOf(1f) }
    val scale by animateFloatAsState(
        targetValue = pulseTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "coach_bounce"
    )

    LaunchedEffect(mood, message) {
        pulseTarget = 1.12f
        delay(160)
        pulseTarget = 1f
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, moodColor.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("coach_reaction_bar")
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(moodColor.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
                .padding(horizontal = 10.dp, vertical = if (compact) 7.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .scale(scale)
                    .clickable(enabled = onSwitchCoach != null) { onSwitchCoach?.invoke() }
            ) {
                AvatarImage(
                    resId = coach.avatarFor(mood),
                    contentDescription = "${coach.name} coach",
                    size = if (compact) 44.dp else 52.dp,
                    borderColor = moodColor,
                    borderWidth = 2.dp
                )
                Surface(
                    shape = CircleShape,
                    color = moodColor,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 3.dp, y = 3.dp)
                ) {
                    Text(
                        text = mood.badge,
                        color = if (mood == CoachMood.WARNING || mood == CoachMood.VICTORY) Color(0xFF141816) else Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${if (isVi) "HLV" else "Coach"} ${coach.name}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = moodColor
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = moodColor.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = if (isVi) mood.labelVi else mood.labelEn,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = moodColor,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                AnimatedContent(
                    targetState = message,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "coach_line"
                ) { text ->
                    Text(
                        text = text,
                        fontSize = if (compact) 12.sp else 13.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                }
            }

            if (onSwitchCoach != null) {
                IconButton(
                    onClick = onSwitchCoach,
                    modifier = Modifier.testTag("switch_coach_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = if (isVi) "Đổi HLV" else "Switch Coach",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (onHideCoach != null) {
                IconButton(
                    onClick = onHideCoach,
                    modifier = Modifier.testTag("hide_coach_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isVi) "Ẩn HLV" else "Hide Coach",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
