package com.example.doaharianmuslimin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.model.ArabicFontStyle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MenuDoaNavigationInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeMenuDoaOpensDoaScreenCategoryAndDetailAndFontSyncsAcrossDoaAndDzikir() {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = PreferencesManager(targetContext)
        prefs.setArabicFontStyle(ArabicFontStyle.RASM_UTSMANI)

        // 1. Tunggu Home muncul setelah SplashScreen
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Layanan Utama").fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Klik Menu Doa pada halaman Home
        composeRule.onNodeWithText("Doa").performClick()

        // 3. Pastikan Halaman Doa Harian terbuka beserta daftar kategori dan doa
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Kumpulan 509 Doa Shahih").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Kumpulan 509 Doa Shahih").assertIsDisplayed()
        composeRule.onNodeWithText("Semua (509)").assertIsDisplayed()

        // 4. Buka kategori doa & buka salah satu detail doa
        composeRule.onAllNodesWithText("Tidur & Bangun", substring = true).onFirst().performClick()
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText("Doa Tidur 2 (Ayat Kursi)", substring = true)
            .onFirst()
            .performClick()

        // 5. Pastikan seluruh konten detail tampil (Judul, Arab, Pelafalan, Artinya, Sumber)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Sumber:", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Pelafalan (Latin):", substring = true).onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Artinya:", substring = true).onFirst().assertIsDisplayed()

        // 6. Ganti Font Arab secara real-time melalui PreferencesManager global
        composeRule.runOnUiThread {
            prefs.setArabicFontStyle(ArabicFontStyle.ISEP_MISBAH)
        }
        composeRule.waitForIdle()
        assertEquals(ArabicFontStyle.ISEP_MISBAH, PreferencesManager.observeArabicFontStyle(targetContext).value)

        // 7. Tutup Detail & kembali ke Home
        composeRule.onNodeWithContentDescription("Tutup").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Kembali").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Layanan Utama").fetchSemanticsNodes().isNotEmpty()
        }

        // 8. Buka Menu Dzikir (Tab Pagi & Petang) dan pastikan preferensi font global tetap sinkron
        composeRule.onNodeWithText("Dzikir").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Dzikir Pagi").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Dzikir Petang").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("DZIKIR PETANG").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(ArabicFontStyle.ISEP_MISBAH, PreferencesManager(targetContext).getArabicFontStyle())
    }
}
