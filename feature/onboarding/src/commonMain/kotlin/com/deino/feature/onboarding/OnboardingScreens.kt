package com.deino.feature.onboarding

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoMascot
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.designsystem.component.MascotPose
import com.deino.core.designsystem.component.MascotStage
import com.deino.core.designsystem.icon.DeinoIcons
import com.deino.core.designsystem.permission.AppPermission
import com.deino.core.designsystem.permission.rememberPermissionRequest
import org.koin.compose.viewmodel.koinViewModel

private val MONTHS = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember",
)

/** Figma "Onboarding 1 · Sambutan". */
@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        MascotStage(MascotPose.Celebrate, backgroundColor = colors.primaryContainer, size = 260.dp, mascotSize = 200.dp)
        Spacer(Modifier.height(32.dp))
        Text(
            "Assalamualaikum! Aku Deino.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Aku bantu kamu menjaga sholat, tilawah, dan puasa setiap hari, sedikit demi sedikit.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        DeinoButton(text = "Mulai", onClick = onStart, modifier = Modifier.fillMaxWidth())
    }
}

/** Figma "Onboarding 3-6 · Kuis tilawah" dan "Onboarding 7 · Hasil". */
@Composable
fun TilawahQuizRoute(onBack: () -> Unit, onFinished: () -> Unit, viewModel: OnboardingViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.finished.collect { onFinished() } }
    // Izin notifikasi diminta setelah memilih waktu pengingat; ditolak pun kuis tetap berlanjut.
    val requestNotifications = rememberPermissionRequest(AppPermission.Notifications) { viewModel.next() }
    val onNext = {
        if (state.step == 3 && state.reminderMinute != null) requestNotifications() else viewModel.next()
    }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, end = 24.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (!viewModel.back()) onBack() }) {
                Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali")
            }
            val total = TilawahQuiz.questions.size
            DeinoProgressBar(
                progress = (state.step + if (state.isResult) 0 else 1).toFloat() / total,
                modifier = Modifier.weight(1f),
            )
            if (!state.isResult) {
                Text(
                    "${state.step + 1}/$total",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
        val plan = state.plan
        if (state.isResult && plan != null) {
            ResultContent(plan, state.reminderMinute, Modifier.weight(1f))
            DeinoButton(
                text = "Mulai pakai Deino",
                onClick = viewModel::finish,
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth().padding(24.dp),
            )
        } else {
            val question = state.question ?: return@Column
            QuestionContent(question, state.selected, state.suggestedIndex, viewModel::select, Modifier.weight(1f))
            DeinoButton(
                text = "Lanjut",
                onClick = onNext,
                enabled = state.selected != null,
                modifier = Modifier.fillMaxWidth().padding(24.dp),
            )
        }
    }
}

@Composable
private fun QuestionContent(
    question: QuizQuestion,
    selected: Int?,
    suggested: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DeinoMascot(MascotPose.Normal, Modifier.size(84.dp))
            Text(
                question.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .background(colors.surfaceContainerLowest, RoundedCornerShape(18.dp))
                    .padding(16.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        question.options.forEachIndexed { index, option ->
            val isSelected = index == selected
            Surface(
                onClick = { onSelect(index) },
                shape = MaterialTheme.shapes.large,
                color = if (isSelected) colors.primaryContainer else colors.surfaceContainerLowest,
                border = BorderStroke(2.dp, if (isSelected) colors.primary else colors.outlineVariant),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(option.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        option.hint?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                    if (index == suggested) {
                        Text(
                            "Disarankan",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSecondaryContainer,
                            modifier = Modifier
                                .background(colors.secondaryContainer, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultContent(plan: KhatamPlan, reminderMinute: Int?, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val date = plan.finishDate
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MascotStage(MascotPose.Celebrate, backgroundColor = colors.primaryContainer, size = 180.dp, mascotSize = 140.dp)
        Text(
            "Kamu bisa khatam dalam ${plan.weeks} minggu",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Text(
            "Dengan target ${plan.weeklyPages} halaman per minggu, perkiraan khatam pada " +
                "${date.day} ${MONTHS[date.month.ordinal]} ${date.year}.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Column(
            Modifier.fillMaxWidth().background(colors.surfaceContainerLowest, MaterialTheme.shapes.large).padding(4.dp),
        ) {
            PlanRow("Per hari", "sekitar ${plan.pagesPerDay} halaman")
            PlanRow("Per minggu", "${plan.weeklyPages} halaman")
            PlanRow("Per bulan", "sekitar ${formatJuz(plan.juzPerMonth)} juz")
        }
        Text(
            (reminderMinute?.let { "Pengingat tilawah setiap hari pukul ${clock(it)}. " } ?: "") +
                "Target bisa diubah kapan saja.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PlanRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

private fun clock(minute: Int): String =
    "${(minute / 60).toString().padStart(2, '0')}.${(minute % 60).toString().padStart(2, '0')}"

/** 1,5 juz → "1,5"; 4,3 juz → "4". */
private fun formatJuz(juz: Double): String {
    if (juz >= 3) return kotlin.math.round(juz).toInt().toString()
    val tenths = kotlin.math.round(juz * 2) / 2
    return if (tenths % 1.0 == 0.0) tenths.toInt().toString() else tenths.toString().replace('.', ',')
}
