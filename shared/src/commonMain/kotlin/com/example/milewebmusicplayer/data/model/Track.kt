package com.example.milewebmusicplayer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JamendoResponse(
    val results: List<Track>
)

@Serializable
data class Track(
    val id: String,
    val name: String,
    @SerialName("artist_name")
    val artistName: String,
    val duration: Int, // in seconds
    @SerialName("audio")
    val audioUrl: String,
    @SerialName("image")
    val imageUrl: String? = null,
    @SerialName("album_name")
    val albumName: String? = null
) {
    fun getDurationFormatted(): String {
        val minutes = duration / 60
        val seconds = duration % 60
        return "${minutes}:${seconds.toString().padStart(2, '0')}"
    }
}
