package com.example.beam.data.model

import java.util.regex.Pattern

data class ParsedVideoTitle(
    val title: String,
    val year: String? = null,
    val rawName: String
)

object MovieTitleParser {
    private val yearRegex = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b")

    private val noiseWords = listOf(
        "1080p", "720p", "2160p", "4k", "uhd", "hdr", "bluray", "web-dl", "webrip", "hdrip",
        "dvdrip", "x264", "x265", "hevc", "h264", "aac", "ddp5", "dd5", "ac3", "dts", "5.1", "7.1",
        "sparks", "rarbg", "yts", "yify", "etrg", "remux", "proper", "repack", "extended", "cut",
        "dual", "audio", "hindi", "english", "espanol", "french", "subbed", "dubbed", "final"
    )

    fun parse(filename: String): ParsedVideoTitle {
        val nameWithoutExt = filename.substringBeforeLast('.')
            .replace('.', ' ')
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()

        var extractedYear: String? = null
        val yearMatcher = yearRegex.matcher(nameWithoutExt)
        if (yearMatcher.find()) {
            extractedYear = yearMatcher.group(1)
        }

        // Split words and strip out release tags/noise words
        val tokens = nameWithoutExt.split(Regex("\\s+"))
        val cleanTokens = mutableListOf<String>()

        for (token in tokens) {
            val lower = token.lowercase()
            if (extractedYear != null && token == extractedYear) {
                // Year usually marks end of title
                break
            }
            if (noiseWords.contains(lower) || lower.startsWith("x26") || lower.startsWith("v1") || lower.startsWith("v2")) {
                break
            }
            cleanTokens.add(token)
        }

        val cleanTitle = if (cleanTokens.isNotEmpty()) {
            cleanTokens.joinToString(" ").trim()
        } else {
            nameWithoutExt
        }

        return ParsedVideoTitle(
            title = cleanTitle.ifEmpty { filename },
            year = extractedYear,
            rawName = filename
        )
    }
}
