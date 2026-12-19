package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val styles: String,
    val lyrics: String,
    val seed: Long,
    val createdAt: Long = System.currentTimeMillis()
)
