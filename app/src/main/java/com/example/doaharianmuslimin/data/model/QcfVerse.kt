package com.example.doaharianmuslimin.data.model

/**
 * Merepresentasikan 1 ayat Al-Qur'an lengkap dengan kumpulan kata,
 * kode glyph QCF V2 (King Fahd Complex V2), dan terjemahan Kemenag RI.
 * Setiap ayat menempati 1 baris/item tersendiri tanpa pernah digabungkan dengan ayat lain.
 */
data class QcfVerse(
    val surahNumber: Int,
    val verseNumber: Int,
    val verseKey: String,
    val pageNumber: Int,
    val words: List<MushafWord> = emptyList(),
    val textUthmani: String = "",
    val textTajweed: String = "",
    val translation: String = "",
    val latin: String = "",
    val audioUrl: String = ""
)
