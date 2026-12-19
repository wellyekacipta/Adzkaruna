package com.example.doaharianmuslimin.data.model

/**
 * Model Data untuk Respons Tanggal Hari Ini dari API KHGT Muhammadiyah
 * Endpoint: /api/calendar/today
 */
data class KhgtTodayData(
    val success: Boolean = true,
    val hijriFormatted: String = "",       // Contoh: "20 Jumadilakhir 1448 H KHGT"
    val masehiFormatted: String = "",      // Contoh: "SEN, 30 NOV 2026"
    val hijriDay: Int = 1,
    val hijriMonth: Int = 1,
    val hijriYear: Int = 1448,
    val hijriMonthName: String = "",
    val masehiDay: Int = 1,
    val masehiMonth: Int = 1,
    val masehiYear: Int = 2026,
    val dayName: String = "",
    val isOfflineCache: Boolean = false
)

/**
 * Model Data Sel Tanggal Kalender (Masehi & Hijriah KHGT)
 */
data class KhgtCalendarDay(
    val dateKey: String,                   // "YYYY-MM-DD"
    val masehiDay: Int,
    val masehiMonth: Int,
    val masehiYear: Int,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val hijriFormatted: String,            // Contoh: "1 Ramadan 1448 H"
    val hijriMonthName: String,
    val dayOfWeek: Int,                    // 1 = Ahad, 2 = Senin, ..., 7 = Sabtu
    val isToday: Boolean = false,
    val isAyyamulBidh: Boolean = false,    // Tanggal 13, 14, 15 Hijriah (kecuali 13 Dzulhijjah)
    val isSeninKamis: Boolean = false,     // Senin (2) atau Kamis (5)
    val isRamadan: Boolean = false,        // Bulan Ramadan (Hijri Month 9)
    val isFirstDayOfHijriMonth: Boolean = false, // Tanggal 1 bulan Hijriah
    val events: List<String> = emptyList(), // Daftar peristiwa penting Islam / Puasa
    val isImportantIslamicDay: Boolean = false,
    val fastingType: String? = null        // Jenis puasa jika dianjurkan (misal "Puasa Ayyamul Bidh")
)

/**
 * Model Data Kalender Bulanan Masehi & Rentang Hijriah KHGT
 */
data class KhgtMonthCalendar(
    val masehiMonth: Int,
    val masehiYear: Int,
    val monthTitleMasehi: String,          // Contoh: "November 2026"
    val hijriRangeTitle: String,           // Contoh: "Jumadilawal – Jumadilakhir 1448 H KHGT"
    val days: List<KhgtCalendarDay>,
    val startDayOffset: Int                // Offset indeks hari pertama (0 = Ahd .. 6 = Sab)
)

/**
 * Model Data Countdown Menuju Puasa Ramadan KHGT Muhammadiyah
 */
data class KhgtRamadanCountdown(
    val targetRamadanDate: String,         // "YYYY-MM-DD"
    val targetRamadanHijriYear: Int,       // 1448
    val targetRamadanFormatted: String,    // "1 Ramadan 1448 H KHGT"
    val targetSyawalDate: String,          // "YYYY-MM-DD"
    val targetSyawalFormatted: String,     // "1 Syawal 1448 H (Idul Fitri)"
    val isRamadanOngoing: Boolean,         // True jika saat ini sudah masuk bulan Ramadan
    val daysRemaining: Long,
    val hoursRemaining: Long,
    val minutesRemaining: Long,
    val secondsRemaining: Long,
    val totalInitialDays: Long = 354
)
