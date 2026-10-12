package com.baris.musicdownloader.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.baris.musicdownloader.data.model.Transfer
import com.baris.musicdownloader.data.model.UsbVolume
import kotlinx.coroutines.flow.Flow

@Dao
interface UsbDao {

    @Query("SELECT * FROM usb_volumes ORDER BY lastSeenAt DESC LIMIT 3")
    fun getAllUsbVolumes(): Flow<List<UsbVolume>>

    @Query("SELECT * FROM usb_volumes WHERE volumeUuid = :volumeUuid LIMIT 1")
    suspend fun getUsbVolume(volumeUuid: String): UsbVolume?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVolume(volume: UsbVolume)

    @Update
    suspend fun updateVolume(volume: UsbVolume)

    @Query("DELETE FROM usb_volumes WHERE volumeUuid = :volumeUuid")
    suspend fun deleteVolume(volumeUuid: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: Transfer)

    @Query("SELECT COUNT(*) > 0 FROM transfers WHERE videoId = :videoId AND volumeUuid = :volumeUuid")
    suspend fun isTransferred(videoId: String, volumeUuid: String): Boolean

    @Query("SELECT videoId FROM transfers WHERE volumeUuid = :volumeUuid")
    suspend fun getTransferredVideoIds(volumeUuid: String): List<String>

    @Query("SELECT videoId FROM transfers WHERE volumeUuid = :volumeUuid")
    fun getTransferredVideoIdsFlow(volumeUuid: String): Flow<List<String>>

    @Query("DELETE FROM transfers WHERE volumeUuid = :volumeUuid")
    suspend fun deleteTransfersForVolume(volumeUuid: String)
}
