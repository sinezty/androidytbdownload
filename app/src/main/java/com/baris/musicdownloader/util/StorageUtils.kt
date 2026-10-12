package com.baris.musicdownloader.util

import android.content.Context
import android.os.Environment
import android.os.StatFs
import java.io.File

object StorageUtils {

    private const val MIN_REQUIRED_BYTES = 500L * 1024 * 1024 // 500 MB

    fun getAvailableStorageBytes(context: Context): Long {
        return try {
            val stat = StatFs(context.filesDir.absolutePath)
            stat.availableBlocksLong * stat.blockSizeLong
        } catch (_: Exception) {
            Long.MAX_VALUE
        }
    }

    fun hasEnoughStorage(context: Context): Boolean {
        return getAvailableStorageBytes(context) >= MIN_REQUIRED_BYTES
    }

    fun getMusicDirectory(context: Context): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            ?: File(context.filesDir, "Music")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getCoversDirectory(context: Context): File {
        val dir = File(context.filesDir, "covers")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getTempDownloadDirectory(context: Context, videoId: String): File {
        val dir = File(context.cacheDir, "dl/$videoId")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
}
