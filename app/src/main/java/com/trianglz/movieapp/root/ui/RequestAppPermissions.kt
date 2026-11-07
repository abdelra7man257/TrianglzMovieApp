package com.trianglz.movieapp.root.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.data.remote.client.ApiSource

private const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
private const val MIN_SDK_WITH_LOCAL_NETWORK_PERMISSION = 37

@Composable
fun RequestAppPermissions() {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}
    LaunchedEffect(Unit) {
        val missing =
            requiredPermissions().filter {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }
        if (missing.isNotEmpty()) launcher.launch(missing.toTypedArray())
    }
}

private fun requiredPermissions(): List<String> =
    buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        // Only the backend flavor talks to a private address (10.0.2.2), which Android 17 gates behind this.
        val usesLocalBackend = ApiSource.valueOf(BuildConfig.API_SOURCE) == ApiSource.CUSTOM_TRIANGLZ_API
        if (usesLocalBackend && Build.VERSION.SDK_INT >= MIN_SDK_WITH_LOCAL_NETWORK_PERMISSION) {
            add(LOCAL_NETWORK_PERMISSION)
        }
    }
