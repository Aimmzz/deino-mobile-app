package com.deino.feature.onboarding

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class TilawahQuizTest {
    @Test
    fun suggestionFollowsHabit() {
        assertEquals(0, TilawahQuiz.suggestedWeeklyIndex(fluency = 1, pagesPerSession = 10))
        assertEquals(0, TilawahQuiz.suggestedWeeklyIndex(fluency = 2, pagesPerSession = 0))
        assertEquals(0, TilawahQuiz.suggestedWeeklyIndex(fluency = 2, pagesPerSession = 1))
        assertEquals(1, TilawahQuiz.suggestedWeeklyIndex(fluency = 2, pagesPerSession = 5))
        assertEquals(3, TilawahQuiz.suggestedWeeklyIndex(fluency = 3, pagesPerSession = 20))
    }

    @Test
    fun khatamPlan() {
        val plan = KhatamPlan.of(21, LocalDate(2026, 12, 14))
        assertEquals(29, plan.weeks)
        assertEquals(LocalDate(2027, 7, 5), plan.finishDate)
        assertEquals(3, plan.pagesPerDay)
        assertEquals(87, KhatamPlan.of(7, LocalDate(2026, 12, 14)).weeks)
    }
}
