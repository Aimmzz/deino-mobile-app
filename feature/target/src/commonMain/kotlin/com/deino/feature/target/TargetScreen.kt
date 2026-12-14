package com.deino.feature.target

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.component.DeinoCard
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.target.domain.ActiveTarget
import com.deino.core.target.domain.Badge
import com.deino.core.target.domain.BadgeIcon
import com.deino.core.target.domain.StreakDayStatus
import com.deino.core.target.domain.TargetKind
import com.deino.core.target.domain.TargetSummary
import com.deino.core.target.domain.Tone
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TargetRoute(viewModel: TargetViewModel = koinViewModel()) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    var addingTarget by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ActiveTarget?>(null) }

    val current = summary
    if (current == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
    } else {
        TargetScreen(
            summary = current,
            onNewTarget = { addingTarget = true },
            onLog = viewModel::openLog,
            onTargetClick = { deleting = it },
        )
    }

    draft?.let {
        LogSheet(
            draft = it,
            onTogglePrayer = viewModel::togglePrayer,
            onToggleIbadah = viewModel::toggleIbadah,
            onSave = viewModel::saveLog,
            onDismiss = viewModel::closeLog,
        )
    }
    if (addingTarget) {
        NewTargetSheet(
            existing = current?.targets.orEmpty().map { it.kind }.toSet(),
            onCreate = { kind, goal ->
                viewModel.addTarget(kind, goal)
                addingTarget = false
            },
            onDismiss = { addingTarget = false },
        )
    }
    deleting?.let { target ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Hapus target?") },
            text = { Text("\"${target.title}\" akan dihapus. Catatan ibadahmu tetap tersimpan.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTarget(target.id)
                    deleting = null
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Batal") } },
        )
    }
}

