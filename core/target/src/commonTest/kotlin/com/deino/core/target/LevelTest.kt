package com.deino.core.target

import com.deino.core.target.domain.Level
import kotlin.test.Test
import kotlin.test.assertEquals

class LevelTest {
    @Test
    fun levelFollowsXpThresholds() {
        assertEquals(1, Level.of(0).number)
        assertEquals(1, Level.of(99).number)
        assertEquals(4, Level.of(500).number)
        assertEquals("Penjaga Subuh", Level.of(999).title)
        assertEquals(10, Level.of(50_000).number)
        assertEquals(null, Level.of(50_000).nextXp)
    }
}
