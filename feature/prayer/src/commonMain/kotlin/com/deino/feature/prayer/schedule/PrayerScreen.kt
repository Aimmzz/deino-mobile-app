package com.deino.feature.prayer.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.datastore.PrayerLocation
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.prayer.domain.Prayer
import com.deino.core.designsystem.permission.AppPermission
import com.deino.core.designsystem.permission.rememberPermissionRequest
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PrayerRoute(onChangeLocation: () -> Unit, viewModel: PrayerViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingReminder by remember { mutableStateOf<Prayer?>(null) }
    val requestNotifications = rememberPermissionRequest(AppPermission.Notifications) { granted ->
        pendingReminder?.let { viewModel.setReminder(it, enabled = true, notificationsAllowed = granted) }
        pendingReminder = null
    }
    PrayerScreen(
        state = state,
        onTogglePrayed = viewModel::togglePrayed,
        onToggleReminder = { prayer, enabled ->
            if (enabled) {
                pendingReminder = prayer
                requestNotifications()
            } else {
                viewModel.setReminder(prayer, enabled = false)
            }
        },
        onAllowExactAlarm = viewModel::openExactAlarmSettings,
        onDismissNotificationDenied = viewModel::dismissNotificationDenied,
        onRetry = viewModel::retry,
        onChangeLocation = onChangeLocation,
    )
}

