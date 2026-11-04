package com.trianglz.movieapp.locale

import com.trianglz.movieapp.domain.language.LanguageProvider
import java.util.Locale

class SystemLanguageProvider : LanguageProvider {
    override fun currentLanguageTag(): String =
        Locale.getDefault().toLanguageTag().takeIf { it != UNDEFINED_TAG } ?: DEFAULT_TAG

    private companion object {
        const val UNDEFINED_TAG = "und"
        const val DEFAULT_TAG = "en-US"
    }
}
