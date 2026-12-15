package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TapticStyle
import com.example.model.MainTab
import com.example.model.Track
import com.example.ui.theme.SonoraCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Floating iPhone 17 Pro Max Liquid Glass Mini-Player capsule + Floating Pill Tab Bar.
 * Supports horizontal swipe gestures on the Mini-Player to slide seamlessly between tracks.
 */
@Composable
fun FloatingGlassBottomDock(
    currentTrack: Track?,
    isPlaying: Boolean,
    progressFraction: Float,
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onTriggerHaptic: (TapticStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val dragOffsetX = remember { Animatable(0f) }
    var slideDirection by remember { mutableStateOf(1) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val miniScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "miniPlayerPressScale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (currentTrack != null) {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mini_player_card")
                    .offset { IntOffset(dragOffsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        scaleX = miniScale
                        scaleY = miniScale
                    }
                    .pointerInput(currentTrack.id) {
                        var crossedThreshold = false
                        detectHorizontalDragGestures(
                            onDragStart = { crossedThreshold = false },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = (dragOffsetX.value + dragAmount * 0.85f).coerceIn(-160f, 160f)
                                    dragOffsetX.snapTo(next)
                                    if (!crossedThreshold && kotlin.math.abs(next) > 84f) {
                                        crossedThreshold = true
                                        onTriggerHaptic(TapticStyle.LIGHT_TICK)
                                    }
                                }
                            },
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        dragOffsetX.value < -84f -> {
                                            slideDirection = 1
                                            onNextTrack()
                                        }
                                        dragOffsetX.value > 84f -> {
                                            slideDirection = -1
                                            onPreviousTrack()
                                        }
                                    }
                                    dragOffsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.68f,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetX.animateTo(0f, spring(dampingRatio = 0.72f))
                                }
                            }
                        )
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = Color.White),
                        onClick = onOpenFullPlayer
                    ),
                shape = RoundedCornerShape(24.dp),
                tintColor = currentTrack.accentColor,
                glassAlpha = 0.16f,
                borderAlpha = 0.30f
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TrackArtwork(
                            track = currentTrack,
                            cornerRadius = 11.dp,
                            modifier = Modifier.size(44.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        AnimatedContent(
                            targetState = currentTrack,
                            transitionSpec = {
                                (slideInHorizontally(
                                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                                ) { width -> width * slideDirection / 3 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { width -> -width * slideDirection / 3 } + fadeOut())
                            },
                            modifier = Modifier.weight(1f),
                            label = "miniPlayerTrackText"
                        ) { track ->
                            Column {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        MiniSpectrumVisualizer(
                            isPlaying = isPlaying,
                            accentColor = currentTrack.accentColor,
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .size(width = 24.dp, height = 18.dp)
                        )

                        SpringGlassIconButton(
                            onClick = {
                                onTogglePlayPause()
                            },
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            size = 40.dp,
                            containerColor = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier.testTag("mini_player_play_pause")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        SpringGlassIconButton(
                            onClick = {
                                slideDirection = 1
                                onNextTrack()
                            },
                            contentDescription = "Next track",
                            size = 40.dp,
                            containerColor = Color.Transparent,
                            borderColor = Color.Transparent,
                            modifier = Modifier.testTag("mini_player_next")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Razor-thin hairline progress glow along bottom of mini player
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction.coerceIn(0.01f, 1f))
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(currentTrack.accentColor, currentTrack.secondaryColor)
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                }
            }
        }

        // iOS 26 / iPhone 17 Pro Max Floating Glass Capsule Navigation Bar
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("floating_tab_bar"),
            shape = RoundedCornerShape(32.dp),
            tintColor = currentTrack?.accentColor ?: SonoraCrimson,
            glassAlpha = 0.13f,
            borderAlpha = 0.25f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val pillAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        label = "tabPill_${tab.name}"
                    )
                    val tabScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                        label = "tabScale_${tab.name}"
                    )

                    val icon = when (tab) {
                        MainTab.HOME -> if (isSelected) Icons.Rounded.Home else Icons.Outlined.Home
                        MainTab.BROWSE -> if (isSelected) Icons.Rounded.Explore else Icons.Outlined.Explore
                        MainTab.LIBRARY -> if (isSelected) Icons.Rounded.LibraryMusic else Icons.Outlined.LibraryMusic
                        MainTab.SEARCH -> if (isSelected) Icons.Rounded.Search else Icons.Outlined.Search
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(50.dp)
                            .graphicsLayer {
                                scaleX = tabScale
                                scaleY = tabScale
                            }
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Color.White.copy(alpha = 0.14f * pillAlpha)
                            )
                            .border(
                                width = 0.7.dp,
                                color = Color.White.copy(alpha = 0.20f * pillAlpha),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = {
                                    view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                                    onSelectTab(tab)
                                }
                            )
                            .testTag("tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) (currentTrack?.accentColor ?: SonoraCrimson) else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
