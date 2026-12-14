package com.deino.core.designsystem.permission

import androidx.compose.runtime.Composable

enum class AppPermission { Location, Notifications }

/**
 * Fungsi untuk meminta izin [permission]; [onResult] menerima true bila diizinkan.
 * Izin yang sudah diberikan langsung dijawab tanpa dialog.
 */
@Composable
expect fun rememberPermissionRequest(permission: AppPermission, onResult: (Boolean) -> Unit): () -> Unit
