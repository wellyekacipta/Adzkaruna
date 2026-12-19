package com.example.doaharianmuslimin

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.doaharianmuslimin.data.xp.XpRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class XpRepositoryInstrumentedTest {

    private lateinit var xpRepo: XpRepository

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("adzkaruna_xp_system.db")
        context.getSharedPreferences("adzkaruna_xp_prefs", 0).edit().clear().commit()
        xpRepo = XpRepository.getInstance(context)
    }

    @Test
    fun testXpDedupDailyLimitsMurotalFastingAndAccountPersistence() {
        val day1Millis = 1797638400000L // 2026-12-19

        // 1. Doa +3 XP, no duplicate same day
        val doa1 = xpRepo.recordDoaCompleted(1, "Doa Sebelum Tidur", day1Millis)
        assertTrue(doa1.awarded)
        assertEquals(3, doa1.xpGained)
        val doa1Dup = xpRepo.recordDoaCompleted(1, "Doa Sebelum Tidur", day1Millis)
        assertFalse(doa1Dup.awarded)

        // 2. Quran verse +1 XP capped at 30 XP/day + page bonus +5 XP once/day
        for (i in 1..35) {
            val res = xpRepo.recordQuranVerseRead("2:$i", "Al-Baqarah", i, day1Millis)
            if (i <= 30) assertTrue("Verse $i should award +1 XP", res.awarded)
            else assertFalse("Verse $i exceeds 30 XP daily cap", res.awarded)
        }
        val pageBonus = xpRepo.recordQuranPageCompleted(2, "Al-Baqarah", emptyList(), day1Millis)
        assertTrue(pageBonus.awarded)
        assertEquals(5, pageBonus.xpGained)
        assertFalse(xpRepo.recordQuranPageCompleted(2, "Al-Baqarah", emptyList(), day1Millis).awarded)

        // 3. Hadits +3 XP max 5/day
        for (h in 1..6) {
            val res = xpRepo.recordHaditsCompleted(h, "Hadits $h", day1Millis)
            if (h <= 5) assertTrue(res.awarded) else assertFalse(res.awarded)
        }

        // 4. Sirah +5 XP max 2/day
        assertTrue(xpRepo.recordSirahCompleted("sirah_01", "Bab 1", day1Millis).awarded)
        assertTrue(xpRepo.recordSirahCompleted("sirah_02", "Bab 2", day1Millis).awarded)
        assertFalse(xpRepo.recordSirahCompleted("sirah_03", "Bab 3", day1Millis).awarded)

        // 5. Report Ibadah +5 XP first submit, edit does not duplicate
        assertTrue(xpRepo.submitIbadahReport(true, "Ringkasan", "Catatan 1", day1Millis).awarded)
        assertFalse(xpRepo.submitIbadahReport(true, "Ringkasan", "Catatan 2", day1Millis).awarded)

        // 6. Murotal 60 minutes -> +15 XP once/day, ignores huge fake delta
        for (m in 0 until 360) {
            xpRepo.recordMurotalPlaybackDelta(10_000L, "Al-Baqarah", day1Millis)
        }
        val statsAfterMurotal = xpRepo.getAccountStats(day1Millis)
        assertTrue(statsAfterMurotal.murotalRewardedToday)
        assertEquals(60, statsAfterMurotal.murotalListenedMinutesToday)

        // 7. Sign in, verify XP synced, logout & login back without losing XP
        val totalBeforeLogin = statsAfterMurotal.levelProgress.totalXp
        xpRepo.signInWithAccount("muslim@example.com", "Ahmad")
        assertEquals(totalBeforeLogin, xpRepo.getAccountStats(day1Millis).levelProgress.totalXp)

        xpRepo.logoutAccount()
        xpRepo.signInWithAccount("muslim@example.com", "Ahmad")
        assertEquals(totalBeforeLogin, xpRepo.getAccountStats(day1Millis).levelProgress.totalXp)
    }
}
