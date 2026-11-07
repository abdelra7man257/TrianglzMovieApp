package com.trianglz.movieapp.data.local

// The backslash is the ESCAPE character declared in the LIKE queries of the DAOs.
internal fun String.toLikeContainsPattern(): String {
    val escaped = replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
    return "%$escaped%"
}
