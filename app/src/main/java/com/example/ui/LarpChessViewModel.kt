package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.GameAnalysisResult
import com.example.data.AccentPalette
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.BoardTheme
import com.example.data.CustomMediaStorage
import com.example.data.FirestoreRepository
import com.example.data.LarpStylePack
import com.example.data.LocalAdminAuth
import com.example.data.LocalChessDatabase
import com.example.data.LocalGameEntity
import com.example.data.OnlineMatch
import com.example.data.PieceStyle
import com.example.data.PreferencesRepository
import com.example.data.PremiumCode
import com.example.data.PublicProfile
import com.example.data.SavedGame
import com.example.data.UserProfile
import com.example.data.WallpaperTheme
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AppRoute {
    data object Home : AppRoute
    data object PlayHub : AppRoute
    data object Stats : AppRoute
    data object Social : AppRoute
    data object Settings : AppRoute
    data class LocalGame(
        val vsAi: Boolean,
        val difficultyIndex: Int = 1,
        val timeControlSec: Int = 600,
        val playerIsWhite: Boolean = true,
        val timeControlKey: String = "rapid",
        val botId: String = "level_6"
    ) : AppRoute
    data class OnlineGame(val matchId: String) : AppRoute
    data class Puzzles(val startIndex: Int = 0) : AppRoute
    data class Lessons(val lessonId: String? = null) : AppRoute
    data class Analysis(val movesSan: List<String>, val whiteName: String, val blackName: String) : AppRoute
    data object Store : AppRoute
    data object AdminConsole : AppRoute
    data class StylePack(val pack: LarpStylePack) : AppRoute
}

