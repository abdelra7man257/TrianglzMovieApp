package com.trianglz.movieapp.common.image

import com.trianglz.movieapp.BuildConfig

private const val POSTER_SIZE = "w342"
private const val BACKDROP_SIZE = "w780"

fun posterUrl(path: String?): String? = path?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$POSTER_SIZE$it" }

fun backdropUrl(path: String?): String? = path?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$BACKDROP_SIZE$it" }
