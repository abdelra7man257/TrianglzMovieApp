package com.trianglz.movieapp.domain.settings

enum class AppLanguage(
    val tag: String,
) {
    English("en"),
    Arabic("ar"),
    ;

    fun other(): AppLanguage = if (this == English) Arabic else English

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: English
    }
}
