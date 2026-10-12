package com.baris.musicdownloader.data.model

import androidx.room.Entity

@Entity(
    tableName = "transfers",
    primaryKeys = ["videoId", "volumeUuid"]
)
data class Transfer(
    val videoId: String,
    val volumeUuid: String,
    val copiedAt: Long = System.currentTimeMillis()
)
