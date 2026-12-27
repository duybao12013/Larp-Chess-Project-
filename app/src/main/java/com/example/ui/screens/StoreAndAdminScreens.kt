package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppPreferences
import com.example.data.BoardTheme
import com.example.data.FirestoreRepository
import com.example.data.GlobalTrialConfig
import com.example.data.PieceStyle
import com.example.data.PremiumCode
import com.example.data.UserProfile
import com.example.ui.LarpStrings
import com.example.ui.components.GlobalTrialBanner
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.BrilliantTeal
import com.example.ui.theme.ChampGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.colors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StoreScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    globalTrial: GlobalTrialConfig? = null,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    repo: FirestoreRepository,
    onSelectBoard: (BoardTheme) -> Unit,
    onSelectPiece: (PieceStyle) -> Unit,
    onRequireSignIn: () -> Unit,
    onOpenAdmin: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = MaterialTheme.colorScheme.primary
    val scope = rememberCoroutineScope()
    val hasPersonalPro = cloudProfile?.hasActivePremium() == true
    val trialActive = globalTrial?.isActive() == true
    val hasPro = hasPersonalPro || trialActive
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    var codeInput by remember { mutableStateOf("") }
    var redeeming by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("store_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                Text(strings.store, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                if (isAdmin) {
                    OutlinedButton(onClick = onOpenAdmin, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Admin")
                    }
                }
            }
        }

        if (globalTrial != null && globalTrial.isActive()) {
            item {
                GlobalTrialBanner(
                    trial = globalTrial,
                    isVi = strings.isVi,
                    onClick = {}
                )
            }
        }

        // Larp Premium Code-Only Hero Banner (ZERO real-money billing)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF281F0B), Color(0xFF4A3A12))))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampGold, modifier = Modifier.size(28.dp))
                        Text("Larp Premium", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Surface(shape = RoundedCornerShape(8.dp), color = ChampGold.copy(alpha = 0.25f)) {
                            Text(strings.codeOnlyBadge, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = ChampGold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                        }
                    }
                    Text(strings.redeemCodeSub, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
                    Text(strings.adminOnlyNote, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ChampGold)
                    if (hasPro && cloudProfile != null) {
                        Surface(shape = RoundedCornerShape(10.dp), color = BrilliantTeal.copy(alpha = 0.22f)) {
                            Text(
                                text = "✓ ${strings.proActive}: ${cloudProfile.premiumDaysRemaining()} ${strings.daysLeft} (${dateFmt.format(Date(cloudProfile.premiumUntilMillis))})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrilliantTeal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Redeem Admin Code Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ChampGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = ChampGold)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.redeemCodeTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (!isSignedIn) {
                        Text(strings.signInRequired, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Button(
                            onClick = onRequireSignIn,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(strings.signIn, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' }.take(32) },
                            label = { Text(strings.enterPremiumCode) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            modifier = Modifier.fillMaxWidth().testTag("redeem_code_input")
                        )
                        Button(
                            onClick = {
                                redeeming = true
                                statusMessage = null
                                scope.launch {
                                    val res = repo.redeemPremiumCode(codeInput)
                                    redeeming = false
                                    res.onSuccess { (days, untilMs) ->
                                        val msg = if (strings.isVi) {
                                            "Đã kích hoạt Premium +$days ngày (đến ${dateFmt.format(Date(untilMs))})!"
                                        } else {
                                            "Premium activated for +$days days (until ${dateFmt.format(Date(untilMs))})!"
                                        }
                                        statusMessage = true to msg
                                        codeInput = ""
                                        onShowMessage(msg)
                                    }.onFailure { err ->
                                        val reason = when (err.message) {
                                            "CODE_NOT_FOUND" -> if (strings.isVi) "Mã không tồn tại." else "Code not found."
                                            "CODE_REVOKED" -> if (strings.isVi) "Mã đã bị Admin thu hồi." else "This code was revoked by Admin."
                                            "CODE_EXHAUSTED" -> if (strings.isVi) "Mã đã hết lượt sử dụng." else "This code has reached max uses."
                                            "ALREADY_REDEEMED" -> if (strings.isVi) "Bạn đã nhập mã này rồi." else "You already redeemed this code."
                                            "INVALID_CODE" -> if (strings.isVi) "Định dạng mã không hợp lệ." else "Invalid code format."
                                            else -> err.localizedMessage ?: "Redemption failed"
                                        }
                                        statusMessage = false to reason
                                    }
                                }
                            },
                            enabled = codeInput.length >= 6 && !redeeming,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ChampGold, contentColor = Color(0xFF1A1405)),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("redeem_code_button")
                        ) {
                            if (redeeming) CircularProgressIndicator(Modifier.size(18.dp), color = Color(0xFF1A1405), strokeWidth = 2.dp)
                            else Text(strings.redeemButton, fontWeight = FontWeight.ExtraBold)
                        }
                        statusMessage?.let { (ok, msg) ->
                            Text(
                                text = msg,
                                color = if (ok) BrilliantTeal else BlunderRed,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Board Cosmetics Showcase (NO money prices!)
        item {
            Text(strings.boardTheme, style = MaterialTheme.typography.titleLarge)
        }
        items(BoardTheme.entries) { theme ->
            val palette = theme.colors()
            val unlocked = !theme.proOnly || hasPro || isAdmin
            val active = prefs.boardTheme == theme
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable { onSelectBoard(theme) }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))) {
                        Column(Modifier.weight(1f).fillMaxSize()) {
                            Box(Modifier.weight(1f).fillMaxWidth().background(palette.light))
                            Box(Modifier.weight(1f).fillMaxWidth().background(palette.dark))
                        }
                        Column(Modifier.weight(1f).fillMaxSize()) {
                            Box(Modifier.weight(1f).fillMaxWidth().background(palette.dark))
                            Box(Modifier.weight(1f).fillMaxWidth().background(palette.light))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (strings.isVi) theme.labelVi else theme.labelEn, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (theme.proOnly) { if (unlocked) strings.proUnlocked else strings.codeOnlyBadge } else if (strings.isVi) "Miễn phí" else "Free",
                            fontSize = 12.sp,
                            color = if (theme.proOnly && !unlocked) ChampGold else accent
                        )
                    }
                    if (!unlocked) Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = ChampGold)
                    else if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = accent)
                }
            }
        }

        item {
            Text(strings.pieceSet, style = MaterialTheme.typography.titleLarge)
        }
        items(PieceStyle.entries) { style ->
            val unlocked = !style.proOnly || hasPro || isAdmin
            val active = prefs.pieceStyle == style
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().clickable { onSelectPiece(style) }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("♞", fontSize = 28.sp, color = accent)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (strings.isVi) style.labelVi else style.labelEn, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (style.proOnly) { if (unlocked) strings.proUnlocked else strings.codeOnlyBadge } else if (strings.isVi) "Miễn phí" else "Free",
                            fontSize = 12.sp,
                            color = if (style.proOnly && !unlocked) ChampGold else accent
                        )
                    }
                    if (!unlocked) Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = ChampGold)
                    else if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = accent)
                }
            }
        }
    }
}

