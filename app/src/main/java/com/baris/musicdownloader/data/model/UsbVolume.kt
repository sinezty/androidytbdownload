package com.baris.musicdownloader.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usb_volumes")
data class UsbVolume(
    @PrimaryKey
    val volumeUuid: String,
    val label: String = "",
    val treeUri: String = "",
    val fsType: String = "unknown",
    val lastSeenAt: Long = System.currentTimeMillis(),
    val lastSyncAt: Long = 0L
)
