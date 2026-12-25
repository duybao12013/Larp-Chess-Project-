package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.annotation.RawRes
import com.example.R
import java.io.File
import java.util.Collections

enum class SfxType {
    MOVE_SELF,
    MOVE_OPPONENT,
    CAPTURE,
    CASTLE,
    CHECK,
    PROMOTE,
    PREMOVE,
    ILLEGAL,
    DRAW_OFFER,
    CLICK,
    NOTIFICATION,
    GAME_START,
    GAME_END,
    GAME_WIN,
    GAME_LOSE,
    GAME_DRAW,
    TEN_SECONDS,
    COUNTDOWN_BLIP,
    COUNTDOWN_GO,
    BRILLIANT,
    PUZZLE_CORRECT,
    PUZZLE_INCORRECT,
    LESSON_PASS,
    LESSON_FAIL,
    TRAINING_GOOD,
    TRAINING_OK,
    TRAINING_BAD,
    BONUS_POINTS,
    MILESTONE,
    REWARD_APPEARS,
    LEVEL_UP,
    TIER_UP,
    PODIUM,
    POINTS_HIT
}

class ChessFeedback(private val context: Context) {
    private val appContext = context.applicationContext
    private val audioAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool: SoundPool? = try {
        SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(audioAttrs)
            .build()
    } catch (e: Exception) {
        Log.w("ChessFeedback", "SoundPool init failed: ${e.message}")
        null
    }

    private val soundIds = mutableMapOf<Int, Int>()
    private val loadedSoundIds: MutableSet<Int> = Collections.synchronizedSet(mutableSetOf())
    private val activeSfxPlayers: MutableSet<MediaPlayer> = Collections.synchronizedSet(mutableSetOf())
    private var activeVoicePlayer: MediaPlayer? = null

