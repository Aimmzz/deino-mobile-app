package com.deino.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.datastore.AdzanMode
import com.deino.core.datastore.ThemeMode
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.permission.AppPermission
import com.deino.core.designsystem.permission.rememberPermissionRequest
import com.deino.core.designsystem.theme.DeinoTheme
import org.koin.compose.viewmodel.koinViewModel

private sealed interface ProfileDialog {
    data object Name : ProfileDialog
    data object Tilawah : ProfileDialog
    data object Theme : ProfileDialog
    data object Adzan : ProfileDialog
    data object DeleteData : ProfileDialog
}

@Composable
fun ProfileRoute(onOpenLocation: () -> Unit, viewModel: ProfileViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<ProfileDialog?>(null) }
    var pendingTilawah by remember { mutableStateOf<Int?>(null) }
    val requestForPrayers = rememberPermissionRequest(AppPermission.Notifications) { granted ->
        viewModel.setPrayerReminders(enabled = true, permitted = granted)
    }
    val requestForTilawah = rememberPermissionRequest(AppPermission.Notifications) { granted ->
        viewModel.setTilawahReminder(pendingTilawah, permitted = granted)
    }

    val current = state ?: run {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        return
    }
    ProfileScreen(
        state = current,
        onEditName = { dialog = ProfileDialog.Name },
        onTogglePrayerReminders = { on -> if (on) requestForPrayers() else viewModel.setPrayerReminders(false) },
        onAdzan = { dialog = ProfileDialog.Adzan },
        onTilawah = { dialog = ProfileDialog.Tilawah },
        onLocation = onOpenLocation,
        onTheme = { dialog = ProfileDialog.Theme },
        onDeleteData = { dialog = ProfileDialog.DeleteData },
    )
    when (dialog) {
        ProfileDialog.Name -> NameDialog(
            current = current.name.orEmpty(),
            onSave = {
                viewModel.setName(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        ProfileDialog.Tilawah -> TilawahDialog(
            minute = current.tilawahMinute,
            onSave = { minute ->
                dialog = null
                if (minute == null) {
                    viewModel.setTilawahReminder(null)
                } else {
                    pendingTilawah = minute
                    requestForTilawah()
                }
            },
            onDismiss = { dialog = null },
        )
        ProfileDialog.Theme -> ThemeDialog(
            current = current.themeMode,
            onSelect = {
                viewModel.setTheme(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        ProfileDialog.Adzan -> AdzanDialog(
            current = current.adzanMode,
            onSelect = {
                viewModel.setAdzanMode(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        ProfileDialog.DeleteData -> DeleteDataDialog(
            streakDays = current.streakDays,
            onConfirm = {
                viewModel.deleteAllData()
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

@Composable
internal fun ProfileScreen(
    state: ProfileUiState,
    onEditName: () -> Unit,
    onTogglePrayerReminders: (Boolean) -> Unit,
    onAdzan: () -> Unit,
    onTilawah: () -> Unit,
    onLocation: () -> Unit,
    onTheme: () -> Unit,
    onDeleteData: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier.size(76.dp).clip(MaterialTheme.shapes.large).background(colors.primaryContainer),
                Alignment.BottomCenter,
            ) {
                DeinoMascot(MascotPose.Normal, modifier = Modifier.size(68.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    state.name ?: "Ketuk untuk isi nama",
                    style = if (state.name != null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (state.name != null) colors.onSurface else colors.primary,
                    modifier = Modifier.clickable(onClick = onEditName),
                )
                state.locationName?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
                Text(
                    "Level ${state.level.number}, ${state.level.title}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSecondaryContainer,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .background(colors.secondaryContainer, RoundedCornerShape(percent = 50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(DeinoIcons.Flame, DeinoTheme.colors.streak, "${state.streakDays}", "hari streak", Modifier.weight(1f))
            StatCard(DeinoIcons.Star, colors.secondary, "${state.weekXp}", "XP minggu ini", Modifier.weight(1f))
            StatCard(DeinoIcons.Quran, colors.primary, "${state.juzRead}", "juz dibaca", Modifier.weight(1f))
        }

        SectionTitle("Pengaturan")
        if (state.notificationDenied) {
            Text(
                "Notifikasi Deino diblokir. Izinkan notifikasi di Pengaturan HP agar pengingat bisa muncul.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSecondaryContainer,
                modifier = Modifier.fillMaxWidth().background(colors.secondaryContainer, MaterialTheme.shapes.large).padding(14.dp),
            )
        }
        SettingsGroup {
            SettingRow(DeinoIcons.Bell, "Pengingat sholat", onClick = { onTogglePrayerReminders(!state.prayerRemindersOn) }) {
                Switch(checked = state.prayerRemindersOn, onCheckedChange = onTogglePrayerReminders)
            }
            if (state.prayerRemindersOn) {
                Divider()
                SettingRow(DeinoIcons.Speaker, "Suara adzan", onClick = onAdzan) {
                    ValueWithChevron(state.adzanMode.label())
                }
            }
            Divider()
            SettingRow(DeinoIcons.Clock, "Pengingat tilawah", onClick = onTilawah) {
                ValueWithChevron(state.tilawahMinute?.let(::formatMinute) ?: "Mati")
            }
            Divider()
            SettingRow(DeinoIcons.Pin, "Lokasi", onClick = onLocation) {
                ValueWithChevron(state.locationName ?: "Belum dipilih")
            }
            Divider()
            SettingRow(DeinoIcons.Moon, "Tema", onClick = onTheme) {
                ValueWithChevron(state.themeMode.label())
            }
        }

        SectionTitle("Akun dan data")
        SettingsGroup {
            SettingRow(DeinoIcons.Cloud, "Masuk dan sinkron", onClick = null) {
                Text(
                    "Segera hadir",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onTertiaryContainer,
                    modifier = Modifier
                        .background(colors.tertiaryContainer, RoundedCornerShape(percent = 50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Divider()
            SettingRow(DeinoIcons.Trash, "Hapus data saya", onClick = onDeleteData, tint = colors.error) {}
        }
        Text(
            "Semua catatan ibadah tersimpan di HP ini saja.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        // Wajib menurut lisensi CC BY 4.0 audio adzan (lihat core/prayer/AUDIO_CREDITS.md).
        Text(
            "Suara adzan: rekaman Ahmed Khalaf, lisensi CC BY 4.0.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatCard(icon: ImageVector, tint: Color, value: String, label: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column { content() }
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)?,
    tint: Color = MaterialTheme.colorScheme.primary,
    trailing: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (tint == MaterialTheme.colorScheme.error) tint else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
private fun ValueWithChevron(value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Icon(DeinoIcons.ArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
    }
}

internal fun AdzanMode.label(): String = when (this) {
    AdzanMode.FULL -> "Adzan penuh"
    AdzanMode.TAKBIR -> "Takbir saja"
    AdzanMode.OFF -> "Mati"
}

internal fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "Ikut sistem"
    ThemeMode.LIGHT -> "Terang"
    ThemeMode.DARK -> "Gelap"
}

/** "05.30". */
internal fun formatMinute(minute: Int): String =
    "${(minute / 60).toString().padStart(2, '0')}.${(minute % 60).toString().padStart(2, '0')}"
