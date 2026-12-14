package com.deino.feature.doa.dzikir

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.theme.DeinoTheme
import com.deino.core.doa.domain.DzikirItem
import com.deino.core.doa.domain.DzikirSet
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DzikirRoute(
    set: DzikirSet,
    onBack: () -> Unit,
    viewModel: DzikirViewModel = koinViewModel(key = "dzikir-${set.name}", parameters = { parametersOf(set) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    DzikirScreen(
        state = state,
        onBack = onBack,
        onTap = {
            val completed = viewModel.tap()
            haptics.performHapticFeedback(if (completed) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
        },
        onSkip = viewModel::skip,
        onRestart = viewModel::restart,
    )
}

/** Figma "Dzikir penghitung". */
@Composable
internal fun DzikirScreen(
    state: DzikirUiState,
    onBack: () -> Unit,
    onTap: () -> Unit,
    onSkip: () -> Unit,
    onRestart: () -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text(state.set.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        if (state.items.isEmpty()) return@Column
        Segments(total = state.items.size, done = if (state.finished) state.items.size else state.index)
        if (state.finished) {
            Finished(loggedToTarget = state.loggedToTarget, onBack = onBack, onRestart = onRestart)
            return@Column
        }
        val item = state.current ?: return@Column
        Text(
            "Bacaan ${state.index + 1} dari ${state.items.size}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        // Bacaan panjang (Ayat Kursi) menggulir di kartunya; lingkaran penghitung tetap di tempat yang sama.
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), Alignment.Center) {
            Column(Modifier.verticalScroll(rememberScrollState())) { ReadingCard(item) }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Counter(count = state.count, target = item.count, onTap = onTap)
            Text(
                "Ketuk lingkaran untuk menghitung",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DeinoButton(
            text = "Lewati bacaan ini",
            onClick = onSkip,
            style = DeinoButtonStyle.Outline,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun Segments(total: Int, done: Int) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(total) { i ->
            val color = when {
                i < done -> colors.primary
                i == done -> colors.primaryContainer
                else -> colors.surfaceContainerHigh
            }
            Box(Modifier.weight(1f).height(6.dp).background(color, RoundedCornerShape(percent = 50)))
        }
    }
}

@Composable
private fun ReadingCard(item: DzikirItem) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val long = item.arabic.length > LONG_ARABIC
            Text(item.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
            Text(
                item.arabic,
                style = if (long) DeinoTheme.textStyles.ayat.copy(fontSize = 22.sp, lineHeight = 42.sp) else DeinoTheme.textStyles.ayat.copy(fontSize = 34.sp, lineHeight = 60.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                item.latin,
                style = if (long) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                fontWeight = if (long) FontWeight.SemiBold else FontWeight.ExtraBold,
                fontStyle = if (long) FontStyle.Italic else FontStyle.Normal,
                color = colors.primary,
                textAlign = TextAlign.Center,
            )
            Text(item.translation, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
            if (item.hasExtraNote) {
                Text(
                    item.note,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.background(colors.secondaryContainer, MaterialTheme.shapes.small).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            if (item.source.isNotBlank()) {
                Text(item.source, style = MaterialTheme.typography.labelSmall, color = colors.outline, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Counter(count: Int, target: Int, onTap: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val progress by animateFloatAsState(count.toFloat() / target, label = "dzikir")
    val track = colors.surfaceContainerHigh
    val ring = colors.primary
    Box(Modifier.size(210.dp), Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            drawArc(ring, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Box(
            Modifier
                .size(170.dp)
                .background(DeinoTheme.colors.primaryShadow, CircleShape)
                .padding(bottom = 6.dp),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(colors.primary, CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClickLabel = "Hitung",
                        onClick = onTap,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("$count", fontSize = 52.sp, fontWeight = FontWeight.ExtraBold, color = colors.onPrimary)
                Text("dari $target", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onPrimary)
            }
        }
    }
}

@Composable
private fun Finished(loggedToTarget: Boolean, onBack: () -> Unit, onRestart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        DeinoMascot(MascotPose.Celebrate, modifier = Modifier.size(150.dp))
        Text("Dzikir selesai", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(
            "Semoga Allah menerima dzikir kita.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (loggedToTarget) {
            Text(
                "Dzikir pagi hari ini sudah tercatat di tab Target.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(8.dp))
        DeinoButton(text = "Selesai", onClick = onBack, modifier = Modifier.fillMaxWidth())
        DeinoButton(text = "Ulangi dari awal", onClick = onRestart, style = DeinoButtonStyle.Outline, modifier = Modifier.fillMaxWidth())
    }
}

private const val LONG_ARABIC = 40
