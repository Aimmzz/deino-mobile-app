package com.deino.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.datastore.AppSettingsRepository
import com.deino.core.target.domain.TargetKind
import com.deino.core.target.domain.TargetRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    /** 0..3 = pertanyaan, 4 = hasil. */
    val step: Int = 0,
    /** Indeks pilihan per pertanyaan; null bila belum dijawab. */
    val answers: List<Int?> = List(TilawahQuiz.questions.size) { null },
    val plan: KhatamPlan? = null,
    val saving: Boolean = false,
) {
    val isResult: Boolean get() = step >= TilawahQuiz.questions.size
    val question: QuizQuestion? get() = TilawahQuiz.questions.getOrNull(step)
    val selected: Int? get() = answers.getOrNull(step)
    val reminderMinute: Int? get() = answers[3]?.let { TilawahQuiz.reminder.options[it].value }?.takeIf { it >= 0 }

    /** Pilihan yang diberi label "Disarankan" pada pertanyaan target mingguan. */
    val suggestedIndex: Int? get() = if (step == 2) {
        TilawahQuiz.suggestedWeeklyIndex(
            fluency = answers[0]?.let { TilawahQuiz.fluency.options[it].value },
            pagesPerSession = answers[1]?.let { TilawahQuiz.perSession.options[it].value },
        )
    } else {
        null
    }
}

class OnboardingViewModel(
    private val settings: AppSettingsRepository,
    private val targets: TargetRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    private val _finished = Channel<Unit>(Channel.BUFFERED)
    val finished: Flow<Unit> = _finished.receiveAsFlow()

    fun select(index: Int) {
        _state.update { s -> s.copy(answers = s.answers.toMutableList().also { it[s.step] = index }) }
    }

    fun next() {
        _state.update { s ->
            val step = s.step
            val answers = s.answers.toMutableList()
            if (answers[step] == null) return@update s
            // Saat masuk ke pertanyaan target, pilih yang disarankan bila belum dijawab.
            if (step + 1 == 2 && answers[2] == null) {
                answers[2] = s.copy(step = 2).suggestedIndex
            }
            val nextStep = step + 1
            val plan = if (nextStep >= TilawahQuiz.questions.size) {
                KhatamPlan.of(TilawahQuiz.weekly.options[answers[2]!!].value, targets.today())
            } else {
                null
            }
            s.copy(step = nextStep, answers = answers, plan = plan)
        }
    }

    /** Mengembalikan false bila sudah di pertanyaan pertama, supaya layar bisa kembali. */
    fun back(): Boolean {
        if (_state.value.step == 0) return false
        _state.update { it.copy(step = it.step - 1, plan = null) }
        return true
    }

    fun finish() {
        val s = _state.value
        val plan = s.plan ?: return
        if (s.saving) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            settings.setWeeklyPageTarget(plan.weeklyPages)
            if (settings.khatamStartEpochDay.first() == null) {
                settings.setKhatamStartEpochDay(targets.today().toEpochDays())
            }
            settings.setTilawahReminderMinute(s.reminderMinute)
            // Target khatam yang sudah ada (pengguna lama) tidak ditimpa.
            if (targets.summary.first().targets.none { it.kind == TargetKind.Khatam }) {
                targets.addTarget(TargetKind.Khatam, plan.weeks * 7)
            }
            settings.setOnboardingDone()
            _finished.send(Unit)
        }
    }
}
