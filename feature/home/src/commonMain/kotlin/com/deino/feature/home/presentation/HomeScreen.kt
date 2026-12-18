package com.deino.feature.home.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoCard
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.prayer.domain.Prayer
import com.deino.core.quran.domain.QuranDownloadState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onOpenQuranDownload: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onChooseLocation: () -> Unit,
    onOpenDoa: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenFasting: () -> Unit,
    onOpenLearn: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        actions = HomeActions(
            onOpenQuranDownload = onOpenQuranDownload,
            onOpenQuran = onOpenQuran,
            onContinueReading = onContinueReading,
            onChooseLocation = onChooseLocation,
            onRetryPrayer = viewModel::retry,
            onTogglePrayed = viewModel::togglePrayed,
            onOpenDoa = onOpenDoa,
            onOpenQibla = onOpenQibla,
            onOpenFasting = onOpenFasting,
            onOpenLearn = onOpenLearn,
        ),
    )
}

class HomeActions(
    val onOpenQuranDownload: () -> Unit,
    val onOpenQuran: () -> Unit,
    val onContinueReading: (surah: Int, ayah: Int) -> Unit,
    val onChooseLocation: () -> Unit,
    val onRetryPrayer: () -> Unit,
    val onTogglePrayed: (Prayer) -> Unit,
    val onOpenDoa: () -> Unit,
    val onOpenQibla: () -> Unit,
    val onOpenFasting: () -> Unit,
    val onOpenLearn: () -> Unit,
)

/** Figma "Layar MVP" / Beranda. */
@Composable
fun HomeScreen(state: HomeUiState, actions: HomeActions) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DeinoTheme.spacing.xl)
                .padding(top = DeinoTheme.spacing.sm, bottom = DeinoTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.xl),
        ) {
            Header(state)
            val download = state.quranDownload
            if (download != null && download !is QuranDownloadState.Completed) {
                // Figma "Beranda · Unduh di latar": banner tepat di bawah header.
                QuranDownloadBanner(state = download, onClick = actions.onOpenQuranDownload)
            }
            NextPrayerCard(state.prayer, onChooseLocation = actions.onChooseLocation, onRetry = actions.onRetryPrayer)
            (state.prayer as? HomePrayerState.Ready)?.let { TodayPrayers(it, actions.onTogglePrayed) }
            TilawahCard(state, actions)
            MoreFeatures(actions)
        }
    }
}

