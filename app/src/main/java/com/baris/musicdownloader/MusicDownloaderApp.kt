package com.baris.musicdownloader

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import com.baris.musicdownloader.di.AppContainer
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.launch

class MusicDownloaderApp : Application() {

    companion object {
        const val TAG = "MusicDownloaderApp"
        const val CHANNEL_DOWNLOAD_ID = "download_channel"
        const val CHANNEL_COMPLETION_ID = "completion_channel"
    }

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        com.baris.musicdownloader.util.AppLogger.init(this)

        initLibraries()
        createNotificationChannels()

        // Daily WorkManager check & silent launch check (SPEC 4.10)
        com.baris.musicdownloader.worker.YtDlpUpdateWorker.scheduleDaily(this)
        checkYtDlpUpdateOnLaunch()
    }

    private fun checkYtDlpUpdateOnLaunch() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                YoutubeDL.getInstance().updateYoutubeDL(this@MusicDownloaderApp, YoutubeDL.UpdateChannel._STABLE)
            } catch (_: Exception) {}
        }
    }

    private fun initLibraries() {
        try {
            YoutubeDL.getInstance().init(this)
            Log.d(TAG, "YoutubeDL initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize YoutubeDL", e)
        }

        try {
            FFmpeg.getInstance().init(this)
            Log.d(TAG, "FFmpeg initialized successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize FFmpeg", e)
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val downloadChannel = NotificationChannel(
                CHANNEL_DOWNLOAD_ID,
                "İndirme Durumu",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Müzik indirme işlemi sırasındaki bildirimler"
                setShowBadge(false)
            }

            val completionChannel = NotificationChannel(
                CHANNEL_COMPLETION_ID,
                "Tamamlanan İndirmeler",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "İndirme tamamlandığında gösterilen bildirimler"
                enableVibration(false)
                setSound(null, null)
            }

            notificationManager.createNotificationChannel(downloadChannel)
            notificationManager.createNotificationChannel(completionChannel)
        }
    }
}
