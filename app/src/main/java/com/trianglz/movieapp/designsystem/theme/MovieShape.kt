package com.trianglz.movieapp.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object MovieShape {
    val xs = RoundedCornerShape(6.dp)
    val sm = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(10.dp)
    val poster = RoundedCornerShape(12.dp)
    val lg = RoundedCornerShape(14.dp)
    val xl = RoundedCornerShape(16.dp)
    val xxl = RoundedCornerShape(20.dp)
    val full = CircleShape
}

internal val MovieMaterialShapes =
    Shapes(
        extraSmall = MovieShape.xs,
        small = MovieShape.sm,
        medium = MovieShape.poster,
        large = MovieShape.xl,
        extraLarge = MovieShape.xxl,
    )
