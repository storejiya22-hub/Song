package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.KashiAiHelper
import com.example.audio.MusicPlayer
import com.example.data.SongDatabase
import com.example.data.SongEntity
import com.example.data.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SongRepository
    val musicPlayer = MusicPlayer()
    private val aiHelper = KashiAiHelper()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val songs: StateFlow<List<SongEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                SongDatabase.getDatabase(application).songDao().getAllSongs()
            } else {
                SongDatabase.getDatabase(application).songDao().searchSongs(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentSong = MutableStateFlow<SongEntity?>(null)
    val currentSong: StateFlow<SongEntity?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Create, 1: Library, 2: Player
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    init {
        val songDao = SongDatabase.getDatabase(application).songDao()
        repository = SongRepository(songDao)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun createSong(title: String, styles: String, lyrics: String, onComplete: (SongEntity) -> Unit) {
        viewModelScope.launch {
            val song = SongEntity(
                title = if (title.isBlank()) "Untitled Song" else title.trim(),
                styles = if (styles.isBlank()) "Synth" else styles.trim(),
                lyrics = lyrics.trim(),
                seed = (Math.random() * 1e9).toLong()
            )
            val id = repository.insert(song)
            val insertedSong = song.copy(id = id)
            playSong(insertedSong)
            onComplete(insertedSong)
        }
    }

    fun generateOriginalAiSong(topic: String, mood: String, onComplete: (SongEntity) -> Unit) {
        viewModelScope.launch {
            _aiLoading.value = true
            val res = aiHelper.generateOriginalSong(topic, mood)
            _aiLoading.value = false
            createSong(res.title, res.styles, res.lyrics, onComplete)
        }
    }

    fun deleteSong(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            if (_currentSong.value?.id == id) {
                stopPlayback()
            }
        }
    }

    fun playSong(song: SongEntity) {
        _currentSong.value = song
        _isPlaying.value = true
        musicPlayer.playSong(song.styles, song.seed)
    }

    fun togglePlay() {
        val song = _currentSong.value ?: return
        if (_isPlaying.value) {
            stopPlayback()
        } else {
            playSong(song)
        }
    }

    fun stopPlayback() {
        _isPlaying.value = false
        musicPlayer.stop()
    }

    fun generateAiLyrics(topic: String, mood: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            _aiLoading.value = true
            val lyrics = aiHelper.generateLyrics(topic, mood)
            _aiLoading.value = false
            onResult(lyrics)
        }
    }

    fun getWavData(song: SongEntity): ByteArray {
        return musicPlayer.generateWavBytes(song.title, song.styles, song.seed)
    }

    override fun onCleared() {
        super.onCleared()
        musicPlayer.stop()
    }
}
