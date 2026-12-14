package com.deino.feature.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deino.core.designsystem.component.DeinoButton
import com.deino.core.designsystem.component.DeinoButtonStyle
import com.deino.core.designsystem.component.DeinoProgressBar
import com.deino.core.designsystem.icon.DeinoIcons
import org.koin.compose.viewmodel.koinViewModel

/** Figma "Edukasi": kartu lanjutkan dan daftar topik. */
@Composable
fun LearnRoute(
    onBack: () -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    viewModel: LearnViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LearnScaffold("Edukasi", onBack) {
        val next = state.next
        val nextTopic = state.nextTopic()
        if (next != null && nextTopic != null) {
            ContinueCard(next, nextTopic, onOpen = { onOpenLesson(next.id) })
        } else {
            Text(
                "Semua pelajaran sudah selesai. Masya Allah!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text("Topik", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        state.topics.forEach { progress -> TopicRow(progress, onClick = { onOpenTopic(progress.topic.id) }) }
        Text(
            "Materi disusun ringkas sebagai pengantar. Untuk pembahasan lengkap, belajarlah kepada guru atau ustadz.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun TopicRoute(topicId: String, onBack: () -> Unit, onOpenLesson: (String) -> Unit, viewModel: LearnViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val topic = LessonContent.topics.firstOrNull { it.id == topicId } ?: return
    LearnScaffold(topic.title, onBack) {
        topic.lessons.forEachIndexed { index, lesson ->
            val done = lesson.id in state.completed
            Surface(
                onClick = { onOpenLesson(lesson.id) },
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val colors = MaterialTheme.colorScheme
                    Box(
                        Modifier.size(36.dp).background(if (done) colors.primary else colors.surfaceContainerHigh, CircleShape),
                        Alignment.Center,
                    ) {
                        if (done) {
                            Icon(DeinoIcons.Check, contentDescription = "Selesai", tint = colors.onPrimary, modifier = Modifier.size(18.dp))
                        } else {
                            Text("${index + 1}", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${lesson.minutes} menit", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Icon(DeinoIcons.ArrowRight, contentDescription = null, tint = colors.outline, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun LessonRoute(
    lessonId: String,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    viewModel: LearnViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lesson = LessonContent.lesson(lessonId) ?: return
    val topic = LessonContent.topicOf(lessonId) ?: return
    val done = lesson.id in state.completed
    val next = nextLessonAfter(lesson.id)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text(topic.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.onSurfaceVariant)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(lesson.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(lesson.intro, style = MaterialTheme.typography.bodyLarge)
            lesson.steps.forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(28.dp).background(colors.primaryContainer, CircleShape), Alignment.Center) {
                        Text("${index + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = colors.primary)
                    }
                    Text(step, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(top = 2.dp))
                }
            }
            if (lesson.notes.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().background(colors.surfaceContainerLowest, MaterialTheme.shapes.large).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    lesson.notes.forEach { note ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.padding(top = 8.dp).size(6.dp).background(colors.primary, CircleShape))
                            Text(note, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            lesson.source?.let {
                Text("Dalil: $it", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!done) {
                DeinoButton(
                    text = if (next != null) "Selesai, lanjut" else "Tandai selesai",
                    onClick = {
                        viewModel.setCompleted(lesson.id, true)
                        if (next != null) onOpenLesson(next.id) else onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (next != null) {
                DeinoButton(text = "Pelajaran berikutnya", onClick = { onOpenLesson(next.id) }, modifier = Modifier.fillMaxWidth())
            } else {
                DeinoButton(text = "Kembali ke topik", onClick = onBack, style = DeinoButtonStyle.Outline, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun LearnScaffold(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(DeinoIcons.ArrowLeft, contentDescription = "Kembali") }
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

@Composable
private fun ContinueCard(lesson: Lesson, progress: TopicProgress, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val number = progress.topic.lessons.indexOfFirst { it.id == lesson.id } + 1
    Surface(shape = MaterialTheme.shapes.extraLarge, color = colors.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (progress.done == 0 && number == 1) "Mulai belajar" else "Lanjutkan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
            Text(lesson.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(
                "${progress.topic.title} · Pelajaran $number dari ${progress.total}, ${lesson.minutes} menit",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimaryContainer,
            )
            DeinoButton(text = "Buka pelajaran", onClick = onOpen, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
        }
    }
}

@Composable
private fun TopicRow(progress: TopicProgress, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier.size(40.dp).background(if (progress.isComplete) colors.primary else colors.primaryContainer, MaterialTheme.shapes.medium),
                Alignment.Center,
            ) {
                Icon(
                    if (progress.isComplete) DeinoIcons.Check else progress.topic.icon.vector(),
                    contentDescription = null,
                    tint = if (progress.isComplete) colors.onPrimary else colors.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(progress.topic.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                DeinoProgressBar(progress = progress.done.toFloat() / progress.total, modifier = Modifier.fillMaxWidth(), height = 6.dp)
                Text("${progress.done} dari ${progress.total} pelajaran", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

private fun TopicIcon.vector(): ImageVector = when (this) {
    TopicIcon.Wudhu -> DeinoIcons.Doa
    TopicIcon.Sholat -> DeinoIcons.Sholat
    TopicIcon.Puasa -> DeinoIcons.Moon
    TopicIcon.Quran -> DeinoIcons.Quran
}
