package com.example.doaharianmuslimin

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.doaharianmuslimin.data.model.XpActivityCategory
import com.example.doaharianmuslimin.data.model.XpAwardRequest
import com.example.doaharianmuslimin.data.model.XpTransactionSource
import com.example.doaharianmuslimin.data.model.XpValidationStatus
import com.example.doaharianmuslimin.data.xp.XpPolicyConfig
import com.example.doaharianmuslimin.data.xp.XpRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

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

    @Test
    fun testAntiAbuseSpoofingConcurrencySegmentDedupAndDailyGlobalCap() {
        val dayMillis = 1797724800000L // 2026-12-20
        val account = xpRepo.getActiveAccountId()

        // 1. Payload xpAmount dimodifikasi -> engine tetap menggunakan nilai resmi (5 XP)
        val spoofed = xpRepo.awardXP(
            request = XpAwardRequest(
                userId = account,
                activityType = XpActivityCategory.DZIKIR_PAGI,
                activityId = "dzikir_pagi_session",
                activityName = "Menyelesaikan Rangkaian Dzikir Pagi",
                activityDate = xpRepo.getLocalDateKey(dayMillis),
                requestedXpAmount = 99999,
                validationStatus = XpValidationStatus.AUTO_VERIFIED,
                source = XpTransactionSource.AUTOMATIC,
                dedupKey = "dzikir_pagi_${xpRepo.getLocalDateKey(dayMillis)}"
            ),
            nowMillis = dayMillis
        )
        assertTrue(spoofed.awarded)
        assertEquals(5, spoofed.xpGained)

        // 2. Dua request bersamaan untuk aktivitas yang sama -> hanya 1 transaksi berhasil (tidak double reward)
        val executor = Executors.newFixedThreadPool(2)
        val latch = CountDownLatch(2)
        var awardedCount = 0
        val lock = Any()
        repeat(2) {
            executor.submit {
                val res = xpRepo.recordDoaCompleted(99, "Doa Uji Konkurensi", dayMillis)
                if (res.awarded) {
                    synchronized(lock) { awardedCount++ }
                }
                latch.countDown()
            }
        }
        latch.await()
        executor.shutdown()
        assertEquals(1, awardedCount)

        // 3. Murotal segment dedup: memutar segmen 0..5 detik berulang-ulang pada surah sama hanya dihitung sekali
        for (sec in 1..5) {
            xpRepo.recordMurotalSegmentPlayback(1, "Al-Fatihah", sec * 1000L, 1000L, dayMillis)
        }
        val afterFirstPass = xpRepo.getAccountStats(dayMillis).murotalListenedMinutesToday
        for (sec in 1..5) {
            xpRepo.recordMurotalSegmentPlayback(1, "Al-Fatihah", sec * 1000L, 1000L, dayMillis)
        }
        assertEquals(afterFirstPass, xpRepo.getAccountStats(dayMillis).murotalListenedMinutesToday)

        // 4. Configurable daily cap: saat batas tercapai, aktivitas tetap tercatat (0 XP) tanpa error
        xpRepo.updatePolicyConfig(XpPolicyConfig(dailyGlobalXpCap = 8))
        val cappedRes = xpRepo.recordQuranPageCompleted(10, "Al-Baqarah", emptyList(), dayMillis)
        assertFalse(cappedRes.awarded)
        assertEquals(0, cappedRes.xpGained)
        assertTrue(xpRepo.isQuranPageCompletedToday(10, xpRepo.getLocalDateKey(dayMillis)))
        assertTrue(xpRepo.getAuditLogCount() > 0)
        xpRepo.updatePolicyConfig(XpPolicyConfig())
    }

    @Test
    fun testSilentXpEventsEmitOnlyOnLevelUpOrBadge() = runBlocking {
        val day1Millis = 1797638400000L // 2026-12-19
        val emitted = mutableListOf<Int>()
        val collectJob: Job = launch(Dispatchers.Unconfined) {
            xpRepo.awardEvents.collect { res ->
                if (res.leveledUp || res.newlyUnlockedBadges.isNotEmpty()) {
                    emitted.add(res.newLevel)
                } else {
                    emitted.add(-1)
                }
            }
        }

        // First doa unlocks first-step badge; clear recorded events afterwards
        xpRepo.recordDoaCompleted(1, "Doa 1", day1Millis)
        emitted.clear()

        // Subsequent ordinary Doa gains (+3 XP each) without badge/level-up must stay silent on awardEvents
        val res2 = xpRepo.recordDoaCompleted(2, "Doa 2", day1Millis)
        val res3 = xpRepo.recordDoaCompleted(3, "Doa 3", day1Millis)
        assertTrue(res2.awarded)
        assertTrue(res3.awarded)
        assertFalse(res2.leveledUp)
        assertFalse(res3.leveledUp)
        assertTrue(emitted.isEmpty())

        // Transactions still recorded silently in database
        assertTrue(xpRepo.getXpHistory(nowMillis = day1Millis).size >= 3)
        collectJob.cancel()
    }
}
