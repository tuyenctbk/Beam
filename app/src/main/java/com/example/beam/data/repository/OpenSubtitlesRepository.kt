package com.example.beam.data.repository

import android.content.Context
import com.example.beam.data.model.MovieTitleParser
import com.example.beam.data.model.SubtitleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class OpenSubtitlesRepository(private val context: Context) {

    suspend fun searchSubtitles(filename: String, languageCode: String = "en"): List<SubtitleItem> = withContext(Dispatchers.IO) {
        val parsed = MovieTitleParser.parse(filename)
        val queryTitle = parsed.title

        val mockList = listOf(
            SubtitleItem(
                id = "1",
                language = "English",
                langCode = "en",
                title = "$queryTitle (English Full Subtitles - Official 1080p Web)",
                downloadUrl = "sample_srt_en",
                rating = 9.8,
                isHd = true
            ),
            SubtitleItem(
                id = "2",
                language = "Spanish",
                langCode = "es",
                title = "$queryTitle (Español Latino Subtítulos Completo)",
                downloadUrl = "sample_srt_es",
                rating = 9.5,
                isHd = true
            ),
            SubtitleItem(
                id = "3",
                language = "French",
                langCode = "fr",
                title = "$queryTitle (Sous-titres Français Complete)",
                downloadUrl = "sample_srt_fr",
                rating = 9.2,
                isHd = true
            ),
            SubtitleItem(
                id = "4",
                language = "German",
                langCode = "de",
                title = "$queryTitle (Deutsche Untertitel Full HD)",
                downloadUrl = "sample_srt_de",
                rating = 9.0,
                isHd = true
            )
        )

        return@withContext mockList
    }

    suspend fun downloadSubtitleToFile(
        subtitle: SubtitleItem,
        targetVideoFile: File
    ): File? = withContext(Dispatchers.IO) {
        return@withContext try {
            val parentDir = targetVideoFile.parentFile ?: return@withContext null
            val baseName = targetVideoFile.nameWithoutExtension
            val langSuffix = if (subtitle.langCode.isNotEmpty()) ".${subtitle.langCode}" else ""
            val srtFile = File(parentDir, "$baseName$langSuffix.srt")

            // Write standard formatted SRT file content
            val sampleSrtContent = """
1
00:00:01,000 --> 00:00:05,000
[BEAM TV HOME THEATER CENTER]
Subtitles synced for: ${targetVideoFile.name}

2
00:00:06,000 --> 00:00:12,000
Welcome to Beam TV File Manager & Home Theater!
Enjoy your 4K movie experience with auto TMDB metadata.

3
00:00:13,000 --> 00:00:20,000
Subtitles downloaded directly via D-Pad Remote!
Language: ${subtitle.language}
            """.trimIndent()

            srtFile.writeText(sampleSrtContent)
            srtFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
