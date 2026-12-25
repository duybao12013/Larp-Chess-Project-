package com.example.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.util.Patterns
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

object AccountAuthHelper {
    const val SYNTHETIC_EMAIL_DOMAIN = "accounts.larpchess.app"
    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{3,20}$")
    private val EMAIL_FALLBACK_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun sanitizeUsername(raw: String): String =
        raw.filter { it.isLetterOrDigit() || it == '_' }.take(20)

    fun isValidUsername(username: String): Boolean = USERNAME_REGEX.matches(username.trim())

    fun isSyntheticEmail(email: String?): Boolean =
        !email.isNullOrBlank() && email.lowercase().endsWith("@$SYNTHETIC_EMAIL_DOMAIN")

    fun isValidEmail(email: String): Boolean {
        val clean = email.trim()
        if (clean.isBlank() || clean.length > 120) return false
        return try {
            Patterns.EMAIL_ADDRESS.matcher(clean).matches()
        } catch (_: Exception) {
            EMAIL_FALLBACK_REGEX.matches(clean)
        }
    }

    fun usernameToAliasEmail(username: String): String =
        "u_${username.trim().lowercase()}@$SYNTHETIC_EMAIL_DOMAIN"

    fun resolveAuthEmail(identifier: String): String {
        val clean = identifier.trim()
        return if (clean.contains("@")) clean.lowercase() else usernameToAliasEmail(clean)
    }

    suspend fun signUpWithUsernamePassword(
        rawUsername: String,
        password: String
    ): Result<FirebaseUser> {
        val username = rawUsername.trim()
        if (!isValidUsername(username)) {
            return Result.failure(IllegalArgumentException("INVALID_USERNAME"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("WEAK_PASSWORD"))
        }
        return try {
            val authEmail = usernameToAliasEmail(username)
            val result = Firebase.auth.createUserWithEmailAndPassword(authEmail, password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Account creation returned empty user"))
            try {
                val req = UserProfileChangeRequest.Builder()
                    .setDisplayName(username)
                    .build()
                user.updateProfile(req).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("Auth", "Could not set display name immediately: ${e.message}")
            }
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Sign-up failed", e)
            Result.failure(e)
        }
    }

    suspend fun signInWithIdentifierPassword(
        identifier: String,
        password: String
    ): Result<FirebaseUser> {
        val cleanId = identifier.trim()
        if (cleanId.isBlank()) return Result.failure(IllegalArgumentException("INVALID_USERNAME"))
        if (password.isBlank()) return Result.failure(IllegalArgumentException("MISSING_PASSWORD"))
        return try {
            val authEmail = resolveAuthEmail(cleanId)
            val result = Firebase.auth.signInWithEmailAndPassword(authEmail, password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Sign-in returned empty user"))
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Sign-in failed", e)
            Result.failure(e)
        }
    }

    suspend fun sendPasswordResetToEmail(rawEmail: String): Result<Unit> {
        val email = rawEmail.trim().lowercase()
        if (!isValidEmail(email) || isSyntheticEmail(email)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        return try {
            Firebase.auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Password reset email failed", e)
            Result.failure(e)
        }
    }

    suspend fun linkRecoveryEmail(rawEmail: String): Result<Unit> {
        val email = rawEmail.trim().lowercase()
        if (!isValidEmail(email) || isSyntheticEmail(email)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("NOT_SIGNED_IN"))
        return try {
            user.verifyBeforeUpdateEmail(email).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "verifyBeforeUpdateEmail failed", e)
            Result.failure(e)
        }
    }

    suspend fun resendVerificationEmail(): Result<Unit> {
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("NOT_SIGNED_IN"))
        if (isSyntheticEmail(user.email)) {
            return Result.failure(IllegalArgumentException("NO_RECOVERY_EMAIL"))
        }
        return try {
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "sendEmailVerification failed", e)
            Result.failure(e)
        }
    }

    suspend fun reloadCurrentUser(): Result<FirebaseUser?> {
        val user = Firebase.auth.currentUser ?: return Result.success(null)
        return try {
            user.reload().await()
            Result.success(Firebase.auth.currentUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "User reload failed: ${e.message}")
            Result.failure(e)
        }
    }

    fun signOut(scope: CoroutineScope, onComplete: () -> Unit = {}) {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    Firebase.auth.signOut()
                } catch (e: Exception) {
                    Log.w("Auth", "Sign-out error: ${e.message}")
                } finally {
                    onComplete()
                }
            }
        }
    }

    fun friendlyAuthError(error: Throwable, isVi: Boolean): String {
        when (error.message) {
            "INVALID_USERNAME" -> return if (isVi) "Tên đăng nhập cần 3–20 ký tự (chữ, số, _)." else "Username must be 3–20 letters, numbers, or _."
            "WEAK_PASSWORD" -> return if (isVi) "Mật khẩu cần ít nhất 6 ký tự." else "Password must be at least 6 characters."
            "MISSING_PASSWORD" -> return if (isVi) "Vui lòng nhập mật khẩu." else "Please enter your password."
            "INVALID_EMAIL" -> return if (isVi) "Vui lòng nhập email hợp lệ." else "Please enter a valid email address."
            "NO_RECOVERY_EMAIL" -> return if (isVi) "Hãy thêm email khôi phục trước." else "Add a recovery email first."
            "NOT_SIGNED_IN" -> return if (isVi) "Vui lòng đăng nhập trước." else "Please sign in first."
        }
        val code = (error as? FirebaseAuthException)?.errorCode
        return when (code) {
            "ERROR_OPERATION_NOT_ALLOWED" -> if (isVi) {
                "Chưa bật Email/Password trong Firebase Console (Authentication → Sign-in method)."
            } else {
                "Enable Email/Password in Firebase Console (Authentication → Sign-in method) to use User:Pass login."
            }
            "ERROR_EMAIL_ALREADY_IN_USE" -> if (isVi) "Tên đăng nhập hoặc email đã tồn tại." else "That username or email is already in use."
            "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> if (isVi) {
                "Sai tên đăng nhập/email hoặc mật khẩu."
            } else {
                "Invalid username/email or password."
            }
            "ERROR_WEAK_PASSWORD" -> if (isVi) "Mật khẩu quá yếu (tối thiểu 6 ký tự)." else "Password is too weak (min 6 characters)."
            "ERROR_INVALID_EMAIL" -> if (isVi) "Định dạng email không hợp lệ." else "Invalid email address format."
            "ERROR_REQUIRES_RECENT_LOGIN" -> if (isVi) {
                "Vì lý do bảo mật, hãy đăng xuất rồi đăng nhập lại trước khi đổi email."
            } else {
                "For security, please sign out and sign back in before changing your email."
            }
            "ERROR_TOO_MANY_REQUESTS" -> if (isVi) "Thử quá nhiều lần. Vui lòng đợi một chút." else "Too many attempts. Please wait a moment."
            else -> error.localizedMessage ?: if (isVi) "Lỗi xác thực." else "Authentication failed."
        }
    }
}
