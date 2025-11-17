package com.hraj9258.kmpmusicplayer.music.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JamendoTrack(
    val id: String,
    val name: String,
    @SerialName("artist_name") val artistName: String,
    val duration: Int,
    @SerialName("album_image")
    val imageUrl: String,
    @SerialName("audio")
    val audioUrl: String
)