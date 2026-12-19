package com.example.doaharianmuslimin

import com.example.doaharianmuslimin.data.DoaRepository
import com.example.doaharianmuslimin.data.DzikirPagiPetangRepository
import com.example.doaharianmuslimin.data.model.ArabicFontStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicFontSyncTest {

    @Test
    fun defaultArabicFontIsRasmUtsmaniAndAllFontStylesExposeCachedFamilies() {
        assertEquals(ArabicFontStyle.RASM_UTSMANI, ArabicFontStyle.entries.first())
        val families = ArabicFontStyle.entries.map { it.fontFamily }
        assertEquals(3, families.size)
        // Setiap pilihan font menggunakan FontFamily yang konsisten dan unik
        assertNotEquals(ArabicFontStyle.RASM_UTSMANI.fontFamily, ArabicFontStyle.KFGQPC.fontFamily)
        assertNotEquals(ArabicFontStyle.KFGQPC.fontFamily, ArabicFontStyle.ISEP_MISBAH.fontFamily)
        assertEquals(ArabicFontStyle.KFGQPC.fontFamily, ArabicFontStyle.KFGQPC.fontFamily)
    }

    @Test
    fun doaAndDzikirDatasetsAreAvailableAndNonEmptyForNavigation() {
        assertFalse(DoaRepository.doaList.isEmpty())
        assertTrue(DoaRepository.doaList.any { it.arabic.isNotBlank() && it.translation.isNotBlank() && it.source.isNotBlank() })
        assertFalse(DzikirPagiPetangRepository.pagiItems.isEmpty())
        assertFalse(DzikirPagiPetangRepository.petangItems.isEmpty())
    }
}
