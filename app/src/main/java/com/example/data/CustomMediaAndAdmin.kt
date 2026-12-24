package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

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
    private const val ITERATIONS = 12000

    fun createSaltBase64(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val md = MessageDigest.getInstance("SHA-256")
        var digest = md.digest(salt + password.toByteArray(Charsets.UTF_8))
        repeat(ITERATIONS) {
            md.reset()
            md.update(salt)
            digest = md.digest(digest)
        }
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    fun verify(
        usernameInput: String,
        passwordInput: String,
        storedUsername: String,
        storedSalt: String,
        storedHash: String
    ): Boolean {
        if (storedUsername.isBlank() || storedSalt.isBlank() || storedHash.isBlank()) return false
        val userMatch = usernameInput.trim().equals(storedUsername.trim(), ignoreCase = true)
        val computed = hashPassword(passwordInput, storedSalt)
        val expectedBytes = Base64.decode(storedHash, Base64.NO_WRAP)
        val actualBytes = Base64.decode(computed, Base64.NO_WRAP)
        return userMatch && MessageDigest.isEqual(expectedBytes, actualBytes)
    }
}
