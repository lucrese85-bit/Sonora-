package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SpatialAudio
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.HapticPulseEvent
import com.example.audio.TapticStyle
import com.example.model.DynamicIslandMode
import com.example.model.RepeatMode as TrackRepeatMode
import com.example.model.Track
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SonoraCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DynamicIslandOverlay(
    track: Track?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    durationMs: Long,
    progressFraction: Float,
    mode: DynamicIslandMode,
    toastText: String?,
    shuffleEnabled: Boolean,
    repeatMode: TrackRepeatMode,
    lastHapticPulse: HapticPulseEvent?,
    onExpand: () -> Unit,
    onMinimize: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekFraction: (Float, Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isExpanded = mode == DynamicIslandMode.EXPANDED
    val accent = track?.accentColor ?: SonoraCrimson
    val secondary = track?.secondaryColor ?: SonoraCrimson

    val animatedAccent by animateColorAsState(
        targetValue = accent,
        animationSpec = tween(600),
        label = "islandAccent"
    )

    // Brief visual Taptic halo pulse whenever a haptic simulation fires
    var showPulseRing by remember { mutableStateOf(false) }
    LaunchedEffect(lastHapticPulse?.id) {
        if (lastHapticPulse != null) {
            showPulseRing = true
            delay(180L)
            showPulseRing = false
        }
    }
    val pulseBorderAlpha by animateFloatAsState(
        targetValue = if (showPulseRing) 0.72f else 0.22f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "tapticPulseAlpha"
    )

    // Live clock string for iPhone 17 Pro Max status bar
    var clockText by remember { mutableStateOf(currentClockString()) }
    LaunchedEffect(Unit) {
        while (true) {
            clockText = currentClockString()
            delay(15_000L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(20f)
    ) {
        // Full-screen dismissal scrim when Dynamic Island is expanded (tap outside to minimize)
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(200))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.46f))
                    .testTag("dynamic_island_scrim")
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            onMinimize()
                        })
                    }
            )
        }

        // Top iPhone 17 Pro Max Status Bar + Morphing Dynamic Island Container
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 6.dp, start = 12.dp, end = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val maxIslandWidth = (maxWidth - 4.dp).coerceAtMost(386.dp)
            val compactWidth = if (toastText != null) 238.dp else 198.dp

            val islandWidth by animateDpAsState(
                targetValue = if (isExpanded) maxIslandWidth else compactWidth,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = 340f
                ),
                label = "islandWidth"
            )
            val islandHeight by animateDpAsState(
                targetValue = if (isExpanded) 236.dp else 36.dp,
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = 340f
                ),
                label = "islandHeight"
            )
            val islandCorner by animateDpAsState(
                targetValue = if (isExpanded) 40.dp else 22.dp,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = 350f
                ),
                label = "islandCorner"
            )

            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val pressScale by animateFloatAsState(
                targetValue = if (isPressed && !isExpanded) 1.05f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                label = "islandPressScale"
            )

            // Status bar time & signal/battery indicators fade cleanly when Island expands
            val statusBarAlpha by animateFloatAsState(
                targetValue = if (isExpanded) 0f else 1f,
                animationSpec = tween(220),
                label = "statusBarAlpha"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .padding(horizontal = 10.dp)
                    .graphicsLayer { alpha = statusBarAlpha },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = TextPrimary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Cellular signal",
                        tint = TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = "Wi-Fi",
                        tint = TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.BatteryFull,
                        contentDescription = "Battery",
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val islandShape = RoundedCornerShape(islandCorner)
            val borderBrush = Brush.linearGradient(
                colors = listOf(
                    animatedAccent.copy(alpha = pulseBorderAlpha),
                    Color.White.copy(alpha = if (isExpanded) 0.24f else 0.14f),
                    secondary.copy(alpha = pulseBorderAlpha * 0.8f)
                )
            )

            Box(
                modifier = Modifier
                    .width(islandWidth)
                    .height(islandHeight)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .shadow(
                        elevation = if (isExpanded) 28.dp else 12.dp,
                        shape = islandShape,
                        ambientColor = animatedAccent.copy(alpha = 0.55f),
                        spotColor = Color.Black
                    )
                    .clip(islandShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF06060A),
                                ObsidianBlack,
                                if (isExpanded) animatedAccent.copy(alpha = 0.12f) else ObsidianBlack
                            )
                        )
                    )
                    .border(
                        width = if (showPulseRing) 1.3.dp else 0.9.dp,
                        brush = borderBrush,
                        shape = islandShape
                    )
                    .pointerInput(isExpanded) {
                        if (isExpanded) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount < -24f) {
                                    onMinimize()
                                }
                            }
                        }
                    }
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onLongClick = {
                            if (!isExpanded) {
                                onExpand()
                            } else {
                                onMinimize()
                            }
                        },
                        onClick = {
                            if (!isExpanded) {
                                // Single tap opens Full Player; Long press expands Dynamic Island
                                view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                                onOpenFullPlayer()
                            }
                        }
                    )
                    .testTag(if (isExpanded) "dynamic_island_expanded" else "dynamic_island_compact")
            ) {
                AnimatedContent(
                    targetState = isExpanded,
                    transitionSpec = {
                        (fadeIn(tween(240, delayMillis = 50)) + scaleIn(initialScale = 0.94f)) togetherWith
                            (fadeOut(tween(150)) + scaleOut(targetScale = 0.96f))
                    },
                    label = "islandBodyContent"
                ) { expanded ->
                    if (!expanded) {
                        CompactDynamicIslandContent(
                            track = track,
                            isPlaying = isPlaying,
                            toastText = toastText,
                            accentColor = animatedAccent
                        )
                    } else {
                        ExpandedDynamicIslandContent(
                            track = track,
                            isPlaying = isPlaying,
                            isFavorite = isFavorite,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            progressFraction = progressFraction,
                            accentColor = animatedAccent,
                            secondaryColor = secondary,
                            shuffleEnabled = shuffleEnabled,
                            repeatMode = repeatMode,
                            onTogglePlayPause = onTogglePlayPause,
                            onNextTrack = onNextTrack,
                            onPreviousTrack = onPreviousTrack,
                            onSeekFraction = onSeekFraction,
                            onToggleFavorite = onToggleFavorite,
                            onToggleShuffle = onToggleShuffle,
                            onCycleRepeat = onCycleRepeat,
                            onOpenFullPlayer = onOpenFullPlayer,
                            onTriggerHaptic = onTriggerHaptic
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDynamicIslandContent(
    track: Track?,
    isPlaying: Boolean,
    toastText: String?,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            TrackArtwork(
                track = track,
                cornerRadius = 8.dp,
                modifier = Modifier.size(22.dp)
            )
            if (toastText != null) {
                Text(
                    text = toastText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                // Subtle lens / sensor pill aesthetic in the center-left
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF101322))
                        .border(0.6.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                )
            }
        }

        MiniSpectrumVisualizer(
            isPlaying = isPlaying,
            accentColor = accentColor,
            barCount = 6,
            barWidth = 2.5.dp,
            maxHeight = 16.dp,
            modifier = Modifier.size(width = 28.dp, height = 18.dp)
        )
    }
}

@Composable
private fun ExpandedDynamicIslandContent(
    track: Track?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    positionMs: Long,
    durationMs: Long,
    progressFraction: Float,
    accentColor: Color,
    secondaryColor: Color,
    shuffleEnabled: Boolean,
    repeatMode: TrackRepeatMode,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onSeekFraction: (Float, Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Row 1: Album Art + Track Metadata + Favorite & Expand Full Player
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackArtwork(
                track = track,
                cornerRadius = 15.dp,
                modifier = Modifier
                    .size(56.dp)
                    .clickable { onOpenFullPlayer() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track?.title ?: "Sonora",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track?.artist ?: "Select a track",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SpatialAudio,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = track?.audioQuality ?: "Lossless",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = accentColor,
                        maxLines = 1
                    )
                }
            }

            SpringGlassIconButton(
                onClick = onToggleFavorite,
                contentDescription = if (isFavorite) "Remove favorite" else "Favorite track",
                size = 38.dp,
                containerColor = Color.White.copy(alpha = 0.08f),
                borderColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier.testTag("island_favorite_btn")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) SonoraCrimson else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            SpringGlassIconButton(
                onClick = onOpenFullPlayer,
                contentDescription = "Open full screen player",
                size = 38.dp,
                containerColor = Color.White.copy(alpha = 0.08f),
                borderColor = Color.White.copy(alpha = 0.14f),
                modifier = Modifier.testTag("island_expand_player_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Row 2: Interactive Live Waveform Scrubber + Tabular Timecodes
        Column(modifier = Modifier.fillMaxWidth()) {
            InteractiveIslandWaveform(
                peaks = track?.waveformPeaks ?: List(28) { 0.45f },
                progressFraction = progressFraction,
                isPlaying = isPlaying,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                onSeekFraction = onSeekFraction,
                onTriggerHaptic = onTriggerHaptic,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("island_interactive_waveform")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatTimeMs(positionMs),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextTertiary
                )
                Text(
                    text = formatRemainingMs(positionMs, durationMs),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextTertiary
                )
            }
        }

        // Row 3: Full Playback Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpringGlassIconButton(
                onClick = onToggleShuffle,
                contentDescription = "Toggle shuffle",
                size = 38.dp,
                containerColor = if (shuffleEnabled) accentColor.copy(alpha = 0.24f) else Color.Transparent,
                borderColor = Color.Transparent,
                modifier = Modifier.testTag("island_shuffle_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = null,
                    tint = if (shuffleEnabled) accentColor else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            SpringGlassIconButton(
                onClick = onPreviousTrack,
                contentDescription = "Previous track",
                size = 44.dp,
                containerColor = Color.White.copy(alpha = 0.08f),
                borderColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.testTag("island_prev_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastRewind,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            SpringGlassIconButton(
                onClick = onTogglePlayPause,
                contentDescription = if (isPlaying) "Pause" else "Play",
                size = 52.dp,
                containerColor = Color.White,
                borderColor = Color.White,
                modifier = Modifier.testTag("island_play_pause_btn")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = ObsidianBlack,
                    modifier = Modifier.size(28.dp)
                )
            }

            SpringGlassIconButton(
                onClick = onNextTrack,
                contentDescription = "Next track",
                size = 44.dp,
                containerColor = Color.White.copy(alpha = 0.08f),
                borderColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.testTag("island_next_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            SpringGlassIconButton(
                onClick = onCycleRepeat,
                contentDescription = "Cycle repeat mode",
                size = 38.dp,
                containerColor = if (repeatMode != TrackRepeatMode.OFF) accentColor.copy(alpha = 0.24f) else Color.Transparent,
                borderColor = Color.Transparent,
                modifier = Modifier.testTag("island_repeat_btn")
            ) {
                Icon(
                    imageVector = if (repeatMode == TrackRepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = null,
                    tint = if (repeatMode != TrackRepeatMode.OFF) accentColor else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun InteractiveIslandWaveform(
    peaks: List<Float>,
    progressFraction: Float,
    isPlaying: Boolean,
    accentColor: Color,
    secondaryColor: Color,
    onSeekFraction: (Float, Boolean) -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val barCount = 28
    val infiniteTransition = rememberInfiniteTransition(label = "islandWaveform")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "islandWavePhase"
    )

    var lastHapticBar by remember { mutableIntStateOf(-1) }
    var isScrubbing by remember { mutableStateOf(false) }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeekFraction(frac, true)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isScrubbing = true
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        lastHapticBar = (frac * barCount).toInt()
                        onTriggerHaptic(TapticStyle.LIGHT_TICK)
                        onSeekFraction(frac, false)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val barIdx = (frac * barCount).toInt()
                        val crossedBar = barIdx != lastHapticBar
                        if (crossedBar) lastHapticBar = barIdx
                        onSeekFraction(frac, crossedBar)
                    },
                    onDragEnd = { isScrubbing = false },
                    onDragCancel = { isScrubbing = false }
                )
            }
    ) {
        val w = size.width
        val h = size.height
        val slotW = w / barCount
        val barW = (slotW * 0.56f).coerceIn(3.dp.toPx(), 6.dp.toPx())
        val activeBarIndex = (progressFraction * barCount).toInt().coerceIn(0, barCount - 1)

        for (i in 0 until barCount) {
            val peakIdx = (i * peaks.size) / barCount
            val baseAmp = peaks.getOrElse(peakIdx) { 0.45f }
            val liveOscillation = if (isPlaying) {
                0.76f + 0.34f * abs(sin(wavePhase + i * 0.48f))
            } else {
                0.72f
            }
            val amp = (baseAmp * liveOscillation).coerceIn(0.18f, 1.0f)
            val isActiveOrPlayed = i <= activeBarIndex
            val isPlayhead = i == activeBarIndex

            val heightMultiplier = when {
                isPlayhead && isScrubbing -> 1.0f
                isPlayhead -> (amp * 1.12f).coerceAtMost(1.0f)
                else -> amp
            }
            val barH = (h * heightMultiplier).coerceAtLeast(barW * 1.4f)
            val x = i * slotW + (slotW - barW) / 2f
            val y = (h - barH) / 2f

            val barColor = when {
                isPlayhead -> Color.White
                isActiveOrPlayed -> {
                    val t = i.toFloat() / barCount.toFloat()
                    androidx.compose.ui.graphics.lerp(accentColor, secondaryColor, t)
                }
                else -> Color.White.copy(alpha = 0.22f)
            }

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

private fun currentClockString(): String {
    return SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
}
