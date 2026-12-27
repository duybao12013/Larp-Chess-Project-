package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EloRanks
import com.example.data.FirestoreRepository
import com.example.data.UserProfile
import kotlinx.coroutines.launch

/** Admin tool: pick any registered player and set their Elo. */
@Composable
fun AdminEloSection(repo: FirestoreRepository, isVi: Boolean, enabled: Boolean, onShowMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var users by remember { mutableStateOf<List<UserProfile>?>(null) }
    var loading by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<UserProfile?>(null) }
    var eloInput by remember { mutableStateOf("") }

    fun load() {
        loading = true
        scope.launch {
            repo.adminListUsers()
                .onSuccess { users = it }
                .onFailure { onShowMessage(it.localizedMessage ?: "Could not load players") }
            loading = false
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (isVi) "Chỉnh Elo người chơi" else "Edit player Elo", style = MaterialTheme.typography.titleLarge)
            Button(onClick = { load() }, enabled = enabled && !loading, modifier = Modifier.fillMaxWidth()) {
                Text(
                    when {
                        loading -> "…"
                        users == null -> if (isVi) "Tải danh sách người chơi" else "Load players"
                        else -> if (isVi) "Tải lại (${users!!.size})" else "Reload (${users!!.size})"
                    }
                )
            }
            val list = users
            if (list != null) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(if (isVi) "Tìm username" else "Search username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                list.filter { it.username.contains(query.trim(), ignoreCase = true) }.take(30).forEach { user ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            editing = user
                            eloInput = user.rapidRating.toString()
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(EloRanks.tag(user.username, user.rapidRating.toInt()), fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(if (isVi) "Sửa" else "Edit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    editing?.let { user ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("@${user.username}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = eloInput,
                        onValueChange = { eloInput = it.filter(Char::isDigit).take(4) },
                        label = { Text("Elo (100–4000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    TextButton(onClick = {
                        scope.launch {
                            val res = repo.updateProfileCard("", "", user.docId.ifBlank { user.userId })
                            onShowMessage(
                                if (res.isSuccess) (if (isVi) "Đã xóa ảnh và caption" else "Picture and caption removed")
                                else res.exceptionOrNull()?.localizedMessage ?: "Failed"
                            )
                        }
                    }) { Text(if (isVi) "Xóa ảnh + caption" else "Remove picture + caption") }
                }
            },
            confirmButton = {
                Button(
                    enabled = (eloInput.toIntOrNull() ?: 0) in 100..4000,
                    onClick = {
                        val elo = eloInput.toInt()
                        editing = null
                        scope.launch {
                            repo.adminSetElo(user, elo)
                                .onSuccess {
                                    onShowMessage(if (isVi) "Đã đặt Elo của ${user.username} thành $elo" else "${user.username} is now $elo Elo")
                                    load()
                                }
                                .onFailure { onShowMessage(it.localizedMessage ?: "Failed to set Elo") }
                        }
                    }
                ) { Text(if (isVi) "Lưu" else "Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text(if (isVi) "Hủy" else "Cancel") } }
        )
    }
}
