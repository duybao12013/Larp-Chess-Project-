package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.AppPreferences
import com.example.data.LarpStylePack
import com.example.data.PieceStyle
import com.example.ui.ChessFeedback
import com.example.ui.LarpStrings
import com.example.ui.SfxType
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.components.CustomOrDefaultLogo
import com.example.ui.theme.ChampGold

private data class PackThemeSpec(
    val pack: LarpStylePack,
    val titleEn: String,
    val titleVi: String,
    val subtitleEn: String,
    val subtitleVi: String,
    val quote: String,
    val badgeRuleEn: String,
    val badgeRuleVi: String,
    val badgeText: String,
    val accent: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val secondaryGlow: Color,
    @param:DrawableRes val portraitRes: Int,
    val menuLabels: List<String>,
    val pieceTints: List<Color>,
    val boardSwatches: List<Pair<Color, Color>>,
    val bgGradients: List<List<Color>>
)

private fun specFor(pack: LarpStylePack): PackThemeSpec = when (pack) {
    LarpStylePack.WITTY_ALIEN -> PackThemeSpec(
        pack = pack,
        titleEn = "Witty Aliens Mode",
        titleVi = "Chế độ Witty Aliens",
        subtitleEn = "A whole new cosmic chess vibe!",
        subtitleVi = "Trải nghiệm cờ vua ngoài hành tinh!",
        quote = "“Brilliant cuz I said so!”",
        badgeRuleEn = "Every move shows !! • ET song on Win",
        badgeRuleVi = "Mọi nước đi đều là !! • Nhạc ET khi thắng",
        badgeText = "!!",
        accent = Color(0xFF5CF23A),
        bgTop = Color(0xFF101C18),
        bgBottom = Color(0xFF070C0A),
        cardBg = Color(0xFF121917),
        secondaryGlow = Color(0xFF7B3FE4),
        portraitRes = R.drawable.pack_witty_alien,
        menuLabels = listOf("Alien King", "Cosmic Orbit", "UFO Beam"),
        pieceTints = listOf(Color(0xFF5CF23A), Color(0xFFEAF6EA), Color(0xFFA855F7), Color(0xFFFACC15)),
        boardSwatches = listOf(
            Color(0xFF5CF23A) to Color(0xFF0E1D12),
            Color(0xFF38BDF8) to Color(0xFF0C1D36),
            Color(0xFF22C55E) to Color(0xFF091A12),
            Color(0xFF6366F1) to Color(0xFF0C1026)
        ),
        bgGradients = listOf(
            listOf(Color(0xFF231347), Color(0xFF2B6E24)),
            listOf(Color(0xFF2E0B5C), Color(0xFF110724)),
            listOf(Color(0xFF0F2D19), Color(0xFF1D6B2A)),
            listOf(Color(0xFF0A1428), Color(0xFF1C2545))
        )
    )
    LarpStylePack.BOBBY_FISCHER -> PackThemeSpec(
        pack = pack,
        titleEn = "Bobby Fischer Mode",
        titleVi = "Chế độ Bobby Fischer",
        subtitleEn = "Play chess like a blunt legend.",
        subtitleVi = "Phong cách huyền thoại thẳng thắn.",
        quote = "“Chess is life.” — Bobby Fischer",
        badgeRuleEn = "Every move shows ?? • “You should resign.”",
        badgeRuleVi = "Mọi nước đi hiện ?? • “Bạn nên đầu hàng.”",
        badgeText = "??",
        accent = Color(0xFFD9B464),
        bgTop = Color(0xFF1C1A15),
        bgBottom = Color(0xFF0A0908),
        cardBg = Color(0xFF151310),
        secondaryGlow = Color(0xFF6E5C38),
        portraitRes = R.drawable.pack_bobby_fischer,
        menuLabels = listOf("1972 Classic", "Ivory King", "Gold Autograph"),
        pieceTints = listOf(Color(0xFFF3EFE6), Color(0xFF2C2A27), Color(0xFFD4D4D4), Color(0xFFD9B464)),
        boardSwatches = listOf(
            Color(0xFFE7E2D6) to Color(0xFF23201B),
            Color(0xFF71717A) to Color(0xFF1C1C1E),
            Color(0xFFD6CBB3) to Color(0xFF423A2E),
            Color(0xFF6B7C93) to Color(0xFF1E2631)
        ),
        bgGradients = listOf(
            listOf(Color(0xFF272219), Color(0xFF0B0A08)),
            listOf(Color(0xFF332D22), Color(0xFF14110D)),
            listOf(Color(0xFF2D2532), Color(0xFF161313)),
            listOf(Color(0xFF262626), Color(0xFF0E0E0E))
        )
    )
    LarpStylePack.HIKARU_NAKAMURA -> PackThemeSpec(
        pack = pack,
        titleEn = "Hikaru Style",
        titleVi = "Chế độ Hikaru",
        subtitleEn = "Hikaru Nakamura • Larp Chess Style",
        subtitleVi = "Hikaru Nakamura • Phong cách Larp Chess",
        quote = "“I literally don't care!” — Hikaru Nakamura",
        badgeRuleEn = "Every move shows !! • Speed chess energy",
        badgeRuleVi = "Mọi nước đi hiện !! • Năng lượng cờ chớp",
        badgeText = "!!",
        accent = Color(0xFFA855F7),
        bgTop = Color(0xFF1A0A2E),
        bgBottom = Color(0xFF07030F),
        cardBg = Color(0xFF140B24),
        secondaryGlow = Color(0xFFC084FC),
        portraitRes = R.drawable.pack_hikaru_nakamura,
        menuLabels = listOf("Violet Smoke", "Midnight H", "Stream Neon"),
        pieceTints = listOf(Color(0xFFF7F5FC), Color(0xFF161024), Color(0xFFC084FC), Color(0xFFA78BFA)),
        boardSwatches = listOf(
            Color(0xFFA855F7) to Color(0xFF180D2B),
            Color(0xFF6D28D9) to Color(0xFF0F081A),
            Color(0xFF9333EA) to Color(0xFF1E1038),
            Color(0xFF52525B) to Color(0xFF121016)
        ),
        bgGradients = listOf(
            listOf(Color(0xFF4C1D95), Color(0xFF110722)),
            listOf(Color(0xFF1E1038), Color(0xFF090412)),
            listOf(Color(0xFF581C87), Color(0xFF0F081F)),
            listOf(Color(0xFF27272A), Color(0xFF09090B))
        )
    )
    LarpStylePack.MAGNUS_CARLSEN -> PackThemeSpec(
        pack = pack,
        titleEn = "Magnus Carlsen Style",
        titleVi = "Chế độ Magnus Carlsen",
        subtitleEn = "Magnus Carlsen • Larp Chess Style",
        subtitleVi = "Magnus Carlsen • Phong cách Larp Chess",
        quote = "“Play. Think. Win.” — Magnus Carlsen",
        badgeRuleEn = "Every move shows ! • Champion gold aesthetic",
        badgeRuleVi = "Mọi nước đi hiện ! • Phong cách vàng vô địch",
        badgeText = "!",
        accent = Color(0xFFE8B949),
        bgTop = Color(0xFF18140C),
        bgBottom = Color(0xFF060606),
        cardBg = Color(0xFF12100E),
        secondaryGlow = Color(0xFFF7D774),
        portraitRes = R.drawable.pack_magnus_carlsen,
        menuLabels = listOf("Obsidian Gold", "Marble Crown", "Champion Noir"),
        pieceTints = listOf(Color(0xFFFAF6EE), Color(0xFF121214), Color(0xFFF5D06A), Color(0xFFD9A640)),
        boardSwatches = listOf(
            Color(0xFFE6E1D6) to Color(0xFF1A1917),
            Color(0xFF57534E) to Color(0xFF141210),
            Color(0xFFF3EFE6) to Color(0xFF3E382E),
            Color(0xFF3F3F46) to Color(0xFF111113)
        ),
        bgGradients = listOf(
            listOf(Color(0xFF2C2312), Color(0xFF0A0908)),
            listOf(Color(0xFF1C1917), Color(0xFF050505)),
            Color(0xFF3A2E14).let { listOf(it, Color(0xFF110E08)) },
            listOf(Color(0xFF27272A), Color(0xFF08080A))
        )
    )
    LarpStylePack.LE_QUANG_LIEM -> PackThemeSpec(
        pack = pack,
        titleEn = "Lê Quang Liêm Pack",
        titleVi = "Gói Lê Quang Liêm",
        subtitleEn = "Show your support for Vietnam!",
        subtitleVi = "Tự hào cờ vua Việt Nam!",
        quote = "Fan-made • Vietnam spirit",
        badgeRuleEn = "Star board • Stickers • Victory flag",
        badgeRuleVi = "Bàn cờ sao • Sticker • Cờ chiến thắng",
        badgeText = "★",
        accent = Color(0xFFFF3B30),
        bgTop = Color(0xFF2A0507),
        bgBottom = Color(0xFF0A0203),
        cardBg = Color(0xFF1C0A0B),
        secondaryGlow = Color(0xFFF2C14E),
        portraitRes = R.drawable.lql_hero,
        menuLabels = emptyList(),
        pieceTints = emptyList(),
        boardSwatches = emptyList(),
        bgGradients = emptyList()
    )
    else -> PackThemeSpec(
        pack = LarpStylePack.LEVY_ROZMAN,
        titleEn = "Levy Rozman Mode",
        titleVi = "Chế độ Levy Rozman",
        subtitleEn = "GothamChess • Play. Learn. Improve.",
        subtitleVi = "GothamChess • Chơi. Học. Tiến bộ.",
        quote = "“Chess is cool!” — Levy Rozman",
        badgeRuleEn = "Every move shows “Tricky?” • THE ROOK! Move SFX",
        badgeRuleVi = "Mọi nước đi hiện “Tricky?” • Âm thanh THE ROOK!",
        badgeText = "Tricky?",
        accent = Color(0xFFF4C430),
        bgTop = Color(0xFF0A1B3D),
        bgBottom = Color(0xFF040914),
        cardBg = Color(0xFF0D1B36),
        secondaryGlow = Color(0xFF60A5FA),
        portraitRes = R.drawable.pack_levy_rozman,
        menuLabels = listOf("Gotham Blue", "Crown Dark", "Stream Night"),
        pieceTints = listOf(Color(0xFFF3ECFF), Color(0xFF2C233D), Color(0xFFF4C430), Color(0xFF60A5FA)),
        boardSwatches = listOf(
            Color(0xFF60A5FA) to Color(0xFF0F2552),
            Color(0xFFA78BFA) to Color(0xFF2B1C4E),
            Color(0xFFD6C0A2) to Color(0xFF5B432C),
            Color(0xFF64748B) to Color(0xFF1E293B)
        ),
        bgGradients = listOf(
            listOf(Color(0xFF1E3A8A), Color(0xFF060E1F)),
            listOf(Color(0xFF3B1A6E), Color(0xFF130B24)),
            listOf(Color(0xFF1F1633), Color(0xFF0A0712)),
            listOf(Color(0xFF172554), Color(0xFF090D16))
        )
    )
}

