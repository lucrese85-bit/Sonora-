package com.example.model

import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val durationMs: Long,
    @RawRes val rawResId: Int? = null,
    val contentUri: Uri? = null,
    @DrawableRes val artworkResId: Int? = null,
    val artworkBitmap: Bitmap? = null,
    val accentColor: Color,
    val secondaryColor: Color,
    val bpm: Int,
    val audioQuality: String,
    val waveformPeaks: List<Float>,
    val lyrics: List<LyricLine>,
    val isImported: Boolean = false
)

data class CuratedMix(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    @DrawableRes val coverResId: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val trackIds: List<String>
)

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class EqPreset(val label: String, val bandsDb: List<Float>) {
    SPATIAL_STUDIO("Spatial Studio", listOf(2.5f, 1.5f, 0.5f, 2.0f, 3.5f)),
    FLAT("Lossless Flat", listOf(0f, 0f, 0f, 0f, 0f)),
    DEEP_BASS("Sub Bass Boost", listOf(5.0f, 3.5f, 0.5f, 0.0f, 1.0f)),
    VOCAL_CLARITY("Vocal Presence", listOf(-1.0f, 0.5f, 3.5f, 4.0f, 2.0f)),
    LATE_NIGHT("Late Night Glass", listOf(2.0f, 1.0f, -0.5f, 1.5f, 2.5f))
}

enum class MainTab(val label: String) {
    HOME("Home"),
    BROWSE("Browse"),
    LIBRARY("Library"),
    SEARCH("Search")
}

enum class DynamicIslandMode {
    COMPACT,
    EXPANDED
}

enum class PlayerOverlayTab {
    NONE,
    LYRICS,
    QUEUE,
    AUDIO_FX
}
