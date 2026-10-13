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
            val localFile = File(song.filePath)
            if (!localFile.exists() || localFile.length() == 0L) return@withContext false

            val rootTree = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext false
            if (!rootTree.canWrite()) return@withContext false

            // Directly write to root of USB drive
            val targetDir = rootTree
            val targetName = song.fileName.ifBlank { localFile.name }

            // Check if already exists on USB
            val existingFile = targetDir.findFile(targetName)
            if (existingFile != null) {
                // Fail-safe: Check if file is complete (not 0 bytes and close to local file size)
                val isComplete = existingFile.length() > 0 && existingFile.length() >= (localFile.length() * 0.9)
                if (isComplete && !overwrite) {
                    usbDao.insertTransfer(Transfer(song.videoId, volumeUuid))
                    return@withContext true
                } else {
                    // Corrupted or incomplete from previous transfer, delete before re-writing
                    runCatching { existingFile.delete() }
                }
            }

            // Safe write: write to temp file first
            val tempName = "$targetName.tmp"
            val oldTemp = targetDir.findFile(tempName)
            runCatching { oldTemp?.delete() }

            val tempFile = targetDir.createFile("audio/mpeg", tempName) ?: run {
                // If temp file creation fails, try direct creation
                targetDir.createFile("audio/mpeg", targetName)
            } ?: return@withContext false

            var success = false
            try {
                context.contentResolver.openOutputStream(tempFile.uri)?.use { output ->
                    FileInputStream(localFile).use { input ->
                        input.copyTo(output)
                    }
                    output.flush()
                }

                if (tempFile.name == targetName) {
                    // Created directly with target name
                    success = true
                } else {
                    // Try rename temp to targetName
                    success = tempFile.renameTo(targetName)
                    if (!success) {
                        // Fail-safe for OEM ROMs where SAF renameTo is unsupported on external USB OTG
                        val directFile = targetDir.createFile("audio/mpeg", targetName)
                        if (directFile != null) {
                            context.contentResolver.openOutputStream(directFile.uri)?.use { out ->
                                FileInputStream(localFile).use { inp -> inp.copyTo(out) }
                                out.flush()
                            }
                            success = true
                        }
                        runCatching { tempFile.delete() }
                    }
                }

                if (success) {
                    usbDao.insertTransfer(Transfer(song.videoId, volumeUuid))
                } else {
                    runCatching { tempFile.delete() }
                }
            } catch (e: Exception) {
                runCatching { tempFile.delete() }
                success = false
            }

            success
        }
    }
}
