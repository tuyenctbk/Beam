package com.example.beam.data.model

data class MovieMetadata(
    val id: Int = 0,
    val title: String = "",
    val originalTitle: String = "",
    val overview: String = "",
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val rating: Double = 0.0,
    val voteCount: Int = 0,
    val releaseDate: String = "",
    val genres: List<String> = emptyList(),
    val cast: List<String> = emptyList(),
    val isFetchedFromTmdb: Boolean = false
) {
    val formattedRating: String
        get() = if (rating > 0.0) String.format(java.util.Locale.US, "★ %.1f/10 (%d votes)", rating, voteCount) else "Unrated"

    val releaseYear: String
        get() = if (releaseDate.length >= 4) releaseDate.substring(0, 4) else "N/A"
}

data class SubtitleItem(
    val id: String = "",
    val language: String = "English",
    val langCode: String = "en",
    val title: String = "",
    val downloadUrl: String = "",
    val rating: Double = 0.0,
    val isHd: Boolean = true
)
