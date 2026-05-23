package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs")
    fun getAllSongs(): Flow<List<Song>>

    @Query("SELECT * FROM songs ORDER BY playCount DESC")
    fun getPopularSongs(): Flow<List<Song>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<Song>)

    @Update
    suspend fun updateSong(song: Song)

    @Query("SELECT COUNT(*) FROM songs")
    suspend fun getCount(): Int

    @Query("SELECT * FROM favorites_lists ORDER BY id DESC")
    fun getAllFavoritesLists(): Flow<List<FavoritesList>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoritesList(list: FavoritesList)

    @Update
    suspend fun updateFavoritesList(list: FavoritesList)

    @Query("DELETE FROM favorites_lists WHERE id = :id")
    suspend fun deleteFavoritesList(id: Int)
}
