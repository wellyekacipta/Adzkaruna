package com.example.doaharianmuslimin.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class QuranAyat(
    val number: Int,
    val arabic: String,
    val latin: String,
    val translation: String,
    val arabicTajweed: String = "",
    val audioUrl: String = "",
    val tafsir: String = "",
    val surahNumber: Int = 0
)

@Immutable
data class QuranSurah(
    val number: Int,
    val name: String,
    val arabicName: String,
    val englishMeaning: String,
    val totalAyat: Int,
    val revelation: String,
    val ayats: List<QuranAyat>
)
