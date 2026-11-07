package com.trianglz.movieapp.data.mapper

import com.trianglz.movieapp.data.local.entity.RecentSearchEntity

internal fun String.toRecentSearchEntity(searchedAt: Long): RecentSearchEntity =
    RecentSearchEntity(term = this, searchedAt = searchedAt)
