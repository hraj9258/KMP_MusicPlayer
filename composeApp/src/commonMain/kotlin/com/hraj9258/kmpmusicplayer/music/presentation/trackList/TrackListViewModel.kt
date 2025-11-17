package com.hraj9258.kmpmusicplayer.music.presentation.trackList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hraj9258.kmpmusicplayer.music.data.repository.TrackRepository
import com.hraj9258.kmpmusicplayer.music.domain.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrackListViewModel(
    private val repository: TrackRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TrackListState())
    val state: StateFlow<TrackListState> = _state.asStateFlow()

    private var originalTracks: List<Track> = emptyList()

    init {
        onIntent(TrackListAction.FetchTracks)
    }

    fun onIntent(intent: TrackListAction) {
        when (intent) {
            is TrackListAction.FetchTracks -> fetchTracks()
            is TrackListAction.SortTracks -> sortTracks(intent.sortMode)
            is TrackListAction.PlayTrack -> playTrack(intent.track)
            is TrackListAction.TogglePlayback -> togglePlayback()
            is TrackListAction.PlaybackCompleted -> playNextTrack()
            is TrackListAction.NextTrack -> playNextTrack()
            is TrackListAction.PreviousTrack -> playPreviousTrack()
            is TrackListAction.ForceFetchTracks -> forceFetchTracks()
        }
    }

    private fun forceFetchTracks() {
        // Don't refetch if we are already loading
        if (_state.value.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getTracks(true)
                .onSuccess {tracks ->
                    originalTracks = tracks
                    val sortedTracks = applySort(tracks, _state.value.currentSortMode)
                    _state.update {
                        it.copy(isLoading = false, tracks = sortedTracks, error = null)
                    }
                }
                .onFailure {error->
                    _state.update {
                        it.copy(isLoading = false, error = "Failed to fetch tracks: ${error.message}")
                    }
                }
        }
    }

    private fun fetchTracks() {
        // Don't refetch if we are already loading or have data
        if (_state.value.isLoading || originalTracks.isNotEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getTracks()
                .onSuccess { tracks ->
                    originalTracks = tracks
                    val sortedTracks = applySort(tracks, _state.value.currentSortMode)
                    _state.update {
                        it.copy(isLoading = false, tracks = sortedTracks, error = null)
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isLoading = false, error = "Failed to fetch tracks: ${error.message}")
                    }
                }
        }
    }

    private fun sortTracks(sortMode: SortMode) {
        _state.update {
            it.copy(
                currentSortMode = sortMode,
                tracks = applySort(originalTracks, sortMode)
            )
        }
    }

    private fun applySort(tracks: List<Track>, sortMode: SortMode): List<Track> {
        return when (sortMode) {
            SortMode.BY_NAME -> tracks.sortedBy { it.title }
            SortMode.BY_DURATION -> tracks.sortedBy { it.durationInSeconds }
        }
    }

    private fun playTrack(track: Track) {
        _state.update {
            if (it.nowPlayingTrack?.id == track.id) {
                it
            } else {
                it.copy(
                    nowPlayingTrack = track,
                    isPlaying = true,
                    totalDuration = track.durationInSeconds * 1000L // Convert to ms
                )
            }
        }
    }

    private fun togglePlayback() {
        _state.update {
            if (it.nowPlayingTrack != null) {
                it.copy(isPlaying = !it.isPlaying)
            } else {
                it
            }
        }
    }

    private fun playNextTrack() {
        val currentState = _state.value
        val tracks = currentState.tracks
        val currentTrack = currentState.nowPlayingTrack

        if (tracks.isEmpty() || currentTrack == null) return

        val currentIndex = tracks.indexOf(currentTrack)
        if (currentIndex == -1) return

        // Calculate next index with wrap-around
        val nextIndex = (currentIndex + 1) % tracks.size
        playTrack(tracks[nextIndex])
    }

    private fun playPreviousTrack() {
        val currentState = _state.value
        val tracks = currentState.tracks
        val currentTrack = currentState.nowPlayingTrack

        if (tracks.isEmpty() || currentTrack == null) return

        val currentIndex = tracks.indexOf(currentTrack)
        if (currentIndex == -1) return

        // Calculate previous index with wrap-around
        val previousIndex = if (currentIndex - 1 < 0) tracks.lastIndex else currentIndex - 1
        playTrack(tracks[previousIndex])
    }
}