package com.example.ui.screens

import com.example.ui.components.PackEnterEffect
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.BotCatalog
import com.example.chess.ChessContent
import com.example.chess.EloRatingSystem
import com.example.data.AppPreferences
import com.example.data.GlobalTrialConfig
import com.example.data.UserProfile
import com.example.ui.LarpStrings
import com.example.ui.components.AvatarImage
import com.example.ui.components.CustomOrDefaultLogo
import com.example.ui.components.GlobalTrialBanner
import com.example.ui.components.MiniBoardPreview
import com.example.ui.components.PlayerRankBadges
import com.example.ui.theme.ChampGold
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenBright
import com.example.ui.theme.RoyalPurple

@Composable
fun HomeScreen(
    strings: LarpStrings,
    prefs: AppPreferences,
    cloudProfile: UserProfile?,
    globalTrial: GlobalTrialConfig? = null,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    hasPremiumAccess: Boolean = false,
    isGlobalTrialActive: Boolean = false,
    onPlayNow: () -> Unit,
    onSignInClick: () -> Unit,
    onProfileClick: () -> Unit,
    onChooseSkillTier: () -> Unit = {},
    onOpenPuzzles: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenLessons: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    onUiSound: () -> Unit = {}
) {
    val accent = MaterialTheme.colorScheme.primary
    val dailyPuzzle = ChessContent.puzzles.first()
    val rapid = cloudProfile?.rapidRating?.toInt() ?: prefs.guestRapid
    val blitz = cloudProfile?.blitzRating?.toInt() ?: prefs.guestBlitz
    val bullet = cloudProfile?.bulletRating?.toInt() ?: prefs.guestBullet
    val puzzleRating = cloudProfile?.puzzleRating?.toInt() ?: prefs.guestPuzzleRating
    val displayName = cloudProfile?.username?.takeIf { it.isNotBlank() } ?: prefs.guestUsername
    val hasPro = cloudProfile?.hasActivePremium() == true
    val rankTitle = cloudProfile?.rankTitle ?: ""
    val hasBeatenAdmin = cloudProfile?.hasBeatenAdmin ?: false
    val onlineGames = cloudProfile?.onlineGamesPlayed?.toInt() ?: prefs.guestOnlineGames
    val peakRapid = cloudProfile?.peakRapid?.toInt() ?: prefs.guestPeakRapid
    val startingTierChosen = cloudProfile?.startingTierChosen ?: prefs.guestSkillTier.isNotBlank()
    val selectedAvatarRes = BotCatalog.findAvatarRes(prefs.selectedAvatarId)

    val activePack = prefs.activeStylePack
    fun withSound(action: () -> Unit): () -> Unit = {
        onUiSound()
        action()
    }
    if (activePack == com.example.data.LarpStylePack.WITTY_ALIEN) {
        PackEnterEffect(activePack) {
            WittyAlienHomeScreen(
                strings = strings,
                prefs = prefs,
                cloudProfile = cloudProfile,
                globalTrial = globalTrial,
                isSignedIn = isSignedIn,
                isAdmin = isAdmin,
                onPlayNow = withSound(onPlayNow),
                onSignInClick = withSound(onSignInClick),
                onProfileClick = withSound(onProfileClick),
                onOpenPuzzles = withSound(onOpenPuzzles),
                onOpenAnalysis = withSound(onOpenAnalysis),
                onOpenLessons = withSound(onOpenLessons),
                onOpenStore = withSound(onOpenStore),
                onOpenSearch = withSound(onOpenSearch),
                onOpenSettings = withSound(onOpenSettings),
                onOpenStats = withSound(onOpenStats)
            )
        }
        return
    }
    val creatorSpec = creatorHomeSpecFor(activePack)
    if (creatorSpec != null) {
        CreatorThemedHomeScreen(
            spec = creatorSpec,
            strings = strings,
            prefs = prefs,
            cloudProfile = cloudProfile,
            isSignedIn = isSignedIn,
            isAdmin = isAdmin,
            onPlayNow = withSound(onPlayNow),
            onSignInClick = withSound(onSignInClick),
            onProfileClick = withSound(onProfileClick),
            onOpenPuzzles = withSound(onOpenPuzzles),
            onOpenAnalysis = withSound(onOpenAnalysis),
            onOpenLessons = withSound(onOpenLessons),
            onOpenStore = withSound(onOpenStore),
            onOpenSearch = withSound(onOpenSearch),
            onOpenSettings = withSound(onOpenSettings),
            onOpenStats = withSound(onOpenStats)
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { 4 })

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header matching mockup
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(accent.copy(alpha = 0.45f), Color.Transparent)
                                )
                            )
                    )
                    CustomOrDefaultLogo(
                        customIconPath = prefs.customIconPath,
                        fallbackRes = R.drawable.larp_board_badge,
                        contentDescription = "LarpChess logo",
                        size = 52.dp,
                        circular = prefs.customIconPath.isNotBlank(),
                        borderColor = if (prefs.customIconPath.isNotBlank()) accent else null
                    )
                }
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LarpChess",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.offset(x = 82.dp, y = (-4).dp)
                    ) {
                        Text(
                            text = ".com",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search players",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.settings,
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Global Free Trial Banner (when active)
        if (globalTrial != null && globalTrial.isActive()) {
            item {
                GlobalTrialBanner(
                    trial = globalTrial,
                    isVi = strings.isVi,
                    onClick = onOpenStore
                )
            }
        }

        // Hero Carousel Banner
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) { page ->
                    val slideTitle: String
                    val slideHighlight: String
                    val slideCta: String
                    val slideAction: () -> Unit
                    val gradStart: Color
                    val gradEnd: Color
                    when (page) {
                        0 -> {
                            slideTitle = strings.heroTitle1
                            slideHighlight = strings.heroTitle2
                            slideCta = strings.heroPlayNow
                            slideAction = onPlayNow
                            gradStart = Color(0xFF172814)
                            gradEnd = accent.copy(alpha = 0.72f)
                        }
                        1 -> {
                            slideTitle = strings.heroSlide2Title
                            slideHighlight = strings.heroSlide2Sub
                            slideCta = strings.puzzles
                            slideAction = onOpenPuzzles
                            gradStart = Color(0xFF122320)
                            gradEnd = Color(0xFF189D8D)
                        }
                        2 -> {
                            slideTitle = strings.heroSlide3Title
                            slideHighlight = strings.heroSlide3Sub
                            slideCta = strings.analysis
                            slideAction = onOpenAnalysis
                            gradStart = Color(0xFF211C2C)
                            gradEnd = RoyalPurple.copy(alpha = 0.75f)
                        }
                        else -> {
                            slideTitle = strings.heroSlide4Title
                            slideHighlight = strings.heroSlide4Sub
                            slideCta = strings.redeemButton
                            slideAction = onOpenStore
                            gradStart = Color(0xFF27210E)
                            gradEnd = ChampGold.copy(alpha = 0.68f)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(gradStart, gradEnd)))
                            .border(
                                1.dp,
                                accent.copy(alpha = 0.25f),
                                RoundedCornerShape(22.dp)
                            )
                            .clickable(onClick = slideAction)
                            .padding(20.dp)
                    ) {
                        // Decorative subtle chess silhouette art
                        Image(
                            painter = painterResource(R.drawable.larp_board_badge),
                            contentDescription = null,
                            modifier = Modifier
                                .size(152.dp)
                                .align(Alignment.CenterEnd)
                                .offset(x = 24.dp, y = 12.dp)
                                .alpha(0.32f),
                            contentScale = ContentScale.Fit
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(0.76f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = slideTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 23.sp,
                                    lineHeight = 27.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.SemiBold,
                                            fontStyle = if (page == 0) FontStyle.Italic else FontStyle.Normal,
                                            color = if (page == 0) NeonGreenBright else Color.White.copy(alpha = 0.9f)
                                        )
                                    ) {
                                        append(slideHighlight)
                                    }
                                },
                                fontSize = 15.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = slideAction,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = if (accent == ChampGold) Color(0xFF1A1405) else Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                                modifier = Modifier.testTag("hero_cta_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(slideCta, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .size(if (active) 9.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) accent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)
                                )
                        )
                    }
                }
            }
        }

        // Guest / Signed-In Account Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (isSignedIn) onProfileClick() else onSignInClick() }
                    .testTag("home_account_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (prefs.customIconPath.isNotBlank()) {
                        CustomOrDefaultLogo(
                            customIconPath = prefs.customIconPath,
                            fallbackRes = R.drawable.larp_board_badge,
                            contentDescription = displayName,
                            size = 50.dp,
                            circular = true,
                            borderColor = accent
                        )
                    } else if (selectedAvatarRes != null) {
                        AvatarImage(
                            resId = selectedAvatarRes,
                            contentDescription = displayName,
                            size = 50.dp,
                            borderColor = accent,
                            borderWidth = 2.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSignedIn) {
                                Text(
                                    text = displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isSignedIn) "@$displayName" else strings.guest,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (hasPro) {
                                Surface(shape = RoundedCornerShape(8.dp), color = ChampGold.copy(alpha = 0.2f)) {
                                    Text(
                                        text = "PRO",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ChampGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (isGlobalTrialActive || hasPremiumAccess) {
                                Surface(shape = RoundedCornerShape(8.dp), color = ChampGold.copy(alpha = 0.2f)) {
                                    Text(
                                        text = if (isGlobalTrialActive) "TRIAL" else "PRO",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ChampGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        PlayerRankBadges(
                            elo = rapid,
                            rankTitle = rankTitle,
                            hasBeatenAdmin = hasBeatenAdmin,
                            isAdminBadge = isAdmin
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isSignedIn) {
                                when {
                                    hasPro -> "${cloudProfile?.premiumDaysRemaining() ?: 0} ${strings.daysLeft}"
                                    isGlobalTrialActive -> if (strings.isVi) "Dùng thử miễn phí • ${globalTrial?.remainingLabel(true) ?: ""}" else "Free Trial • ${globalTrial?.remainingLabel(false) ?: ""}"
                                    else -> cloudProfile?.email?.ifBlank { strings.profileSub } ?: strings.profileSub
                                }
                            } else strings.guestSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { if (isSignedIn) onProfileClick() else onSignInClick() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("home_signin_button")
                    ) {
                        Text(
                            text = if (isSignedIn) strings.profile else strings.signIn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // 4 Quick Action Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.Extension,
                    iconTint = NeonGreen,
                    label = strings.puzzles,
                    onClick = onOpenPuzzles,
                    modifier = Modifier.weight(1f).testTag("tile_puzzles")
                )
                QuickActionTile(
                    icon = Icons.Rounded.BarChart,
                    iconTint = NeonGreenBright,
                    label = strings.analysis,
                    onClick = onOpenAnalysis,
                    modifier = Modifier.weight(1f).testTag("tile_analysis")
                )
                QuickActionTile(
                    icon = Icons.Rounded.EmojiEvents,
                    iconTint = ChampGold,
                    label = strings.lessons,
                    onClick = onOpenLessons,
                    modifier = Modifier.weight(1f).testTag("tile_lessons")
                )
                QuickActionTile(
                    icon = Icons.Rounded.ShoppingCart,
                    iconTint = MaterialTheme.colorScheme.onSurface,
                    label = strings.store,
                    onClick = onOpenStore,
                    modifier = Modifier.weight(1f).testTag("tile_store")
                )
            }
        }

        // Continue Playing Header & Daily Puzzle Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.continuePlaying,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenPuzzles)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.seeAll, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniBoardPreview(
                        fen = dailyPuzzle.fen,
                        boardTheme = prefs.boardTheme,
                        pieceStyle = prefs.pieceStyle,
                        modifier = Modifier.size(106.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (strings.isVi) dailyPuzzle.titleVi else dailyPuzzle.titleEn,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${if (strings.isVi) dailyPuzzle.themeVi else dailyPuzzle.themeEn} • ${dailyPuzzle.rating}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onOpenPuzzles,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("daily_puzzle_play_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.play, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }

        // Your Stats Header + 4 Stat Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.yourStats,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenStats)
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.viewProfile, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    }
                }
                if (isSignedIn || startingTierChosen || onlineGames > 0) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onlineGames < EloRatingSystem.PLACEMENT_ROUNDS) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricBlue.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (strings.isVi) "Xếp hạng $onlineGames/${EloRatingSystem.PLACEMENT_ROUNDS}"
                                    else "Placement $onlineGames/${EloRatingSystem.PLACEMENT_ROUNDS}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ChampGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (strings.isVi) "Đỉnh $peakRapid Elo" else "Peak $peakRapid Elo",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (!startingTierChosen && onlineGames == 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.18f),
                                modifier = Modifier.clickable(onClick = onChooseSkillTier).testTag("home_choose_level_chip")
                            ) {
                                Text(
                                    text = if (strings.isVi) "Chọn trình độ" else "Set Skill Level",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(Icons.Rounded.Bolt, NeonGreen, rapid.toString(), strings.rapid, Modifier.weight(1f), onOpenStats)
                StatCard(Icons.Rounded.EmojiEvents, ChampGold, blitz.toString(), strings.blitz, Modifier.weight(1f), onOpenStats)
                StatCard(Icons.Rounded.WorkspacePremium, ElectricBlue, bullet.toString(), strings.bullet, Modifier.weight(1f), onOpenStats)
                StatCard(Icons.Rounded.Star, RoyalPurple, puzzleRating.toString(), strings.puzzles, Modifier.weight(1f), onOpenStats)
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(90.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
