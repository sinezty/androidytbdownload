package com.baris.musicdownloader.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey
    val videoId: String,
    val titleOriginal: String = "",
    val artistOriginal: String = "",
    val titleAscii: String = "",
    val artistAscii: String = "",
    val fileName: String = "",
    val filePath: String = "",
    val coverPath: String? = null,
    val durationSec: Long = 0L,
    val status: SongStatus = SongStatus.QUEUED,
    val progress: Int = 0,
    val retryCount: Int = 0,
    val forceMetered: Boolean = false,
    val lastError: String? = null,
    val addedAt: Long = System.currentTimeMillis(),
    val lastTouchedAt: Long = System.currentTimeMillis()
)
