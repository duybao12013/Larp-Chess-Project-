package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.BotCatalog
import com.example.chess.BotCategory
import com.example.data.OnlineMatch
import com.example.ui.LarpStrings
import com.example.ui.components.AvatarImage
import com.example.ui.components.BotOrAvatarPickerSheet
import com.example.ui.components.RankTitleChip
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.random.Random

@Composable
fun PlayHubScreen(
    strings: LarpStrings,
    isSignedIn: Boolean,
    selectedBotId: String,
    onSelectBotId: (String) -> Unit,
    openMatches: List<OnlineMatch>,
    myMatches: List<OnlineMatch>,
    currentUid: String?,
    onStartAiGame: (botId: String, timeControlSec: Int, playerIsWhite: Boolean, tcKey: String) -> Unit,
    onStartPassAndPlay: (timeControlSec: Int, tcKey: String) -> Unit,
    onCreateOnlineMatch: (timeControlSec: Int, onResult: (Result<OnlineMatch>) -> Unit) -> Unit,
    onJoinMatchByCode: (code: String, onResult: (Result<OnlineMatch>) -> Unit) -> Unit,
    onJoinMatchById: (matchId: String, onResult: (Result<OnlineMatch>) -> Unit) -> Unit,
    onOpenExistingMatch: (matchId: String) -> Unit,
    onRequireSignIn: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val selectedBot = remember(selectedBotId) { BotCatalog.findBot(selectedBotId) }
    var showBotPicker by remember { mutableStateOf(false) }
    var selectedTcIdx by remember { mutableIntStateOf(2) }
    var sideChoice by remember { mutableIntStateOf(0) } // 0=white, 1=black, 2=random
    var roomCodeInput by remember { mutableStateOf("") }
    var busyOnline by remember { mutableStateOf(false) }

    val tcOptions = listOf(
        Triple(60, "1 min", "bullet"),
        Triple(180, "3 min", "blitz"),
        Triple(600, "10 min", "rapid"),
        Triple(0, strings.unlimited, "rapid")
    )
    val selectedTc = tcOptions[selectedTcIdx]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("play_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.playHubTitle,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Play vs AI Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).background(accent.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = accent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isVi) "Bot Xếp hạng (Ladder)" else "Ladder Bots (Ranked)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (strings.isVi) "Dùng chung Elo & Hạng với đấu Online" else "Same Elo & Rank titles as Online matches",
                                style = MaterialTheme.typography.bodyMedium,
                                color = accent
                            )
                        }
                    }

                    Text(
                        if (strings.isVi) "Đối thủ Xếp hạng (${BotCatalog.bots.size})" else "Ranked Opponent (${BotCatalog.bots.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, selectedBot.rankBadge().color.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showBotPicker = true }
                            .testTag("choose_bot_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarImage(
                                resId = selectedBot.avatarRes,
                                contentDescription = selectedBot.displayName,
                                size = 56.dp,
                                borderColor = if (selectedBot.category == BotCategory.COACH) ChampGold else selectedBot.rankBadge().color,
                                borderWidth = 2.dp,
                                shape = if (selectedBot.category == BotCategory.ENGINE) RoundedCornerShape(14.dp) else androidx.compose.foundation.shape.CircleShape
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = selectedBot.displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    RankTitleChip(badge = selectedBot.rankBadge())
                                    Surface(shape = RoundedCornerShape(6.dp), color = selectedBot.rankBadge().color.copy(alpha = 0.18f)) {
                                        Text(
                                            text = "${selectedBot.elo} Elo",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = selectedBot.rankBadge().color,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${if (strings.isVi) selectedBot.style.labelVi else selectedBot.style.labelEn} • ${if (strings.isVi) selectedBot.bioVi else selectedBot.bioEn}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { showBotPicker = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(if (strings.isVi) "Đổi" else "Change", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Text(strings.timeControl, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        tcOptions.forEachIndexed { idx, opt ->
                            FilterChip(
                                selected = selectedTcIdx == idx,
                                onClick = { selectedTcIdx = idx },
                                label = { Text(opt.second, fontSize = 11.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(strings.playAs, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(strings.white, strings.black, strings.random).forEachIndexed { idx, label ->
                            FilterChip(
                                selected = sideChoice == idx,
                                onClick = { sideChoice = idx },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val isWhite = when (sideChoice) {
                                0 -> true
                                1 -> false
                                else -> Random.nextBoolean()
                            }
                            onStartAiGame(selectedBot.id, selectedTc.first, isWhite, selectedTc.third)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_ai_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.startGame, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // Pass & Play Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onStartPassAndPlay(selectedTc.first, selectedTc.third) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).background(BrilliantTeal.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = null, tint = BrilliantTeal)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.passAndPlay, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(strings.passAndPlaySub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { onStartPassAndPlay(selectedTc.first, selectedTc.third) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrilliantTeal, contentColor = Color(0xFF041C19)),
                        modifier = Modifier.testTag("start_local_pvp_button")
                    ) {
                        Text(strings.play, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Online Play Section
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).background(ElectricBlue.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = ElectricBlue)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.playOnline, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.playOnlineSub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (!isSignedIn) {
                        Text(
                            text = strings.signInRequired,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onRequireSignIn,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(strings.signInWithGoogle, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    busyOnline = true
                                    val tc = if (selectedTc.first > 0) selectedTc.first else 600
                                    onCreateOnlineMatch(tc) { res ->
                                        busyOnline = false
                                        res.onSuccess { onOpenExistingMatch(it.docId) }
                                            .onFailure { onShowMessage(it.localizedMessage ?: "Failed to create room") }
                                    }
                                },
                                enabled = !busyOnline,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("create_online_button")
                            ) {
                                if (busyOnline) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                else {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.createMatch, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = roomCodeInput,
                                onValueChange = { roomCodeInput = it.uppercase().take(6) },
                                label = { Text(strings.enterRoomCode) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    busyOnline = true
                                    onJoinMatchByCode(roomCodeInput) { res ->
                                        busyOnline = false
                                        res.onSuccess { onOpenExistingMatch(it.docId) }
                                            .onFailure { onShowMessage(it.localizedMessage ?: "Room not found") }
                                    }
                                },
                                enabled = roomCodeInput.length == 6 && !busyOnline,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text(strings.join, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // My Active Online Matches
        if (isSignedIn && myMatches.any { it.status != "FINISHED" }) {
            item {
                Text(
                    text = if (strings.isVi) "Trận đấu của tôi" else "Your Active Matches",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            items(myMatches.filter { it.status != "FINISHED" }, key = { "my_${it.docId}" }) { match ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenExistingMatch(match.docId) }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${match.whiteName} vs ${match.blackName.ifBlank { "..." }}",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${match.status} • ${strings.roomCode}: ${match.joinCode}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = accent
                            )
                        }
                        Text(strings.play, color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Open Lobby
        if (isSignedIn) {
            item {
                Text(
                    text = strings.openLobby,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            val waiting = openMatches.filter { it.hostUid != currentUid }
            if (waiting.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.noOpenMatches,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(waiting, key = { it.docId }) { match ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(match.whiteName, fontWeight = FontWeight.Bold)
                                Text(
                                    "${match.timeControlSec / 60} min • ${match.joinCode}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = {
                                    onJoinMatchById(match.docId) { res ->
                                        res.onSuccess { onOpenExistingMatch(it.docId) }
                                            .onFailure { onShowMessage(it.localizedMessage ?: "Cannot join") }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Text(strings.join, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBotPicker) {
        BotOrAvatarPickerSheet(
            title = if (strings.isVi) "Chọn Bot Xếp hạng & Huấn luyện viên" else "Choose Ladder Bot or Coach",
            isVi = strings.isVi,
            isAvatarMode = false,
            selectedId = selectedBot.id,
            onSelect = { onSelectBotId(it.id) },
            onDismiss = { showBotPicker = false }
        )
    }
}
