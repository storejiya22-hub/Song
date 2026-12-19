package com.example.data

import kotlinx.coroutines.flow.Flow

class SongRepository(private val songDao: SongDao) {
    val allSongs: Flow<List<SongEntity>> = songDao.getAllSongs()

    fun searchSongs(query: String): Flow<List<SongEntity>> = songDao.searchSongs(query)

    suspend fun insert(song: SongEntity): Long = songDao.insertSong(song)

    suspend fun delete(songId: Long) = songDao.deleteSong(songId)
}
