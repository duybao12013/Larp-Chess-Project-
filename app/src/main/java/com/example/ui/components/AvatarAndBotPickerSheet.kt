package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BotCatalog
import com.example.chess.BotCategory
import com.example.chess.BotProfile
import com.example.ui.theme.ChampGold
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotOrAvatarPickerSheet(
    title: String,
    isVi: Boolean,
    isAvatarMode: Boolean,
    selectedId: String,
    onSelect: (BotProfile) -> Unit,
    onResetDefaultAvatar: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(if (isAvatarMode) BotCategory.ALL else BotCategory.ENGINE) }
    val accent = MaterialTheme.colorScheme.primary

    val filtered = remember(query, category) {
        val base = BotCatalog.byCategory(category)
        val q = query.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.displayName.lowercase().contains(q) ||
                it.bioEn.lowercase().contains(q) ||
                it.style.labelEn.lowercase().contains(q) ||
                it.rankBadge().code.lowercase().contains(q) ||
                it.rankBadge().labelEn.lowercase().contains(q) ||
                it.elo.toString().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.testTag("bot_avatar_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isVi) "${filtered.size} lựa chọn" else "${filtered.size} portraits",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAvatarMode && onResetDefaultAvatar != null && selectedId.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            onResetDefaultAvatar()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isVi) "Mặc định" else "Default", fontSize = 12.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = if (isVi) "Đóng" else "Close")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                placeholder = {
                    Text(
                        if (isVi) "Tìm bot, hạng, Elo..." else "Search bot, rank, Elo...",
                        maxLines = 1
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("picker_search_input")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(BotCategory.entries) { cat ->
                    val label = if (cat == BotCategory.ALL) {
                        "${if (isVi) cat.labelVi else cat.labelEn} (${BotCatalog.bots.size})"
                    } else {
                        if (isVi) cat.labelVi else cat.labelEn
                    }
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(label, maxLines = 1, fontSize = 12.sp) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isVi) "Không tìm thấy kết quả phù hợp" else "No matching portraits found",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = { query = ""; category = BotCategory.ALL }) {
                            Text(if (isVi) "Xem tất cả" else "Show All")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { bot ->
                        val isSelected = bot.id == selectedId
                        val ringColor = when {
                            isSelected -> accent
                            bot.category == BotCategory.COACH -> ChampGold
                            bot.category == BotCategory.MASTER -> Color(0xFF42A5F5)
                            else -> MaterialTheme.colorScheme.outline
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, ringColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelect(bot)
                                    onDismiss()
                                }
                                .testTag("picker_item_${bot.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box {
                                    AvatarImage(
                                        resId = bot.avatarRes,
                                        contentDescription = bot.displayName,
                                        size = 64.dp,
                                        borderColor = ringColor,
                                        borderWidth = if (isSelected) 2.5.dp else 1.5.dp,
                                        shape = if (bot.category == BotCategory.ENGINE) RoundedCornerShape(16.dp) else CircleShape
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = accent,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .background(MaterialTheme.colorScheme.background, CircleShape)
                                                .align(Alignment.TopEnd)
                                        )
                                    }
                                }
                                Text(
                                    text = bot.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!isAvatarMode) {
                                    val badge = bot.rankBadge()
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        RankTitleChip(badge = badge)
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = badge.color.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "${bot.elo}",
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) accent else badge.color,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
