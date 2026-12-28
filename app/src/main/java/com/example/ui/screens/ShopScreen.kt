package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppPreferences
import com.example.data.BoardTheme
import com.example.data.Currency
import com.example.data.PieceStyle
import com.example.data.Rarity
import com.example.data.Rewards
import com.example.data.SEASON_ONE
import com.example.data.Shop
import com.example.data.ShopAvatar
import com.example.data.ShopItem
import com.example.data.ShopPack
import com.example.data.Wallet
import com.example.data.WallpaperTheme
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GoldDust
import com.example.ui.components.PriceTag
import com.example.ui.components.SeasonColors
import com.example.ui.components.pressBounce
import com.example.ui.components.shimmerSweep

const val SHOP_PACKS = 0
const val SHOP_AVATARS = 1
const val SHOP_EFFECTS = 2
const val SHOP_EARN = 3

fun rarityColor(rarity: Rarity): Color = when (rarity) {
    Rarity.FREE -> Color(0xFF6FBF73)
    Rarity.RARE -> Color(0xFF3D8BFF)
    Rarity.EPIC -> Color(0xFF9B4DFF)
    Rarity.LEGENDARY -> Color(0xFFF2B134)
}

data class ShopActions(
    val onBuy: (ShopItem) -> Unit,
    val onEquip: (ShopAvatar) -> Unit,
    val onOpenPack: (ShopPack) -> Unit,
    val onUseBoard: (BoardTheme) -> Unit,
    val onUsePiece: (PieceStyle) -> Unit,
    val onUseWallpaper: (WallpaperTheme) -> Unit,
    val onOpenSettings: () -> Unit,
    val onDaily: () -> Unit,
    val onPlayLadder: () -> Unit,
    val onBack: () -> Unit
)

/** Everything is bought with coins or diamonds earned by playing. */
@Composable
fun ShopScreen(
    isVi: Boolean,
    prefs: AppPreferences,
    wallet: Wallet,
    ownsAll: Boolean,
    actions: ShopActions,
    initialTab: Int = SHOP_PACKS
) {
    BackHandler(onBack = actions.onBack)
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var picked by remember { mutableStateOf<ShopAvatar?>(null) }
    val tabs = if (isVi) listOf("Pack", "Avatar", "Hiệu ứng", "Kiếm xu") else listOf("Packs", "Avatars", "Effects", "Earn")

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1B0F2E), SeasonColors.Night)))
            .testTag("shop_screen")
    ) {
        GoldDust()
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(92.dp)) {
                Image(painterResource(R.drawable.deco_army), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(210.dp))
                Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = actions.onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Image(painterResource(R.drawable.ic_shop_cart), contentDescription = null, modifier = Modifier.size(46.dp))
                    Column(Modifier.padding(start = 8.dp)) {
                        Text("Shop", color = SeasonColors.GoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                        Text("Season ${SEASON_ONE.number} • ${SEASON_ONE.remaining(isVi)}", color = SeasonColors.GoldLight.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
            }
            Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CurrencyPill(Currency.DIAMONDS, wallet.diamonds, onClick = { tab = SHOP_EARN })
                CurrencyPill(Currency.COINS, wallet.coins, onClick = { tab = SHOP_EARN })
                Spacer(Modifier.weight(1f))
                IconButton(onClick = actions.onDaily) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = if (isVi) "Quà hằng ngày" else "Daily gift", tint = SeasonColors.GoldLight)
                }
            }
            Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEachIndexed { i, label ->
                    val on = tab == i
                    Text(
                        label,
                        color = if (on) Color(0xFF14100C) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .pressBounce()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (on) SeasonColors.Gold else SeasonColors.Panel)
                            .border(1.dp, SeasonColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable { tab = i }
                            .padding(vertical = 10.dp)
                            .testTag("shop_tab_$i")
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (tab == SHOP_AVATARS) 3 else 2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tab) {
                    SHOP_PACKS -> {
                        items(Shop.packs, key = { it.item.id }) { PackCard(it, isVi, ownsAll || wallet.owns(it.item.id), prefs.activeStylePack == it.pack, actions) }
                        note(
                            if (isVi) "Pack do fan làm, không liên kết hay được các kỳ thủ, nhà sáng tạo xác nhận."
                            else "Fan-made packs, not affiliated with or endorsed by the players or creators."
                        )
                    }
                    SHOP_AVATARS -> items(Shop.avatars, key = { it.id }) { avatar ->
                        AvatarCard(avatar, isVi, ownsAll || wallet.ownsAvatar(avatar), prefs.selectedAvatarId == avatar.id) { picked = avatar }
                    }
                    SHOP_EFFECTS -> effects(isVi, prefs, wallet, ownsAll, actions)
                    else -> earn(isVi, wallet, actions)
                }
            }
        }
    }

    picked?.let { avatar ->
        val owned = ownsAll || wallet.ownsAvatar(avatar)
        val packOnly = avatar.packOnly
        AlertDialog(
            onDismissRequest = { picked = null },
            containerColor = SeasonColors.Panel,
            title = { Text(if (isVi) avatar.item.nameVi else avatar.item.nameEn, color = SeasonColors.GoldLight) },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painterResource(avatar.art),
                        contentDescription = null,
                        modifier = Modifier.size(160.dp).clip(RoundedCornerShape(18.dp)).border(3.dp, rarityColor(avatar.rarity), RoundedCornerShape(18.dp)).shimmerSweep()
                    )
                    Text(if (isVi) avatar.rarity.labelVi else avatar.rarity.labelEn, color = rarityColor(avatar.rarity), fontWeight = FontWeight.ExtraBold)
                    if (!owned && packOnly == null) PriceTag(Currency.DIAMONDS, avatar.item.priceNow(), fontSize = 18)
                    if (!owned && packOnly != null) Text(if (isVi) "Có trong ${packOnly.labelVi}" else "Included in the ${packOnly.labelEn}", color = Color.White, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            owned -> { actions.onEquip(avatar); picked = null }
                            packOnly != null -> { picked = null; Shop.packOf(packOnly)?.let(actions.onOpenPack) }
                            else -> actions.onBuy(avatar.item)
                        }
                    },
                    modifier = Modifier.testTag("avatar_dialog_action")
                ) {
                    Text(
                        when {
                            owned -> if (isVi) "Dùng" else "Equip"
                            packOnly != null -> if (isVi) "Xem pack" else "View pack"
                            else -> if (isVi) "Mua avatar" else "Buy avatar"
                        },
                        color = SeasonColors.Gold,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            },
            dismissButton = { TextButton(onClick = { picked = null }) { Text(if (isVi) "Đóng" else "Close", color = Color.White) } }
        )
    }
}

