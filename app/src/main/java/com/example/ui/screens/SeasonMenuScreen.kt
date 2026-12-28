package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.EloRanks
import com.example.data.Currency
import com.example.data.SEASON_ONE
import com.example.data.Wallet
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GoldDust
import com.example.ui.components.RankEmblem
import com.example.ui.components.SeasonColors
import com.example.ui.components.pressBounce
import com.example.ui.components.rememberEntrance
import com.example.ui.components.riseIn
import com.example.ui.components.shimmerSweep

data class SeasonMenuStats(val wins: Int, val games: Int, val streak: Int)

data class SeasonMenuActions(
    val onPlay: () -> Unit,
    val onLadder: () -> Unit,
    val onShop: () -> Unit,
    val onCurrency: () -> Unit,
    val onEffects: () -> Unit,
    val onAvatar: () -> Unit,
    val onElo: () -> Unit,
    val onPuzzles: () -> Unit,
    val onLessons: () -> Unit,
    val onAnalysis: () -> Unit,
    val onSettings: () -> Unit,
    val onProfile: () -> Unit,
    val onDaily: () -> Unit,
    val onChooseTier: (() -> Unit)? = null
)

/** Season 1 main menu: profile, currencies and the big feature tiles. */
@Composable
fun SeasonMenuScreen(
    isVi: Boolean,
    name: String,
    @DrawableRes avatarRes: Int?,
    signedIn: Boolean,
    elo: Int,
    stats: SeasonMenuStats,
    wallet: Wallet,
    dailyReady: Boolean,
    liemTheme: Boolean,
    actions: SeasonMenuActions,
    onUiSound: () -> Unit = {}
) {
    val trim = if (liemTheme) Color(0xFFE0232B) else SeasonColors.Gold
    val entrance = rememberEntrance("season_menu")
    fun tap(action: () -> Unit): () -> Unit = { onUiSound(); action() }
    val rank = EloRanks.forElo(elo)
    val level = wallet.level

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(if (liemTheme) Color(0xFF2A0507) else Color(0xFF171005), SeasonColors.Night)))
            .testTag("season_menu")
    ) {
        GoldDust(color = trim)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.logo_larp), contentDescription = "LarpChess", modifier = Modifier.height(40.dp))
                Spacer(Modifier.weight(1f))
                IconButton(onClick = tap(actions.onDaily), modifier = Modifier.testTag("daily_gift_button")) {
                    Box {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = if (isVi) "Quà hằng ngày" else "Daily gift", tint = SeasonColors.GoldLight)
                        if (dailyReady) Box(Modifier.align(Alignment.TopEnd).size(9.dp).background(Color.Red, RoundedCornerShape(50)))
                    }
                }
                IconButton(onClick = tap(actions.onSettings)) {
                    Icon(Icons.Rounded.Settings, contentDescription = if (isVi) "Cài đặt" else "Settings", tint = SeasonColors.GoldLight)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyPill(Currency.DIAMONDS, wallet.diamonds, onClick = tap(actions.onCurrency))
                CurrencyPill(Currency.COINS, wallet.coins, onClick = tap(actions.onCurrency))
            }

            // Profile card
            Column(
                Modifier
                    .riseIn(entrance, 0)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SeasonColors.Panel.copy(alpha = 0.92f))
                    .border(1.dp, trim.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(84.dp)
                            .pressBounce()
                            .clip(RoundedCornerShape(16.dp))
                            .border(3.dp, Brush.linearGradient(listOf(SeasonColors.GoldLight, trim)), RoundedCornerShape(16.dp))
                            .shimmerSweep()
                            .clickable(onClick = tap(actions.onAvatar))
                            .testTag("menu_avatar")
                    ) {
                        Image(
                            painterResource(avatarRes ?: R.drawable.ava_knight),
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.clickable(onClick = tap(actions.onProfile)), verticalAlignment = Alignment.CenterVertically) {
                            Text(name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.Edit, contentDescription = if (isVi) "Sửa" else "Edit", tint = SeasonColors.GoldLight, modifier = Modifier.size(15.dp))
                        }
                        Text("${rank.label} • $elo Elo", color = SeasonColors.GoldLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (!signedIn) {
                            Text(if (isVi) "Khách • chạm tên để đăng nhập" else "Guest • tap the name to sign in", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                    RankEmblem(rank, 86.dp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Lv ${level.level}", color = SeasonColors.Violet, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    LinearProgressIndicator(
                        progress = { level.progress },
                        color = SeasonColors.Violet,
                        trackColor = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp).height(7.dp).clip(RoundedCornerShape(50))
                    )
                    Text("${level.xpIntoLevel}/${level.xpForNext} XP", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                }
                Row(Modifier.fillMaxWidth()) {
                    Stat(if (isVi) "Thắng" else "Wins", stats.wins, Modifier.weight(1f))
                    Stat(if (isVi) "Ván" else "Games", stats.games, Modifier.weight(1f))
                    Stat(if (isVi) "Chuỗi thắng" else "Win streak", stats.streak, Modifier.weight(1f))
                }
            }

            Text(
                "LarpChess Season ${SEASON_ONE.number} • ${SEASON_ONE.remaining(isVi)}",
                color = SeasonColors.GoldLight,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            actions.onChooseTier?.let {
                MenuTile(R.drawable.menu_elo, if (isVi) "Chọn trình độ" else "Pick your level", if (isVi) "Đặt Elo khởi điểm" else "Set your starting Elo", Color(0xFF1E7A2E), tap(it), Modifier.fillMaxWidth())
            }

            val tiles = listOf(
                Tile(R.drawable.menu_more, if (isVi) "Chơi ngay" else "Play", if (isVi) "Bot, online, bạn bè" else "Bots, online, friends", Color(0xFF8A5A10), "tile_play", actions.onPlay),
                Tile(R.drawable.menu_ladder, "Ladder", if (isVi) "Thắng để nhận xu" else "Win coins & Elo", Color(0xFFA86A00), "tile_ladder", actions.onLadder),
                Tile(R.drawable.menu_pack, "Shop", if (isVi) "Pack & avatar" else "Packs & avatars", Color(0xFF5B1C9C), "tile_shop", actions.onShop),
                Tile(R.drawable.menu_effect, if (isVi) "Hiệu ứng" else "Effects", if (isVi) "Bàn, quân, nền" else "Boards & pieces", Color(0xFF123C9E), "tile_effects", actions.onEffects),
                Tile(R.drawable.menu_elo, "Elo", if (isVi) "Theo dõi xếp hạng" else "Track your rating", Color(0xFF1E7A2E), "tile_elo", actions.onElo),
                Tile(R.drawable.menu_fx, "Avatar", if (isVi) "Chọn huyền thoại" else "Choose a legend", Color(0xFF6A1FB0), "tile_avatar", actions.onAvatar)
            )
            tiles.chunked(2).forEachIndexed { row, pair ->
                Row(Modifier.riseIn(entrance, row + 1), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { MenuTile(it.art, it.title, it.sub, it.color, tap(it.onClick), Modifier.weight(1f).testTag(it.tag)) }
                }
            }
            Row(Modifier.riseIn(entrance, 4), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallAction(if (isVi) "Câu đố" else "Puzzles", tap(actions.onPuzzles), Modifier.weight(1f))
                SmallAction(if (isVi) "Bài học" else "Lessons", tap(actions.onLessons), Modifier.weight(1f))
                SmallAction(if (isVi) "Phân tích" else "Analysis", tap(actions.onAnalysis), Modifier.weight(1f))
            }
            Box(
                Modifier
                    .riseIn(entrance, 5)
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF2B1D05), Color(0xFF0C0904))))
                    .border(1.dp, trim.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .shimmerSweep()
                    .clickable(onClick = tap(actions.onLadder))
            ) {
                Image(painterResource(R.drawable.deco_king), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(120.dp))
                Text(
                    if (isVi) "Đạt 3000 Elo — trở thành Thần Cờ!" else "Reach 3000 Elo — become a Chess God!",
                    color = SeasonColors.GoldLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp, end = 120.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

private data class Tile(val art: Int, val title: String, val sub: String, val color: Color, val tag: String, val onClick: () -> Unit)

@Composable
private fun Stat(label: String, value: Int, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("%,d".format(value), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
    }
}

@Composable
private fun MenuTile(art: Int, title: String, sub: String, color: Color, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier
            .pressBounce()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.55f), Color(0xFF0C0904))))
            .border(1.5.dp, color.copy(alpha = 0.95f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Image(painterResource(art), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(70.dp))
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, maxLines = 1)
            Text(sub, color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun SmallAction(label: String, onClick: () -> Unit, modifier: Modifier) {
    Text(
        label,
        color = SeasonColors.GoldLight,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = modifier
            .pressBounce()
            .clip(RoundedCornerShape(12.dp))
            .background(SeasonColors.Panel)
            .border(1.dp, SeasonColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    )
}
