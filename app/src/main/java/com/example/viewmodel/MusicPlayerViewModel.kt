package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticPulseEvent
import com.example.audio.SonoraAudioEngine
import com.example.audio.TapticFeedbackManager
import com.example.audio.TapticStyle
import com.example.data.MusicRepository
import com.example.model.CuratedMix
import com.example.model.DynamicIslandMode
import com.example.model.EqPreset
import com.example.model.MainTab
import com.example.model.PlayerOverlayTab
import com.example.model.RepeatMode
import com.example.model.Track
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MusicPlayerUiState(
    val tracks: List<Track> = emptyList(),
    val mixes: List<CuratedMix> = emptyList(),
    val queueIds: List<String> = emptyList(),
    val currentTrackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 24_000L,
    val favoriteTrackIds: Set<String> = emptySet(),
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val selectedTab: MainTab = MainTab.HOME,
    val searchQuery: String = "",
    val dynamicIslandMode: DynamicIslandMode = DynamicIslandMode.COMPACT,
    val islandToastText: String? = null,
    val isFullPlayerOpen: Boolean = false,
    val playerOverlayTab: PlayerOverlayTab = PlayerOverlayTab.NONE,
    val volumeFraction: Float = 0.72f,
    val eqPreset: EqPreset = EqPreset.SPATIAL_STUDIO,
    val spatialAudioEnabled: Boolean = true,
    val tapticEnabled: Boolean = true,
    val lastHapticPulse: HapticPulseEvent? = null
) {
    val currentTrack: Track?
        get() = tracks.getOrNull(currentTrackIndex)

    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isCurrentFavorite: Boolean
        get() = currentTrack?.id in favoriteTrackIds
}

class MusicPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository(application.applicationContext)
    private val audioEngine = SonoraAudioEngine(application.applicationContext)
    private val tapticManager = TapticFeedbackManager(application.applicationContext)

    private val _uiState = MutableStateFlow(MusicPlayerUiState())
    val uiState: StateFlow<MusicPlayerUiState> = _uiState.asStateFlow()

    private var positionTickerJob: Job? = null
    private var toastJob: Job? = null
    private var hasLoadedInitialTrack = false

    init {
        val initialTracks = repository.getBundledTracks()
        val initialMixes = repository.getCuratedMixes()
        _uiState.update {
            it.copy(
                tracks = initialTracks,
                mixes = initialMixes,
                queueIds = initialTracks.map { t -> t.id },
                durationMs = initialTracks.firstOrNull()?.durationMs ?: 24_000L,
                volumeFraction = audioEngine.getSystemVolumeFraction()
            )
        }

        audioEngine.setCallbacks(
            onCompletion = { handleTrackEnded() },
            onPrepared = { preparedDuration ->
                _uiState.update { state ->
                    val updatedTracks = state.tracks.mapIndexed { idx, t ->
                        if (idx == state.currentTrackIndex && t.durationMs != preparedDuration) {
                            t.copy(durationMs = preparedDuration)
                        } else t
                    }
                    state.copy(tracks = updatedTracks, durationMs = preparedDuration)
                }
            }
        )

        initialTracks.firstOrNull()?.let { firstTrack ->
            audioEngine.loadAndPlay(firstTrack, autoPlay = false)
            hasLoadedInitialTrack = true
        }

        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                tapticManager.isEnabled = prefs.tapticEnabled
                audioEngine.updateAudioEffects(prefs.eqPreset, prefs.spatialAudioEnabled)
                _uiState.update {
                    it.copy(
                        favoriteTrackIds = prefs.favoriteTrackIds,
                        eqPreset = prefs.eqPreset,
                        spatialAudioEnabled = prefs.spatialAudioEnabled,
                        tapticEnabled = prefs.tapticEnabled
                    )
                }
            }
        }

        viewModelScope.launch {
            tapticManager.lastPulse.collect { pulse ->
                _uiState.update { it.copy(lastHapticPulse = pulse) }
            }
        }
    }

    fun triggerHaptic(style: TapticStyle, view: View? = null) {
        tapticManager.trigger(style, view)
    }

    fun selectTab(tab: MainTab, view: View? = null) {
        tapticManager.trigger(TapticStyle.LIGHT_TICK, view)
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun togglePlayPause(view: View? = null) {
        tapticManager.trigger(TapticStyle.SOFT_SNAP, view)
        val state = _uiState.value
        val track = state.currentTrack ?: return
        if (!hasLoadedInitialTrack) {
            audioEngine.loadAndPlay(track, autoPlay = true)
            hasLoadedInitialTrack = true
            startTicker()
            _uiState.update { it.copy(isPlaying = true) }
            return
        }

        if (state.isPlaying) {
            audioEngine.pause()
            stopTicker()
            _uiState.update { it.copy(isPlaying = false) }
        } else {
            audioEngine.play()
            startTicker()
            _uiState.update { it.copy(isPlaying = true) }
        }
    }

    fun selectTrack(track: Track, autoPlay: Boolean = true, view: View? = null) {
        val index = _uiState.value.tracks.indexOfFirst { it.id == track.id }
        if (index < 0) return
        tapticManager.trigger(TapticStyle.TRACK_SLIDE, view)
        loadTrackAtIndex(index, autoPlay = autoPlay)
    }

    fun selectTrackByIndex(index: Int, autoPlay: Boolean = true, view: View? = null) {
        val tracks = _uiState.value.tracks
        if (index !in tracks.indices) return
        if (index == _uiState.value.currentTrackIndex && hasLoadedInitialTrack) return
        tapticManager.trigger(TapticStyle.TRACK_SLIDE, view)
        loadTrackAtIndex(index, autoPlay = autoPlay)
    }

    fun playMix(mix: CuratedMix, view: View? = null) {
        tapticManager.trigger(TapticStyle.ISLAND_POP, view)
        val firstTrack = _uiState.value.tracks.firstOrNull { it.id in mix.trackIds } ?: return
        val firstIdx = _uiState.value.tracks.indexOfFirst { it.id == firstTrack.id }
        val remainingIds = _uiState.value.tracks.map { it.id }.filterNot { it in mix.trackIds }
        _uiState.update { it.copy(queueIds = mix.trackIds + remainingIds) }
        loadTrackAtIndex(firstIdx, autoPlay = true)
        showIslandToast("Playing ${mix.title}")
    }

    fun nextTrack(view: View? = null) {
        tapticManager.trigger(TapticStyle.TRACK_SLIDE, view)
        val state = _uiState.value
        if (state.tracks.isEmpty()) return
        val nextIdx = if (state.shuffleEnabled && state.tracks.size > 1) {
            val candidates = state.tracks.indices.filter { it != state.currentTrackIndex }
            candidates.random()
        } else {
            (state.currentTrackIndex + 1) % state.tracks.size
        }
        loadTrackAtIndex(nextIdx, autoPlay = true)
    }

    fun previousTrack(view: View? = null) {
        tapticManager.trigger(TapticStyle.TRACK_SLIDE, view)
        val state = _uiState.value
        if (state.tracks.isEmpty()) return
        if (state.positionMs > 3_500L) {
            seekTo(0L)
            return
        }
        val prevIdx = if (state.currentTrackIndex - 1 < 0) {
            state.tracks.lastIndex
        } else {
            state.currentTrackIndex - 1
        }
        loadTrackAtIndex(prevIdx, autoPlay = true)
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _uiState.value.durationMs.coerceAtLeast(1L))
        audioEngine.seekTo(clamped)
        _uiState.update { it.copy(positionMs = clamped) }
    }

    fun seekToFraction(fraction: Float, hapticOnTick: Boolean = false, view: View? = null) {
        if (hapticOnTick) {
            tapticManager.trigger(TapticStyle.LIGHT_TICK, view)
        }
        val target = (_uiState.value.durationMs * fraction.coerceIn(0f, 1f)).toLong()
        seekTo(target)
    }

    fun toggleFavorite(trackId: String? = null, view: View? = null) {
        val targetId = trackId ?: _uiState.value.currentTrack?.id ?: return
        val willBeFavorite = targetId !in _uiState.value.favoriteTrackIds
        tapticManager.trigger(
            if (willBeFavorite) TapticStyle.ISLAND_POP else TapticStyle.LIGHT_TICK,
            view
        )
        viewModelScope.launch {
            repository.setFavorite(targetId, willBeFavorite)
        }
        showIslandToast(if (willBeFavorite) "Added to Favorites" else "Removed Favorite")
    }

    fun toggleShuffle(view: View? = null) {
        tapticManager.trigger(TapticStyle.SOFT_SNAP, view)
        val next = !_uiState.value.shuffleEnabled
        _uiState.update { it.copy(shuffleEnabled = next) }
        showIslandToast(if (next) "Shuffle On" else "Shuffle Off")
    }

    fun cycleRepeatMode(view: View? = null) {
        tapticManager.trigger(TapticStyle.SOFT_SNAP, view)
        val next = when (_uiState.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _uiState.update { it.copy(repeatMode = next) }
        val msg = when (next) {
            RepeatMode.OFF -> "Repeat Off"
            RepeatMode.ALL -> "Repeat All"
            RepeatMode.ONE -> "Repeat One"
        }
        showIslandToast(msg)
    }

    fun expandDynamicIsland(view: View? = null) {
        if (_uiState.value.dynamicIslandMode == DynamicIslandMode.EXPANDED) return
        tapticManager.trigger(TapticStyle.ISLAND_POP, view)
        _uiState.update { it.copy(dynamicIslandMode = DynamicIslandMode.EXPANDED, islandToastText = null) }
    }

    fun minimizeDynamicIsland(view: View? = null) {
        if (_uiState.value.dynamicIslandMode == DynamicIslandMode.COMPACT) return
        tapticManager.trigger(TapticStyle.LIGHT_TICK, view)
        _uiState.update { it.copy(dynamicIslandMode = DynamicIslandMode.COMPACT) }
    }

    fun openFullPlayer(view: View? = null) {
        tapticManager.trigger(TapticStyle.SOFT_SNAP, view)
        _uiState.update {
            it.copy(
                isFullPlayerOpen = true,
                dynamicIslandMode = DynamicIslandMode.COMPACT
            )
        }
    }

    fun closeFullPlayer(view: View? = null) {
        tapticManager.trigger(TapticStyle.LIGHT_TICK, view)
        _uiState.update {
            it.copy(
                isFullPlayerOpen = false,
                playerOverlayTab = PlayerOverlayTab.NONE
            )
        }
    }

    fun setPlayerOverlayTab(tab: PlayerOverlayTab, view: View? = null) {
        tapticManager.trigger(TapticStyle.LIGHT_TICK, view)
        _uiState.update { state ->
            val next = if (state.playerOverlayTab == tab) PlayerOverlayTab.NONE else tab
            state.copy(playerOverlayTab = next)
        }
    }

    fun updateVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        audioEngine.setSystemVolumeFraction(clamped)
        _uiState.update { it.copy(volumeFraction = clamped) }
    }

    fun setEqPreset(preset: EqPreset, view: View? = null) {
        tapticManager.trigger(TapticStyle.SOFT_SNAP, view)
        viewModelScope.launch {
            repository.setEqPreset(preset)
        }
        showIslandToast(preset.label)
    }

    fun toggleSpatialAudio(view: View? = null) {
        val next = !_uiState.value.spatialAudioEnabled
        tapticManager.trigger(TapticStyle.ISLAND_POP, view)
        viewModelScope.launch {
            repository.setSpatialAudio(next)
        }
        showIslandToast(if (next) "Spatial Audio On" else "Spatial Audio Off")
    }

    fun toggleTapticEngine(view: View? = null) {
        val next = !_uiState.value.tapticEnabled
        if (next) {
            tapticManager.isEnabled = true
            tapticManager.trigger(TapticStyle.ISLAND_POP, view)
        }
        viewModelScope.launch {
            repository.setTapticEnabled(next)
        }
    }

    fun addToQueue(track: Track, view: View? = null) {
        tapticManager.trigger(TapticStyle.SOFT_SNAP, view)
        _uiState.update { state ->
            val updated = state.queueIds.filterNot { it == track.id } + track.id
            state.copy(queueIds = updated)
        }
        showIslandToast("Added to Queue")
    }

    fun importLocalAudio(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val imported = repository.importLocalAudioTracks(uris)
            if (imported.isNotEmpty()) {
                _uiState.update { state ->
                    val existingIds = state.tracks.map { it.id }.toSet()
                    val fresh = imported.filterNot { it.id in existingIds }
                    val merged = state.tracks + fresh
                    state.copy(
                        tracks = merged,
                        queueIds = merged.map { it.id }
                    )
                }
                tapticManager.trigger(TapticStyle.ISLAND_POP)
                showIslandToast("Imported ${imported.size} track${if (imported.size > 1) "s" else ""}")
                val firstImported = imported.first()
                val idx = _uiState.value.tracks.indexOfFirst { it.id == firstImported.id }
                if (idx >= 0) {
                    loadTrackAtIndex(idx, autoPlay = true)
                }
            }
        }
    }

    private fun loadTrackAtIndex(index: Int, autoPlay: Boolean) {
        val track = _uiState.value.tracks.getOrNull(index) ?: return
        hasLoadedInitialTrack = true
        audioEngine.loadAndPlay(track, autoPlay = autoPlay)
        _uiState.update {
            it.copy(
                currentTrackIndex = index,
                isPlaying = autoPlay,
                positionMs = 0L,
                durationMs = track.durationMs
            )
        }
        if (autoPlay) startTicker() else stopTicker()
    }

    private fun handleTrackEnded() {
        val state = _uiState.value
        when (state.repeatMode) {
            RepeatMode.ONE -> {
                seekTo(0L)
                audioEngine.play()
            }
            RepeatMode.ALL -> {
                nextTrack()
            }
            RepeatMode.OFF -> {
                if (state.currentTrackIndex < state.tracks.lastIndex) {
                    nextTrack()
                } else {
                    stopTicker()
                    _uiState.update { it.copy(isPlaying = false, positionMs = 0L) }
                }
            }
        }
    }

    private fun startTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = viewModelScope.launch {
            while (isActive) {
                val pos = audioEngine.getCurrentPositionMs()
                _uiState.update { state ->
                    state.copy(positionMs = pos.coerceAtMost(state.durationMs))
                }
                delay(48L)
            }
        }
    }

    private fun stopTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    private fun showIslandToast(message: String) {
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            _uiState.update { it.copy(islandToastText = message) }
            delay(2100L)
            _uiState.update { it.copy(islandToastText = null) }
        }
    }

    override fun onCleared() {
        stopTicker()
        toastJob?.cancel()
        audioEngine.release()
        super.onCleared()
    }
}
