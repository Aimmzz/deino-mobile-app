package com.deino.core.doa

import com.deino.core.doa.domain.DoaCategory
import kotlin.test.Test
import kotlin.test.assertEquals

class DoaCategoryTest {
    @Test
    fun groupsMapToCategories() {
        assertEquals(DoaCategory.Harian, DoaCategory.of("Doa Sebelum dan Sesudah Tidur"))
        assertEquals(DoaCategory.Harian, DoaCategory.of("Doa Keluar Dan Masuk Rumah"))
        assertEquals(DoaCategory.Sholat, DoaCategory.of("Beberapa Doa Terkait Shalat"))
        assertEquals(DoaCategory.Perjalanan, DoaCategory.of("Doa Perjalanan"))
        assertEquals(DoaCategory.Keluarga, DoaCategory.of("Doa Terkait Istri Dan Anak"))
        assertEquals(DoaCategory.Perlindungan, DoaCategory.of("Doa Berlindung Dari Keburukan"))
        assertEquals(DoaCategory.Lainnya, DoaCategory.of("Doa Memohon Ilmu"))
    }
}

class DzikirSetTest {
    @Test
    fun setsAreLoadedWithCounts() {
        val after = com.deino.core.doa.domain.DzikirSet.AfterPrayer.items
        assertEquals(13, after.size)
        assertEquals(listOf(33, 33, 33), after.filter { it.title in setOf("Tasbih", "Tahmid", "Takbir") }.map { it.count })
        assertEquals(19, com.deino.core.doa.domain.DzikirSet.Morning.items.size)
        assertEquals(19, com.deino.core.doa.domain.DzikirSet.Evening.items.size)
        assertEquals(100, com.deino.core.doa.domain.DzikirSet.Morning.items.last().count)
    }

    @Test
    fun suggestedSetFollowsTimeOfDay() {
        assertEquals(com.deino.core.doa.domain.DzikirSet.Morning, com.deino.core.doa.domain.DzikirSet.suggestedAt(5))
        assertEquals(com.deino.core.doa.domain.DzikirSet.Evening, com.deino.core.doa.domain.DzikirSet.suggestedAt(16))
        assertEquals(com.deino.core.doa.domain.DzikirSet.AfterPrayer, com.deino.core.doa.domain.DzikirSet.suggestedAt(12))
    }

    @Test
    fun extraNotesAreDetected() {
        val items = com.deino.core.doa.domain.DzikirSet.AfterPrayer.items
        assertEquals(false, items.first().hasExtraNote)
        assertEquals(true, items.last().hasExtraNote)
    }
}
