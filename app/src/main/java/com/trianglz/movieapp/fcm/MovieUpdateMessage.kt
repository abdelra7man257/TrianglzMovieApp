package com.trianglz.movieapp.fcm

import com.trianglz.movieapp.domain.model.Movie

private const val KEY_MOVIE_ID = "movie_id"
private const val KEY_TITLE = "title"
private const val KEY_OVERVIEW = "overview"
private const val KEY_POSTER_PATH = "poster_path"
private const val KEY_RELEASE_YEAR = "release_year"
private const val KEY_RATING = "vote_average"
private const val MAX_RATING = 10.0

fun Map<String, String>.toMovie(): Movie? {
    val id = get(KEY_MOVIE_ID)?.trim()?.toIntOrNull()?.takeIf { it > 0 } ?: return null
    return Movie(
        id = id,
        title = get(KEY_TITLE)?.takeIf { it.isNotBlank() } ?: "",
        overview = get(KEY_OVERVIEW) ?: "",
        posterPath = get(KEY_POSTER_PATH)?.takeIf { it.isNotBlank() },
        releaseYear = get(KEY_RELEASE_YEAR)?.trim()?.toIntOrNull(),
        rating = get(KEY_RATING)?.toDoubleOrNull()?.takeIf { it in 0.0..MAX_RATING } ?: 0.0,
    )
}

fun Movie.toPayload(): Map<String, String> =
    buildMap {
        put(KEY_MOVIE_ID, id.toString())
        put(KEY_TITLE, title)
        put(KEY_OVERVIEW, overview)
        put(KEY_RATING, rating.toString())
        posterPath?.let { put(KEY_POSTER_PATH, it) }
        releaseYear?.let { put(KEY_RELEASE_YEAR, it.toString()) }
    }
