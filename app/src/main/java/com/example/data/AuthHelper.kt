package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

internal const val USER_AUTH_DOMAIN = "accounts.larpchess.invalid"

private fun usernameAuthEmail(username: String): String =
    "${username.trim().lowercase()}@$USER_AUTH_DOMAIN"

fun authenticateWithUsername(
    context: Context,
    username: String,
    password: String,
    createAccount: Boolean,
    scope: CoroutineScope,
    onSuccess: (isNewAccount: Boolean) -> Unit,
    onError: (String) -> Unit
) {
    val cleanUsername = username.trim()
    if (!cleanUsername.matches(Regex("^[a-zA-Z0-9_]{3,20}$"))) {
        onError("Username must be 3-20 letters, numbers, or underscores")
        return
    }
    if (password.length < 6) {
        onError("Password must be at least 6 characters")
        return
    }

    scope.launch {
        try {
            val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
            val lock = FirebaseFirestore.getInstance(databaseId)
                .collection("usernames")
                .document(cleanUsername.lowercase())
                .get()
                .await()
            if (createAccount && lock.exists()) {
                onError("Username is already taken")
                return@launch
            }
            val email = if (createAccount) usernameAuthEmail(cleanUsername)
            else lock.getString("authEmail")
                ?.takeIf { it.endsWith("@$USER_AUTH_DOMAIN", ignoreCase = true) }
                ?: usernameAuthEmail(cleanUsername)
            if (createAccount) {
                val user = Firebase.auth.createUserWithEmailAndPassword(email, password).await().user
                    ?: error("Account creation returned no user")
                val profile = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanUsername)
                    .build()
                user.updateProfile(profile).await()
            } else {
                Firebase.auth.signInWithEmailAndPassword(email, password).await()
            }
            onSuccess(createAccount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Username/password authentication failed", e)
            onError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOutAccount(onComplete: () -> Unit = {}) {
    Firebase.auth.signOut()
    onComplete()
}
