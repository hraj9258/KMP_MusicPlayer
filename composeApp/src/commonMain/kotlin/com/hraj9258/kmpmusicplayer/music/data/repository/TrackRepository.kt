package com.hraj9258.kmpmusicplayer.music.data.repository

import com.hraj9258.kmpmusicplayer.music.data.cache.Database
import com.hraj9258.kmpmusicplayer.music.data.mappers.toTrack
import com.hraj9258.kmpmusicplayer.music.data.network.MusicApiService
import com.hraj9258.kmpmusicplayer.music.domain.Track

class TrackRepository(
    private val apiService: MusicApiService,
    private val database: Database
) {
    suspend fun getTracks(forceReload: Boolean = false): Result<List<Track>> {
        val cachedTracks = database.getAllTracks()

        // If we have cached data and aren't forcing a reload, return it immediately.
        if (cachedTracks.isNotEmpty() && !forceReload) {
            return Result.success(cachedTracks)
        }

        return try {
            val tracks = apiService.getTracks()
                .map { responseDto ->
                    responseDto.results.map { trackDto ->
                        trackDto.toTrack()
                    }
                }
            database.clearDatabase()
            database.insertTracks(tracks = tracks.getOrThrow())
            tracks
        } catch (e: Exception) {
            if (cachedTracks.isNotEmpty()) {
                Result.success(cachedTracks)
            } else {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }
}