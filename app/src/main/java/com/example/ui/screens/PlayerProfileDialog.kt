package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EloRanks
import com.example.data.FirestoreRepository
import com.example.data.PublicProfile
import com.example.ui.components.ProfileAvatar

@Composable
fun PlayerProfileDialog(uid: String, repo: FirestoreRepository, isVi: Boolean, onDismiss: () -> Unit) {
    val result by produceState<Result<PublicProfile?>?>(null, uid) {
        value = repo.getPublicProfile(uid)
    }
    val loaded = result
    val profile = loaded?.getOrNull()
    if (profile != null) {
        PlayerProfileCard(profile, isVi, onDismiss)
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = { TextButton(onClick = onDismiss) { Text(if (isVi) "Đóng" else "Close") } },
            text = {
                if (loaded == null) CircularProgressIndicator()
                else Text(if (isVi) "Không tải được hồ sơ" else "Could not load this profile")
            }
        )
    }
}

@Composable
fun PlayerProfileCard(p: PublicProfile, isVi: Boolean, onDismiss: () -> Unit) {
    val elo = p.rapidRating.toInt()
    val rank = EloRanks.forElo(elo)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isVi) "Đóng" else "Close") } },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfileAvatar(p.username, p.avatarB64, size = 92.dp)
                Text(EloRanks.tag(p.username, elo), fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                if (p.caption.isNotBlank()) {
                    Text("“${p.caption}”", fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Image(painterResource(rank.iconRes), contentDescription = rank.label, modifier = Modifier.size(76.dp))
                Text(rank.label, fontWeight = FontWeight.Bold)
                Text(if (isVi) "Thắng ${p.wins} • Thua ${p.losses} • Hòa ${p.draws}" else "W ${p.wins} • L ${p.losses} • D ${p.draws}")
            }
        }
    )
}
