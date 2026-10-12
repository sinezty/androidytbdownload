package com.baris.musicdownloader.util

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object YouTubeInfoFetcher {

    private const val TAG = "YouTubeInfoFetcher"

    suspend fun fetchQuickInfo(videoId: String): ParsedMetadata? = withContext(Dispatchers.IO) {
        try {
            val encodedTarget = URLEncoder.encode("https://www.youtube.com/watch?v=$videoId", "UTF-8")
            val endpoint = "https://www.youtube.com/oembed?url=$encodedTarget&format=json"
            val url = URL(endpoint)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                instanceFollowRedirects = true
            }

            if (connection.responseCode == 200) {
                val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(jsonText)
                val rawTitle = json.optString("title", "")
                val channel = json.optString("author_name", "")
                runCatching { Log.d(TAG, "Fetched metadata for $videoId: title='$rawTitle', author='$channel'") }
                MetadataUtils.parse(rawTitle, channel)
            } else {
                runCatching { Log.w(TAG, "Failed response code ${connection.responseCode} for $videoId") }
                null
            }
        } catch (e: Exception) {
            runCatching { Log.e(TAG, "Exception fetching info for $videoId", e) }
            null
        }
    }
}
