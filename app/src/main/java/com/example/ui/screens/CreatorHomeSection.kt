package com.example.ui.screens

import com.example.ui.components.shimmerSweep
import com.example.ui.components.riseIn
import com.example.ui.components.rememberEntrance
import com.example.ui.components.pressBounce
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppPreferences
import com.example.data.LarpStylePack
import com.example.data.UserProfile
import com.example.ui.LarpStrings
import com.example.ui.components.PlayerRankBadges

data class CreatorHomeVisualSpec(
    val pack: LarpStylePack,
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val borderColor: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val brandAccentText: Color,
    val buttonContentColor: Color,
    val playNowEndColor: Color,
    val continueTitleEn: String,
    val continueTitleVi: String,
    val continueSubEn: String,
    val continueSubVi: String,
    val navBg: Color,
    val navSelectedIcon: Color,
    val navSelectedText: Color,
    val navIndicator: Color,
    val navUnselected: Color,
    @param:DrawableRes val avatarRes: Int,
    @param:DrawableRes val heroBannerRes: Int,
    @param:DrawableRes val playKingRes: Int,
    @param:DrawableRes val continueThumbRes: Int,
    val heroAspect: Float,
    val headerOverHero: Boolean = true
)

fun creatorHomeSpecFor(pack: LarpStylePack): CreatorHomeVisualSpec? = when (pack) {
    LarpStylePack.MAGNUS_CARLSEN -> CreatorHomeVisualSpec(
        pack = pack,
        bgTop = Color(0xFF0A0908),
        bgBottom = Color(0xFF060606),
        cardBg = Color(0xFF12100E),
        borderColor = Color(0xFFE8B949).copy(alpha = 0.65f),
        primaryAccent = Color(0xFFE8B949),
        secondaryAccent = Color(0xFFF7D774),
        brandAccentText = Color(0xFFE8B949),
        buttonContentColor = Color(0xFF14110B),
        playNowEndColor = Color(0xFF141008),
        continueTitleEn = "Magnus Carlsen Chess",
        continueTitleVi = "Cờ vua Magnus Carlsen",
        continueSubEn = "Train with the legend!",
        continueSubVi = "Luyện tập cùng huyền thoại!",
        navBg = Color(0xFF0A0908),
        navSelectedIcon = Color(0xFFF7D774),
        navSelectedText = Color(0xFFF7D774),
        navIndicator = Color(0xFFE8B949).copy(alpha = 0.22f),
        navUnselected = Color(0xFFD1CCC0),
        avatarRes = R.drawable.pack_magnus_carlsen,
        heroBannerRes = R.drawable.magnus_hero_banner,
        playKingRes = R.drawable.magnus_play_king,
        continueThumbRes = R.drawable.magnus_continue_thumb,
        heroAspect = 1100f / 400f
    )
    LarpStylePack.HIKARU_NAKAMURA -> CreatorHomeVisualSpec(
        pack = pack,
        bgTop = Color(0xFF0D0718),
        bgBottom = Color(0xFF07030F),
        cardBg = Color(0xFF140B24),
        borderColor = Color(0xFFA855F7).copy(alpha = 0.72f),
        primaryAccent = Color(0xFF9333EA),
        secondaryAccent = Color(0xFFC084FC),
        brandAccentText = Color(0xFFC084FC),
        buttonContentColor = Color.White,
        playNowEndColor = Color(0xFF4C1D95),
        continueTitleEn = "Hikaru Chess",
        continueTitleVi = "Cờ vua Hikaru",
        continueSubEn = "Play. Improve. Win.",
        continueSubVi = "Chơi. Tiến bộ. Chiến thắng.",
        navBg = Color(0xFF0B0514),
        navSelectedIcon = Color(0xFFC084FC),
        navSelectedText = Color(0xFFC084FC),
        navIndicator = Color(0xFF7E22CE).copy(alpha = 0.30f),
        navUnselected = Color(0xFFD0C4E0),
        avatarRes = R.drawable.pack_hikaru_nakamura,
        heroBannerRes = R.drawable.hikaru_hero_banner,
        playKingRes = R.drawable.hikaru_play_king,
        continueThumbRes = R.drawable.hikaru_continue_thumb,
        heroAspect = 1100f / 357f,
        headerOverHero = false
    )
    LarpStylePack.BOBBY_FISCHER -> CreatorHomeVisualSpec(
        pack = pack,
        bgTop = Color(0xFF0E0D0B),
        bgBottom = Color(0xFF070706),
        cardBg = Color(0xFF141310),
        borderColor = Color(0xFFD4A843).copy(alpha = 0.65f),
        primaryAccent = Color(0xFFD4A843),
        secondaryAccent = Color(0xFFF0CF7B),
        brandAccentText = Color(0xFFE5C158),
        buttonContentColor = Color(0xFF14110B),
        playNowEndColor = Color(0xFF181612),
        continueTitleEn = "Bobby Fischer Chess",
        continueTitleVi = "Cờ vua Bobby Fischer",
        continueSubEn = "Think like a legend!",
        continueSubVi = "Tư duy như huyền thoại!",
        navBg = Color(0xFF0B0A09),
        navSelectedIcon = Color(0xFFF0CF7B),
        navSelectedText = Color(0xFFF0CF7B),
        navIndicator = Color(0xFFD4A843).copy(alpha = 0.22f),
        navUnselected = Color(0xFFCFCAC0),
        avatarRes = R.drawable.pack_bobby_fischer,
        heroBannerRes = R.drawable.bobby_hero_banner,
        playKingRes = R.drawable.bobby_play_king,
        continueThumbRes = R.drawable.bobby_continue_thumb,
        heroAspect = 1100f / 449f
    )
    LarpStylePack.LEVY_ROZMAN -> CreatorHomeVisualSpec(
        pack = pack,
        bgTop = Color(0xFF071124),
        bgBottom = Color(0xFF040914),
        cardBg = Color(0xFF0D1B36),
        borderColor = Color(0xFFF4C430).copy(alpha = 0.70f),
        primaryAccent = Color(0xFFF4C430),
        secondaryAccent = Color(0xFF60A5FA),
        brandAccentText = Color(0xFFF4C430),
        buttonContentColor = Color(0xFF0B1426),
        playNowEndColor = Color(0xFF0B2447),
        continueTitleEn = "Levy Rozman Chess",
        continueTitleVi = "Cờ vua Levy Rozman",
        continueSubEn = "Build your skills with GothamChess!",
        continueSubVi = "Rèn kỹ năng cùng GothamChess!",
        navBg = Color(0xFF060E1F),
        navSelectedIcon = Color(0xFFF4C430),
        navSelectedText = Color(0xFFF4C430),
        navIndicator = Color(0xFFF4C430).copy(alpha = 0.20f),
        navUnselected = Color(0xFFCBD5E1),
        avatarRes = R.drawable.pack_levy_rozman,
        heroBannerRes = R.drawable.levy_hero_banner,
        playKingRes = R.drawable.levy_play_king,
        continueThumbRes = R.drawable.levy_continue_thumb,
        heroAspect = 1100f / 447f
    )
    else -> null
}