@OptIn(ExperimentalCoroutinesApi::class)
class LarpChessViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    val prefsRepo = PreferencesRepository(application)
    val localDb = LocalChessDatabase.get(application)
    val firestoreRepo = FirestoreRepository(application)
    val feedback = ChessFeedback(application)

    private val _firebaseUser = MutableStateFlow<FirebaseUser?>(Firebase.auth.currentUser)
    val firebaseUser: StateFlow<FirebaseUser?> = _firebaseUser.asStateFlow()

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val localGames: StateFlow<List<LocalGameEntity>> = localDb.gameDao().observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudProfile: StateFlow<UserProfile?> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(null)
            else firestoreRepo.observeUserProfile(user.uid).catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val cloudGames: StateFlow<List<SavedGame>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestoreRepo.observeSavedGames(user.uid).catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<PublicProfile>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestoreRepo.observeLeaderboard().catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val openMatches: StateFlow<List<OnlineMatch>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestoreRepo.observeOpenMatches().catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myMatches: StateFlow<List<OnlineMatch>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestoreRepo.observeMyMatches(user.uid).catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminCodes: StateFlow<List<PremiumCode>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null || !firestoreRepo.isCurrentUserAdmin()) flowOf(emptyList())
            else firestoreRepo.observeAdminCodes().catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showAuthSheet = MutableStateFlow(false)
    val showAuthSheet: StateFlow<Boolean> = _showAuthSheet.asStateFlow()

    private val _showUsernameDialog = MutableStateFlow(false)
    val showUsernameDialog: StateFlow<Boolean> = _showUsernameDialog.asStateFlow()

    private val _localAdminUnlocked = MutableStateFlow(false)
    val localAdminUnlocked: StateFlow<Boolean> = _localAdminUnlocked.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar = _snackbar.asSharedFlow()

    fun refreshAuthUser(user: FirebaseUser?) {
        _firebaseUser.value = user
        if (user != null) {
            viewModelScope.launch {
                val res = firestoreRepo.ensureUserProfileExists(user.displayName ?: "Player")
                if (res.isFailure) {
                    _snackbar.emit(res.exceptionOrNull()?.localizedMessage ?: "Profile sync issue")
                }
            }
        }
    }

    fun isCloudAdmin(): Boolean = firestoreRepo.isCurrentUserAdmin()

    fun isAdmin(): Boolean = isCloudAdmin() || _localAdminUnlocked.value

    fun hasActivePremium(): Boolean = cloudProfile.value?.hasActivePremium() == true

    fun activeDisplayName(): String {
        val cp = cloudProfile.value
        return when {
            cp != null && cp.username.isNotBlank() -> cp.username
            _firebaseUser.value != null -> _firebaseUser.value?.displayName ?: "Player"
            else -> preferences.value.guestUsername
        }
    }

    fun openAuthSheet() {
        _showAuthSheet.value = true
    }

    fun dismissAuthSheet() {
        _showAuthSheet.value = false
    }

    fun openUsernameDialog() {
        if (_firebaseUser.value == null) {
            _showAuthSheet.value = true
        } else {
            _showUsernameDialog.value = true
        }
    }

    fun dismissUsernameDialog() {
        _showUsernameDialog.value = false
    }

    fun postMessage(msg: String) {
        viewModelScope.launch { _snackbar.emit(msg) }
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(lang) }
    fun setDarkMode(dark: Boolean) = viewModelScope.launch { prefsRepo.setDarkMode(dark) }
    fun setSound(enabled: Boolean) = viewModelScope.launch { prefsRepo.setSound(enabled) }
    fun setVibration(enabled: Boolean) = viewModelScope.launch { prefsRepo.setVibration(enabled) }
    fun setMoveAnimations(enabled: Boolean) = viewModelScope.launch { prefsRepo.setMoveAnimations(enabled) }
    fun setShowLegalMoves(enabled: Boolean) = viewModelScope.launch { prefsRepo.setShowLegalMoves(enabled) }
    fun setThinkTime(seconds: Int) = viewModelScope.launch { prefsRepo.setThinkTime(seconds) }
    fun setAccent(accent: AccentPalette) = viewModelScope.launch { prefsRepo.setAccent(accent) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotifications(enabled) }
    fun setSelectedBotId(botId: String) = viewModelScope.launch { prefsRepo.setSelectedBotId(botId) }
    fun setSelectedCoachId(coachId: String) = viewModelScope.launch { prefsRepo.setSelectedCoachId(coachId) }
    fun setCoachEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setCoachEnabled(enabled) }
    fun setSelectedAvatarId(avatarId: String) = viewModelScope.launch { prefsRepo.setSelectedAvatarId(avatarId) }

    fun setActiveStylePack(pack: LarpStylePack) = viewModelScope.launch {
        prefsRepo.setActiveStylePack(pack)
    }

    fun updatePackOption(
        pack: LarpStylePack,
        menu: Int? = null,
        piece: Int? = null,
        board: Int? = null,
        bg: Int? = null,
        sound: Boolean? = null
    ) = viewModelScope.launch {
        prefsRepo.updatePackOption(pack, menu, piece, board, bg, sound)
    }

    fun resetPack(pack: LarpStylePack) = viewModelScope.launch {
        prefsRepo.resetPack(pack)
    }

    fun importCustomMoveSound(uri: Uri) = viewModelScope.launch {
        val res = CustomMediaStorage.copyAudioFromUri(getApplication(), uri, "custom_move")
        res.onSuccess { path ->
            prefsRepo.setCustomMoveSoundPath(path)
            _snackbar.emit(if (preferences.value.language == AppLanguage.VIETNAMESE) "Đã lưu âm thanh nước đi tùy chỉnh!" else "Custom move sound saved!")
        }.onFailure {
            _snackbar.emit(it.localizedMessage ?: "Failed to import move MP3")
        }
    }

    fun clearCustomMoveSound() = viewModelScope.launch {
        CustomMediaStorage.deleteIfExists(preferences.value.customMoveSoundPath)
        prefsRepo.setCustomMoveSoundPath("")
    }

    fun importCustomWinSound(uri: Uri) = viewModelScope.launch {
        val res = CustomMediaStorage.copyAudioFromUri(getApplication(), uri, "custom_win")
        res.onSuccess { path ->
            prefsRepo.setCustomWinSoundPath(path)
            _snackbar.emit(if (preferences.value.language == AppLanguage.VIETNAMESE) "Đã lưu nhạc thắng tùy chỉnh!" else "Custom win sound saved!")
        }.onFailure {
            _snackbar.emit(it.localizedMessage ?: "Failed to import win MP3")
        }
    }

    fun clearCustomWinSound() = viewModelScope.launch {
        CustomMediaStorage.deleteIfExists(preferences.value.customWinSoundPath)
        prefsRepo.setCustomWinSoundPath("")
    }

    fun importCustomIcon(uri: Uri) = viewModelScope.launch {
        val res = CustomMediaStorage.copyIconFromUri(getApplication(), uri)
        res.onSuccess { path ->
            prefsRepo.setCustomIconPath(path)
            _snackbar.emit(if (preferences.value.language == AppLanguage.VIETNAMESE) "Đã cập nhật biểu tượng tùy chỉnh!" else "Custom icon updated!")
        }.onFailure {
            _snackbar.emit(it.localizedMessage ?: "Failed to import custom icon")
        }
    }

    fun clearCustomIcon() = viewModelScope.launch {
        CustomMediaStorage.deleteIfExists(preferences.value.customIconPath)
        prefsRepo.setCustomIconPath("")
    }

    fun setupLocalAdmin(username: String, password: String, onDone: (Boolean, String?) -> Unit) = viewModelScope.launch {
        val cleanUser = username.trim()
        if (cleanUser.length < 3 || password.length < 4) {
            onDone(false, if (preferences.value.language == AppLanguage.VIETNAMESE) "Tên >= 3 ký tự và mật khẩu >= 4 ký tự" else "Username >= 3 chars and password >= 4 chars")
            return@launch
        }
        val salt = LocalAdminAuth.createSaltBase64()
        val hash = LocalAdminAuth.hashPassword(password, salt)
        prefsRepo.saveLocalAdminCredentials(cleanUser, salt, hash)
        _localAdminUnlocked.value = true
        onDone(true, null)
    }

    fun unlockLocalAdmin(username: String, password: String, onDone: (Boolean, String?) -> Unit) {
        val p = preferences.value
        val ok = LocalAdminAuth.verify(username, password, p.localAdminUsername, p.localAdminSalt, p.localAdminHash)
        if (ok) {
            _localAdminUnlocked.value = true
            onDone(true, null)
        } else {
            onDone(false, if (p.language == AppLanguage.VIETNAMESE) "Sai tên đăng nhập hoặc mật khẩu Admin" else "Invalid admin username or password")
        }
    }

    fun lockLocalAdmin() {
        _localAdminUnlocked.value = false
    }

    fun resetLocalAdmin() = viewModelScope.launch {
        _localAdminUnlocked.value = false
        prefsRepo.clearLocalAdminCredentials()
    }

    fun setBoardTheme(theme: BoardTheme) = viewModelScope.launch {
        if (theme.proOnly && !hasActivePremium() && !isAdmin()) {
            _snackbar.emit(if (preferences.value.language == AppLanguage.VIETNAMESE) "Cần mã Larp Premium để mở khóa!" else "Redeem an Admin Premium code to unlock!")
            return@launch
        }
        prefsRepo.setBoardTheme(theme)
    }

    fun setPieceStyle(style: PieceStyle) = viewModelScope.launch {
        if (style.proOnly && !hasActivePremium() && !isAdmin()) {
            _snackbar.emit(if (preferences.value.language == AppLanguage.VIETNAMESE) "Cần mã Larp Premium để mở khóa!" else "Redeem an Admin Premium code to unlock!")
            return@launch
        }
        prefsRepo.setPieceStyle(style)
    }

    fun setWallpaper(theme: WallpaperTheme) = viewModelScope.launch {
        if (theme.proOnly && !hasActivePremium() && !isAdmin()) {
            _snackbar.emit(if (preferences.value.language == AppLanguage.VIETNAMESE) "Cần mã Larp Premium để mở khóa!" else "Redeem an Admin Premium code to unlock!")
            return@launch
        }
        prefsRepo.setWallpaper(theme)
    }

    fun updateUsername(desired: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val currentLower = cloudProfile.value?.usernameLower ?: ""
            val res = firestoreRepo.claimUsername(desired, currentLower)
            if (res.isSuccess) {
                _showUsernameDialog.value = false
                postMessage("@${res.getOrThrow()} saved!")
                onSuccess()
            } else {
                val msg = res.exceptionOrNull()?.message ?: "Failed"
                onError(
                    if (msg == "USERNAME_TAKEN") "Username is already taken"
                    else msg
                )
            }
        }
    }

    fun recordFinishedLocalGame(
        mode: String,
        whiteName: String,
        blackName: String,
        result: String,
        timeControlLabel: String,
        timeControlKey: String,
        outcomeForUser: Int,
        movesSan: String,
        finalFen: String,
        analysis: GameAnalysisResult?
    ) {
        viewModelScope.launch {
            prefsRepo.recordLocalGameResult(timeControlKey, outcomeForUser)
            val entity = LocalGameEntity(
                id = UUID.randomUUID().toString(),
                mode = mode,
                whiteName = whiteName,
                blackName = blackName,
                result = result,
                timeControl = timeControlLabel,
                movesSan = movesSan,
                finalFen = finalFen,
                accuracyWhite = analysis?.accuracyWhite ?: 80,
                accuracyBlack = analysis?.accuracyBlack ?: 80,
                brilliantCount = analysis?.brilliantCount ?: 0,
                blunderCount = analysis?.blunderCount ?: 0,
                createdAtMillis = System.currentTimeMillis()
            )
            localDb.gameDao().insert(entity)

            if (_firebaseUser.value != null) {
                val saved = SavedGame(
                    mode = mode,
                    whiteName = whiteName,
                    blackName = blackName,
                    result = result,
                    timeControl = timeControlLabel,
                    movesSan = movesSan,
                    finalFen = finalFen,
                    accuracyWhite = entity.accuracyWhite.toLong(),
                    accuracyBlack = entity.accuracyBlack.toLong(),
                    brilliantCount = entity.brilliantCount.toLong(),
                    blunderCount = entity.blunderCount.toLong()
                )
                firestoreRepo.saveGame(saved)
                val prefs = preferences.value
                val cp = cloudProfile.value
                val delta = when (outcomeForUser) { 1 -> 18; -1 -> -14; else -> 2 }
                val newRapid = ((cp?.rapidRating?.toInt() ?: prefs.guestRapid) + if (timeControlKey == "rapid") delta else 0).coerceIn(100, 4000)
                val newBlitz = ((cp?.blitzRating?.toInt() ?: prefs.guestBlitz) + if (timeControlKey == "blitz") delta else 0).coerceIn(100, 4000)
                val newBullet = ((cp?.bulletRating?.toInt() ?: prefs.guestBullet) + if (timeControlKey == "bullet") delta else 0).coerceIn(100, 4000)
                firestoreRepo.syncGameResultAndRatings(
                    rapid = newRapid,
                    blitz = newBlitz,
                    bullet = newBullet,
                    puzzle = cp?.puzzleRating?.toInt() ?: prefs.guestPuzzleRating,
                    streak = cp?.puzzleStreak?.toInt() ?: prefs.guestPuzzleStreak,
                    winsDelta = if (outcomeForUser == 1) 1L else 0L,
                    lossesDelta = if (outcomeForUser == -1) 1L else 0L,
                    drawsDelta = if (outcomeForUser == 0) 1L else 0L,
                    hasPro = hasActivePremium(),
                    username = activeDisplayName()
                )
            }
        }
    }

    fun recordPuzzleSolved(puzzleId: String, ratingDelta: Int) {
        viewModelScope.launch {
            prefsRepo.recordPuzzleSolved(puzzleId, ratingDelta)
            if (_firebaseUser.value != null) {
                val cp = cloudProfile.value
                val prefs = preferences.value
                firestoreRepo.syncGameResultAndRatings(
                    rapid = cp?.rapidRating?.toInt() ?: prefs.guestRapid,
                    blitz = cp?.blitzRating?.toInt() ?: prefs.guestBlitz,
                    bullet = cp?.bulletRating?.toInt() ?: prefs.guestBullet,
                    puzzle = ((cp?.puzzleRating?.toInt() ?: prefs.guestPuzzleRating) + ratingDelta).coerceIn(100, 4000),
                    streak = (cp?.puzzleStreak?.toInt() ?: prefs.guestPuzzleStreak) + 1,
                    winsDelta = 0L,
                    lossesDelta = 0L,
                    drawsDelta = 0L,
                    hasPro = hasActivePremium(),
                    username = activeDisplayName()
                )
            }
        }
    }

    fun recordLessonCompleted(lessonId: String) {
        viewModelScope.launch { prefsRepo.recordLessonCompleted(lessonId) }
    }

    private fun unwrapFs(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    override fun onCleared() {
        super.onCleared()
        feedback.release()
    }
}
