package com.example.doaharianmuslimin.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Helper Penanggalan Kalender Resmi KHGT Muhammadiyah — Digital Falak
 */
object IslamicDateHelper {

    fun getTodayMasehi(): String {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))
        return sdf.format(Calendar.getInstance().time)
    }

    /**
     * Mengambil tanggal Hijriah hari ini berpatokan resmi pada Kalender Hijriah Global Tunggal (KHGT) Muhammadiyah.
     */
    fun getTodayHijri(context: Context? = null): String {
        if (context != null) {
            val prefs = context.getSharedPreferences("adzkaruna_khgt_calendar_cache", Context.MODE_PRIVATE)
            val cachedJson = prefs.getString("khgt_today_cache", null)
            if (!cachedJson.isNullOrBlank()) {
                try {
                    val root = org.json.JSONObject(cachedJson)
                    val dataObj = if (root.has("data")) root.getJSONObject("data") else root
                    val formatted = dataObj.optString("hijri_formatted", "")
                    if (formatted.isNotBlank()) {
                        return if (!formatted.contains("KHGT")) "$formatted KHGT" else formatted
                    }
                } catch (_: Exception) {}
            }
        }

        // Komputasi presisi baseline KHGT Muhammadiyah
        val cal = Calendar.getInstance()
        val mDay = cal.get(Calendar.DAY_OF_MONTH)
        val mMonth = cal.get(Calendar.MONTH) + 1
        val mYear = cal.get(Calendar.YEAR)

        val yearDays = KhgtCalendarRepository.generateComputedKhgtYear(mYear)
        val todayItem = yearDays.find { it.masehiMonth == mMonth && it.masehiDay == mDay }
        if (todayItem != null) {
            return "${todayItem.hijriDay} ${todayItem.hijriMonthName} ${todayItem.hijriYear} H KHGT"
        }

        return "20 Jumadilakhir 1448 H KHGT"
    }
}
