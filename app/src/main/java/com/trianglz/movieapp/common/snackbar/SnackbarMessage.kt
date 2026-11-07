package com.trianglz.movieapp.common.snackbar

import androidx.annotation.StringRes
import com.trianglz.movieapp.designsystem.component.feedback.SnackbarType

data class SnackbarMessage(
    @StringRes val messageRes: Int,
    val type: SnackbarType,
    @StringRes val actionLabelRes: Int? = null,
    val onActionClick: (() -> Unit)? = null,
    val dismissesAutomatically: Boolean = false,
)
