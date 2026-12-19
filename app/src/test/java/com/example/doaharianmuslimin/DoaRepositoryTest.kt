package com.example.doaharianmuslimin

import com.example.doaharianmuslimin.data.DoaRepository
import com.example.doaharianmuslimin.data.model.DoaCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DoaRepositoryTest {

    @Test
    fun doaListHasExpectedTotalAndUniqueIds() {
        val doas = DoaRepository.doaList
        assertEquals("Expected 39 existing + 470 Word prayers = 509 total", 509, doas.size)

        val uniqueIds = doas.map { it.id }.toSet()
        assertEquals("All prayer IDs must be unique", doas.size, uniqueIds.size)
        assertEquals((1..509).toSet(), uniqueIds)
    }

    @Test
    fun everyCategoryIsPopulatedAndHasClearTitle() {
        val grouped = DoaRepository.doaList.groupBy { it.category }
        assertEquals(
            "Every DoaCategory should have at least one prayer",
            DoaCategory.entries.toSet(),
            grouped.keys
        )
        DoaCategory.entries.forEach { category ->
            assertTrue("Category ${category.name} title must not be blank", category.title.isNotBlank())
            assertTrue("Category ${category.name} must contain items", grouped[category]?.isNotEmpty() == true)
        }
    }

    @Test
    fun everyDoaHasValidTitleContentAndArabicEncoding() {
        val arabicCharRegex = Regex("[\\u0600-\\u06FF]")
        DoaRepository.doaList.forEach { doa ->
            assertTrue("Doa #${doa.id} title must not be blank", doa.title.isNotBlank())
            assertTrue(
                "Doa #${doa.id} (${doa.title}) must have translation or Arabic text",
                doa.translation.isNotBlank() || doa.arabic.isNotBlank()
            )
            if (doa.arabic.isNotBlank()) {
                assertTrue(
                    "Doa #${doa.id} (${doa.title}) Arabic text should contain Arabic characters",
                    arabicCharRegex.containsMatchIn(doa.arabic)
                )
            }
            assertNotNull("getDoaById(${doa.id}) must resolve", DoaRepository.getDoaById(doa.id))
        }
    }

    @Test
    fun everyDoaLatinFollowsSkb1987AndLowercaseStandard() {
        val legacyDigraphOrVowelRegex = Regex("(aa|ii|uu|oo|dz|ts|dh|zh)")
        val indonesianInstructionMarkers = listOf(
            "Membaca ",
            "Apabila ",
            "Lantas ",
            "Bila ",
            "atau:",
            "c. Hendaklah",
            "d. Hendaklah",
            "Ucapan selamat",
            "Sedang orang",
            "Kepada ",
            "Maka jawabnya",
            "Untuk",
            "Sesungguhnya doa",
            "Sedang dzikir",
            "Dalam hadits",
            "Ketika menoleh",
            "(kemudian bershalawat"
        )

        DoaRepository.doaList.forEach { doa ->
            if (doa.latin.isBlank()) return@forEach

            // Extract pure transliteration segments (excluding non-Arabic Indonesian notes/labels)
            val latinLines = doa.latin.lines().mapNotNull { rawLine ->
                val line = rawLine.trim()
                if (line.isBlank()) {
                    null
                } else if (indonesianInstructionMarkers.any { line.startsWith(it) }) {
                    null
                } else if (line.contains("Membaca 10 ayat terakhir")) {
                    line.substringBefore("Membaca 10 ayat terakhir").trim()
                } else if (line.contains(", dengan memanjangkan") || line.contains(", tanpa memanjangkan")) {
                    line.substringBefore(",").trim()
                } else {
                    line
                }
            }

            latinLines.forEach { segment ->
                assertFalse(
                    "Doa #${doa.id} (${doa.title}) latin transliteration must be all lowercase: $segment",
                    segment.any { it.isUpperCase() }
                )
                assertFalse(
                    "Doa #${doa.id} (${doa.title}) contains straight apostrophe instead of ‘ / ’: $segment",
                    segment.contains('\'')
                )
                assertFalse(
                    "Doa #${doa.id} (${doa.title}) contains legacy non-SKB-1987 spelling: $segment",
                    legacyDigraphOrVowelRegex.containsMatchIn(segment)
                )
            }
        }
    }

    @Test
    fun dzikirListPreservesTasbihSubset() {
        val dzikir = DoaRepository.dzikirList
        assertTrue("dzikirList must not be empty", dzikir.isNotEmpty())
        assertTrue("dzikirList must remain scoped to original tasbih subset", dzikir.all { it.id <= 39 })
    }
}
