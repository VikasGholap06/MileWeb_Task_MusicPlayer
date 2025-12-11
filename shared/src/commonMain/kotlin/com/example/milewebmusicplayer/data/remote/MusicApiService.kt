package com.example.milewebmusicplayer.data.remote

import com.example.milewebmusicplayer.data.model.JamendoResponse
import io.ktor.client.call.*
import io.ktor.client.request.*

class MusicApiService {
    private val client = createHttpClient()
    
    // Jamendo API - Free music with no API key required for basic usage
    private val BASE_URL = "https://api.jamendo.com/v3.0"
    private val CLIENT_ID = "7885ff9a" // This is a demo client ID, replace with your own if needed
    
    suspend fun getTracks(limit: Int = 50): Result<JamendoResponse> {
        return try {
            val response = client.get("$BASE_URL/tracks/") {
                parameter("client_id", CLIENT_ID)
                parameter("format", "json")
                parameter("limit", limit)
                parameter("audioformat", "mp32")
                parameter("include", "musicinfo")
            }
            Result.success(response.body())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchTracks(query: String, limit: Int = 50): Result<JamendoResponse> {
        return try {
            val response = client.get("$BASE_URL/tracks/") {
                parameter("client_id", CLIENT_ID)
                parameter("format", "json")
                parameter("limit", limit)
                parameter("search", query)
                parameter("audioformat", "mp32")
                parameter("include", "musicinfo")
            }
            Result.success(response.body())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
