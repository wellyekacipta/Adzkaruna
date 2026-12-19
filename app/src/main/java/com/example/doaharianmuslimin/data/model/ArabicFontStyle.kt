package com.example.doaharianmuslimin.data.model

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.doaharianmuslimin.R

private val UtsmaniCachedFontFamily = FontFamily(
    Font(R.font.uthmanic, FontWeight.Normal),
    Font(R.font.uthmanic, FontWeight.Medium),
    Font(R.font.uthmanic, FontWeight.SemiBold),
    Font(R.font.uthmanic, FontWeight.Bold)
)

private val KfgqpcCachedFontFamily = FontFamily(
    Font(R.font.kfgqpc_hafs, FontWeight.Normal),
    Font(R.font.kfgqpc_hafs, FontWeight.Medium),
    Font(R.font.kfgqpc_hafs, FontWeight.SemiBold),
    Font(R.font.kfgqpc_hafs, FontWeight.Bold)
)

private val IsepMisbahCachedFontFamily = FontFamily(
    Font(R.font.lpmq, FontWeight.Normal),
    Font(R.font.lpmq, FontWeight.Medium),
    Font(R.font.lpmq, FontWeight.SemiBold),
    Font(R.font.lpmq, FontWeight.Bold)
)

/**
 * Pilihan Font Kaligrafi Teks Arab untuk Doa harian serta Dzikir Pagi & Petang.
 *
 * 1. RASM_UTSMANI : Khat Naskhi khas Mushaf Al Madinah Standar Timur Tengah
 * 2. KFGQPC       : KFGQPC Uthman Taha Naskh (Percetakan Al-Qur'an Raja Fahd)
 * 3. ISEP_MISBAH  : Khat Mushaf Standar Indonesia (LPMQ Kemenag RI oleh H. Isep Misbah)
 */
enum class ArabicFontStyle(
    val title: String,
    val subtitle: String,
    val sampleText: String
) {
    RASM_UTSMANI(
        title = "Rasm Utsmani (Khat Naskhi)",
        subtitle = "Khas Madinah Standar Timur Tengah",
        sampleText = "بِسْمِ اللَّهِ الرَّحْمَـٰنِ الرَّحِيمِ"
    ),
    KFGQPC(
        title = "KFGQPC Uthman Taha Naskh",
        subtitle = "Font Resmi Percetakan Mushaf Raja Fahd Madinah",
        sampleText = "بِسْمِ اللَّهِ الرَّحْمَـٰنِ الرَّحِيمِ"
    ),
    ISEP_MISBAH(
        title = "Isep Misbah",
        subtitle = "Khat Mushaf Standar Indonesia (LPMQ Kemenag RI)",
        sampleText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
    );

    val fontFamily: FontFamily
        get() = when (this) {
            RASM_UTSMANI -> UtsmaniCachedFontFamily
            KFGQPC -> KfgqpcCachedFontFamily
            ISEP_MISBAH -> IsepMisbahCachedFontFamily
        }
}
