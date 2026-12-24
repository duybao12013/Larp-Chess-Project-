package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

object CustomMediaStorage {
    private const val MAX_AUDIO_BYTES = 12L * 1024L * 1024L // 12 MB safety cap
    private const val MAX_IMAGE_BYTES = 8L * 1024L * 1024L  // 8 MB safety cap

    suspend fun copyAudioFromUri(context: Context, uri: Uri, baseName: String): Result<String> =
        copyFromUri(context, uri, "custom_audio", "$baseName.mp3", MAX_AUDIO_BYTES)

    suspend fun copyIconFromUri(context: Context, uri: Uri): Result<String> =
        copyFromUri(context, uri, "custom_media", "custom_icon.img", MAX_IMAGE_BYTES)

    private suspend fun copyFromUri(
        context: Context,
        uri: Uri,
        dirName: String,
        fileName: String,
        maxBytes: Long
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, dirName).apply { mkdirs() }
            val tempFile = File(dir, "$fileName.tmp")
            val destFile = File(dir, fileName)
            var total = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) {
                            throw IllegalArgumentException("File exceeds ${maxBytes / (1024 * 1024)} MB limit")
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: throw IllegalStateException("Unable to read selected file")
            if (total == 0L) {
                tempFile.delete()
                throw IllegalArgumentException("Selected file is empty")
            }
            if (destFile.exists()) destFile.delete()
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }
            destFile.absolutePath
        }
    }

    fun deleteIfExists(path: String) {
        if (path.isBlank()) return
        try {
            val file = File(path)
            if (file.exists()) file.delete()
        } catch (_: Exception) {}
    }

    fun exists(path: String): Boolean = path.isNotBlank() && File(path).let { it.exists() && it.length() > 0L }
}

object LocalAdminAuth {
    private const val PLACEHOLDER_USER = "YOUR_SECRET_ADMIN_USERNAME"
    private const val PLACEHOLDER_PASS = "YOUR_SECRET_ADMIN_PASSWORD"

    fun areSecretsConfigured(secretUsername: String, secretPassword: String): Boolean {
        val u = secretUsername.trim()
        val p = secretPassword
        return u.isNotBlank() &&
            p.isNotBlank() &&
            !u.equals(PLACEHOLDER_USER, ignoreCase = true) &&
            !p.equals(PLACEHOLDER_PASS, ignoreCase = true)
    }

    /**
     * Constant-time SHA-256 verification against AI Studio Secrets injected via BuildConfig.
     * Rejects blank or unconfigured placeholder values so nobody can bypass the secret gate.
     */
    fun verifyAgainstSecrets(
        usernameInput: String,
        passwordInput: String,
        secretUsername: String,
        secretPassword: String
    ): Boolean {
        if (!areSecretsConfigured(secretUsername, secretPassword)) return false
        val md = MessageDigest.getInstance("SHA-256")
        val inputUserDigest = md.digest(usernameInput.trim().toByteArray(Charsets.UTF_8))
        md.reset()
        val secretUserDigest = md.digest(secretUsername.trim().toByteArray(Charsets.UTF_8))
        md.reset()
        val inputPassDigest = md.digest(passwordInput.toByteArray(Charsets.UTF_8))
        md.reset()
        val secretPassDigest = md.digest(secretPassword.toByteArray(Charsets.UTF_8))
        val userMatch = MessageDigest.isEqual(inputUserDigest, secretUserDigest)
        val passMatch = MessageDigest.isEqual(inputPassDigest, secretPassDigest)
        return userMatch && passMatch
    }
}
