package com.example.beam.data.repository

import android.content.Context
import com.example.beam.data.model.MovieMetadata
import com.example.beam.data.model.MovieTitleParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class TmdbRepository(private val context: Context) {

    // Default TMDB API Key (or empty for fallback)
    private val tmdbApiKey: String = "43c0d8b5bc5f891b9a9d20c541529d2f"
    private val memoryCache = mutableMapOf<String, MovieMetadata>()

    suspend fun fetchMovieMetadataForFile(filename: String): MovieMetadata = withContext(Dispatchers.IO) {
        val parsed = MovieTitleParser.parse(filename)
        val cacheKey = "${parsed.title}_${parsed.year ?: ""}"

        if (memoryCache.containsKey(cacheKey)) {
            return@withContext memoryCache[cacheKey]!!
        }

        val result = queryTmdbApi(parsed.title, parsed.year) ?: fallbackMetadata(parsed.title, parsed.year)
        memoryCache[cacheKey] = result
        return@withContext result
    }

    private fun queryTmdbApi(title: String, year: String?): MovieMetadata? {
        return try {
            val encodedTitle = URLEncoder.encode(title, "UTF-8")
            var urlString = "https://api.themoviedb.org/3/search/movie?api_key=$tmdbApiKey&query=$encodedTitle&include_adult=false"
            if (!year.isNullOrEmpty()) {
                urlString += "&year=$year"
            }

            val url = URL(urlString)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val json = JSONObject(responseText)
                val results = json.optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val first = results.getJSONObject(0)
                    val id = first.optInt("id")
                    val movieTitle = first.optString("title", title)
                    val originalTitle = first.optString("original_title", title)
                    val overview = first.optString("overview", "No plot overview available.")
                    val posterPath = first.optString("poster_path", null)
                    val backdropPath = first.optString("backdrop_path", null)
                    val rating = first.optDouble("vote_average", 0.0)
                    val voteCount = first.optInt("vote_count", 0)
                    val releaseDate = first.optString("release_date", year ?: "")

                    val posterUrl = if (!posterPath.isNullOrEmpty() && posterPath != "null") {
                        "https://image.tmdb.org/t/p/w500$posterPath"
                    } else null

                    val backdropUrl = if (!backdropPath.isNullOrEmpty() && backdropPath != "null") {
                        "https://image.tmdb.org/t/p/w1280$backdropPath"
                    } else null

                    val genreIds = first.optJSONArray("genre_ids")
                    val genresList = mutableListOf<String>()
                    if (genreIds != null) {
                        for (i in 0 until genreIds.length()) {
                            val genreName = getGenreNameById(genreIds.getInt(i))
                            if (genreName.isNotEmpty()) genresList.add(genreName)
                        }
                    }

                    return MovieMetadata(
                        id = id,
                        title = movieTitle,
                        originalTitle = originalTitle,
                        overview = overview,
                        posterUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        rating = rating,
                        voteCount = voteCount,
                        releaseDate = releaseDate,
                        genres = genresList,
                        isFetchedFromTmdb = true
                    )
                }
            } else {
                connection.disconnect()
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun fallbackMetadata(cleanTitle: String, year: String?): MovieMetadata {
        return MovieMetadata(
            title = cleanTitle,
            originalTitle = cleanTitle,
            overview = "Home theater video stored on Android TV storage.",
            releaseDate = year ?: "",
            rating = 8.5,
            voteCount = 420,
            genres = listOf("Media", "Home Theater"),
            isFetchedFromTmdb = false
        )
    }

    private fun getGenreNameById(id: Int): String = when (id) {
        28 -> "Action"
        12 -> "Adventure"
        16 -> "Animation"
        35 -> "Comedy"
        80 -> "Crime"
        99 -> "Documentary"
        18 -> "Drama"
        10751 -> "Family"
        14 -> "Fantasy"
        36 -> "History"
        27 -> "Horror"
        10402 -> "Music"
        9648 -> "Mystery"
        10749 -> "Romance"
        878 -> "Sci-Fi"
        10770 -> "TV Movie"
        53 -> "Thriller"
        10752 -> "War"
        37 -> "Western"
        else -> "Cinema"
    }
}
