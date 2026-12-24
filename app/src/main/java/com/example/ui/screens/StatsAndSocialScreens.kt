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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessContent
import com.example.chess.EloRatingSystem
import com.example.data.AppPreferences
import com.example.data.LocalGameEntity
import com.example.data.PublicProfile
import com.example.data.UserProfile
import com.example.ui.LarpStrings
import com.example.ui.components.PlayerRankBadges
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RoyalPurple

@Composable
fun StatsScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    localGames: List<LocalGameEntity>,
    onChooseSkillTier: () -> Unit = {},
    onAnalyzeGame: (movesSan: List<String>, whiteName: String, blackName: String) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val rapid = cloudProfile?.rapidRating?.toInt() ?: prefs.guestRapid
    val blitz = cloudProfile?.blitzRating?.toInt() ?: prefs.guestBlitz
    val bullet = cloudProfile?.bulletRating?.toInt() ?: prefs.guestBullet
    val puzzle = cloudProfile?.puzzleRating?.toInt() ?: prefs.guestPuzzleRating
    val wins = cloudProfile?.wins?.toInt() ?: prefs.localWins
    val draws = cloudProfile?.draws?.toInt() ?: prefs.localDraws
    val losses = cloudProfile?.losses?.toInt() ?: prefs.localLosses
    val total = (wins + draws + losses).coerceAtLeast(1)

    val onlineGames = cloudProfile?.onlineGamesPlayed?.toInt() ?: prefs.guestOnlineGames
    val startingTierChosen = cloudProfile?.startingTierChosen ?: prefs.guestSkillTier.isNotBlank()
    val rankTitle = cloudProfile?.rankTitle ?: ""
    val imWins = cloudProfile?.imWinsCount?.toInt() ?: 0
    val cmWins = cloudProfile?.cmWinsCount?.toInt() ?: 0
    val hasBeatenAdmin = cloudProfile?.hasBeatenAdmin ?: false
    val peakRapid = cloudProfile?.peakRapid?.toInt() ?: prefs.guestPeakRapid
    val winStreak = cloudProfile?.currentWinStreak?.toInt() ?: prefs.guestWinStreak
    val bestStreak = cloudProfile?.bestWinStreak?.toInt() ?: prefs.guestBestWinStreak
    val lastDelta = cloudProfile?.lastEloDelta?.toInt() ?: prefs.guestLastEloDelta

    val tierInfo = remember(rapid, rankTitle, hasBeatenAdmin) {
        EloRatingSystem.tierFor(rapid, rankTitle, hasBeatenAdmin = false)
    }
    val (goalProgress, goalLabel) = remember(rapid, rankTitle, imWins, cmWins, strings.isVi) {
        EloRatingSystem.nextGoalProgress(rapid, rankTitle, imWins, cmWins, strings.isVi)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("stats_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.historyStats, style = MaterialTheme.typography.headlineLarge)
        }

        // Rank & Title Progress Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, tierInfo.color.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("stats_rank_card")
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            PlayerRankBadges(
                                elo = rapid,
                                rankTitle = rankTitle,
                                hasBeatenAdmin = hasBeatenAdmin,
                                isAdminBadge = false
                            )
                            Text(
                                text = if (strings.isVi) tierInfo.labelVi else tierInfo.labelEn,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = rapid.toString(),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                color = tierInfo.color
                            )
                            if (lastDelta != 0) {
                                val pos = lastDelta > 0
                                val dColor = if (pos) NeonGreen else BlunderRed
                                Surface(shape = RoundedCornerShape(8.dp), color = dColor.copy(alpha = 0.18f)) {
                                    Text(
                                        text = if (pos) "+$lastDelta" else "$lastDelta",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = dColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (onlineGames < EloRatingSystem.PLACEMENT_ROUNDS) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElectricBlue.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (strings.isVi) {
                                    "Trận xếp hạng $onlineGames/${EloRatingSystem.PLACEMENT_ROUNDS} • 5 trận đầu cộng/trừ Elo nhanh!"
                                } else {
                                    "Placement Round $onlineGames/${EloRatingSystem.PLACEMENT_ROUNDS} • Boosted Elo swings active!"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ElectricBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = goalLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(goalProgress * 100).toInt()}%",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = tierInfo.color
                            )
                        }
                        LinearProgressIndicator(
                            progress = { goalProgress },
                            color = tierInfo.color,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (strings.isVi) "Đỉnh: $peakRapid" else "Peak: $peakRapid",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = ChampGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (strings.isVi) "Chuỗi: $winStreak (Tốt nhất $bestStreak)" else "Streak: $winStreak (Best $bestStreak)",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = if (strings.isVi) "Chỉ trận Online mới cập nhật Elo & Danh hiệu"
                        else "Only online matches update Elo & Rank",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!startingTierChosen && onlineGames == 0) {
                        OutlinedButton(
                            onClick = onChooseSkillTier,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("stats_choose_tier_button")
                        ) {
                            Text(
                                text = if (strings.isVi) "Chọn trình độ khởi đầu (300 / 700 / 1500)"
                                else "Choose Starting Level (300 / 700 / 1500)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // 4 Ratings Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigStatTile(strings.rapid, rapid.toString(), Icons.Rounded.Bolt, NeonGreen, Modifier.weight(1f))
                BigStatTile(strings.blitz, blitz.toString(), Icons.Rounded.EmojiEvents, ChampGold, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigStatTile(strings.bullet, bullet.toString(), Icons.Rounded.WorkspacePremium, ElectricBlue, Modifier.weight(1f))
                BigStatTile(strings.puzzles, puzzle.toString(), Icons.Rounded.Star, RoyalPurple, Modifier.weight(1f))
            }
        }

        // Win / Draw / Loss bar
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (strings.isVi) "Kết quả thi đấu" else "Match Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(9.dp))
                    ) {
                        if (wins + draws + losses == 0) {
                            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant))
                        } else {
                            if (wins > 0) Box(Modifier.weight(wins.toFloat() / total).fillMaxHeight().background(NeonGreen))
                            if (draws > 0) Box(Modifier.weight(draws.toFloat() / total).fillMaxHeight().background(Color(0xFF9BA89E)))
                            if (losses > 0) Box(Modifier.weight(losses.toFloat() / total).fillMaxHeight().background(BlunderRed))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${if (strings.isVi) "Thắng" else "Wins"}: $wins", color = NeonGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${if (strings.isVi) "Hòa" else "Draws"}: $draws", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${if (strings.isVi) "Thua" else "Losses"}: $losses", color = BlunderRed, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (strings.isVi) "Lịch sử ván đấu" else "Recent Games", style = MaterialTheme.typography.titleLarge)
                OutlinedButton(
                    onClick = { onAnalyzeGame(ChessContent.sampleReviewMoves, "LarpPlayer", "LarpBot") },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(strings.loadSampleReview, fontSize = 12.sp)
                }
            }
        }

        if (localGames.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, tint = accent, modifier = Modifier.size(36.dp))
                        Text(strings.noGamesYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(localGames, key = { it.id }) { g ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable {
                        val moves = g.movesSan.split(" ").filter { it.isNotBlank() }
                        if (moves.isNotEmpty()) onAnalyzeGame(moves, g.whiteName, g.blackName)
                    }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${g.whiteName} vs ${g.blackName}", fontWeight = FontWeight.Bold)
                            Text("${g.mode} • ${g.timeControl} • ${g.result}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = BrilliantTeal.copy(alpha = 0.16f)) {
                            Text(
                                text = strings.analysis,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrilliantTeal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BigStatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).background(tint.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SocialScreen(
    strings: LarpStrings,
    isSignedIn: Boolean,
    leaderboard: List<PublicProfile>,
    onRequireSignIn: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    var query by remember { mutableStateOf("") }
    val filtered = remember(leaderboard, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) leaderboard
        else leaderboard.filter { it.usernameLower.contains(q) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("social_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.navSocial, style = MaterialTheme.typography.headlineLarge)
        }

        if (!isSignedIn) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.signInRequired, style = MaterialTheme.typography.bodyLarge)
                        Button(
                            onClick = onRequireSignIn,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Text(strings.signInWithGoogle, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@LazyColumn
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(strings.searchPlayersHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(strings.leaderboard, style = MaterialTheme.typography.titleLarge)
        }

        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (strings.isVi) "Không tìm thấy người chơi." else "No matching players yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, p -> p.userId }) { idx, p ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (idx == 0) ChampGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(if (idx == 0) ChampGold.copy(alpha = 0.22f) else accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (idx == 0) ChampGold else accent
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("@${p.username}", fontWeight = FontWeight.Bold)
                                PlayerRankBadges(
                                    elo = p.rapidRating.toInt(),
                                    rankTitle = p.rankTitle,
                                    hasBeatenAdmin = p.hasBeatenAdmin,
                                    isAdminBadge = p.isAdminBadge
                                )
                                if (p.proBadge) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = ChampGold.copy(alpha = 0.2f)) {
                                        Text("PRO", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = ChampGold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                            }
                            Text("W ${p.wins} • L ${p.losses} • D ${p.draws}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = p.rapidRating.toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}
