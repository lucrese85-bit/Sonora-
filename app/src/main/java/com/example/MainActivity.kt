package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainTab
import com.example.ui.components.AmbientMeshBackdrop
import com.example.ui.components.DynamicIslandOverlay
import com.example.ui.components.FloatingGlassBottomDock
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.FullScreenPlayerSheet
import com.example.ui.screens.HomeListenNowScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.MidnightCrimson
import com.example.ui.theme.MidnightSapphire
import com.example.ui.theme.SonoraCrimson
import com.example.ui.theme.SonoraTheme
import com.example.viewmodel.MusicPlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SonoraApp()
        }
    }
}

@Composable
fun SonoraApp(
    viewModel: MusicPlayerViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val currentTrack = state.currentTrack

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importLocalAudio(uris)
            }
        }
    )

    SonoraTheme(accentColor = currentTrack?.accentColor ?: SonoraCrimson) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Living Mesh Gradient Backdrop reactive to active track palette
            AmbientMeshBackdrop(
                primaryColor = currentTrack?.accentColor ?: MidnightCrimson,
                secondaryColor = currentTrack?.secondaryColor ?: MidnightSapphire,
                isPlaying = state.isPlaying
            )

            // Main Adaptive Content Area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter)
            ) {
                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(initialScale = 0.98f)) togetherWith
                            fadeOut(spring(stiffness = Spring.StiffnessMedium))
                    },
                    label = "mainTabTransition"
                ) { tab ->
                    when (tab) {
                        MainTab.HOME -> HomeListenNowScreen(
                            tracks = state.tracks,
                            mixes = state.mixes,
                            currentTrack = currentTrack,
                            isPlaying = state.isPlaying,
                            favoriteTrackIds = state.favoriteTrackIds,
                            onSelectTrack = { viewModel.selectTrack(it, autoPlay = true, view = view) },
                            onPlayMix = { viewModel.playMix(it, view = view) },
                            onToggleFavorite = { viewModel.toggleFavorite(it, view = view) },
                            onExpandIslandHint = { viewModel.expandDynamicIsland(view = view) },
                            onImportAudioClick = { audioPickerLauncher.launch(arrayOf("audio/*")) }
                        )
                        MainTab.BROWSE -> BrowseScreen(
                            tracks = state.tracks,
                            mixes = state.mixes,
                            currentTrack = currentTrack,
                            eqPreset = state.eqPreset,
                            spatialAudioEnabled = state.spatialAudioEnabled,
                            tapticEnabled = state.tapticEnabled,
                            onPlayMix = { viewModel.playMix(it, view = view) },
                            onSelectTrack = { viewModel.selectTrack(it, autoPlay = true, view = view) },
                            onSelectEqPreset = { viewModel.setEqPreset(it, view = view) },
                            onToggleSpatialAudio = { viewModel.toggleSpatialAudio(view = view) },
                            onToggleTaptic = { viewModel.toggleTapticEngine(view = view) }
                        )
                        MainTab.LIBRARY -> LibraryScreen(
                            tracks = state.tracks,
                            currentTrack = currentTrack,
                            isPlaying = state.isPlaying,
                            favoriteTrackIds = state.favoriteTrackIds,
                            onSelectTrack = { viewModel.selectTrack(it, autoPlay = true, view = view) },
                            onToggleFavorite = { viewModel.toggleFavorite(it, view = view) },
                            onImportAudioClick = { audioPickerLauncher.launch(arrayOf("audio/*")) }
                        )
                        MainTab.SEARCH -> SearchScreen(
                            tracks = state.tracks,
                            searchQuery = state.searchQuery,
                            currentTrack = currentTrack,
                            isPlaying = state.isPlaying,
                            favoriteTrackIds = state.favoriteTrackIds,
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            onSelectTrack = { viewModel.selectTrack(it, autoPlay = true, view = view) },
                            onToggleFavorite = { viewModel.toggleFavorite(it, view = view) }
                        )
                    }
                }
            }

            // Floating Mini-Player Glass Capsule + Floating Liquid Glass Tab Bar
            AnimatedVisibility(
                visible = !state.isFullPlayerOpen,
                enter = fadeIn() + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow)
                ) { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 680.dp)
            ) {
                FloatingGlassBottomDock(
                    currentTrack = currentTrack,
                    isPlaying = state.isPlaying,
                    progressFraction = state.progressFraction,
                    selectedTab = state.selectedTab,
                    onSelectTab = { viewModel.selectTab(it, view = view) },
                    onOpenFullPlayer = { viewModel.openFullPlayer(view = view) },
                    onTogglePlayPause = { viewModel.togglePlayPause(view = view) },
                    onNextTrack = { viewModel.nextTrack(view = view) },
                    onPreviousTrack = { viewModel.previousTrack(view = view) },
                    onTriggerHaptic = { style -> viewModel.triggerHaptic(style, view = view) }
                )
            }

            // Fluid Spring-Expanded Full-Screen Now Playing Sheet
            AnimatedVisibility(
                visible = state.isFullPlayerOpen,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f)
                ) { fullHeight -> fullHeight } +
                    scaleIn(
                        initialScale = 0.92f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 320f)
                    ) +
                    fadeIn(),
                exit = slideOutVertically(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
                ) { fullHeight -> fullHeight } +
                    scaleOut(targetScale = 0.94f) +
                    fadeOut()
            ) {
                FullScreenPlayerSheet(
                    tracks = state.tracks,
                    currentTrackIndex = state.currentTrackIndex,
                    isPlaying = state.isPlaying,
                    isFavorite = state.isCurrentFavorite,
                    positionMs = state.positionMs,
                    durationMs = state.durationMs,
                    progressFraction = state.progressFraction,
                    shuffleEnabled = state.shuffleEnabled,
                    repeatMode = state.repeatMode,
                    volumeFraction = state.volumeFraction,
                    overlayTab = state.playerOverlayTab,
                    eqPreset = state.eqPreset,
                    spatialAudioEnabled = state.spatialAudioEnabled,
                    tapticEnabled = state.tapticEnabled,
                    onClose = { viewModel.closeFullPlayer(view = view) },
                    onSelectTrackIndex = { idx -> viewModel.selectTrackByIndex(idx, autoPlay = true, view = view) },
                    onSelectTrack = { track -> viewModel.selectTrack(track, autoPlay = true, view = view) },
                    onTogglePlayPause = { viewModel.togglePlayPause(view = view) },
                    onNextTrack = { viewModel.nextTrack(view = view) },
                    onPreviousTrack = { viewModel.previousTrack(view = view) },
                    onSeekFraction = { frac, tick -> viewModel.seekToFraction(frac, tick, view = view) },
                    onSeekToMs = { ms -> viewModel.seekTo(ms) },
                    onToggleFavorite = { viewModel.toggleFavorite(view = view) },
                    onToggleShuffle = { viewModel.toggleShuffle(view = view) },
                    onCycleRepeat = { viewModel.cycleRepeatMode(view = view) },
                    onUpdateVolume = { vol -> viewModel.updateVolume(vol) },
                    onSetOverlayTab = { tab -> viewModel.setPlayerOverlayTab(tab, view = view) },
                    onSelectEqPreset = { preset -> viewModel.setEqPreset(preset, view = view) },
                    onToggleSpatialAudio = { viewModel.toggleSpatialAudio(view = view) },
                    onToggleTaptic = { viewModel.toggleTapticEngine(view = view) },
                    onTriggerHaptic = { style -> viewModel.triggerHaptic(style, view = view) }
                )
            }

            // Dynamic Island Overlay (Always anchored at top center above everything!)
            DynamicIslandOverlay(
                track = currentTrack,
                isPlaying = state.isPlaying,
                isFavorite = state.isCurrentFavorite,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                progressFraction = state.progressFraction,
                mode = state.dynamicIslandMode,
                toastText = state.islandToastText,
                shuffleEnabled = state.shuffleEnabled,
                repeatMode = state.repeatMode,
                lastHapticPulse = state.lastHapticPulse,
                onExpand = { viewModel.expandDynamicIsland(view = view) },
                onMinimize = { viewModel.minimizeDynamicIsland(view = view) },
                onOpenFullPlayer = { viewModel.openFullPlayer(view = view) },
                onTogglePlayPause = { viewModel.togglePlayPause(view = view) },
                onNextTrack = { viewModel.nextTrack(view = view) },
                onPreviousTrack = { viewModel.previousTrack(view = view) },
                onSeekFraction = { frac, tick -> viewModel.seekToFraction(frac, tick, view = view) },
                onToggleFavorite = { viewModel.toggleFavorite(view = view) },
                onToggleShuffle = { viewModel.toggleShuffle(view = view) },
                onCycleRepeat = { viewModel.cycleRepeatMode(view = view) },
                onTriggerHaptic = { style -> viewModel.triggerHaptic(style, view = view) }
            )
        }
    }
}
