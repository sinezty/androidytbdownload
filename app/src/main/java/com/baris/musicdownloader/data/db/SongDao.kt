package com.baris.musicdownloader.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.baris.musicdownloader.data.model.Song
import com.baris.musicdownloader.data.model.SongStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Query("SELECT * FROM songs ORDER BY lastTouchedAt DESC")
    fun getAllSongs(): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE videoId = :videoId LIMIT 1")
    suspend fun getSongById(videoId: String): Song?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(song: Song): Long

    @Update
    suspend fun update(song: Song)

    @Delete
    suspend fun delete(song: Song)

    @Query("UPDATE songs SET lastTouchedAt = :timestamp WHERE videoId = :videoId")
    suspend fun updateLastTouchedAt(videoId: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE songs SET status = 'QUEUED', retryCount = 0, lastError = null, lastTouchedAt = :timestamp WHERE videoId = :videoId")
    suspend fun resetToQueued(videoId: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE songs SET status = 'QUEUED' WHERE status IN ('DOWNLOADING', 'PROCESSING')")
    suspend fun resetInterruptedDownloads()

    @Query("""
        SELECT * FROM songs 
        WHERE (status = 'QUEUED' OR (status = 'WAITING_WIFI' AND (forceMetered = 1 OR :isUnmetered = 1)))
        ORDER BY lastTouchedAt DESC 
        LIMIT 1
    """)
    suspend fun getNextDownloadableSong(isUnmetered: Boolean): Song?

    @Query("SELECT COUNT(*) FROM songs WHERE status IN ('QUEUED', 'WAITING_WIFI', 'DOWNLOADING', 'PROCESSING')")
    suspend fun getActiveQueueCount(): Int

    @Query("UPDATE songs SET status = :status, progress = :progress WHERE videoId = :videoId")
    suspend fun updateProgress(videoId: String, status: SongStatus, progress: Int)

    @Query("UPDATE songs SET forceMetered = 1, status = 'QUEUED' WHERE videoId = :videoId")
    suspend fun forceMeteredDownload(videoId: String)

    @Query("SELECT COUNT(*) FROM songs")
    suspend fun getCount(): Int
}
