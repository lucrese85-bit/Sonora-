package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import com.example.model.EqPreset
import com.example.model.Track

class SonoraAudioEngine(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var currentPreset: EqPreset = EqPreset.SPATIAL_STUDIO
    private var spatialEnabled: Boolean = true
    private var onTrackCompletion: (() -> Unit)? = null
    private var onPreparedListener: ((Long) -> Unit)? = null

    fun setCallbacks(
        onCompletion: () -> Unit,
        onPrepared: (durationMs: Long) -> Unit
    ) {
        onTrackCompletion = onCompletion
        onPreparedListener = onPrepared
    }

    fun loadAndPlay(track: Track, autoPlay: Boolean) {
        releasePlayer()

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnCompletionListener {
                onTrackCompletion?.invoke()
            }
            setOnPreparedListener { mp ->
                val actualDuration = mp.duration.toLong().coerceAtLeast(1000L)
                onPreparedListener?.invoke(actualDuration)
                setupEqualizer(mp.audioSessionId)
                if (autoPlay) {
                    mp.start()
                }
            }
        }

        try {
            when {
                track.contentUri != null -> {
                    player.setDataSource(context, track.contentUri)
                    player.prepareAsync()
                }
                track.rawResId != null -> {
                    val afd = context.resources.openRawResourceFd(track.rawResId)
                    if (afd != null) {
                        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        player.prepareAsync()
                    }
                }
            }
            mediaPlayer = player
        } catch (_: Exception) {
            player.release()
            mediaPlayer = null
        }
    }

    fun play() {
        try {
            mediaPlayer?.let {
                if (!it.isPlaying) {
                    it.start()
                }
            }
        } catch (_: IllegalStateException) {
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
        } catch (_: IllegalStateException) {
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            mediaPlayer?.seekTo(positionMs.toInt().coerceAtLeast(0))
        } catch (_: IllegalStateException) {
        }
    }

    fun getCurrentPositionMs(): Long {
        return try {
            mediaPlayer?.currentPosition?.toLong()?.coerceAtLeast(0L) ?: 0L
        } catch (_: IllegalStateException) {
            0L
        }
    }

    fun isActuallyPlaying(): Boolean {
        return try {
            mediaPlayer?.isPlaying == true
        } catch (_: IllegalStateException) {
            false
        }
    }

    fun updateAudioEffects(preset: EqPreset, spatial: Boolean) {
        currentPreset = preset
        spatialEnabled = spatial
        applyEqualizerCurve()
    }

    fun getSystemVolumeFraction(): Float {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setSystemVolumeFraction(fraction: Float) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt().coerceIn(0, max)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    private fun setupEqualizer(audioSessionId: Int) {
        try {
            equalizer?.release()
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
            applyEqualizerCurve()
        } catch (_: Exception) {
            equalizer = null
        }
    }

    private fun applyEqualizerCurve() {
        val eq = equalizer ?: return
        try {
            val bands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minLevel = range[0].toFloat()
            val maxLevel = range[1].toFloat()

            for (i in 0 until bands) {
                val presetIdx = (i * currentPreset.bandsDb.size) / bands.coerceAtLeast(1)
                var db = currentPreset.bandsDb[presetIdx.coerceIn(0, currentPreset.bandsDb.lastIndex)]
                if (spatialEnabled && (i == 0 || i == bands - 1)) {
                    db += 1.2f
                }
                val millibels = (db * 100f).coerceIn(minLevel, maxLevel).toInt().toShort()
                eq.setBandLevel(i.toShort(), millibels)
            }
        } catch (_: Exception) {
        }
    }

    private fun releasePlayer() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }
        equalizer = null
        try {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayer()
    }
}
