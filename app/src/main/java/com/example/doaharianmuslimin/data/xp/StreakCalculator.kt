package com.example.doaharianmuslimin.data.xp

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

data class StreakStateSnapshot(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalActiveDays: Int = 0,
    val lastActiveDate: String? = null,
    val lastBridgedDate: String? = null,
    val streakProtectionCount: Int = 0,
    val lastProtectionMilestoneStreak: Int = 0,
    val hasRecoveredFromBreak: Boolean = false
)

data class StreakEvaluationResult(
    val state: StreakStateSnapshot,
    val newlyProtectedDates: List<String>,
    val wasStreakBroken: Boolean
)

object StreakCalculator {

    const val MAX_STREAK_PROTECTION = 2
    const val STREAK_DAYS_PER_PROTECTION = 7

    /**
     * Menghitung selisih hari kalender (b - a) untuk format yyyy-MM-dd.
     */
    fun daysBetween(dateA: String, dateB: String): Int {
        val millisA = parseDateToUtcDayMillis(dateA) ?: return 0
        val millisB = parseDateToUtcDayMillis(dateB) ?: return 0
        val diff = millisB - millisA
        return (diff / 86_400_000L).toInt()
    }

    fun addDays(dateStr: String, days: Int): String {
        val millis = parseDateToUtcDayMillis(dateStr) ?: return dateStr
        val cal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
            add(Calendar.DAY_OF_YEAR, days)
        }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun parseDateToUtcDayMillis(dateStr: String): Long? {
        val parts = dateStr.split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        val cal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        return cal.timeInMillis
    }

    /**
     * Mengevaluasi kondisi streak pada tanggal [todayDate], menerapkan Streak Protection otomatis
     * untuk hari yang terlewat jika stok tersedia, atau memutus streak jika stok habis.
     */
    fun evaluateForDate(
        snapshot: StreakStateSnapshot,
        todayDate: String
    ): StreakEvaluationResult {
        val anchorDate = snapshot.lastBridgedDate ?: snapshot.lastActiveDate
        if (anchorDate == null || snapshot.currentStreak <= 0) {
            return StreakEvaluationResult(snapshot, emptyList(), false)
        }

        val gapDays = daysBetween(anchorDate, todayDate)
        if (gapDays <= 1) {
            // 0 = hari yang sama, 1 = kemarin aktif/dilindungi, <0 = perubahan jam mundur
            return StreakEvaluationResult(snapshot, emptyList(), false)
        }

        var streak = snapshot.currentStreak
        var protection = snapshot.streakProtectionCount.coerceIn(0, MAX_STREAK_PROTECTION)
        var milestone = snapshot.lastProtectionMilestoneStreak
        var bridgedDate = anchorDate
        val protectedDates = mutableListOf<String>()
        var broken = false

        // Periksa setiap hari yang terlewat dari (anchor + 1) hingga (today - 1)
        for (offset in 1 until gapDays) {
            val missedDate = addDays(anchorDate, offset)
            if (protection > 0) {
                protection -= 1
                protectedDates.add(missedDate)
                bridgedDate = missedDate
            } else {
                streak = 0
                milestone = 0
                broken = true
                bridgedDate = addDays(todayDate, -1)
                break
            }
        }

        val updated = snapshot.copy(
            currentStreak = streak,
            streakProtectionCount = protection,
            lastProtectionMilestoneStreak = milestone,
            lastBridgedDate = bridgedDate
        )
        return StreakEvaluationResult(updated, protectedDates, broken)
    }

    /**
     * Mencatat satu aktivitas yang memenuhi syarat streak pada [todayDate].
     * Aktivitas ganda di hari yang sama tidak menambah angka streak atau mengurangi stok perlindungan.
     */
    fun recordQualifyingActivity(
        snapshot: StreakStateSnapshot,
        todayDate: String,
        alreadyActiveOnTodayDate: Boolean
    ): StreakEvaluationResult {
        val eval = evaluateForDate(snapshot, todayDate)
        val current = eval.state

        if (alreadyActiveOnTodayDate || current.lastActiveDate == todayDate) {
            return eval
        }

        // Cegah manipulasi mundur tanggal merusak atau menggandakan streak
        if (current.lastActiveDate != null && daysBetween(current.lastActiveDate, todayDate) < 0) {
            return eval
        }

        val recovered = current.hasRecoveredFromBreak || (current.totalActiveDays > 0 && current.currentStreak == 0)
        val newStreak = current.currentStreak + 1
        val newTotalActiveDays = current.totalActiveDays + 1
        val newLongest = max(current.longestStreak, newStreak)

        var protection = current.streakProtectionCount.coerceIn(0, MAX_STREAK_PROTECTION)
        var milestone = current.lastProtectionMilestoneStreak

        while (newStreak >= milestone + STREAK_DAYS_PER_PROTECTION) {
            milestone += STREAK_DAYS_PER_PROTECTION
            if (protection < MAX_STREAK_PROTECTION) {
                protection += 1
            }
        }

        val updated = current.copy(
            currentStreak = newStreak,
            longestStreak = newLongest,
            totalActiveDays = newTotalActiveDays,
            lastActiveDate = todayDate,
            lastBridgedDate = todayDate,
            streakProtectionCount = protection,
            lastProtectionMilestoneStreak = milestone,
            hasRecoveredFromBreak = recovered
        )

        return StreakEvaluationResult(
            state = updated,
            newlyProtectedDates = eval.newlyProtectedDates,
            wasStreakBroken = eval.wasStreakBroken
        )
    }
}
