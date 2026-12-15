package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SpatialAudio
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CuratedMix
import com.example.model.EqPreset
import com.example.model.Track
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MiniSpectrumVisualizer
import com.example.ui.components.SpringGlassIconButton
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.SonoraCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun HomeListenNowScreen(
    tracks: List<Track>,
    mixes: List<CuratedMix>,
    currentTrack: Track?,
    isPlaying: Boolean,
    favoriteTrackIds: Set<String>,
    onSelectTrack: (Track) -> Unit,
    onPlayMix: (CuratedMix) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onExpandIslandHint: () -> Unit,
    onImportAudioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 56.dp, bottom = 166.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Listen Now",
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Long-press Dynamic Island for live controls",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpringGlassIconButton(
                        onClick = onExpandIslandHint,
                        contentDescription = "Preview Dynamic Island",
                        size = 42.dp,
                        modifier = Modifier.testTag("home_island_preview_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = currentTrack?.accentColor ?: SonoraCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    SpringGlassIconButton(
                        onClick = onImportAudioClick,
                        contentDescription = "Import local audio files",
                        size = 42.dp,
                        modifier = Modifier.testTag("home_import_audio_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Spatial Picks",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(mixes, key = { _, m -> m.id }) { index, mix ->
                        EditorialMixCard(
                            mix = mix,
                            onClick = { onPlayMix(mix) },
                            modifier = Modifier.testTag("mix_card_$index")
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mastered in Lossless",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${tracks.size} tracks",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary
                    )
                }
            }
        }

        itemsIndexed(tracks, key = { _, t -> t.id }) { index, track ->
            TrackGlassRow(
                track = track,
                isCurrent = track.id == currentTrack?.id,
                isPlaying = isPlaying && track.id == currentTrack?.id,
                isFavorite = track.id in favoriteTrackIds,
                onClick = { onSelectTrack(track) },
                onToggleFavorite = { onToggleFavorite(track.id) },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .testTag("home_track_row_$index")
            )
        }
    }
}

