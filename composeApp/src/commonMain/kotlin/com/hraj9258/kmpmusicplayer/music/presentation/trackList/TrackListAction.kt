package com.hraj9258.kmpmusicplayer.music.presentation.trackList

import com.hraj9258.kmpmusicplayer.music.domain.Track

sealed class TrackListAction {
    object FetchTracks : TrackListAction()
    object ForceFetchTracks : TrackListAction()
    data class SortTracks(val sortMode: SortMode) : TrackListAction()
    data class PlayTrack(val track: Track) : TrackListAction()
    object TogglePlayback : TrackListAction()
    object PlaybackCompleted : TrackListAction()
    object NextTrack : TrackListAction()
    object PreviousTrack : TrackListAction()
}