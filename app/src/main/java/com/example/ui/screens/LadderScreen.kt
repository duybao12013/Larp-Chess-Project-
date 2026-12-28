package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EloRanks
import com.example.chess.Ladder
import com.example.chess.LadderTier
import com.example.ui.components.AvatarImage
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.RankEmblem
import com.example.ui.components.rankStyle

/** The Ladder keeps its own dark violet look whatever the app theme is. */
object LadderColors {
    val Background = Color(0xFF0E0620)
    val Card = Color(0xFF190B34)
    val Border = Color(0xFF6D2FC9)
    val Accent = Color(0xFFB98CFF)
    val Muted = Color(0xFFA99BC4)
}

@Composable
fun LadderScreen(
    isVi: Boolean,
    elo: Int,
    beaten: Set<String>,
    playerName: String,
    avatarB64: String,
    leaderboardPlace: String,
    coachId: String,
    onSelectCoach: (String) -> Unit,
    onPlay: (botId: String) -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenProgress: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tiers = Ladder.tiers
    val suggested = tiers.indexOfFirst { it.floorElo > elo }.let { if (it < 0) tiers.lastIndex else it }
    var selected by rememberSaveable { mutableIntStateOf(suggested) }
    var showCoaches by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    val tier = tiers[selected]
    val nextBot = tier.bots.firstOrNull { it.id !in beaten } ?: tier.bots.first()
    val others = tiers.indices.filter { it != selected }.reversed()

    val header: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LadderColors.Accent)
                }
                Text("♞ Ladder Bot", fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                IconButton(onClick = { showAbout = true }) {
                    Surface(shape = RoundedCornerShape(8.dp), color = LadderColors.Border.copy(alpha = 0.45f)) {
                        Text("Beta", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            Text(
                if (isVi) "✦ Leo thang hạng • Chạm đỉnh ✦" else "✦ Climb the ladder • Reach the top ✦",
                fontSize = 13.sp,
                color = LadderColors.Accent
            )
        }
    }
    val featured: @Composable () -> Unit = {
        FeaturedTier(tier, beaten, isVi, onPlay)
    }
    val footer: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PlayerCard(playerName, avatarB64, elo, leaderboardPlace)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LadderButton(if (isVi) "BXH" else "Leaderboard", if (isVi) "Top người chơi" else "Top players", Icons.Rounded.EmojiEvents, Modifier.weight(1f), onOpenLeaderboard)
                LadderButton(if (isVi) "Tiến độ" else "Your Progress", if (isVi) "Theo dõi rank" else "Track your rank", Icons.Rounded.BarChart, Modifier.weight(1f), onOpenProgress)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LadderButton(if (isVi) "Cài đặt" else "Settings", if (isVi) "Chọn Bot Coach" else "Customize bot", Icons.Rounded.Settings, Modifier.weight(1f).testTag("ladder_coach_button")) { showCoaches = true }
                LadderButton(if (isVi) "Giới thiệu" else "About", if (isVi) "Luật & trợ giúp" else "Info & Help", Icons.Rounded.Info, Modifier.weight(1f)) { showAbout = true }
            }
        }
    }
    val play: @Composable () -> Unit = {
        Surface(
            onClick = { onPlay(nextBot.id) },
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            contentColor = Color.White,
            border = BorderStroke(2.dp, LadderColors.Accent),
            modifier = Modifier.fillMaxWidth().testTag("play_ladder_button")
        ) {
            Row(
                Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF3B1180), Color(0xFF8B3DF0), Color(0xFF3B1180)))).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(38.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(if (isVi) "Chơi Ladder" else "Play Ladder", fontSize = 21.sp, fontWeight = FontWeight.Black)
                    Text("vs ${nextBot.displayName} (${nextBot.elo})", fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }

    Surface(Modifier.fillMaxSize().testTag("ladder_screen"), color = LadderColors.Background, contentColor = Color.White) {
        BoxWithConstraints {
            // Tall screens keep the player card pinned as in the design; short ones scroll everything.
            val tall = maxHeight >= 700.dp
            Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (tall) {
                    header()
                    featured()
                }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!tall) {
                        item { header() }
                        item { featured() }
                    }
                    items(others, key = { it }) { index ->
                        TierRow(tiers[index], beaten) { selected = index }
                    }
                    if (!tall) item { footer() }
                }
                if (tall) footer()
                play()
            }
        }
    }

    if (showCoaches) {
        CoachPickerDialog(coachId, isVi, onSelectCoach) { showCoaches = false }
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("OK") } },
            title = { Text("Ladder Bot") },
            text = {
                Text(
                    if (isVi) "Thắng đủ 5 bot của một bậc để lên rank đó. Thắng lần đầu một bot hơn bạn từ 1000 Elo được +200. Ván Ladder có tính Elo, thua sẽ bị trừ."
                    else "Beat all 5 bots of a tier to reach that rank. A first win over a bot 1000 Elo above you gives +200. Ladder games are rated, so a loss costs Elo."
                )
            }
        )
    }
}