@Composable
internal fun TargetScreen(
    summary: TargetSummary,
    onNewTarget: () -> Unit,
    onLog: () -> Unit,
    onTargetClick: (ActiveTarget) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Header(xp = summary.xp, onNewTarget = onNewTarget, modifier = Modifier.padding(horizontal = 24.dp))
        StreakCard(summary, Modifier.padding(horizontal = 24.dp))
        DeinoButton(
            text = "Catat ibadah hari ini",
            onClick = onLog,
            style = DeinoButtonStyle.Outline,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        )
        Text(
            "Target aktif",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
        )
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (summary.targets.isEmpty()) {
                DeinoCard(onClick = onNewTarget) {
                    Text("Belum ada target", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Buat target khatam, Dhuha, puasa Senin-Kamis, atau dzikir pagi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            summary.targets.forEach { TargetCard(it, onClick = { onTargetClick(it) }) }
        }
        Row(
            Modifier.padding(horizontal = 24.dp).padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Badge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text(
                "${summary.earnedBadges} dari ${summary.badges.size}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(summary.badges.sortedByDescending { it.earned }, key = { it.id }) { BadgeItem(it) }
        }
    }
}

@Composable
private fun Header(xp: Int, onNewTarget: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Target", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
        Row(
            Modifier
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(percent = 50))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(DeinoIcons.Star, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(18.dp))
            Text("$xp XP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Surface(onClick = onNewTarget, shape = RoundedCornerShape(percent = 50), color = colors.primaryContainer) {
            Row(
                Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(DeinoIcons.Plus, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text("Target baru", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.primary)
            }
        }
    }
}

private val DAY_LABELS = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
private fun StreakCard(summary: TargetSummary, modifier: Modifier) {
    val orange = DeinoTheme.colors.streak
    val shape = MaterialTheme.shapes.extraLarge
    Box(modifier.fillMaxWidth()) {
        // Bayangan bawah khas Deino.
        Box(Modifier.matchParentSize().padding(top = 6.dp).background(darken(orange), shape))
        Column(Modifier.padding(bottom = 6.dp).fillMaxWidth().background(orange, shape).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(DeinoIcons.Flame, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                Column {
                    Text(
                        "${summary.streakDays} hari beruntun",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        when {
                            summary.todayComplete -> "Semua sholat wajib tercatat. Terus jaga!"
                            summary.streakDays > 0 -> "Lengkapi lima waktu hari ini untuk menjaga streak."
                            else -> "Catat lima sholat wajib hari ini untuk memulai."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                summary.week.forEachIndexed { i, day ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val solid = day.status == StreakDayStatus.Done || day.status == StreakDayStatus.Today
                        Box(
                            Modifier.size(34.dp).background(Color.White.copy(alpha = if (solid) 1f else 0.3f), CircleShape),
                            Alignment.Center,
                        ) {
                            when (day.status) {
                                StreakDayStatus.Done -> Icon(DeinoIcons.Check, null, tint = orange, modifier = Modifier.size(18.dp))
                                StreakDayStatus.Today -> Icon(DeinoIcons.Flame, null, tint = orange, modifier = Modifier.size(18.dp))
                                else -> Unit
                            }
                        }
                        Text(DAY_LABELS[i], style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

private fun darken(color: Color): Color = Color(color.red * 0.8f, color.green * 0.8f, color.blue * 0.8f)

@Composable
private fun TargetCard(target: ActiveTarget, onClick: () -> Unit) {
    val (accent, container) = toneColors(target.tone)
    DeinoCard(onClick = onClick, contentPadding = PaddingValues(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(container, MaterialTheme.shapes.medium), Alignment.Center) {
                Icon(target.kind.icon(), contentDescription = null, tint = accent)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(target.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(
                        target.timeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (target.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                    )
                }
                Box(Modifier.fillMaxWidth().height(10.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)) {
                    Box(Modifier.fillMaxWidth(target.fraction).height(10.dp).background(accent, CircleShape))
                }
                Text(target.progressLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

internal fun TargetKind.icon(): ImageVector = when (this) {
    TargetKind.Khatam -> DeinoIcons.Quran
    TargetKind.Dhuha -> DeinoIcons.Clock
    TargetKind.PuasaSeninKamis -> DeinoIcons.Moon
    TargetKind.DzikirPagi -> DeinoIcons.Leaf
}

/** Warna aksen dan latar untuk tiap nada. */
@Composable
internal fun toneColors(tone: Tone): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (tone) {
        Tone.Green -> c.primary to c.primaryContainer
        Tone.Gold -> c.secondary to c.secondaryContainer
        Tone.Blue -> c.tertiary to c.tertiaryContainer
    }
}

@Composable
private fun BadgeItem(badge: Badge) {
    val (accent, container) = toneColors(badge.tone)
    val locked = MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = MaterialTheme.colorScheme.outlineVariant
    Column(
        Modifier.width(84.dp).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(68.dp), Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                fun hexagon(radius: Float) = Path().apply {
                    (0 until 6).forEach { i ->
                        val angle = PI / 3 * i - PI / 2
                        val point = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
                        if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                    }
                    close()
                }
                val outer = size.minDimension / 2
                if (badge.earned) {
                    drawPath(hexagon(outer), accent)
                    drawPath(hexagon(outer * 0.78f), container.copy(alpha = 0.35f))
                } else {
                    drawPath(hexagon(outer), locked)
                    drawPath(hexagon(outer - 1.dp.toPx()), outline, style = Stroke(2.dp.toPx()))
                }
            }
            Icon(
                badge.icon.vector(),
                contentDescription = null,
                tint = if (badge.earned) Color.White else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            badge.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (badge.earned) FontWeight.Bold else FontWeight.Normal,
            color = if (badge.earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

private fun BadgeIcon.vector(): ImageVector = when (this) {
    BadgeIcon.Check -> DeinoIcons.Check
    BadgeIcon.Sun -> DeinoIcons.Sun
    BadgeIcon.Flame -> DeinoIcons.Flame
    BadgeIcon.Moon -> DeinoIcons.Moon
    BadgeIcon.Leaf -> DeinoIcons.Leaf
    BadgeIcon.Quran -> DeinoIcons.Quran
    BadgeIcon.Star -> DeinoIcons.Star
}
