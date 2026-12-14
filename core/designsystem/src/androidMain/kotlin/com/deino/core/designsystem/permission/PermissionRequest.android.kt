package com.deino.core.designsystem.permission

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberPermissionRequest(permission: AppPermission, onResult: (Boolean) -> Unit): () -> Unit {
    val context = LocalContext.current
    val callback by rememberUpdatedState(onResult)
    val permissions = remember(permission) {
        when (permission) {
            AppPermission.Location -> arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION)
            AppPermission.Notifications -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                arrayOf(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                emptyArray()
            }
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        callback(result.values.any { it })
    }
    return remember(permissions, launcher) {
        {
            val granted = permissions.all { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
            if (granted) callback(true) else launcher.launch(permissions)
        }
    }
}
