package com.example.doaharianmuslimin.data.model

/**
 * Merepresentasikan 1 baris cetakan Mushaf Madinah (15 baris per halaman)
 * dalam sebuah surah berdasarkan metadata line_number dan page_number resmi dari API Quran.com v4.
 */
data class SurahLine(
    val surahNumber: Int,
    val pageNumber: Int,
    val lineNumber: Int,
    val textUthmani: String,
    val textUthmaniTajweed: String,
    val words: List<MushafWord> = emptyList(),
    val verseNumbers: List<Int> = emptyList(),
    val isSurahStart: Boolean = false,
    val isBismillah: Boolean = false
)
