package com.baris.musicdownloader.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.baris.musicdownloader.util.AppLogger
import com.yausername.youtubedl_android.YoutubeDL
import java.util.concurrent.TimeUnit

class YtDlpUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val WORK_NAME = "YtDlpUpdateWorker"

        fun scheduleDaily(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<YtDlpUpdateWorker>(
                1, TimeUnit.DAYS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }

    override suspend fun doWork(): Result {
        return try {
            val status = YoutubeDL.getInstance().updateYoutubeDL(applicationContext, YoutubeDL.UpdateChannel._STABLE)
            AppLogger.log("YtDlpUpdateWorker", "Güncelleme kontrolü: ${status?.name}")
            Result.success()
        } catch (e: Exception) {
            AppLogger.log("YtDlpUpdateWorker", "Güncelleme hatası: ${e.message}")
            Result.success() // Failures are silently ignored as per SPEC 4.10
        }
    }
}
