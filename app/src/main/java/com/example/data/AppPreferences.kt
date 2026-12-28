package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "larpchess_prefs")

enum class AppLanguage(val code: String, val displayLabel: String) {
    ENGLISH("en", "English"),
    VIETNAMESE("vi", "Tiếng Việt")
}

enum class AccentPalette(val key: String, val labelEn: String, val labelVi: String) {
    GREEN("green", "Neon Green", "Xanh neon"),
    BLUE("blue", "Electric Blue", "Xanh dương"),
    PURPLE("purple", "Royal Purple", "Tím"),
    SLATE("slate", "Obsidian Slate", "Xám đá"),
    GOLD("gold", "Champ Gold", "Vàng")
}

enum class BoardTheme(val key: String, val labelEn: String, val labelVi: String, val proOnly: Boolean) {
    CLASSIC("classic", "Classic", "Mặc định", false),
    WOOD("wood", "Walnut Wood", "Gỗ óc chó", false),
    OCEAN("ocean", "Deep Ocean", "Đại dương", true),
    MIDNIGHT("midnight", "Midnight Neon", "Neon đêm", true),
    TOURNAMENT("tournament", "Emerald Pro", "Ngọc lục bảo", true)
}

enum class PieceStyle(val key: String, val labelEn: String, val labelVi: String, val proOnly: Boolean) {
    CLASSIC("classic", "Classic", "Classic", false),
    MODERN("modern", "Neo Glow", "Neo Glow", true),
    ROYAL("royal", "Royal", "Hoàng gia", true)
}

enum class WallpaperTheme(val key: String, val labelEn: String, val labelVi: String, val proOnly: Boolean) {
    OBSIDIAN("obsidian", "Obsidian", "Tối giản", false),
    EMERALD_MESH("emerald", "Emerald Arena", "Đấu trường xanh", false),
    SKY_GLOW("sky", "Cloud Glow", "Bầu trời mây", true),
    CYBER_GRID("cyber", "Cyber Grid", "Lưới Cyber", true)
}

enum class LarpStylePack(
    val key: String,
    val labelEn: String,
    val labelVi: String,
    val coachId: String
) {
    NONE("none", "Default", "Mặc định", "danny"),
    WITTY_ALIEN("witty_alien", "Witty Aliens Mode", "Chế độ Witty Aliens", "witty_alien"),
    BOBBY_FISCHER("bobby_fischer", "Bobby Fischer Mode", "Chế độ Bobby Fischer", "bobby_fischer"),
    LEVY_ROZMAN("levy_rozman", "Levy Rozman Mode", "Chế độ Levy Rozman", "levy_rozman"),
    HIKARU_NAKAMURA("hikaru_nakamura", "Hikaru Style", "Chế độ Hikaru", "hikaru"),
    MAGNUS_CARLSEN("magnus_carlsen", "Magnus Carlsen Style", "Chế độ Magnus Carlsen", "magnus_carlsen"),
    LE_QUANG_LIEM("le_quang_liem", "Lê Quang Liêm Pack", "Gói Lê Quang Liêm", "le_quang_liem")
}

