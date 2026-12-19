package com.example.doaharianmuslimin.data.xp

import com.example.doaharianmuslimin.data.model.XpLevelProgress
import kotlin.math.roundToLong

object LevelCalculator {

    const val MIN_LEVEL = 1
    const val MAX_LEVEL = 1000

    /**
     * Formula resmi kebutuhan XP per level:
     * XP_REQUIRED(L) = ROUND(75 + (5 × L) + (0.008 × L²))
     */
    fun calculateXPForNextLevel(currentLevel: Int): Long {
        if (currentLevel >= MAX_LEVEL) return 0L
        val safeLevel = currentLevel.coerceAtLeast(MIN_LEVEL)
        val raw = 75.0 + (5.0 * safeLevel) + (0.008 * safeLevel.toDouble() * safeLevel.toDouble())
        return raw.roundToLong()
    }

    /**
     * Menghitung total XP kumulatif yang dibutuhkan untuk mencapai [targetLevel] dari Level 1.
     */
    fun calculateTotalXPRequired(targetLevel: Int): Long {
        val clamped = targetLevel.coerceIn(MIN_LEVEL, MAX_LEVEL)
        var total = 0L
        for (lvl in MIN_LEVEL until clamped) {
            total += calculateXPForNextLevel(lvl)
        }
        return total
    }

    /**
     * Menghitung level pengguna secara dinamis berdasarkan total XP kumulatif.
     * Menangani lonjakan beberapa level sekaligus dan dibatasi maksimal Level 1.000.
     */
    fun calculateLevel(totalXp: Long): Int {
        var remaining = totalXp.coerceAtLeast(0L)
        var level = MIN_LEVEL
        while (level < MAX_LEVEL) {
            val required = calculateXPForNextLevel(level)
            if (remaining >= required) {
                remaining -= required
                level++
            } else {
                break
            }
        }
        return level
    }

    /**
     * Menghitung sisa XP yang dibutuhkan untuk naik ke level berikutnya.
     */
    fun calculateRemainingXP(totalXp: Long): Long {
        return calculateXPProgress(totalXp).remainingXp
    }

    /**
     * Menghitung progres lengkap level saat ini berdasarkan total XP kumulatif.
     */
    fun calculateXPProgress(totalXp: Long): XpLevelProgress {
        val safeTotal = totalXp.coerceAtLeast(0L)
        var remaining = safeTotal
        var level = MIN_LEVEL
        while (level < MAX_LEVEL) {
            val required = calculateXPForNextLevel(level)
            if (remaining >= required) {
                remaining -= required
                level++
            } else {
                val fraction = if (required > 0L) {
                    (remaining.toFloat() / required.toFloat()).coerceIn(0f, 1f)
                } else 1f
                return XpLevelProgress(
                    level = level,
                    isMaxLevel = false,
                    totalXp = safeTotal,
                    xpInCurrentLevel = remaining,
                    xpRequiredForNextLevel = required,
                    remainingXp = (required - remaining).coerceAtLeast(0L),
                    progressFraction = fraction
                )
            }
        }

        // Level 1.000 (LEVEL MAX): progress bar penuh, XP tetap dapat dikumpulkan
        return XpLevelProgress(
            level = MAX_LEVEL,
            isMaxLevel = true,
            totalXp = safeTotal,
            xpInCurrentLevel = 0L,
            xpRequiredForNextLevel = 0L,
            remainingXp = 0L,
            progressFraction = 1f
        )
    }
}
