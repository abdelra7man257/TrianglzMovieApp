package com.trianglz.movieapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie_details")
data class MovieDetailEntity(
    @PrimaryKey val id: Int,
    val language: String,
    val title: String,
    val tagline: String?,
    val overview: String,
    val genresJson: String,
    val runtimeMinutes: Int?,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseYear: Int?,
    val rating: Double,
)
