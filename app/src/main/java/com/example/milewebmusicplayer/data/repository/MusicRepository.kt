package com.example.milewebmusicplayer.data.repository

import android.content.Context
import com.example.milewebmusicplayer.data.local.MusicDatabase
import com.example.milewebmusicplayer.data.local.toEntity
import com.example.milewebmusicplayer.data.local.toTrack
import com.example.milewebmusicplayer.data.model.Track
import com.example.milewebmusicplayer.data.remote.MusicApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MusicRepository(context: Context) {
    private val apiService = MusicApiService()
    private val database = MusicDatabase.getDatabase(context)
    private val trackDao = database.trackDao()
    
    fun getTracks(forceRefresh: Boolean = false): Flow<Result<List<Track>>> = flow {
        // First try to load from network
        try {
            val result = apiService.getTracks()
            if (result.isSuccess) {
                val tracks = result.getOrNull()?.results ?: emptyList()
                // Cache the tracks
                if (tracks.isNotEmpty()) {
                    trackDao.insertTracks(tracks.map { it.toEntity() })
                }
                emit(Result.success(tracks))
            } else {
                // Network failed, try cache
                val cachedTracks = trackDao.getAllTracks()
                cachedTracks.collect { entities ->
                    if (entities.isNotEmpty()) {
                        emit(Result.success(entities.map { it.toTrack() }))
                    } else {
                        emit(Result.failure(result.exceptionOrNull() ?: Exception("Unknown error")))
                    }
                }
            }
        } catch (e: Exception) {
            // Network error, try to load cached data
            try {
                val cachedTracks = trackDao.getAllTracks()
                var hasEmitted = false
                cachedTracks.collect { entities ->
                    if (entities.isNotEmpty() && !hasEmitted) {
                        hasEmitted = true
                        emit(Result.success(entities.map { it.toTrack() }))
                    }
                }
                if (!hasEmitted) {
                    emit(Result.failure(e))
                }
            } catch (cacheError: Exception) {
                emit(Result.failure(e))
            }
        }
    }
    
    fun getCachedTracks(): Flow<List<Track>> {
        return flow {
            trackDao.getAllTracks().collect { entities ->
                emit(entities.map { it.toTrack() })
            }
        }
    }
    
    fun searchTracks(query: String): Flow<Result<List<Track>>> = flow {
        try {
            val result = apiService.searchTracks(query)
            if (result.isSuccess) {
                emit(Result.success(result.getOrNull()?.results ?: emptyList()))
            } else {
                emit(Result.failure(result.exceptionOrNull() ?: Exception("Unknown error")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    suspend fun clearCache() {
        trackDao.deleteAllTracks()
    }
}
