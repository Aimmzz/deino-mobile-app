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
