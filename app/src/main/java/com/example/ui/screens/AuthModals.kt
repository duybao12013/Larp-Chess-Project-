package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.authenticateWithUsername
import com.example.ui.LarpStrings
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthBottomSheet(
    strings: LarpStrings,
    onDismiss: () -> Unit,
    onAuthSuccess: (username: String?, isNewAccount: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var createAccount by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.larp_board_badge),
                contentDescription = "LarpChess",
                modifier = Modifier.size(84.dp),
                contentScale = ContentScale.Fit
            )
            Text(strings.authSheetTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                if (strings.isVi) {
                    "Đăng nhập bằng tên người dùng và mật khẩu để đồng bộ tiến trình, chơi trực tuyến và lưu xếp hạng."
                } else {
                    "Sign in with a username and password to sync progress, play online, and save ratings."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                label = { Text(if (strings.isVi) "Tên người dùng" else "Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("auth_username")
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (strings.isVi) "Mật khẩu" else "Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("auth_password")
            )

            errorMsg?.let {
                Text(it, color = BlunderRed, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }

            Button(
                onClick = {
                    isLoading = true
                    errorMsg = null
                    authenticateWithUsername(
                        context = context,
                        username = username,
                        password = password,
                        createAccount = createAccount,
                        scope = scope,
                        onSuccess = { isNewAccount ->
                            isLoading = false
                            onAuthSuccess(username.trim(), isNewAccount)
                        },
                        onError = { msg ->
                            isLoading = false
                            errorMsg = msg
                        }
                    )
                },
                enabled = !isLoading && username.length >= 3 && password.length >= 6,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("username_auth_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(
                        if (strings.isVi) {
                            if (createAccount) "Tạo tài khoản" else "Đăng nhập"
                        } else {
                            if (createAccount) "Create account" else "Sign in"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            TextButton(
                onClick = {
                    createAccount = !createAccount
                    errorMsg = null
                },
                enabled = !isLoading
            ) {
                Text(
                    if (strings.isVi) {
                        if (createAccount) "Đã có tài khoản? Đăng nhập" else "Chưa có tài khoản? Tạo tài khoản"
                    } else {
                        if (createAccount) "Already have an account? Sign in" else "New here? Create an account"
                    }
                )
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(strings.continueAsGuest, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun UsernameDialog(
    strings: LarpStrings,
    currentUsername: String,
    onSave: (String, onError: (String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(currentUsername) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.usernameTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.usernameHint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(20) },
                    singleLine = true,
                    prefix = { Text("@") },
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    modifier = Modifier.fillMaxWidth().testTag("username_input")
                )
                errorText?.let { Text(it, color = BlunderRed, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    saving = true
                    errorText = null
                    onSave(input) { err ->
                        saving = false
                        errorText = err
                    }
                },
                enabled = input.length >= 3 && !saving
            ) {
                if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                else Text(strings.saveUsername)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
