package com.example.milewebmusicplayer.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.milewebmusicplayer.data.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val artistName: String,
    val duration: Int,
    val audioUrl: String,
    val imageUrl: String?,
    val albumName: String?,
    val cachedAt: Long = System.currentTimeMillis()
)

fun TrackEntity.toTrack(): Track {
    return Track(
        id = id,
        name = name,
        artistName = artistName,
        duration = duration,
        audioUrl = audioUrl,
        imageUrl = imageUrl,
        albumName = albumName
    )
}

fun Track.toEntity(): TrackEntity {
    return TrackEntity(
        id = id,
        name = name,
        artistName = artistName,
        duration = duration,
        audioUrl = audioUrl,
        imageUrl = imageUrl,
        albumName = albumName
    )
}
