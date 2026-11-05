package com.trianglz.movieapp.designsystem.component.common

import java.util.Locale

val Double.formatRating: String get() = String.format(Locale.ROOT, "%.1f", this)
