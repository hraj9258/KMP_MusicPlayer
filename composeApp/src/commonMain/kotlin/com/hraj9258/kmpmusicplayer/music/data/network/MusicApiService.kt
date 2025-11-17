package com.hraj9258.kmpmusicplayer.music.data.network

import com.hraj9258.kmpmusicplayer.music.data.dto.JamendoResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

private const val BASE_URL = "https://api.jamendo.com/v3.0"

class MusicApiService(
    private val httpClient: HttpClient,
    private val clientId: String
){
    suspend fun getTracks() : Result<JamendoResponse> {
        val response = httpClient.get(
            urlString = "$BASE_URL/tracks"
        ){
            parameter("client_id", clientId)
            parameter("limit", "200")
        }

        return when (response.status.value) {
            0 -> Result.success(response.body())
            in 200..299 -> Result.success(response.body())
            else -> Result.failure(response.body())
        }
    }

}