@Composable
fun CreatorThemedHomeScreen(
    spec: CreatorHomeVisualSpec,
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    onPlayNow: () -> Unit,
    onSignInClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOpenPuzzles: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenLessons: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit
) {
    val displayName = cloudProfile?.username?.takeIf { it.isNotBlank() } ?: prefs.guestUsername
    val rapid = cloudProfile?.rapidRating?.toInt() ?: prefs.guestRapid
    val rankTitle = cloudProfile?.rankTitle ?: ""
    val hasBeatenAdmin = cloudProfile?.hasBeatenAdmin ?: false
    val onlineGames = cloudProfile?.onlineGamesPlayed?.toInt() ?: prefs.guestOnlineGames
    val peakRapid = cloudProfile?.peakRapid?.toInt() ?: prefs.guestPeakRapid

    val entrance = rememberEntrance(spec.pack)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom)))
            .testTag("home_screen_creator_${spec.pack.key}"),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero banner with the brand header on top of it (or above it)
        item {
            Box(modifier = Modifier.fillMaxWidth().riseIn(entrance, 0)) {
                val header: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(spec.avatarRes),
                            contentDescription = spec.pack.labelEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .border(1.5.dp, spec.primaryAccent, RoundedCornerShape(9.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                            Text("Larp", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("Chess", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = spec.brandAccentText)
                            Text(".com", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.padding(bottom = 2.dp))
                        }
                        IconButton(onClick = onOpenSearch, modifier = Modifier.size(40.dp).pressBounce()) {
                            Icon(Icons.Rounded.Search, contentDescription = strings.navSocial, tint = spec.secondaryAccent, modifier = Modifier.size(25.dp))
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.size(40.dp).pressBounce()) {
                            Icon(Icons.Rounded.Settings, contentDescription = strings.settings, tint = spec.primaryAccent, modifier = Modifier.size(25.dp))
                        }
                    }
                }
                val hero: @Composable () -> Unit = {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(spec.heroAspect)) {
                        Image(
                            painter = painterResource(spec.heroBannerRes),
                            contentDescription = spec.continueTitleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, spec.bgTop)))
                        )
                    }
                }
                if (spec.headerOverHero) {
                    hero()
                    header()
                } else {
                    Column {
                        header()
                        hero()
                    }
                }
            }
        }

        // 2. Free Creator Packs Banner (zero real-money price!)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .riseIn(entrance, 1)
                    .pressBounce()
                    .clickable(onClick = onOpenStore),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1F1707),
                border = BorderStroke(1.2.dp, Color(0xFFE8B949).copy(alpha = 0.78f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF281D08), Color(0xFF18130A), Color(0xFF2D2109))))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = Color(0xFFF7D774),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (strings.isVi) "Dùng thử Premium miễn phí!" else "Try Premium for free!",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (strings.isVi) "Đã mở khóa mọi gói phong cách" else "All creator style packs unlocked",
                            color = Color(0xFFE7D39C),
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE8B949)
                    ) {
                        Text(
                            text = "TRIAL",
                            color = Color(0xFF14110B),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 3. Profile Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .riseIn(entrance, 2)
                    .clickable { if (isSignedIn) onProfileClick() else onSignInClick() },
                shape = RoundedCornerShape(16.dp),
                color = spec.cardBg,
                border = BorderStroke(1.3.dp, spec.borderColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(spec.avatarRes),
                        contentDescription = displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, spec.primaryAccent, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isSignedIn) "@$displayName" else displayName,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        PlayerRankBadges(
                            elo = rapid,
                            rankTitle = rankTitle,
                            hasBeatenAdmin = hasBeatenAdmin,
                            isAdminBadge = isAdmin
                        )
                    }
                    Surface(
                        onClick = { if (isSignedIn) onProfileClick() else onSignInClick() },
                        shape = RoundedCornerShape(10.dp),
                        color = spec.bgTop,
                        border = BorderStroke(1.dp, spec.borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isSignedIn) (if (strings.isVi) "Hồ sơ" else "Profile") else strings.signIn,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 4. Play Now Hero Banner with King Left Artwork
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(88.dp)
                    .riseIn(entrance, 3)
                    .pressBounce()
                    .clickable(onClick = onPlayNow)
                    .testTag("home_play_now_button"),
                shape = RoundedCornerShape(18.dp),
                color = spec.playNowEndColor,
                border = BorderStroke(1.5.dp, spec.borderColor)
            ) {
                Box(modifier = Modifier.fillMaxSize().shimmerSweep()) {
                    Image(
                        painter = painterResource(spec.playKingRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth(0.62f).fillMaxHeight().align(Alignment.CenterStart)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color.Transparent,
                                    0.40f to Color.Transparent,
                                    0.62f to spec.playNowEndColor,
                                    1.0f to spec.primaryAccent.copy(alpha = 0.45f)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(end = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (strings.isVi) "Chơi Ngay" else "Play Now",
                            fontSize = 31.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            color = Color.White
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // 5. Four Real Working Shortcut Tiles (Puzzles, Analysis, Lessons, Store)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).riseIn(entrance, 4),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CreatorShortcutTile(
                    title = strings.puzzles,
                    icon = Icons.Rounded.Extension,
                    iconTint = spec.primaryAccent,
                    cardBg = spec.cardBg,
                    borderColor = spec.borderColor,
                    onClick = onOpenPuzzles,
                    modifier = Modifier.weight(1f)
                )
                CreatorShortcutTile(
                    title = strings.analysis,
                    icon = Icons.Rounded.Search,
                    iconTint = spec.primaryAccent,
                    cardBg = spec.cardBg,
                    borderColor = spec.borderColor,
                    onClick = onOpenAnalysis,
                    modifier = Modifier.weight(1f)
                )
                CreatorShortcutTile(
                    title = strings.lessons,
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconTint = spec.primaryAccent,
                    cardBg = spec.cardBg,
                    borderColor = spec.borderColor,
                    onClick = onOpenLessons,
                    modifier = Modifier.weight(1f)
                )
                CreatorShortcutTile(
                    title = strings.store,
                    icon = Icons.Rounded.ShoppingCart,
                    iconTint = spec.primaryAccent,
                    cardBg = spec.cardBg,
                    borderColor = spec.borderColor,
                    onClick = onOpenStore,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Continue Playing Section
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).riseIn(entrance, 5),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (strings.isVi) "Tiếp tục chơi" else "Continue Playing",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenStats)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isVi) "Xem tất cả" else "See All",
                            color = spec.secondaryAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = spec.secondaryAccent, modifier = Modifier.size(16.dp))
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onPlayNow),
                    shape = RoundedCornerShape(16.dp),
                    color = spec.cardBg,
                    border = BorderStroke(1.2.dp, spec.borderColor)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(spec.continueThumbRes),
                            contentDescription = spec.continueTitleEn,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.CenterEnd,
                            modifier = Modifier
                                .width(136.dp)
                                .height(74.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, spec.borderColor, RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (strings.isVi) spec.continueTitleVi else spec.continueTitleEn,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (strings.isVi) spec.continueSubVi else spec.continueSubEn,
                                color = Color(0xFFD5D1DC),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Button(
                                onClick = onPlayNow,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = spec.primaryAccent,
                                    contentColor = spec.buttonContentColor
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).pressBounce()
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (strings.isVi) "Tiếp tục" else "Resume", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorShortcutTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    cardBg: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(78.dp).pressBounce().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
