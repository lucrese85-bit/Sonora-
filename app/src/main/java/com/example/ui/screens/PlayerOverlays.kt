package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.SpatialAudio
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqPreset
import com.example.model.Track
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MiniSpectrumVisualizer
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun SyncedLyricsPanel(
    track: Track,
    positionMs: Long,
    onSeekToMs: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLineIndex = track.lyrics.indexOfLast { it.timestampMs <= positionMs }.coerceAtLeast(0)
    val listState = rememberLazyListState()

    LaunchedEffect(activeLineIndex) {
        listState.animateScrollToItem((activeLineIndex - 1).coerceAtLeast(0))
    }

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxSize()
            .testTag("lyrics_panel"),
        shape = RoundedCornerShape(30.dp),
        tintColor = track.accentColor,
        glassAlpha = 0.14f,
        borderAlpha = 0.24f
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(track.lyrics) { index, line ->
                val isActive = index == activeLineIndex
                val textColor by animateColorAsState(
                    targetValue = when {
                        isActive -> TextPrimary
                        index < activeLineIndex -> TextTertiary
                        else -> TextSecondary.copy(alpha = 0.55f)
                    },
                    animationSpec = tween(320),
                    label = "lyricColor_$index"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isActive) 1.04f else 0.96f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
                    label = "lyricScale_$index"
                )

                Text(
                    text = line.text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = (22 * scale).sp,
                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                        lineHeight = 29.sp
                    ),
                    color = textColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSeekToMs(line.timestampMs) }
                        .padding(vertical = 4.dp)
                        .testTag("lyric_line_$index")
                )
            }
        }
    }
}

@Composable
fun QueueOverlayPanel(
    tracks: List<Track>,
    currentTrack: Track?,
    isPlaying: Boolean,
    onSelectTrack: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        modifier = modifier
            .fillMaxSize()
            .testTag("queue_panel"),
        shape = RoundedCornerShape(30.dp),
        tintColor = currentTrack?.accentColor ?: Color.White,
        glassAlpha = 0.14f,
        borderAlpha = 0.24f
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            Text(
                text = "Playing Next",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${tracks.size} tracks in spatial queue",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(tracks, key = { _, t -> t.id }) { idx, item ->
                    val isCurrent = item.id == currentTrack?.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isCurrent) item.accentColor.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                width = 0.7.dp,
                                color = if (isCurrent) item.accentColor.copy(alpha = 0.45f)
                                else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectTrack(item) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("queue_item_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TrackArtwork(
                            track = item,
                            cornerRadius = 10.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.artist,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isCurrent) {
                            MiniSpectrumVisualizer(
                                isPlaying = isPlaying,
                                accentColor = item.accentColor,
                                modifier = Modifier.size(width = 24.dp, height = 16.dp)
                            )
                        } else {
                            Text(
                                text = formatTimeMs(item.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioFxOverlayPanel(
    accentColor: Color,
    secondaryColor: Color,
    eqPreset: EqPreset,
    spatialAudioEnabled: Boolean,
    tapticEnabled: Boolean,
    onSelectEqPreset: (EqPreset) -> Unit,
    onToggleSpatialAudio: () -> Unit,
    onToggleTaptic: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        modifier = modifier
            .fillMaxSize()
            .testTag("audio_fx_panel"),
        shape = RoundedCornerShape(30.dp),
        tintColor = accentColor,
        glassAlpha = 0.14f,
        borderAlpha = 0.24f
    ) {
        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text(
                    text = "Spatial Sound & Taptics",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { onToggleSpatialAudio() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("toggle_spatial_audio"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SpatialAudio,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Spatial Audio Stage",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = TextPrimary
                        )
                        Text(
                            text = "Dynamic acoustic widening",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = spatialAudioEnabled,
                        onCheckedChange = { onToggleSpatialAudio() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accentColor
                        )
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { onToggleTaptic() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("toggle_taptic_engine"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = secondaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Taptic Engine Haptics",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = TextPrimary
                        )
                        Text(
                            text = "Detents on scrub, slide & Island pop",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = tapticEnabled,
                        onCheckedChange = { onToggleTaptic() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accentColor
                        )
                    )
                }
            }

            item {
                EqCurveVisualizer(
                    preset = eqPreset,
                    accentColor = accentColor,
                    secondaryColor = secondaryColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EqPreset.entries.forEach { preset ->
                        val selected = preset == eqPreset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) accentColor.copy(alpha = 0.24f)
                                    else Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    width = 0.7.dp,
                                    color = if (selected) accentColor.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectEqPreset(preset) }
                                .padding(horizontal = 14.dp, vertical = 11.dp)
                                .testTag("eq_preset_${preset.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Equalizer,
                                    contentDescription = null,
                                    tint = if (selected) accentColor else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
                                    color = TextPrimary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqCurveVisualizer(
    preset: EqPreset,
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val bands = listOf("60Hz", "230Hz", "910Hz", "3.6k", "14k")
    val animatedHeights = preset.bandsDb.mapIndexed { idx, db ->
        val norm = ((db + 3f) / 9f).coerceIn(0.15f, 1f)
        val anim by animateFloatAsState(
            targetValue = norm,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
            label = "eqBand_$idx"
        )
        anim
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.Black.copy(alpha = 0.32f))
            .border(0.6.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val count = animatedHeights.size
                val slot = size.width / count
                val barW = 14.dp.toPx()
                animatedHeights.forEachIndexed { i, frac ->
                    val barH = size.height * frac
                    val x = i * slot + (slot - barW) / 2f
                    val y = size.height - barH
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(accentColor, secondaryColor)),
                        topLeft = Offset(x, y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                bands.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextTertiary
                    )
                }
            }
        }
    }
}
