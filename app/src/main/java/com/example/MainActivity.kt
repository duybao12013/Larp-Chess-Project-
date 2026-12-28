package com.example

import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.ShoppingCart
import com.example.ui.screens.SHOP_EARN
import com.example.ui.screens.SHOP_EFFECTS
import com.example.ui.screens.SHOP_AVATARS
import com.example.ui.screens.SHOP_PACKS
import com.example.ui.screens.SeasonMenuActions
import com.example.ui.screens.SeasonMenuStats
import com.example.ui.screens.SeasonMenuScreen
import com.example.ui.screens.ShopActions
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.AvatarScreen
import com.example.data.Shop
import com.example.chess.BotCatalog
import android.os.Bundle
import com.example.ui.components.RankUpOverlay
import androidx.compose.runtime.produceState
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chess.ChessAiAndAnalyzer
import com.example.chess.ChessContent
import com.example.data.AccountAuthHelper
import com.example.data.LarpStylePack
import com.example.data.WallpaperTheme
import com.example.ui.AppRoute
import com.example.ui.LarpChessViewModel
import com.example.ui.components.SkillTierPickerDialog
import com.example.ui.screens.LadderScreen
import com.example.data.ladderWinsOf
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.AuthBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.LocalGameScreen
import com.example.ui.screens.OnlineGameScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.PuzzlesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.StartupErrorScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.StylePackScreen
import com.example.ui.screens.UsernameDialog
import com.example.ui.stringsFor
import com.example.ui.theme.LarpChessTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installCrashRecorder()
        val previousCrash = readSavedCrash()
        val firebaseError = ensureFirebaseInitialized()
        enableEdgeToEdge()
        setContent {
            var dismissedCrash by remember { mutableStateOf(false) }
            when {
                firebaseError != null -> StartupErrorScreen(
                    title = "Firebase Config Missing",
                    subtitle = "Include app/google-services.json and rebuild the APK.",
                    details = firebaseError,
                    showContinue = false,
                    onContinue = {}
                )
                previousCrash != null && !dismissedCrash -> StartupErrorScreen(
                    title = "Last Crash Log",
                    subtitle = "Copy this error so it can be fixed, or continue to launch.",
                    details = previousCrash,
                    showContinue = true,
                    onContinue = {
                        clearSavedCrash()
                        dismissedCrash = true
                    }
                )
                else -> LarpChessApp()
            }
        }
    }

    private fun ensureFirebaseInitialized(): String? {
        return try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val opts = FirebaseOptions.fromResource(this)
                if (opts != null) {
                    FirebaseApp.initializeApp(this, opts)
                } else {
                    FirebaseApp.initializeApp(this)
                }
            }
            if (FirebaseApp.getApps(this).isEmpty()) {
                "Default FirebaseApp could not be initialized for ${packageName}.\n\n" +
                    "Verify app/google-services.json exists in the repo and matches package_name \"$packageName\"."
            } else {
                null
            }
        } catch (t: Throwable) {
            Log.e("LarpChess", "Firebase initialization failed", t)
            "Firebase init error (${packageName}):\n${t.stackTraceToString().take(2500)}"
        }
    }

    private fun installCrashRecorder() {
        val current = Thread.getDefaultUncaughtExceptionHandler()
        if (current is CrashRecorderHandler) return
        val prefs = applicationContext.getSharedPreferences(CRASH_PREFS, MODE_PRIVATE)
        Thread.setDefaultUncaughtExceptionHandler(CrashRecorderHandler(current, prefs))
    }

    private fun readSavedCrash(): String? =
        applicationContext.getSharedPreferences(CRASH_PREFS, MODE_PRIVATE)
            .getString(CRASH_KEY, null)
            ?.takeIf { it.isNotBlank() }

    private fun clearSavedCrash() {
        applicationContext.getSharedPreferences(CRASH_PREFS, MODE_PRIVATE)
            .edit()
            .remove(CRASH_KEY)
            .apply()
    }

    private class CrashRecorderHandler(
        private val delegate: Thread.UncaughtExceptionHandler?,
        private val prefs: android.content.SharedPreferences
    ) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, throwable: Throwable) {
            try {
                val report = buildString {
                    append("Version: ").append(BuildConfig.VERSION_NAME)
                        .append(" (build ").append(BuildConfig.VERSION_CODE).append(")\n")
                    append("Thread: ").append(thread.name).append("\n\n")
                    append(throwable.stackTraceToString().take(3500))
                }
                prefs.edit().putString(CRASH_KEY, report).commit()
            } catch (_: Throwable) {
            } finally {
                delegate?.uncaughtException(thread, throwable)
            }
        }
    }

    companion object {
        private const val CRASH_PREFS = "larpchess_crash"
        private const val CRASH_KEY = "last_uncaught_crash"
    }
}

