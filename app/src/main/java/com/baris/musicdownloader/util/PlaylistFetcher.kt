package com.baris.musicdownloader.util

import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PlaylistEntry(
    val videoId: String,
    val title: String? = null,
    val artist: String? = null
)

data class PlaylistInfo(
    val title: String,
    val entries: List<PlaylistEntry>
)

object PlaylistFetcher {

    suspend fun fetchPlaylist(playlistUrl: String): PlaylistInfo? = withContext(Dispatchers.IO) {
        try {
            val request = YoutubeDLRequest(playlistUrl).apply {
                addOption("--flat-playlist")
                addOption("-J")
                addOption("--extractor-args", "youtube:player_client=android,web")
            }

            val response = YoutubeDL.getInstance().execute(request)
            val jsonText = response.out
            val json = JSONObject(jsonText)

            val playlistTitle = json.optString("title", "Çalma Listesi")
            val jsonEntries = json.optJSONArray("entries")
            val entries = mutableListOf<PlaylistEntry>()

            if (jsonEntries != null) {
                for (i in 0 until jsonEntries.length()) {
                    val entry = jsonEntries.optJSONObject(i)
                    val id = entry?.optString("id")
                    if (!id.isNullOrBlank() && id.matches(Regex("^[a-zA-Z0-9_-]{11}$"))) {
                        val title = entry.optString("title").takeIf { it.isNotBlank() }
                        val uploader = (entry.optString("uploader").takeIf { it.isNotBlank() }
                            ?: entry.optString("channel").takeIf { it.isNotBlank() })
                        entries.add(PlaylistEntry(videoId = id, title = title, artist = uploader))
                    }
                }
            }

            if (entries.isNotEmpty()) {
                PlaylistInfo(playlistTitle, entries)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
