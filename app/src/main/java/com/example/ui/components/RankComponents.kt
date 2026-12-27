package com.example.ui.components

import com.example.chess.EloRanks
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EloRatingSystem
import com.example.chess.RankBadgeInfo
import com.example.chess.StartingSkillTier
import com.example.data.GlobalTrialConfig
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RoyalPurple

@Composable
fun RankTitleChip(
    badge: RankBadgeInfo,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = badge.color.copy(alpha = 0.2f),
        border = if (badge.isSpecialTitle) BorderStroke(1.dp, badge.color.copy(alpha = 0.65f)) else null,
        modifier = modifier
    ) {
        Text(
            text = badge.code,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = badge.color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun LuckyCrownChip(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = RoyalPurple.copy(alpha = 0.24f),
        border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.75f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(10.dp))
            Text(
                text = "LUCKY",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RoyalPurple
            )
        }
    }
}

@Composable
fun PlayerRankBadges(
    elo: Int,
    rankTitle: String,
    hasBeatenAdmin: Boolean,
    isAdminBadge: Boolean = false,
    modifier: Modifier = Modifier
) {
    val primary = remember(elo, rankTitle, hasBeatenAdmin) {
        EloRatingSystem.tierFor(elo, rankTitle, hasBeatenAdmin = false)
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val rank = EloRanks.forElo(elo)
        Image(
            painter = painterResource(rank.iconRes),
            contentDescription = rank.label,
            modifier = Modifier.size(28.dp)
        )
        if (hasBeatenAdmin && primary != RankBadgeInfo.LUCKY) {
            LuckyCrownChip()
        }
        if (isAdminBadge) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = NeonGreen.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "ADMIN",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NeonGreen,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun GlobalTrialBanner(
    trial: GlobalTrialConfig,
    isVi: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!trial.isActive()) return
    val remaining = trial.remainingLabel(isVi)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF2B1C47), Color(0xFF473712))))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("global_trial_banner")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampGold, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = trial.label.ifBlank {
                        if (isVi) "Dùng thử Premium miễn phí đang mở!" else "Free Trial Premium Event Active!"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isVi) "Mọi người dùng được mở khóa Gói phong cách & Pro • $remaining"
                    else "All Style Packs, Custom Sounds & Pro unlocked • $remaining",
                    color = ChampGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Surface(shape = RoundedCornerShape(8.dp), color = ChampGold.copy(alpha = 0.24f)) {
                Text(
                    text = "TRIAL",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ChampGold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun SkillTierPickerDialog(
    isVi: Boolean,
    onSelect: (StartingSkillTier) -> Unit,
    onDismiss: () -> Unit
) {
    var chosen by remember { mutableStateOf(StartingSkillTier.NORMAL) }
    val accent = MaterialTheme.colorScheme.primary

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampGold) },
        title = {
            Text(
                text = if (isVi) "Chọn trình độ cờ vua của bạn" else "Choose Your Chess Level",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isVi) {
                        "Elo chỉ thay đổi qua trận Online. 5 trận đầu tiên sẽ cộng/trừ Elo nhanh để xếp hạng chuẩn!"
                    } else {
                        "Elo updates from online matches only. Your first 5 rounds give boosted Elo swings to calibrate fast!"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StartingSkillTier.entries.forEach { tier ->
                    val active = chosen == tier
                    val icon = when (tier) {
                        StartingSkillTier.BEGINNER -> Icons.Rounded.School
                        StartingSkillTier.NORMAL -> Icons.Rounded.SportsEsports
                        StartingSkillTier.MASTER -> Icons.Rounded.EmojiEvents
                    }
                    val tint = when (tier) {
                        StartingSkillTier.BEGINNER -> BrilliantTeal
                        StartingSkillTier.NORMAL -> ElectricBlue
                        StartingSkillTier.MASTER -> ChampGold
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) tint else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { chosen = tier }
                            .testTag("skill_tier_${tier.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (isVi) tier.titleVi else tier.titleEn,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (isVi) tier.subtitleVi else tier.subtitleEn,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = tint.copy(alpha = 0.22f)) {
                                Text(
                                    text = "${tier.startingElo}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = tint,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelect(chosen) },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.height(48.dp).testTag("skill_tier_confirm")
            ) {
                Text(
                    if (isVi) "Bắt đầu với ${chosen.startingElo} Elo" else "Start at ${chosen.startingElo} Elo",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
