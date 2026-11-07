package com.trianglz.movieapp.common.permission

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.trianglz.movieapp.BuildConfig
import com.trianglz.movieapp.data.remote.client.ApiSource

object AppPermissions {
    private const val LOCAL_NETWORK = "android.permission.ACCESS_LOCAL_NETWORK"
    private const val MIN_SDK_WITH_LOCAL_NETWORK_PERMISSION = 37

    fun required(): List<String> {
        val usesLocalApi = ApiSource.valueOf(BuildConfig.API_SOURCE) == ApiSource.CUSTOM_TRIANGLZ_API
        return if (usesLocalApi && Build.VERSION.SDK_INT >= MIN_SDK_WITH_LOCAL_NETWORK_PERMISSION) {
            listOf(LOCAL_NETWORK)
        } else {
            emptyList()
        }
    }

    fun optional(): List<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }

    fun missingRequired(context: Context): List<String> = required().filterNot { isGranted(context, it) }

    fun missingOptional(context: Context): List<String> = optional().filterNot { isGranted(context, it) }

    fun canAskForRequiredAgain(activity: Activity): Boolean =
        required().any { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }

    private fun isGranted(
        context: Context,
        permission: String,
    ): Boolean = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