data class AppPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val darkMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val moveAnimations: Boolean = true,
    val showLegalMoves: Boolean = true,
    val thinkTimeSeconds: Int = 10,
    val boardTheme: BoardTheme = BoardTheme.CLASSIC,
    val pieceStyle: PieceStyle = PieceStyle.CLASSIC,
    val wallpaperTheme: WallpaperTheme = WallpaperTheme.EMERALD_MESH,
    val accentPalette: AccentPalette = AccentPalette.GREEN,
    val notificationsEnabled: Boolean = true,
    val guestUsername: String = "Guest",
    val guestRapid: Int = 1200,
    /** Entries are "<owner>:<botId>", owner being the account uid or "guest". */
    val ladderBeaten: Set<String> = emptySet(),
    val ladderCoachId: String = "pack_botcoach",
    val guestBlitz: Int = 1000,
    val guestBullet: Int = 900,
    val guestPuzzleRating: Int = 850,
    val guestPuzzleStreak: Int = 0,
    val solvedPuzzleIds: Set<String> = emptySet(),
    val completedLessonIds: Set<String> = emptySet(),
    val localGamesPlayed: Int = 0,
    val localWins: Int = 0,
    val localLosses: Int = 0,
    val localDraws: Int = 0,
    val lastPuzzleDateEpochDay: Long = 0L,
    val selectedBotId: String = "level_6",
    val selectedCoachId: String = "danny",
    val coachEnabled: Boolean = true,
    val selectedAvatarId: String = "",
    // Larp Style Packs (mutually exclusive)
    val activeStylePack: LarpStylePack = LarpStylePack.NONE,
    val wittyMenuStyle: Int = 0,
    val wittyPieceStyle: Int = 0,
    val wittyBoardStyle: Int = 0,
    val wittyBgStyle: Int = 0,
    val wittySoundEnabled: Boolean = true,
    val fischerMenuStyle: Int = 0,
    val fischerPieceStyle: Int = 0,
    val fischerBoardStyle: Int = 0,
    val fischerBgStyle: Int = 0,
    val fischerSoundEnabled: Boolean = true,
    val levyMenuStyle: Int = 0,
    val levyPieceStyle: Int = 0,
    val levyBoardStyle: Int = 0,
    val levyBgStyle: Int = 0,
    val levySoundEnabled: Boolean = true,
    val hikaruMenuStyle: Int = 0,
    val hikaruPieceStyle: Int = 0,
    val hikaruBoardStyle: Int = 0,
    val hikaruBgStyle: Int = 0,
    val hikaruSoundEnabled: Boolean = false,
    val magnusMenuStyle: Int = 0,
    val magnusPieceStyle: Int = 0,
    val magnusBoardStyle: Int = 0,
    val magnusBgStyle: Int = 0,
    val magnusSoundEnabled: Boolean = false,
    // Custom uploaded media paths inside app-private filesDir
    val customMoveSoundPath: String = "",
    val customWinSoundPath: String = "",
    val customIconPath: String = "",
    // Online ranked match settlement guard
    val settledOnlineMatchIds: Set<String> = emptySet(),
    val guestSkillTier: String = "",
    val guestOnlineGames: Int = 0,
    val guestPeakRapid: Int = 700,
    val guestWinStreak: Int = 0,
    val guestBestWinStreak: Int = 0,
    val guestLastEloDelta: Int = 0
) {
    /** Everything sold in the shop falls back to the free default until it is owned. */
    fun gated(wallet: Wallet, ownsAll: Boolean): AppPreferences {
        fun owns(id: String) = ownsAll || wallet.owns(id)
        val avatar = Shop.avatarById(selectedAvatarId)
        return copy(
            activeStylePack = if (ownsAll || wallet.ownsPack(activeStylePack)) activeStylePack else LarpStylePack.NONE,
            boardTheme = if (!boardTheme.proOnly || owns(Shop.boardId(boardTheme))) boardTheme else BoardTheme.CLASSIC,
            pieceStyle = if (!pieceStyle.proOnly || owns(Shop.pieceId(pieceStyle))) pieceStyle else PieceStyle.CLASSIC,
            wallpaperTheme = if (!wallpaperTheme.proOnly || owns(Shop.wallpaperId(wallpaperTheme))) wallpaperTheme else WallpaperTheme.EMERALD_MESH,
            selectedAvatarId = if (avatar == null || ownsAll || wallet.ownsAvatar(avatar)) selectedAvatarId else "",
            customMoveSoundPath = if (owns(Shop.CUSTOM_SOUND_ID)) customMoveSoundPath else "",
            customWinSoundPath = if (owns(Shop.CUSTOM_SOUND_ID)) customWinSoundPath else ""
        )
    }

    fun isPackSoundOn(pack: LarpStylePack): Boolean = when (pack) {
        LarpStylePack.WITTY_ALIEN -> wittySoundEnabled
        LarpStylePack.BOBBY_FISCHER -> fischerSoundEnabled
        LarpStylePack.LEVY_ROZMAN -> levySoundEnabled
        LarpStylePack.HIKARU_NAKAMURA -> hikaruSoundEnabled
        LarpStylePack.MAGNUS_CARLSEN -> magnusSoundEnabled
        LarpStylePack.LE_QUANG_LIEM, LarpStylePack.NONE -> soundEnabled
    }
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SOUND = booleanPreferencesKey("sound")
        val VIBRATION = booleanPreferencesKey("vibration")
        val MOVE_ANIM = booleanPreferencesKey("move_anim")
        val LEGAL_MOVES = booleanPreferencesKey("legal_moves")
        val THINK_TIME = intPreferencesKey("think_time")
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val PIECE_STYLE = stringPreferencesKey("piece_style")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val ACCENT = stringPreferencesKey("accent")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val GUEST_NAME = stringPreferencesKey("guest_name")
        val GUEST_RAPID = intPreferencesKey("guest_rapid")
        val GUEST_BLITZ = intPreferencesKey("guest_blitz")
        val GUEST_BULLET = intPreferencesKey("guest_bullet")
        val GUEST_PUZZLE = intPreferencesKey("guest_puzzle")
        val GUEST_STREAK = intPreferencesKey("guest_streak")
        val SOLVED_PUZZLES = stringSetPreferencesKey("solved_puzzles")
        val LADDER_BEATEN = stringSetPreferencesKey("ladder_beaten")
        val LADDER_COACH = stringPreferencesKey("ladder_coach_id")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val WINS = intPreferencesKey("wins")
        val LOSSES = intPreferencesKey("losses")
        val DRAWS = intPreferencesKey("draws")
        val LAST_PUZZLE_DAY = longPreferencesKey("last_puzzle_day")
        val SELECTED_BOT_ID = stringPreferencesKey("selected_bot_id")
        val SELECTED_COACH_ID = stringPreferencesKey("selected_coach_id")
        val COACH_ENABLED = booleanPreferencesKey("coach_enabled")
        val SELECTED_AVATAR_ID = stringPreferencesKey("selected_avatar_id")

        val ACTIVE_STYLE_PACK = stringPreferencesKey("active_style_pack")
        val WITTY_MENU = intPreferencesKey("witty_menu")
        val WITTY_PIECE = intPreferencesKey("witty_piece")
        val WITTY_BOARD = intPreferencesKey("witty_board")
        val WITTY_BG = intPreferencesKey("witty_bg")
        val WITTY_SOUND = booleanPreferencesKey("witty_sound")
        val FISCHER_MENU = intPreferencesKey("fischer_menu")
        val FISCHER_PIECE = intPreferencesKey("fischer_piece")
        val FISCHER_BOARD = intPreferencesKey("fischer_board")
        val FISCHER_BG = intPreferencesKey("fischer_bg")
        val FISCHER_SOUND = booleanPreferencesKey("fischer_sound")
        val LEVY_MENU = intPreferencesKey("levy_menu")
        val LEVY_PIECE = intPreferencesKey("levy_piece")
        val LEVY_BOARD = intPreferencesKey("levy_board")
        val LEVY_BG = intPreferencesKey("levy_bg")
        val LEVY_SOUND = booleanPreferencesKey("levy_sound")
        val HIKARU_MENU = intPreferencesKey("hikaru_menu")
        val HIKARU_PIECE = intPreferencesKey("hikaru_piece")
        val HIKARU_BOARD = intPreferencesKey("hikaru_board")
        val HIKARU_BG = intPreferencesKey("hikaru_bg")
        val HIKARU_SOUND = booleanPreferencesKey("hikaru_sound")
        val MAGNUS_MENU = intPreferencesKey("magnus_menu")
        val MAGNUS_PIECE = intPreferencesKey("magnus_piece")
        val MAGNUS_BOARD = intPreferencesKey("magnus_board")
        val MAGNUS_BG = intPreferencesKey("magnus_bg")
        val MAGNUS_SOUND = booleanPreferencesKey("magnus_sound")

        val CUSTOM_MOVE_SOUND = stringPreferencesKey("custom_move_sound")
        val CUSTOM_WIN_SOUND = stringPreferencesKey("custom_win_sound")
        val CUSTOM_ICON = stringPreferencesKey("custom_icon")

        val SETTLED_ONLINE_MATCHES = stringSetPreferencesKey("settled_online_matches")
        val GUEST_SKILL_TIER = stringPreferencesKey("guest_skill_tier")
        val GUEST_ONLINE_GAMES = intPreferencesKey("guest_online_games")
        val GUEST_PEAK_RAPID = intPreferencesKey("guest_peak_rapid")
        val GUEST_WIN_STREAK = intPreferencesKey("guest_win_streak")
        val GUEST_BEST_WIN_STREAK = intPreferencesKey("guest_best_win_streak")
        val GUEST_LAST_ELO_DELTA = intPreferencesKey("guest_last_elo_delta")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { p ->
        AppPreferences(
            language = AppLanguage.entries.firstOrNull { it.code == p[Keys.LANGUAGE] } ?: AppLanguage.ENGLISH,
            darkMode = p[Keys.DARK_MODE] ?: true,
            soundEnabled = p[Keys.SOUND] ?: true,
            vibrationEnabled = p[Keys.VIBRATION] ?: true,
            moveAnimations = p[Keys.MOVE_ANIM] ?: true,
            showLegalMoves = p[Keys.LEGAL_MOVES] ?: true,
            thinkTimeSeconds = p[Keys.THINK_TIME] ?: 10,
            boardTheme = BoardTheme.entries.firstOrNull { it.key == p[Keys.BOARD_THEME] } ?: BoardTheme.CLASSIC,
            pieceStyle = PieceStyle.entries.firstOrNull { it.key == p[Keys.PIECE_STYLE] } ?: PieceStyle.CLASSIC,
            wallpaperTheme = WallpaperTheme.entries.firstOrNull { it.key == p[Keys.WALLPAPER] } ?: WallpaperTheme.EMERALD_MESH,
            accentPalette = AccentPalette.entries.firstOrNull { it.key == p[Keys.ACCENT] } ?: AccentPalette.GREEN,
            notificationsEnabled = p[Keys.NOTIFICATIONS] ?: true,
            guestUsername = p[Keys.GUEST_NAME] ?: "Guest",
            guestRapid = p[Keys.GUEST_RAPID] ?: 700,
            ladderBeaten = p[Keys.LADDER_BEATEN] ?: emptySet(),
            ladderCoachId = p[Keys.LADDER_COACH] ?: "pack_botcoach",
            guestBlitz = p[Keys.GUEST_BLITZ] ?: 700,
            guestBullet = p[Keys.GUEST_BULLET] ?: 700,
            guestPuzzleRating = p[Keys.GUEST_PUZZLE] ?: 850,
            guestPuzzleStreak = p[Keys.GUEST_STREAK] ?: 0,
            solvedPuzzleIds = p[Keys.SOLVED_PUZZLES] ?: emptySet(),
            completedLessonIds = p[Keys.COMPLETED_LESSONS] ?: emptySet(),
            localGamesPlayed = p[Keys.GAMES_PLAYED] ?: 0,
            localWins = p[Keys.WINS] ?: 0,
            localLosses = p[Keys.LOSSES] ?: 0,
            localDraws = p[Keys.DRAWS] ?: 0,
            lastPuzzleDateEpochDay = p[Keys.LAST_PUZZLE_DAY] ?: 0L,
            selectedBotId = p[Keys.SELECTED_BOT_ID] ?: "level_6",
            selectedCoachId = p[Keys.SELECTED_COACH_ID] ?: "danny",
            coachEnabled = p[Keys.COACH_ENABLED] ?: true,
            selectedAvatarId = p[Keys.SELECTED_AVATAR_ID] ?: "",
            activeStylePack = LarpStylePack.entries.firstOrNull { it.key == p[Keys.ACTIVE_STYLE_PACK] } ?: LarpStylePack.NONE,
            wittyMenuStyle = p[Keys.WITTY_MENU] ?: 0,
            wittyPieceStyle = p[Keys.WITTY_PIECE] ?: 0,
            wittyBoardStyle = p[Keys.WITTY_BOARD] ?: 0,
            wittyBgStyle = p[Keys.WITTY_BG] ?: 0,
            wittySoundEnabled = p[Keys.WITTY_SOUND] ?: true,
            fischerMenuStyle = p[Keys.FISCHER_MENU] ?: 0,
            fischerPieceStyle = p[Keys.FISCHER_PIECE] ?: 0,
            fischerBoardStyle = p[Keys.FISCHER_BOARD] ?: 0,
            fischerBgStyle = p[Keys.FISCHER_BG] ?: 0,
            fischerSoundEnabled = p[Keys.FISCHER_SOUND] ?: true,
            levyMenuStyle = p[Keys.LEVY_MENU] ?: 0,
            levyPieceStyle = p[Keys.LEVY_PIECE] ?: 0,
            levyBoardStyle = p[Keys.LEVY_BOARD] ?: 0,
            levyBgStyle = p[Keys.LEVY_BG] ?: 0,
            levySoundEnabled = p[Keys.LEVY_SOUND] ?: true,
            hikaruMenuStyle = p[Keys.HIKARU_MENU] ?: 0,
            hikaruPieceStyle = p[Keys.HIKARU_PIECE] ?: 0,
            hikaruBoardStyle = p[Keys.HIKARU_BOARD] ?: 0,
            hikaruBgStyle = p[Keys.HIKARU_BG] ?: 0,
            hikaruSoundEnabled = p[Keys.HIKARU_SOUND] ?: false,
            magnusMenuStyle = p[Keys.MAGNUS_MENU] ?: 0,
            magnusPieceStyle = p[Keys.MAGNUS_PIECE] ?: 0,
            magnusBoardStyle = p[Keys.MAGNUS_BOARD] ?: 0,
            magnusBgStyle = p[Keys.MAGNUS_BG] ?: 0,
            magnusSoundEnabled = p[Keys.MAGNUS_SOUND] ?: false,
            customMoveSoundPath = p[Keys.CUSTOM_MOVE_SOUND] ?: "",
            customWinSoundPath = p[Keys.CUSTOM_WIN_SOUND] ?: "",
            customIconPath = p[Keys.CUSTOM_ICON] ?: "",
            settledOnlineMatchIds = p[Keys.SETTLED_ONLINE_MATCHES] ?: emptySet(),
            guestSkillTier = p[Keys.GUEST_SKILL_TIER] ?: "",
            guestOnlineGames = p[Keys.GUEST_ONLINE_GAMES] ?: 0,
            guestPeakRapid = p[Keys.GUEST_PEAK_RAPID] ?: 700,
            guestWinStreak = p[Keys.GUEST_WIN_STREAK] ?: 0,
            guestBestWinStreak = p[Keys.GUEST_BEST_WIN_STREAK] ?: 0,
            guestLastEloDelta = p[Keys.GUEST_LAST_ELO_DELTA] ?: 0
        )
    }

    suspend fun setLanguage(lang: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    suspend fun setDarkMode(dark: Boolean) = context.dataStore.edit { it[Keys.DARK_MODE] = dark }
    suspend fun setSound(enabled: Boolean) = context.dataStore.edit { it[Keys.SOUND] = enabled }
    suspend fun setVibration(enabled: Boolean) = context.dataStore.edit { it[Keys.VIBRATION] = enabled }
    suspend fun setMoveAnimations(enabled: Boolean) = context.dataStore.edit { it[Keys.MOVE_ANIM] = enabled }
    suspend fun setShowLegalMoves(enabled: Boolean) = context.dataStore.edit { it[Keys.LEGAL_MOVES] = enabled }
    suspend fun setThinkTime(seconds: Int) = context.dataStore.edit { it[Keys.THINK_TIME] = seconds }
    suspend fun setBoardTheme(theme: BoardTheme) = context.dataStore.edit { it[Keys.BOARD_THEME] = theme.key }
    suspend fun setPieceStyle(style: PieceStyle) = context.dataStore.edit { it[Keys.PIECE_STYLE] = style.key }
    suspend fun setWallpaper(theme: WallpaperTheme) = context.dataStore.edit { it[Keys.WALLPAPER] = theme.key }
    suspend fun setAccent(accent: AccentPalette) = context.dataStore.edit { it[Keys.ACCENT] = accent.key }
    suspend fun setNotifications(enabled: Boolean) = context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    suspend fun setGuestName(name: String) = context.dataStore.edit { it[Keys.GUEST_NAME] = name }
    suspend fun setSelectedBotId(botId: String) = context.dataStore.edit { it[Keys.SELECTED_BOT_ID] = botId }
    suspend fun setSelectedCoachId(coachId: String) = context.dataStore.edit { it[Keys.SELECTED_COACH_ID] = coachId }
    suspend fun setCoachEnabled(enabled: Boolean) = context.dataStore.edit { it[Keys.COACH_ENABLED] = enabled }
    suspend fun setSelectedAvatarId(avatarId: String) = context.dataStore.edit { it[Keys.SELECTED_AVATAR_ID] = avatarId }

    suspend fun setActiveStylePack(pack: LarpStylePack) = context.dataStore.edit { p ->
        p[Keys.ACTIVE_STYLE_PACK] = pack.key
        if (pack != LarpStylePack.NONE) {
            p[Keys.COACH_ENABLED] = true
            p[Keys.SELECTED_COACH_ID] = pack.coachId
        }
    }

    suspend fun updatePackOption(
        pack: LarpStylePack,
        menu: Int? = null,
        piece: Int? = null,
        board: Int? = null,
        bg: Int? = null,
        sound: Boolean? = null
    ) = context.dataStore.edit { p ->
        when (pack) {
            LarpStylePack.WITTY_ALIEN -> {
                menu?.let { p[Keys.WITTY_MENU] = it }
                piece?.let { p[Keys.WITTY_PIECE] = it }
                board?.let { p[Keys.WITTY_BOARD] = it }
                bg?.let { p[Keys.WITTY_BG] = it }
                sound?.let { p[Keys.WITTY_SOUND] = it }
            }
            LarpStylePack.BOBBY_FISCHER -> {
                menu?.let { p[Keys.FISCHER_MENU] = it }
                piece?.let { p[Keys.FISCHER_PIECE] = it }
                board?.let { p[Keys.FISCHER_BOARD] = it }
                bg?.let { p[Keys.FISCHER_BG] = it }
                sound?.let { p[Keys.FISCHER_SOUND] = it }
            }
            LarpStylePack.LEVY_ROZMAN -> {
                menu?.let { p[Keys.LEVY_MENU] = it }
                piece?.let { p[Keys.LEVY_PIECE] = it }
                board?.let { p[Keys.LEVY_BOARD] = it }
                bg?.let { p[Keys.LEVY_BG] = it }
                sound?.let { p[Keys.LEVY_SOUND] = it }
            }
            LarpStylePack.HIKARU_NAKAMURA -> {
                menu?.let { p[Keys.HIKARU_MENU] = it }
                piece?.let { p[Keys.HIKARU_PIECE] = it }
                board?.let { p[Keys.HIKARU_BOARD] = it }
                bg?.let { p[Keys.HIKARU_BG] = it }
                sound?.let { p[Keys.HIKARU_SOUND] = it }
            }
            LarpStylePack.MAGNUS_CARLSEN -> {
                menu?.let { p[Keys.MAGNUS_MENU] = it }
                piece?.let { p[Keys.MAGNUS_PIECE] = it }
                board?.let { p[Keys.MAGNUS_BOARD] = it }
                bg?.let { p[Keys.MAGNUS_BG] = it }
                sound?.let { p[Keys.MAGNUS_SOUND] = it }
            }
            LarpStylePack.LE_QUANG_LIEM, LarpStylePack.NONE -> Unit
        }
    }

    suspend fun resetPack(pack: LarpStylePack) = context.dataStore.edit { p ->
        if (p[Keys.ACTIVE_STYLE_PACK] == pack.key) {
            p[Keys.ACTIVE_STYLE_PACK] = LarpStylePack.NONE.key
            p[Keys.SELECTED_COACH_ID] = "danny"
        }
        when (pack) {
            LarpStylePack.WITTY_ALIEN -> {
                p[Keys.WITTY_MENU] = 0; p[Keys.WITTY_PIECE] = 0; p[Keys.WITTY_BOARD] = 0; p[Keys.WITTY_BG] = 0; p[Keys.WITTY_SOUND] = true
            }
            LarpStylePack.BOBBY_FISCHER -> {
                p[Keys.FISCHER_MENU] = 0; p[Keys.FISCHER_PIECE] = 0; p[Keys.FISCHER_BOARD] = 0; p[Keys.FISCHER_BG] = 0; p[Keys.FISCHER_SOUND] = true
            }
            LarpStylePack.LEVY_ROZMAN -> {
                p[Keys.LEVY_MENU] = 0; p[Keys.LEVY_PIECE] = 0; p[Keys.LEVY_BOARD] = 0; p[Keys.LEVY_BG] = 0; p[Keys.LEVY_SOUND] = true
            }
            LarpStylePack.HIKARU_NAKAMURA -> {
                p[Keys.HIKARU_MENU] = 0; p[Keys.HIKARU_PIECE] = 0; p[Keys.HIKARU_BOARD] = 0; p[Keys.HIKARU_BG] = 0; p[Keys.HIKARU_SOUND] = false
            }
            LarpStylePack.MAGNUS_CARLSEN -> {
                p[Keys.MAGNUS_MENU] = 0; p[Keys.MAGNUS_PIECE] = 0; p[Keys.MAGNUS_BOARD] = 0; p[Keys.MAGNUS_BG] = 0; p[Keys.MAGNUS_SOUND] = false
            }
            LarpStylePack.LE_QUANG_LIEM, LarpStylePack.NONE -> Unit
        }
    }

    suspend fun setCustomMoveSoundPath(path: String) = context.dataStore.edit { it[Keys.CUSTOM_MOVE_SOUND] = path }
    suspend fun setCustomWinSoundPath(path: String) = context.dataStore.edit { it[Keys.CUSTOM_WIN_SOUND] = path }
    suspend fun setCustomIconPath(path: String) = context.dataStore.edit { it[Keys.CUSTOM_ICON] = path }

    suspend fun markOnlineMatchSettled(matchId: String, newElo: Int, delta: Int, onlineGames: Int, winStreak: Int, bestStreak: Int) = context.dataStore.edit { p ->
        p[Keys.SETTLED_ONLINE_MATCHES] = (p[Keys.SETTLED_ONLINE_MATCHES] ?: emptySet()) + matchId
        p[Keys.GUEST_RAPID] = newElo
        p[Keys.GUEST_LAST_ELO_DELTA] = delta
        p[Keys.GUEST_ONLINE_GAMES] = onlineGames
        p[Keys.GUEST_PEAK_RAPID] = maxOf(p[Keys.GUEST_PEAK_RAPID] ?: newElo, newElo)
        p[Keys.GUEST_WIN_STREAK] = winStreak
        p[Keys.GUEST_BEST_WIN_STREAK] = maxOf(p[Keys.GUEST_BEST_WIN_STREAK] ?: bestStreak, bestStreak)
    }

    suspend fun saveGuestSkillTier(tierKey: String, startingElo: Int) = context.dataStore.edit { p ->
        p[Keys.GUEST_SKILL_TIER] = tierKey
        p[Keys.GUEST_RAPID] = startingElo
        p[Keys.GUEST_BLITZ] = startingElo
        p[Keys.GUEST_BULLET] = startingElo
        p[Keys.GUEST_PEAK_RAPID] = startingElo
    }

    suspend fun recordPuzzleSolved(puzzleId: String, ratingDelta: Int) {
        val today = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit { p ->
            val current = p[Keys.SOLVED_PUZZLES] ?: emptySet()
            p[Keys.SOLVED_PUZZLES] = current + puzzleId
            p[Keys.GUEST_PUZZLE] = ((p[Keys.GUEST_PUZZLE] ?: 850) + ratingDelta).coerceIn(400, 3200)
            val lastDay = p[Keys.LAST_PUZZLE_DAY] ?: 0L
            if (lastDay != today) {
                p[Keys.GUEST_STREAK] = if (lastDay == today - 1L) (p[Keys.GUEST_STREAK] ?: 0) + 1 else 1
                p[Keys.LAST_PUZZLE_DAY] = today
            }
        }
    }

    suspend fun recordLessonCompleted(lessonId: String) {
        context.dataStore.edit { p ->
            p[Keys.COMPLETED_LESSONS] = (p[Keys.COMPLETED_LESSONS] ?: emptySet()) + lessonId
        }
    }

    private fun walletKeys(owner: String) = listOf(
        intPreferencesKey("coins_$owner"), intPreferencesKey("diamonds_$owner"), intPreferencesKey("xp_$owner"),
        intPreferencesKey("best_rank_$owner")
    )

    private fun readWallet(p: androidx.datastore.preferences.core.Preferences, owner: String): Wallet {
        val (coins, diamonds, xp, rank) = walletKeys(owner)
        return Wallet(
            coins = p[coins] ?: 0,
            diamonds = p[diamonds] ?: 0,
            xp = p[xp] ?: 0,
            owned = p[stringSetPreferencesKey("owned_$owner")] ?: emptySet(),
            lastDailyDay = p[longPreferencesKey("daily_$owner")] ?: 0L,
            bestRank = p[rank] ?: 0
        )
    }

    fun walletFlow(owner: String): Flow<Wallet> = context.dataStore.data.map { readWallet(it, owner) }

    /** Atomically changes [owner]'s wallet. Returns the old and new value, or null if nothing changed. */
    suspend fun updateWallet(owner: String, change: (Wallet) -> Wallet?): Pair<Wallet, Wallet>? {
        var result: Pair<Wallet, Wallet>? = null
        context.dataStore.edit { p ->
            val before = readWallet(p, owner)
            val after = change(before) ?: return@edit
            val (coins, diamonds, xp, rank) = walletKeys(owner)
            p[coins] = after.coins
            p[diamonds] = after.diamonds
            p[xp] = after.xp
            p[rank] = after.bestRank
            p[stringSetPreferencesKey("owned_$owner")] = after.owned
            p[longPreferencesKey("daily_$owner")] = after.lastDailyDay
            result = before to after
        }
        return result
    }

    suspend fun setLadderCoachId(id: String) = context.dataStore.edit { p -> p[Keys.LADDER_COACH] = id }

    /** Stores the rank level last shown to [owner] and returns the previous one, if any. */
    suspend fun swapSeenRank(owner: String, level: Int): Int? {
        val key = intPreferencesKey("rank_seen_$owner")
        var previous: Int? = null
        context.dataStore.edit { p ->
            previous = p[key]
            p[key] = level
        }
        return previous
    }

    suspend fun recordLadderWin(owner: String, botId: String) = context.dataStore.edit { p ->
        p[Keys.LADDER_BEATEN] = (p[Keys.LADDER_BEATEN] ?: emptySet()) + "$owner:$botId"
    }

    suspend fun recordRankedBotOutcome(
        newElo: Int,
        delta: Int,
        onlineGames: Int,
        winStreak: Int,
        bestStreak: Int
    ) = context.dataStore.edit { p ->
        p[Keys.GUEST_RAPID] = newElo
        p[Keys.GUEST_LAST_ELO_DELTA] = delta
        p[Keys.GUEST_ONLINE_GAMES] = onlineGames
        p[Keys.GUEST_PEAK_RAPID] = maxOf(p[Keys.GUEST_PEAK_RAPID] ?: newElo, newElo)
        p[Keys.GUEST_WIN_STREAK] = winStreak
        p[Keys.GUEST_BEST_WIN_STREAK] = maxOf(p[Keys.GUEST_BEST_WIN_STREAK] ?: bestStreak, bestStreak)
    }

    suspend fun recordLocalGameResult(timeControlKey: String, outcome: Int /* 1=win, 0=draw, -1=loss */) {
        // Tracks overall W/L/D history; Elo/rank updates are handled by recordRankedBotOutcome or markOnlineMatchSettled.
        context.dataStore.edit { p ->
            p[Keys.GAMES_PLAYED] = (p[Keys.GAMES_PLAYED] ?: 0) + 1
            when (outcome) {
                1 -> p[Keys.WINS] = (p[Keys.WINS] ?: 0) + 1
                -1 -> p[Keys.LOSSES] = (p[Keys.LOSSES] ?: 0) + 1
                else -> p[Keys.DRAWS] = (p[Keys.DRAWS] ?: 0) + 1
            }
        }
    }
}

fun AppPreferences.ladderWinsOf(uid: String?): Set<String> {
    val prefix = "${uid ?: "guest"}:"
    return ladderBeaten.filter { it.startsWith(prefix) }.map { it.removePrefix(prefix) }.toSet()
}