@Composable
fun BrowseScreen(
    tracks: List<Track>,
    mixes: List<CuratedMix>,
    currentTrack: Track?,
    eqPreset: EqPreset,
    spatialAudioEnabled: Boolean,
    tapticEnabled: Boolean,
    onPlayMix: (CuratedMix) -> Unit,
    onSelectTrack: (Track) -> Unit,
    onSelectEqPreset: (EqPreset) -> Unit,
    onToggleSpatialAudio: () -> Unit,
    onToggleTaptic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = currentTrack?.accentColor ?: SonoraCrimson
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 56.dp, bottom = 166.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Browse",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                Text(
                    text = "Curated Spatial Soundscapes & Studio EQ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        item {
            // Featured Glass Spotlight Banner
            val spotlight = mixes.firstOrNull()
            if (spotlight != null) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clickable { onPlayMix(spotlight) }
                        .testTag("browse_spotlight_card"),
                    shape = RoundedCornerShape(28.dp),
                    tintColor = spotlight.accentColor,
                    glassAlpha = 0.22f
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = spotlight.coverResId),
                            contentDescription = spotlight.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.85f),
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(spotlight.accentColor.copy(alpha = 0.9f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = spotlight.tag,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = spotlight.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = spotlight.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                tintColor = accent,
                glassAlpha = 0.14f
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Acoustic Tuning",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (spatialAudioEnabled) accent.copy(alpha = 0.25f)
                                        else Color.White.copy(alpha = 0.08f)
                                    )
                                    .clickable { onToggleSpatialAudio() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("browse_spatial_chip")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SpatialAudio,
                                        contentDescription = "Spatial audio",
                                        tint = if (spatialAudioEnabled) accent else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Spatial",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        color = TextPrimary
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (tapticEnabled) accent.copy(alpha = 0.25f)
                                        else Color.White.copy(alpha = 0.08f)
                                    )
                                    .clickable { onToggleTaptic() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("browse_taptic_chip")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Vibration,
                                        contentDescription = "Taptic haptics",
                                        tint = if (tapticEnabled) accent else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Taptics",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EqPreset.entries) { preset ->
                            val selected = preset == eqPreset
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selected) accent.copy(alpha = 0.28f)
                                        else Color.White.copy(alpha = 0.08f)
                                    )
                                    .border(
                                        width = 0.7.dp,
                                        color = if (selected) accent else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onSelectEqPreset(preset) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("browse_eq_${preset.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Equalizer,
                                        contentDescription = null,
                                        tint = if (selected) accent else TextSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Genres & Moods",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        }

        itemsIndexed(tracks.chunked(2)) { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEachIndexed { colIdx, track ->
                    LiquidGlassSurface(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .clickable { onSelectTrack(track) }
                            .testTag("browse_genre_tile_${rowIdx}_$colIdx"),
                        shape = RoundedCornerShape(22.dp),
                        tintColor = track.accentColor,
                        glassAlpha = 0.22f
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart)
                            ) {
                                Text(
                                    text = track.genre,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${track.bpm} BPM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = track.accentColor
                                )
                            }
                            TrackArtwork(
                                track = track,
                                cornerRadius = 10.dp,
                                modifier = Modifier
                                    .size(36.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private enum class LibraryFilter(val label: String) {
    ALL("All Tracks"),
    FAVORITES("Favorites"),
    IMPORTED("Local Files")
}

@Composable
fun LibraryScreen(
    tracks: List<Track>,
    currentTrack: Track?,
    isPlaying: Boolean,
    favoriteTrackIds: Set<String>,
    onSelectTrack: (Track) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onImportAudioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(LibraryFilter.ALL) }
    val filteredTracks = remember(tracks, favoriteTrackIds, activeFilter) {
        when (activeFilter) {
            LibraryFilter.ALL -> tracks
            LibraryFilter.FAVORITES -> tracks.filter { it.id in favoriteTrackIds }
            LibraryFilter.IMPORTED -> tracks.filter { it.isImported }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 56.dp, bottom = 166.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary
                )
                SpringGlassIconButton(
                    onClick = onImportAudioClick,
                    contentDescription = "Import audio files",
                    size = 44.dp,
                    modifier = Modifier.testTag("library_import_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = SonoraCrimson,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        item {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onImportAudioClick() }
                    .testTag("library_import_banner"),
                shape = RoundedCornerShape(22.dp),
                tintColor = SonoraCrimson,
                glassAlpha = 0.16f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SonoraCrimson.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = SonoraCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Add Device Audio",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Import MP3, WAV, FLAC or M4A tracks",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = TextPrimary
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryFilter.entries.forEach { filter ->
                    val selected = filter == activeFilter
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) (currentTrack?.accentColor ?: SonoraCrimson).copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                width = 0.7.dp,
                                color = if (selected) (currentTrack?.accentColor ?: SonoraCrimson)
                                else Color.White.copy(alpha = 0.12f),
                                shape = CircleShape
                            )
                            .clickable { activeFilter = filter }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("library_filter_${filter.name.lowercase()}")
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        if (filteredTracks.isEmpty()) {
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    glassAlpha = 0.10f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (activeFilter == LibraryFilter.IMPORTED) {
                                "No imported tracks yet"
                            } else {
                                "No favorite tracks yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (activeFilter == LibraryFilter.IMPORTED) {
                                "Tap Add Device Audio above to load music from your phone."
                            } else {
                                "Tap the heart icon on any track to save it here."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(filteredTracks, key = { _, t -> t.id }) { index, track ->
                TrackGlassRow(
                    track = track,
                    isCurrent = track.id == currentTrack?.id,
                    isPlaying = isPlaying && track.id == currentTrack?.id,
                    isFavorite = track.id in favoriteTrackIds,
                    onClick = { onSelectTrack(track) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    modifier = Modifier.testTag("library_track_row_$index")
                )
            }
        }
    }
}

@Composable
fun SearchScreen(
    tracks: List<Track>,
    searchQuery: String,
    currentTrack: Track?,
    isPlaying: Boolean,
    favoriteTrackIds: Set<String>,
    onSearchQueryChange: (String) -> Unit,
    onSelectTrack: (Track) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val results = remember(tracks, searchQuery) {
        if (searchQuery.isBlank()) {
            tracks
        } else {
            val q = searchQuery.trim().lowercase()
            tracks.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q) ||
                    it.genre.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 56.dp, bottom = 166.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Search",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )
        }

        item {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                tintColor = currentTrack?.accentColor ?: Color.White,
                glassAlpha = 0.14f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Artists, tracks, albums, or moods",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextTertiary
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                            cursorBrush = SolidColor(currentTrack?.accentColor ?: SonoraCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input_field")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onSearchQueryChange("") }
                                .testTag("search_clear_btn")
                        )
                    }
                }
            }
        }

        itemsIndexed(results, key = { _, t -> t.id }) { index, track ->
            TrackGlassRow(
                track = track,
                isCurrent = track.id == currentTrack?.id,
                isPlaying = isPlaying && track.id == currentTrack?.id,
                isFavorite = track.id in favoriteTrackIds,
                onClick = { onSelectTrack(track) },
                onToggleFavorite = { onToggleFavorite(track.id) },
                modifier = Modifier.testTag("search_result_row_$index")
            )
        }
    }
}

@Composable
private fun EditorialMixCard(
    mix: CuratedMix,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "mixCardScale"
    )

    LiquidGlassSurface(
        modifier = modifier
            .width(236.dp)
            .height(268.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(28.dp),
        tintColor = mix.accentColor,
        glassAlpha = 0.18f
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = mix.coverResId),
                contentDescription = mix.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.86f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(0.6.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = mix.tag,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextPrimary
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mix.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mix.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play ${mix.title}",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TrackGlassRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isCurrent) track.accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f),
        label = "rowBorder"
    )

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .border(0.8.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        tintColor = if (isCurrent) track.accentColor else Color.White,
        glassAlpha = if (isCurrent) 0.20f else 0.10f,
        borderAlpha = if (isCurrent) 0.34f else 0.16f,
        shadowElevation = if (isCurrent) 12.dp else 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                TrackArtwork(
                    track = track,
                    cornerRadius = 12.dp,
                    modifier = Modifier.size(52.dp)
                )
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.48f)),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniSpectrumVisualizer(
                            isPlaying = isPlaying,
                            accentColor = track.accentColor,
                            barCount = 4,
                            barWidth = 3.dp,
                            maxHeight = 18.dp,
                            modifier = Modifier.size(width = 20.dp, height = 18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = if (isCurrent) track.accentColor else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${track.artist} • ${track.album}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = formatTimeMs(track.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            SpringGlassIconButton(
                onClick = onToggleFavorite,
                contentDescription = if (isFavorite) "Remove favorite" else "Add to favorites",
                size = 38.dp,
                containerColor = Color.Transparent,
                borderColor = Color.Transparent
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) SonoraCrimson else TextTertiary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
