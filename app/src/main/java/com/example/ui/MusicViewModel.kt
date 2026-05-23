package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Song
import com.example.data.SongRepository
import com.example.data.FavoritesList
import com.example.playback.AudioPlaybackManager
import com.example.playback.MusicNotificationHelper
import com.example.playback.NotificationActionReceiver
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MusicViewModel(
    application: Application,
    private val repository: SongRepository,
    private val playbackManager: AudioPlaybackManager
) : AndroidViewModel(application) {

    private val notificationHelper = MusicNotificationHelper(application)


    // Tab state: "Overview", "Songs", "Albums", "Artists"
    private val _activeTab = MutableStateFlow("Overview")
    val activeTab: StateFlow<String> = _activeTab

    // Search query state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Bottom Navigation tab: "home", "favorites", "downloads", "settings"
    private val _activeBottomNav = MutableStateFlow("home")
    val activeBottomNav: StateFlow<String> = _activeBottomNav

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled

    private val _repeatMode = MutableStateFlow(0) // 0: OFF, 1: ALL, 2: ONE
    val repeatMode: StateFlow<Int> = _repeatMode

    // Screen state: "Discover" or "NowPlaying"
    private val _currentScreen = MutableStateFlow("Discover")
    val currentScreen: StateFlow<String> = _currentScreen

    // Playback state exposes from manager
    val isPlaying: StateFlow<Boolean> = playbackManager.isPlaying
    val currentPlaybackPositionMs: StateFlow<Int> = playbackManager.currentPositionMs

    // All songs & popular songs from database
    val allSongs: StateFlow<List<Song>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val popularSongs: StateFlow<List<Song>> = repository.popularSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesLists: StateFlow<List<FavoritesList>> = repository.allFavoritesLists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently playing song
    private val _selectedSong = MutableStateFlow<Song?>(null)
    val selectedSong: StateFlow<Song?> = _selectedSong

    init {
        playbackManager.onPlaybackCompleted = {
            viewModelScope.launch {
                handleSongCompletion()
            }
        }

        // Redirect media actions to viewmodel controller
        NotificationActionReceiver.onActionReceived = { action ->
            when (action) {
                MusicNotificationHelper.ACTION_PLAY_PAUSE -> togglePlayPause()
                MusicNotificationHelper.ACTION_PREV -> playPrev()
                MusicNotificationHelper.ACTION_NEXT -> playNext()
            }
        }

        viewModelScope.launch {
            // Initiate demo songs if missing
            repository.checkAndPrepopulate()
        }

        // Dynamically show and update notifications based on active states
        viewModelScope.launch {
            combine(selectedSong, isPlaying) { song, playing ->
                Pair(song, playing)
            }.collect { (song, playing) ->
                if (song != null) {
                    notificationHelper.showNotification(song, playing)
                } else {
                    notificationHelper.dismissNotification()
                }
            }
        }
    }

    fun setActiveTab(tab: String) {
        _activeTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveBottomNav(nav: String) {
        _activeBottomNav.value = nav
        if (nav == "home" || nav == "favorites" || nav == "downloads") {
            _currentScreen.value = "Discover"
        }
    }

    fun setScreen(screen: String) {
        _currentScreen.value = screen
    }

    fun selectSong(song: Song, autoPlay: Boolean = true) {
        _selectedSong.value = song
        if (autoPlay) {
            playbackManager.prepareAndPlay(song.uriString, song.durationMs)
            // Increment playCount locally
            viewModelScope.launch {
                repository.updateSong(song.copy(playCount = song.playCount + 1))
            }
        }
    }

    fun togglePlayPause() {
        val song = _selectedSong.value ?: return
        if (isPlaying.value) {
            playbackManager.pause()
        } else {
            playbackManager.play(song.uriString, song.durationMs)
        }
    }

    fun seekTo(positionMs: Int) {
        playbackManager.seekTo(positionMs)
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            val updated = song.copy(isFavorite = !song.isFavorite)
            repository.updateSong(updated)
            // Sync selected song state if active
            if (_selectedSong.value?.id == song.id) {
                _selectedSong.value = updated
            }
        }
    }

    fun toggleDownload(song: Song) {
        viewModelScope.launch {
            val updated = song.copy(isDownloaded = !song.isDownloaded)
            repository.updateSong(updated)
            // Sync selected song state if active
            if (_selectedSong.value?.id == song.id) {
                _selectedSong.value = updated
            }
        }
    }

    fun toggleShuffle() {
        _isShuffleEnabled.value = !_isShuffleEnabled.value
    }

    fun toggleRepeat() {
        _repeatMode.value = (_repeatMode.value + 1) % 3
    }

    private fun handleSongCompletion() {
        val currentRepeat = _repeatMode.value
        val currentSongVal = _selectedSong.value ?: return

        when (currentRepeat) {
            2 -> { // REPEAT ONE
                selectSong(currentSongVal, autoPlay = true)
            }
            else -> { // REPEAT ALL or OFF
                val songsList = allSongs.value
                if (songsList.isEmpty()) return
                
                val nextSong = getNextSongToPlay(songsList, currentSongVal)
                if (nextSong != null) {
                    selectSong(nextSong, autoPlay = true)
                } else {
                    playbackManager.pause()
                }
            }
        }
    }

    private fun getNextSongToPlay(songsList: List<Song>, currentSong: Song): Song? {
        if (songsList.isEmpty()) return null
        
        if (_isShuffleEnabled.value) {
            if (songsList.size <= 1) return songsList.first()
            val filtered = songsList.filter { it.id != currentSong.id }
            return filtered.random()
        } else {
            val currentIndex = songsList.indexOfFirst { it.id == currentSong.id }
            if (currentIndex != -1) {
                val nextIndex = currentIndex + 1
                if (nextIndex < songsList.size) {
                    return songsList[nextIndex]
                } else {
                    return if (_repeatMode.value == 1) songsList.first() else null
                }
            }
            return songsList.first()
        }
    }

    fun playNext() {
        val songsList = allSongs.value
        if (songsList.isEmpty()) return
        val current = _selectedSong.value ?: return
        val nextSong = getNextSongToPlay(songsList, current) ?: songsList.first()
        selectSong(nextSong, autoPlay = true)
    }

    fun playPrev() {
        val songsList = allSongs.value
        if (songsList.isEmpty()) return
        val current = _selectedSong.value ?: return
        
        if (_isShuffleEnabled.value) {
            if (songsList.size <= 1) {
                selectSong(songsList.first(), autoPlay = true)
                return
            }
            val filtered = songsList.filter { it.id != current.id }
            selectSong(filtered.random(), autoPlay = true)
        } else {
            val currentIndex = songsList.indexOfFirst { it.id == current.id }
            if (currentIndex != -1) {
                val prevIndex = if (currentIndex - 1 < 0) songsList.size - 1 else currentIndex - 1
                selectSong(songsList[prevIndex], autoPlay = true)
            }
        }
    }

    fun playRandom() {
        val songsList = allSongs.value
        if (songsList.isNotEmpty()) {
            _isShuffleEnabled.value = true
            selectSong(songsList.random(), autoPlay = true)
        }
    }

    fun createFavoritesList(name: String, initialSong: Song? = null) {
        viewModelScope.launch {
            val songIds = if (initialSong != null) "${initialSong.id}" else ""
            repository.insertFavoritesList(FavoritesList(name = name, songIdsString = songIds))
        }
    }

    fun addSongToFavoritesList(list: FavoritesList, song: Song) {
        viewModelScope.launch {
            val currentIds = if (list.songIdsString.isEmpty()) {
                emptyList()
            } else {
                list.songIdsString.split(",")
            }
            if (!currentIds.contains("${song.id}")) {
                val newIds = currentIds + "${song.id}"
                repository.updateFavoritesList(list.copy(songIdsString = newIds.joinToString(",")))
            }
        }
    }

    fun removeSongFromFavoritesList(list: FavoritesList, songId: Int) {
        viewModelScope.launch {
            if (list.songIdsString.isEmpty()) return@launch
            val currentIds = list.songIdsString.split(",")
            val newIds = currentIds.filter { it != "$songId" }
            repository.updateFavoritesList(list.copy(songIdsString = newIds.joinToString(",")))
        }
    }

    fun deleteFavoritesList(listId: Int) {
        viewModelScope.launch {
            repository.deleteFavoritesList(listId)
        }
    }

    fun scanLocalMp3s() {
        viewModelScope.launch {
            repository.scanLocalMp3Files()
        }
    }

    override fun onCleared() {
        super.onCleared()
        NotificationActionReceiver.onActionReceived = null
        notificationHelper.dismissNotification()
        playbackManager.release()
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = AppDatabase.getDatabase(application)
                    val repository = SongRepository(application, db.songDao())
                    val playbackManager = AudioPlaybackManager(application)
                    return MusicViewModel(application, repository, playbackManager) as T
                }
            }
        }
    }
}
