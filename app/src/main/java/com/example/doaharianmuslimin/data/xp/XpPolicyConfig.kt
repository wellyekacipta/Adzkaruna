package com.example.doaharianmuslimin.data.xp

import com.example.doaharianmuslimin.data.model.XpActivityCategory

/**
 * Konfigurasi kebijakan XP terpusat Adzkaruna.
 *
 * Seluruh nominal XP dan batas harian diambil dari konfigurasi terpercaya ini,
 * bukan dari payload UI/client secara langsung.
 *
 * Audit Batas XP Harian (dailyGlobalXpCap = 250 XP):
 * - Al-Qur'an ayat (maks 30 XP) + Murotal (15 XP) + Hadits (15 XP) +
 *   Dzikir Pagi (5 XP) + Dzikir Petang (5 XP) + Sirah (10 XP) +
 *   Report Ibadah (5 XP) + Puasa (10 XP) = 95 XP/hari.
 * - Tambahan bacaan wajar harian (mis. 20 halaman Al-Qur'an = 100 XP & ~18 Doa = 54 XP)
 *   berada di kisaran ~249 XP/hari. Batas global 250 XP/hari mencegah XP farming
 *   berlebihan tanpa menghambat aktivitas ibadah harian yang wajar.
 */
data class XpPolicyConfig(
    val dailyGlobalXpCap: Int = DEFAULT_DAILY_GLOBAL_XP_CAP,
    val quranVerseDailyCapXp: Int = XpRepository.QURAN_VERSE_DAILY_CAP_XP,
    val haditsDailyCapCount: Int = XpRepository.HADITS_DAILY_CAP_COUNT,
    val sirahDailyCapCount: Int = XpRepository.SIRAH_DAILY_CAP_COUNT,
    val burstWindowMs: Long = DEFAULT_BURST_WINDOW_MS,
    val maxDoaBurstInWindow: Int = DEFAULT_MAX_DOA_BURST_IN_WINDOW,
    val maxQuranVerseBurstInWindow: Int = DEFAULT_MAX_QURAN_BURST_IN_WINDOW
) {
    fun officialXpFor(category: XpActivityCategory, subType: String? = null): Int {
        return when (category) {
            XpActivityCategory.MEMBACA_DOA -> XpRepository.DOA_XP
            XpActivityCategory.MEMBACA_QURAN -> {
                if (subType == SUBTYPE_QURAN_PAGE) XpRepository.QURAN_PAGE_BONUS_XP
                else XpRepository.QURAN_VERSE_XP
            }
            XpActivityCategory.MENDENGARKAN_MUROTAL -> XpRepository.MUROTAL_XP
            XpActivityCategory.MEMBACA_HADITS -> XpRepository.HADITS_XP
            XpActivityCategory.DZIKIR_PAGI -> XpRepository.DZIKIR_PAGI_XP
            XpActivityCategory.DZIKIR_PETANG -> XpRepository.DZIKIR_PETANG_XP
            XpActivityCategory.MEMBACA_SIRAH -> XpRepository.SIRAH_XP
            XpActivityCategory.REPORT_IBADAH -> XpRepository.REPORT_IBADAH_XP
            XpActivityCategory.PUASA_RAMADHAN -> XpRepository.PUASA_XP
            XpActivityCategory.PUASA_SUNNAH -> XpRepository.PUASA_XP
        }
    }

    companion object {
        const val SUBTYPE_QURAN_VERSE = "QURAN_VERSE"
        const val SUBTYPE_QURAN_PAGE = "QURAN_PAGE"
        const val DEFAULT_DAILY_GLOBAL_XP_CAP = 250
        const val DEFAULT_BURST_WINDOW_MS = 10_000L
        const val DEFAULT_MAX_DOA_BURST_IN_WINDOW = 10
        const val DEFAULT_MAX_QURAN_BURST_IN_WINDOW = 35
    }
}
