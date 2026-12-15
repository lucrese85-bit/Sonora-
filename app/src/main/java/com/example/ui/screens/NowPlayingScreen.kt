package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SpatialAudio
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.audio.TapticStyle
import com.example.model.EqPreset
import com.example.model.PlayerOverlayTab
import com.example.model.RepeatMode
import com.example.model.Track
import com.example.ui.components.AmbientMeshBackdrop
import com.example.ui.components.SpringGlassIconButton
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatRemainingMs
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SonoraCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun FullScreenPlayerSheet(
    tracks: List<Track>,
    currentTrackIndex: Int,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    durationMs: Long,
    progressFraction: Float,
    shuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    volumeFraction: Float,
    overlayTab: PlayerOverlayTab,
    eqPreset: EqPreset,
    spatialAudioEnabled: Boolean,
    tapticEnabled: Boolean,
    onClose: () -> Unit,
    onSelectTrackIndex: (Int) -> Unit,
    onSelectTrack: (Track) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekFraction: (Float, Boolean) -> Unit,
    onSeekToMs: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onUpdateVolume: (Float) -> Unit,
    onSetOverlayTab: (PlayerOverlayTab) -> Unit,
    onSelectEqPreset: (EqPreset) -> Unit,
    onToggleSpatialAudio: () -> Unit,
    onToggleTaptic: () -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        if (overlayTab != PlayerOverlayTab.NONE) {
            onSetOverlayTab(PlayerOverlayTab.NONE)
        } else {
            onClose()
        }
    }

    val currentTrack = tracks.getOrNull(currentTrackIndex) ?: return
    val scope = rememberCoroutineScope()
    val dismissOffsetY = remember { Animatable(0f) }

    val sheetCornerRadius = ((dismissOffsetY.value / 420f) * 38f).coerceIn(0f, 38f).dp
    val sheetScale = (1f - (dismissOffsetY.value / 3200f)).coerceIn(0.90f, 1f)

    val animatedAccent by animateColorAsState(
        targetValue = currentTrack.accentColor,
        animationSpec = tween(700),
        label = "fullPlayerAccent"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(0, dismissOffsetY.value.roundToInt()) }
            .graphicsLayer {
                scaleX = sheetScale
                scaleY = sheetScale
            }
            .clip(RoundedCornerShape(topStart = sheetCornerRadius, topEnd = sheetCornerRadius))
            .background(ObsidianBlack)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        scope.launch {
                            val next = (dismissOffsetY.value + dragAmount).coerceAtLeast(0f)
                            dismissOffsetY.snapTo(next)
                        }
                    },
                    onDragEnd = {
                        scope.launch {
                            if (dismissOffsetY.value > 220f) {
                                onClose()
                            } else {
                                dismissOffsetY.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMedium)
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dismissOffsetY.animateTo(0f, spring(dampingRatio = 0.74f))
                        }
                    }
                )
            }
            .testTag("full_screen_player")
    ) {
        AmbientMeshBackdrop(
            primaryColor = currentTrack.accentColor,
            secondaryColor = currentTrack.secondaryColor,
            isPlaying = isPlaying
        )

        // Subtle glass veil over backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.24f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 48.dp, bottom = 14.dp, start = 22.dp, end = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Drag Grabber + Dismiss Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpringGlassIconButton(
                    onClick = onClose,
                    contentDescription = "Minimize player",
                    size = 38.dp,
                    containerColor = Color.White.copy(alpha = 0.10f),
                    borderColor = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.testTag("full_player_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.34f))
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(animatedAccent.copy(alpha = 0.20f))
                        .border(0.7.dp, animatedAccent.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (spatialAudioEnabled) "ATMOS" else "ALAC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                }
            }

            // Center Stage: Either Swipeable Album Art Pager OR Lyrics / Queue / AudioFX Glass Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = overlayTab,
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.94f)) togetherWith
                            (fadeOut(tween(200)) + scaleOut(targetScale = 0.95f))
                    },
                    label = "centerStageOverlay"
                ) { activeOverlay ->
                    when (activeOverlay) {
                        PlayerOverlayTab.NONE -> {
                            SwipeableAlbumArtworkPager(
                                tracks = tracks,
                                currentTrackIndex = currentTrackIndex,
                                isPlaying = isPlaying,
                                onSelectTrackIndex = onSelectTrackIndex
                            )
                        }
                        PlayerOverlayTab.LYRICS -> {
                            SyncedLyricsPanel(
                                track = currentTrack,
                                positionMs = positionMs,
                                onSeekToMs = onSeekToMs
                            )
                        }
                        PlayerOverlayTab.QUEUE -> {
                            QueueOverlayPanel(
                                tracks = tracks,
                                currentTrack = currentTrack,
                                isPlaying = isPlaying,
                                onSelectTrack = onSelectTrack
                            )
                        }
                        PlayerOverlayTab.AUDIO_FX -> {
                            AudioFxOverlayPanel(
                                accentColor = currentTrack.accentColor,
                                secondaryColor = currentTrack.secondaryColor,
                                eqPreset = eqPreset,
                                spatialAudioEnabled = spatialAudioEnabled,
                                tapticEnabled = tapticEnabled,
                                onSelectEqPreset = onSelectEqPreset,
                                onToggleSpatialAudio = onToggleSpatialAudio,
                                onToggleTaptic = onToggleTaptic
                            )
                        }
                    }
                }
            }

            // Track Metadata + Favorite Heart
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = currentTrack,
                    transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                    modifier = Modifier.weight(1f),
                    label = "fullPlayerTrackMeta"
                ) { track ->
                    Column {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${track.artist} — ${track.album}",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                val favScale by animateFloatAsState(
                    targetValue = if (isFavorite) 1.15f else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                    label = "favHeartBounce"
                )
                SpringGlassIconButton(
                    onClick = onToggleFavorite,
                    contentDescription = if (isFavorite) "Remove favorite" else "Favorite track",
                    size = 44.dp,
                    containerColor = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = favScale
                            scaleY = favScale
                        }
                        .testTag("full_player_favorite_btn")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) SonoraCrimson else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tactile Apple Music Scrubber Bar + Lossless Pill + Timecodes
            TactileGlassScrubber(
                progressFraction = progressFraction,
                positionMs = positionMs,
                durationMs = durationMs,
                accentColor = currentTrack.accentColor,
                qualityLabel = currentTrack.audioQuality,
                onSeekFraction = onSeekFraction,
                onTriggerHaptic = onTriggerHaptic
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Main Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpringGlassIconButton(
                    onClick = onToggleShuffle,
                    contentDescription = "Shuffle",
                    size = 44.dp,
                    containerColor = if (shuffleEnabled) animatedAccent.copy(alpha = 0.22f) else Color.Transparent,
                    borderColor = Color.Transparent,
                    modifier = Modifier.testTag("full_player_shuffle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = if (shuffleEnabled) animatedAccent else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                SpringGlassIconButton(
                    onClick = onPreviousTrack,
                    contentDescription = "Previous track",
                    size = 56.dp,
                    containerColor = Color.White.copy(alpha = 0.08f),
                    borderColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.testTag("full_player_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastRewind,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                SpringGlassIconButton(
                    onClick = onTogglePlayPause,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    size = 76.dp,
                    containerColor = Color.White,
                    borderColor = Color.White,
                    modifier = Modifier.testTag("full_player_play_pause_btn")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ObsidianBlack,
                        modifier = Modifier.size(40.dp)
                    )
                }

                SpringGlassIconButton(
                    onClick = onNextTrack,
                    contentDescription = "Next track",
                    size = 56.dp,
                    containerColor = Color.White.copy(alpha = 0.08f),
                    borderColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.testTag("full_player_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                SpringGlassIconButton(
                    onClick = onCycleRepeat,
                    contentDescription = "Repeat",
                    size = 44.dp,
                    containerColor = if (repeatMode != RepeatMode.OFF) animatedAccent.copy(alpha = 0.22f) else Color.Transparent,
                    borderColor = Color.Transparent,
                    modifier = Modifier.testTag("full_player_repeat_btn")
                ) {
                    Icon(
                        imageVector = if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = null,
                        tint = if (repeatMode != RepeatMode.OFF) animatedAccent else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tactile Volume Slider synced with system AudioManager
            TactileVolumeBar(
                volumeFraction = volumeFraction,
                onVolumeChange = onUpdateVolume,
                onTriggerHaptic = onTriggerHaptic
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Liquid Glass Action Bar (Lyrics / Spatial & EQ / Queue)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OverlayToggleChip(
                    icon = Icons.Rounded.Lyrics,
                    label = "Lyrics",
                    isSelected = overlayTab == PlayerOverlayTab.LYRICS,
                    accentColor = animatedAccent,
                    onClick = { onSetOverlayTab(PlayerOverlayTab.LYRICS) },
                    testTag = "player_tab_lyrics"
                )
                OverlayToggleChip(
                    icon = Icons.Rounded.Tune,
                    label = "Spatial & EQ",
                    isSelected = overlayTab == PlayerOverlayTab.AUDIO_FX,
                    accentColor = animatedAccent,
                    onClick = { onSetOverlayTab(PlayerOverlayTab.AUDIO_FX) },
                    testTag = "player_tab_audio_fx"
                )
                OverlayToggleChip(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    label = "Up Next",
                    isSelected = overlayTab == PlayerOverlayTab.QUEUE,
                    accentColor = animatedAccent,
                    onClick = { onSetOverlayTab(PlayerOverlayTab.QUEUE) },
                    testTag = "player_tab_queue"
                )
            }
        }
    }
}

@Composable
private fun SwipeableAlbumArtworkPager(
    tracks: List<Track>,
    currentTrackIndex: Int,
    isPlaying: Boolean,
    onSelectTrackIndex: (Int) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = currentTrackIndex.coerceIn(0, (tracks.size - 1).coerceAtLeast(0)),
        pageCount = { tracks.size }
    )

    LaunchedEffect(currentTrackIndex) {
        if (pagerState.currentPage != currentTrackIndex && currentTrackIndex in tracks.indices) {
            pagerState.animateScrollToPage(
                page = currentTrackIndex,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                if (settled != currentTrackIndex && settled in tracks.indices) {
                    onSelectTrackIndex(settled)
                }
            }
    }

    val playingScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.89f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow),
        label = "artworkPlayingScale"
    )

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 24.dp),
        pageSpacing = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("full_player_artwork_pager")
    ) { page ->
        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
        val absOffset = abs(pageOffset).coerceIn(0f, 1f)
        val cardScale = lerp(1f, 0.88f, absOffset) * (if (page == currentTrackIndex) playingScale else 0.92f)
        val track = tracks[page]

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val artSize = (maxWidth).coerceAtMost(maxHeight).coerceAtMost(310.dp)
                TrackArtwork(
                    track = track,
                    cornerRadius = 26.dp,
                    modifier = Modifier
                        .size(artSize)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            rotationY = pageOffset * -9f
                            alpha = lerp(1f, 0.65f, absOffset)
                        }
                        .shadow(
                            elevation = if (isPlaying) 30.dp else 14.dp,
                            shape = RoundedCornerShape(26.dp),
                            ambientColor = track.accentColor.copy(alpha = 0.65f),
                            spotColor = Color.Black
                        )
                )
            }
        }
    }
}

