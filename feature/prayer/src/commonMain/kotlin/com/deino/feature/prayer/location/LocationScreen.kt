package com.deino.feature.prayer.location

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.datastore.PrayerLocation
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.permission.AppPermission
import com.deino.core.designsystem.permission.rememberPermissionRequest
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LocationRoute(onBack: () -> Unit, onSaved: () -> Unit, viewModel: LocationViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.saved.collect { onSaved() } }
    val requestLocation = rememberPermissionRequest(AppPermission.Location, viewModel::useMyLocation)
    LocationScreen(
        state = state,
        onBack = onBack,
        onUseMyLocation = requestLocation,
        onQueryChange = viewModel::onQueryChange,
        onSelect = viewModel::onSelect,
        onSave = viewModel::save,
    )
}

/** Figma "Onboarding 2 · Lokasi": cari kab/kota untuk jadwal sholat. */
@Composable
internal fun LocationScreen(
    state: LocationUiState,
    onBack: () -> Unit,
    onUseMyLocation: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelect: (PrayerLocation) -> Unit,
    onSave: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
        }
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kamu tinggal di mana?", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(
                "Jadwal sholat mengikuti kab/kota yang kamu pilih.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            if (state.canLocate) {
                DeinoButton(
                    text = if (state.locateStatus == LocateStatus.Locating) "Mencari lokasimu..." else "Gunakan lokasiku",
                    onClick = onUseMyLocation,
                    style = DeinoButtonStyle.Outline,
                    enabled = state.locateStatus != LocateStatus.Locating,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
                LocateStatusText(state.locateStatus)
                Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text(
                        "atau cari manual",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    HorizontalDivider(Modifier.weight(1f))
                }
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Cari kab/kota, contoh: Kediri") },
                leadingIcon = { Icon(DeinoIcons.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = colors.surfaceContainerLowest,
                    focusedContainerColor = colors.surfaceContainerLowest,
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }

        val current = state.selected?.takeIf { selected -> state.results.none { it.id == selected.id } }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (current != null && state.query.isBlank()) {
                item(key = "current") { LocationOption(current, selected = true, onClick = {}) }
            }
            items(state.results, key = { it.id }) { location ->
                LocationOption(location, selected = location.id == state.selected?.id, onClick = { onSelect(location) })
            }
            item(key = "status") { SearchStatusText(state) }
        }

        Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Lokasi hanya dipakai untuk jadwal sholat dan tetap tersimpan di HP-mu.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerHigh, MaterialTheme.shapes.medium)
                    .padding(14.dp),
            )
            DeinoButton(
                text = "Simpan lokasi",
                onClick = onSave,
                enabled = state.selected != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LocationOption(location: PrayerLocation, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLowest,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(location.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                location.province?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
            if (selected) {
                Box(Modifier.size(26.dp).background(colors.primary, CircleShape), Alignment.Center) {
                    Icon(DeinoIcons.Check, contentDescription = "Dipilih", tint = colors.onPrimary, modifier = Modifier.size(16.dp))
                }
            } else {
                Box(Modifier.size(24.dp).border(2.dp, colors.outline, CircleShape))
            }
        }
    }
}

@Composable
private fun LocateStatusText(status: LocateStatus) {
    val text = when (status) {
        LocateStatus.Idle, LocateStatus.Locating -> return
        LocateStatus.Found -> "Lokasimu ditemukan. Periksa lalu simpan."
        LocateStatus.PermissionDenied -> "Izin lokasi tidak diberikan. Cari kab/kota secara manual saja."
        LocateStatus.LocationOff -> "Lokasi HP sedang mati. Nyalakan lokasi lalu coba lagi."
        LocateStatus.NotRecognized -> "Kab/kota tempatmu belum dikenali. Cari secara manual saja."
        LocateStatus.Offline -> "Butuh internet untuk mencari lokasimu."
        LocateStatus.Failed -> "Lokasimu belum bisa ditemukan. Coba lagi atau cari manual."
    }
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = if (status == LocateStatus.Found) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SearchStatusText(state: LocationUiState) {
    val text = when (state.status) {
        SearchStatus.Idle -> if (state.query.isNotBlank()) "Ketik minimal 3 huruf." else null
        SearchStatus.Searching -> null
        SearchStatus.Done -> if (state.results.isEmpty()) "Kab/kota \"${state.query.trim()}\" tidak ditemukan." else null
        SearchStatus.Offline -> "Pencarian butuh internet. Sambungkan HP lalu coba lagi."
        SearchStatus.Failed -> "Pencarian sedang bermasalah. Coba lagi sebentar lagi."
    }
    Box(Modifier.fillMaxWidth().padding(top = 8.dp), Alignment.Center) {
        if (state.status == SearchStatus.Searching) {
            CircularProgressIndicator(Modifier.size(28.dp))
        } else if (text != null) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
