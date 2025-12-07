package com.example.milewebmusicplayer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.milewebmusicplayer.data.model.Track
import com.example.milewebmusicplayer.data.repository.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicUiState(
    val tracks: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val sortOption: SortOption = SortOption.NAME_ASC,
    val isOfflineMode: Boolean = false,
    val currentTrackIndex: Int = -1
)

enum class SortOption {
    NAME_ASC,       // A-Z
    NAME_DESC,      // Z-A
    DURATION_ASC,   // Shortest to Longest
    DURATION_DESC   // Longest to Shortest
}

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MusicRepository(application)
    
    private val _uiState = MutableStateFlow(MusicUiState())
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()
    
    init {
        loadTracks()
    }
    
    fun loadTracks(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            repository.getTracks(forceRefresh).collect { result ->
                result.fold(
                    onSuccess = { tracks ->
                        if (tracks.isNotEmpty()) {
                            _uiState.update { 
                                it.copy(
                                    tracks = sortTracks(tracks, it.sortOption),
                                    isLoading = false,
                                    error = null,
                                    isOfflineMode = false
                                )
                            }
                        }
                    },
                    onFailure = { exception ->
                        // Try to load cached data
                        viewModelScope.launch {
                            repository.getCachedTracks().collect { cachedTracks ->
                                if (cachedTracks.isNotEmpty()) {
                                    _uiState.update { 
                                        it.copy(
                                            tracks = sortTracks(cachedTracks, it.sortOption),
                                            isLoading = false,
                                            error = "Offline mode: Showing cached tracks",
                                            isOfflineMode = true
                                        )
                                    }
                                } else {
                                    _uiState.update { 
                                        it.copy(
                                            isLoading = false,
                                            error = exception.message ?: "Failed to load tracks"
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }
    }
    
    fun setSortOption(option: SortOption) {
        _uiState.update { 
            it.copy(
                sortOption = option,
                tracks = sortTracks(it.tracks, option)
            )
        }
    }
    
    private fun sortTracks(tracks: List<Track>, option: SortOption): List<Track> {
        return when (option) {
            SortOption.NAME_ASC -> tracks.sortedBy { it.name.lowercase() }
            SortOption.NAME_DESC -> tracks.sortedByDescending { it.name.lowercase() }
            SortOption.DURATION_ASC -> tracks.sortedBy { it.duration }
            SortOption.DURATION_DESC -> tracks.sortedByDescending { it.duration }
        }
    }
    
    fun selectTrack(track: Track) {
        val index = _uiState.value.tracks.indexOf(track)
        _uiState.update { 
            it.copy(
                currentTrack = track,
                currentTrackIndex = index
            )
        }
    }
    
    fun playNextTrack() {
        val currentState = _uiState.value
        if (currentState.currentTrackIndex < currentState.tracks.size - 1) {
            val nextTrack = currentState.tracks[currentState.currentTrackIndex + 1]
            selectTrack(nextTrack)
        }
    }
    
    fun playPreviousTrack() {
        val currentState = _uiState.value
        if (currentState.currentTrackIndex > 0) {
            val previousTrack = currentState.tracks[currentState.currentTrackIndex - 1]
            selectTrack(previousTrack)
        }
    }
    
    fun hasNextTrack(): Boolean {
        val currentState = _uiState.value
        return currentState.currentTrackIndex < currentState.tracks.size - 1
    }
    
    fun hasPreviousTrack(): Boolean {
        return _uiState.value.currentTrackIndex > 0
    }
    
    fun setPlaying(isPlaying: Boolean) {
        _uiState.update { it.copy(isPlaying = isPlaying) }
    }
    
    fun updatePosition(position: Long) {
        _uiState.update { it.copy(currentPosition = position) }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    fun retryLoadTracks() {
        loadTracks(forceRefresh = true)
    }
}
