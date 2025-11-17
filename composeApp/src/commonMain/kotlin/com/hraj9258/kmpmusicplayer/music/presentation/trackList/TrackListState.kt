package com.hraj9258.kmpmusicplayer.music.presentation.trackList

import com.hraj9258.kmpmusicplayer.music.domain.Track

data class TrackListState(
    val isLoading: Boolean = false,
    val tracks: List<Track> = emptyList(),
    val error: String? = null,
    val currentSortMode: SortMode = SortMode.BY_NAME,

    val nowPlayingTrack: Track? = null,
    val isPlaying: Boolean = false,
    val totalDuration: Long = 0
)

enum class SortMode {
    BY_NAME,
    BY_DURATION
}