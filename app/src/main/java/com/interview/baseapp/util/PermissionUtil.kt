package com.interview.baseapp.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Utility for permission checks.
 * The actual permission request is done in Compose via
 * rememberLauncherForActivityResult + ActivityResultContracts.RequestPermission
 */
object PermissionUtil {

    fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun hasPermissions(context: Context, permissions: List<String>): Boolean =
        permissions.all { hasPermission(context, it) }

    /** Opens app settings so the user can manually grant permissions */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