@Composable
fun LarpChessApp(vm: LarpChessViewModel = viewModel()) {
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val firebaseUser by vm.firebaseUser.collectAsStateWithLifecycle()
    val cloudProfile by vm.cloudProfile.collectAsStateWithLifecycle()
    val localGames by vm.localGames.collectAsStateWithLifecycle()
    val openMatches by vm.openMatches.collectAsStateWithLifecycle()
    val myMatches by vm.myMatches.collectAsStateWithLifecycle()
    val friendRequests by vm.friendRequests.collectAsStateWithLifecycle()
    val friendships by vm.friendships.collectAsStateWithLifecycle()
    val wallet by vm.wallet.collectAsStateWithLifecycle()
    val showAuthSheet by vm.showAuthSheet.collectAsStateWithLifecycle()
    val showUsernameDialog by vm.showUsernameDialog.collectAsStateWithLifecycle()
    val showSkillTierDialog by vm.showSkillTierDialog.collectAsStateWithLifecycle()
    val localAdminUnlocked by vm.localAdminUnlocked.collectAsStateWithLifecycle()
    val isCloudAdmin by vm.isCloudAdminState.collectAsStateWithLifecycle()

    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var route by remember { mutableStateOf<AppRoute>(AppRoute.Home) }
    var socialTab by remember { mutableStateOf(0) }
    var shopTab by remember { mutableStateOf(SHOP_PACKS) }
    val rankUpElo by vm.rankUpElo.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            vm.refreshAuthUser(auth.currentUser)
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        vm.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val isSignedIn = firebaseUser != null
    val isAdmin = isCloudAdmin || localAdminUnlocked
    // Admin accounts own everything; everyone else only what they bought in the shop.
    val ownsAll = isAdmin
    val shown = prefs.gated(wallet, ownsAll)
    val effectivePack = shown.activeStylePack
    val ownsCustomSounds = ownsAll || wallet.owns(Shop.CUSTOM_SOUND_ID)
    fun openShop(tab: Int) {
        shopTab = tab
        route = AppRoute.Store
    }
    val myElo = cloudProfile?.rapidRating?.toInt() ?: prefs.guestRapid
    val myTitle = cloudProfile?.rankTitle ?: ""

    LarpChessTheme(darkTheme = shown.darkMode, accent = shown.accentPalette) {
        val accent = MaterialTheme.colorScheme.primary
        val bgBrush = when (shown.wallpaperTheme) {
            WallpaperTheme.EMERALD_MESH -> Brush.verticalGradient(
                listOf(
                    if (prefs.darkMode) Color(0xFF0A140C) else MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.background
                )
            )
            WallpaperTheme.SKY_GLOW -> Brush.verticalGradient(
                listOf(
                    if (prefs.darkMode) Color(0xFF0E1D2B) else Color(0xFFE7F2FD),
                    MaterialTheme.colorScheme.background
                )
            )
            WallpaperTheme.CYBER_GRID -> Brush.verticalGradient(
                listOf(
                    if (prefs.darkMode) Color(0xFF170F26) else Color(0xFFF3EEFA),
                    MaterialTheme.colorScheme.background
                )
            )
            WallpaperTheme.OBSIDIAN -> Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
            )
        }

        val showNavChrome = route is AppRoute.Home ||
            route is AppRoute.PlayHub ||
            route is AppRoute.Store ||
            route is AppRoute.Stats ||
            route is AppRoute.Social ||
            route is AppRoute.Settings

        val navTabs = listOf(
            Triple(AppRoute.Home, strings.navHome, Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(AppRoute.PlayHub, strings.navPlay, Icons.Rounded.SmartToy to Icons.Outlined.SmartToy),
            Triple(AppRoute.Store, "Shop", Icons.Rounded.ShoppingCart to Icons.Outlined.ShoppingCart),
            Triple(AppRoute.Social, strings.navSocial, Icons.Rounded.Group to Icons.Outlined.Group),
            Triple(AppRoute.Settings, strings.navMore, Icons.Rounded.Menu to Icons.Outlined.Menu)
        )

        val creatorNavSpec = com.example.ui.screens.creatorHomeSpecFor(effectivePack)
        val isWittyCosmic = effectivePack == LarpStylePack.WITTY_ALIEN && shown.darkMode
        val navContainerColor = when {
            creatorNavSpec != null -> creatorNavSpec.navBg
            isWittyCosmic -> Color(0xFF0A0618)
            prefs.darkMode -> Color(0xFF101512)
            else -> MaterialTheme.colorScheme.surface
        }
        val navSelectedIconColor = creatorNavSpec?.navSelectedIcon ?: if (isWittyCosmic) Color(0xFFA855F7) else accent
        val navSelectedTextColor = creatorNavSpec?.navSelectedText ?: if (isWittyCosmic) Color(0xFFC084FC) else accent
        val navIndicatorColor = creatorNavSpec?.navIndicator ?: if (isWittyCosmic) Color(0xFF6B2CF5).copy(alpha = 0.28f) else accent.copy(alpha = 0.16f)
        val navUnselectedColor = creatorNavSpec?.navUnselected ?: if (isWittyCosmic) Color(0xFFC4BBD6) else MaterialTheme.colorScheme.onSurfaceVariant

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showNavChrome && !useRail) {
                        NavigationBar(
                            containerColor = navContainerColor,
                            tonalElevation = 0.dp
                        ) {
                            navTabs.forEach { (dest, label, icons) ->
                                val selected = route == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        vm.feedback.playEffect(com.example.ui.SfxType.CLICK, prefs.soundEnabled)
                                        if (dest == AppRoute.Store) shopTab = SHOP_PACKS
                                        route = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = navSelectedIconColor,
                                        selectedTextColor = navSelectedTextColor,
                                        indicatorColor = navIndicatorColor,
                                        unselectedIconColor = navUnselectedColor,
                                        unselectedTextColor = navUnselectedColor
                                    ),
                                    modifier = Modifier.testTag("nav_${dest::class.simpleName?.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showNavChrome && useRail) {
                        NavigationRail(
                            containerColor = navContainerColor
                        ) {
                            navTabs.forEach { (dest, label, icons) ->
                                val selected = route == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        vm.feedback.playEffect(com.example.ui.SfxType.CLICK, prefs.soundEnabled)
                                        route = dest
                                    },
                                    icon = { Icon(if (selected) icons.first else icons.second, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = navSelectedIconColor,
                                        selectedTextColor = navSelectedTextColor,
                                        indicatorColor = navIndicatorColor,
                                        unselectedIconColor = navUnselectedColor,
                                        unselectedTextColor = navUnselectedColor
                                    )
                                )
                            }
                        }
                    }

                    androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val r = route) {
                        AppRoute.Home -> if (effectivePack == LarpStylePack.NONE || effectivePack == LarpStylePack.LE_QUANG_LIEM) {
                            val signedIn = isSignedIn
                            val tierChosen = cloudProfile?.startingTierChosen ?: prefs.guestSkillTier.isNotBlank()
                            val wins = cloudProfile?.wins?.toInt() ?: prefs.localWins
                            val losses = cloudProfile?.losses?.toInt() ?: prefs.localLosses
                            val draws = cloudProfile?.draws?.toInt() ?: prefs.localDraws
                            val today = System.currentTimeMillis().let { (it + java.util.TimeZone.getDefault().getOffset(it)) / 86_400_000L }
                            SeasonMenuScreen(
                                isVi = strings.isVi,
                                name = vm.activeDisplayName(),
                                avatarRes = BotCatalog.findAvatarRes(shown.selectedAvatarId),
                                signedIn = signedIn,
                                elo = myElo,
                                stats = SeasonMenuStats(wins, wins + losses + draws, cloudProfile?.currentWinStreak?.toInt() ?: prefs.guestWinStreak),
                                wallet = wallet,
                                dailyReady = wallet.canClaimDaily(today),
                                liemTheme = effectivePack == LarpStylePack.LE_QUANG_LIEM,
                                actions = SeasonMenuActions(
                                    onPlay = { route = AppRoute.PlayHub },
                                    onLadder = { route = AppRoute.Ladder },
                                    onShop = { openShop(SHOP_PACKS) },
                                    onCurrency = { openShop(SHOP_EARN) },
                                    onEffects = { openShop(SHOP_EFFECTS) },
                                    onAvatar = { route = AppRoute.Avatars },
                                    onElo = { route = AppRoute.Stats },
                                    onPuzzles = { route = AppRoute.Puzzles(0) },
                                    onLessons = { route = AppRoute.Lessons() },
                                    onAnalysis = {
                                        val latest = localGames.firstOrNull()
                                        if (latest != null && latest.movesSan.isNotBlank()) {
                                            route = AppRoute.Analysis(
                                                latest.movesSan.split(" ").filter { it.isNotBlank() },
                                                latest.whiteName,
                                                latest.blackName
                                            )
                                        } else {
                                            route = AppRoute.Analysis(ChessContent.sampleReviewMoves, "LarpPlayer", "LarpBot")
                                        }
                                    },
                                    onSettings = { route = AppRoute.Settings },
                                    onProfile = { if (signedIn) vm.openUsernameDialog() else vm.openAuthSheet() },
                                    onDaily = { vm.claimDaily() },
                                    onChooseTier = if (tierChosen) null else ({ vm.openSkillTierDialog() })
                                ),
                                onUiSound = { vm.feedback.playEffect(com.example.ui.SfxType.CLICK, prefs.soundEnabled) }
                            )
                        } else {
                            HomeScreen(
                            strings = strings,
                            prefs = shown,
                            cloudProfile = cloudProfile,
                            isSignedIn = isSignedIn,
                            isAdmin = isAdmin,
                            onUiSound = { vm.feedback.playEffect(com.example.ui.SfxType.CLICK, prefs.soundEnabled) },
                            onPlayNow = { route = AppRoute.PlayHub },
                            onSignInClick = { vm.openAuthSheet() },
                            onProfileClick = { vm.openUsernameDialog() },
                            onOpenPuzzles = { route = AppRoute.Puzzles(0) },
                            onOpenAnalysis = {
                                val latest = localGames.firstOrNull()
                                if (latest != null && latest.movesSan.isNotBlank()) {
                                    route = AppRoute.Analysis(
                                        latest.movesSan.split(" ").filter { it.isNotBlank() },
                                        latest.whiteName,
                                        latest.blackName
                                    )
                                } else {
                                    route = AppRoute.Analysis(ChessContent.sampleReviewMoves, "LarpPlayer", "LarpBot")
                                }
                            },
                            onOpenLessons = { route = AppRoute.Lessons() },
                            onOpenStore = { openShop(SHOP_PACKS) },
                            onOpenSearch = { route = AppRoute.Social },
                            onOpenSettings = { route = AppRoute.Settings },
                            onOpenStats = { route = AppRoute.Stats }
                        )
                        }

                        AppRoute.PlayHub -> PlayHubScreen(
                            strings = strings,
                            isSignedIn = isSignedIn,
                            selectedBotId = prefs.selectedBotId,
                            onSelectBotId = vm::setSelectedBotId,
                            openMatches = openMatches,
                            myMatches = myMatches,
                            currentUid = firebaseUser?.uid,
                            elo = myElo,
                            onOpenLadder = { route = AppRoute.Ladder },
                            onStartAiGame = { botId, tc, white, key ->
                                route = AppRoute.LocalGame(true, 1, tc, white, key, botId)
                            },
                            onStartPassAndPlay = { tc, key ->
                                route = AppRoute.LocalGame(false, 0, tc, true, key, prefs.selectedBotId)
                            },
                            onCreateOnlineMatch = { tc, cb ->
                                scope.launch {
                                    val res = vm.firestoreRepo.createOnlineMatch(
                                        username = vm.activeDisplayName(),
                                        timeControlSec = tc,
                                        openLobby = true,
                                        playerElo = myElo,
                                        playerTitle = myTitle,
                                        playerIsAdmin = isAdmin
                                    )
                                    cb(res)
                                }
                            },
                            onJoinMatchByCode = { code, cb ->
                                scope.launch {
                                    val res = vm.firestoreRepo.joinOnlineMatchByCode(
                                        rawCode = code,
                                        username = vm.activeDisplayName(),
                                        playerElo = myElo,
                                        playerTitle = myTitle,
                                        playerIsAdmin = isAdmin
                                    )
                                    cb(res)
                                }
                            },
                            onJoinMatchById = { id, cb ->
                                scope.launch {
                                    val res = vm.firestoreRepo.joinOnlineMatchById(
                                        matchId = id,
                                        username = vm.activeDisplayName(),
                                        playerElo = myElo,
                                        playerTitle = myTitle,
                                        playerIsAdmin = isAdmin
                                    )
                                    cb(res)
                                }
                            },
                            onOpenExistingMatch = { id -> route = AppRoute.OnlineGame(id) },
                            onRequireSignIn = { vm.openAuthSheet() },
                            onShowMessage = { vm.postMessage(it) }
                        )

                        AppRoute.Ladder -> {
                            val uid = firebaseUser?.uid
                            // One read on entry: enough for the player's picture and leaderboard place.
                            val board by produceState(emptyList<com.example.data.PublicProfile>(), uid) {
                                if (uid != null) value = vm.firestoreRepo.fetchLeaderboard().getOrDefault(emptyList())
                            }
                            val place = board.indexOfFirst { it.userId == uid }
                            LadderScreen(
                                isVi = strings.isVi,
                                elo = myElo,
                                beaten = prefs.ladderWinsOf(uid),
                                playerName = vm.activeDisplayName(),
                                avatarB64 = board.getOrNull(place)?.avatarB64.orEmpty(),
                                leaderboardPlace = if (place >= 0) "#${place + 1}" else "—",
                                coachId = prefs.ladderCoachId,
                                onSelectCoach = vm::setLadderCoach,
                                onPlay = { botId ->
                                    route = AppRoute.LocalGame(true, 1, 600, true, "rapid", botId, ladder = true)
                                },
                                onOpenLeaderboard = {
                                    socialTab = 2
                                    route = AppRoute.Social
                                },
                                onOpenProgress = { route = AppRoute.Stats },
                                onBack = { route = AppRoute.PlayHub }
                            )
                        }

                        AppRoute.Stats -> StatsScreen(
                            strings = strings,
                            prefs = prefs,
                            cloudProfile = cloudProfile,
                            localGames = localGames,
                            onChooseSkillTier = vm::openSkillTierDialog,
                            onAnalyzeGame = { moves, w, b -> route = AppRoute.Analysis(moves, w, b) }
                        )

                        AppRoute.Social -> {
                            // Collected here so the once-a-minute refresh only runs while this screen is open.
                            val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) { socialTab = 0 }
                            SocialScreen(
                                initialTab = socialTab,
                            strings = strings,
                            isSignedIn = isSignedIn,
                            currentUid = firebaseUser?.uid ?: "",
                            leaderboard = leaderboard,
                            friendships = friendships,
                            friendRequests = friendRequests,
                            onSendFriendRequest = vm::sendFriendRequest,
                            onAcceptFriendRequest = vm::acceptFriendRequest,
                            onDeclineOrCancelRequest = vm::declineOrCancelFriendRequest,
                            onRemoveFriend = vm::removeFriend,
                            onChallengeOnline = { route = AppRoute.PlayHub },
                            loadProfile = { uid -> vm.firestoreRepo.getPublicProfile(uid).getOrNull() },
                            onSaveProfileCard = { caption, avatar -> vm.firestoreRepo.updateProfileCard(caption, avatar).isSuccess },
                            onRequireSignIn = { vm.openAuthSheet() }
                        )
                        }

                        AppRoute.Settings -> SettingsScreen(
                            strings = strings,
                            prefs = shown,
                            cloudProfile = cloudProfile,
                            isSignedIn = isSignedIn,
                            isAdmin = isAdmin,
                            hasPremiumAccess = ownsCustomSounds,
                            ownsPack = { ownsAll || wallet.ownsPack(it) },
                            onBack = { route = AppRoute.Home },
                            onSignIn = { vm.openAuthSheet() },
                            onSignOut = {
                                AccountAuthHelper.signOut(scope) {
                                    vm.refreshAuthUser(null)
                                    vm.postMessage(if (strings.isVi) "Đã đăng xuất" else "Signed out")
                                }
                            },
                            onOpenStore = { openShop(SHOP_PACKS) },
                            onOpenProfile = { vm.openUsernameDialog() },
                            onOpenStats = { route = AppRoute.Stats },
                            onOpenAdmin = { route = AppRoute.AdminConsole },
                            onSetLanguage = vm::setLanguage,
                            onSetDarkMode = vm::setDarkMode,
                            onSetSound = { enabled ->
                                vm.setSound(enabled)
                                if (enabled) vm.feedback.playEffect(com.example.ui.SfxType.NOTIFICATION, true)
                            },
                            onSetVibration = vm::setVibration,
                            onSetBoardTheme = vm::setBoardTheme,
                            onSetPieceStyle = vm::setPieceStyle,
                            onSetMoveAnimations = vm::setMoveAnimations,
                            onSetShowLegalMoves = vm::setShowLegalMoves,
                            onSetThinkTime = vm::setThinkTime,
                            onSetWallpaper = vm::setWallpaper,
                            onSetAccent = vm::setAccent,
                            onSetNotifications = vm::setNotifications,
                            onSelectAvatarId = vm::setSelectedAvatarId,
                            onOpenStylePack = { pack -> route = AppRoute.StylePack(pack) },
                            onImportMoveSound = vm::importCustomMoveSound,
                            onClearMoveSound = vm::clearCustomMoveSound,
                            onImportWinSound = vm::importCustomWinSound,
                            onClearWinSound = vm::clearCustomWinSound,
                            onImportCustomIcon = vm::importCustomIcon,
                            onClearCustomIcon = vm::clearCustomIcon,
                            onUnlockSecretAdmin = vm::unlockSecretAdmin,
                            onLockLocalAdmin = vm::lockLocalAdmin,
                            currentAuthEmail = firebaseUser?.email ?: "",
                            isEmailVerified = firebaseUser?.isEmailVerified == true,
                            onLinkRecoveryEmail = vm::linkRecoveryEmail,
                            onRefreshRecoveryEmail = vm::refreshRecoveryEmailStatus,
                            onSendResetEmail = vm::sendPasswordResetEmail,
                            feedback = vm.feedback
                        )

                        is AppRoute.LocalGame -> LocalGameScreen(
                            strings = strings,
                            prefs = shown,
                            playerName = vm.activeDisplayName(),
                            vsAi = r.vsAi,
                            difficultyIdx = r.difficultyIndex,
                            botId = r.botId,
                            timeControlSec = r.timeControlSec,
                            playerIsWhite = r.playerIsWhite,
                            timeControlKey = r.timeControlKey,
                            feedback = vm.feedback,
                            activeStylePack = effectivePack,
                            allowCustomSounds = ownsCustomSounds,
                            onSelectCoachId = { id -> if (r.ladder) vm.setLadderCoach(id) else vm.setSelectedCoachId(id) },
                            onSetCoachEnabled = vm::setCoachEnabled,
                            onBack = { route = if (r.ladder) AppRoute.Ladder else AppRoute.PlayHub },
                            isLadder = r.ladder,
                            onAnalyzeGame = { moves, w, b -> route = AppRoute.Analysis(moves, w, b) },
                            onGameFinished = { mode, w, b, result, tcLabel, tcKey, outcome, movesSan, finalFen, onEloSettled ->
                                scope.launch {
                                    val analysis = withContext(Dispatchers.Default) {
                                        if (movesSan.isBlank()) null
                                        else ChessAiAndAnalyzer.analyzeMovesSan(movesSan.split(" "))
                                    }
                                    vm.recordFinishedLocalGame(
                                        mode = mode,
                                        whiteName = w,
                                        blackName = b,
                                        result = result,
                                        timeControlLabel = tcLabel,
                                        timeControlKey = tcKey,
                                        outcomeForUser = outcome,
                                        movesSan = movesSan,
                                        finalFen = finalFen,
                                        analysis = analysis,
                                        vsAi = r.vsAi,
                                        botId = r.botId,
                                        ladder = r.ladder,
                                        onEloSettled = onEloSettled
                                    )
                                }
                            }
                        )

                        is AppRoute.OnlineGame -> OnlineGameScreen(
                            matchId = r.matchId,
                            currentUid = firebaseUser?.uid ?: "",
                            strings = strings,
                            prefs = shown,
                            activeStylePack = effectivePack,
                            allowCustomSounds = ownsCustomSounds,
                            repo = vm.firestoreRepo,
                            feedback = vm.feedback,
                            onMatchFinished = vm::settleOnlineMatchIfNeeded,
                            onBack = { route = AppRoute.PlayHub },
                            onShowMessage = vm::postMessage
                        )

                        is AppRoute.Puzzles -> PuzzlesScreen(
                            startIndex = r.startIndex,
                            strings = strings,
                            prefs = shown,
                            feedback = vm.feedback,
                            onSelectCoachId = vm::setSelectedCoachId,
                            onPuzzleSolved = vm::recordPuzzleSolved,
                            onBack = { route = AppRoute.Home }
                        )

                        is AppRoute.Lessons -> LessonsScreen(
                            strings = strings,
                            prefs = shown,
                            feedback = vm.feedback,
                            onSelectCoachId = vm::setSelectedCoachId,
                            onLessonCompleted = vm::recordLessonCompleted,
                            onBack = { route = AppRoute.Home }
                        )

                        is AppRoute.Analysis -> AnalysisScreen(
                            movesSan = r.movesSan,
                            whiteName = r.whiteName,
                            blackName = r.blackName,
                            strings = strings,
                            prefs = shown,
                            activeStylePack = effectivePack,
                            feedback = vm.feedback,
                            onSelectCoachId = vm::setSelectedCoachId,
                            onBack = { route = AppRoute.Home }
                        )

                        AppRoute.Store -> ShopScreen(
                            isVi = strings.isVi,
                            prefs = shown,
                            wallet = wallet,
                            ownsAll = ownsAll,
                            initialTab = shopTab,
                            actions = ShopActions(
                                onBuy = { vm.buy(it) },
                                onEquip = { vm.equipAvatar(it) },
                                onOpenPack = { route = AppRoute.StylePack(it.pack) },
                                onUseBoard = { vm.setBoardTheme(it) },
                                onUsePiece = { vm.setPieceStyle(it) },
                                onUseWallpaper = { vm.setWallpaper(it) },
                                onOpenSettings = { route = AppRoute.Settings },
                                onDaily = { vm.claimDaily() },
                                onPlayLadder = { route = AppRoute.Ladder },
                                onBack = { route = AppRoute.Home }
                            )
                        )

                        AppRoute.Avatars -> AvatarScreen(
                            isVi = strings.isVi,
                            wallet = wallet,
                            ownsAll = ownsAll,
                            selectedId = shown.selectedAvatarId,
                            onConfirm = {
                                vm.equipAvatar(it)
                                route = AppRoute.Home
                            },
                            onMore = { openShop(SHOP_AVATARS) },
                            onBack = { route = AppRoute.Home }
                        )

                        AppRoute.AdminConsole -> AdminConsoleScreen(
                            strings = strings,
                            isAdmin = isAdmin,
                            isCloudAdmin = isCloudAdmin,
                            isLocalAdminUnlocked = localAdminUnlocked,
                            repo = vm.firestoreRepo,
                            onRequireSignIn = { vm.openAuthSheet() },
                            onLockAdmin = {
                                vm.lockLocalAdmin()
                                route = AppRoute.Settings
                            },
                            onShowMessage = vm::postMessage,
                            onBack = { route = AppRoute.Settings }
                        )

                        is AppRoute.StylePack -> StylePackScreen(
                            pack = r.pack,
                            strings = strings,
                            prefs = shown,
                            hasAccess = ownsAll || wallet.ownsPack(r.pack),
                            price = Shop.packOf(r.pack)?.item?.priceNow() ?: 0,
                            feedback = vm.feedback,
                            onTogglePack = { enable ->
                                vm.feedback.playEffect(
                                    if (enable) com.example.ui.SfxType.GAME_START else com.example.ui.SfxType.CLICK,
                                    prefs.soundEnabled
                                )
                                vm.setActiveStylePack(if (enable) r.pack else com.example.data.LarpStylePack.NONE)
                            },
                            onBuy = { Shop.packOf(r.pack)?.let { vm.buy(it.item) } },
                            onUpdateMenu = { vm.updatePackOption(r.pack, menu = it) },
                            onUpdatePiece = { vm.updatePackOption(r.pack, piece = it) },
                            onUpdateBoard = { vm.updatePackOption(r.pack, board = it) },
                            onUpdateBg = { vm.updatePackOption(r.pack, bg = it) },
                            onUpdateSound = { vm.updatePackOption(r.pack, sound = it) },
                            onResetPack = { vm.resetPack(r.pack) },
                            onBack = { openShop(SHOP_PACKS) }
                        )
                    }
                    }
                }
            }

            rankUpElo?.let { elo ->
                LaunchedEffect(elo) { vm.feedback.playEffect(com.example.ui.SfxType.BRILLIANT, prefs.soundEnabled, prefs.vibrationEnabled) }
                RankUpOverlay(elo, strings.isVi, vm::dismissRankUp)
            }

            if (showAuthSheet) {
                AuthBottomSheet(
                    strings = strings,
                    onDismiss = { vm.dismissAuthSheet() },
                    onAuthSuccess = {
                        vm.dismissAuthSheet()
                        vm.refreshAuthUser(Firebase.auth.currentUser)
                        vm.postMessage(if (strings.isVi) "Đăng nhập thành công!" else "Signed in!")
                    }
                )
            }

            if (showUsernameDialog) {
                UsernameDialog(
                    strings = strings,
                    currentUsername = cloudProfile?.username ?: vm.activeDisplayName(),
                    onSave = { desired, onErr ->
                        vm.updateUsername(desired, onSuccess = {}, onError = onErr)
                    },
                    onDismiss = { vm.dismissUsernameDialog() }
                )
            }

            if (showSkillTierDialog) {
                SkillTierPickerDialog(
                    isVi = strings.isVi,
                    onSelect = vm::selectStartingSkillTier,
                    onDismiss = vm::dismissSkillTierDialog
                )
            }
        }
    }
}
