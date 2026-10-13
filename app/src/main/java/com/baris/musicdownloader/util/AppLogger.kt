package com.baris.musicdownloader.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppLogger {

    private const val MAX_FILE_SIZE = 1024 * 1024 // 1 MB
    private const val MAX_FILES = 3
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    private var currentLogFile: File? = null

    fun init(context: Context) {
        val logDir = File(context.filesDir, "logs")
        if (!logDir.exists()) logDir.mkdirs()
        currentLogFile = File(logDir, "app_log_1.txt")
    }

    @Synchronized
    fun log(tag: String, message: String) {
        val file = currentLogFile
        val time = dateFormat.format(Date())
        val logLine = "$time [$tag] $message"

        android.util.Log.d(tag, message)

        if (file != null) {
            try {
                if (file.exists() && file.length() > MAX_FILE_SIZE) {
                    rotateLogs(file.parentFile ?: return)
                }
                FileWriter(file, true).use { writer ->
                    writer.append("$logLine\n")
                }
            } catch (_: Exception) {}
        }
    }

    private fun rotateLogs(logDir: File) {
        for (i in MAX_FILES - 1 downTo 1) {
            val f = File(logDir, "app_log_$i.txt")
            if (f.exists()) {
                val next = File(logDir, "app_log_${i + 1}.txt")
                if (next.exists()) next.delete()
                f.renameTo(next)
            }
        }
        currentLogFile = File(logDir, "app_log_1.txt")
    }

    fun getAllLogFiles(context: Context): List<File> {
        val logDir = File(context.filesDir, "logs")
        return logDir.listFiles()?.filter { it.extension == "txt" }?.sortedBy { it.name } ?: emptyList()
    }

    fun shareLogs(context: Context) {
        val files = getAllLogFiles(context)
        if (files.isEmpty()) return

        val mainLog = files.first()
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            mainLog
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Logu Paylaş"))
    }
}
