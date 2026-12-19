package com.example.doaharianmuslimin.data.model

import androidx.compose.runtime.Immutable

/**
 * Model data doa harian pada fitur Kumpulan Doa.
 *
 * Standar permanen penulisan [latin] (khusus fitur Kumpulan Doa):
 * 1. Mengikuti Pedoman Transliterasi Arab–Latin SKB Menteri Agama dan Menteri P&K RI
 *    No. 158 Tahun 1987 dan No. 0543b/U/1987 (ā, ī, ū, ḥ, ṣ, ḍ, ṭ, ẓ, ṡ, ż, sy, kh, gh, ‘, ’).
 * 2. Seluruh teks transliterasi bacaan Arab wajib ditulis dengan huruf kecil (lowercase),
 *    tanpa kapitalisasi awal kalimat maupun lafal nama/kalimat Arab.
 * 3. Keterangan atau instruksi non-Arab (jika ada) tetap dipertahankan sebagaimana mestinya.
 */
@Immutable
data class Doa(
    val id: Int,
    val title: String,
    val arabic: String,
    val latin: String,
    val translation: String,
    val source: String,
    val category: DoaCategory,
    val note: String? = null,
    val repeatCount: Int = 1
)
