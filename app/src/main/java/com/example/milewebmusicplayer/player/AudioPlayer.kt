package com.example.milewebmusicplayer.player

import android.content.Context
import android.media.MediaPlayer
import android.os.PowerManager
import android.util.Log
import com.example.milewebmusicplayer.data.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AudioPlayer(private val context: Context? = null) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String? = null
    private var currentTrack: Track? = null
    private var positionUpdateJob: Job? = null
    
    var onPositionUpdate: ((Long) -> Unit)? = null
    var onCompletion: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null
    
    private var completionListener: (() -> Unit)? = null
    
    fun setOnCompletionListener(listener: () -> Unit) {
        completionListener = listener
    }
    
    fun playTrack(track: Track) {
        play(track.audioUrl)
        currentTrack = track
    }
    
    fun getCurrentTrack(): Track? = currentTrack
    
    fun stop() {
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            reset()
        }
        stopPositionUpdates()
        currentUrl = null
    }
    
    fun play(url: String, onReady: () -> Unit = {}) {
        try {
            if (currentUrl == url && mediaPlayer != null) {
                mediaPlayer?.start()
                startPositionUpdates()
                onReady()
            } else {
                release()
                currentUrl = url
                
                mediaPlayer = MediaPlayer().apply {
                    // Keep CPU awake during playback (for screen off/lock screen)
                    context?.let {
                        setWakeMode(it, PowerManager.PARTIAL_WAKE_LOCK)
                    }
                    setDataSource(url)
                    setOnPreparedListener {
                        start()
                        startPositionUpdates()
                        onReady()
                    }
                    setOnCompletionListener {
                        completionListener?.invoke()
                        onCompletion?.invoke()
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e("AudioPlayer", "Error: what=$what, extra=$extra")
                        onError?.invoke("Playback error occurred")
                        true
                    }
                    prepareAsync()
                }
            }
        } catch (e: Exception) {
            Log.e("AudioPlayer", "Error playing audio", e)
            onError?.invoke(e.message ?: "Failed to play audio")
        }
    }
    
    fun pause() {
        mediaPlayer?.pause()
        stopPositionUpdates()
    }
    
    fun resume() {
        mediaPlayer?.start()
        startPositionUpdates()
    }
    
    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
    }
    
    fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying == true
    }
    
    fun getCurrentPosition(): Long {
        return mediaPlayer?.currentPosition?.toLong() ?: 0L
    }
    
    fun getDuration(): Long {
        return mediaPlayer?.duration?.toLong() ?: 0L
    }
    
    private fun startPositionUpdates() {
        stopPositionUpdates()
        positionUpdateJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive && mediaPlayer?.isPlaying == true) {
                onPositionUpdate?.invoke(getCurrentPosition())
                delay(100) // Update every 100ms
            }
        }
    }
    
    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }
    
    fun release() {
        stopPositionUpdates()
        mediaPlayer?.apply {
            stop()
            release()
        }
        mediaPlayer = null
        currentUrl = null
    }
}
