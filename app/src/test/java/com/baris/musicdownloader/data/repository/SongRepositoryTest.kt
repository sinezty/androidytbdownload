package com.baris.musicdownloader.data.repository

import com.baris.musicdownloader.data.db.SongDao
import com.baris.musicdownloader.data.model.Song
import com.baris.musicdownloader.data.model.SongStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeSongDao : SongDao {
    val songs = mutableMapOf<String, Song>()

    override fun getAllSongs(): Flow<List<Song>> = flowOf(songs.values.sortedByDescending { it.lastTouchedAt })

    override suspend fun getSongById(videoId: String): Song? = songs[videoId]

    override suspend fun insert(song: Song): Long {
        songs[song.videoId] = song
        return 1L
    }

    override suspend fun update(song: Song) {
        songs[song.videoId] = song
    }

    override suspend fun delete(song: Song) {
        songs.remove(song.videoId)
    }

    override suspend fun updateLastTouchedAt(videoId: String, timestamp: Long) {
        songs[videoId]?.let {
            songs[videoId] = it.copy(lastTouchedAt = timestamp)
        }
    }

    override suspend fun resetToQueued(videoId: String, timestamp: Long) {
        songs[videoId]?.let {
            songs[videoId] = it.copy(
                status = SongStatus.QUEUED,
                retryCount = 0,
                lastError = null,
                lastTouchedAt = timestamp
            )
        }
    }

    override suspend fun resetInterruptedDownloads() {
        songs.values.filter { it.status == SongStatus.DOWNLOADING || it.status == SongStatus.PROCESSING }
            .forEach { songs[it.videoId] = it.copy(status = SongStatus.QUEUED) }
    }

    override suspend fun getNextDownloadableSong(isUnmetered: Boolean): Song? {
        return songs.values.filter {
            it.status == SongStatus.QUEUED || (it.status == SongStatus.WAITING_WIFI && (it.forceMetered || isUnmetered))
        }.maxByOrNull { it.lastTouchedAt }
    }

    override suspend fun getActiveQueueCount(): Int {
        return songs.values.count {
            it.status == SongStatus.QUEUED || it.status == SongStatus.WAITING_WIFI ||
                    it.status == SongStatus.DOWNLOADING || it.status == SongStatus.PROCESSING
        }
    }

    override suspend fun updateProgress(videoId: String, status: SongStatus, progress: Int) {
        songs[videoId]?.let {
            songs[videoId] = it.copy(status = status, progress = progress)
        }
    }

    override suspend fun forceMeteredDownload(videoId: String) {
        songs[videoId]?.let {
            songs[videoId] = it.copy(forceMetered = true, status = SongStatus.QUEUED)
        }
    }

    override suspend fun getCount(): Int = songs.size
}

class SongRepositoryTest {

    private lateinit var fakeDao: FakeSongDao
    private lateinit var repository: SongRepository

    @Before
    fun setUp() {
        fakeDao = FakeSongDao()
        repository = SongRepository(fakeDao)
    }

    @Test
    fun enqueueSong_newSong_isAddedWithQueuedStatus() = runBlocking {
        val result = repository.enqueueSong("dQw4w9WgXcQ")
        assertTrue(result is QueueResult.Added)
        val added = (result as QueueResult.Added).song
        assertEquals("dQw4w9WgXcQ", added.videoId)
        assertEquals(SongStatus.QUEUED, added.status)
        assertEquals(1, fakeDao.songs.size)
    }

    @Test
    fun enqueueSong_existingSong_returnsAlreadyExistsAndUpdatesLastTouched() = runBlocking {
        val initialTime = 1000L
        fakeDao.insert(Song(videoId = "dQw4w9WgXcQ", status = SongStatus.DONE, lastTouchedAt = initialTime))

        val result = repository.enqueueSong("dQw4w9WgXcQ")
        assertTrue(result is QueueResult.AlreadyExists)
        val songInDao = fakeDao.getSongById("dQw4w9WgXcQ")
        assertNotNull(songInDao)
        assertTrue(songInDao!!.lastTouchedAt > initialTime)
    }

    @Test
    fun enqueueSong_failedSong_returnsRequeuedAndResetsStatus() = runBlocking {
        fakeDao.insert(
            Song(
                videoId = "dQw4w9WgXcQ",
                status = SongStatus.FAILED,
                lastError = "Network error",
                retryCount = 3
            )
        )

        val result = repository.enqueueSong("dQw4w9WgXcQ")
        assertTrue(result is QueueResult.Requeued)
        val songInDao = fakeDao.getSongById("dQw4w9WgXcQ")
        assertNotNull(songInDao)
        assertEquals(SongStatus.QUEUED, songInDao!!.status)
        assertEquals(0, songInDao.retryCount)
    }

    @Test
    fun getNextDownloadableSong_meteredNetwork_respectsForceMetered() = runBlocking {
        fakeDao.insert(
            Song(
                videoId = "song1",
                status = SongStatus.WAITING_WIFI,
                forceMetered = false,
                lastTouchedAt = 2000L
            )
        )
        fakeDao.insert(
            Song(
                videoId = "song2",
                status = SongStatus.WAITING_WIFI,
                forceMetered = true,
                lastTouchedAt = 1000L
            )
        )

        // When network is metered (isUnmetered = false), only forceMetered=true song can be downloaded
        val downloadable = repository.getNextDownloadableSong(isUnmetered = false)
        assertNotNull(downloadable)
        assertEquals("song2", downloadable!!.videoId)
    }

    @Test
    fun forceMeteredDownload_setsFlagAndQueues() = runBlocking {
        fakeDao.insert(
            Song(
                videoId = "song1",
                status = SongStatus.WAITING_WIFI,
                forceMetered = false
            )
        )

        repository.forceMeteredDownload("song1")
        val song = fakeDao.getSongById("song1")
        assertNotNull(song)
        assertTrue(song!!.forceMetered)
        assertEquals(SongStatus.QUEUED, song.status)
    }

    private fun assertNotNull(obj: Any?) {
        org.junit.Assert.assertNotNull(obj)
    }
}
