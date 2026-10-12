package com.baris.musicdownloader.util

import java.net.URI

sealed class YouTubeParsedTarget {
    data class Video(val videoId: String, val rawUrl: String) : YouTubeParsedTarget()
    data class Playlist(val playlistId: String, val rawUrl: String) : YouTubeParsedTarget()
}

object YouTubeUrlParser {

    private val URL_REGEX = Regex(
        """https?://[^\s<>"]+""",
        RegexOption.IGNORE_CASE
    )

    private val ALLOWED_HOSTS = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtu.be"
    )

    fun extractUrl(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val match = URL_REGEX.find(text) ?: return null
        val candidate = match.value.trim()
        val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        return if (ALLOWED_HOSTS.contains(host)) candidate else null
    }

    fun parse(text: String?): YouTubeParsedTarget? {
        val url = extractUrl(text) ?: return null
        val uri = runCatching { URI(url) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null

        if (host == "youtu.be") {
            // e.g. https://youtu.be/dQw4w9WgXcQ?si=...
            val path = uri.path?.trimStart('/') ?: ""
            val videoId = path.split("/").firstOrNull()?.split("?")?.firstOrNull()
            return if (!videoId.isNullOrBlank() && isValidVideoId(videoId)) {
                YouTubeParsedTarget.Video(videoId, url)
            } else {
                null
            }
        }

        // Host is youtube.com, m.youtube.com, or music.youtube.com
        val path = uri.path ?: ""
        val queryMap = parseQuery(uri.rawQuery)

        // Case 1: /shorts/VIDEO_ID
        if (path.startsWith("/shorts/")) {
            val videoId = path.removePrefix("/shorts/").split("/").firstOrNull()
            return if (!videoId.isNullOrBlank() && isValidVideoId(videoId)) {
                YouTubeParsedTarget.Video(videoId, url)
            } else {
                null
            }
        }

        // Case 2: watch?v=VIDEO_ID (with or without list=...)
        val vParam = queryMap["v"]
        if (!vParam.isNullOrBlank() && isValidVideoId(vParam)) {
            // As per SPEC 4.1: watch?v=X&list=Y => only X is downloaded as single video
            return YouTubeParsedTarget.Video(vParam, url)
        }

        // Case 3: pure playlist (/playlist?list=LIST_ID)
        val listParam = queryMap["list"]
        if (path == "/playlist" && !listParam.isNullOrBlank()) {
            return YouTubeParsedTarget.Playlist(listParam, url)
        }

        return null
    }

    private fun parseQuery(query: String?): Map<String, String> {
        if (query.isNullOrBlank()) return emptyMap()
        return query.split("&").mapNotNull {
            val parts = it.split("=", limit = 2)
            if (parts.isNotEmpty()) {
                val key = parts[0]
                val value = if (parts.size > 1) parts[1] else ""
                key to value
            } else null
        }.toMap()
    }

    private fun isValidVideoId(id: String): Boolean {
        // Standard YouTube video ID is 11 chars (alphanumeric, -, _)
        return id.matches(Regex("^[a-zA-Z0-9_-]{11}$"))
    }
}
