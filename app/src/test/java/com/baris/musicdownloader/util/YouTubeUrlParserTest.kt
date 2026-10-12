package com.baris.musicdownloader.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeUrlParserTest {

    @Test
    fun parse_youtuBeUrl_extractsVideoId() {
        val input = "Check this out https://youtu.be/dQw4w9WgXcQ?si=12345"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Video)
        val video = result as YouTubeParsedTarget.Video
        assertEquals("dQw4w9WgXcQ", video.videoId)
    }

    @Test
    fun parse_standardWatchUrl_extractsVideoId() {
        val input = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Video)
        val video = result as YouTubeParsedTarget.Video
        assertEquals("dQw4w9WgXcQ", video.videoId)
    }

    @Test
    fun parse_mobileWatchUrl_extractsVideoId() {
        val input = "https://m.youtube.com/watch?v=dQw4w9WgXcQ"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Video)
        val video = result as YouTubeParsedTarget.Video
        assertEquals("dQw4w9WgXcQ", video.videoId)
    }

    @Test
    fun parse_musicWatchUrl_extractsVideoId() {
        val input = "https://music.youtube.com/watch?v=dQw4w9WgXcQ"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Video)
        val video = result as YouTubeParsedTarget.Video
        assertEquals("dQw4w9WgXcQ", video.videoId)
    }

    @Test
    fun parse_watchWithPlaylist_extractsOnlyVideoId() {
        val input = "https://www.youtube.com/watch?v=dQw4w9WgXcQ&list=RDAMVMdQw4w9WgXcQ"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Video)
        val video = result as YouTubeParsedTarget.Video
        assertEquals("dQw4w9WgXcQ", video.videoId)
    }

    @Test
    fun parse_shortsUrl_extractsVideoId() {
        val input = "https://www.youtube.com/shorts/dQw4w9WgXcQ?feature=share"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Video)
        val video = result as YouTubeParsedTarget.Video
        assertEquals("dQw4w9WgXcQ", video.videoId)
    }

    @Test
    fun parse_purePlaylistUrl_extractsPlaylistId() {
        val input = "https://www.youtube.com/playlist?list=PL1234567890ABCDEF"
        val result = YouTubeUrlParser.parse(input)
        assertTrue(result is YouTubeParsedTarget.Playlist)
        val playlist = result as YouTubeParsedTarget.Playlist
        assertEquals("PL1234567890ABCDEF", playlist.playlistId)
    }

    @Test
    fun parse_unsupportedHost_returnsNull() {
        val input = "https://spotify.com/track/12345"
        val result = YouTubeUrlParser.parse(input)
        assertNull(result)
    }

    @Test
    fun parse_invalidVideoIdLength_returnsNull() {
        val input = "https://youtu.be/short"
        val result = YouTubeUrlParser.parse(input)
        assertNull(result)
    }
}
