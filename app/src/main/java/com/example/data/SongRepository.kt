package com.example.data

import android.content.ContentResolver
import android.content.Context
import android.provider.MediaStore
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SongRepository(
    private val context: Context,
    private val songDao: SongDao
) {
    val allSongs: Flow<List<Song>> = songDao.getAllSongs()
    val popularSongs: Flow<List<Song>> = songDao.getPopularSongs()
    val allFavoritesLists: Flow<List<FavoritesList>> = songDao.getAllFavoritesLists()

    suspend fun insertFavoritesList(list: FavoritesList) {
        songDao.insertFavoritesList(list)
    }

    suspend fun updateFavoritesList(list: FavoritesList) {
        songDao.updateFavoritesList(list)
    }

    suspend fun deleteFavoritesList(id: Int) {
        songDao.deleteFavoritesList(id)
    }

    suspend fun checkAndPrepopulate() {
        val count = songDao.getCount()
        if (count == 0) {
            val demoSongs = listOf(
                Song(
                    title = "Ekon Tui Kita Korte",
                    artist = "Andu Bandu",
                    album = "Abstract Dreams",
                    durationMs = 200000, // 3:20
                    uriString = "demo_ekon",
                    isFavorite = false,
                    isDownloaded = true,
                    playCount = 11768,
                    coverResName = "img_cover_ekon_1779571199004"
                ),
                Song(
                    title = "Matio Na Beshi",
                    artist = "Bulan",
                    album = "Vibrant Waves",
                    durationMs = 243000, // 4:03
                    uriString = "demo_matio",
                    isFavorite = true,
                    isDownloaded = true,
                    playCount = 15340,
                    coverResName = "img_cover_matio_1779571219497"
                ),
                Song(
                    title = "Kunbay Aisot",
                    artist = "Rhythm Fine",
                    album = "Skyline Teal",
                    durationMs = 243000, // 4:03
                    uriString = "demo_kunbay",
                    isFavorite = false,
                    isDownloaded = true,
                    playCount = 9845,
                    coverResName = "img_cover_kunbay_1779571236587"
                ),
                Song(
                    title = "Ami Gesi Bakka Age",
                    artist = "Shakil",
                    album = "Abstract Blue",
                    durationMs = 170000, // 2:50
                    uriString = "demo_ami_gesi",
                    isFavorite = false,
                    isDownloaded = false,
                    playCount = 12098,
                    coverResName = "img_cover_ekon_1779571199004"
                ),
                Song(
                    title = "Tor Zeta Iccha Kor",
                    artist = "Zaman",
                    album = "Inner Beats",
                    durationMs = 195000, // 3:15
                    uriString = "demo_tor_zeta",
                    isFavorite = true,
                    isDownloaded = false,
                    playCount = 8432,
                    coverResName = "img_cover_matio_1779571219497"
                )
            )
            songDao.insertSongs(demoSongs)
        }
    }

    suspend fun updateSong(song: Song) {
        songDao.updateSong(song)
    }

    /**
     * Scans local MediaStore for actual .mp3 files on the device to make it a fully functional physical MP3 player!
     */
    suspend fun scanLocalMp3Files() {
        try {
            val contentResolver: ContentResolver = context.contentResolver
            val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION
            )
            
            val cursor = contentResolver.query(uri, projection, selection, null, null)
            val scannedSongs = mutableListOf<Song>()
            
            if (cursor != null) {
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                
                // Get currently stored songs to avoid duplicates based on URI
                val currentSongs = allSongs.first()
                
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol) ?: "Unknown MP3"
                    val artist = cursor.getString(artistCol) ?: "Unknown Artist"
                    val album = cursor.getString(albumCol) ?: "Unknown Album"
                    val duration = cursor.getInt(durationCol)
                    val songUri = "${MediaStore.Audio.Media.EXTERNAL_CONTENT_URI}/$id"
                    
                    if (currentSongs.none { it.uriString == songUri }) {
                        // Pick a matching cover based on track properties
                        val cover = when ((id % 3).toInt()) {
                            0 -> "img_cover_ekon_1779571199004"
                            1 -> "img_cover_matio_1779571219497"
                            else -> "img_cover_kunbay_1779571236587"
                        }
                        scannedSongs.add(
                            Song(
                                title = title,
                                artist = artist,
                                album = album,
                                durationMs = if (duration > 0) duration else 180000,
                                uriString = songUri,
                                isFavorite = false,
                                isDownloaded = true,
                                playCount = 0,
                                coverResName = cover
                            )
                        )
                    }
                }
                cursor.close()
            }
            
            if (scannedSongs.isNotEmpty()) {
                songDao.insertSongs(scannedSongs)
                Log.d("SongRepository", "Successfully scanned and inserted ${scannedSongs.size} local MP3s.")
            }
        } catch (e: Exception) {
            Log.e("SongRepository", "Error scanning local files", e)
        }
    }
}
