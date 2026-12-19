package com.example.doaharianmuslimin

import com.example.doaharianmuslimin.data.DzikirPagiPetangRepository
import com.example.doaharianmuslimin.data.KhgtCalendarRepository
import com.example.doaharianmuslimin.data.SirahRepository
import com.example.doaharianmuslimin.data.model.BadgeStatsSnapshot
import com.example.doaharianmuslimin.data.model.XpActivityCategory
import com.example.doaharianmuslimin.data.xp.BadgeDefinitions
import com.example.doaharianmuslimin.data.xp.LevelCalculator
import com.example.doaharianmuslimin.data.xp.StreakCalculator
import com.example.doaharianmuslimin.data.xp.StreakStateSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XpSystemTest {

    @Test
    fun levelFormulaMatchesOfficialSpecificationExamples() {
        assertEquals(80L, LevelCalculator.calculateXPForNextLevel(1))
        assertEquals(126L, LevelCalculator.calculateXPForNextLevel(10))
        assertEquals(345L, LevelCalculator.calculateXPForNextLevel(50))
        assertEquals(655L, LevelCalculator.calculateXPForNextLevel(100))
        assertEquals(1395L, LevelCalculator.calculateXPForNextLevel(200))
        assertEquals(4575L, LevelCalculator.calculateXPForNextLevel(500))
        assertEquals(13054L, LevelCalculator.calculateXPForNextLevel(999))
        assertEquals(0L, LevelCalculator.calculateXPForNextLevel(1000))
    }

    @Test
    fun levelCalculatorHandlesCumulativeProgressMultiLevelJumpAndMaxLevel1000() {
        val xpForLevel10 = LevelCalculator.calculateTotalXPRequired(10)
        assertEquals(10, LevelCalculator.calculateLevel(xpForLevel10))
        assertEquals(0L, LevelCalculator.calculateXPProgress(xpForLevel10).xpInCurrentLevel)
        assertEquals(126L, LevelCalculator.calculateRemainingXP(xpForLevel10))

        // Multi-level jump from 0 XP straight past Level 5
        val xpForLevel5 = LevelCalculator.calculateTotalXPRequired(5)
        assertEquals(5, LevelCalculator.calculateLevel(xpForLevel5 + 15L))
        assertEquals(15L, LevelCalculator.calculateXPProgress(xpForLevel5 + 15L).xpInCurrentLevel)

        // Level 1.000 (LEVEL MAX): progress bar full, XP keeps accumulating, level capped at 1.000
        val xpForMax = LevelCalculator.calculateTotalXPRequired(1000)
        val atMax = LevelCalculator.calculateXPProgress(xpForMax + 50000L)
        assertEquals(1000, atMax.level)
        assertTrue(atMax.isMaxLevel)
        assertEquals(1.0f, atMax.progressFraction, 0.0001f)
        assertEquals(xpForMax + 50000L, atMax.totalXp)
        assertEquals(0L, atMax.remainingXp)
    }

    @Test
    fun streakAndProtectionWorkAccordingToRules() {
        var state = StreakStateSnapshot()
        val startDate = "2026-12-01"

        // 7 consecutive days earn 1 protection
        for (i in 0 until 7) {
            val d = StreakCalculator.addDays(startDate, i)
            val res = StreakCalculator.recordQualifyingActivity(state, d, alreadyActiveOnTodayDate = false)
            state = res.state
        }
        assertEquals(7, state.currentStreak)
        assertEquals(1, state.streakProtectionCount)

        // Additional activity on same day does not increase streak or consume protection
        val sameDay = StreakCalculator.recordQualifyingActivity(state, "2026-12-07", alreadyActiveOnTodayDate = true)
        assertEquals(7, sameDay.state.currentStreak)
        assertEquals(1, sameDay.state.streakProtectionCount)

        // Reach 14 days -> 2 protections (max 2)
        for (i in 7 until 14) {
            val d = StreakCalculator.addDays(startDate, i)
            state = StreakCalculator.recordQualifyingActivity(state, d, alreadyActiveOnTodayDate = false).state
        }
        assertEquals(14, state.currentStreak)
        assertEquals(2, state.streakProtectionCount)

        // Reach 21 days -> still capped at max 2 protections
        for (i in 14 until 21) {
            val d = StreakCalculator.addDays(startDate, i)
            state = StreakCalculator.recordQualifyingActivity(state, d, alreadyActiveOnTodayDate = false).state
        }
        assertEquals(21, state.currentStreak)
        assertEquals(2, state.streakProtectionCount)

        // Miss 1 day (2026-12-22 missed, activity on 2026-12-23) -> protection auto consumed, streak preserved and increments
        val afterOneMissed = StreakCalculator.recordQualifyingActivity(state, "2026-12-23", alreadyActiveOnTodayDate = false)
        assertEquals(listOf("2026-12-22"), afterOneMissed.newlyProtectedDates)
        assertEquals(1, afterOneMissed.state.streakProtectionCount)
        assertEquals(22, afterOneMissed.state.currentStreak)
        assertFalse(afterOneMissed.wasStreakBroken)

        // Miss 2 days when only 1 protection remains -> streak breaks
        val afterTwoMissed = StreakCalculator.evaluateForDate(afterOneMissed.state, "2026-12-26")
        assertTrue(afterTwoMissed.wasStreakBroken)
        assertEquals(0, afterTwoMissed.state.currentStreak)
        assertEquals(0, afterTwoMissed.state.streakProtectionCount)

        // Recovering after break sets hasRecoveredFromBreak = true
        val recovered = StreakCalculator.recordQualifyingActivity(afterTwoMissed.state, "2026-12-26", alreadyActiveOnTodayDate = false)
        assertEquals(1, recovered.state.currentStreak)
        assertTrue(recovered.state.hasRecoveredFromBreak)
    }

    @Test
    fun officialActivityCategoriesAndBadgeDefinitionsMatchSpec() {
        assertEquals(10, XpActivityCategory.entries.size)
        assertTrue("Expected at least 30 badges", BadgeDefinitions.allBadges.size >= 30)

        val requiredBadgeTitles = listOf(
            "Langkah Pertama", "Subuh 7 Hari", "Seminggu Konsisten", "Streak 30",
            "Streak 100", "Setengah Tahun", "Istiqamah 365", "Kembali Melangkah",
            "Ayat Pertama", "Pencinta Al-Qur'an", "Seribu Ayat", "Satu Juz",
            "Khatam Juz 1", "Khatam 5 Juz", "Khatam 10 Juz", "Setengah Perjalanan", "Khatam Al-Qur'an",
            "Dzikir Pertama", "Pagi yang Bermakna", "Senja Penuh Dzikir", "Penjaga Dzikir",
            "Kolektor Doa", "Seratus Doa",
            "Pelajar Muslim", "Haus Ilmu", "Pencari Ilmu", "Hadits Pertama", "Pembaca Sirah",
            "Seribu XP", "Sepuluh Ribu XP"
        )
        val actualTitles = BadgeDefinitions.allBadges.map { it.title }.toSet()
        requiredBadgeTitles.forEach { expected ->
            assertTrue("Missing required badge: $expected", expected in actualTitles)
        }

        val snap = BadgeStatsSnapshot(
            totalXp = 10000L,
            longestStreak = 365,
            totalActiveDays = 365,
            hasRecoveredFromBreak = true,
            subuhOnTimeDays = 7,
            reportIbadahDays = 7,
            puasaDays = 3,
            totalAyatRead = 1000,
            quranActiveDays = 7,
            completedJuzCount = 30,
            isJuz1Completed = true,
            totalDzikirSessions = 14,
            totalDzikirPagi = 7,
            totalDzikirPetang = 7,
            totalBothDzikirDays = 10,
            uniqueDoaCompleted = 25,
            totalDoaCompleted = 100,
            totalHaditsCompleted = 25,
            totalSirahCompleted = 10,
            totalMurotalCompleted = 1
        )
        BadgeDefinitions.allBadges.forEach { def ->
            val progress = BadgeDefinitions.currentProgressFor(def.id, snap)
            assertTrue("Badge ${def.title} should be unlocked in max snapshot", progress >= def.targetProgress)
        }
    }

    @Test
    fun dzikirSirahAndCalendarDataAreValid() {
        assertTrue(DzikirPagiPetangRepository.pagiItems.isNotEmpty())
        assertTrue(DzikirPagiPetangRepository.petangItems.isNotEmpty())
        assertTrue(SirahRepository.chapters.size >= 10)

        val days2026 = KhgtCalendarRepository.generateComputedKhgtYear(2026)
        assertTrue(days2026.any { it.isRamadan })
        assertTrue(days2026.any { it.isAyyamulBidh })
        assertTrue(days2026.any { it.isSeninKamis })
    }
}
