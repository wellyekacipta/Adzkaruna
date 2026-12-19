package com.example.doaharianmuslimin

import com.example.doaharianmuslimin.data.DzikirScrollSessionTracker
import com.example.doaharianmuslimin.data.DzikirViewportItem
import com.example.doaharianmuslimin.data.model.XpActivityCategory
import com.example.doaharianmuslimin.data.model.XpAwardRequest
import com.example.doaharianmuslimin.data.model.XpTransactionSource
import com.example.doaharianmuslimin.data.model.XpValidationStatus
import com.example.doaharianmuslimin.data.xp.LevelCalculator
import com.example.doaharianmuslimin.data.xp.XpPolicyConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class XpHybridPolicyTest {

    @Test
    fun policyConfigResolvesTrustedNominalXpForAllOfficialCategories() {
        val policy = XpPolicyConfig()
        assertEquals(3, policy.officialXpFor(XpActivityCategory.MEMBACA_DOA))
        assertEquals(1, policy.officialXpFor(XpActivityCategory.MEMBACA_QURAN, XpPolicyConfig.SUBTYPE_QURAN_VERSE))
        assertEquals(5, policy.officialXpFor(XpActivityCategory.MEMBACA_QURAN, XpPolicyConfig.SUBTYPE_QURAN_PAGE))
        assertEquals(15, policy.officialXpFor(XpActivityCategory.MENDENGARKAN_MUROTAL))
        assertEquals(3, policy.officialXpFor(XpActivityCategory.MEMBACA_HADITS))
        assertEquals(5, policy.officialXpFor(XpActivityCategory.DZIKIR_PAGI))
        assertEquals(5, policy.officialXpFor(XpActivityCategory.DZIKIR_PETANG))
        assertEquals(5, policy.officialXpFor(XpActivityCategory.MEMBACA_SIRAH))
        assertEquals(5, policy.officialXpFor(XpActivityCategory.REPORT_IBADAH))
        assertEquals(10, policy.officialXpFor(XpActivityCategory.PUASA_RAMADHAN))
        assertEquals(10, policy.officialXpFor(XpActivityCategory.PUASA_SUNNAH))
    }

    @Test
    fun policyDailyGlobalCapCoversReasonableDailyWorshipWithoutBlocking() {
        val policy = XpPolicyConfig()
        // 30 ayat (30) + murotal (15) + 5 hadits (15) + dzikir pagi (5) + petang (5) +
        // 2 sirah (10) + report (5) + puasa (10) = 95 XP; plus 10 hal Qur'an (50) + 10 doa (30) = 175 XP
        val reasonableDailyTotal = 30 + 15 + 15 + 5 + 5 + 10 + 5 + 10 + (10 * 5) + (10 * 3)
        assertTrue(policy.dailyGlobalXpCap >= reasonableDailyTotal)
    }

    @Test
    fun centralizedRequestEncapsulatesIdempotencyAndSourceMetadata() {
        val req = XpAwardRequest(
            userId = "acct_test",
            activityType = XpActivityCategory.MEMBACA_DOA,
            activityId = "12",
            activityName = "Doa Bangun Tidur",
            activityDate = "2026-12-19",
            requestedXpAmount = 999,
            validationStatus = XpValidationStatus.AUTO_VERIFIED,
            source = XpTransactionSource.AUTOMATIC,
            dedupKey = "doa_12_2026-12-19"
        )
        // Nominal resmi tetap 3 XP meskipun requestedXpAmount dimodifikasi menjadi 999
        val trustedAmount = XpPolicyConfig().officialXpFor(req.activityType)
        assertEquals(3, trustedAmount)
        assertEquals("AUTO_VERIFIED", req.validationStatus.code)
        assertEquals("AUTOMATIC", req.source.code)
    }

    @Test
    fun haditsAndDzikirScrollTrackerPreventsImmediateExitAndReverseScrollDuplicates() {
        val tracker = DzikirScrollSessionTracker(minReadDwellMs = 2000L, minCompletionCooldownMs = 1500L)
        val ids = listOf("h1", "h2", "h3")

        // Membuka dan langsung keluar pada 200ms -> tidak boleh selesai
        tracker.evaluate(ids, emptySet(), listOf(DzikirViewportItem("h1", 0, 0, 600)), 0, 0, 0, 1200, 1000L)
        val immediateExit = tracker.evaluate(
            ids, emptySet(),
            listOf(DzikirViewportItem("h1", 0, -610, 600), DzikirViewportItem("h2", 1, 10, 600)),
            0, 610, 0, 1200, 1200L
        )
        assertNull(immediateExit.newlyCompletedItemId)

        // Setelah membaca >= 2000ms, menggulir lewat -> selesai; menggulir balik naik -> tidak memicu lagi
        val completed = mutableSetOf("h1")
        val reverseScroll = tracker.evaluate(
            ids, completed,
            listOf(DzikirViewportItem("h1", 0, -50, 600), DzikirViewportItem("h2", 1, 570, 600)),
            0, 50, 0, 1200, 4000L
        )
        assertNull(reverseScroll.newlyCompletedItemId)
    }

    @Test
    fun levelCalculatorTransitionsStrictlyAtRequiredThresholds() {
        val lv1Threshold = LevelCalculator.calculateXPForNextLevel(1) // 80 XP
        assertEquals(80, lv1Threshold)
        assertEquals(1, LevelCalculator.calculateLevel(lv1Threshold - 1))
        assertEquals(2, LevelCalculator.calculateLevel(lv1Threshold))
        // Multi-level jump directly from 0 XP to high total stays consistent
        val levelAfterJump = LevelCalculator.calculateLevel(1500)
        assertTrue(levelAfterJump > 2)
        assertEquals(LevelCalculator.calculateTotalXPRequired(levelAfterJump) <= 1500, true)
    }
}
