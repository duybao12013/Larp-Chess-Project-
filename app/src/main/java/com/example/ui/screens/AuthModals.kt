package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountAuthHelper
import com.example.ui.LarpStrings
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthBottomSheet(
    strings: LarpStrings,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val accent = MaterialTheme.colorScheme.primary
    var isCreateMode by remember { mutableStateOf(false) }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.larp_board_badge),
                contentDescription = "LarpChess",
                modifier = Modifier.size(68.dp),
                contentScale = ContentScale.Fit
            )
            Text(
                text = strings.authSheetTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = strings.authSheetDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Sign In / Create Account segmented toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    listOf(false to (if (strings.isVi) "Đăng nhập" else "Sign In"), true to (if (strings.isVi) "Tạo tài khoản" else "Create Account"))
                        .forEach { (createTab, label) ->
                            val active = isCreateMode == createTab
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) accent else Color.Transparent,
                                onClick = {
                                    isCreateMode = createTab
                                    errorMsg = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag(if (createTab) "auth_tab_signup" else "auth_tab_signin")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                }
            }

            OutlinedTextField(
                value = identifier,
                onValueChange = { raw ->
                    identifier = if (isCreateMode) AccountAuthHelper.sanitizeUsername(raw)
                    else raw.trim().take(120)
                    errorMsg = null
                },
                label = {
                    Text(
                        if (isCreateMode) {
                            if (strings.isVi) "Tên đăng nhập (3–20 ký tự)" else "Username (3–20 chars)"
                        } else {
                            if (strings.isVi) "Tên đăng nhập hoặc email đã xác minh" else "Username or verified email"
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (!isCreateMode && identifier.contains("@")) Icons.Rounded.MailOutline else Icons.Rounded.Person,
                        contentDescription = null
                    )
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (!isCreateMode) KeyboardType.Email else KeyboardType.Ascii
                ),
                modifier = Modifier.fillMaxWidth().testTag("auth_identifier_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it.take(72); errorMsg = null },
                label = { Text(if (strings.isVi) "Mật khẩu" else "Password") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password"
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
            )

            if (isCreateMode) {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it.take(72); errorMsg = null },
                    label = { Text(if (strings.isVi) "Nhập lại mật khẩu" else "Confirm Password") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("auth_confirm_password_input")
                )
            }

            errorMsg?.let {
                Text(
                    text = it,
                    color = BlunderRed,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    errorMsg = null
                    if (isCreateMode) {
                        if (!AccountAuthHelper.isValidUsername(identifier)) {
                            errorMsg = if (strings.isVi) "Tên đăng nhập cần 3–20 ký tự (chữ, số, _)." else "Username must be 3–20 letters, numbers, or _."
                            return@Button
                        }
                        if (password.length < 6) {
                            errorMsg = if (strings.isVi) "Mật khẩu tối thiểu 6 ký tự." else "Password must be at least 6 characters."
                            return@Button
                        }
                        if (password != confirmPassword) {
                            errorMsg = if (strings.isVi) "Mật khẩu nhập lại không khớp." else "Passwords do not match."
                            return@Button
                        }
                    } else if (identifier.isBlank() || password.isBlank()) {
                        errorMsg = if (strings.isVi) "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu." else "Enter your username/email and password."
                        return@Button
                    }

                    isLoading = true
                    scope.launch {
                        val res = if (isCreateMode) {
                            AccountAuthHelper.signUpWithUsernamePassword(identifier, password)
                        } else {
                            AccountAuthHelper.signInWithIdentifierPassword(identifier, password)
                        }
                        isLoading = false
                        res.onSuccess {
                            onAuthSuccess()
                        }.onFailure { err ->
                            errorMsg = AccountAuthHelper.friendlyAuthError(err, strings.isVi)
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("auth_submit_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (isCreateMode) {
                            if (strings.isVi) "Tạo tài khoản" else "Create Account"
                        } else {
                            if (strings.isVi) "Đăng nhập" else "Sign In"
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (!isCreateMode) {
                TextButton(
                    onClick = { showForgotDialog = true },
                    modifier = Modifier.height(48.dp).testTag("auth_forgot_password_button")
                ) {
                    Text(
                        text = if (strings.isVi) "Quên mật khẩu? (qua email đã xác minh)" else "Forgot password?",
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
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

    if (showForgotDialog) {
        ForgotPasswordDialog(
            isVi = strings.isVi,
            initialEmail = if (identifier.contains("@")) identifier else "",
            onDismiss = { showForgotDialog = false }
        )
    }
}

@Composable
fun ForgotPasswordDialog(
    isVi: Boolean,
    initialEmail: String = "",
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf(initialEmail) }
    var sending by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.MailOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(if (isVi) "Đặt lại mật khẩu" else "Reset Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isVi) {
                        "Nhập email khôi phục đã xác minh trong Cài đặt. Firebase sẽ gửi liên kết đặt lại mật khẩu."
                    } else {
                        "Enter the verified recovery email linked in Settings. We will send a password reset link."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim().take(120); status = null },
                    label = { Text(if (isVi) "Email đã xác minh" else "Verified email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("forgot_password_email_input")
                )
                status?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) BrilliantTeal else BlunderRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!AccountAuthHelper.isValidEmail(email) || AccountAuthHelper.isSyntheticEmail(email)) {
                        status = false to (if (isVi) "Vui lòng nhập email hợp lệ." else "Please enter a valid email address.")
                        return@Button
                    }
                    sending = true
                    scope.launch {
                        val res = AccountAuthHelper.sendPasswordResetToEmail(email)
                        sending = false
                        res.onSuccess {
                            status = true to (if (isVi) "Nếu email đã được xác minh, liên kết đặt lại đã được gửi!" else "If that email is registered, a reset link has been sent!")
                        }.onFailure { err ->
                            status = false to AccountAuthHelper.friendlyAuthError(err, isVi)
                        }
                    }
                },
                enabled = !sending,
                modifier = Modifier.testTag("forgot_password_submit")
            ) {
                if (sending) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text(if (isVi) "Gửi liên kết" else "Send Reset Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isVi) "Đóng" else "Close") }
        }
    )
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
            TextButton(onClick = onDismiss) { Text(if (strings.isVi) "Hủy" else "Cancel") }
        }
    )
}
