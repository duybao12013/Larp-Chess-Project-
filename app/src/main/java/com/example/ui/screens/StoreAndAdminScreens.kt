package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FirestoreRepository
import com.example.ui.LarpStrings
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.ChampGold

@Composable
fun AdminConsoleScreen(
    strings: LarpStrings,
    isAdmin: Boolean,
    isCloudAdmin: Boolean = isAdmin,
    isLocalAdminUnlocked: Boolean = false,
    repo: FirestoreRepository,
    onRequireSignIn: () -> Unit = {},
    onLockAdmin: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = MaterialTheme.colorScheme.primary
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_console_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = accent)
                Spacer(Modifier.width(8.dp))
                Text(strings.adminConsole, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                if (isLocalAdminUnlocked) {
                    OutlinedButton(onClick = onLockAdmin, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (strings.isVi) "Khóa" else "Lock")
                    }
                }
            }
        }

        if (!isAdmin) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = BlunderRed.copy(alpha = 0.16f), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (strings.isVi) "Chỉ tài khoản Admin mới có quyền truy cập." else "Unlock via the hidden 7-tap About row using your Admin Username & Password.",
                        color = BlunderRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
            return@LazyColumn
        }

        if (!isCloudAdmin) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ChampGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ChampGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (strings.isVi) {
                                "Đã mở khóa Admin cục bộ: mọi pack và vật phẩm đều mở trên máy này. Để chỉnh Elo người chơi, hãy đăng nhập tài khoản Admin (Larp)."
                            } else {
                                "Admin unlocked locally: every pack and item is open on this device. To edit player Elo, sign in with your Admin account (Larp)."
                            },
                            color = ChampGold,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        OutlinedButton(
                            onClick = onRequireSignIn,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (strings.isVi) "Đăng nhập tài khoản (User:Pass)" else "Sign In (User:Pass)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            AdminEloSection(repo, strings.isVi, enabled = isCloudAdmin, onShowMessage = onShowMessage)
        }
    }
}
