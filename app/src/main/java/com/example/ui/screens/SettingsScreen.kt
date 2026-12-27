package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WorkspacePremium
import com.example.BuildConfig
import com.example.data.AccountAuthHelper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.BotCatalog
import com.example.data.AccentPalette
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.BoardTheme
import com.example.data.LarpStylePack
import com.example.data.PieceStyle
import com.example.data.UserProfile
import com.example.data.WallpaperTheme
import com.example.ui.ChessFeedback
import com.example.ui.LarpStrings
import com.example.ui.SfxType
import com.example.ui.components.AvatarImage
import com.example.ui.components.BotOrAvatarPickerSheet
import com.example.ui.components.CustomOrDefaultLogo
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SlateGray
import com.example.ui.theme.primaryColor

@Composable
fun SettingsScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    hasPremiumAccess: Boolean = false,
    isGlobalTrialActive: Boolean = false,
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetVibration: (Boolean) -> Unit,
    onSetBoardTheme: (BoardTheme) -> Unit,
    onSetPieceStyle: (PieceStyle) -> Unit,
    onSetMoveAnimations: (Boolean) -> Unit,
    onSetShowLegalMoves: (Boolean) -> Unit,
    onSetThinkTime: (Int) -> Unit,
    onSetWallpaper: (WallpaperTheme) -> Unit,
    onSetAccent: (AccentPalette) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSelectAvatarId: (String) -> Unit = {},
    onOpenStylePack: (LarpStylePack) -> Unit = {},
    onImportMoveSound: (Uri) -> Unit = {},
    onClearMoveSound: () -> Unit = {},
    onImportWinSound: (Uri) -> Unit = {},
    onClearWinSound: () -> Unit = {},
    onImportCustomIcon: (Uri) -> Unit = {},
    onClearCustomIcon: () -> Unit = {},
    onUnlockSecretAdmin: (String, String, (Boolean, String?) -> Unit) -> Unit = { _, _, _ -> },
    onLockLocalAdmin: () -> Unit = {},
    currentAuthEmail: String = "",
    isEmailVerified: Boolean = false,
    onLinkRecoveryEmail: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    onRefreshRecoveryEmail: ((Boolean, String) -> Unit) -> Unit = { _ -> },
    onSendResetEmail: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    feedback: ChessFeedback? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    val hasPro = hasPremiumAccess
    val hasPersonalPro = cloudProfile?.hasActivePremium() == true
    val displayName = cloudProfile?.username?.takeIf { it.isNotBlank() } ?: prefs.guestUsername
    val selectedAvatarRes = remember(prefs.selectedAvatarId) { BotCatalog.findAvatarRes(prefs.selectedAvatarId) }

    var showBoardPicker by remember { mutableStateOf(false) }
    var showPiecePicker by remember { mutableStateOf(false) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    var showThinkPicker by remember { mutableStateOf(false) }
    var showLangPicker by remember { mutableStateOf(false) }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var showAdminLoginDialog by remember { mutableStateOf(false) }
    var showRecoveryEmailDialog by remember { mutableStateOf(false) }
    var aboutTapCount by remember { mutableStateOf(0) }
    val displayEmail = remember(currentAuthEmail, cloudProfile?.email) {
        val candidate = currentAuthEmail.ifBlank { cloudProfile?.email ?: "" }
        if (AccountAuthHelper.isSyntheticEmail(candidate)) "" else candidate
    }
    val emailVerified = isEmailVerified || (cloudProfile?.emailVerified == true && displayEmail.isNotBlank())

    val moveAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportMoveSound(uri)
    }
    val winAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportWinSound(uri)
    }
    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportCustomIcon(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header matching dark Settings mockup
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart).testTag("settings_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "LarpChess",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = ".com",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = strings.settings,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Guest / Signed-In Card matching Settings mockup
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clickable { showAvatarPicker = true }
                            .testTag("settings_avatar_picker_button")
                    ) {
                        if (prefs.customIconPath.isNotBlank()) {
                            CustomOrDefaultLogo(
                                customIconPath = prefs.customIconPath,
                                fallbackRes = R.drawable.larp_board_badge,
                                contentDescription = if (strings.isVi) "Đổi ảnh đại diện" else "Edit avatar",
                                size = 64.dp,
                                circular = true,
                                borderColor = accent
                            )
                        } else if (selectedAvatarRes != null) {
                            AvatarImage(
                                resId = selectedAvatarRes,
                                contentDescription = if (strings.isVi) "Đổi ảnh đại diện" else "Edit avatar",
                                size = 64.dp,
                                borderColor = accent,
                                borderWidth = 2.dp
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.larp_board_badge),
                                contentDescription = if (strings.isVi) "Đổi ảnh đại diện" else "Edit avatar",
                                modifier = Modifier.size(64.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = accent,
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSignedIn) "@$displayName" else strings.guest,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isSignedIn) {
                                when {
                                    hasPersonalPro -> "PRO • ${cloudProfile?.premiumDaysRemaining() ?: 0} ${strings.daysLeft}"
                                    isGlobalTrialActive -> if (strings.isVi) "FREE TRIAL ĐANG MỞ" else "FREE TRIAL ACTIVE"
                                    displayEmail.isNotBlank() && emailVerified -> "$displayEmail ✓"
                                    displayEmail.isNotBlank() -> if (strings.isVi) "Chờ xác minh: $displayEmail" else "Verify: $displayEmail"
                                    else -> if (strings.isVi) "Thêm email khôi phục trong Cài đặt" else "Add recovery email below"
                                }
                            } else strings.guestSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { if (isSignedIn) onSignOut() else onSignIn() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSignedIn) MaterialTheme.colorScheme.surfaceVariant else accent,
                            contentColor = if (isSignedIn) MaterialTheme.colorScheme.onSurface else Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("settings_auth_button")
                    ) {
                        Text(if (isSignedIn) strings.signOut else strings.signIn, fontWeight = FontWeight.Bold)
                        if (!isSignedIn) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Account Section
        item {
            SectionHeader(Icons.Rounded.Person, accent, strings.accountSection)
            Spacer(Modifier.height(6.dp))
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    iconTint = ChampGold,
                    title = strings.upgradePremium,
                    subtitle = if (hasPro) "${strings.proActive} • ${cloudProfile?.premiumDaysRemaining() ?: 0} ${strings.daysLeft}"
                    else strings.upgradePremiumSub,
                    trailing = {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF282647),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChampGold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pro", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    },
                    onClick = onOpenStore,
                    modifier = Modifier.testTag("settings_premium_row")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsNavRow(
                    icon = Icons.Rounded.Person,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    title = strings.profile,
                    subtitle = if (isSignedIn) {
                        if (strings.isVi) "@$displayName • 1 tên duy nhất (có thể đổi)"
                        else "@$displayName • 1 unique handle (changeable)"
                    } else strings.profileSub,
                    onClick = onOpenProfile,
                    modifier = Modifier.testTag("settings_profile_row")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsNavRow(
                    icon = Icons.Rounded.BarChart,
                    iconTint = ElectricBlue,
                    title = strings.historyStats,
                    subtitle = strings.historyStatsSub,
                    onClick = onOpenStats
                )
                if (isSignedIn) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavRow(
                        icon = if (emailVerified) Icons.Rounded.Verified else Icons.Rounded.MailOutline,
                        iconTint = if (emailVerified) NeonGreen else ChampGold,
                        title = if (strings.isVi) "Email khôi phục & Quên mật khẩu" else "Recovery Email & Password Reset",
                        subtitle = when {
                            displayEmail.isNotBlank() && emailVerified -> if (strings.isVi) "Đã xác minh: $displayEmail" else "Verified: $displayEmail"
                            displayEmail.isNotBlank() -> if (strings.isVi) "Chờ xác minh: $displayEmail" else "Pending verification: $displayEmail"
                            else -> if (strings.isVi) "Thêm email để khôi phục khi quên mật khẩu" else "Link a custom email for password recovery"
                        },
                        onClick = { showRecoveryEmailDialog = true },
                        modifier = Modifier.testTag("settings_recovery_email_row")
                    )
                }
                if (isAdmin) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavRow(
                        icon = Icons.Rounded.AdminPanelSettings,
                        iconTint = accent,
                        title = strings.adminConsole,
                        subtitle = strings.adminConsoleSub,
                        trailing = {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "ADMIN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        },
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("settings_admin_row")
                    )
                }
            }
        }

        // Larp Style Packs Section
        item {
            SectionHeader(Icons.Rounded.AutoAwesome, accent, if (strings.isVi) "Gói phong cách Larp" else "Larp Style Packs")
            Spacer(Modifier.height(6.dp))
            SettingsGroupCard {
                StylePackSettingsRow(
                    portraitRes = R.drawable.pack_magnus_carlsen,
                    title = "Magnus Carlsen Style",
                    subtitle = if (strings.isVi) "Quân chữ M vàng • Menu đen cẩm thạch" else "Gold M-crest pieces • Black marble home",
                    badgeColor = Color(0xFFE8B949),
                    isActive = prefs.activeStylePack == LarpStylePack.MAGNUS_CARLSEN,
                    isLocked = false,
                    isTrial = false,
                    activeLabel = if (strings.isVi) "ĐANG BẬT" else "ACTIVE",
                    onClick = { onOpenStylePack(LarpStylePack.MAGNUS_CARLSEN) },
                    modifier = Modifier.testTag("pack_row_magnus_carlsen")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StylePackSettingsRow(
                    portraitRes = R.drawable.pack_hikaru_nakamura,
                    title = "Hikaru Style",
                    subtitle = if (strings.isVi) "Quân chữ H tím • Menu khói tím" else "Purple H-crest pieces • Violet home",
                    badgeColor = Color(0xFFA855F7),
                    isActive = prefs.activeStylePack == LarpStylePack.HIKARU_NAKAMURA,
                    isLocked = false,
                    isTrial = false,
                    activeLabel = if (strings.isVi) "ĐANG BẬT" else "ACTIVE",
                    onClick = { onOpenStylePack(LarpStylePack.HIKARU_NAKAMURA) },
                    modifier = Modifier.testTag("pack_row_hikaru_nakamura")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StylePackSettingsRow(
                    portraitRes = R.drawable.pack_witty_alien,
                    title = "Witty Aliens Mode",
                    subtitle = if (strings.isVi) "Mọi nước đi !! • Nhạc ET khi thắng" else "Every move !! • ET win track",
                    badgeColor = Color(0xFF5CF23A),
                    isActive = prefs.activeStylePack == LarpStylePack.WITTY_ALIEN,
                    isLocked = false,
                    isTrial = false,
                    activeLabel = if (strings.isVi) "ĐANG BẬT" else "ACTIVE",
                    onClick = { onOpenStylePack(LarpStylePack.WITTY_ALIEN) },
                    modifier = Modifier.testTag("pack_row_witty_alien")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StylePackSettingsRow(
                    portraitRes = R.drawable.pack_bobby_fischer,
                    title = "Bobby Fischer Mode",
                    subtitle = if (strings.isVi) "Mọi nước đi ?? • Menu cổ điển vàng" else "Every move ?? • Vintage gold home",
                    badgeColor = Color(0xFFD9B464),
                    isActive = prefs.activeStylePack == LarpStylePack.BOBBY_FISCHER,
                    isLocked = false,
                    isTrial = false,
                    activeLabel = if (strings.isVi) "ĐANG BẬT" else "ACTIVE",
                    onClick = { onOpenStylePack(LarpStylePack.BOBBY_FISCHER) },
                    modifier = Modifier.testTag("pack_row_bobby_fischer")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StylePackSettingsRow(
                    portraitRes = R.drawable.pack_levy_rozman,
                    title = "Levy Rozman Mode",
                    subtitle = if (strings.isVi) "GothamChess • THE ROOK! • Menu xanh vàng" else "GothamChess • THE ROOK! • Blue/gold home",
                    badgeColor = Color(0xFFF4C430),
                    isActive = prefs.activeStylePack == LarpStylePack.LEVY_ROZMAN,
                    isLocked = false,
                    isTrial = false,
                    activeLabel = if (strings.isVi) "ĐANG BẬT" else "ACTIVE",
                    onClick = { onOpenStylePack(LarpStylePack.LEVY_ROZMAN) },
                    modifier = Modifier.testTag("pack_row_levy_rozman")
                )
            }
        }

        // Custom Media Upload Section (Zero storage permissions)
        item {
            SectionHeader(Icons.Rounded.UploadFile, accent, if (strings.isVi) "Âm thanh & Biểu tượng tùy chỉnh" else "Custom Sounds & Icon")
            Spacer(Modifier.height(6.dp))
            SettingsGroupCard {
                CustomMediaRow(
                    icon = Icons.Rounded.MusicNote,
                    title = if (strings.isVi) "Âm thanh nước đi (MP3)" else "Custom Move Sound (MP3)",
                    subtitle = when {
                        !hasPro -> if (strings.isVi) "Cần Premium để tải MP3 riêng" else "Requires Premium to upload MP3"
                        prefs.customMoveSoundPath.isNotBlank() -> if (strings.isVi) "Đã tải lên MP3 riêng" else "Custom MP3 active"
                        else -> if (strings.isVi) "Mặc định / Gói phong cách" else "Default / Pack sound"
                    },
                    hasCustom = hasPro && prefs.customMoveSoundPath.isNotBlank(),
                    isLocked = !hasPro,
                    isTrialActive = !hasPersonalPro && isGlobalTrialActive,
                    onPick = {
                        if (hasPro) moveAudioPicker.launch(arrayOf("audio/mpeg", "audio/*"))
                        else onOpenStore()
                    },
                    onPreview = { feedback?.previewCustomFile(prefs.customMoveSoundPath) },
                    onClear = onClearMoveSound,
                    modifier = Modifier.testTag("upload_move_mp3_row")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CustomMediaRow(
                    icon = Icons.Rounded.EmojiEvents,
                    title = if (strings.isVi) "Nhạc chiến thắng (MP3)" else "Custom Win Sound (MP3)",
                    subtitle = when {
                        !hasPro -> if (strings.isVi) "Cần Premium để tải MP3 riêng" else "Requires Premium to upload MP3"
                        prefs.customWinSoundPath.isNotBlank() -> if (strings.isVi) "Đã tải lên MP3 riêng" else "Custom MP3 active"
                        else -> if (strings.isVi) "Mặc định / Nhạc ET" else "Default / Pack song"
                    },
                    hasCustom = hasPro && prefs.customWinSoundPath.isNotBlank(),
                    isLocked = !hasPro,
                    isTrialActive = !hasPersonalPro && isGlobalTrialActive,
                    onPick = {
                        if (hasPro) winAudioPicker.launch(arrayOf("audio/mpeg", "audio/*"))
                        else onOpenStore()
                    },
                    onPreview = { feedback?.previewCustomFile(prefs.customWinSoundPath) },
                    onClear = onClearWinSound,
                    modifier = Modifier.testTag("upload_win_mp3_row")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CustomMediaRow(
                    icon = Icons.Rounded.Image,
                    title = if (strings.isVi) "Biểu tượng trong ứng dụng" else "Custom App Icon & Avatar",
                    subtitle = if (prefs.customIconPath.isNotBlank()) (if (strings.isVi) "Đang dùng ảnh của bạn" else "Using your uploaded image") else (if (strings.isVi) "Biểu tượng LarpChess mặc định" else "Default LarpChess badge"),
                    hasCustom = prefs.customIconPath.isNotBlank(),
                    onPick = { iconPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onPreview = null,
                    onClear = onClearCustomIcon,
                    modifier = Modifier.testTag("upload_custom_icon_row")
                )
            }
        }

        // General Section
        item {
            SectionHeader(Icons.Rounded.Settings, accent, strings.generalSection)
            Spacer(Modifier.height(6.dp))
            SettingsGroupCard {
                SettingsValueRow(
                    icon = Icons.Rounded.Language,
                    title = strings.language,
                    value = prefs.language.displayLabel,
                    onClick = { showLangPicker = true },
                    modifier = Modifier.testTag("settings_language_row")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsValueRow(
                    icon = Icons.Rounded.Brightness4,
                    title = strings.themeMode,
                    value = if (prefs.darkMode) strings.dark else strings.light,
                    onClick = { onSetDarkMode(!prefs.darkMode) },
                    modifier = Modifier.testTag("settings_theme_row")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = strings.sound,
                    checked = prefs.soundEnabled,
                    onCheckedChange = onSetSound
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    icon = Icons.Rounded.Vibration,
                    title = strings.vibration,
                    checked = prefs.vibrationEnabled,
                    onCheckedChange = onSetVibration
                )
            }
        }

        // Chess Settings Section
        item {
            SectionHeader(Icons.Rounded.EmojiEvents, accent, strings.chessSettingsSection)
            Spacer(Modifier.height(6.dp))
            SettingsGroupCard {
                SettingsValueRow(
                    icon = Icons.Rounded.GridOn,
                    title = strings.boardTheme,
                    value = if (strings.isVi) prefs.boardTheme.labelVi else prefs.boardTheme.labelEn,
                    onClick = { showBoardPicker = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsValueRow(
                    icon = Icons.Rounded.EmojiEvents,
                    title = strings.pieceSet,
                    value = if (strings.isVi) prefs.pieceStyle.labelVi else prefs.pieceStyle.labelEn,
                    onClick = { showPiecePicker = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    icon = Icons.Rounded.OpenWith,
                    title = strings.moveAnimations,
                    checked = prefs.moveAnimations,
                    onCheckedChange = onSetMoveAnimations
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsToggleRow(
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = accent,
                    title = strings.showLegalMoves,
                    checked = prefs.showLegalMoves,
                    onCheckedChange = onSetShowLegalMoves
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsValueRow(
                    icon = Icons.Rounded.Schedule,
                    title = strings.thinkTime,
                    value = "${prefs.thinkTimeSeconds} ${strings.secondsShort}",
                    onClick = { showThinkPicker = true }
                )
            }
        }

        // Appearance Section
        item {
            SectionHeader(Icons.Rounded.Palette, accent, strings.appearanceSection)
            Spacer(Modifier.height(6.dp))
            SettingsGroupCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Wallpaper,
                    iconTint = ElectricBlue,
                    title = strings.wallpaper,
                    subtitle = if (strings.isVi) prefs.wallpaperTheme.labelVi else prefs.wallpaperTheme.labelEn,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (prefs.wallpaperTheme) {
                                        WallpaperTheme.OBSIDIAN -> Brush.linearGradient(listOf(Color(0xFF0E110F), Color(0xFF1F2722)))
                                        WallpaperTheme.EMERALD_MESH -> Brush.linearGradient(listOf(Color(0xFF0E1E12), NeonGreen))
                                        WallpaperTheme.SKY_GLOW -> Brush.linearGradient(listOf(Color(0xFF4F8CC9), Color(0xFFB7D9F7)))
                                        WallpaperTheme.CYBER_GRID -> Brush.linearGradient(listOf(Color(0xFF1D1135), RoyalPurple))
                                    }
                                )
                        )
                    },
                    onClick = { showWallpaperPicker = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = strings.accentColor,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentPalette.entries.forEach { pal ->
                            val selected = prefs.accentPalette == pal
                            val color = pal.primaryColor()
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onSetAccent(pal) }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Info Card
        item {
            SettingsGroupCard {
                SettingsToggleRow(
                    icon = Icons.Rounded.Notifications,
                    iconTint = accent,
                    title = strings.notifications,
                    subtitle = strings.notificationsSub,
                    checked = prefs.notificationsEnabled,
                    onCheckedChange = onSetNotifications
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsNavRow(
                    icon = Icons.Rounded.PrivacyTip,
                    iconTint = accent,
                    title = strings.privacy,
                    subtitle = strings.privacySub,
                    onClick = {}
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    iconTint = ElectricBlue,
                    title = strings.about,
                    subtitle = "v${BuildConfig.VERSION_NAME} • LarpChess.com",
                    onClick = {
                        aboutTapCount += 1
                        if (aboutTapCount >= 7) {
                            aboutTapCount = 0
                            showAdminLoginDialog = true
                        }
                    },
                    modifier = Modifier.testTag("settings_about_row")
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showAvatarPicker) {
        BotOrAvatarPickerSheet(
            title = if (strings.isVi) "Chọn ảnh đại diện" else "Choose Profile Avatar",
            isVi = strings.isVi,
            isAvatarMode = true,
            selectedId = prefs.selectedAvatarId,
            onSelect = { bot ->
                onSelectAvatarId(bot.id)
                feedback?.playEffect(SfxType.NOTIFICATION, prefs.soundEnabled, prefs.vibrationEnabled)
            },
            onResetDefaultAvatar = {
                onSelectAvatarId("")
                feedback?.playEffect(SfxType.CLICK, prefs.soundEnabled)
            },
            onDismiss = { showAvatarPicker = false }
        )
    }

    if (showLangPicker) {
        AlertDialog(
            onDismissRequest = { showLangPicker = false },
            title = { Text(strings.language) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (prefs.language == lang) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clickable {
                                onSetLanguage(lang)
                                showLangPicker = false
                            }
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(lang.displayLabel, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                if (prefs.language == lang) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLangPicker = false }) { Text("Close") } }
        )
    }

    if (showBoardPicker) {
        AlertDialog(
            onDismissRequest = { showBoardPicker = false },
            title = { Text(strings.boardTheme) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoardTheme.entries.forEach { theme ->
                        val locked = theme.proOnly && !hasPro && !isAdmin
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (prefs.boardTheme == theme) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clickable {
                                onSetBoardTheme(theme)
                                showBoardPicker = false
                            }
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (strings.isVi) theme.labelVi else theme.labelEn, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                if (locked) Icon(Icons.Rounded.Lock, contentDescription = "Pro", tint = ChampGold, modifier = Modifier.size(18.dp))
                                else if (prefs.boardTheme == theme) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBoardPicker = false }) { Text("Close") } }
        )
    }

    if (showPiecePicker) {
        AlertDialog(
            onDismissRequest = { showPiecePicker = false },
            title = { Text(strings.pieceSet) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PieceStyle.entries.forEach { style ->
                        val locked = style.proOnly && !hasPro && !isAdmin
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (prefs.pieceStyle == style) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clickable {
                                onSetPieceStyle(style)
                                showPiecePicker = false
                            }
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (strings.isVi) style.labelVi else style.labelEn, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                if (locked) Icon(Icons.Rounded.Lock, contentDescription = "Pro", tint = ChampGold, modifier = Modifier.size(18.dp))
                                else if (prefs.pieceStyle == style) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPiecePicker = false }) { Text("Close") } }
        )
    }

    if (showWallpaperPicker) {
        AlertDialog(
            onDismissRequest = { showWallpaperPicker = false },
            title = { Text(strings.wallpaper) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WallpaperTheme.entries.forEach { wp ->
                        val locked = wp.proOnly && !hasPro && !isAdmin
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (prefs.wallpaperTheme == wp) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().clickable {
                                onSetWallpaper(wp)
                                showWallpaperPicker = false
                            }
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (strings.isVi) wp.labelVi else wp.labelEn, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                if (locked) Icon(Icons.Rounded.Lock, contentDescription = "Pro", tint = ChampGold, modifier = Modifier.size(18.dp))
                                else if (prefs.wallpaperTheme == wp) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showWallpaperPicker = false }) { Text("Close") } }
        )
    }

    if (showThinkPicker) {
        AlertDialog(
            onDismissRequest = { showThinkPicker = false },
            title = { Text(strings.thinkTime) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 30, 60).forEach { sec ->
                        val active = prefs.thinkTimeSeconds == sec
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) accent else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f).clickable {
                                onSetThinkTime(sec)
                                showThinkPicker = false
                            }
                        ) {
                            Box(Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text("${sec}s", fontWeight = FontWeight.Bold, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThinkPicker = false }) { Text("Close") } }
        )
    }
    if (showAdminLoginDialog) {
        SecretAdminLoginDialog(
            isVi = strings.isVi,
            onUnlock = { user, pass, onErr ->
                onUnlockSecretAdmin(user, pass) { ok, err ->
                    if (ok) {
                        showAdminLoginDialog = false
                        onOpenAdmin()
                    } else onErr(err ?: "Error")
                }
            },
            onDismiss = { showAdminLoginDialog = false }
        )
    }

    if (showRecoveryEmailDialog) {
        RecoveryEmailDialog(
            isVi = strings.isVi,
            currentEmail = displayEmail,
            isVerified = emailVerified,
            onSendVerification = onLinkRecoveryEmail,
            onRefreshStatus = onRefreshRecoveryEmail,
            onSendPasswordReset = onSendResetEmail,
            onDismiss = { showRecoveryEmailDialog = false }
        )
    }
}

@Composable
private fun StylePackSettingsRow(
    portraitRes: Int,
    title: String,
    subtitle: String,
    badgeColor: Color,
    isActive: Boolean,
    isLocked: Boolean,
    isTrial: Boolean,
    activeLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(portraitRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, badgeColor, RoundedCornerShape(12.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        when {
            isActive -> {
                Surface(shape = RoundedCornerShape(8.dp), color = badgeColor.copy(alpha = 0.22f)) {
                    Text(
                        activeLabel,
                        color = badgeColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
            }
            isLocked -> {
                Surface(shape = RoundedCornerShape(8.dp), color = ChampGold.copy(alpha = 0.2f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Pro", tint = ChampGold, modifier = Modifier.size(11.dp))
                        Text("PRO", color = ChampGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Spacer(Modifier.width(4.dp))
            }
            isTrial -> {
                Surface(shape = RoundedCornerShape(8.dp), color = RoyalPurple.copy(alpha = 0.24f)) {
                    Text(
                        "TRIAL",
                        color = RoyalPurple,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
            }
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CustomMediaRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    hasCustom: Boolean,
    isLocked: Boolean = false,
    isTrialActive: Boolean = false,
    onPick: () -> Unit,
    onPreview: (() -> Unit)?,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = when {
                isLocked -> ChampGold
                hasCustom -> accent
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (isLocked) {
                    Surface(shape = RoundedCornerShape(6.dp), color = ChampGold.copy(alpha = 0.2f)) {
                        Text(
                            text = "PRO",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ChampGold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                } else if (isTrialActive) {
                    Surface(shape = RoundedCornerShape(6.dp), color = ChampGold.copy(alpha = 0.2f)) {
                        Text(
                            text = "TRIAL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ChampGold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    isLocked -> ChampGold.copy(alpha = 0.85f)
                    hasCustom -> accent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1
            )
        }
        if (isLocked) {
            Icon(Icons.Rounded.Lock, contentDescription = "Premium required", tint = ChampGold, modifier = Modifier.size(20.dp))
        } else {
            if (hasCustom && onPreview != null) {
                IconButton(onClick = onPreview) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Preview", tint = accent)
                }
            }
            if (hasCustom) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Rounded.Close, contentDescription = "Reset", tint = BlunderRed)
                }
            } else {
                Icon(Icons.Rounded.UploadFile, contentDescription = "Upload", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SecretAdminLoginDialog(
    isVi: Boolean,
    onUnlock: (String, String, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Key, contentDescription = null, tint = ChampGold) },
        title = {
            Text(if (isVi) "Truy cập quản trị" else "Admin Access")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isVi) {
                        "Nhập tài khoản quản trị được cấu hình trong mục Secrets."
                    } else {
                        "Enter your private Admin credentials configured in AI Studio Secrets."
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; errorMsg = null },
                    label = { Text(if (isVi) "Tên đăng nhập" else "Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_login_username")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text(if (isVi) "Mật khẩu" else "Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_login_password")
                )
                errorMsg?.let { Text(it, color = BlunderRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
            }
        },
        confirmButton = {
            Button(
                onClick = { onUnlock(username, password) { err -> errorMsg = err } },
                colors = ButtonDefaults.buttonColors(containerColor = ChampGold, contentColor = Color(0xFF1A1405)),
                modifier = Modifier.testTag("admin_login_submit")
            ) {
                Text(if (isVi) "Mở khóa" else "Unlock", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isVi) "Hủy" else "Cancel") }
        }
    )
}

@Composable
private fun RecoveryEmailDialog(
    isVi: Boolean,
    currentEmail: String,
    isVerified: Boolean,
    onSendVerification: (String, (Boolean, String) -> Unit) -> Unit,
    onRefreshStatus: ((Boolean, String) -> Unit) -> Unit,
    onSendPasswordReset: (String, (Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var emailInput by remember(currentEmail) { mutableStateOf(currentEmail) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isVerified) Icons.Rounded.Verified else Icons.Rounded.MailOutline,
                contentDescription = null,
                tint = if (isVerified) NeonGreen else ChampGold
            )
        },
        title = {
            Text(if (isVi) "Email khôi phục mật khẩu" else "Recovery Email")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isVi) {
                        "Thêm email riêng và nhấn xác minh. Sau khi xác minh, bạn có thể dùng email này để đăng nhập hoặc đặt lại mật khẩu khi quên."
                    } else {
                        "Add a custom email and verify the link sent to your inbox. Once verified, you can use it for Forgot Password resets and sign-in."
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it.trim().take(120); status = null },
                    label = { Text(if (isVi) "Email khôi phục" else "Custom email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("recovery_email_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            busy = true
                            onRefreshStatus { ok, msg ->
                                busy = false
                                status = ok to msg
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.weight(1f).testTag("recovery_email_refresh")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isVi) "Kiểm tra" else "Refresh", fontSize = 12.sp)
                    }
                    if (isVerified && currentEmail.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                busy = true
                                onSendPasswordReset(currentEmail) { ok, msg ->
                                    busy = false
                                    status = ok to msg
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).testTag("recovery_send_reset")
                        ) {
                            Text(if (isVi) "Đặt lại MK" else "Reset Pass", fontSize = 12.sp)
                        }
                    }
                }
                status?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) NeonGreen else BlunderRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    busy = true
                    onSendVerification(emailInput) { ok, msg ->
                        busy = false
                        status = ok to msg
                    }
                },
                enabled = !busy && emailInput.contains("@"),
                modifier = Modifier.testTag("recovery_email_send")
            ) {
                Text(if (isVi) "Gửi xác minh" else "Send Verification", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isVi) "Đóng" else "Close") }
        }
    )
}

@Composable
private fun SectionHeader(icon: ImageVector, tint: Color, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            trailing()
            Spacer(Modifier.width(4.dp))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsValueRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    subtitle: String? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}
