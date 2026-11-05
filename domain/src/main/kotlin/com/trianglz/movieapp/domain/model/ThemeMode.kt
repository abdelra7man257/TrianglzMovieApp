package com.trianglz.movieapp.domain.model

enum class ThemeMode {
    System,
    Light,
    Dark,
    ;

    fun next(): ThemeMode = entries[(ordinal + 1) % entries.size]
}
