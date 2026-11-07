package com.trianglz.movieapp.root.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.trianglz.movieapp.common.permission.AppPermissions

private enum class PermissionStatus { Checking, Granted, Denied, DeniedPermanently }

@Composable
fun RequestAppPermissions(onGranted: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val currentOnGranted by rememberUpdatedState(onGranted)
    var status by remember { mutableStateOf(PermissionStatus.Checking) }

    val requiredPermissionsLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            status = requiredPermissionsStatus(context, activity)
        }
    val requestRequiredPermissions = {
        requiredPermissionsLauncher.launch(AppPermissions.missingRequired(context).toTypedArray())
    }

    LaunchedEffect(Unit) {
        if (AppPermissions.missingRequired(context).isEmpty()) {
            status = PermissionStatus.Granted
        } else {
            requestRequiredPermissions()
        }
    }

    // The user may grant the permission in the system settings and come back.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (status.isDenied && AppPermissions.missingRequired(context).isEmpty()) {
            status = PermissionStatus.Granted
        }
    }

    LaunchedEffect(status) {
        if (status == PermissionStatus.Granted) currentOnGranted()
    }
    RequestOptionalPermissions(isEnabled = status == PermissionStatus.Granted)

    if (status.isDenied) {
        PermissionNeededScreen(
            isSettingsRequired = status == PermissionStatus.DeniedPermanently,
            onActionClick = {
                if (status ==
                    PermissionStatus.DeniedPermanently
                ) {
                    context.openAppSettings()
                } else {
                    requestRequiredPermissions()
                }
            },
        )
    }
}

@Composable
private fun RequestOptionalPermissions(isEnabled: Boolean) {
    val context = LocalContext.current
    var hasAsked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}

    LaunchedEffect(isEnabled) {
        val missing = AppPermissions.missingOptional(context)
        if (isEnabled && missing.isNotEmpty() && !hasAsked) {
            hasAsked = true
            launcher.launch(missing.toTypedArray())
        }
    }
}

private val PermissionStatus.isDenied: Boolean
    get() = this == PermissionStatus.Denied || this == PermissionStatus.DeniedPermanently

private fun requiredPermissionsStatus(
    context: Context,
    activity: Activity?,
): PermissionStatus =
    when {
        AppPermissions.missingRequired(context).isEmpty() -> PermissionStatus.Granted
        activity != null && AppPermissions.canAskForRequiredAgain(activity) -> PermissionStatus.Denied
        else -> PermissionStatus.DeniedPermanently
    }

private fun Context.openAppSettings() {
    val intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}
