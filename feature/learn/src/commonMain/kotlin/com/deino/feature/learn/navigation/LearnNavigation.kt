package com.deino.feature.learn.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.deino.feature.learn.LearnRoute
import com.deino.feature.learn.LessonRoute
import com.deino.feature.learn.TopicRoute
import kotlinx.serialization.Serializable

@Serializable
data object LearnDestination

@Serializable
data class LearnTopicDestination(val id: String)

@Serializable
data class LessonDestination(val id: String)

fun NavGraphBuilder.learnScreens(
    onBack: () -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onNextLesson: (String) -> Unit,
) {
    composable<LearnDestination> { LearnRoute(onBack = onBack, onOpenTopic = onOpenTopic, onOpenLesson = onOpenLesson) }
    composable<LearnTopicDestination> { entry ->
        TopicRoute(topicId = entry.toRoute<LearnTopicDestination>().id, onBack = onBack, onOpenLesson = onOpenLesson)
    }
    composable<LessonDestination> { entry ->
        LessonRoute(lessonId = entry.toRoute<LessonDestination>().id, onBack = onBack, onOpenLesson = onNextLesson)
    }
}
