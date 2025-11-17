package com.hraj9258.kmpmusicplayer.music.domain

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val durationInSeconds: Int,
    val thumbnailUrl: String,
    val audioUrl: String
)