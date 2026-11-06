package com.trianglz.movieapp.designsystem.component.common

import java.util.Locale

fun Double.toRatingText(): String = String.format(Locale.ROOT, "%.1f", this)