@Composable
fun AdminConsoleScreen(
    strings: LarpStrings,
    isAdmin: Boolean,
    isCloudAdmin: Boolean = isAdmin,
    isLocalAdminUnlocked: Boolean = false,
    globalTrial: GlobalTrialConfig? = null,
    codes: List<PremiumCode>,
    repo: FirestoreRepository,
    onRequireSignIn: () -> Unit = {},
    onLockAdmin: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val accent = MaterialTheme.colorScheme.primary
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var customKey by remember { mutableStateOf("") }
    var daysInput by remember { mutableStateOf("30") }
    var maxUsesInput by remember { mutableStateOf("1") }
    var noteInput by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }

    var trialAmountInput by remember { mutableStateOf("7") }
    var trialUnit by remember { mutableStateOf("d") } // "m" = minutes, "h" = hours, "d" = days, "inf" = until turned off
    var trialLabelInput by remember { mutableStateOf("") }
    var updatingTrial by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val dateTimeFmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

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
                                "Đã mở khóa Admin cục bộ! Mọi gói Style Pack, Âm thanh tùy chỉnh & giao diện Pro đã mở ngay lập tức. Để tạo mã và bật Free Trial toàn server, hãy đăng nhập tài khoản Admin (Larp)."
                            } else {
                                "Admin unlocked locally! All Style Packs, Custom Sounds & Pro themes are active immediately. For server-wide Free Trials & live codes, sign in with your dedicated Admin account (Larp)."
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

        // Global Free Trial Premium Tool (Admin opens Premium for any time or until turned off)
        item {
            val isTrialActive = globalTrial?.isActive() == true
            val applyStartTrial: () -> Unit = {
                val isInf = trialUnit == "inf"
                val amount = trialAmountInput.toLongOrNull()?.coerceAtLeast(1L) ?: 1L
                val minutes = when (trialUnit) {
                    "m" -> amount.coerceAtMost(3650L * 1440L)
                    "h" -> (amount * 60L).coerceAtMost(3650L * 1440L)
                    "d" -> (amount * 1440L).coerceAtMost(3650L * 1440L)
                    else -> 0L
                }
                updatingTrial = true
                scope.launch {
                    val res = repo.setGlobalTrialMinutes(minutes, trialLabelInput, indefinite = isInf)
                    updatingTrial = false
                    res.onSuccess { cfg ->
                        onShowMessage(
                            if (strings.isVi) "Đã mở Premium miễn phí: ${cfg.remainingLabel(true)}"
                            else "Free Premium enabled: ${cfg.remainingLabel(false)}"
                        )
                    }.onFailure {
                        onShowMessage(it.localizedMessage ?: "Failed to start trial (Cloud Admin UID required)")
                    }
                }
            }
            val applyStopTrial: () -> Unit = {
                updatingTrial = true
                scope.launch {
                    val res = repo.stopGlobalTrial()
                    updatingTrial = false
                    res.onSuccess {
                        onShowMessage(if (strings.isVi) "Đã tắt Premium miễn phí ngay lập tức." else "Free Premium turned off immediately.")
                    }.onFailure {
                        onShowMessage(it.localizedMessage ?: "Failed to stop trial")
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isTrialActive) BrilliantTeal else ChampGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("admin_trial_card")
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = if (isTrialActive) BrilliantTeal else ChampGold)
                        Text(
                            text = if (strings.isVi) "Mở Free Trial Premium toàn app" else "Global Free Trial Premium",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isTrialActive) BrilliantTeal else ChampGold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = isTrialActive,
                            onCheckedChange = { wantOn ->
                                if (wantOn) applyStartTrial() else applyStopTrial()
                            },
                            enabled = !updatingTrial && isCloudAdmin,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF041C19),
                                checkedTrackColor = BrilliantTeal
                            ),
                            modifier = Modifier.testTag("admin_trial_master_switch")
                        )
                    }
                    if (isTrialActive && globalTrial != null) {
                        val untilText = if (globalTrial.isIndefinite()) {
                            if (strings.isVi) "Cho đến khi bạn tắt" else "Until you turn it off"
                        } else {
                            dateTimeFmt.format(Date(globalTrial.trialUntilMillis))
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = BrilliantTeal.copy(alpha = 0.16f)) {
                            Text(
                                text = if (strings.isVi) {
                                    "✓ Đang mở: ${globalTrial.remainingLabel(true)} ($untilText)"
                                } else {
                                    "✓ Active: ${globalTrial.remainingLabel(false)} ($untilText)"
                                },
                                color = BrilliantTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (strings.isVi) {
                                "Mở khóa Style Packs, Âm thanh tùy chỉnh & Pro cho mọi người dùng — tắt bất cứ lúc nào."
                            } else {
                                "Unlock Style Packs, Custom Sounds & Pro for everyone for any duration — turn off anytime."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Quick time presets
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            Triple("30m", "30", "m"),
                            Triple("1h", "1", "h"),
                            Triple("6h", "6", "h"),
                            Triple("1d", "1", "d"),
                            Triple("7d", "7", "d"),
                            Triple("∞", "0", "inf")
                        ).forEach { (label, amt, unit) ->
                            val selected = trialUnit == unit && (unit == "inf" || trialAmountInput == amt)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    trialUnit = unit
                                    if (unit != "inf") trialAmountInput = amt
                                },
                                label = { Text(label, fontSize = 11.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (trialUnit != "inf") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = trialAmountInput,
                                onValueChange = { trialAmountInput = it.filter(Char::isDigit).take(4) },
                                label = {
                                    Text(
                                        when (trialUnit) {
                                            "m" -> if (strings.isVi) "Phút" else "Minutes"
                                            "h" -> if (strings.isVi) "Giờ" else "Hours"
                                            else -> strings.durationDays
                                        }
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.45f).testTag("admin_trial_days_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(0.55f)) {
                                listOf("m" to "Min", "h" to "Hr", "d" to "Day").forEach { (u, lbl) ->
                                    FilterChip(
                                        selected = trialUnit == u,
                                        onClick = { trialUnit = u },
                                        label = { Text(lbl, fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = trialLabelInput,
                        onValueChange = { trialLabelInput = it.take(80) },
                        label = { Text(if (strings.isVi) "Tên sự kiện (tùy chọn)" else "Event label (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = applyStartTrial,
                            enabled = !updatingTrial && isCloudAdmin,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampGold, contentColor = Color(0xFF1A1405)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_start_trial_button")
                        ) {
                            Text(
                                text = when {
                                    isTrialActive -> if (strings.isVi) "Cập nhật thời gian" else "Update Time"
                                    else -> if (strings.isVi) "Mở Free Premium" else "Open Free Premium"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (isTrialActive) {
                            OutlinedButton(
                                onClick = applyStopTrial,
                                enabled = !updatingTrial && isCloudAdmin,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp).testTag("admin_stop_trial_button")
                            ) {
                                Text(if (strings.isVi) "Tắt ngay" else "Turn Off", color = BlunderRed, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Generator Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.generateCode, style = MaterialTheme.typography.titleLarge, color = accent)
                    Text(strings.adminOnlyNote, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = customKey,
                        onValueChange = { customKey = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' }.take(32) },
                        label = { Text(strings.customKeyOptional) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Quick day presets
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("7", "30", "90", "365").forEach { d ->
                            FilterChip(
                                selected = daysInput == d,
                                onClick = { daysInput = d },
                                label = { Text("${d}d") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = daysInput,
                            onValueChange = { daysInput = it.filter(Char::isDigit).take(4) },
                            label = { Text(strings.durationDays) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_days_input")
                        )
                        OutlinedTextField(
                            value = maxUsesInput,
                            onValueChange = { maxUsesInput = it.filter(Char::isDigit).take(4) },
                            label = { Text(strings.maxUses) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it.take(120) },
                        label = { Text(strings.noteOptional) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val days = daysInput.toIntOrNull()?.coerceIn(1, 3650) ?: 30
                            val uses = maxUsesInput.toIntOrNull()?.coerceIn(1, 1000) ?: 1
                            creating = true
                            scope.launch {
                                val res = repo.createPremiumCode(customKey, days, uses, noteInput)
                                creating = false
                                res.onSuccess { created ->
                                    clipboard.setText(AnnotatedString(created.code))
                                    customKey = ""
                                    noteInput = ""
                                    onShowMessage("${created.code} (${created.durationDays}d) ${strings.copied}!")
                                }.onFailure {
                                    onShowMessage(it.localizedMessage ?: "Failed to create code")
                                }
                            }
                        },
                        enabled = !creating,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_generate_button")
                    ) {
                        if (creating) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else {
                            Icon(Icons.Rounded.Key, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.generateCode, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(strings.activeCodes, style = MaterialTheme.typography.titleLarge)
        }

        if (codes.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Text(strings.noCodesYet, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            items(codes, key = { it.code }) { code ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (code.revoked) BlunderRed.copy(alpha = 0.5f) else accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = code.code,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = if (code.revoked) BlunderRed else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ChampGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${code.durationDays}d",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ChampGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${code.usedCount}/${code.maxUses} used" + if (code.note.isNotBlank()) " • ${code.note}" else "",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            if (code.revoked) {
                                Text("REVOKED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BlunderRed)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(code.code))
                                    onShowMessage(strings.copied)
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.copy)
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        repo.setCodeRevoked(code.code, !code.revoked)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    if (code.revoked) Icons.Rounded.Restore else Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = if (code.revoked) accent else BlunderRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (code.revoked) strings.restore else strings.revoke,
                                    color = if (code.revoked) accent else BlunderRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
