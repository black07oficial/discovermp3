package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites_lists")
data class FavoritesList(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val songIdsString: String = "" // Comma-separated song IDs, e.g. "1,2,5"
)
