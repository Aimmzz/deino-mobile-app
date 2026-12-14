package com.deino.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deino.core.datastore.AppSettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TopicProgress(val topic: Topic, val done: Int) {
    val total: Int get() = topic.lessons.size
    val isComplete: Boolean get() = done >= total
}

data class LearnUiState(
    val topics: List<TopicProgress> = emptyList(),
    val completed: Set<String> = emptySet(),
    /** Pelajaran pertama yang belum selesai, untuk kartu "Lanjutkan"; null bila semua selesai. */
    val next: Lesson? = null,
) {
    fun nextTopic(): TopicProgress? = next?.let { lesson -> topics.firstOrNull { p -> p.topic.lessons.any { it.id == lesson.id } } }
}

class LearnViewModel(private val settings: AppSettingsRepository) : ViewModel() {
    val state: StateFlow<LearnUiState> = settings.completedLessons.map { done -> learnState(done) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), learnState(emptySet()))

    fun setCompleted(lessonId: String, completed: Boolean) {
        viewModelScope.launch { settings.setLessonCompleted(lessonId, completed) }
    }
}

internal fun learnState(done: Set<String>): LearnUiState = LearnUiState(
    topics = LessonContent.topics.map { topic -> TopicProgress(topic, topic.lessons.count { it.id in done }) },
    completed = done,
    next = LessonContent.topics.asSequence().flatMap { it.lessons }.firstOrNull { it.id !in done },
)

/** Pelajaran sesudah [lessonId] dalam topik yang sama; null bila sudah terakhir. */
internal fun nextLessonAfter(lessonId: String): Lesson? {
    val topic = LessonContent.topicOf(lessonId) ?: return null
    val index = topic.lessons.indexOfFirst { it.id == lessonId }
    return topic.lessons.getOrNull(index + 1)
}
