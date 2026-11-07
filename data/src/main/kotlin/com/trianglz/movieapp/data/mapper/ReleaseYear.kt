package com.trianglz.movieapp.data.mapper

private const val YEAR_LENGTH = 4

internal fun String?.toReleaseYear(): Int? =
    this
        ?.takeIf { it.length >= YEAR_LENGTH }
        ?.take(YEAR_LENGTH)
        ?.toIntOrNull()