    init {
        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSoundIds.add(sampleId)
            } else {
                Log.w("ChessFeedback", "SoundPool failed to load sampleId=$sampleId status=$status")
            }
        }
        val preload = listOf(
            R.raw.move_self,
            R.raw.move_opponent,
            R.raw.capture,
            R.raw.castle,
            R.raw.move_check,
            R.raw.promote,
            R.raw.illegal,
            R.raw.click,
            R.raw.notification,
            R.raw.premove,
            R.raw.drawoffer,
            R.raw.game_start,
            R.raw.tenseconds,
            R.raw.countdown_blip,
            R.raw.countdown_go,
            R.raw.puzzle_correct,
            R.raw.puzzle_incorrect,
            R.raw.points_hit_1
        )
        preload.forEach { resId ->
            try {
                soundPool?.load(appContext, resId, 1)?.let { sid ->
                    if (sid > 0) soundIds[resId] = sid
                }
            } catch (e: Exception) {
                Log.w("ChessFeedback", "SoundPool preload failed for $resId: ${e.message}")
            }
        }
    }

    fun playMove(
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        isCapture: Boolean,
        isCheck: Boolean,
        isCastle: Boolean = false,
        isPromotion: Boolean = false,
        isOpponent: Boolean = false,
        customMoveSoundPath: String = "",
        useWittyAlienMove: Boolean = false,
        useLevyMove: Boolean = false
    ) {
        if (soundEnabled) {
            val allowPackOrCustom = !isOpponent
            when {
                allowPackOrCustom && customMoveSoundPath.isNotBlank() && File(customMoveSoundPath).exists() ->
                    playVoiceFile(customMoveSoundPath, 0.95f)
                allowPackOrCustom && useWittyAlienMove ->
                    playVoiceRaw(R.raw.witty_alien_move, 0.95f)
                allowPackOrCustom && useLevyMove ->
                    playVoiceRaw(R.raw.levy_move_rook, 0.95f)
                else -> {
                    val type = when {
                        isCheck -> SfxType.CHECK
                        isPromotion -> SfxType.PROMOTE
                        isCastle -> SfxType.CASTLE
                        isCapture -> SfxType.CAPTURE
                        isOpponent -> SfxType.MOVE_OPPONENT
                        else -> SfxType.MOVE_SELF
                    }
                    playSfx(type)
                }
            }
        }
        if (vibrationEnabled) {
            vibrate(
                when {
                    isCheck -> 65L
                    isPromotion || isCastle -> 42L
                    isCapture -> 34L
                    else -> 18L
                }
            )
        }
    }

    fun playWin(
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        customWinSoundPath: String = "",
        useWittyAlienWin: Boolean = false
    ) {
        if (soundEnabled) {
            when {
                customWinSoundPath.isNotBlank() && File(customWinSoundPath).exists() ->
                    playVoiceFile(customWinSoundPath, 1.0f)
                useWittyAlienWin ->
                    playVoiceRaw(R.raw.witty_alien_win, 1.0f)
                else ->
                    playVoiceRaw(R.raw.game_win, 1.0f)
            }
        }
        if (vibrationEnabled) vibrate(55L)
    }

    fun previewCustomFile(path: String) {
        if (path.isNotBlank() && File(path).exists()) {
            playVoiceFile(path, 1.0f)
        }
    }

    fun previewRaw(@RawRes resId: Int) {
        playVoiceRaw(resId, 1.0f)
    }

    fun stopActiveAudio() {
        stopVoicePlayer()
        val snapshot = synchronized(activeSfxPlayers) { activeSfxPlayers.toList().also { activeSfxPlayers.clear() } }
        snapshot.forEach { mp -> safeRelease(mp) }
    }

    private fun stopVoicePlayer() {
        val current = activeVoicePlayer
        activeVoicePlayer = null
        if (current != null) safeRelease(current)
    }

    fun playEffect(type: SfxType, soundEnabled: Boolean, vibrationEnabled: Boolean = false) {
        if (soundEnabled) playSfx(type)
        if (vibrationEnabled) {
            vibrate(
                when (type) {
                    SfxType.BRILLIANT, SfxType.GAME_WIN, SfxType.LEVEL_UP, SfxType.TIER_UP, SfxType.PODIUM -> 55L
                    SfxType.PUZZLE_INCORRECT, SfxType.LESSON_FAIL, SfxType.ILLEGAL -> 40L
                    SfxType.PUZZLE_CORRECT, SfxType.LESSON_PASS -> 32L
                    else -> 16L
                }
            )
        }
    }

    private fun playSfx(type: SfxType) {
        when (type) {
            SfxType.MOVE_SELF -> playPoolOrFallback(R.raw.move_self, 0.95f)
            SfxType.MOVE_OPPONENT -> playPoolOrFallback(R.raw.move_opponent, 0.9f)
            SfxType.CAPTURE -> playPoolOrFallback(R.raw.capture, 1.0f)
            SfxType.CASTLE -> playPoolOrFallback(R.raw.castle, 1.0f)
            SfxType.CHECK -> playPoolOrFallback(R.raw.move_check, 1.0f)
            SfxType.PROMOTE -> playPoolOrFallback(R.raw.promote, 1.0f)
            SfxType.PREMOVE -> playPoolOrFallback(R.raw.premove, 0.8f)
            SfxType.ILLEGAL -> playPoolOrFallback(R.raw.illegal, 0.9f)
            SfxType.DRAW_OFFER -> playPoolOrFallback(R.raw.drawoffer, 0.9f)
            SfxType.CLICK -> playPoolOrFallback(R.raw.click, 0.55f)
            SfxType.NOTIFICATION -> playPoolOrFallback(R.raw.notification, 0.85f)
            SfxType.GAME_START -> playPoolOrFallback(R.raw.game_start, 0.9f)
            SfxType.TEN_SECONDS -> playPoolOrFallback(R.raw.tenseconds, 0.95f)
            SfxType.COUNTDOWN_BLIP -> playPoolOrFallback(R.raw.countdown_blip, 0.85f)
            SfxType.COUNTDOWN_GO -> playPoolOrFallback(R.raw.countdown_go, 0.95f)
            SfxType.PUZZLE_CORRECT -> playPoolOrFallback(R.raw.puzzle_correct, 0.95f)
            SfxType.PUZZLE_INCORRECT -> playPoolOrFallback(R.raw.puzzle_incorrect, 0.9f)
            SfxType.POINTS_HIT -> playPoolOrFallback(R.raw.points_hit_1, 0.8f)
            // Longer celebratory or outcome fanfares run on the dedicated voice/fanfare channel
            SfxType.GAME_END -> playVoiceRaw(R.raw.game_end)
            SfxType.GAME_WIN -> playVoiceRaw(R.raw.game_win)
            SfxType.GAME_LOSE -> playVoiceRaw(R.raw.game_lose)
            SfxType.GAME_DRAW -> playVoiceRaw(R.raw.game_draw)
            SfxType.BRILLIANT -> playVoiceRaw(R.raw.brilliant)
            SfxType.LESSON_PASS -> playVoiceRaw(R.raw.lesson_pass)
            SfxType.LESSON_FAIL -> playVoiceRaw(R.raw.lesson_fail)
            SfxType.TRAINING_GOOD -> playVoiceRaw(R.raw.training_result_good)
            SfxType.TRAINING_OK -> playVoiceRaw(R.raw.training_result_ok)
            SfxType.TRAINING_BAD -> playVoiceRaw(R.raw.training_result_bad)
            SfxType.BONUS_POINTS -> playVoiceRaw(R.raw.progression_bonus_points)
            SfxType.MILESTONE -> playVoiceRaw(R.raw.progression_milestone_reached)
            SfxType.REWARD_APPEARS -> playVoiceRaw(R.raw.progression_reward_appears)
            SfxType.LEVEL_UP -> playVoiceRaw(R.raw.puzzle_path_level_up_new)
            SfxType.TIER_UP -> playVoiceRaw(R.raw.puzzle_path_tier_up_new)
            SfxType.PODIUM -> playVoiceRaw(R.raw.puzzle_path_podium)
        }
    }

    private fun playPoolOrFallback(@RawRes resId: Int, volume: Float) {
        val pool = soundPool
        val sid = soundIds[resId]
        if (pool != null && sid != null && sid in loadedSoundIds) {
            try {
                val streamId = pool.play(sid, volume, volume, 1, 0, 1.0f)
                if (streamId != 0) return
                Log.w("ChessFeedback", "SoundPool.play returned 0 for resId=$resId; falling back to MediaPlayer")
            } catch (e: Exception) {
                Log.w("ChessFeedback", "SoundPool.play threw for resId=$resId: ${e.message}")
            }
        }
        playRawAsync(resId, volume, isVoiceChannel = false)
    }

    private fun playVoiceRaw(@RawRes resId: Int, volume: Float = 0.92f) {
        playRawAsync(resId, volume, isVoiceChannel = true)
    }

    private fun playRawAsync(@RawRes resId: Int, volume: Float, isVoiceChannel: Boolean) {
        try {
            if (isVoiceChannel) stopVoicePlayer()
            val afd = appContext.resources.openRawResourceFd(resId) ?: return
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(audioAttrs)
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            } finally {
                try { afd.close() } catch (_: Exception) {}
            }
            mp.setVolume(volume, volume)
            if (isVoiceChannel) {
                activeVoicePlayer = mp
            } else {
                activeSfxPlayers.add(mp)
            }
            mp.setOnPreparedListener { player ->
                try {
                    if (isVoiceChannel && activeVoicePlayer !== player) {
                        safeRelease(player)
                        return@setOnPreparedListener
                    }
                    player.start()
                } catch (e: Exception) {
                    Log.w("ChessFeedback", "MediaPlayer start failed: ${e.message}")
                    cleanupPlayer(player, isVoiceChannel)
                }
            }
            mp.setOnCompletionListener { player -> cleanupPlayer(player, isVoiceChannel) }
            mp.setOnErrorListener { player, what, extra ->
                Log.w("ChessFeedback", "MediaPlayer error resId=$resId what=$what extra=$extra")
                cleanupPlayer(player, isVoiceChannel)
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.w("ChessFeedback", "playRawAsync failed for resId=$resId: ${e.message}")
        }
    }

    private fun playVoiceFile(path: String, volume: Float = 0.95f) {
        try {
            stopVoicePlayer()
            val mp = MediaPlayer()
            mp.setAudioAttributes(audioAttrs)
            mp.setDataSource(path)
            mp.setVolume(volume, volume)
            activeVoicePlayer = mp
            mp.setOnPreparedListener { player ->
                try {
                    if (activeVoicePlayer !== player) {
                        safeRelease(player)
                        return@setOnPreparedListener
                    }
                    player.start()
                } catch (e: Exception) {
                    Log.w("ChessFeedback", "Custom file start failed: ${e.message}")
                    cleanupPlayer(player, isVoiceChannel = true)
                    playPoolOrFallback(R.raw.move_self, volume)
                }
            }
            mp.setOnCompletionListener { player -> cleanupPlayer(player, isVoiceChannel = true) }
            mp.setOnErrorListener { player, what, extra ->
                Log.w("ChessFeedback", "Custom file error what=$what extra=$extra path=$path")
                cleanupPlayer(player, isVoiceChannel = true)
                playPoolOrFallback(R.raw.move_self, volume)
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.w("ChessFeedback", "playVoiceFile failed: ${e.message}")
            playPoolOrFallback(R.raw.move_self, volume)
        }
    }

    private fun cleanupPlayer(player: MediaPlayer, isVoiceChannel: Boolean) {
        if (isVoiceChannel) {
            if (activeVoicePlayer === player) activeVoicePlayer = null
        } else {
            activeSfxPlayers.remove(player)
        }
        safeRelease(player)
    }

    private fun safeRelease(player: MediaPlayer) {
        try {
            if (player.isPlaying) player.stop()
        } catch (_: Exception) {}
        try {
            player.reset()
        } catch (_: Exception) {}
        try {
            player.release()
        } catch (_: Exception) {}
    }

    private fun vibrate(ms: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            stopActiveAudio()
            soundPool?.release()
        } catch (_: Exception) {}
    }
}
