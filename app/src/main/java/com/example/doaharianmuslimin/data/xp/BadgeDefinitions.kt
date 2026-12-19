package com.example.doaharianmuslimin.data.xp

import com.example.doaharianmuslimin.data.model.BadgeCategory
import com.example.doaharianmuslimin.data.model.BadgeDefinition
import com.example.doaharianmuslimin.data.model.BadgeStatsSnapshot

object BadgeDefinitions {

    val allBadges: List<BadgeDefinition> = listOf(
        // ==================== A. KONSISTENSI ====================
        BadgeDefinition(
            id = "konsistensi_langkah_pertama",
            title = "Langkah Pertama",
            description = "Menyelesaikan aktivitas ibadah pertama kali.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "konsistensi_subuh_7_hari",
            title = "Subuh 7 Hari",
            description = "Melaporkan Sholat Subuh tepat waktu/berjamaah di Report Ibadah selama 7 hari.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 7
        ),
        BadgeDefinition(
            id = "konsistensi_seminggu",
            title = "Seminggu Konsisten",
            description = "Menjaga streak harian selama 7 hari berturut-turut.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 7
        ),
        BadgeDefinition(
            id = "konsistensi_streak_30",
            title = "Streak 30",
            description = "Menjaga streak harian selama 30 hari berturut-turut.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 30
        ),
        BadgeDefinition(
            id = "konsistensi_streak_100",
            title = "Streak 100",
            description = "Menjaga streak harian selama 100 hari berturut-turut.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 100
        ),
        BadgeDefinition(
            id = "konsistensi_setengah_tahun",
            title = "Setengah Tahun",
            description = "Menjaga streak harian selama 180 hari berturut-turut.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 180
        ),
        BadgeDefinition(
            id = "konsistensi_istiqamah_365",
            title = "Istiqamah 365",
            description = "Menjaga streak harian selama 365 hari berturut-turut.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 365
        ),
        BadgeDefinition(
            id = "konsistensi_kembali_melangkah",
            title = "Kembali Melangkah",
            description = "Kembali menyelesaikan aktivitas ibadah setelah streak terputus.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "konsistensi_pelapor_amanah",
            title = "Pelapor Amanah",
            description = "Mengirimkan Report Ibadah harian sebanyak 7 hari.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 7
        ),
        BadgeDefinition(
            id = "konsistensi_pejuang_puasa",
            title = "Pejuang Puasa",
            description = "Melaporkan puasa Ramadhan atau puasa sunnah selama 3 hari.",
            category = BadgeCategory.KONSISTENSI,
            targetProgress = 3
        ),

        // ==================== B. AL-QUR'AN ====================
        BadgeDefinition(
            id = "quran_ayat_pertama",
            title = "Ayat Pertama",
            description = "Menyelesaikan pembacaan ayat Al-Qur'an pertama.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "quran_pencinta",
            title = "Pencinta Al-Qur'an",
            description = "Membaca Al-Qur'an pada 7 hari berbeda.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 7
        ),
        BadgeDefinition(
            id = "quran_seribu_ayat",
            title = "Seribu Ayat",
            description = "Menyelesaikan pembacaan 1.000 ayat Al-Qur'an.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 1000
        ),
        BadgeDefinition(
            id = "quran_satu_juz",
            title = "Satu Juz",
            description = "Menyelesaikan seluruh halaman pada 1 Juz Al-Qur'an.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "quran_khatam_juz_1",
            title = "Khatam Juz 1",
            description = "Menyelesaikan seluruh halaman Juz 1 (Al-Fatihah - Al-Baqarah 141).",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "quran_khatam_5_juz",
            title = "Khatam 5 Juz",
            description = "Menyelesaikan 5 Juz Al-Qur'an.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 5
        ),
        BadgeDefinition(
            id = "quran_khatam_10_juz",
            title = "Khatam 10 Juz",
            description = "Menyelesaikan 10 Juz Al-Qur'an.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 10
        ),
        BadgeDefinition(
            id = "quran_setengah_perjalanan",
            title = "Setengah Perjalanan",
            description = "Menyelesaikan 15 Juz Al-Qur'an.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 15
        ),
        BadgeDefinition(
            id = "quran_khatam_30_juz",
            title = "Khatam Al-Qur'an",
            description = "Menyelesaikan seluruh 30 Juz Al-Qur'an.",
            category = BadgeCategory.AL_QURAN,
            targetProgress = 30
        ),

        // ==================== C. DZIKIR DAN DOA ====================
        BadgeDefinition(
            id = "dzikir_pertama",
            title = "Dzikir Pertama",
            description = "Menyelesaikan rangkaian Dzikir Pagi atau Dzikir Petang pertama kali.",
            category = BadgeCategory.DZIKIR_DAN_DOA,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "dzikir_pagi_bermakna",
            title = "Pagi yang Bermakna",
            description = "Menyelesaikan rangkaian Dzikir Pagi sebanyak 7 kali.",
            category = BadgeCategory.DZIKIR_DAN_DOA,
            targetProgress = 7
        ),
        BadgeDefinition(
            id = "dzikir_senja",
            title = "Senja Penuh Dzikir",
            description = "Menyelesaikan rangkaian Dzikir Petang sebanyak 7 kali.",
            category = BadgeCategory.DZIKIR_DAN_DOA,
            targetProgress = 7
        ),
        BadgeDefinition(
            id = "dzikir_penjaga",
            title = "Penjaga Dzikir",
            description = "Menyelesaikan Dzikir Pagi dan Petang di hari yang sama selama 10 hari.",
            category = BadgeCategory.DZIKIR_DAN_DOA,
            targetProgress = 10
        ),
        BadgeDefinition(
            id = "doa_kolektor",
            title = "Kolektor Doa",
            description = "Menyelesaikan pembacaan 25 doa berbeda.",
            category = BadgeCategory.DZIKIR_DAN_DOA,
            targetProgress = 25
        ),
        BadgeDefinition(
            id = "doa_seratus",
            title = "Seratus Doa",
            description = "Menyelesaikan pembacaan doa sebanyak 100 kali.",
            category = BadgeCategory.DZIKIR_DAN_DOA,
            targetProgress = 100
        ),

        // ==================== D. PEMBELAJARAN ====================
        BadgeDefinition(
            id = "belajar_pelajar_muslim",
            title = "Pelajar Muslim",
            description = "Menyelesaikan 5 materi pembelajaran Hadits atau Sirah Nabawiyah.",
            category = BadgeCategory.PEMBELAJARAN,
            targetProgress = 5
        ),
        BadgeDefinition(
            id = "belajar_haus_ilmu",
            title = "Haus Ilmu",
            description = "Menyelesaikan 25 bacaan Hadits.",
            category = BadgeCategory.PEMBELAJARAN,
            targetProgress = 25
        ),
        BadgeDefinition(
            id = "belajar_pencari_ilmu",
            title = "Pencari Ilmu",
            description = "Menyelesaikan 10 materi Sirah Nabawiyah.",
            category = BadgeCategory.PEMBELAJARAN,
            targetProgress = 10
        ),
        BadgeDefinition(
            id = "belajar_hadits_pertama",
            title = "Hadits Pertama",
            description = "Menyelesaikan bacaan Hadits pertama kali.",
            category = BadgeCategory.PEMBELAJARAN,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "belajar_pembaca_sirah",
            title = "Pembaca Sirah",
            description = "Menyelesaikan materi Sirah Nabawiyah pertama kali.",
            category = BadgeCategory.PEMBELAJARAN,
            targetProgress = 1
        ),
        BadgeDefinition(
            id = "belajar_pendengar_murotal",
            title = "Pendengar Murotal",
            description = "Menyelesaikan target mendengarkan murotal 60 menit dalam sehari.",
            category = BadgeCategory.PEMBELAJARAN,
            targetProgress = 1
        ),

        // ==================== E. XP ====================
        BadgeDefinition(
            id = "xp_seribu",
            title = "Seribu XP",
            description = "Mengumpulkan total 1.000 XP dari aktivitas ibadah.",
            category = BadgeCategory.XP,
            targetProgress = 1000
        ),
        BadgeDefinition(
            id = "xp_sepuluh_ribu",
            title = "Sepuluh Ribu XP",
            description = "Mengumpulkan total 10.000 XP dari aktivitas ibadah.",
            category = BadgeCategory.XP,
            targetProgress = 10000
        )
    )

