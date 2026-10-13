package com.baris.musicdownloader.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.baris.musicdownloader.MusicDownloaderApp
import com.baris.musicdownloader.data.model.Song
import com.baris.musicdownloader.data.model.SongStatus
import com.baris.musicdownloader.R
import com.baris.musicdownloader.ui.MainActivity
import com.baris.musicdownloader.util.YouTubeInfoFetcher
import com.baris.musicdownloader.util.ImageUtils
import com.baris.musicdownloader.util.MetadataUtils
import com.baris.musicdownloader.util.StorageUtils
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class DownloadService : Service() {

    companion object {
        const val TAG = "DownloadService"
        private const val NOTIFICATION_ID = 1001
        private const val COMPLETION_NOTIFICATION_ID_BASE = 2000

        fun start(context: Context) {
            val intent = Intent(context, DownloadService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var downloadJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground("İndirme hazırlanıyor...")

        if (downloadJob == null || downloadJob?.isActive == false) {
            downloadJob = serviceScope.launch {
                processQueue()
            }
        }

        return START_STICKY
    }

    private fun startInForeground(contentText: String) {
        val notification = buildForegroundNotification(contentText)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private suspend fun processQueue() {
        val app = application as MusicDownloaderApp
        val repo = app.container.songRepository
        val networkMonitor = app.container.networkMonitor
        val prefs = app.container.preferencesManager

        while (serviceScope.isActive) {
            if (!StorageUtils.hasEnoughStorage(this)) {
                Log.w(TAG, "Storage space < 500 MB, stopping download queue")
                break
            }

            val wifiOnly = prefs.wifiOnly.firstOrNull() ?: false
            val isUnmetered = networkMonitor.isUnmetered.value
            val isOnline = networkMonitor.isOnline()

            if (!isOnline) {
                Log.d(TAG, "No internet connection, waiting")
                break
            }

            // Can download if: network is unmetered (Wi-Fi) OR user allows mobile data (wifiOnly is false)
            val canDownloadMetered = !wifiOnly
            val effectiveUnmetered = isUnmetered || canDownloadMetered
            val song = repo.getNextDownloadableSong(effectiveUnmetered)

            if (song == null) {
                Log.d(TAG, "No more downloadable songs in queue")
                break
            }

            // Check network condition
            if (wifiOnly && !isUnmetered && !song.forceMetered) {
                repo.updateSong(song.copy(status = SongStatus.WAITING_WIFI))
                continue
            }

            downloadSong(song)
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private suspend fun downloadSong(song: Song) {
        val app = application as MusicDownloaderApp
        val repo = app.container.songRepository
        val videoId = song.videoId

        Log.d(TAG, "Starting download for videoId: $videoId")

        // Ensure fresh metadata
        var currentSong = repo.getSong(videoId) ?: song
        val meta = if (currentSong.titleOriginal.isNotBlank()
            && currentSong.titleOriginal != "Şarkı hazırlanıyor..."
            && currentSong.titleOriginal != videoId) {
            MetadataUtils.parse(currentSong.titleOriginal, currentSong.artistOriginal.ifBlank { null })
        } else {
            val fetched = YouTubeInfoFetcher.fetchQuickInfo(videoId)
            if (fetched != null) {
                currentSong = currentSong.copy(
                    titleOriginal = fetched.titleOriginal,
                    artistOriginal = fetched.artistOriginal,
                    titleAscii = fetched.titleAscii,
                    artistAscii = fetched.artistAscii,
                    fileName = fetched.safeFileName
                )
                fetched
            } else {
                runCatching {
                    val info = YoutubeDL.getInstance().getInfo("https://www.youtube.com/watch?v=$videoId")
                    val parsed = MetadataUtils.parse(info.title, info.uploader)
                    currentSong = currentSong.copy(
                        titleOriginal = parsed.titleOriginal,
                        artistOriginal = parsed.artistOriginal,
                        titleAscii = parsed.titleAscii,
                        artistAscii = parsed.artistAscii,
                        fileName = parsed.safeFileName
                    )
                    parsed
                }.getOrElse {
                    MetadataUtils.parse(null, null)
                }
            }
        }

        currentSong = currentSong.copy(
            titleOriginal = meta.titleOriginal,
            artistOriginal = meta.artistOriginal,
            titleAscii = meta.titleAscii,
            artistAscii = meta.artistAscii,
            fileName = meta.safeFileName,
            status = SongStatus.DOWNLOADING,
            progress = 0
        )
        repo.updateSong(currentSong)

        val displayTitle = if (meta.titleOriginal.isNotBlank() && meta.titleOriginal != "Bilinmeyen Parca") {
            meta.titleOriginal
        } else {
            "Şarkı"
        }
        updateForegroundNotification("$displayTitle indiriliyor")

        val tempDir = StorageUtils.getTempDownloadDirectory(this, videoId)
        tempDir.deleteRecursively()
        tempDir.mkdirs()

        try {
            val request = YoutubeDLRequest("https://www.youtube.com/watch?v=$videoId").apply {
                addOption("-f", "bestaudio/best")
                addOption("-x")
                addOption("--audio-format", "mp3")
                addOption("--audio-quality", "320K")
                addOption("--extractor-args", "youtube:player_client=android,ios,web")
                addOption("--concurrent-fragments", "4")
                addOption("--no-check-certificates")
                addOption("--retries", "5")
                addOption("--fragment-retries", "5")
                addOption("--embed-metadata")
                addOption("--embed-thumbnail")
                addOption("--no-playlist")
                addOption("-o", "${tempDir.absolutePath}/%(id)s.%(ext)s")
                addOption(
                    "--postprocessor-args",
                    "ExtractAudio:-id3v2_version 3 -metadata title=\"${meta.titleAscii}\" -metadata artist=\"${meta.artistAscii}\" -metadata album=\"${meta.artistAscii}\""
                )
            }

            YoutubeDL.getInstance().execute(request, videoId) { progress, _, _ ->
                serviceScope.launch {
                    val p = progress.toInt().coerceIn(0, 99)
                    currentSong = currentSong.copy(status = SongStatus.DOWNLOADING, progress = p)
                    repo.updateSong(currentSong)
                }
            }

            // Processing phase
            currentSong = currentSong.copy(status = SongStatus.PROCESSING, progress = 100)
            repo.updateSong(currentSong)
            updateForegroundNotification("$displayTitle hazırlanıyor...")

            // Process 300x300 cover
            val coversDir = StorageUtils.getCoversDirectory(this)
            val coverFile = File(coversDir, "$videoId.jpg")
            ImageUtils.downloadAndProcessThumbnail(videoId, coverFile)

            // Locate output MP3 in tempDir
            val downloadedMp3 = tempDir.listFiles()?.firstOrNull {
                it.extension.equals("mp3", ignoreCase = true)
            }

            if (downloadedMp3 == null || !downloadedMp3.exists()) {
                throw IllegalStateException("İndirilen MP3 dosyası bulunamadı")
            }

            val musicDir = StorageUtils.getMusicDirectory(this)
            val uniqueFileName = getUniqueFileName(musicDir, meta.safeFileName)
            val destinationFile = File(musicDir, uniqueFileName)

            if (!downloadedMp3.renameTo(destinationFile)) {
                downloadedMp3.copyTo(destinationFile, overwrite = true)
                downloadedMp3.delete()
            }

            // Successfully finished!
            val now = System.currentTimeMillis()
            val finishedSong = currentSong.copy(
                titleOriginal = meta.titleOriginal,
                artistOriginal = meta.artistOriginal,
                titleAscii = meta.titleAscii,
                artistAscii = meta.artistAscii,
                fileName = uniqueFileName,
                filePath = destinationFile.absolutePath,
                coverPath = if (coverFile.exists()) coverFile.absolutePath else null,
                status = SongStatus.DONE,
                progress = 100,
                retryCount = 0,
                lastError = null,
                lastTouchedAt = now
            )
            repo.updateSong(finishedSong)

            sendCompletionNotification(meta.titleOriginal)
            Log.d(TAG, "Download finished successfully: $uniqueFileName")

            // Auto-transfer to USB if connected and permission granted
            try {
                val usbRepo = app.container.usbRepository
                val connectedUsb = usbRepo.getConnectedUsbVolume()
                if (connectedUsb != null) {
                    val savedVolume = usbRepo.getSavedVolume(connectedUsb.uuid)
                    if (savedVolume != null && savedVolume.treeUri.isNotBlank()) {
                        val treeUri = android.net.Uri.parse(savedVolume.treeUri)
                        val ok = usbRepo.transferSongToUsb(
                            song = finishedSong,
                            treeUri = treeUri,
                            volumeUuid = savedVolume.volumeUuid
                        )
                        if (ok) {
                            Log.d(TAG, "Auto-transferred ${finishedSong.fileName} to USB root successfully")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Auto USB transfer skipped: ${e.message}")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Download failed for $videoId", e)
            val nextRetry = currentSong.retryCount + 1

            if (nextRetry >= 3) {
                repo.updateSong(
                    currentSong.copy(
                        status = SongStatus.FAILED,
                        retryCount = nextRetry,
                        lastError = e.message ?: "Bilinmeyen hata"
                    )
                )
            } else {
                repo.updateSong(
                    currentSong.copy(
                        status = SongStatus.QUEUED,
                        retryCount = nextRetry,
                        lastError = e.message ?: "Hata"
                    )
                )
                val backoffMs = when (nextRetry) {
                    1 -> 30_000L
                    2 -> 120_000L
                    else -> 600_000L
                }
                delay(backoffMs)
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }

    private fun getUniqueFileName(dir: File, baseName: String): String {
        val nameWithoutExt = baseName.removeSuffix(".mp3")
        var candidate = baseName
        var counter = 2
        var file = File(dir, candidate)
        while (file.exists()) {
            candidate = "$nameWithoutExt ($counter).mp3"
            file = File(dir, candidate)
            counter++
        }
        return candidate
    }

    private fun buildForegroundNotification(contentText: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, MusicDownloaderApp.CHANNEL_DOWNLOAD_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_music)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateForegroundNotification(contentText: String) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.notify(NOTIFICATION_ID, buildForegroundNotification(contentText))
    }

    private fun sendCompletionNotification(songTitle: String) {
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

        val pendingIntent = PendingIntent.getActivity(
            this,
            songTitle.hashCode(),
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, MusicDownloaderApp.CHANNEL_COMPLETION_ID)
            .setContentTitle(getString(R.string.notification_song_downloaded))
            .setContentText(songTitle)
            .setSmallIcon(R.drawable.ic_launcher_music)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            COMPLETION_NOTIFICATION_ID_BASE + (songTitle.hashCode() and 0x7FFF),
            notification
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.launch {
            // Cancel background work if service is destroyed
        }
    }
}