@Composable
private fun TactileGlassScrubber(
    progressFraction: Float,
    positionMs: Long,
    durationMs: Long,
    accentColor: Color,
    qualityLabel: String,
    onSeekFraction: (Float, Boolean) -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var lastDetentStep by remember { mutableIntStateOf(-1) }

    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 11.dp else 6.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "scrubberHeight"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeekFraction(frac, true)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            onTriggerHaptic(TapticStyle.LIGHT_TICK)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            val step = (frac * 24).toInt()
                            val crossed = step != lastDetentStep
                            if (crossed) lastDetentStep = step
                            onSeekFraction(frac, crossed)
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false }
                    )
                }
                .testTag("full_player_scrubber"),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0.01f, 1f))
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.92f),
                                    accentColor
                                )
                            )
                        )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatTimeMs(positionMs),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SpatialAudio,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = qualityLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextSecondary
                )
            }

            Text(
                text = formatRemainingMs(positionMs, durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TactileVolumeBar(
    volumeFraction: Float,
    onVolumeChange: (Float) -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    val barHeight by animateDpAsState(
        targetValue = if (isDragging) 10.dp else 5.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "volumeBarHeight"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = "Lower volume",
            tint = TextTertiary,
            modifier = Modifier
                .size(20.dp)
                .clickable {
                    onTriggerHaptic(TapticStyle.LIGHT_TICK)
                    onVolumeChange((volumeFraction - 0.1f).coerceAtLeast(0f))
                }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(26.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onTriggerHaptic(TapticStyle.LIGHT_TICK)
                        onVolumeChange((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            onTriggerHaptic(TapticStyle.LIGHT_TICK)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            onVolumeChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false }
                    )
                }
                .testTag("full_player_volume_slider"),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(volumeFraction.coerceIn(0.01f, 1f))
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Increase volume",
            tint = TextTertiary,
            modifier = Modifier
                .size(20.dp)
                .clickable {
                    onTriggerHaptic(TapticStyle.LIGHT_TICK)
                    onVolumeChange((volumeFraction + 0.1f).coerceAtMost(1f))
                }
        )
    }
}

@Composable
private fun OverlayToggleChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.25f)
                else Color.White.copy(alpha = 0.08f)
            )
            .border(
                width = 0.7.dp,
                color = if (isSelected) accentColor.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color.White else TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = if (isSelected) Color.White else TextSecondary
        )
    }
}
