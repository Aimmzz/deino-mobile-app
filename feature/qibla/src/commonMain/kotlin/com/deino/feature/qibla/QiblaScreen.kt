package com.deino.feature.qibla

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.permission.AppPermission
import com.deino.core.designsystem.permission.rememberPermissionRequest
import com.deino.core.prayer.qibla.angleDifference
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaRoute(onBack: () -> Unit, onChooseCity: () -> Unit, viewModel: QiblaViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val requestLocation = rememberPermissionRequest(AppPermission.Location, viewModel::useDeviceLocation)
    QiblaScreen(state, onBack, onUseMyLocation = requestLocation, onChooseCity = onChooseCity)
}

/** Figma "Kiblat": kompas berputar dengan penanda Ka'bah pada arah kiblat. */
@Composable
internal fun QiblaScreen(state: QiblaUiState, onBack: () -> Unit, onUseMyLocation: () -> Unit, onChooseCity: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text("Arah Kiblat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val bearing = state.bearing
            when {
                state.loading -> Box(Modifier.fillMaxWidth().height(320.dp), Alignment.Center) { CircularProgressIndicator() }
                bearing == null -> NoPosition(state, onUseMyLocation, onChooseCity)
                else -> {
                    LocationPill(if (state.usesDevicePosition) "Lokasi HP" else state.cityName, state.locate == LocateStatus.Locating)
                    val heading = state.reading?.headingDegrees
                    Dial(bearing = bearing.toFloat(), heading = heading)
                    Text("${bearing.roundToInt()}°", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
                    Text("dari arah utara", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    Status(bearing = bearing, heading = heading, compassSupported = state.compassSupported)
                    if (state.canLocate && !state.usesDevicePosition) {
                        TextButton(onClick = onUseMyLocation, enabled = state.locate != LocateStatus.Locating) {
                            Icon(DeinoIcons.Locate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("  Pakai lokasi HP agar lebih akurat", fontWeight = FontWeight.Bold)
                        }
                    }
                    LocateMessage(state.locate)
                }
            }
        }
        if (state.bearing != null && state.compassSupported) {
            InfoCard(
                if (state.reading?.needsCalibration == true) {
                    "Kompas perlu kalibrasi. Gerakkan HP membentuk angka 8 dan jauhkan dari benda logam."
                } else {
                    "Arah meleset? Gerakkan HP membentuk angka 8 dan jauhkan dari benda logam."
                },
                warning = state.reading?.needsCalibration == true,
            )
        }
    }
}

@Composable
private fun LocationPill(name: String?, locating: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .background(colors.surfaceContainerLowest, RoundedCornerShape(percent = 50))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (locating) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
        } else {
            Icon(DeinoIcons.Pin, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
        Text(name ?: "Lokasi tersimpan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

/** Piringan kompas: berputar mengikuti HP sehingga "U" selalu menunjuk utara sejati. */
@Composable
private fun Dial(bearing: Float, heading: Float?) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    // Putaran kumulatif supaya animasi tidak berputar jauh saat melewati 0/360.
    val lastTarget = remember { FloatArray(1) }
    val target = heading?.let {
        val delta = angleDifference(lastTarget[0].toDouble(), (-it).toDouble()).toFloat()
        (lastTarget[0] + delta).also { value -> lastTarget[0] = value }
    } ?: 0f
    val rotation by animateFloatAsState(target, label = "dial")
    val face = colors.surfaceContainerLowest
    val rim = colors.outlineVariant
    val tick = colors.outline
    val needle = colors.primary
    val north = colors.error
    val label = colors.onSurfaceVariant
    Box(Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f).padding(8.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2
            val center = Offset(size.width / 2, size.height / 2)
            // Penanda arah hadap HP, diam di atas.
            drawLine(colors.onSurface, Offset(center.x, 0f), Offset(center.x, 14.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
            rotate(rotation, center) {
                drawCircle(face, radius - 6.dp.toPx(), center)
                drawCircle(rim, radius - 6.dp.toPx(), center, style = Stroke(4.dp.toPx()))
                for (degree in 0 until 360 step 6) {
                    val major = degree % 90 == 0
                    val length = if (major) 14.dp.toPx() else 7.dp.toPx()
                    val outer = radius - 14.dp.toPx()
                    drawLine(
                        if (major) colors.onSurface else tick,
                        center + polar(outer, degree.toFloat()),
                        center + polar(outer - length, degree.toFloat()),
                        if (major) 3.dp.toPx() else 1.5.dp.toPx(),
                        StrokeCap.Round,
                    )
                }
                val labelRadius = radius - 46.dp.toPx()
                listOf("U" to 0f, "T" to 90f, "S" to 180f, "B" to 270f).forEach { (text, degree) ->
                    drawLabel(measurer, text, center + polar(labelRadius, degree), if (text == "U") north else label)
                }
                val kaaba = center + polar(radius - 64.dp.toPx(), bearing)
                drawLine(needle, center, kaaba, 7.dp.toPx(), StrokeCap.Round)
                drawCircle(needle, 11.dp.toPx(), center)
                drawKaaba(kaaba, 40.dp.toPx(), -rotation)
            }
        }
    }
}

/** Titik pada jarak [radius] dari pusat, [degree] searah jarum jam dari atas. */
private fun polar(radius: Float, degree: Float): Offset {
    val radians = degree / 180f * PI.toFloat()
    return Offset(radius * sin(radians), -radius * cos(radians))
}

private fun DrawScope.drawLabel(measurer: TextMeasurer, text: String, at: Offset, color: Color) {
    val layout = measurer.measure(text, TextStyle(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color))
    drawText(layout, topLeft = Offset(at.x - layout.size.width / 2f, at.y - layout.size.height / 2f))
}

/** Ka'bah sederhana: kotak hitam bersudut bulat dengan pita emas; [uprightRotation] menjaganya tetap tegak. */
private fun DrawScope.drawKaaba(center: Offset, size: Float, uprightRotation: Float) {
    rotate(uprightRotation, center) {
        val topLeft = Offset(center.x - size / 2, center.y - size / 2)
        drawRoundRect(Color(0xFF26261F), topLeft, Size(size, size), CornerRadius(size * 0.2f))
        drawRect(Color(0xFFF2B53A), Offset(topLeft.x, topLeft.y + size * 0.28f), Size(size, size * 0.12f))
    }
}

@Composable
private fun Status(bearing: Double, heading: Float?, compassSupported: Boolean) {
    val colors = MaterialTheme.colorScheme
    val (text, good) = when {
        !compassSupported -> "HP ini tidak punya sensor kompas. Hadapkan HP ke ${bearing.roundToInt()}° dari utara." to false
        heading == null -> "Membaca kompas..." to false
        else -> {
            val diff = angleDifference(heading.toDouble(), bearing)
            when {
                abs(diff) <= ALIGNED_DEGREES -> "Sudah menghadap kiblat" to true
                diff > 0 -> "Putar ke kanan ${diff.roundToInt()}°" to false
                else -> "Putar ke kiri ${(-diff).roundToInt()}°" to false
            }
        }
    }
    Row(
        Modifier
            .background(if (good) colors.primaryContainer else colors.surfaceContainerHigh, RoundedCornerShape(percent = 50))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (good) Icon(DeinoIcons.Check, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (good) colors.onPrimaryContainer else colors.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NoPosition(state: QiblaUiState, onUseMyLocation: () -> Unit, onChooseCity: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(DeinoIcons.Compass, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
        Text("Lokasimu belum diketahui", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(
            "Arah kiblat dihitung dari posisimu. Pakai lokasi HP, atau pilih kab/kota untuk perkiraan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        if (state.canLocate) {
            DeinoButton(
                text = if (state.locate == LocateStatus.Locating) "Mencari lokasi..." else "Gunakan lokasiku",
                onClick = onUseMyLocation,
                enabled = state.locate != LocateStatus.Locating,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        DeinoButton(text = "Pilih kab/kota", onClick = onChooseCity, style = DeinoButtonStyle.Outline, modifier = Modifier.fillMaxWidth())
        LocateMessage(state.locate)
    }
}

@Composable
private fun LocateMessage(status: LocateStatus) {
    val text = when (status) {
        LocateStatus.NoPermission -> "Izin lokasi ditolak. Izinkan lokasi untuk Deino di Pengaturan HP."
        LocateStatus.LocationOff -> "Lokasi HP sedang mati. Nyalakan lokasi lalu coba lagi."
        LocateStatus.Failed -> "Posisi belum didapat. Coba lagi di tempat terbuka."
        LocateStatus.Idle, LocateStatus.Locating -> return
    }
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
}

@Composable
private fun InfoCard(text: String, warning: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .background(if (warning) colors.secondaryContainer else colors.tertiaryContainer, MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(DeinoIcons.Info, contentDescription = null, tint = if (warning) colors.onSecondaryContainer else colors.onTertiaryContainer)
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = if (warning) colors.onSecondaryContainer else colors.onTertiaryContainer,
        )
    }
}

private const val ALIGNED_DEGREES = 5.0
