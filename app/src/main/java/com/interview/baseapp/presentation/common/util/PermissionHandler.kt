package com.interview.baseapp.presentation.common.util

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.interview.baseapp.presentation.common.components.PermissionDialog
import com.interview.baseapp.util.PermissionUtil

/**
 * Composable helper to handle single permission request with rationale dialog.
 *
 * Usage:
 * ```
 * val cameraPermission = rememberPermissionHandler(
 *     permission = Manifest.permission.CAMERA,
 *     rationaleTitle = "Camera Required",
 *     rationaleMessage = "We need camera access to take photos.",
 *     onGranted = { /* do something */ },
 *     onDenied = { /* show message */ }
 * )
 *
 * Button(onClick = { cameraPermission.launch() }) { Text("Take Photo") }
 * ```
 */
class PermissionHandler(
    val launch: () -> Unit
)

@Composable
fun rememberPermissionHandler(
    permission: String,
    rationaleTitle: String,
    rationaleMessage: String,
    onGranted: () -> Unit,
    onDenied: () -> Unit = {}
): PermissionHandler {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onGranted()
        } else {
            onDenied()
        }
    }

    if (showRationale) {
        PermissionDialog(
            title = rationaleTitle,
            message = rationaleMessage,
            onConfirm = {
                showRationale = false
                launcher.launch(permission)
            },
            onDismiss = {
                showRationale = false
                onDenied()
            }
        )
    }

    return remember {
        PermissionHandler(
            launch = {
                if (PermissionUtil.hasPermission(context, permission)) {
                    onGranted()
                } else {
                    launcher.launch(permission)
                }
            }
        )
    }
}

/**
 * Composable helper for multiple permissions at once.
 */
@Composable
fun rememberMultiplePermissionsHandler(
    permissions: List<String>,
    rationaleTitle: String,
    rationaleMessage: String,
    onAllGranted: () -> Unit,
    onDenied: (List<String>) -> Unit = {}
): PermissionHandler {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val denied = results.filter { !it.value }.keys.toList()
        if (denied.isEmpty()) {
            onAllGranted()
        } else {
            onDenied(denied)
        }
    }

    if (showRationale) {
        PermissionDialog(
            title = rationaleTitle,
            message = rationaleMessage,
            onConfirm = {
                showRationale = false
                launcher.launch(permissions.toTypedArray())
            },
            onDismiss = {
                showRationale = false
                onDenied(permissions)
            }
        )
    }

    return remember {
        PermissionHandler(
            launch = {
                if (PermissionUtil.hasPermissions(context, permissions)) {
                    onAllGranted()
                } else {
                    launcher.launch(permissions.toTypedArray())
                }
            }
        )
    }
}
