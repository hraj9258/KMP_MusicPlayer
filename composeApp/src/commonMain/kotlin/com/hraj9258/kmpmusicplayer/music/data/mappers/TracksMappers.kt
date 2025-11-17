package com.hraj9258.kmpmusicplayer.music.data.mappers

import com.hraj9258.kmpmusicplayer.music.data.dto.JamendoTrack
import com.hraj9258.kmpmusicplayer.music.domain.Track

fun JamendoTrack.toTrack(): Track {
    return Track(
        id = this.id,
        title = this.name,
        artist = this.artistName,
        durationInSeconds = this.duration,
        thumbnailUrl = this.imageUrl,
        audioUrl = this.audioUrl
    )
}