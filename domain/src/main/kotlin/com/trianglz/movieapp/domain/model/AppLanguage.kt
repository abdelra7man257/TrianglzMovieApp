package com.trianglz.movieapp.domain.model

enum class AppLanguage(
    val tag: String,
) {
    ENGLISH("en"),
    ARABIC("ar"),
    ;

    fun other(): AppLanguage = if (this == ENGLISH) ARABIC else ENGLISH

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}
