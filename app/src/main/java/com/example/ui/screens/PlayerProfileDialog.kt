package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EloRanks
import com.example.data.FirestoreRepository
import com.example.data.PublicProfile

@Composable
fun PlayerProfileDialog(uid: String, repo: FirestoreRepository, isVi: Boolean, onDismiss: () -> Unit) {
    val result by produceState<Result<PublicProfile?>?>(null, uid) {
        value = repo.getPublicProfile(uid)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(if (isVi) "Đóng" else "Close") } },
        title = { Text(result?.getOrNull()?.username ?: if (isVi) "Hồ sơ" else "Profile") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val loaded = result
                val p = loaded?.getOrNull()
                if (loaded == null) {
                    CircularProgressIndicator()
                } else if (p == null) {
                    Text(if (isVi) "Không tải được hồ sơ" else "Could not load this profile")
                } else {
                    val elo = p.rapidRating.toInt()
                    val rank = EloRanks.forElo(elo)
                    Image(painterResource(rank.iconRes), contentDescription = rank.label, modifier = Modifier.size(84.dp))
                    Text("${rank.label} • $elo Elo", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (isVi) "Thắng ${p.wins} • Thua ${p.losses} • Hòa ${p.draws}" else "W ${p.wins} • L ${p.losses} • D ${p.draws}")
                }
            }
        }
    )
}
