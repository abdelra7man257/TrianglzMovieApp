package com.trianglz.movieapp.common.extensions

import com.trianglz.movieapp.BuildConfig

private const val POSTER_SIZE = "w342"
private const val BACKDROP_SIZE = "w780"

fun String?.toPosterUrl(): String? = this?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$POSTER_SIZE$it" }

fun String?.toBackdropUrl(): String? = this?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$BACKDROP_SIZE$it" }
