package com.baris.musicdownloader.data.repository

import com.baris.musicdownloader.data.db.SongDao
import com.baris.musicdownloader.data.model.Song
import com.baris.musicdownloader.data.model.SongStatus
import com.baris.musicdownloader.util.MetadataUtils
import com.baris.musicdownloader.util.YouTubeInfoFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

sealed class QueueResult {
    data class Added(val song: Song) : QueueResult()
    data class AlreadyExists(val song: Song) : QueueResult()
    data class Requeued(val song: Song) : QueueResult()
}

class SongRepository(
    private val songDao: SongDao,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    init {
        scope.launch {
            songDao.resetInterruptedDownloads()
            songDao.getAllSongs().firstOrNull()?.forEach { song ->
                if (song.artistOriginal.isBlank() || song.titleOriginal == "Şarkı hazırlanıyor..." || song.titleOriginal == song.videoId) {
                    fetchMetadataInBackground(song.videoId)
                }
            }
        }
    }

    val allSongs: Flow<List<Song>> = songDao.getAllSongs()

    suspend fun getSong(videoId: String): Song? = songDao.getSongById(videoId)

    suspend fun enqueueSong(
        videoId: String,
        titleHint: String? = null,
        artistHint: String? = null
    ): QueueResult {
        val existing = songDao.getSongById(videoId)
        val now = System.currentTimeMillis()

        // Quick metadata resolution if not already provided
        val quickInfo = if (!titleHint.isNullOrBlank()) {
            MetadataUtils.parse(titleHint, artistHint)
        } else {
            kotlinx.coroutines.withTimeoutOrNull(2500L) {
                YouTubeInfoFetcher.fetchQuickInfo(videoId)
            }
        }

        val result = if (existing == null) {
            val newSong = Song(
                videoId = videoId,
                titleOriginal = quickInfo?.titleOriginal ?: "Şarkı hazırlanıyor...",
                artistOriginal = quickInfo?.artistOriginal ?: "",
                titleAscii = quickInfo?.titleAscii ?: "",
                artistAscii = quickInfo?.artistAscii ?: "",
                fileName = quickInfo?.safeFileName ?: "",
                status = SongStatus.QUEUED,
                addedAt = now,
                lastTouchedAt = now
            )
            songDao.insert(newSong)
            if (quickInfo == null) {
                fetchMetadataInBackground(videoId)
            }
            QueueResult.Added(newSong)
        } else if (existing.status == SongStatus.FAILED) {
            val updatedTitle = if (existing.titleOriginal.isBlank() || existing.titleOriginal == "Şarkı hazırlanıyor..." || existing.titleOriginal == videoId) {
                quickInfo?.titleOriginal ?: existing.titleOriginal
            } else {
                existing.titleOriginal
            }
            val updatedArtist = if (existing.artistOriginal.isBlank()) {
                quickInfo?.artistOriginal ?: existing.artistOriginal
            } else {
                existing.artistOriginal
            }
            val updatedSong = existing.copy(
                titleOriginal = updatedTitle,
                artistOriginal = updatedArtist,
                titleAscii = quickInfo?.titleAscii ?: existing.titleAscii,
                artistAscii = quickInfo?.artistAscii ?: existing.artistAscii,
                fileName = quickInfo?.safeFileName ?: existing.fileName,
                status = SongStatus.QUEUED,
                retryCount = 0,
                lastError = null,
                lastTouchedAt = now
            )
            songDao.update(updatedSong)
            if (quickInfo == null && (updatedSong.titleOriginal.isBlank() || updatedSong.titleOriginal == "Şarkı hazırlanıyor..." || updatedSong.titleOriginal == videoId)) {
                fetchMetadataInBackground(videoId)
            }
            QueueResult.Requeued(updatedSong)
        } else {
            songDao.updateLastTouchedAt(videoId, now)
            if (existing.titleOriginal.isBlank() || existing.titleOriginal == "Şarkı hazırlanıyor..." || existing.titleOriginal == videoId) {
                fetchMetadataInBackground(videoId)
            }
            QueueResult.AlreadyExists(existing.copy(lastTouchedAt = now))
        }

        return result
    }

    fun fetchMetadataInBackground(videoId: String) {
        scope.launch {
            val info = YouTubeInfoFetcher.fetchQuickInfo(videoId)
            if (info != null) {
                val current = songDao.getSongById(videoId)
                if (current != null) {
                    songDao.update(
                        current.copy(
                            titleOriginal = info.titleOriginal,
                            artistOriginal = info.artistOriginal,
                            titleAscii = info.titleAscii,
                            artistAscii = info.artistAscii,
                            fileName = info.safeFileName
                        )
                    )
                }
            }
        }
    }

    suspend fun getNextDownloadableSong(isUnmetered: Boolean): Song? =
        songDao.getNextDownloadableSong(isUnmetered)

    suspend fun getActiveQueueCount(): Int =
        songDao.getActiveQueueCount()

    suspend fun forceMeteredDownload(videoId: String) =
        songDao.forceMeteredDownload(videoId)

    suspend fun retrySong(videoId: String) =
        songDao.resetToQueued(videoId)

    suspend fun updateSong(song: Song) = songDao.update(song)

    suspend fun deleteSong(song: Song) = songDao.delete(song)

    suspend fun deleteSongWithFiles(song: Song) {
        if (song.filePath.isNotBlank()) {
            runCatching { java.io.File(song.filePath).delete() }
        }
        if (!song.coverPath.isNullOrBlank()) {
            runCatching { java.io.File(song.coverPath).delete() }
        }
        songDao.delete(song)
    }
}