private fun LazyGridScope.note(text: String) {
    item(span = { GridItemSpan(maxLineSpan) }) {
        Text(text, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
    }
}

@Composable
private fun PackCard(pack: ShopPack, isVi: Boolean, owned: Boolean, active: Boolean, actions: ShopActions) {
    val trim = if (active) SeasonColors.GoldLight else SeasonColors.Gold.copy(alpha = 0.5f)
    Column(
        Modifier
            .pressBounce()
            .clip(RoundedCornerShape(16.dp))
            .background(SeasonColors.Panel)
            .border(if (active) 2.dp else 1.dp, trim, RoundedCornerShape(16.dp))
            .clickable { actions.onOpenPack(pack) }
            .testTag("shop_${pack.item.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(if (isVi) pack.item.nameVi else pack.item.nameEn, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1, modifier = Modifier.padding(6.dp))
        Box(Modifier.fillMaxWidth().aspectRatio(1.7f).shimmerSweep()) {
            Image(painterResource(pack.art), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            val off = pack.item.discountPercent()
            if (off > 0 && !owned) {
                Text(
                    "-$off%",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(5.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF7B2FF7)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Box(Modifier.padding(8.dp)) {
            if (owned) {
                Text(
                    if (active) (if (isVi) "✓ Đang dùng" else "✓ Active") else (if (isVi) "Đã sở hữu" else "Owned"),
                    color = SeasonColors.GoldLight, fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
            } else {
                PriceTag(Currency.COINS, pack.item.priceNow(), pack.item.regularPrice)
            }
        }
    }
}

@Composable
private fun AvatarCard(avatar: ShopAvatar, isVi: Boolean, owned: Boolean, equipped: Boolean, onClick: () -> Unit) {
    val color = rarityColor(avatar.rarity)
    Column(
        Modifier
            .pressBounce()
            .clip(RoundedCornerShape(14.dp))
            .background(SeasonColors.Panel)
            .border(if (equipped) 2.5.dp else 1.dp, if (equipped) SeasonColors.GoldLight else color.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 6.dp)
            .testTag("shop_${avatar.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painterResource(avatar.art), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
        Text(if (isVi) avatar.item.nameVi else avatar.item.nameEn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1, modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp))
        Text(if (isVi) avatar.rarity.labelVi else avatar.rarity.labelEn, color = color, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
        when {
            equipped -> Text(if (isVi) "✓ Đang dùng" else "✓ Equipped", color = SeasonColors.GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            owned -> Text(if (isVi) "Đã có" else "Owned", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            avatar.packOnly != null -> Text("Pack", color = SeasonColors.Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            else -> PriceTag(Currency.DIAMONDS, avatar.item.priceNow(), fontSize = 12)
        }
    }
}

private class Effect(val item: ShopItem, val swatch: List<Color>, val inUse: Boolean, val use: () -> Unit)

private fun LazyGridScope.effects(isVi: Boolean, prefs: AppPreferences, wallet: Wallet, ownsAll: Boolean, actions: ShopActions) {
    val list = Shop.boards.map { (theme, item) ->
        val swatch = when (theme) {
            BoardTheme.OCEAN -> listOf(Color(0xFFB7D7F0), Color(0xFF2F6690))
            BoardTheme.MIDNIGHT -> listOf(Color(0xFF6D5BD0), Color(0xFF151033))
            else -> listOf(Color(0xFFE9F0D5), Color(0xFF2F7D4A))
        }
        Effect(item, swatch, prefs.boardTheme == theme) { actions.onUseBoard(theme) }
    } + Shop.pieces.map { (style, item) ->
        val swatch = if (style == PieceStyle.MODERN) listOf(Color(0xFF6AE83A), Color(0xFF1A2520)) else listOf(Color(0xFFFFE08A), Color(0xFF28201B))
        Effect(item, swatch, prefs.pieceStyle == style) { actions.onUsePiece(style) }
    } + Shop.wallpapers.map { (theme, item) ->
        val swatch = if (theme == WallpaperTheme.SKY_GLOW) listOf(Color(0xFF8CC8FF), Color(0xFF0E1D2B)) else listOf(Color(0xFFB07CFF), Color(0xFF170F26))
        Effect(item, swatch, prefs.wallpaperTheme == theme) { actions.onUseWallpaper(theme) }
    } + Effect(Shop.customSound, listOf(Color(0xFFFF8A5B), Color(0xFF4A1C2F)), false, actions.onOpenSettings)

    items(list, key = { it.item.id }) { effect ->
        val owned = ownsAll || wallet.owns(effect.item.id)
        val kind = when {
            effect.item.id.startsWith("board_") -> if (isVi) "Bàn cờ" else "Board"
            effect.item.id.startsWith("piece_") -> if (isVi) "Quân cờ" else "Pieces"
            effect.item.id.startsWith("wall_") -> if (isVi) "Hình nền" else "Wallpaper"
            else -> if (isVi) "Đặc biệt" else "Special"
        }
        Column(
            Modifier
                .pressBounce()
                .clip(RoundedCornerShape(16.dp))
                .background(SeasonColors.Panel)
                .border(1.dp, if (effect.inUse) SeasonColors.GoldLight else SeasonColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .clickable { if (owned) effect.use() else actions.onBuy(effect.item) }
                .padding(10.dp)
                .testTag("shop_${effect.item.id}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(effect.swatch)).shimmerSweep())
            Text(kind, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
            Text(if (isVi) effect.item.nameVi else effect.item.nameEn, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
            if (owned) {
                Text(
                    when {
                        effect.inUse -> if (isVi) "✓ Đang dùng" else "✓ In use"
                        else -> if (isVi) "Chạm để dùng" else "Tap to use"
                    },
                    color = SeasonColors.GoldLight, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            } else {
                PriceTag(Currency.COINS, effect.item.priceNow(), fontSize = 13)
            }
        }
    }
}

private fun LazyGridScope.earn(isVi: Boolean, wallet: Wallet, actions: ShopActions) {
    val rows = if (isVi) listOf(
        "Thắng Ladder: +50 đến 200 xu theo độ mạnh của bot, +40 XP",
        "Chuỗi thắng: thêm tối đa 50 xu",
        "Thắng bot Ladder lần đầu: +${Rewards.FIRST_BOT_DIAMONDS} kim cương",
        "Thắng online: +80 xu, +40 XP",
        "Lên level: +${Rewards.LEVEL_COINS} xu, +${Rewards.LEVEL_DIAMONDS} kim cương",
        "Lên rank mới: +${Rewards.RANK_DIAMONDS} kim cương",
        "Quà hằng ngày: +${Rewards.DAILY_COINS} xu, +${Rewards.DAILY_DIAMONDS} kim cương",
        "Không bán xu hay kim cương bằng tiền thật. Ví lưu trên máy này."
    ) else listOf(
        "Ladder win: +50 to 200 coins by bot strength, +40 XP",
        "Win streak: up to 50 bonus coins",
        "First win over a Ladder bot: +${Rewards.FIRST_BOT_DIAMONDS} diamonds",
        "Online win: +80 coins, +40 XP",
        "Level up: +${Rewards.LEVEL_COINS} coins, +${Rewards.LEVEL_DIAMONDS} diamonds",
        "New rank: +${Rewards.RANK_DIAMONDS} diamonds",
        "Daily gift: +${Rewards.DAILY_COINS} coins, +${Rewards.DAILY_DIAMONDS} diamonds",
        "Coins and diamonds are never sold for money. The wallet is saved on this device."
    )
    item(span = { GridItemSpan(maxLineSpan) }) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SeasonColors.Panel)
                .border(1.dp, SeasonColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (isVi) "Chơi Ladder - kiếm nhiều hơn!" else "Play Ladder - earn more!", color = SeasonColors.GoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text("Level ${wallet.level.level} • ${wallet.level.xpIntoLevel}/${wallet.level.xpForNext} XP", color = SeasonColors.Violet, fontWeight = FontWeight.Bold)
            rows.forEach { Text("• $it", color = Color.White, fontSize = 13.sp) }
            Text(
                if (isVi) "Chơi Ladder ▶" else "Play Ladder ▶",
                color = Color(0xFF14100C),
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .pressBounce()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SeasonColors.Gold)
                    .shimmerSweep()
                    .clickable(onClick = actions.onPlayLadder)
                    .padding(vertical = 14.dp)
                    .testTag("earn_play_ladder")
            )
        }
    }
}
