package com.example.ui

import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.example.data.Wallet
import com.example.data.ShopItem
import com.example.data.ShopAvatar
import com.example.data.Shop
import com.example.data.Rewards
import com.example.data.Reward
import com.example.data.Currency
import com.example.data.AvatarCodec
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.chess.BotCatalog
import com.example.chess.EloRatingSystem
import com.example.chess.GameAnalysisResult
import com.example.chess.OnlineEloOutcome
import com.example.chess.StartingSkillTier
import com.example.chess.Ladder
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.combine
import com.example.chess.EloRanks
import com.example.data.ladderWinsOf
import com.example.data.AccentPalette
import com.example.data.AccountAuthHelper
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.BoardTheme
import com.example.data.CustomMediaStorage
import com.example.data.FirestoreRepository
import com.example.data.FriendRequest
import com.example.data.Friendship
import com.example.data.LarpStylePack
import com.example.data.LocalAdminAuth
import com.example.data.LocalChessDatabase
import com.example.data.LocalGameEntity
import com.example.data.OnlineMatch
import com.example.data.PieceStyle
import com.example.data.PreferencesRepository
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
        val botId: String = "level_6",
        val ladder: Boolean = false
    ) : AppRoute
    data object Ladder : AppRoute
    data object Avatars : AppRoute
    data class OnlineGame(val matchId: String) : AppRoute
    data class Puzzles(val startIndex: Int = 0) : AppRoute
    data class Lessons(val lessonId: String? = null) : AppRoute
    data class Analysis(val movesSan: List<String>, val whiteName: String, val blackName: String) : AppRoute
    data object Store : AppRoute
    data object AdminConsole : AppRoute
    data class StylePack(val pack: LarpStylePack) : AppRoute
}

