package com.hraj9258.kmpmusicplayer.music.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class JamendoResponse(
    val results: List<JamendoTrack>
)