@Composable
fun StylePackScreen(
    pack: LarpStylePack,
    strings: LarpStrings,
    prefs: AppPreferences,
    hasAccess: Boolean = true,
    price: Int = 0,
    feedback: ChessFeedback,
    onTogglePack: (Boolean) -> Unit,
    onBuy: () -> Unit = {},
    onUpdateMenu: (Int) -> Unit,
    onUpdatePiece: (Int) -> Unit,
    onUpdateBoard: (Int) -> Unit,
    onUpdateBg: (Int) -> Unit,
    onUpdateSound: (Boolean) -> Unit,
    onResetPack: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val spec = specFor(pack)
    val isEnabled = hasAccess && prefs.activeStylePack == pack
    val menuIdx = when (pack) {
        LarpStylePack.WITTY_ALIEN -> prefs.wittyMenuStyle
        LarpStylePack.BOBBY_FISCHER -> prefs.fischerMenuStyle
        LarpStylePack.HIKARU_NAKAMURA -> prefs.hikaruMenuStyle
        LarpStylePack.MAGNUS_CARLSEN -> prefs.magnusMenuStyle
        else -> prefs.levyMenuStyle
    }
    val pieceIdx = when (pack) {
        LarpStylePack.WITTY_ALIEN -> prefs.wittyPieceStyle
        LarpStylePack.BOBBY_FISCHER -> prefs.fischerPieceStyle
        LarpStylePack.HIKARU_NAKAMURA -> prefs.hikaruPieceStyle
        LarpStylePack.MAGNUS_CARLSEN -> prefs.magnusPieceStyle
        else -> prefs.levyPieceStyle
    }
    val boardIdx = when (pack) {
        LarpStylePack.WITTY_ALIEN -> prefs.wittyBoardStyle
        LarpStylePack.BOBBY_FISCHER -> prefs.fischerBoardStyle
        LarpStylePack.HIKARU_NAKAMURA -> prefs.hikaruBoardStyle
        LarpStylePack.MAGNUS_CARLSEN -> prefs.magnusBoardStyle
        else -> prefs.levyBoardStyle
    }
    val bgIdx = when (pack) {
        LarpStylePack.WITTY_ALIEN -> prefs.wittyBgStyle
        LarpStylePack.BOBBY_FISCHER -> prefs.fischerBgStyle
        LarpStylePack.HIKARU_NAKAMURA -> prefs.hikaruBgStyle
        LarpStylePack.MAGNUS_CARLSEN -> prefs.magnusBgStyle
        else -> prefs.levyBgStyle
    }
    val packSoundOn = prefs.isPackSoundOn(pack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom)))
            .testTag("style_pack_screen_${pack.key}")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar matching mockups
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CustomOrDefaultLogo(
                            customIconPath = prefs.customIconPath,
                            fallbackRes = R.drawable.larp_board_badge,
                            contentDescription = "LarpChess",
                            size = 24.dp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("LarpChess", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(".com", color = Color.White.copy(alpha = 0.65f), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }

            // Hero portrait banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(spec.bgTop.copy(alpha = 0.95f), spec.secondaryGlow.copy(alpha = 0.45f))
                            )
                        )
                        .border(1.dp, spec.accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(spec.portraitRes),
                        contentDescription = spec.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(155.dp)
                            .alpha(0.9f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to spec.bgBottom.copy(alpha = 0.94f),
                                    0.58f to spec.bgBottom.copy(alpha = 0.72f),
                                    1f to Color.Transparent
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .padding(16.dp)
                            .align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (strings.isVi) spec.titleVi else spec.titleEn,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            lineHeight = 25.sp
                        )
                        Text(
                            text = spec.quote,
                            color = spec.accent,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = spec.accent.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (strings.isVi) spec.badgeRuleVi else spec.badgeRuleEn,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Enable toggle card; shows the price until the pack is bought
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = spec.cardBg,
                    border = BorderStroke(
                        1.2.dp,
                        when {
                            !hasAccess -> ChampGold.copy(alpha = 0.65f)
                            isEnabled -> spec.accent
                            else -> spec.accent.copy(alpha = 0.25f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (hasAccess) onTogglePack(!isEnabled) else onBuy()
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(spec.portraitRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.5.dp, if (hasAccess) spec.accent else ChampGold, RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (strings.isVi) "Bật ${spec.titleVi}" else "Enable ${spec.titleEn}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Text(
                                text = if (!hasAccess) {
                                    if (strings.isVi) "Nhấn để mua: $price xu" else "Tap to buy: $price coins"
                                } else {
                                    if (strings.isVi) "Tự động bật HLV & huy hiệu ${spec.badgeText}" else "Auto-enables coach & ${spec.badgeText} badge"
                                },
                                color = if (!hasAccess) ChampGold else Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                        if (!hasAccess) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = ChampGold,
                                modifier = Modifier.padding(horizontal = 8.dp).size(24.dp)
                            )
                        } else {
                            Switch(
                                checked = isEnabled,
                                onCheckedChange = onTogglePack,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = spec.accent,
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag("pack_enable_switch_${pack.key}")
                            )
                        }
                    }
                }
            }

            if (pack == LarpStylePack.LE_QUANG_LIEM) {
                item { LiemPackContent(strings.isVi, spec.accent, spec.cardBg) }
            } else {
            // Custom Menu section
            item {
                PackSectionHeader(Icons.Rounded.Palette, spec.accent, if (strings.isVi) "Giao diện Menu" else "Custom Menu")
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = spec.cardBg,
                    border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (strings.isVi) "Chọn phong cách menu" else "Choose your menu style",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            spec.menuLabels.forEachIndexed { idx, label ->
                                val active = menuIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) spec.accent.copy(alpha = 0.22f) else Color(0xFF1D1D24),
                                    border = BorderStroke(if (active) 2.dp else 1.dp, if (active) spec.accent else Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .clickable {
                                            onUpdateMenu(idx)
                                            feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                        Text(
                                            text = label,
                                            color = if (active) spec.accent else Color.White.copy(alpha = 0.85f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Piece Set section (with uploaded showcase sheet & real rendered custom pieces!)
            item {
                PackSectionHeader(Icons.Rounded.SmartToy, spec.accent, if (strings.isVi) "Bộ quân cờ" else "Piece Set")
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = spec.cardBg,
                    border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val sheetRes = when (pack) {
                            LarpStylePack.WITTY_ALIEN -> R.drawable.pack_witty_alien_sheet
                            LarpStylePack.LEVY_ROZMAN -> R.drawable.pack_levy_rozman_sheet
                            LarpStylePack.HIKARU_NAKAMURA -> R.drawable.pack_hikaru_nakamura_sheet
                            LarpStylePack.MAGNUS_CARLSEN -> R.drawable.pack_magnus_carlsen_sheet
                            else -> null
                        }
                        if (sheetRes != null) {
                            Image(
                                painter = painterResource(sheetRes),
                                contentDescription = "${spec.titleEn} piece showcase",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, spec.accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            spec.pieceTints.forEachIndexed { idx, tint ->
                                val active = pieceIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) spec.accent.copy(alpha = 0.18f) else Color(0xFF1D1D24),
                                    border = BorderStroke(if (active) 2.dp else 1.dp, if (active) spec.accent else Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp)
                                        .clickable {
                                            onUpdatePiece(idx)
                                            feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (pack != LarpStylePack.BOBBY_FISCHER && pack != LarpStylePack.NONE) {
                                            ChessPieceGraphic(
                                                piece = ChessPiece(
                                                    if (idx == 1) PieceColor.BLACK else PieceColor.WHITE,
                                                    PieceType.KING
                                                ),
                                                style = PieceStyle.CLASSIC,
                                                size = 44.dp,
                                                activeStylePack = pack,
                                                packPieceVariant = idx
                                            )
                                        } else {
                                            Text("♚", fontSize = 28.sp, color = tint)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Board Style section
            item {
                PackSectionHeader(Icons.Rounded.GridOn, spec.accent, if (strings.isVi) "Phong cách bàn cờ" else "Board Style")
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = spec.cardBg,
                    border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spec.boardSwatches.forEachIndexed { idx, (light, dark) ->
                            val active = boardIdx == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(if (active) 2.dp else 1.dp, if (active) spec.accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateBoard(idx)
                                        feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                                    }
                            ) {
                                Column(Modifier.fillMaxSize()) {
                                    Row(Modifier.weight(1f).fillMaxWidth()) {
                                        Box(Modifier.weight(1f).fillMaxHeight().background(light))
                                        Box(Modifier.weight(1f).fillMaxHeight().background(dark))
                                        Box(Modifier.weight(1f).fillMaxHeight().background(light))
                                    }
                                    Row(Modifier.weight(1f).fillMaxWidth()) {
                                        Box(Modifier.weight(1f).fillMaxHeight().background(dark))
                                        Box(Modifier.weight(1f).fillMaxHeight().background(light))
                                        Box(Modifier.weight(1f).fillMaxHeight().background(dark))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Background section
            item {
                PackSectionHeader(Icons.Rounded.Wallpaper, spec.accent, if (strings.isVi) "Hình nền" else "Background")
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = spec.cardBg,
                    border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spec.bgGradients.forEachIndexed { idx, colors ->
                            val active = bgIdx == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(colors))
                                    .border(if (active) 2.dp else 1.dp, if (active) spec.accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateBg(idx)
                                        feedback.playEffect(SfxType.CLICK, prefs.soundEnabled)
                                    }
                            )
                        }
                    }
                }
            }

            // Sound Effects card (with live previews & Coming Soon disabled toggles)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = spec.cardBg,
                    border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = spec.accent)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (strings.isVi) "Hiệu ứng âm thanh" else "Sound Effects", color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    text = when (pack) {
                                        LarpStylePack.WITTY_ALIEN -> if (strings.isVi) "Chỉ nước đi của bạn • Thắng: ET" else "Your moves only • Win: ET song"
                                        LarpStylePack.LEVY_ROZMAN -> if (strings.isVi) "Nước đi: THE ROOK! (chỉ bên bạn) • Thắng: Sắp ra mắt" else "Your moves: THE ROOK! • Win: Coming Soon"
                                        LarpStylePack.HIKARU_NAKAMURA -> if (strings.isVi) "Âm thanh Hikaru: Sắp ra mắt" else "Hikaru Move & Win sounds: Coming Soon"
                                        LarpStylePack.MAGNUS_CARLSEN -> if (strings.isVi) "Âm thanh Magnus Carlsen: Sắp ra mắt" else "Magnus Move & Win sounds: Coming Soon"
                                        else -> if (strings.isVi) "Âm thanh Bobby Fischer: Sắp ra mắt" else "Bobby Fischer Move & Win sounds: Coming Soon"
                                    },
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = packSoundOn,
                                onCheckedChange = onUpdateSound,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = spec.accent
                                )
                            )
                        }
                        when (pack) {
                            LarpStylePack.WITTY_ALIEN -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { feedback.previewRaw(R.raw.witty_alien_move) },
                                        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.55f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = spec.accent),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (strings.isVi) "Nghe nước đi" else "Test Move", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { feedback.previewRaw(R.raw.witty_alien_win) },
                                        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.55f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = spec.accent),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (strings.isVi) "Nghe nhạc ET" else "Test Win", fontSize = 12.sp)
                                    }
                                }
                            }
                            LarpStylePack.LEVY_ROZMAN -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { feedback.previewRaw(R.raw.levy_move_rook) },
                                        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.65f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = spec.accent),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("levy_test_move_button")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("THE ROOK!", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            disabledContentColor = Color.White.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("levy_win_coming_soon_button")
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (strings.isVi) "Thắng • Sắp có" else "Win • Soon", fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                            LarpStylePack.BOBBY_FISCHER,
                            LarpStylePack.HIKARU_NAKAMURA,
                            LarpStylePack.MAGNUS_CARLSEN -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            disabledContentColor = Color.White.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("${pack.key}_move_coming_soon_button")
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (strings.isVi) "Nước đi • Sắp có" else "Move • Soon", fontSize = 11.sp, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            disabledContentColor = Color.White.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("${pack.key}_win_coming_soon_button")
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (strings.isVi) "Thắng • Sắp có" else "Win • Soon", fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Reset to Default
            item {
                OutlinedButton(
                    onClick = onResetPack,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pack_reset_button_${pack.key}")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (strings.isVi) "Đặt lại mặc định" else "Reset to Default", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))
            }
            }
        }
    }
}

