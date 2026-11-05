package com.trianglz.movieapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trending")
data class TrendingEntity(
    @PrimaryKey val id: Int,
    val rank: Int,
    val title: String,
    val backdropPath: String?,
    val posterPath: String?,
    val releaseYear: Int?,
    val rating: Double,
    val genreName: String?,
)
