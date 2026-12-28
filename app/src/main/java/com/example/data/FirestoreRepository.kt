package com.example.data

import android.content.Context
import com.example.R
import com.example.chess.ChessEngine
import com.example.chess.OnlineEloOutcome
import com.example.chess.StartingSkillTier
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

const val LEADERBOARD_REFRESH_MS = 60_000L

class FirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private var cachedAdminUid: String? = null
    private var cachedAdminUidResult: Boolean = false

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in first.")

    fun currentUserId(): String? = auth.currentUser?.uid

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (cachedAdminUid == user.uid && cachedAdminUidResult) return true
        return user.email.equals(ADMIN_ACCOUNT_EMAIL, ignoreCase = true)
    }

    suspend fun checkIsAdminUid(uid: String): Boolean {
        if (uid.isBlank()) {
            cachedAdminUid = null
            cachedAdminUidResult = false
            return false
        }
        val user = auth.currentUser
        if (user != null && user.uid == uid && user.email.equals(ADMIN_ACCOUNT_EMAIL, ignoreCase = true)) {
            cachedAdminUid = uid
            cachedAdminUidResult = true
            return true
        }
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            val ok = snap.exists()
            cachedAdminUid = uid
            cachedAdminUidResult = ok
            ok
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            cachedAdminUid = uid
            cachedAdminUidResult = false
            false
        }
    }

    // --- User Profile & Username ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfileExists(displayNameHint: String): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) return Result.success(existing)
            }
            val username = if (AccountAuthHelper.isValidUsername(displayNameHint.trim())) {
                displayNameHint.trim()
            } else {
                val cleanBase = displayNameHint.replace(Regex("[^a-zA-Z0-9_]"), "")
                    .take(12)
                    .ifBlank { "Player" }
                "${cleanBase}_${uid.take(4).lowercase()}"
                    .replace(Regex("[^a-zA-Z0-9_]"), "")
                    .take(20)
                    .padEnd(4, 'x')
            }
            val lower = username.lowercase()
            val rawAuthEmail = auth.currentUser?.email
            val realEmail = if (!rawAuthEmail.isNullOrBlank() && !AccountAuthHelper.isSyntheticEmail(rawAuthEmail)) {
                rawAuthEmail.take(120)
            } else ""
            val emailVerified = realEmail.isNotBlank() && auth.currentUser?.isEmailVerified == true
            val payload = mapOf(
                "userId" to uid,
                "username" to username,
                "usernameLower" to lower,
                "displayName" to displayNameHint.take(50).ifBlank { username },
                "email" to realEmail,
                "emailVerified" to emailVerified,
                "rapidRating" to 700L,
                "blitzRating" to 700L,
                "bulletRating" to 700L,
                "puzzleRating" to 850L,
                "puzzleStreak" to 0L,
                "gamesPlayed" to 0L,
                "wins" to 0L,
                "losses" to 0L,
                "draws" to 0L,
                "premiumUntilMillis" to 0L,
                "boardTheme" to "classic",
                "pieceStyle" to "classic",
                "onlineGamesPlayed" to 0L,
                "startingTierChosen" to false,
                "skillTier" to "",
                "rankTitle" to "",
                "imWinsCount" to 0L,
                "cmWinsCount" to 0L,
                "hasBeatenAdmin" to false,
                "peakRapid" to 700L,
                "currentWinStreak" to 0L,
                "bestWinStreak" to 0L,
                "lastEloDelta" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val publicPayload = mapOf(
                "userId" to uid,
                "username" to username,
                "usernameLower" to lower,
                "rapidRating" to 700L,
                "blitzRating" to 700L,
                "bulletRating" to 700L,
                "puzzleRating" to 850L,
                "wins" to 0L,
                "losses" to 0L,
                "draws" to 0L,
                "proBadge" to false,
                "publicVisible" to true,
                "rankTitle" to "",
                "hasBeatenAdmin" to false,
                "isAdminBadge" to isCurrentUserAdmin(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(docRef, payload)
            batch.set(db.collection("publicProfiles").document(uid), publicPayload)
            batch.commit().await()
            val created = docRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(userId = uid, username = username, usernameLower = lower, displayName = displayNameHint)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimUsername(desired: String, currentLower: String): Result<String> {
        val clean = desired.trim()
        if (!clean.matches(Regex("^[a-zA-Z0-9_]{3,20}$"))) {
            return Result.failure(IllegalArgumentException("Username must be 3-20 letters, numbers, or _"))
        }
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val newLower = clean.lowercase()
        val path = "usernames/$newLower"
        return try {
            db.runTransaction { tx ->
                val lockRef = db.collection("usernames").document(newLower)
                val lockSnap = tx.get(lockRef)
                if (lockSnap.exists() && lockSnap.getString("userId") != uid) {
                    throw IllegalStateException("USERNAME_TAKEN")
                }
                if (currentLower.isNotBlank() && currentLower != newLower) {
                    val oldRef = db.collection("usernames").document(currentLower)
                    val oldSnap = tx.get(oldRef)
                    if (oldSnap.exists() && oldSnap.getString("userId") == uid) {
                        tx.delete(oldRef)
                    }
                }
                if (!lockSnap.exists()) {
                    tx.set(
                        lockRef,
                        mapOf(
                            "userId" to uid,
                            "username" to clean,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "username" to clean,
                        "usernameLower" to newLower,
                        "displayName" to clean,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    db.collection("publicProfiles").document(uid),
                    mapOf(
                        "username" to clean,
                        "usernameLower" to newLower,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRecoveryEmailState(email: String, verified: Boolean): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanEmail = if (AccountAuthHelper.isSyntheticEmail(email)) "" else email.trim().lowercase().take(120)
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "email" to cleanEmail,
                        "emailVerified" to (verified && cleanEmail.isNotBlank()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStartingSkillTier(tier: StartingSkillTier, username: String, hasPro: Boolean): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val elo = tier.startingElo.toLong()
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "rapidRating" to elo,
                    "blitzRating" to elo,
                    "bulletRating" to elo,
                    "peakRapid" to elo,
                    "startingTierChosen" to true,
                    "skillTier" to tier.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("publicProfiles").document(uid),
                mapOf(
                    "userId" to uid,
                    "username" to username.ifBlank { "Player" }.take(20),
                    "usernameLower" to username.ifBlank { "player" }.lowercase().take(20),
                    "rapidRating" to elo,
                    "blitzRating" to elo,
                    "bulletRating" to elo,
                    "proBadge" to hasPro,
                    "publicVisible" to true,
                    "isAdminBadge" to isCurrentUserAdmin(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordOnlineMatchOutcome(
        outcome: OnlineEloOutcome,
        didWin: Boolean,
        didDraw: Boolean,
        didLose: Boolean,
        newWinStreak: Int,
        newBestStreak: Int,
        peakRapid: Int,
        hasPro: Boolean,
        username: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "rapidRating" to outcome.newElo.toLong().coerceIn(100, 4000),
                    "onlineGamesPlayed" to outcome.newOnlineGamesPlayed.toLong(),
                    "rankTitle" to outcome.newRankTitle,
                    "imWinsCount" to outcome.newImWins.toLong(),
                    "cmWinsCount" to outcome.newCmWins.toLong(),
                    "hasBeatenAdmin" to outcome.newHasBeatenAdmin,
                    "peakRapid" to peakRapid.toLong().coerceIn(100, 4000),
                    "currentWinStreak" to newWinStreak.toLong().coerceAtLeast(0),
                    "bestWinStreak" to newBestStreak.toLong().coerceAtLeast(0),
                    "lastEloDelta" to outcome.delta.toLong().coerceIn(-500, 500),
                    "gamesPlayed" to FieldValue.increment(1L),
                    "wins" to FieldValue.increment(if (didWin) 1L else 0L),
                    "losses" to FieldValue.increment(if (didLose) 1L else 0L),
                    "draws" to FieldValue.increment(if (didDraw) 1L else 0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("publicProfiles").document(uid),
                mapOf(
                    "userId" to uid,
                    "username" to username.ifBlank { "Player" }.take(20),
                    "usernameLower" to username.ifBlank { "player" }.lowercase().take(20),
                    "rapidRating" to outcome.newElo.toLong().coerceIn(100, 4000),
                    "wins" to FieldValue.increment(if (didWin) 1L else 0L),
                    "losses" to FieldValue.increment(if (didLose) 1L else 0L),
                    "draws" to FieldValue.increment(if (didDraw) 1L else 0L),
                    "proBadge" to hasPro,
                    "publicVisible" to true,
                    "rankTitle" to outcome.newRankTitle,
                    "hasBeatenAdmin" to outcome.newHasBeatenAdmin,
                    "isAdminBadge" to isCurrentUserAdmin(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncGameResultAndRatings(
        rapid: Int,
        blitz: Int,
        bullet: Int,
        puzzle: Int,
        streak: Int,
        winsDelta: Long,
        lossesDelta: Long,
        drawsDelta: Long,
        hasPro: Boolean,
        username: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "rapidRating" to rapid.toLong().coerceIn(100, 4000),
                    "blitzRating" to blitz.toLong().coerceIn(100, 4000),
                    "bulletRating" to bullet.toLong().coerceIn(100, 4000),
                    "puzzleRating" to puzzle.toLong().coerceIn(100, 4000),
                    "puzzleStreak" to streak.toLong().coerceAtLeast(0),
                    "gamesPlayed" to FieldValue.increment(winsDelta + lossesDelta + drawsDelta),
                    "wins" to FieldValue.increment(winsDelta),
                    "losses" to FieldValue.increment(lossesDelta),
                    "draws" to FieldValue.increment(drawsDelta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("publicProfiles").document(uid),
                mapOf(
                    "userId" to uid,
                    "username" to username.ifBlank { "Player" }.take(20),
                    "usernameLower" to username.ifBlank { "player" }.lowercase().take(20),
                    "rapidRating" to rapid.toLong().coerceIn(100, 4000),
                    "blitzRating" to blitz.toLong().coerceIn(100, 4000),
                    "bulletRating" to bullet.toLong().coerceIn(100, 4000),
                    "puzzleRating" to puzzle.toLong().coerceIn(100, 4000),
                    "wins" to FieldValue.increment(winsDelta),
                    "losses" to FieldValue.increment(lossesDelta),
                    "draws" to FieldValue.increment(drawsDelta),
                    "proBadge" to hasPro,
                    "publicVisible" to true,
                    "isAdminBadge" to isCurrentUserAdmin(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Saved Games ---

    fun observeSavedGames(uid: String): Flow<List<SavedGame>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/games"
        emitAll(
            db.collection("users").document(uid).collection("games")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap -> snap.toObjects(SavedGame::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveGame(game: SavedGame): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("users").document(uid).collection("games").document()
        return try {
            val payload = mapOf(
                "mode" to game.mode.take(30),
                "whiteName" to game.whiteName.take(40).ifBlank { "White" },
                "blackName" to game.blackName.take(40).ifBlank { "Black" },
                "result" to game.result.take(20),
                "timeControl" to game.timeControl.take(20),
                "movesSan" to game.movesSan.take(10000),
                "finalFen" to game.finalFen.take(120),
                "accuracyWhite" to game.accuracyWhite.coerceIn(0, 100),
                "accuracyBlack" to game.accuracyBlack.coerceIn(0, 100),
                "brilliantCount" to game.brilliantCount.coerceAtLeast(0),
                "blunderCount" to game.blunderCount.coerceAtLeast(0),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Public Leaderboard & Search ---

    suspend fun getPublicProfile(uid: String): Result<PublicProfile?> = try {
        Result.success(
            db.collection("publicProfiles").document(uid).get().await()
                .toObject(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "publicProfiles/$uid")
        Result.failure(e)
    }

    suspend fun fetchLeaderboard(): Result<List<PublicProfile>> = try {
        Result.success(
            db.collection("publicProfiles")
                .whereEqualTo("publicVisible", true)
                .limit(100)
                .get()
                .await()
                .toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.rapidRating }
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "publicProfiles")
        Result.failure(e)
    }

    /** Top players, re-read once a minute while something is collecting. */
    fun observeLeaderboard(): Flow<List<PublicProfile>> = flow {
        while (auth.currentUser != null) {
            fetchLeaderboard().onSuccess { emit(it) }
            delay(LEADERBOARD_REFRESH_MS)
        }
    }

    /** Caption and picture are written separately so rating updates never depend on them. */
    suspend fun updateProfileCard(caption: String, avatarB64: String, targetUid: String? = null): Result<Unit> {
        val uid = targetUid ?: currentUserId() ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("publicProfiles").document(uid).update(
                mapOf(
                    "caption" to caption.trim().take(80),
                    "avatarB64" to avatarB64,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "publicProfiles/$uid")
            Result.failure(e)
        }
    }

    // --- Admin: player Elo ---

    suspend fun adminListUsers(): Result<List<UserProfile>> = try {
        Result.success(
            db.collection("users").limit(500).get().await()
                .toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.rapidRating }
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "users")
        Result.failure(e)
    }

    suspend fun adminSetElo(user: UserProfile, elo: Int): Result<Unit> {
        val uid = user.docId.ifBlank { user.userId }
        val value = elo.coerceIn(100, 4000).toLong()
        return try {
            val publicRef = db.collection("publicProfiles").document(uid)
            val hasPublic = publicRef.get().await().exists()
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "rapidRating" to value,
                    "blitzRating" to value,
                    "bulletRating" to value,
                    "peakRapid" to maxOf(user.peakRapid, value),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (hasPublic) {
                batch.update(
                    publicRef,
                    mapOf(
                        "rapidRating" to value,
                        "blitzRating" to value,
                        "bulletRating" to value,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Online Play ---

    fun observeOpenMatches(): Flow<List<OnlineMatch>> = flow {
        if (auth.currentUser == null) {
            emit(emptyList())
            return@flow
        }
        val path = "onlineMatches"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "WAITING")
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyMatches(uid: String): Flow<List<OnlineMatch>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "onlineMatches"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMatch(matchId: String): Flow<OnlineMatch?> = flow {
        if (matchId.isBlank() || auth.currentUser == null) {
            emit(null)
            return@flow
        }
        val path = "onlineMatches/$matchId"
        emitAll(
            db.collection("onlineMatches").document(matchId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createOnlineMatch(
        username: String,
        timeControlSec: Int,
        openLobby: Boolean,
        playerElo: Int = 700,
        playerTitle: String = "",
        playerIsAdmin: Boolean = false
    ): Result<OnlineMatch> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("onlineMatches").document()
        val joinCode = randomCode(6)
        val tcSec = timeControlSec.coerceIn(60, 7200).toLong()
        val ms = tcSec * 1000L
        return try {
            val payload = mapOf(
                "joinCode" to joinCode,
                "status" to "WAITING",
                "hostUid" to uid,
                "memberUids" to listOf(uid),
                "whiteUid" to uid,
                "whiteName" to username.ifBlank { "Host" }.take(40),
                "turn" to "WHITE",
                "fen" to ChessEngine.START_FEN,
                "movesUci" to "",
                "lastMoveUci" to "",
                "timeControlSec" to tcSec,
                "whiteRemainingMs" to ms,
                "blackRemainingMs" to ms,
                "openLobby" to openLobby,
                "whiteElo" to playerElo.toLong().coerceIn(100, 4000),
                "whiteTitle" to playerTitle.take(20),
                "whiteIsAdmin" to playerIsAdmin,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val match = OnlineMatch(
                docId = docRef.id,
                joinCode = joinCode,
                status = "WAITING",
                hostUid = uid,
                memberUids = listOf(uid),
                whiteUid = uid,
                whiteName = username.ifBlank { "Host" }.take(40),
                turn = "WHITE",
                fen = ChessEngine.START_FEN,
                timeControlSec = tcSec,
                whiteRemainingMs = ms,
                blackRemainingMs = ms,
                openLobby = openLobby,
                whiteElo = playerElo.toLong().coerceIn(100, 4000),
                whiteTitle = playerTitle.take(20),
                whiteIsAdmin = playerIsAdmin
            )
            Result.success(match)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinOnlineMatchById(
        matchId: String,
        username: String,
        playerElo: Int = 700,
        playerTitle: String = "",
        playerIsAdmin: Boolean = false
    ): Result<OnlineMatch> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("onlineMatches").document(matchId)
        return try {
            val joined = db.runTransaction { tx ->
                val snap = tx.get(docRef)
                val match = snap.toObject(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("MATCH_NOT_FOUND")
                if (match.hostUid == uid || uid in match.memberUids) {
                    return@runTransaction match
                }
                if (match.status != "WAITING") throw IllegalStateException("MATCH_FULL")
                tx.update(
                    docRef,
                    mapOf(
                        "guestUid" to uid,
                        "memberUids" to listOf(match.hostUid, uid),
                        "blackName" to username.ifBlank { "Guest" }.take(40),
                        "blackElo" to playerElo.toLong().coerceIn(100, 4000),
                        "blackTitle" to playerTitle.take(20),
                        "blackIsAdmin" to playerIsAdmin,
                        "status" to "ACTIVE",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                match.copy(
                    guestUid = uid,
                    memberUids = listOf(match.hostUid, uid),
                    blackName = username.ifBlank { "Guest" }.take(40),
                    blackElo = playerElo.toLong().coerceIn(100, 4000),
                    blackTitle = playerTitle.take(20),
                    blackIsAdmin = playerIsAdmin,
                    status = "ACTIVE"
                )
            }.await()
            Result.success(joined)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinOnlineMatchByCode(
        rawCode: String,
        username: String,
        playerElo: Int = 700,
        playerTitle: String = "",
        playerIsAdmin: Boolean = false
    ): Result<OnlineMatch> {
        val code = rawCode.trim().uppercase()
        if (code.length != 6) return Result.failure(IllegalArgumentException("INVALID_CODE"))
        return try {
            val snap = db.collection("onlineMatches")
                .whereEqualTo("status", "WAITING")
                .whereEqualTo("joinCode", code)
                .limit(1)
                .get()
                .await()
            val doc = snap.documents.firstOrNull()
                ?: return Result.failure(IllegalStateException("MATCH_NOT_FOUND"))
            joinOnlineMatchById(doc.id, username, playerElo, playerTitle, playerIsAdmin)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "onlineMatches")
            Result.failure(e)
        }
    }

    suspend fun submitOnlineMove(
        matchId: String,
        newFen: String,
        movesUci: String,
        lastMoveUci: String,
        nextTurn: String,
        whiteRemainingMs: Long,
        blackRemainingMs: Long,
        isFinished: Boolean,
        winnerUid: String,
        resultReason: String
    ): Result<Unit> {
        val path = "onlineMatches/$matchId"
        return try {
            val map = mutableMapOf<String, Any>(
                "fen" to newFen.take(120),
                "movesUci" to movesUci.take(10000),
                "lastMoveUci" to lastMoveUci.take(10),
                "turn" to nextTurn,
                "whiteRemainingMs" to whiteRemainingMs.coerceAtLeast(0L),
                "blackRemainingMs" to blackRemainingMs.coerceAtLeast(0L),
                "drawOfferBy" to "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isFinished) {
                map["status"] = "FINISHED"
                map["winnerUid"] = winnerUid.take(128)
                map["resultReason"] = resultReason.take(40)
            }
            db.document(path).update(map).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun finishOnlineMatch(matchId: String, winnerUid: String, reason: String): Result<Unit> {
        val path = "onlineMatches/$matchId"
        return try {
            db.document(path).update(
                mapOf(
                    "status" to "FINISHED",
                    "winnerUid" to winnerUid.take(128),
                    "resultReason" to reason.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelWaitingMatch(matchId: String): Result<Unit> {
        val path = "onlineMatches/$matchId"
        return try {
            db.document(path).update(
                mapOf(
                    "status" to "FINISHED",
                    "resultReason" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleDrawOffer(matchId: String, offerByUid: String): Result<Unit> {
        val path = "onlineMatches/$matchId"
        return try {
            db.document(path).update(
                mapOf("drawOfferBy" to offerByUid.take(128))
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Global Free Trial Premium Window (Admin-controlled) ---

    fun observeGlobalTrial(): Flow<GlobalTrialConfig?> = flow {
        if (auth.currentUser == null) {
            emit(null)
            return@flow
        }
        val path = "appConfig/globalTrial"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(GlobalTrialConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun setGlobalTrial(durationDays: Int, label: String): Result<GlobalTrialConfig> =
        setGlobalTrialMinutes(durationDays.coerceIn(0, 3650).toLong() * 1440L, label, indefinite = false)

    suspend fun setGlobalTrialMinutes(
        durationMinutes: Long,
        label: String,
        indefinite: Boolean = false
    ): Result<GlobalTrialConfig> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "appConfig/globalTrial"
        val cleanMinutes = durationMinutes.coerceIn(0L, 3650L * 1440L)
        val untilMillis = when {
            indefinite -> 4_102_444_800_000L // Year 2100 UTC (until Admin turns it off)
            cleanMinutes <= 0L -> 0L
            else -> System.currentTimeMillis() + cleanMinutes * 60_000L
        }
        val storedDays = if (indefinite) 3650L else ((cleanMinutes + 1439L) / 1440L).coerceIn(0L, 3650L)
        val cleanLabel = label.trim().take(80)
        return try {
            val payload = mapOf(
                "trialUntilMillis" to untilMillis,
                "durationDays" to storedDays,
                "label" to cleanLabel,
                "startedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.document(path).set(payload).await()
            Result.success(
                GlobalTrialConfig(
                    docId = "globalTrial",
                    trialUntilMillis = untilMillis,
                    durationDays = storedDays,
                    label = cleanLabel,
                    startedByUid = uid
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun stopGlobalTrial(): Result<GlobalTrialConfig> =
        setGlobalTrialMinutes(0L, "", indefinite = false)

    // --- Admin Premium Codes (Key + Days, ZERO real money) ---

    fun observeAdminCodes(): Flow<List<PremiumCode>> = flow {
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "premiumCodes"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(PremiumCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (isCurrentUserAdmin()) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createPremiumCode(
        customKey: String,
        durationDays: Int,
        maxUses: Int,
        note: String
    ): Result<PremiumCode> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val normalized = customKey.trim().uppercase()
            .ifBlank { "LARP-${randomCode(4)}-${randomCode(4)}" }
        if (!normalized.matches(Regex("^[A-Z0-9\\-]{6,32}$"))) {
            return Result.failure(IllegalArgumentException("INVALID_KEY_FORMAT"))
        }
        val days = durationDays.coerceIn(1, 3650).toLong()
        val uses = maxUses.coerceIn(1, 1000).toLong()
        val cleanNote = note.trim().take(120)
        val path = "premiumCodes/$normalized"
        return try {
            val docRef = db.collection("premiumCodes").document(normalized)
            val exists = docRef.get().await().exists()
            if (exists) return Result.failure(IllegalStateException("CODE_EXISTS"))
            val payload = mapOf(
                "code" to normalized,
                "durationDays" to days,
                "maxUses" to uses,
                "usedCount" to 0L,
                "note" to cleanNote,
                "revoked" to false,
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(
                PremiumCode(
                    docId = normalized,
                    code = normalized,
                    durationDays = days,
                    maxUses = uses,
                    usedCount = 0L,
                    note = cleanNote,
                    revoked = false,
                    createdByUid = uid
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setCodeRevoked(codeId: String, revoked: Boolean): Result<Unit> {
        val path = "premiumCodes/$codeId"
        return try {
            db.document(path).update(
                mapOf(
                    "revoked" to revoked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically redeems an Admin-issued Premium Code via Firestore Transaction.
     * Enforces: code exists, not revoked, remaining uses > 0, not already redeemed by this user.
     */
    suspend fun redeemPremiumCode(rawCode: String): Result<Pair<Int, Long>> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val codeId = rawCode.trim().uppercase()
        if (!codeId.matches(Regex("^[A-Z0-9\\-]{6,32}$"))) {
            return Result.failure(IllegalArgumentException("INVALID_CODE"))
        }
        val codeRef = db.collection("premiumCodes").document(codeId)
        val receiptRef = db.collection("codeRedemptions").document("${codeId}_$uid")
        val userRef = db.collection("users").document(uid)
        val publicRef = db.collection("publicProfiles").document(uid)
        return try {
            val result = db.runTransaction { tx ->
                val codeSnap = tx.get(codeRef)
                if (!codeSnap.exists()) throw IllegalStateException("CODE_NOT_FOUND")
                val code = codeSnap.toObject(PremiumCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("CODE_NOT_FOUND")
                if (code.revoked) throw IllegalStateException("CODE_REVOKED")
                if (code.usedCount >= code.maxUses) throw IllegalStateException("CODE_EXHAUSTED")

                val receiptSnap = tx.get(receiptRef)
                if (receiptSnap.exists()) throw IllegalStateException("ALREADY_REDEEMED")

                val userSnap = tx.get(userRef)
                val currentUntil = (userSnap.get("premiumUntilMillis") as? Number)?.toLong() ?: 0L
                val now = System.currentTimeMillis()
                val base = if (currentUntil > now) currentUntil else now
                val newUntil = base + code.durationDays * 86_400_000L

                tx.set(
                    receiptRef,
                    mapOf(
                        "codeId" to codeId,
                        "userId" to uid,
                        "durationDays" to code.durationDays,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    codeRef,
                    mapOf(
                        "usedCount" to (code.usedCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "premiumUntilMillis" to newUntil,
                        "lastRedeemedCodeId" to codeId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    publicRef,
                    mapOf(
                        "proBadge" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                code.durationDays.toInt() to newUntil
            }.await()
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codeRef.path)
            Result.failure(e)
        }
    }

    // --- Social Friends System ---

    fun observeFriendRequests(uid: String): Flow<List<FriendRequest>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "friendRequests"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFriendships(uid: String): Flow<List<Friendship>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "friendships"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Friendship::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.friendUsernameFor(uid).lowercase() }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendFriendRequest(
        targetUid: String,
        targetUsername: String,
        myUsername: String
    ): Result<Unit> {
        val myUid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (targetUid.isBlank() || targetUid == myUid) {
            return Result.failure(IllegalArgumentException("Cannot add yourself"))
        }
        val pairId = friendPairIdFor(myUid, targetUid)
        val path = "friendRequests/$pairId"
        return try {
            val friendSnap = db.collection("friendships").document(pairId).get().await()
            if (friendSnap.exists()) {
                return Result.failure(IllegalStateException("ALREADY_FRIENDS"))
            }
            val reqRef = db.collection("friendRequests").document(pairId)
            val existing = reqRef.get().await()
            if (existing.exists()) {
                return Result.failure(IllegalStateException("REQUEST_EXISTS"))
            }
            val members = if (myUid < targetUid) listOf(myUid, targetUid) else listOf(targetUid, myUid)
            val payload = mapOf(
                "fromUid" to myUid,
                "toUid" to targetUid,
                "fromUsername" to myUsername.ifBlank { "Player" }.take(20),
                "toUsername" to targetUsername.ifBlank { "Player" }.take(20),
                "status" to "PENDING",
                "memberUids" to members,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            reqRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(request: FriendRequest): Result<Unit> {
        val myUid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (request.toUid != myUid) {
            return Result.failure(IllegalStateException("Only the recipient can accept this request"))
        }
        val pairId = friendPairIdFor(request.fromUid, request.toUid)
        val reqRef = db.collection("friendRequests").document(pairId)
        val friendRef = db.collection("friendships").document(pairId)
        return try {
            val firstIsFrom = request.fromUid < request.toUid
            val uidA = if (firstIsFrom) request.fromUid else request.toUid
            val uidB = if (firstIsFrom) request.toUid else request.fromUid
            val nameA = (if (firstIsFrom) request.fromUsername else request.toUsername).ifBlank { "Player" }.take(20)
            val nameB = (if (firstIsFrom) request.toUsername else request.fromUsername).ifBlank { "Player" }.take(20)

            val batch = db.batch()
            batch.set(
                friendRef,
                mapOf(
                    "uidA" to uidA,
                    "uidB" to uidB,
                    "usernameA" to nameA,
                    "usernameB" to nameB,
                    "memberUids" to listOf(uidA, uidB),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.delete(reqRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, friendRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteFriendRequest(pairId: String): Result<Unit> {
        if (pairId.isBlank()) return Result.failure(IllegalArgumentException("Invalid request"))
        val path = "friendRequests/$pairId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriend(pairId: String): Result<Unit> {
        if (pairId.isBlank()) return Result.failure(IllegalArgumentException("Invalid friend"))
        val path = "friendships/$pairId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun randomCode(length: Int): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            repeat(length) { append(chars[Random.nextInt(chars.length)]) }
        }
    }
}
