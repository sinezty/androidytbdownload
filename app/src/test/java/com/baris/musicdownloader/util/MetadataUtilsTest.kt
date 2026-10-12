package com.baris.musicdownloader.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MetadataUtilsTest {

    @Test
    fun toAscii_turkishCharacters_convertedProperly() {
        val input = "Çetin Şahin - Yağmur Yağıyor, Öğretmen İbrahim"
        val result = MetadataUtils.toAscii(input)
        assertEquals("Cetin Sahin - Yagmur Yagiyor, Ogretmen Ibrahim", result)
    }

    @Test
    fun parse_artistAndTitleSeparated() {
        val rawTitle = "Tarkan - Kuzu Kuzu (Official Video)"
        val channel = "Tarkan"
        val parsed = MetadataUtils.parse(rawTitle, channel)

        assertEquals("Kuzu Kuzu", parsed.titleOriginal)
        assertEquals("Tarkan", parsed.artistOriginal)
        assertEquals("Kuzu Kuzu", parsed.titleAscii)
        assertEquals("Tarkan", parsed.artistAscii)
        assertEquals("Tarkan - Kuzu Kuzu.mp3", parsed.safeFileName)
    }

    @Test
    fun parse_cleanTopicSuffix() {
        val rawTitle = "Gülümse"
        val channel = "Sezen Aksu - Topic"
        val parsed = MetadataUtils.parse(rawTitle, channel)

        assertEquals("Gülümse", parsed.titleOriginal)
        assertEquals("Sezen Aksu", parsed.artistOriginal)
        assertEquals("Gulumse", parsed.titleAscii)
        assertEquals("Sezen Aksu", parsed.artistAscii)
        assertEquals("Sezen Aksu - Gulumse.mp3", parsed.safeFileName)
    }

    @Test
    fun parse_illegalCharsRemovedFromFileName() {
        val rawTitle = "Sanatçı / Şarkı: Özel <Yeni> *Hit* ? \"Test\" | Son"
        val channel = "Kanal"
        val parsed = MetadataUtils.parse(rawTitle, channel)

        assertEquals(false, parsed.safeFileName.contains("/"))
        assertEquals(false, parsed.safeFileName.contains(":"))
        assertEquals(false, parsed.safeFileName.contains("?"))
        assertEquals(false, parsed.safeFileName.contains("*"))
    }
}
