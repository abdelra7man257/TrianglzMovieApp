package com.trianglz.movieapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "movies", indices = [Index("language")])
data class MovieEntity(
    @PrimaryKey val id: Int,
    val language: String,
    val position: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseYear: Int?,
    val rating: Double,
)