@Composable
private fun LiemPackContent(isVi: Boolean, accent: Color, cardBg: Color) {
    @Composable
    fun panel(title: String, content: @Composable () -> Unit) {
        Surface(shape = RoundedCornerShape(16.dp), color = cardBg, border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                content()
            }
        }
    }

    @Composable
    fun art(res: Int, modifier: Modifier) =
        Image(painterResource(res), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        panel(if (isVi) "Avatar độc quyền" else "Exclusive Avatar") {
            art(R.drawable.lql_avatar, Modifier.size(120.dp).clip(RoundedCornerShape(14.dp)))
        }
        panel(if (isVi) "Bàn cờ đặc biệt" else "Special Chess Board") {
            art(R.drawable.lql_board, Modifier.fillMaxWidth().height(160.dp))
        }
        panel(if (isVi) "Sticker trong ván" else "In-Game Emojis") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(R.drawable.lql_emoji_1, R.drawable.lql_emoji_2, R.drawable.lql_emoji_3, R.drawable.lql_emoji_4)
                    .forEach { art(it, Modifier.weight(1f).clip(RoundedCornerShape(10.dp))) }
            }
        }
        panel(if (isVi) "Cờ & hiệu ứng khi thắng" else "Flag & victory effects") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                art(R.drawable.lql_flag, Modifier.size(90.dp))
                art(R.drawable.lql_crown, Modifier.size(80.dp))
                art(R.drawable.lql_ring, Modifier.size(100.dp))
            }
        }
        Text(
            if (isVi) "Gói do fan làm, không liên kết hay được kỳ thủ Lê Quang Liêm xác nhận."
            else "Fan-made pack, not affiliated with or endorsed by Lê Quang Liêm.",
            color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun PackSectionHeader(icon: ImageVector, tint: Color, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
