package com.example.cmusicvibes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cmusicvibes.model.Song
import com.example.cmusicvibes.playback.PlayerConnection
import com.example.cmusicvibes.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayerState(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val error: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerConnection: PlayerConnection,
    private val repository: MusicRepository
) : ViewModel() {

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var currentPlaylist: List<Song> = emptyList()
    private var currentIndex: Int = -1

    init {
        viewModelScope.launch {
            launch {
                playerConnection.isPlaying.collect { isPlaying ->
                    _playerState.update { it.copy(isPlaying = isPlaying) }
                }
            }
            launch {
                playerConnection.currentPosition.collect { pos ->
                    _playerState.update { it.copy(currentPosition = pos) }
                }
            }
            launch {
                playerConnection.duration.collect { dur ->
                    _playerState.update { it.copy(duration = dur) }
                }
            }
        }
    }

    fun playSong(song: Song) {
        viewModelScope.launch {
            _playerState.update { it.copy(currentSong = song, isLoading = true, error = null) }
            
            // Fetch stream URL
            repository.getAudioStream(song.videoId)
                .onSuccess { url ->
                    val songWithStream = song.copy(streamUrl = url)
                    _playerState.update { it.copy(currentSong = songWithStream) }
                    playerConnection.playSong(songWithStream)
                    
                    // Fetch lyrics in background
                    fetchLyrics(songWithStream)
                }
                .onFailure { e ->
                    _playerState.update { it.copy(isLoading = false, error = "Failed to load audio stream") }
                }
        }
    }

    private fun fetchLyrics(song: Song) {
        viewModelScope.launch {
            repository.getLyrics(song.videoId)
                .onSuccess { lyrics ->
                    val updatedSong = _playerState.value.currentSong?.copy(lyrics = lyrics)
                    _playerState.update { it.copy(currentSong = updatedSong, isLoading = false) }
                }
                .onFailure {
                    _playerState.update { it.copy(isLoading = false) } // Silent fail for lyrics
                }
        }
    }

    fun setPlaylist(songs: List<Song>, startIndex: Int = 0) {
        currentPlaylist = songs
        currentIndex = startIndex
        if (songs.isNotEmpty() && startIndex in songs.indices) {
            playSong(songs[startIndex])
        }
    }

    fun togglePlayPause() {
        if (_playerState.value.isPlaying) {
            playerConnection.pause()
        } else {
            playerConnection.play()
        }
    }

    fun next() {
        if (currentPlaylist.isNotEmpty()) {
            currentIndex = (currentIndex + 1) % currentPlaylist.size
            playSong(currentPlaylist[currentIndex])
        } else {
            playerConnection.next()
        }
    }

    fun previous() {
        if (currentPlaylist.isNotEmpty()) {
            currentIndex = if (currentIndex - 1 < 0) currentPlaylist.size - 1 else currentIndex - 1
            playSong(currentPlaylist[currentIndex])
        } else {
            playerConnection.previous()
        }
    }

    fun seekTo(position: Long) {
        playerConnection.seekTo(position)
    }
}