@Composable
private fun Header(state: HomeUiState) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.sm)) {
        Column(Modifier.weight(1f)) {
            Text("Assalamualaikum,", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Text(
                state.userName ?: "Sahabat",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StatChip(
            icon = DeinoIcons.Flame,
            tint = if (state.streakDays > 0) DeinoTheme.colors.streak else colors.outline,
            value = state.streakDays,
            description = "Streak",
        )
        StatChip(icon = DeinoIcons.Star, tint = DeinoTheme.colors.xp, value = state.xp, description = "XP")
    }
}

/** Chip pil dengan bayangan bawah (Figma Header / Chip: Streak dan XP). */
@Composable
private fun StatChip(icon: ImageVector, tint: Color, value: Int, description: String) {
    val colors = MaterialTheme.colorScheme
    Raised(
        face = colors.surfaceContainerLowest,
        shadow = DeinoTheme.colors.outlineShadow,
        shape = RoundedCornerShape(percent = 50),
        border = BorderStroke(1.dp, colors.outlineVariant),
        depth = 3.dp,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
            Text("$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Kartu hijau "Sholat berikutnya" dengan maskot Deino (Figma Sholat berikutnya / Kartu). */
@Composable
private fun NextPrayerCard(prayer: HomePrayerState, onChooseLocation: () -> Unit, onRetry: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val onCard = colors.onPrimary
    val onClick: (() -> Unit)? = when (prayer) {
        HomePrayerState.NoLocation -> onChooseLocation
        is HomePrayerState.Unavailable -> onRetry
        else -> null
    }
    Raised(
        face = colors.primary,
        shadow = DeinoTheme.colors.primaryShadow,
        shape = MaterialTheme.shapes.extraLarge,
        depth = 6.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f).padding(start = 24.dp, top = 28.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val (label, title, subtitle) = when (prayer) {
                    HomePrayerState.Loading -> Triple("Sholat berikutnya", "…", "Memuat jadwal")
                    HomePrayerState.NoLocation -> Triple("Jadwal sholat", "Pilih lokasi", "Ketuk untuk memilih kota")
                    is HomePrayerState.Unavailable -> Triple(
                        "Sholat berikutnya",
                        "Belum ada jadwal",
                        if (prayer.offline) "Sambungkan internet, lalu ketuk" else "Gagal memuat, ketuk untuk coba lagi",
                    )
                    is HomePrayerState.Ready -> {
                        val upcoming = prayer.upcoming
                        Triple(
                            "Sholat berikutnya",
                            upcoming.prayer.label + if (upcoming.isTomorrow) " besok" else "",
                            "${upcoming.at.time.toClock()}, ${countdown(prayer.now, upcoming.at)}",
                        )
                    }
                }
                Text(label, style = MaterialTheme.typography.bodyMedium, color = onCard.copy(alpha = 0.85f))
                Text(
                    title,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = onCard,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(subtitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = onCard)
                val locationName = when (prayer) {
                    is HomePrayerState.Ready -> prayer.locationName
                    is HomePrayerState.Unavailable -> prayer.locationName
                    else -> null
                }
                if (locationName != null) {
                    Row(
                        Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(DeinoIcons.Pin, contentDescription = null, tint = onCard, modifier = Modifier.size(16.dp))
                        Text(locationName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = onCard)
                    }
                }
            }
            DeinoMascot(
                pose = MascotPose.Normal,
                modifier = Modifier.padding(end = 8.dp).size(130.dp),
            )
        }
    }
}

private enum class DotStatus { Done, Next, Open, Upcoming }

/** "Sholat hari ini": lima lingkaran 3D, ketuk untuk menandai (Figma komponen Prayer Dot). */
@Composable
private fun TodayPrayers(state: HomePrayerState.Ready, onToggle: (Prayer) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Sholat hari ini",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${state.prayed.size} dari ${Prayer.entries.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.primary,
            )
        }
        Row(Modifier.fillMaxWidth()) {
            val next = state.upcoming.prayer.takeUnless { state.upcoming.isTomorrow }
            Prayer.entries.forEach { prayer ->
                val status = when {
                    prayer in state.prayed -> DotStatus.Done
                    prayer == next -> DotStatus.Next
                    state.canMark(prayer) -> DotStatus.Open
                    else -> DotStatus.Upcoming
                }
                PrayerDot(
                    prayer = prayer,
                    time = state.schedule.timeOf(prayer).toClock(),
                    status = status,
                    onClick = if (state.canMark(prayer)) ({ onToggle(prayer) }) else null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PrayerDot(prayer: Prayer, time: String, status: DotStatus, onClick: (() -> Unit)?, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val (face, shadow) = when (status) {
        DotStatus.Done -> colors.primary to DeinoTheme.colors.primaryShadow
        DotStatus.Next -> colors.secondary to DeinoTheme.colors.secondaryShadow
        DotStatus.Open, DotStatus.Upcoming -> colors.surfaceContainerLowest to DeinoTheme.colors.outlineShadow
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Raised(
            face = face,
            shadow = shadow,
            shape = CircleShape,
            depth = 4.dp,
            border = if (status == DotStatus.Open || status == DotStatus.Upcoming) BorderStroke(2.dp, colors.outlineVariant) else null,
            onClick = onClick,
        ) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                when (status) {
                    DotStatus.Done -> Icon(
                        DeinoIcons.Check,
                        contentDescription = "${prayer.label} sudah",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                    DotStatus.Next -> Box(Modifier.size(16.dp).background(colors.surfaceContainerLowest, CircleShape))
                    else -> Unit
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            prayer.label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = if (status == DotStatus.Upcoming) colors.onSurfaceVariant else colors.onSurface,
            maxLines = 1,
        )
        Text(time, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
    }
}

/** Kartu "Lanjutkan tilawah" dengan progres target halaman minggu ini (Figma Tilawah / Kartu). */
@Composable
private fun TilawahCard(state: HomeUiState, actions: HomeActions) {
    val colors = MaterialTheme.colorScheme
    val lastRead = state.lastRead
    DeinoCard(contentPadding = PaddingValues(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(48.dp).background(colors.primaryContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Icon(DeinoIcons.Quran, contentDescription = null, tint = colors.primary, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    if (lastRead != null) "Lanjutkan tilawah" else "Mulai tilawah",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    when {
                        lastRead == null -> "Pilih surah untuk mulai membaca"
                        lastRead.page != null -> "${lastRead.surahName}, halaman ${lastRead.page}"
                        else -> "${lastRead.surahName}, ayat ${lastRead.ayahNumber}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        DeinoProgressBar(progress = state.weekFraction, color = colors.secondary)
        Spacer(Modifier.height(8.dp))
        Text(
            "${state.weekPagesRead} dari ${state.weekPageTarget} halaman target minggu ini",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        if (lastRead != null) {
            DeinoButton(
                text = "Lanjut baca",
                onClick = { actions.onContinueReading(lastRead.surahNumber, lastRead.ayahNumber) },
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            DeinoButton(text = "Baca Al-Qur'an", onClick = actions.onOpenQuran, modifier = Modifier.fillMaxWidth())
        }
    }
}

/**
 * Pintasan Doa, Kiblat, Puasa, dan Edukasi. Belum ada di desain Beranda, tapi Beranda satu-satunya
 * pintu masuk ke layar-layar itu, jadi tetap ada di bawah kartu tilawah.
 */
@Composable
private fun MoreFeatures(actions: HomeActions) {
    Column(verticalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.md)) {
        Text("Fitur lainnya", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.md)) {
            Shortcut(DeinoIcons.Doa, "Doa dan dzikir", actions.onOpenDoa, Modifier.weight(1f))
            Shortcut(DeinoIcons.Compass, "Arah kiblat", actions.onOpenQibla, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DeinoTheme.spacing.md)) {
            Shortcut(DeinoIcons.Bowl, "Puasa dan menu", actions.onOpenFasting, Modifier.weight(1f))
            Shortcut(DeinoIcons.School, "Edukasi", actions.onOpenLearn, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Shortcut(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Raised(
        face = colors.surfaceContainerLowest,
        shadow = DeinoTheme.colors.outlineShadow,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, colors.outlineVariant),
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(36.dp).background(colors.primaryContainer, MaterialTheme.shapes.medium), Alignment.Center) {
                Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            }
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

/** Permukaan dengan "bayangan" padat di bawahnya, gaya 3D khas Deino. */
@Composable
private fun Raised(
    face: Color,
    shadow: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    depth: Dp = 4.dp,
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(modifier) {
        Box(Modifier.matchParentSize().padding(top = depth).background(shadow, shape))
        val faceModifier = Modifier.padding(bottom = depth)
        if (onClick != null) {
            Surface(onClick = onClick, modifier = faceModifier, shape = shape, color = face, border = border, content = content)
        } else {
            Surface(modifier = faceModifier, shape = shape, color = face, border = border, content = content)
        }
    }
}