@OptIn(ExperimentalCoroutinesApi::class)
class LarpChessViewModel(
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

    /** Coins, diamonds, XP and purchases of the signed-in account, or of the guest. */
    val wallet: StateFlow<Wallet> = _firebaseUser
        .flatMapLatest { user -> prefsRepo.walletFlow(user?.uid ?: "guest") }
        .stateIn(viewModelScope, SharingStarted.Eagerly, Wallet())

    private fun walletOwner(): String = _firebaseUser.value?.uid ?: "guest"

    private val isVietnamese: Boolean get() = preferences.value.language == AppLanguage.VIETNAMESE

    fun ownsEverything(): Boolean = isAdmin()

    fun owns(id: String): Boolean = ownsEverything() || wallet.value.owns(id)

    fun buy(item: ShopItem, onBought: () -> Unit = {}) = viewModelScope.launch {
        val bought = prefsRepo.updateWallet(walletOwner()) { it.buy(item) }
        if (bought != null) {
            feedback.playEffect(SfxType.BRILLIANT, preferences.value.soundEnabled, preferences.value.vibrationEnabled)
            _snackbar.emit(if (isVietnamese) "Đã mua ${item.nameVi}!" else "Unlocked ${item.nameEn}!")
            onBought()
        } else if (!wallet.value.owns(item.id)) {
            val gems = item.currency == Currency.DIAMONDS
            _snackbar.emit(
                if (isVietnamese) "Chưa đủ ${if (gems) "kim cương" else "xu"} — chơi Ladder để kiếm thêm!"
                else "Not enough ${if (gems) "diamonds" else "coins"} — play the Ladder to earn more!"
            )
        }
    }

    fun claimDaily() = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val today = (now + java.util.TimeZone.getDefault().getOffset(now)) / 86_400_000L
        val claimed = prefsRepo.updateWallet(walletOwner()) { it.claimDaily(today) }
        _snackbar.emit(
            if (claimed != null) {
                if (isVietnamese) "Quà hằng ngày: +${Rewards.DAILY_COINS} xu, +${Rewards.DAILY_DIAMONDS} kim cương"
                else "Daily gift: +${Rewards.DAILY_COINS} coins, +${Rewards.DAILY_DIAMONDS} diamonds"
            } else {
                if (isVietnamese) "Hôm nay bạn đã nhận quà rồi." else "Today's gift is already claimed."
            }
        )
    }

    private suspend fun grant(reward: Reward) {
        if (reward.isEmpty) return
        val (before, after) = prefsRepo.updateWallet(walletOwner()) { it.apply(reward) } ?: return
        val coins = after.coins - before.coins
        val gems = after.diamonds - before.diamonds
        val parts = listOfNotNull(
            if (coins > 0) "+$coins ${if (isVietnamese) "xu" else "coins"}" else null,
            if (gems > 0) "+$gems ${if (isVietnamese) "kim cương" else "diamonds"}" else null,
            "+${reward.xp} XP",
            if (after.level.level > before.level.level) "Level ${after.level.level}!" else null
        )
        _snackbar.emit(parts.joinToString(" • "))
    }

    /** Equips a shop avatar, and publishes it as the profile picture when signed in. */
    fun equipAvatar(avatar: ShopAvatar) = viewModelScope.launch {
        if (!ownsEverything() && !wallet.value.ownsAvatar(avatar)) return@launch
        prefsRepo.setSelectedAvatarId(avatar.id)
        val uid = _firebaseUser.value?.uid
        if (uid != null) {
            val picture = withContext(Dispatchers.Default) { AvatarCodec.encodeResource(getApplication(), avatar.art) }
            val profile = firestoreRepo.getPublicProfile(uid).getOrNull()
            if (picture != null && profile != null) firestoreRepo.updateProfileCard(profile.caption, picture)
        }
        _snackbar.emit(if (isVietnamese) "Đã đổi avatar!" else "Avatar equipped!")
    }

    val friendRequests: StateFlow<List<FriendRequest>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestoreRepo.observeFriendRequests(user.uid).catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friendships: StateFlow<List<Friendship>> = _firebaseUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestoreRepo.observeFriendships(user.uid).catch { e ->
                if (unwrapFs(e) == null && e is CancellationException) throw e
                emit(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showAuthSheet = MutableStateFlow(false)
    val showAuthSheet: StateFlow<Boolean> = _showAuthSheet.asStateFlow()

    private val _showUsernameDialog = MutableStateFlow(false)
    val showUsernameDialog: StateFlow<Boolean> = _showUsernameDialog.asStateFlow()

    private val _showSkillTierDialog = MutableStateFlow(false)
    val showSkillTierDialog: StateFlow<Boolean> = _showSkillTierDialog.asStateFlow()

    private val _localAdminUnlocked = MutableStateFlow(false)
    val localAdminUnlocked: StateFlow<Boolean> = _localAdminUnlocked.asStateFlow()

    private val _isCloudAdminState = MutableStateFlow(firestoreRepo.isCurrentUserAdmin())
    val isCloudAdminState: StateFlow<Boolean> = _isCloudAdminState.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar = _snackbar.asSharedFlow()

    fun refreshAuthUser(user: FirebaseUser?) {
        _firebaseUser.value = user
        if (user != null) {
            viewModelScope.launch {
                val adminOk = firestoreRepo.checkIsAdminUid(user.uid)
                _isCloudAdminState.value = adminOk
                val res = firestoreRepo.ensureUserProfileExists(user.displayName ?: "Player")
                res.onSuccess { profile ->
                    if (!profile.startingTierChosen && profile.onlineGamesPlayed == 0L) {
                        _showSkillTierDialog.value = true
                    }
                    if (!AccountAuthHelper.isSyntheticEmail(user.email) &&
                        (profile.email != (user.email ?: "") || profile.emailVerified != user.isEmailVerified)
                    ) {
                        firestoreRepo.updateRecoveryEmailState(user.email ?: "", user.isEmailVerified)
                    }
                }.onFailure { err ->
                    _snackbar.emit(err.localizedMessage ?: "Profile sync issue")
                }
            }
        } else {
            _isCloudAdminState.value = false
        }
    }

    fun isCloudAdmin(): Boolean = _isCloudAdminState.value || firestoreRepo.isCurrentUserAdmin()

    fun isAdmin(): Boolean = isCloudAdmin() || _localAdminUnlocked.value

    fun linkRecoveryEmail(email: String, onDone: (Boolean, String) -> Unit) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        viewModelScope.launch {
            val res = AccountAuthHelper.linkRecoveryEmail(email)
            res.onSuccess {
                firestoreRepo.updateRecoveryEmailState(email, verified = false)
                onDone(
                    true,
                    if (isVi) {
                        "Đã gửi liên kết xác minh tới ${email.trim()}. Mở hộp thư bấm xác nhận rồi quay lại nhấn Kiểm tra!"
                    } else {
                        "Verification link sent to ${email.trim()}. Confirm in your inbox, then tap Refresh!"
                    }
                )
            }.onFailure { err ->
                onDone(false, AccountAuthHelper.friendlyAuthError(err, isVi))
            }
        }
    }

    fun refreshRecoveryEmailStatus(onDone: (Boolean, String) -> Unit) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        viewModelScope.launch {
            val res = AccountAuthHelper.reloadCurrentUser()
            res.onSuccess { refreshed ->
                _firebaseUser.value = refreshed
                val email = refreshed?.email ?: ""
                val isReal = !AccountAuthHelper.isSyntheticEmail(email) && email.isNotBlank()
                val verified = isReal && refreshed?.isEmailVerified == true
                if (isReal) {
                    firestoreRepo.updateRecoveryEmailState(email, verified)
                }
                if (verified) {
                    onDone(true, if (isVi) "Email đã được xác minh: $email ✓" else "Recovery email verified: $email ✓")
                } else if (isReal) {
                    onDone(false, if (isVi) "Email chưa được xác minh. Hãy kiểm tra hộp thư ($email)." else "Not verified yet. Please check $email.")
                } else {
                    onDone(false, if (isVi) "Chưa có email nào được xác nhận. Hãy bấm liên kết trong email trước." else "No verified recovery email yet. Click the inbox link first.")
                }
            }.onFailure { err ->
                onDone(false, AccountAuthHelper.friendlyAuthError(err, isVi))
            }
        }
    }

    fun sendPasswordResetEmail(email: String, onDone: (Boolean, String) -> Unit) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        viewModelScope.launch {
            val res = AccountAuthHelper.sendPasswordResetToEmail(email)
            res.onSuccess {
                onDone(true, if (isVi) "Đã gửi email đặt lại mật khẩu tới $email!" else "Password reset email sent to $email!")
            }.onFailure { err ->
                onDone(false, AccountAuthHelper.friendlyAuthError(err, isVi))
            }
        }
    }

    /** Only used to keep the badge stored by earlier versions; it no longer unlocks anything. */
    private fun hasPersonalPremium(): Boolean = cloudProfile.value?.hasActivePremium() == true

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

    fun openSkillTierDialog() {
        _showSkillTierDialog.value = true
    }

    fun dismissSkillTierDialog() {
        _showSkillTierDialog.value = false
    }

    fun selectStartingSkillTier(tier: StartingSkillTier) {
        viewModelScope.launch {
            _showSkillTierDialog.value = false
            prefsRepo.saveGuestSkillTier(tier.key, tier.startingElo)
            if (_firebaseUser.value != null) {
                val res = firestoreRepo.saveStartingSkillTier(tier, activeDisplayName(), hasPersonalPremium())
                res.onFailure {
                    _snackbar.emit(it.localizedMessage ?: "Failed to save starting Elo")
                }
            }
            val msg = if (preferences.value.language == AppLanguage.VIETNAMESE) {
                "Bắt đầu xếp hạng từ ${tier.startingElo} Elo! (5 trận đầu cộng nhanh)"
            } else {
                "Starting rank set to ${tier.startingElo} Elo! (First 5 online games boosted)"
            }
            _snackbar.emit(msg)
        }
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
        if (!owns(Shop.CUSTOM_SOUND_ID)) {
            _snackbar.emit(if (isVietnamese) "Mua mục Âm thanh riêng trong Shop trước nhé." else "Unlock Custom Sounds in the Shop first.")
            return@launch
        }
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
        if (!owns(Shop.CUSTOM_SOUND_ID)) {
            _snackbar.emit(if (isVietnamese) "Mua mục Âm thanh riêng trong Shop trước nhé." else "Unlock Custom Sounds in the Shop first.")
            return@launch
        }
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

    fun unlockSecretAdmin(username: String, password: String, onDone: (Boolean, String?) -> Unit) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        val secretUser = BuildConfig.LARP_ADMIN_USERNAME
        val secretPass = BuildConfig.LARP_ADMIN_PASSWORD
        if (!LocalAdminAuth.areSecretsConfigured(secretUser, secretPass)) {
            onDone(
                false,
                if (isVi) "Chưa cấu hình LARP_ADMIN_USERNAME / LARP_ADMIN_PASSWORD trong mục Secrets."
                else "Admin secrets are not configured in AI Studio Secrets yet."
            )
            return
        }
        val ok = LocalAdminAuth.verifyAgainstSecrets(username, password, secretUser, secretPass)
        if (ok) {
            _localAdminUnlocked.value = true
            onDone(true, null)
        } else {
            onDone(false, if (isVi) "Sai thông tin đăng nhập" else "Invalid credentials")
        }
    }

    fun lockLocalAdmin() {
        _localAdminUnlocked.value = false
    }

    fun setBoardTheme(theme: BoardTheme) = viewModelScope.launch {
        if (theme.proOnly && !owns(Shop.boardId(theme))) {
            _snackbar.emit(if (isVietnamese) "Mua trong Shop để mở khóa!" else "Buy it in the Shop to unlock!")
            return@launch
        }
        prefsRepo.setBoardTheme(theme)
    }

    fun setPieceStyle(style: PieceStyle) = viewModelScope.launch {
        if (style.proOnly && !owns(Shop.pieceId(style))) {
            _snackbar.emit(if (isVietnamese) "Mua trong Shop để mở khóa!" else "Buy it in the Shop to unlock!")
            return@launch
        }
        prefsRepo.setPieceStyle(style)
    }

    fun setWallpaper(theme: WallpaperTheme) = viewModelScope.launch {
        if (theme.proOnly && !owns(Shop.wallpaperId(theme))) {
            _snackbar.emit(if (isVietnamese) "Mua trong Shop để mở khóa!" else "Buy it in the Shop to unlock!")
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

    fun sendFriendRequest(target: PublicProfile) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        viewModelScope.launch {
            val res = firestoreRepo.sendFriendRequest(
                targetUid = target.userId,
                targetUsername = target.username,
                myUsername = activeDisplayName()
            )
            res.onSuccess {
                _snackbar.emit(
                    if (isVi) "Đã gửi lời mời kết bạn tới @${target.username}!"
                    else "Friend request sent to @${target.username}!"
                )
            }.onFailure { err ->
                val msg = when (err.message) {
                    "ALREADY_FRIENDS" -> if (isVi) "Hai bạn đã là bạn bè." else "Already friends."
                    "REQUEST_EXISTS" -> if (isVi) "Đã có lời mời đang chờ." else "A pending request already exists."
                    else -> err.localizedMessage ?: "Failed to send request"
                }
                _snackbar.emit(msg)
            }
        }
    }

    fun acceptFriendRequest(request: FriendRequest) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        viewModelScope.launch {
            val res = firestoreRepo.acceptFriendRequest(request)
            res.onSuccess {
                _snackbar.emit(
                    if (isVi) "Đã kết bạn với @${request.fromUsername}!"
                    else "You are now friends with @${request.fromUsername}!"
                )
            }.onFailure { err ->
                _snackbar.emit(err.localizedMessage ?: "Could not accept request")
            }
        }
    }

    fun declineOrCancelFriendRequest(request: FriendRequest) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        val pairId = request.docId.ifBlank {
            com.example.data.friendPairIdFor(request.fromUid, request.toUid)
        }
        viewModelScope.launch {
            val res = firestoreRepo.deleteFriendRequest(pairId)
            res.onSuccess {
                _snackbar.emit(if (isVi) "Đã xóa lời mời kết bạn." else "Friend request removed.")
            }.onFailure { err ->
                _snackbar.emit(err.localizedMessage ?: "Could not remove request")
            }
        }
    }

    fun removeFriend(friendship: Friendship) {
        val isVi = preferences.value.language == AppLanguage.VIETNAMESE
        val pairId = friendship.docId.ifBlank {
            com.example.data.friendPairIdFor(friendship.uidA, friendship.uidB)
        }
        viewModelScope.launch {
            val res = firestoreRepo.removeFriend(pairId)
            res.onSuccess {
                _snackbar.emit(if (isVi) "Đã hủy kết bạn." else "Friend removed.")
            }.onFailure { err ->
                _snackbar.emit(err.localizedMessage ?: "Could not remove friend")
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
        analysis: GameAnalysisResult?,
        vsAi: Boolean = false,
        botId: String = "level_6",
        ladder: Boolean = false,
        onEloSettled: ((OnlineEloOutcome) -> Unit)? = null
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
            }

            val plies = movesSan.split(" ").count { it.isNotBlank() }
            if (vsAi && !ladder) grant(Rewards.practice(outcomeForUser, plies))

            if (vsAi && ladder) {
                val bot = BotCatalog.findBot(botId)
                val prefs = preferences.value
                val cp = cloudProfile.value
                val currentElo = cp?.rapidRating?.toInt() ?: prefs.guestRapid
                val score = when (outcomeForUser) {
                    1 -> 1.0
                    0 -> 0.5
                    else -> 0.0
                }
                val outcome = EloRatingSystem.computeOnlineOutcome(
                    currentElo = currentElo,
                    opponentElo = bot.elo,
                    outcomeScore = score,
                    onlineGamesPlayedBefore = cp?.onlineGamesPlayed?.toInt() ?: prefs.guestOnlineGames,
                    currentTitle = cp?.rankTitle ?: "",
                    imWinsBefore = cp?.imWinsCount?.toInt() ?: 0,
                    cmWinsBefore = cp?.cmWinsCount?.toInt() ?: 0,
                    hasBeatenAdminBefore = cp?.hasBeatenAdmin ?: false,
                    opponentTitle = "",
                    opponentIsAdmin = false
                ).let { normal ->
                    val uid = _firebaseUser.value?.uid
                    val result = Ladder.settle(currentElo, normal.newElo, bot, outcomeForUser == 1, prefs.ladderWinsOf(uid))
                    if (outcomeForUser == 1) prefsRepo.recordLadderWin(uid ?: "guest", bot.id)
                    if (result.promoted) {
                        _snackbar.emit(if (prefs.language == AppLanguage.VIETNAMESE) "Lên rank! ${result.newElo} Elo" else "Promoted! ${result.newElo} Elo")
                    }
                    normal.copy(newElo = result.newElo, delta = result.newElo - currentElo)
                }
                val prevStreak = cp?.currentWinStreak?.toInt() ?: prefs.guestWinStreak
                val newStreak = if (outcomeForUser == 1) prevStreak + 1 else 0
                val firstWin = botId !in prefs.ladderWinsOf(_firebaseUser.value?.uid)
                grant(Rewards.ladder(outcomeForUser, bot.elo, newStreak, firstWin, plies))
                val newBest = maxOf(cp?.bestWinStreak?.toInt() ?: prefs.guestBestWinStreak, newStreak)
                val newPeak = maxOf(cp?.peakRapid?.toInt() ?: prefs.guestPeakRapid, outcome.newElo)

                prefsRepo.recordRankedBotOutcome(
                    newElo = outcome.newElo,
                    delta = outcome.delta,
                    onlineGames = outcome.newOnlineGamesPlayed,
                    winStreak = newStreak,
                    bestStreak = newBest
                )
                if (_firebaseUser.value != null) {
                    firestoreRepo.recordOnlineMatchOutcome(
                        outcome = outcome,
                        didWin = outcomeForUser == 1,
                        didDraw = outcomeForUser == 0,
                        didLose = outcomeForUser == -1,
                        newWinStreak = newStreak,
                        newBestStreak = newBest,
                        peakRapid = newPeak,
                        hasPro = hasPersonalPremium(),
                        username = activeDisplayName()
                    )
                }
                onEloSettled?.invoke(outcome)
            }
        }
    }

    fun settleOnlineMatchIfNeeded(match: OnlineMatch, onSettled: (OnlineEloOutcome) -> Unit) {
        val uid = _firebaseUser.value?.uid ?: return
        if (match.status != "FINISHED" || match.docId.isBlank()) return
        if (match.resultReason == "CANCELLED" || match.guestUid.isBlank()) return
        val prefs = preferences.value
        if (match.docId in prefs.settledOnlineMatchIds) return

        val cp = cloudProfile.value
        val isWhite = match.whiteUid == uid
        val currentElo = cp?.rapidRating?.toInt() ?: prefs.guestRapid
        val opponentElo = (if (isWhite) match.blackElo else match.whiteElo).toInt().coerceIn(100, 4000)
        val opponentTitle = if (isWhite) match.blackTitle else match.whiteTitle
        val opponentIsAdmin = if (isWhite) match.blackIsAdmin else match.whiteIsAdmin

        val didWin = match.winnerUid == uid
        val didDraw = match.winnerUid.isBlank()
        val didLose = !didWin && !didDraw
        val score = when {
            didWin -> 1.0
            didDraw -> 0.5
            else -> 0.0
        }

        val outcome = EloRatingSystem.computeOnlineOutcome(
            currentElo = currentElo,
            opponentElo = opponentElo,
            outcomeScore = score,
            onlineGamesPlayedBefore = cp?.onlineGamesPlayed?.toInt() ?: prefs.guestOnlineGames,
            currentTitle = cp?.rankTitle ?: "",
            imWinsBefore = cp?.imWinsCount?.toInt() ?: 0,
            cmWinsBefore = cp?.cmWinsCount?.toInt() ?: 0,
            hasBeatenAdminBefore = cp?.hasBeatenAdmin ?: false,
            opponentTitle = opponentTitle,
            opponentIsAdmin = opponentIsAdmin
        )

        val prevStreak = cp?.currentWinStreak?.toInt() ?: prefs.guestWinStreak
        val newStreak = if (didWin) prevStreak + 1 else 0
        val newBest = maxOf(cp?.bestWinStreak?.toInt() ?: prefs.guestBestWinStreak, newStreak)
        val newPeak = maxOf(cp?.peakRapid?.toInt() ?: prefs.guestPeakRapid, outcome.newElo)

        viewModelScope.launch {
            prefsRepo.markOnlineMatchSettled(
                matchId = match.docId,
                newElo = outcome.newElo,
                delta = outcome.delta,
                onlineGames = outcome.newOnlineGamesPlayed,
                winStreak = newStreak,
                bestStreak = newBest
            )
            firestoreRepo.recordOnlineMatchOutcome(
                outcome = outcome,
                didWin = didWin,
                didDraw = didDraw,
                didLose = didLose,
                newWinStreak = newStreak,
                newBestStreak = newBest,
                peakRapid = newPeak,
                hasPro = hasPersonalPremium(),
                username = activeDisplayName()
            )
            val plies = match.movesUci.split(" ").count { it.isNotBlank() }
            grant(Rewards.online(if (didWin) 1 else if (didDraw) 0 else -1, newStreak, plies))
            onSettled(outcome)
        }
    }

    fun setLadderCoach(id: String) {
        viewModelScope.launch { prefsRepo.setLadderCoachId(id) }
    }

    private val _rankUpElo = MutableStateFlow<Int?>(null)
    /** Elo to celebrate, set when the player reaches a higher rank by any route. */
    val rankUpElo: StateFlow<Int?> = _rankUpElo.asStateFlow()

    fun dismissRankUp() {
        _rankUpElo.value = null
    }

    init {
        viewModelScope.launch {
            combine(prefsRepo.preferencesFlow, firebaseUser, cloudProfile) { prefs, user, cloud ->
                when {
                    user == null -> "guest" to prefs.guestRapid
                    // wait for this account's own profile before judging its rank
                    cloud != null && cloud.userId == user.uid -> user.uid to cloud.rapidRating.toInt()
                    else -> null
                }
            }.filterNotNull().distinctUntilChanged().collect { (owner, elo) ->
                val level = EloRanks.forElo(elo).level
                val previous = prefsRepo.swapSeenRank(owner, level)
                if (previous != null && level > previous) _rankUpElo.value = elo
                prefsRepo.updateWallet(owner) { it.reachRank(level) }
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
                    hasPro = hasPersonalPremium(),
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
