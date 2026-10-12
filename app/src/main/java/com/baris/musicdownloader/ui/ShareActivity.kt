package com.baris.musicdownloader.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.baris.musicdownloader.MusicDownloaderApp
import com.baris.musicdownloader.R
import com.baris.musicdownloader.data.repository.QueueResult
import com.baris.musicdownloader.service.DownloadService
import com.baris.musicdownloader.util.PlaylistFetcher
import com.baris.musicdownloader.util.YouTubeParsedTarget
import com.baris.musicdownloader.util.YouTubeUrlParser
import kotlinx.coroutines.launch

class ShareActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null || intent.action != Intent.ACTION_SEND || intent.type != "text/plain") {
            finish()
            return
        }

        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
        val parsedTarget = YouTubeUrlParser.parse(sharedText)

        if (parsedTarget == null) {
            Toast.makeText(this, getString(R.string.toast_unsupported_link), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        when (parsedTarget) {
            is YouTubeParsedTarget.Video -> {
                val appContainer = (application as MusicDownloaderApp).container
                val songRepository = appContainer.songRepository

                lifecycleScope.launch {
                    val result = songRepository.enqueueSong(parsedTarget.videoId)
                    when (result) {
                        is QueueResult.Added, is QueueResult.Requeued -> {
                            DownloadService.start(this@ShareActivity)
                            Toast.makeText(this@ShareActivity, getString(R.string.toast_added_to_queue), Toast.LENGTH_SHORT).show()
                        }
                        is QueueResult.AlreadyExists -> {
                            Toast.makeText(this@ShareActivity, getString(R.string.toast_already_exists), Toast.LENGTH_SHORT).show()
                        }
                    }
                    finish()
                }
            }
            is YouTubeParsedTarget.Playlist -> {
                lifecycleScope.launch {
                    Toast.makeText(this@ShareActivity, getString(R.string.toast_playlist_fetching), Toast.LENGTH_SHORT).show()
                    val playlistInfo = PlaylistFetcher.fetchPlaylist(parsedTarget.rawUrl)

                    if (playlistInfo == null || playlistInfo.entries.isEmpty()) {
                        Toast.makeText(this@ShareActivity, getString(R.string.toast_playlist_fetch_failed), Toast.LENGTH_SHORT).show()
                        finish()
                        return@launch
                    }

                    showPlaylistConfirmDialog(playlistInfo.entries)
                }
            }
        }
    }

    private fun showPlaylistConfirmDialog(entries: List<com.baris.musicdownloader.util.PlaylistEntry>) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_playlist_title))
            .setMessage(getString(R.string.dialog_playlist_message, entries.size))
            .setPositiveButton(getString(R.string.action_download_all)) { _, _ ->
                val appContainer = (application as MusicDownloaderApp).container
                val songRepository = appContainer.songRepository

                lifecycleScope.launch {
                    DownloadService.start(this@ShareActivity)
                    for (entry in entries) {
                        songRepository.enqueueSong(
                            videoId = entry.videoId,
                            titleHint = entry.title,
                            artistHint = entry.artist
                        )
                    }
                    DownloadService.start(this@ShareActivity)
                    Toast.makeText(this@ShareActivity, getString(R.string.toast_playlist_queued, entries.size), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton(getString(R.string.action_cancel)) { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
