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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.Shop
import com.example.data.ShopAvatar
import com.example.data.Wallet
import com.example.ui.components.GoldDust
import com.example.ui.components.SeasonColors
import com.example.ui.components.pressBounce
import com.example.ui.components.shimmerSweep

/** "Choose Your Avatar": pick among owned avatars; locked ones lead to the shop. */
@Composable
fun AvatarScreen(
    isVi: Boolean,
    wallet: Wallet,
    ownsAll: Boolean,
    selectedId: String,
    onConfirm: (ShopAvatar) -> Unit,
    onMore: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    fun owned(a: ShopAvatar) = ownsAll || wallet.ownsAvatar(a)
    var picked by remember(selectedId) { mutableStateOf(Shop.avatarById(selectedId)) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1C1204), SeasonColors.Night)))
            .testTag("avatar_screen")
    ) {
        GoldDust()
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (isVi) "Chọn Avatar" else "Choose Your Avatar", color = SeasonColors.GoldLight, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text(if (isVi) "Huyền thoại cờ vua" else "Legends of Chess", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
                IconButton(onClick = onBack) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = SeasonColors.Gold) }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Shop.avatars, key = { it.id }) { avatar ->
                    val have = owned(avatar)
                    val on = picked?.id == avatar.id
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .pressBounce()
                            .clip(RoundedCornerShape(14.dp))
                            .border(if (on) 3.dp else 1.5.dp, if (on) SeasonColors.GoldLight else rarityColor(avatar.rarity), RoundedCornerShape(14.dp))
                            .clickable { if (have) picked = avatar else onMore() }
                            .then(if (on) Modifier.shimmerSweep() else Modifier)
                            .testTag("pick_${avatar.id}")
                    ) {
                        Image(painterResource(avatar.art), contentDescription = if (isVi) avatar.item.nameVi else avatar.item.nameEn, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(if (have) 1f else 0.4f))
                        if (!have) Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.align(Alignment.Center).size(22.dp))
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (on) SeasonColors.Gold else Color.Black.copy(alpha = 0.4f))
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
            Text(
                picked?.let { if (isVi) it.item.nameVi else it.item.nameEn } ?: " ",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PickerButton(if (isVi) "Ngẫu nhiên" else "Random", false, Modifier.weight(1f)) {
                    picked = Shop.avatars.filter { owned(it) }.randomOrNull()
                }
                PickerButton(if (isVi) "✓ Xác nhận" else "✓ Confirm", true, Modifier.weight(1.3f).testTag("avatar_confirm")) {
                    picked?.takeIf { owned(it) }?.let(onConfirm)
                }
                PickerButton(if (isVi) "Thêm ›" else "More ›", false, Modifier.weight(1f), onMore)
            }
        }
    }
}

@Composable
private fun PickerButton(label: String, primary: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Text(
        label,
        color = if (primary) Color(0xFF14100C) else SeasonColors.GoldLight,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier
            .pressBounce()
            .clip(RoundedCornerShape(14.dp))
            .background(if (primary) SeasonColors.Gold else SeasonColors.Panel)
            .border(1.dp, SeasonColors.Gold, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp)
    )
}
