package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

const val ADMIN_ACCOUNT_EMAIL = "u_larp@accounts.larpchess.app"

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = try { FirebaseAuth.getInstance() } catch (_: Exception) { null }
    val currentUser = auth?.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val username: String = "",
    val usernameLower: String = "",
    val displayName: String = "",
    val email: String = "",
    val emailVerified: Boolean = false,
    val rapidRating: Long = 1200L,
    val blitzRating: Long = 1000L,
    val bulletRating: Long = 900L,
    val puzzleRating: Long = 850L,
    val puzzleStreak: Long = 0L,
    val gamesPlayed: Long = 0L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val premiumUntilMillis: Long = 0L,
    val lastRedeemedCodeId: String = "",
    val boardTheme: String = "classic",
    val pieceStyle: String = "classic",
    val onlineGamesPlayed: Long = 0L,
    val startingTierChosen: Boolean = false,
    val skillTier: String = "",
    val rankTitle: String = "",
    val imWinsCount: Long = 0L,
    val cmWinsCount: Long = 0L,
    val hasBeatenAdmin: Boolean = false,
    val peakRapid: Long = 700L,
    val currentWinStreak: Long = 0L,
    val bestWinStreak: Long = 0L,
    val lastEloDelta: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasActivePremium(): Boolean = premiumUntilMillis > System.currentTimeMillis()
    fun premiumDaysRemaining(): Int {
        val diff = premiumUntilMillis - System.currentTimeMillis()
        if (diff <= 0L) return 0
        return ((diff + 86_399_999L) / 86_400_000L).toInt()
    }
}

@Keep
@IgnoreExtraProperties
data class GlobalTrialConfig(
    @DocumentId val docId: String = "globalTrial",
    val trialUntilMillis: Long = 0L,
    val label: String = "",
    val durationDays: Long = 0L,
    val startedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isActive(): Boolean = trialUntilMillis > System.currentTimeMillis()
    fun isIndefinite(): Boolean = trialUntilMillis >= 4_000_000_000_000L
    fun daysRemaining(): Int {
        val diff = trialUntilMillis - System.currentTimeMillis()
        if (diff <= 0L) return 0
        return ((diff + 86_399_999L) / 86_400_000L).toInt()
    }
    fun remainingLabel(isVi: Boolean): String {
        if (!isActive()) return if (isVi) "Đã tắt" else "Off"
        if (isIndefinite()) return if (isVi) "Mở cho đến khi tắt" else "Open until turned off"
        val diffMs = (trialUntilMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val totalMins = (diffMs + 59_999L) / 60_000L
        val days = totalMins / 1440L
        val hours = (totalMins % 1440L) / 60L
        val mins = totalMins % 60L
        return when {
            days > 0L -> if (isVi) "Còn ${days} ngày ${hours}g" else "${days}d ${hours}h left"
            hours > 0L -> if (isVi) "Còn ${hours}g ${mins}p" else "${hours}h ${mins}m left"
            else -> if (isVi) "Còn ${mins}p" else "${mins}m left"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val username: String = "",
    val usernameLower: String = "",
    val rapidRating: Long = 1200L,
    val blitzRating: Long = 1000L,
    val bulletRating: Long = 900L,
    val puzzleRating: Long = 850L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val proBadge: Boolean = false,
    val publicVisible: Boolean = true,
    val rankTitle: String = "",
    val hasBeatenAdmin: Boolean = false,
    val isAdminBadge: Boolean = false,
    val caption: String = "",
    val avatarB64: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedGame(
    @DocumentId val docId: String = "",
    val mode: String = "",
    val whiteName: String = "",
    val blackName: String = "",
    val result: String = "",
    val timeControl: String = "",
    val movesSan: String = "",
    val finalFen: String = "",
    val accuracyWhite: Long = 0L,
    val accuracyBlack: Long = 0L,
    val brilliantCount: Long = 0L,
    val blunderCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineMatch(
    @DocumentId val docId: String = "",
    val joinCode: String = "",
    val status: String = "WAITING",
    val hostUid: String = "",
    val guestUid: String = "",
    val memberUids: List<String> = emptyList(),
    val whiteUid: String = "",
    val whiteName: String = "",
    val blackName: String = "",
    val turn: String = "WHITE",
    val fen: String = "",
    val movesUci: String = "",
    val lastMoveUci: String = "",
    val timeControlSec: Long = 600L,
    val whiteRemainingMs: Long = 600_000L,
    val blackRemainingMs: Long = 600_000L,
    val winnerUid: String = "",
    val resultReason: String = "",
    val drawOfferBy: String = "",
    val openLobby: Boolean = true,
    val whiteElo: Long = 700L,
    val blackElo: Long = 700L,
    val whiteTitle: String = "",
    val blackTitle: String = "",
    val whiteIsAdmin: Boolean = false,
    val blackIsAdmin: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PremiumCode(
    @DocumentId val docId: String = "",
    val code: String = "",
    val durationDays: Long = 30L,
    val maxUses: Long = 1L,
    val usedCount: Long = 0L,
    val note: String = "",
    val revoked: Boolean = false,
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun remainingUses(): Long = (maxUses - usedCount).coerceAtLeast(0L)
}

@Keep
@IgnoreExtraProperties
data class CodeRedemption(
    @DocumentId val docId: String = "",
    val codeId: String = "",
    val userId: String = "",
    val durationDays: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun friendPairIdFor(uidA: String, uidB: String): String =
    if (uidA < uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"

@Keep
@IgnoreExtraProperties
data class FriendRequest(
    @DocumentId val docId: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val fromUsername: String = "",
    val toUsername: String = "",
    val status: String = "PENDING",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Friendship(
    @DocumentId val docId: String = "",
    val uidA: String = "",
    val uidB: String = "",
    val usernameA: String = "",
    val usernameB: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun friendUidFor(myUid: String): String = if (uidA == myUid) uidB else uidA
    fun friendUsernameFor(myUid: String): String = if (uidA == myUid) usernameB else usernameA
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
