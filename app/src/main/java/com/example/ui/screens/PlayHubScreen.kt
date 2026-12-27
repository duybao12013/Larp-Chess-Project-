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
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.EmojiEvents
import com.example.chess.EloRanks
import com.example.ui.components.MenuRowCard
import com.example.ui.components.ModeTile
import com.example.ui.components.RankHeader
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
    elo: Int,
    onStartAiGame: (botId: String, timeControlSec: Int, playerIsWhite: Boolean, tcKey: String) -> Unit,
    onStartPassAndPlay: (timeControlSec: Int, tcKey: String) -> Unit,
    onOpenLadder: () -> Unit,
    onCreateOnlineMatch: (timeControlSec: Int, onResult: (Result<OnlineMatch>) -> Unit) -> Unit,
    onJoinMatchByCode: (code: String, onResult: (Result<OnlineMatch>) -> Unit) -> Unit,
    onJoinMatchById: (matchId: String, onResult: (Result<OnlineMatch>) -> Unit) -> Unit,
    onOpenExistingMatch: (matchId: String) -> Unit,
    onRequireSignIn: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val isVi = strings.isVi
    val selectedBot = remember(selectedBotId) { BotCatalog.findBot(selectedBotId) }
    var showBotPicker by remember { mutableStateOf(false) }
    var onlineMode by remember { mutableIntStateOf(1) } // 0=Bullet, 1=Blitz, 2=Normal
    var minuteIdx by remember { mutableIntStateOf(0) }
    var botTcIdx by remember { mutableIntStateOf(2) }
    var sideChoice by remember { mutableIntStateOf(0) } // 0=white, 1=black, 2=random
    var roomCodeInput by remember { mutableStateOf("") }
    var busyOnline by remember { mutableStateOf(false) }

    val modeMinutes = listOf(listOf(1, 2), listOf(3, 5), listOf(10, 30))
    val onlineSec = modeMinutes[onlineMode][minuteIdx] * 60
    val botTimes = listOf(Triple(60, "1 min", "bullet"), Triple(180, "3 min", "blitz"), Triple(600, "10 min", "rapid"), Triple(0, strings.unlimited, "rapid"))
    val botTc = botTimes[botTcIdx]

    val openResult: (Result<OnlineMatch>) -> Unit = { res ->
        busyOnline = false
        res.onSuccess { onOpenExistingMatch(it.docId) }
            .onFailure { onShowMessage(it.localizedMessage ?: if (isVi) "Không vào được trận" else "Could not start the match") }
    }

    fun quickMatch() {
        busyOnline = true
        val mine = myMatches.firstOrNull { it.status == "WAITING" && it.hostUid == currentUid && it.timeControlSec == onlineSec.toLong() }
        if (mine != null) {
            openResult(Result.success(mine))
            return
        }
        // Rooms older than 15 minutes are most likely abandoned.
        val freshAfter = System.currentTimeMillis() / 1000L - 900L
        val other = openMatches.firstOrNull {
            it.hostUid != currentUid && it.openLobby && it.timeControlSec == onlineSec.toLong() &&
                (it.createdAt?.seconds ?: 0L) >= freshAfter
        }
        if (other == null) onCreateOnlineMatch(onlineSec, openResult)
        else onJoinMatchById(other.docId) { res ->
            if (res.isSuccess) openResult(res) else onCreateOnlineMatch(onlineSec, openResult)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("play_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            RankHeader(title = strings.playHubTitle, subtitle = if (isVi) "Chọn chế độ và vào trận" else "Pick a mode and play", elo = elo)
        }

        item {
            SectionTitle(if (isVi) "Ghép trận online" else "Online matchmaking")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        Triple("Bullet", "1–2 min", Icons.Rounded.RocketLaunch to listOf(Color(0xFFF97316), Color(0xFF9A3412))),
                        Triple("Blitz", "3–5 min", Icons.Rounded.Bolt to listOf(Color(0xFFEAB308), Color(0xFF854D0E))),
                        Triple("Normal", "10–30 min", Icons.Rounded.Timer to listOf(Color(0xFF2E90FA), Color(0xFF1E3A8A)))
                    )
                    modes.forEachIndexed { idx, (title, sub, style) ->
                        val selected = onlineMode == idx
                        ModeTile(
                            title = title,
                            subtitle = sub,
                            icon = style.first,
                            colors = if (selected) style.second else style.second.map { it.copy(alpha = 0.4f) },
                            modifier = Modifier.weight(1f).border(
                                if (selected) 2.dp else 0.dp,
                                if (selected) Color.White else Color.Transparent,
                                RoundedCornerShape(18.dp)
                            ).testTag("online_mode_$idx")
                        ) {
                            onlineMode = idx
                            minuteIdx = 0
                        }
                    }
                }
                if (!isSignedIn) {
                    Button(
                        onClick = onRequireSignIn,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(strings.signInWithGoogle, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        modeMinutes[onlineMode].forEachIndexed { idx, minutes ->
                            FilterChip(
                                selected = minuteIdx == idx,
                                onClick = { minuteIdx = idx },
                                label = { Text("$minutes min") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Button(
                        onClick = { quickMatch() },
                        enabled = !busyOnline,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("create_online_button")
                    ) {
                        if (busyOnline) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Text(if (isVi) "Tìm trận" else "Find match", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = roomCodeInput,
                            onValueChange = { roomCodeInput = it.uppercase().take(6) },
                            label = { Text(strings.enterRoomCode) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                busyOnline = true
                                onJoinMatchByCode(roomCodeInput, openResult)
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

        item { SectionTitle(if (isVi) "Chơi offline" else "Offline") }
        item {
            MenuRowCard(
                title = "Ladder",
                subtitle = if (isVi) "Thắng 5 bot để leo rank" else "Beat 5 bots to climb a rank",
                icon = Icons.Rounded.EmojiEvents,
                tint = ChampGold,
                modifier = Modifier.testTag("open_ladder_button"),
                onClick = onOpenLadder
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isVi) "Luyện với Bot (không tính Elo)" else "Practice vs Bot (unrated)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { showBotPicker = true }.testTag("choose_bot_button")
                    ) {
                        AvatarImage(resId = selectedBot.avatarRes, contentDescription = selectedBot.displayName, size = 64.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(selectedBot.displayName, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${EloRanks.forElo(selectedBot.elo).label} • ${selectedBot.elo} Elo",
                                fontSize = 12.sp,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isVi) selectedBot.bioVi else selectedBot.bioEn,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Text(if (isVi) "Đổi ›" else "Change ›", color = accent, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        botTimes.forEachIndexed { idx, opt ->
                            FilterChip(
                                selected = botTcIdx == idx,
                                onClick = { botTcIdx = idx },
                                label = { Text(opt.second, fontSize = 11.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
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
                            onStartAiGame(selectedBot.id, botTc.first, isWhite, botTc.third)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_ai_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.startGame, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
        item {
            MenuRowCard(
                title = strings.passAndPlay,
                subtitle = strings.passAndPlaySub,
                icon = Icons.Rounded.Group,
                tint = BrilliantTeal,
                modifier = Modifier.testTag("start_local_pvp_button"),
                onClick = { onStartPassAndPlay(botTc.first, botTc.third) }
            )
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
        BotPickerDialog(selectedBot.id, isVi, onSelectBotId) { showBotPicker = false }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = MaterialTheme.colorScheme.onBackground
    )
}
