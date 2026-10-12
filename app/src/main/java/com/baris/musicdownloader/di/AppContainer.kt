package com.baris.musicdownloader.di

import android.content.Context
import com.baris.musicdownloader.data.db.AppDatabase
import com.baris.musicdownloader.data.repository.SongRepository
import com.baris.musicdownloader.util.NetworkMonitor

class AppContainer(val context: Context) {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    val songRepository: SongRepository by lazy {
        SongRepository(database.songDao())
    }

    val networkMonitor: NetworkMonitor by lazy {
        NetworkMonitor(context)
    }

    val playerManager: com.baris.musicdownloader.player.AudioPlayerManager by lazy {
        com.baris.musicdownloader.player.AudioPlayerManager(context)
    }

    val preferencesManager: com.baris.musicdownloader.data.datastore.PreferencesManager by lazy {
        com.baris.musicdownloader.data.datastore.PreferencesManager(context)
    }

    val usbRepository: com.baris.musicdownloader.data.repository.UsbRepository by lazy {
        com.baris.musicdownloader.data.repository.UsbRepository(context, database.usbDao())
    }
}