@Composable
private fun FeaturedTier(tier: LadderTier, beaten: Set<String>, isVi: Boolean, onPlay: (String) -> Unit) {
    val style = rankStyle(tier.rank)
    val done = tier.bots.count { it.id in beaten }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(style.color.copy(alpha = 0.45f), LadderColors.Card)))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RankEmblem(tier.rank, width = 112.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tierName(tier), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), maxLines = 1)
                    Text("$done/${tier.bots.size}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("♛ ${tier.floorElo} Elo", fontSize = 13.sp, color = Color(0xFFFFD873))
                TierProgress(done, tier.bots.size, style.color)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            tier.bots.forEach { bot ->
                Column(
                    Modifier.weight(1f).clickable { onPlay(bot.id) }.testTag("ladder_bot_${bot.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        AvatarImage(resId = bot.avatarRes, contentDescription = bot.displayName, size = 42.dp)
                        if (bot.id in beaten) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = if (isVi) "Đã thắng" else "Beaten", tint = Color(0xFF62E03A), modifier = Modifier.size(17.dp))
                        }
                    }
                    Text("${bot.elo}", fontSize = 11.sp, color = LadderColors.Muted)
                }
            }
        }
    }
}

@Composable
private fun TierRow(tier: LadderTier, beaten: Set<String>, onClick: () -> Unit) {
    val style = rankStyle(tier.rank)
    val done = tier.bots.count { it.id in beaten }
    val complete = done == tier.bots.size
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (complete) style.color.copy(alpha = 0.2f) else LadderColors.Card,
        contentColor = Color.White,
        border = BorderStroke(if (complete) 2.dp else 1.dp, if (complete) style.color else LadderColors.Border.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth().testTag("tier_${tier.floorElo}")
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            RankEmblem(tier.rank, width = 70.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tierName(tier), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    Text("  ♛ ${tier.floorElo} Elo", fontSize = 12.sp, color = LadderColors.Muted, maxLines = 1)
                }
                TierProgress(done, tier.bots.size, style.color)
            }
            Spacer(Modifier.width(10.dp))
            Text("$done/${tier.bots.size}", fontWeight = FontWeight.Bold, color = LadderColors.Accent)
            if (complete) {
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = style.color, modifier = Modifier.size(20.dp))
            }
        }
    }
}

private fun tierName(tier: LadderTier): String = when (tier.rank.code) {
    "GM" -> "Grand Master"
    else -> tier.rank.label
}

@Composable
private fun TierProgress(done: Int, total: Int, color: Color) {
    LinearProgressIndicator(
        progress = { done / total.coerceAtLeast(1).toFloat() },
        color = color,
        trackColor = Color.White.copy(alpha = 0.14f),
        modifier = Modifier.fillMaxWidth().height(6.dp)
    )
}

@Composable
private fun PlayerCard(name: String, avatarB64: String, elo: Int, place: String) {
    val rank = EloRanks.forElo(elo)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = LadderColors.Card,
        contentColor = Color.White,
        border = BorderStroke(1.5.dp, LadderColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(name, avatarB64, size = 48.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RankEmblem(rank, width = 46.dp)
                    Text("  $elo Elo", fontSize = 13.sp, color = LadderColors.Accent)
                }
            }
            Text("♛ Rank: $place", fontWeight = FontWeight.ExtraBold, color = LadderColors.Accent, fontSize = 16.sp)
        }
    }
}

@Composable
private fun LadderButton(title: String, subtitle: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = LadderColors.Card,
        contentColor = Color.White,
        border = BorderStroke(1.dp, LadderColors.Border),
        modifier = modifier
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (icon == Icons.Rounded.EmojiEvents) Color(0xFFFFC53D) else LadderColors.Accent)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                Text(subtitle, fontSize = 11.sp, color = LadderColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
