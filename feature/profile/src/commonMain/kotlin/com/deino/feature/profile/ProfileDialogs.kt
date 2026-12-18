package com.deino.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.deino.core.datastore.AdzanMode
import com.deino.core.datastore.ThemeMode
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.icon.DeinoIcons

@Composable
internal fun NameDialog(current: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nama panggilan") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= MAX_NAME) name = it },
                singleLine = true,
                placeholder = { Text("Contoh: Aisyah") },
            )
        },
        confirmButton = { TextButton(onClick = { onSave(name) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}

private const val MAX_NAME = 24
private const val DEFAULT_TILAWAH_MINUTE = 5 * 60 + 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TilawahDialog(minute: Int?, onSave: (Int?) -> Unit, onDismiss: () -> Unit) {
    val start = minute ?: DEFAULT_TILAWAH_MINUTE
    val picker = rememberTimePickerState(initialHour = start / 60, initialMinute = start % 60, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengingat tilawah") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Deino mengingatkan untuk membaca Al-Qur'an setiap hari pada jam ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                TimePicker(state = picker)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(picker.hour * 60 + picker.minute) }) { Text("Simpan") } },
        dismissButton = {
            if (minute != null) {
                TextButton(onClick = { onSave(null) }) { Text("Matikan", color = MaterialTheme.colorScheme.error) }
            } else {
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        },
    )
}

@Composable
internal fun AdzanDialog(current: AdzanMode, onSelect: (AdzanMode) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Suara adzan") },
        text = {
            Column {
                AdzanMode.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(mode) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == current, onClick = { onSelect(mode) })
                        Column {
                            Text(mode.label(), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                mode.hint(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}

private fun AdzanMode.hint(): String = when (this) {
    AdzanMode.FULL -> "Adzan lengkap, sekitar 2 menit"
    AdzanMode.TAKBIR -> "Allahu Akbar 2x, sekitar 10 detik"
    AdzanMode.OFF -> "Bunyi notifikasi biasa"
}

@Composable
internal fun ThemeDialog(current: ThemeMode, onSelect: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tema") },
        text = {
            Column {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(mode) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == current, onClick = { onSelect(mode) })
                        Text(mode.label(), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } },
    )
}

/** Figma "Profil · Dialog hapus data". */
@Composable
internal fun DeleteDataDialog(streakDays: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.surface) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(56.dp).background(colors.errorContainer, CircleShape), Alignment.Center) {
                    Icon(DeinoIcons.Trash, contentDescription = null, tint = colors.error)
                }
                Text("Hapus semua data?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text(
                    buildString {
                        append("Catatan ibadah")
                        if (streakDays > 0) append(", streak $streakDays hari")
                        append(", target, badge, bookmark, dan lokasi di HP ini akan hilang. Ini tidak bisa dibatalkan.")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                DeinoButton(
                    text = "Hapus data",
                    onClick = onConfirm,
                    style = DeinoButtonStyle.Danger,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                DeinoButton(text = "Batal, simpan", onClick = onDismiss, style = DeinoButtonStyle.Outline, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
