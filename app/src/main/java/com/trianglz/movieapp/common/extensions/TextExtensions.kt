package com.trianglz.movieapp.common.extensions

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

fun String.withEmphasis(
    part: String,
    style: SpanStyle,
): AnnotatedString =
    buildAnnotatedString {
        val start = lastIndexOf(part)
        if (start < 0) {
            append(this@withEmphasis)
        } else {
            append(substring(0, start))
            withStyle(style) { append(part) }
            append(substring(start + part.length))
        }
    }
