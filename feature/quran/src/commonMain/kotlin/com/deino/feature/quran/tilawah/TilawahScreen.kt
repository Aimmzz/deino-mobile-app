package com.deino.feature.quran.tilawah

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.component.DeinoCard
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.quran.domain.model.LastRead
import com.deino.core.quran.domain.tilawah.DayProgress
import com.deino.core.quran.domain.tilawah.JuzStatus
import com.deino.core.quran.domain.tilawah.KhatamProgress
import com.deino.core.quran.domain.tilawah.TilawahRepository
import com.deino.core.quran.domain.tilawah.WeekProgress
import com.deino.feature.quran.common.toShortDate
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun TilawahRoute(
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onOpenSurahList: () -> Unit,
    onOpenBookmarks: () -> Unit,
    viewModel: TilawahViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TilawahScreen(
        state = state,
        onAction = viewModel::onAction,
        onContinueReading = onContinueReading,
        onOpenSurahList = onOpenSurahList,
        onOpenBookmarks = onOpenBookmarks,
    )
}

@Composable
internal fun TilawahScreen(
    state: TilawahUiState,
    onAction: (TilawahAction) -> Unit,
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onOpenSurahList: () -> Unit,
    onOpenBookmarks: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Header(streakDays = state.summary?.streakDays ?: 0)
        state.summary?.let { summary ->
            KhatamCard(summary.khatam, state.lastRead, onStartNew = { onAction(TilawahAction.StartNewKhatam) })
            WeekCard(summary.week, onClick = { onAction(TilawahAction.OpenTargetSheet) })
        }
        LastReadSection(state.lastRead, onContinueReading, onOpenSurahList)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DeinoButton(
                text = "Daftar surah",
                onClick = onOpenSurahList,
                style = DeinoButtonStyle.Outline,
                modifier = Modifier.weight(1f),
            )
            DeinoButton(
                text = "Bookmark",
                onClick = onOpenBookmarks,
                style = DeinoButtonStyle.Outline,
                modifier = Modifier.weight(1f),
            )
        }
    }

    val summary = state.summary
    if (state.isTargetSheetOpen && summary != null) {
        TargetSheet(
            current = summary.week.target,
            onSave = { onAction(TilawahAction.SaveTarget(it)) },
            onDismiss = { onAction(TilawahAction.DismissTargetSheet) },
        )
    }
}

@Composable
private fun Header(streakDays: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Tilawah", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                if (streakDays > 0) "$streakDays hari berturut-turut membaca" else "Baca hari ini untuk memulai streak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            shape = RoundedCornerShape(percent = 50),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    DeinoIcons.Flame,
                    contentDescription = "Streak",
                    tint = if (streakDays > 0) DeinoTheme.colors.streak else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp),
                )
                Text("$streakDays", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KhatamCard(khatam: KhatamProgress, lastRead: LastRead?, onStartNew: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    DeinoCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(top = 12.dp)) {
                Text(
                    if (khatam.isComplete) "Alhamdulillah, khatam!" else "Menuju khatam",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    khatamSubtitle(khatam, lastRead),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            DeinoMascot(
                pose = if (khatam.isComplete) MascotPose.Celebrate else MascotPose.Normal,
                modifier = Modifier.size(72.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        JuzBars(khatam.juz)
        Spacer(Modifier.height(16.dp))
        if (khatam.isComplete) {
            DeinoButton(text = "Mulai khatam baru", onClick = onStartNew, modifier = Modifier.fillMaxWidth())
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${khatam.percent}% selesai",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    modifier = Modifier.weight(1f),
                )
                khatam.estimatedFinish?.let {
                    Text(
                        "Perkiraan khatam ${it.toShortDate()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun khatamSubtitle(khatam: KhatamProgress, lastRead: LastRead?): String = when {
    khatam.isComplete -> "Semua ${khatam.totalPages} halaman sudah dibaca."
    lastRead?.juz != null && lastRead.page != null -> "Juz ${lastRead.juz} dari 30, halaman ${lastRead.page}"
    else -> "${khatam.pagesRead} dari ${khatam.totalPages} halaman"
}

/** Satu batang per juz: hijau selesai, emas sedang dibaca, abu belum. */
@Composable
private fun JuzBars(juz: List<JuzStatus>) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().height(32.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        juz.forEach { status ->
            val color = when (status) {
                JuzStatus.Done -> colors.primary
                JuzStatus.InProgress -> colors.secondary
                JuzStatus.NotStarted -> colors.surfaceContainerHigh
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(color, RoundedCornerShape(4.dp)),
            )
        }
    }
}

private val DAY_LABELS = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
private fun WeekCard(week: WeekProgress, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    DeinoCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Target minggu ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${week.pagesRead} / ${week.target} halaman",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
            )
        }
        Spacer(Modifier.height(16.dp))
        val dailyTarget = ceil(week.target / 7f).toInt().coerceAtLeast(1)
        val scale = maxOf(dailyTarget, week.days.maxOf { it.pages })
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            week.days.forEachIndexed { index, day ->
                DayBar(day, DAY_LABELS[index], scale, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (week.pagesRead >= week.target) {
                "Target tercapai. Ketuk untuk mengubah target."
            } else {
                "Sekitar $dailyTarget halaman sehari. Ketuk untuk mengubah target."
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun DayBar(day: DayProgress, label: String, scale: Int, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val maxHeight = 64f
    val height = if (day.pages == 0) 10f else (maxHeight * day.pages / scale).coerceIn(14f, maxHeight)
    val color: Color = when {
        day.pages == 0 -> colors.surfaceContainerHigh
        day.isToday -> colors.secondary
        else -> colors.primary
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(height.dp)
                .background(color, RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (day.isToday) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (day.isToday) colors.onSurface else colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun LastReadSection(
    lastRead: LastRead?,
    onContinueReading: (surah: Int, ayah: Int) -> Unit,
    onOpenSurahList: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    DeinoCard {
        if (lastRead == null) {
            Text("Belum ada bacaan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Pilih surah untuk mulai. Posisi terakhir tersimpan otomatis.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            DeinoButton(text = "Mulai baca", onClick = onOpenSurahList, modifier = Modifier.fillMaxWidth())
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Terakhir dibaca", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    Text(
                        "${lastRead.surahName}, ayat ${lastRead.ayahNumber}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (lastRead.surahNameArabic.isNotBlank()) {
                    Text(
                        lastRead.surahNameArabic,
                        style = DeinoTheme.textStyles.ayat.copy(fontSize = DeinoTheme.textStyles.ayat.fontSize * 0.8f),
                        color = colors.primary,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            DeinoButton(
                text = "Lanjut baca",
                onClick = { onContinueReading(lastRead.surahNumber, lastRead.ayahNumber) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetSheet(current: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    val step = 7
    val min = TilawahRepository.MIN_WEEKLY_TARGET
    val max = TilawahRepository.MAX_WEEKLY_TARGET
    var value by remember { mutableFloatStateOf(current.coerceIn(min, max).toFloat()) }
    val pages = (value / step).roundToInt() * step
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            Modifier.navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Target mingguan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Berapa halaman yang ingin kamu baca tiap minggu?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "$pages halaman per minggu",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Sekitar ${pages / step} halaman sehari, khatam dalam ${ceil(604f / pages).toInt()} minggu.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = value,
                onValueChange = { value = it },
                valueRange = min.toFloat()..max.toFloat(),
                steps = (max - min) / step - 1,
            )
            DeinoButton(text = "Simpan", onClick = { onSave(pages) }, modifier = Modifier.fillMaxWidth())
        }
    }
}
