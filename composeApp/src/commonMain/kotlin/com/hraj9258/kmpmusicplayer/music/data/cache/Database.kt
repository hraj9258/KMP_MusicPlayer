package com.hraj9258.kmpmusicplayer.music.data.cache

import com.hraj9258.AppDatabase
import com.hraj9258.kmpmusicplayer.music.domain.Track

class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = AppDatabase.Companion(databaseDriverFactory.createDriver())
    private val dbQuery = database.appDatabaseQueries

    internal fun getAllTracks(): List<Track> {
        return dbQuery.selectAllTracks(::mapTrack).executeAsList()
    }

    internal fun insertTracks(tracks: List<Track>) {
        dbQuery.transaction {
            tracks.forEach { track ->
                dbQuery.insertTrack(
                    id = track.id,
                    title = track.title,
                    artist = track.artist,
                    durationInSeconds = track.durationInSeconds.toLong(),
                    thumbnailUrl = track.thumbnailUrl,
                    audioUrl = track.audioUrl
                )
            }
        }
    }

    internal fun clearDatabase() {
        dbQuery.deleteAllTracks()
    }

    private fun mapTrack(
        id: String,
        title: String,
        artist: String,
        durationInSeconds: Long,
        thumbnailUrl: String,
        audioUrl: String
    ): Track {
        return Track(
            id = id,
            title = title,
            artist = artist,
            durationInSeconds = durationInSeconds.toInt(),
            thumbnailUrl = thumbnailUrl,
            audioUrl = audioUrl
        )
    }
}