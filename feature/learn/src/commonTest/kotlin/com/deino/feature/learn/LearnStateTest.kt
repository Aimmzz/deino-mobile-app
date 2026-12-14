package com.deino.feature.learn

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LearnStateTest {
    @Test
    fun lessonIdsAreUnique() {
        val ids = LessonContent.topics.flatMap { t -> t.lessons.map { it.id } }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun nextLessonFollowsProgress() {
        assertEquals("thaharah-1", learnState(emptySet()).next?.id)
        val thaharahDone = LessonContent.topics.first().lessons.map { it.id }.toSet()
        val state = learnState(thaharahDone + "sholat-1")
        assertEquals("sholat-2", state.next?.id)
        assertTrue(state.topics.first().isComplete)
        assertEquals(1, state.topics[1].done)
    }

    @Test
    fun nextLessonAfterStaysInTopic() {
        assertEquals("thaharah-2", nextLessonAfter("thaharah-1")?.id)
        assertNull(nextLessonAfter("thaharah-5"))
    }
}
