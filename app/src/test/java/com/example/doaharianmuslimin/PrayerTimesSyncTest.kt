package com.example.doaharianmuslimin

import com.example.doaharianmuslimin.data.PrayerTimesRepository
import com.example.doaharianmuslimin.data.model.PrayerSchedule
import com.example.doaharianmuslimin.data.model.PrayerTimeItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PrayerTimesSyncTest {

    private val bekasiSampleSchedule = PrayerSchedule(
        city = "KAB. BEKASI (Kemenag RI)",
        date = "2026-12-19",
        hijriDate = "Jadwal Resmi Kemenag",
        items = listOf(
            PrayerTimeItem("Imsak", "04:00", "الإمساك"),
            PrayerTimeItem("Subuh", "04:10", "الفجر"),
            PrayerTimeItem("Terbit", "05:28", "الشروق"),
            PrayerTimeItem("Dhuha", "05:56", "الضحى"),
            PrayerTimeItem("Dzuhur", "11:52", "الظهر"),
            PrayerTimeItem("Ashar", "15:18", "العصر"),
            PrayerTimeItem("Maghrib", "18:06", "المغرب"),
            PrayerTimeItem("Isya", "19:22", "العشاء")
        )
    )

    private fun timeAt(hour: Int, minute: Int, second: Int = 0): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 19)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun primaryFivePrayersContainOrderedFardhuAndSyncNextAndOngoingBetweenDzuhurAndAshar() {
        val now = timeAt(12, 17, 13)
        val five = PrayerTimesRepository.getPrimaryFivePrayers(bekasiSampleSchedule, now)

        assertEquals(listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya"), five.map { it.name })
        assertEquals(listOf("04:10", "11:52", "15:18", "18:06", "19:22"), five.map { it.time })
        assertTrue(five.first { it.name == "Ashar" }.isNext)
        assertEquals(1, five.count { it.isNext })

        val (countdown, nextName) = PrayerTimesRepository.getCountdownToNextPrayer(bekasiSampleSchedule, now)
        assertEquals("Ashar", nextName)
        assertEquals("03:00:47", countdown)
        assertEquals("Dzuhur", PrayerTimesRepository.getCurrentOngoingPrayerName(bekasiSampleSchedule, now))
    }

    @Test
    fun prayerSyncRollsOverAfterIsyaToSubuhNextDay() {
        val nightNow = timeAt(21, 0, 0)
        val five = PrayerTimesRepository.getPrimaryFivePrayers(bekasiSampleSchedule, nightNow)
        assertTrue(five.first { it.name == "Subuh" }.isNext)
        assertEquals("Isya", PrayerTimesRepository.getCurrentOngoingPrayerName(bekasiSampleSchedule, nightNow))

        val (countdown, nextName) = PrayerTimesRepository.getCountdownToNextPrayer(bekasiSampleSchedule, nightNow)
        assertEquals("Subuh", nextName)
        assertEquals("07:10:00", countdown)
    }
}
