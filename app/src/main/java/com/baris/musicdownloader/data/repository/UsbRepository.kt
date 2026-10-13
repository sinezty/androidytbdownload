package com.baris.musicdownloader.data.repository

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.storage.StorageManager
import android.os.storage.StorageVolume
import androidx.documentfile.provider.DocumentFile
import com.baris.musicdownloader.data.db.UsbDao
import com.baris.musicdownloader.data.model.Song
import com.baris.musicdownloader.data.model.Transfer
import com.baris.musicdownloader.data.model.UsbVolume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

data class ConnectedUsbInfo(
    val uuid: String,
    val label: String,
    val volume: StorageVolume,
    val fsType: String
)

class UsbRepository(
    private val context: Context,
    private val usbDao: UsbDao
) {

    val savedVolumes: Flow<List<UsbVolume>> = usbDao.getAllUsbVolumes()

    fun getConnectedUsbVolume(): ConnectedUsbInfo? {
        val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as StorageManager
        val volumes = storageManager.storageVolumes

        for (vol in volumes) {
            if (vol.isRemovable && !vol.isPrimary) {
                val uuid = vol.uuid ?: continue
                val label = vol.getDescription(context)
                val fsType = detectFileSystem(uuid)
                return ConnectedUsbInfo(
                    uuid = uuid,
                    label = label,
                    volume = vol,
                    fsType = fsType
                )
            }
        }
        return null
    }

    private fun detectFileSystem(uuid: String): String {
        return try {
            val mounts = File("/proc/mounts").readLines()
            for (line in mounts) {
                if (line.contains(uuid, ignoreCase = true)) {
                    val parts = line.split("\\s+".toRegex())
                    if (parts.size >= 3) {
                        val fs = parts[2].lowercase()
                        return when {
                            fs.contains("vfat") || fs.contains("fat32") -> "FAT32"
                            fs.contains("exfat") -> "exFAT"
                            fs.contains("ntfs") -> "NTFS"
                            else -> fs
                        }
                    }
                }
            }
            "unknown"
        } catch (_: Exception) {
            "unknown"
        }
    }

    suspend fun getSavedVolume(uuid: String): UsbVolume? = usbDao.getUsbVolume(uuid)

    suspend fun saveVolume(volume: UsbVolume) = usbDao.insertVolume(volume)

    suspend fun isTransferred(videoId: String, volumeUuid: String): Boolean =
        usbDao.isTransferred(videoId, volumeUuid)

    fun getTransferredVideoIdsFlow(volumeUuid: String): Flow<List<String>> =
        usbDao.getTransferredVideoIdsFlow(volumeUuid)

    private val transferMutex = kotlinx.coroutines.sync.Mutex()

    suspend fun transferSongToUsb(
        song: Song,
        treeUri: Uri,
        volumeUuid: String,
        overwrite: Boolean = false,
        onProgress: (copied: Int, total: Int) -> Unit = { _, _ -> }
    ): Boolean = transferMutex.withLock {
        withContext(Dispatchers.IO) {
            com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "transferSongToUsb start: ${song.fileName}")
            val localFile = File(song.filePath)
            if (!localFile.exists() || localFile.length() == 0L) {
                com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Local file missing or empty: ${song.filePath}")
                return@withContext false
            }

            val rootTree = DocumentFile.fromTreeUri(context, treeUri)
            if (rootTree == null || !rootTree.canWrite()) {
                com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Cannot write to treeUri: $treeUri (rootTree=$rootTree)")
                return@withContext false
            }

            val targetName = song.fileName.ifBlank { localFile.name }

            val existingFile = rootTree.findFile(targetName)
            if (existingFile != null) {
                val isComplete = existingFile.length() > 0 && existingFile.length() >= (localFile.length() * 0.9)
                if (isComplete && !overwrite) {
                    com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "File already exists and is complete: $targetName (${existingFile.length()} bytes)")
                    usbDao.insertTransfer(Transfer(song.videoId, volumeUuid))
                    return@withContext true
                } else {
                    com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Deleting existing/incomplete file: $targetName")
                    runCatching { existingFile.delete() }
                }
            }

            com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Creating file on USB root: $targetName")
            val targetFile = rootTree.createFile("audio/mpeg", targetName)
            if (targetFile == null) {
                com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Failed to create targetFile: $targetName")
                return@withContext false
            }

            var success = false
            try {
                com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Writing ${localFile.length()} bytes to USB...")
                val startTime = System.currentTimeMillis()
                context.contentResolver.openOutputStream(targetFile.uri)?.use { output ->
                    FileInputStream(localFile).use { input ->
                        val buffer = ByteArray(64 * 1024)
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                        }
                        output.flush()
                    }
                }
                val duration = System.currentTimeMillis() - startTime
                com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Successfully wrote $targetName in ${duration}ms")
                success = true
                usbDao.insertTransfer(Transfer(song.videoId, volumeUuid))
            } catch (e: Exception) {
                com.baris.musicdownloader.util.AppLogger.log("UsbRepo", "Exception writing to USB: ${e.message}")
                runCatching { targetFile.delete() }
                success = false
            }

            success
        }
    }
}
