package com.trianglz.movieapp.designsystem.component

import java.util.Locale

val Double.formatRating: String get() = String.format(Locale.ROOT, "%.1f", this)