@Composable
internal fun PrayerScreen(
    state: PrayerUiState,
    onTogglePrayed: (Prayer) -> Unit,
    onToggleReminder: (Prayer, Boolean) -> Unit,
    onAllowExactAlarm: () -> Unit,
    onDismissNotificationDenied: () -> Unit,
    onRetry: () -> Unit,
    onChangeLocation: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val location = when (state) {
            is PrayerUiState.Ready -> state.location
            is PrayerUiState.Failed -> state.location
            else -> null
        }
        Header(
            date = (state as? PrayerUiState.Ready)?.schedule?.date?.toLongDate(),
            location = location,
            onChangeLocation = onChangeLocation,
        )
        when (state) {
            PrayerUiState.Loading -> Box(Modifier.fillMaxWidth().padding(top = 80.dp), Alignment.Center) {
                CircularProgressIndicator()
            }
            PrayerUiState.NoLocation -> Message(
                pose = MascotPose.Normal,
                title = "Pilih lokasimu dulu",
                body = "Jadwal sholat mengikuti kab/kota tempat kamu tinggal.",
                action = "Pilih kab/kota",
                onAction = onChangeLocation,
            )
            is PrayerUiState.Failed -> Message(
                pose = MascotPose.Sad,
                title = if (state.offline) "Jadwal butuh internet" else "Jadwal belum bisa dimuat",
                body = if (state.offline) {
                    "Jadwal diunduh sebulan sekali, lalu bisa dibuka tanpa internet. Sambungkan HP lalu coba lagi."
                } else {
                    "Server jadwal sedang bermasalah. Coba lagi sebentar lagi."
                },
                action = "Coba lagi",
                onAction = onRetry,
            )
            is PrayerUiState.Ready -> {
                NextPrayerCard(state)
                ExtraTimes(state)
                if (state.notificationDenied) {
                    Notice(
                        text = "Notifikasi Deino diblokir. Izinkan notifikasi di Pengaturan HP agar pengingat sholat bisa muncul.",
                        action = "Tutup",
                        onAction = onDismissNotificationDenied,
                    )
                } else if (state.reminderMayBeLate) {
                    Notice(
                        text = "Pengingat bisa telat beberapa menit. Izinkan \"Alarm & pengingat\" supaya tepat waktu.",
                        action = "Izinkan",
                        onAction = onAllowExactAlarm,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Prayer.entries.forEach { prayer ->
                        PrayerRow(
                            prayer = prayer,
                            time = state.schedule.timeOf(prayer).toClock(),
                            prayed = prayer in state.prayed,
                            isNext = !state.upcoming.isTomorrow && state.upcoming.prayer == prayer,
                            enabled = state.canMark(prayer),
                            reminder = prayer in state.reminders,
                            onToggle = { onTogglePrayed(prayer) },
                            onToggleReminder = { onToggleReminder(prayer, prayer !in state.reminders) },
                        )
                    }
                }
                Text(
                    "Centang sholat yang sudah dikerjakan. Ketuk lonceng untuk pengingat saat masuk waktu sholat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Header(date: String?, location: PrayerLocation?, onChangeLocation: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Jadwal sholat", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            date?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (location != null) {
            Surface(
                onClick = onChangeLocation,
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(DeinoIcons.Pin, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        location.name.removePrefix("Kota ").removePrefix("Kab. "),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Icon(DeinoIcons.ChevronDown, contentDescription = "Ganti lokasi", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun NextPrayerCard(state: PrayerUiState.Ready) {
    val colors = MaterialTheme.colorScheme
    val upcoming = state.upcoming
    val gradient = Brush.horizontalGradient(
        listOf(colors.tertiaryContainer, colors.secondaryContainer, DeinoTheme.colors.streak.copy(alpha = 0.18f)),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .background(gradient, MaterialTheme.shapes.extraLarge)
            .border(1.dp, colors.outlineVariant, MaterialTheme.shapes.extraLarge)
            .padding(20.dp),
    ) {
        Text(
            "${upcoming.prayer.label}${if (upcoming.isTomorrow) " besok" else ""}, ${upcoming.at.time.toClock()}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(countdown(state.now, upcoming.at), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        // Indeks sholat berikutnya di lengkung; setelah Isya semua sudah lewat.
        val nextIndex = if (upcoming.isTomorrow) Prayer.entries.size else upcoming.prayer.ordinal
        PrayerArc(nextIndex = nextIndex, prayed = state.prayed)
    }
}

/** Lengkung perjalanan matahari dengan lima titik sholat (Figma "Prayer Dot"). */
@Composable
private fun PrayerArc(nextIndex: Int, prayed: Set<Prayer>) {
    val colors = MaterialTheme.colorScheme
    val dot = 32.dp
    val arcHeight = 64.dp
    val labelSpace = 22.dp
    BoxWithConstraints(Modifier.fillMaxWidth().height(dot + arcHeight + labelSpace)) {
        val width = maxWidth
        val baseY = dot / 2 + arcHeight
        fun point(i: Int): Pair<Dp, Dp> {
            val t = 0.08f + i * 0.21f
            return width * t to baseY - arcHeight * sin(PI * t).toFloat()
        }
        val density = LocalDensity.current
        val solid = colors.primary
        val dashed = colors.outline
        Canvas(Modifier.fillMaxSize()) {
            fun Pair<Dp, Dp>.px() = with(density) { Offset(first.toPx(), second.toPx()) }
            drawLine(
                solid.copy(alpha = 0.3f),
                Offset(0f, size.height - labelSpace.toPx() + 4.dp.toPx()),
                Offset(size.width, size.height - labelSpace.toPx() + 4.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            val last = Prayer.entries.size - 1
            for (i in 0 until last) {
                val path = Path().apply {
                    val from = point(i).px()
                    moveTo(from.x, from.y)
                    // Beberapa titik antara agar ruasnya ikut melengkung.
                    for (s in 1..8) {
                        val t = 0.08f + (i + s / 8f) * 0.21f
                        lineTo(width.toPx() * t, (baseY - arcHeight * sin(PI * t).toFloat()).toPx())
                    }
                }
                val done = i < nextIndex
                drawPath(
                    path,
                    color = if (done) solid else dashed,
                    style = Stroke(
                        width = if (done) 4.dp.toPx() else 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = if (done) null else PathEffect.dashPathEffect(floatArrayOf(6f, 10f)),
                    ),
                )
            }
        }
        Prayer.entries.forEachIndexed { i, prayer ->
            val (x, y) = point(i)
            ArcDot(
                state = when {
                    i == nextIndex -> DotState.Next
                    prayer in prayed -> DotState.Done
                    else -> DotState.Open
                },
                modifier = Modifier.offset(x - dot / 2, y - dot / 2).size(dot),
            )
            Text(
                prayer.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp).offset(x - 32.dp, y + dot / 2 + 2.dp),
            )
        }
    }
}

private enum class DotState { Done, Next, Open }

@Composable
private fun ArcDot(state: DotState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier, contentAlignment = Alignment.Center) {
        when (state) {
            DotState.Done -> Box(Modifier.size(28.dp).background(colors.primary, CircleShape), Alignment.Center) {
                Icon(DeinoIcons.Check, null, tint = colors.onPrimary, modifier = Modifier.size(18.dp))
            }
            DotState.Next -> {
                Box(Modifier.size(32.dp).background(colors.secondary.copy(alpha = 0.3f), CircleShape))
                Box(Modifier.size(24.dp).background(colors.secondary, CircleShape), Alignment.Center) {
                    Box(Modifier.size(9.dp).background(colors.surfaceContainerLowest, CircleShape))
                }
            }
            DotState.Open -> Box(
                Modifier
                    .size(22.dp)
                    .background(colors.surfaceContainerLowest, CircleShape)
                    .border(2.dp, colors.outline, CircleShape),
            )
        }
    }
}

@Composable
private fun ExtraTimes(state: PrayerUiState.Ready) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            "Imsak" to state.schedule.imsak,
            "Terbit" to state.schedule.terbit,
            "Dhuha" to state.schedule.dhuha,
        ).forEach { (label, time) ->
            Column(
                Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(time.toClock(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PrayerRow(
    prayer: Prayer,
    time: String,
    prayed: Boolean,
    isNext: Boolean,
    enabled: Boolean,
    reminder: Boolean,
    onToggle: () -> Unit,
    onToggleReminder: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onToggle,
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        color = if (isNext) colors.primaryContainer else colors.surfaceContainerLowest,
        border = BorderStroke(if (isNext) 2.dp else 1.dp, if (isNext) colors.primary else colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(28.dp).alpha(if (enabled || prayed) 1f else 0.5f), Alignment.Center) {
                if (prayed) {
                    Box(Modifier.size(28.dp).background(colors.primary, CircleShape), Alignment.Center) {
                        Icon(DeinoIcons.Check, contentDescription = "Sudah sholat", tint = colors.onPrimary, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Box(Modifier.size(26.dp).border(2.dp, colors.outline, CircleShape))
                }
            }
            Text(prayer.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                time,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (isNext) colors.primary else colors.onSurface,
            )
            IconButton(onClick = onToggleReminder, modifier = Modifier) {
                Icon(
                    if (reminder) DeinoIcons.Bell else DeinoIcons.BellOff,
                    contentDescription = if (reminder) "Matikan pengingat ${prayer.label}" else "Nyalakan pengingat ${prayer.label}",
                    tint = if (reminder) colors.primary else colors.outline,
                )
            }
        }
    }
}

@Composable
private fun Notice(text: String, action: String, onAction: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onAction) { Text(action, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun Message(pose: MascotPose, title: String, body: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DeinoMascot(pose, modifier = Modifier.size(140.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        DeinoButton(text = action, onClick = onAction, modifier = Modifier.fillMaxWidth())
    }
}
