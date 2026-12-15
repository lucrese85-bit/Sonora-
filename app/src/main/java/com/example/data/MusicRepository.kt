package com.example.data

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.CuratedMix
import com.example.model.EqPreset
import com.example.model.LyricLine
import com.example.model.Track
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.ChromeCyan
import com.example.ui.theme.ChromeMagenta
import com.example.ui.theme.MidnightCrimson
import com.example.ui.theme.MidnightSapphire
import com.example.ui.theme.ObsidianTeal
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SolarCoral
import com.example.ui.theme.VelvetIndigo
import com.example.ui.theme.VelvetViolet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sin

private val Context.sonoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "sonora_prefs")

data class UserAudioPreferences(
    val favoriteTrackIds: Set<String> = emptySet(),
    val eqPreset: EqPreset = EqPreset.SPATIAL_STUDIO,
    val spatialAudioEnabled: Boolean = true,
    val tapticEnabled: Boolean = true
)

class MusicRepository(private val context: Context) {

    private object PrefKeys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_track_ids")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val SPATIAL_AUDIO = booleanPreferencesKey("spatial_audio_enabled")
        val TAPTIC_ENABLED = booleanPreferencesKey("taptic_enabled")
    }

    val preferencesFlow: Flow<UserAudioPreferences> = context.sonoraDataStore.data.map { prefs ->
        val favs = prefs[PrefKeys.FAVORITE_IDS] ?: setOf("track_midnight_glass", "track_velvet_echo")
        val eqName = prefs[PrefKeys.EQ_PRESET]
        val eqPreset = EqPreset.entries.firstOrNull { it.name == eqName } ?: EqPreset.SPATIAL_STUDIO
        val spatial = prefs[PrefKeys.SPATIAL_AUDIO] ?: true
        val taptic = prefs[PrefKeys.TAPTIC_ENABLED] ?: true
        UserAudioPreferences(
            favoriteTrackIds = favs,
            eqPreset = eqPreset,
            spatialAudioEnabled = spatial,
            tapticEnabled = taptic
        )
    }

    suspend fun setFavorite(trackId: String, isFavorite: Boolean) {
        context.sonoraDataStore.edit { prefs ->
            val current = prefs[PrefKeys.FAVORITE_IDS] ?: setOf("track_midnight_glass", "track_velvet_echo")
            prefs[PrefKeys.FAVORITE_IDS] = if (isFavorite) current + trackId else current - trackId
        }
    }

    suspend fun setEqPreset(preset: EqPreset) {
        context.sonoraDataStore.edit { prefs ->
            prefs[PrefKeys.EQ_PRESET] = preset.name
        }
    }

    suspend fun setSpatialAudio(enabled: Boolean) {
        context.sonoraDataStore.edit { prefs ->
            prefs[PrefKeys.SPATIAL_AUDIO] = enabled
        }
    }

    suspend fun setTapticEnabled(enabled: Boolean) {
        context.sonoraDataStore.edit { prefs ->
            prefs[PrefKeys.TAPTIC_ENABLED] = enabled
        }
    }

    fun getBundledTracks(): List<Track> = listOf(
        Track(
            id = "track_midnight_glass",
            title = "Midnight Glass",
            artist = "Kaelen Voss",
            album = "Refractions in Obsidian",
            genre = "Spatial Electronic",
            durationMs = 24_000L,
            rawResId = R.raw.track_midnight_glass,
            artworkResId = R.drawable.img_album_midnight_glass,
            accentColor = MidnightCrimson,
            secondaryColor = MidnightSapphire,
            bpm = 112,
            audioQuality = "24-Bit/192kHz Lossless",
            waveformPeaks = generateWaveform(seed = 11, count = 36),
            lyrics = listOf(
                LyricLine(0L, "Submerged in liquid dark"),
                LyricLine(3_500L, "Neon fractures trace the arc"),
                LyricLine(7_200L, "Every pulse a crystal frame"),
                LyricLine(11_000L, "Echoes whisper through the pane"),
                LyricLine(15_200L, "Weightless drift across the tide"),
                LyricLine(19_400L, "Reflections pull us deep inside")
            )
        ),
        Track(
            id = "track_solar_drift",
            title = "Solar Drift",
            artist = "Aurelia & The Horizon",
            album = "Amber Mirages",
            genre = "Analog Ambient",
            durationMs = 24_000L,
            rawResId = R.raw.track_solar_drift,
            artworkResId = R.drawable.img_album_solar_drift,
            accentColor = SolarAmber,
            secondaryColor = SolarCoral,
            bpm = 90,
            audioQuality = "Dolby Atmos",
            waveformPeaks = generateWaveform(seed = 23, count = 36),
            lyrics = listOf(
                LyricLine(0L, "Golden dust upon the ridge"),
                LyricLine(4_000L, "Crossing over daylight's bridge"),
                LyricLine(8_200L, "Rings of prism burn the sky"),
                LyricLine(12_500L, "Slow horizons drifting by"),
                LyricLine(16_800L, "Warmth dissolves the silent miles"),
                LyricLine(20_500L, "Fading into amber dials")
            )
        ),
        Track(
            id = "track_velvet_echo",
            title = "Velvet Echo",
            artist = "Soren Vale",
            album = "Nocturne Silk",
            genre = "Neo-Soul",
            durationMs = 24_000L,
            rawResId = R.raw.track_velvet_echo,
            artworkResId = R.drawable.img_album_velvet_echo,
            accentColor = VelvetViolet,
            secondaryColor = VelvetIndigo,
            bpm = 84,
            audioQuality = "24-Bit/96kHz ALAC",
            waveformPeaks = generateWaveform(seed = 37, count = 36),
            lyrics = listOf(
                LyricLine(0L, "Violet shadows on the floor"),
                LyricLine(3_800L, "Silk suspended through the door"),
                LyricLine(7_900L, "Slow harmonics bend the air"),
                LyricLine(12_000L, "Velvet static everywhere"),
                LyricLine(16_000L, "Hold the cadence in your chest"),
                LyricLine(20_000L, "Let the midnight do the rest")
            )
        ),
        Track(
            id = "track_chrome_pulse",
            title = "Chrome Pulse",
            artist = "Nova Meridian",
            album = "Titanium Horizon",
            genre = "Synthwave",
            durationMs = 24_000L,
            rawResId = R.raw.track_chrome_pulse,
            artworkResId = R.drawable.img_album_chrome_pulse,
            accentColor = ChromeCyan,
            secondaryColor = ChromeMagenta,
            bpm = 122,
            audioQuality = "Dolby Atmos",
            waveformPeaks = generateWaveform(seed = 53, count = 36),
            lyrics = listOf(
                LyricLine(0L, "Titanium prism splits the beam"),
                LyricLine(3_400L, "Cyan static in the stream"),
                LyricLine(6_900L, "Velocity in neon chrome"),
                LyricLine(10_600L, "Digital skylines calling home"),
                LyricLine(14_800L, "Laser mirrors cut the night"),
                LyricLine(19_000L, "Running faster than the light")
            )
        ),
        Track(
            id = "track_obsidian_rain",
            title = "Obsidian Rain",
            artist = "Kaelen Voss",
            album = "Refractions in Obsidian",
            genre = "Deep Chill",
            durationMs = 24_000L,
            rawResId = R.raw.track_obsidian_rain,
            artworkResId = R.drawable.img_album_midnight_glass,
            accentColor = ObsidianTeal,
            secondaryColor = MidnightSapphire,
            bpm = 98,
            audioQuality = "24-Bit/192kHz Lossless",
            waveformPeaks = generateWaveform(seed = 71, count = 36),
            lyrics = listOf(
                LyricLine(0L, "Silver droplets on the steel"),
                LyricLine(4_100L, "Quiet frequencies we feel"),
                LyricLine(8_400L, "Streetlights blur behind the glass"),
                LyricLine(12_800L, "Counting shadows as they pass"),
                LyricLine(17_000L, "Every chord a gentle fall"),
                LyricLine(20_600L, "Midnight settles over all")
            )
        ),
        Track(
            id = "track_aurora_bloom",
            title = "Aurora Bloom",
            artist = "Mira Solis",
            album = "Glass Atmospheres",
            genre = "Melodic Chill",
            durationMs = 24_000L,
            rawResId = R.raw.track_aurora_bloom,
            artworkResId = R.drawable.img_album_velvet_echo,
            accentColor = AuroraEmerald,
            secondaryColor = ChromeCyan,
            bpm = 106,
            audioQuality = "Dolby Atmos",
            waveformPeaks = generateWaveform(seed = 89, count = 36),
            lyrics = listOf(
                LyricLine(0L, "Northern ribbons start to glow"),
                LyricLine(3_700L, "Emerald currents drift below"),
                LyricLine(7_500L, "Overtones in weightless flight"),
                LyricLine(11_400L, "Painting frequencies of light"),
                LyricLine(15_600L, "Breathe the shimmer in the sound"),
                LyricLine(19_800L, "Lost in orbit off the ground")
            )
        )
    )

    fun getCuratedMixes(): List<CuratedMix> = listOf(
        CuratedMix(
            id = "mix_spatial_glass",
            title = "Liquid Glass Mix",
            subtitle = "Spatial Atmos Essentials",
            tag = "SPATIAL AUDIO",
            coverResId = R.drawable.img_album_midnight_glass,
            accentColor = MidnightCrimson,
            secondaryColor = MidnightSapphire,
            trackIds = listOf("track_midnight_glass", "track_chrome_pulse", "track_obsidian_rain")
        ),
        CuratedMix(
            id = "mix_golden_hour",
            title = "Solar & Velvet",
            subtitle = "Warm Analog & Neo-Soul",
            tag = "LOSSLESS",
            coverResId = R.drawable.img_album_solar_drift,
            accentColor = SolarAmber,
            secondaryColor = VelvetViolet,
            trackIds = listOf("track_solar_drift", "track_velvet_echo", "track_aurora_bloom")
        ),
        CuratedMix(
            id = "mix_late_night",
            title = "After Hours Drive",
            subtitle = "Synthwave & Deep Chill",
            tag = "HI-RES ALAC",
            coverResId = R.drawable.img_album_chrome_pulse,
            accentColor = ChromeCyan,
            secondaryColor = ChromeMagenta,
            trackIds = listOf("track_chrome_pulse", "track_obsidian_rain", "track_midnight_glass")
        )
    )

    suspend fun importLocalAudioTracks(uris: List<Uri>): List<Track> = withContext(Dispatchers.IO) {
        val imported = mutableListOf<Track>()
        val accentPairs = listOf(
            MidnightCrimson to MidnightSapphire,
            SolarAmber to SolarCoral,
            VelvetViolet to VelvetIndigo,
            ChromeCyan to ChromeMagenta
        )
        uris.forEachIndexed { index, uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Temporary permission still works for current session
            }

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val rawTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                val rawArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                val rawAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                val rawGenre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
                val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                val embeddedPic = retriever.embeddedPicture
                val bitmap = embeddedPic?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }

                val displayName = queryDisplayName(uri)
                val cleanTitle = rawTitle?.takeIf { it.isNotBlank() }
                    ?: displayName.substringBeforeLast('.')
                        .ifBlank { "Imported Track ${index + 1}" }
                val cleanArtist = rawArtist?.takeIf { it.isNotBlank() } ?: "Local Library"
                val cleanAlbum = rawAlbum?.takeIf { it.isNotBlank() } ?: "Device Audio"
                val durationMs = durationStr?.toLongOrNull()?.coerceAtLeast(1000L) ?: 30_000L
                val (accent, secondary) = accentPairs[abs(cleanTitle.hashCode()) % accentPairs.size]

                imported += Track(
                    id = "imported_${uri.toString().hashCode()}",
                    title = cleanTitle,
                    artist = cleanArtist,
                    album = cleanAlbum,
                    genre = rawGenre?.takeIf { it.isNotBlank() } ?: "Local Audio",
                    durationMs = durationMs,
                    contentUri = uri,
                    artworkResId = if (bitmap == null) R.drawable.img_album_midnight_glass else null,
                    artworkBitmap = bitmap,
                    accentColor = accent,
                    secondaryColor = secondary,
                    bpm = 108,
                    audioQuality = "Local Master",
                    waveformPeaks = generateWaveform(seed = abs(cleanTitle.hashCode()), count = 36),
                    lyrics = listOf(
                        LyricLine(0L, "Playing from device audio library"),
                        LyricLine(durationMs / 2, cleanTitle)
                    ),
                    isImported = true
                )
            } catch (_: Exception) {
                // Skip unreadable audio files gracefully
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }
        imported
    }

    private fun queryDisplayName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx) ?: "Audio Track"
            }
        }
        return uri.lastPathSegment ?: "Audio Track"
    }

    companion object {
        fun generateWaveform(seed: Int, count: Int): List<Float> {
            return List(count) { i ->
                val x = (i + seed * 0.37f)
                val primary = abs(sin(x * 0.42f)) * 0.55f
                val secondary = abs(sin(x * 1.13f + 1.2f)) * 0.30f
                val detail = abs(sin(x * 2.4f + 0.7f)) * 0.15f
                (0.18f + primary + secondary + detail).coerceIn(0.16f, 1.0f)
            }
        }
    }
}