    fun currentProgressFor(badgeId: String, stats: BadgeStatsSnapshot): Int {
        return when (badgeId) {
            "konsistensi_langkah_pertama" -> stats.totalActiveDays.coerceAtMost(1)
            "konsistensi_subuh_7_hari" -> stats.subuhOnTimeDays
            "konsistensi_seminggu" -> stats.longestStreak
            "konsistensi_streak_30" -> stats.longestStreak
            "konsistensi_streak_100" -> stats.longestStreak
            "konsistensi_setengah_tahun" -> stats.longestStreak
            "konsistensi_istiqamah_365" -> stats.longestStreak
            "konsistensi_kembali_melangkah" -> if (stats.hasRecoveredFromBreak) 1 else 0
            "konsistensi_pelapor_amanah" -> stats.reportIbadahDays
            "konsistensi_pejuang_puasa" -> stats.puasaDays

            "quran_ayat_pertama" -> stats.totalAyatRead
            "quran_pencinta" -> stats.quranActiveDays
            "quran_seribu_ayat" -> stats.totalAyatRead
            "quran_satu_juz" -> stats.completedJuzCount
            "quran_khatam_juz_1" -> if (stats.isJuz1Completed) 1 else 0
            "quran_khatam_5_juz" -> stats.completedJuzCount
            "quran_khatam_10_juz" -> stats.completedJuzCount
            "quran_setengah_perjalanan" -> stats.completedJuzCount
            "quran_khatam_30_juz" -> stats.completedJuzCount

            "dzikir_pertama" -> stats.totalDzikirSessions
            "dzikir_pagi_bermakna" -> stats.totalDzikirPagi
            "dzikir_senja" -> stats.totalDzikirPetang
            "dzikir_penjaga" -> stats.totalBothDzikirDays
            "doa_kolektor" -> stats.uniqueDoaCompleted
            "doa_seratus" -> stats.totalDoaCompleted

            "belajar_pelajar_muslim" -> stats.totalHaditsCompleted + stats.totalSirahCompleted
            "belajar_haus_ilmu" -> stats.totalHaditsCompleted
            "belajar_pencari_ilmu" -> stats.totalSirahCompleted
            "belajar_hadits_pertama" -> stats.totalHaditsCompleted
            "belajar_pembaca_sirah" -> stats.totalSirahCompleted
            "belajar_pendengar_murotal" -> stats.totalMurotalCompleted

            "xp_seribu" -> stats.totalXp.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            "xp_sepuluh_ribu" -> stats.totalXp.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            else -> 0
        }
    }
}
