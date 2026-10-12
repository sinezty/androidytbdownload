package com.baris.musicdownloader.util

import java.text.Normalizer

data class ParsedMetadata(
    val titleOriginal: String,
    val artistOriginal: String,
    val titleAscii: String,
    val artistAscii: String,
    val safeFileName: String
)

object MetadataUtils {

    private val TITLE_CLEAN_REGEX = Regex(
        """(?i)\s*[\(\[](official\s*(music)?\s*video|official\s*audio|4k\s*remaster|video|audio|clip\s*officiel|lyric\s*video|lyrics|klip)[\)\]]""",
        RegexOption.IGNORE_CASE
    )

    private val CHANNEL_CLEAN_REGEX = Regex(
        """(?i)\s*(-\s*topic|vevo)\s*$""",
        RegexOption.IGNORE_CASE
    )

    private val ILLEGAL_FILE_CHARS = Regex("""[\\/:*?"<>|]""")

    fun parse(rawTitle: String?, channelName: String?): ParsedMetadata {
        var cleanTitle = (rawTitle ?: "").trim()
        cleanTitle = TITLE_CLEAN_REGEX.replace(cleanTitle, "").trim()

        var cleanChannel = (channelName ?: "").trim()
        cleanChannel = CHANNEL_CLEAN_REGEX.replace(cleanChannel, "").trim()

        var artist = cleanChannel
        var title = cleanTitle

        // Check if rawTitle is in "Artist - Title" format
        if (cleanTitle.contains(" - ")) {
            val parts = cleanTitle.split(" - ", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                artist = parts[0].trim()
                title = parts[1].trim()
            }
        }

        if (title.isBlank()) {
            title = "Bilinmeyen Parca"
        }
        if (artist.isBlank()) {
            artist = "Bilinmeyen Sanatci"
        }

        val titleAscii = toAscii(title)
        val artistAscii = toAscii(artist)

        val baseName = "$artistAscii - $titleAscii"
        val sanitizedBaseName = ILLEGAL_FILE_CHARS.replace(baseName, "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(120)

        val safeFileName = "$sanitizedBaseName.mp3"

        return ParsedMetadata(
            titleOriginal = title,
            artistOriginal = artist,
            titleAscii = titleAscii,
            artistAscii = artistAscii,
            safeFileName = safeFileName
        )
    }

    fun toAscii(input: String): String {
        // Turkish character mappings as specified in Section 4.3:
        // ç→c, ğ→g, ı→i, İ→I, ö→o, ş→s, ü→u (büyük harfler dahil)
        val turkishMapped = buildString {
            for (ch in input) {
                when (ch) {
                    'ç' -> append('c')
                    'Ç' -> append('C')
                    'ğ' -> append('g')
                    'Ğ' -> append('G')
                    'ı' -> append('i')
                    'İ' -> append('I')
                    'ö' -> append('o')
                    'Ö' -> append('O')
                    'ş' -> append('s')
                    'Ş' -> append('S')
                    'ü' -> append('u')
                    'Ü' -> append('U')
                    else -> append(ch)
                }
            }
        }

        // Normalize any other accents to ASCII
        val normalized = Normalizer.normalize(turkishMapped, Normalizer.Form.NFD)
        return normalized.replace(Regex("""\p{M}"""), "")
    }
}
