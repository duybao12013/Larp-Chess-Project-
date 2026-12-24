package com.example.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RawRes
import com.example.R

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
    private val audioAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool: SoundPool? = try {
        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(audioAttrs)
            .build()
    } catch (_: Exception) {
        null
    }

    private val soundIds = mutableMapOf<Int, Int>()
    private val loadedSoundIds = mutableSetOf<Int>()
    private var activePlayer: MediaPlayer? = null

    init {
        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loadedSoundIds.add(sampleId)
        }
        // Preload snappy gameplay sounds for zero-latency playback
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
                soundPool?.load(context, resId, 1)?.let { sid ->
                    soundIds[resId] = sid
                }
            } catch (_: Exception) {}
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
        useWittyAlienMove: Boolean = false
    ) {
        if (soundEnabled) {
            when {
                customMoveSoundPath.isNotBlank() && java.io.File(customMoveSoundPath).exists() ->
                    playFile(customMoveSoundPath, 0.95f)
                useWittyAlienMove ->
                    playMedia(R.raw.witty_alien_move, 0.95f)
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
                customWinSoundPath.isNotBlank() && java.io.File(customWinSoundPath).exists() ->
                    playFile(customWinSoundPath, 1.0f)
                useWittyAlienWin ->
                    playMedia(R.raw.witty_alien_win, 1.0f)
                else ->
                    playSfx(SfxType.GAME_WIN)
            }
        }
        if (vibrationEnabled) vibrate(55L)
    }

    fun previewCustomFile(path: String) {
        if (path.isNotBlank() && java.io.File(path).exists()) {
            playFile(path, 1.0f)
        }
    }

    fun previewRaw(@RawRes resId: Int) {
        playMedia(resId, 1.0f)
    }

    fun stopActiveAudio() {
        try {
            activePlayer?.stop()
            activePlayer?.release()
            activePlayer = null
        } catch (_: Exception) {}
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
            SfxType.MOVE_SELF -> playPoolOrMedia(R.raw.move_self, 0.95f)
            SfxType.MOVE_OPPONENT -> playPoolOrMedia(R.raw.move_opponent, 0.9f)
            SfxType.CAPTURE -> playPoolOrMedia(R.raw.capture, 1.0f)
            SfxType.CASTLE -> playPoolOrMedia(R.raw.castle, 1.0f)
            SfxType.CHECK -> playPoolOrMedia(R.raw.move_check, 1.0f)
            SfxType.PROMOTE -> playPoolOrMedia(R.raw.promote, 1.0f)
            SfxType.PREMOVE -> playPoolOrMedia(R.raw.premove, 0.8f)
            SfxType.ILLEGAL -> playPoolOrMedia(R.raw.illegal, 0.9f)
            SfxType.DRAW_OFFER -> playPoolOrMedia(R.raw.drawoffer, 0.9f)
            SfxType.CLICK -> playPoolOrMedia(R.raw.click, 0.55f)
            SfxType.NOTIFICATION -> playPoolOrMedia(R.raw.notification, 0.85f)
            SfxType.GAME_START -> playPoolOrMedia(R.raw.game_start, 0.9f)
            SfxType.TEN_SECONDS -> playPoolOrMedia(R.raw.tenseconds, 0.95f)
            SfxType.COUNTDOWN_BLIP -> playPoolOrMedia(R.raw.countdown_blip, 0.85f)
            SfxType.COUNTDOWN_GO -> playPoolOrMedia(R.raw.countdown_go, 0.95f)
            SfxType.PUZZLE_CORRECT -> playPoolOrMedia(R.raw.puzzle_correct, 0.95f)
            SfxType.PUZZLE_INCORRECT -> playPoolOrMedia(R.raw.puzzle_incorrect, 0.9f)
            SfxType.POINTS_HIT -> playPoolOrMedia(R.raw.points_hit_1, 0.8f)
            // Longer celebratory or outcome fanfares use MediaPlayer to avoid truncation
            SfxType.GAME_END -> playMedia(R.raw.game_end)
            SfxType.GAME_WIN -> playMedia(R.raw.game_win)
            SfxType.GAME_LOSE -> playMedia(R.raw.game_lose)
            SfxType.GAME_DRAW -> playMedia(R.raw.game_draw)
            SfxType.BRILLIANT -> playMedia(R.raw.brilliant)
            SfxType.LESSON_PASS -> playMedia(R.raw.lesson_pass)
            SfxType.LESSON_FAIL -> playMedia(R.raw.lesson_fail)
            SfxType.TRAINING_GOOD -> playMedia(R.raw.training_result_good)
            SfxType.TRAINING_OK -> playMedia(R.raw.training_result_ok)
            SfxType.TRAINING_BAD -> playMedia(R.raw.training_result_bad)
            SfxType.BONUS_POINTS -> playMedia(R.raw.progression_bonus_points)
            SfxType.MILESTONE -> playMedia(R.raw.progression_milestone_reached)
            SfxType.REWARD_APPEARS -> playMedia(R.raw.progression_reward_appears)
            SfxType.LEVEL_UP -> playMedia(R.raw.puzzle_path_level_up_new)
            SfxType.TIER_UP -> playMedia(R.raw.puzzle_path_tier_up_new)
            SfxType.PODIUM -> playMedia(R.raw.puzzle_path_podium)
        }
    }

    private fun playPoolOrMedia(@RawRes resId: Int, volume: Float) {
        val pool = soundPool
        val sid = soundIds[resId]
        if (pool != null && sid != null && sid in loadedSoundIds) {
            try {
                pool.play(sid, volume, volume, 1, 0, 1.0f)
                return
            } catch (_: Exception) {}
        }
        playMedia(resId, volume)
    }

    private fun playMedia(@RawRes resId: Int, volume: Float = 0.9f) {
        try {
            stopActiveAudio()
            val mp = MediaPlayer.create(context, resId) ?: return
            activePlayer = mp
            mp.setAudioAttributes(audioAttrs)
            mp.setVolume(volume, volume)
            mp.setOnCompletionListener { player ->
                player.release()
                if (activePlayer === player) activePlayer = null
            }
            mp.start()
        } catch (_: Exception) {}
    }

    private fun playFile(path: String, volume: Float = 0.95f) {
        try {
            stopActiveAudio()
            val mp = MediaPlayer().apply {
                setAudioAttributes(audioAttrs)
                setDataSource(path)
                setVolume(volume, volume)
                setOnCompletionListener { player ->
                    player.release()
                    if (activePlayer === player) activePlayer = null
                }
                setOnErrorListener { player, _, _ ->
                    player.release()
                    if (activePlayer === player) activePlayer = null
                    true
                }
                prepare()
                start()
            }
            activePlayer = mp
        } catch (_: Exception) {
            playPoolOrMedia(R.raw.move_self, volume)
        }
    }

    private fun vibrate(ms: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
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
