package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.Ladder
import com.example.ui.components.AvatarImage
import com.example.ui.components.RankHeader
import com.example.ui.theme.NeonGreen

@Composable
fun LadderScreen(
    isVi: Boolean,
    elo: Int,
    beaten: Set<String>,
    onPlay: (botId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tiers = Ladder.tiers
    val suggested = tiers.indexOfFirst { it.floorElo > elo }.let { if (it < 0) tiers.lastIndex else it }
    var open by rememberSaveable { mutableIntStateOf(suggested) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Text("Ladder", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            }
        }
        item {
            RankHeader(
                title = if (isVi) "Leo rank" else "Climb the ranks",
                subtitle = if (isVi) "Thắng đủ 5 bot để lên rank đó. Thắng bot hơn bạn 1000 Elo: +200."
                else "Beat all 5 bots to reach that rank. Beat a bot 1000 Elo above you: +200.",
                elo = elo
            )
        }
        items(tiers.indices.toList()) { index ->
            val tier = tiers[index]
            val done = tier.bots.count { it.id in beaten }
            val expanded = open == index
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (done == tier.bots.size) NeonGreen else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clickable { open = if (expanded) -1 else index },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(painterResource(tier.rank.iconRes), contentDescription = tier.rank.label, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${tier.rank.label} • ${tier.floorElo} Elo",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LinearProgressIndicator(
                                progress = { done / tier.bots.size.coerceAtLeast(1).toFloat() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("$done/${tier.bots.size}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (expanded) {
                        tier.bots.forEach { bot ->
                            Row(
                                Modifier.fillMaxWidth().clickable { onPlay(bot.id) }.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarImage(resId = bot.avatarRes, contentDescription = bot.displayName, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(bot.displayName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${bot.elo} Elo", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (bot.id in beaten) Icon(Icons.Rounded.CheckCircle, contentDescription = "Beaten", tint = NeonGreen)
                                else Text(if (isVi) "Đấu" else "Play", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
