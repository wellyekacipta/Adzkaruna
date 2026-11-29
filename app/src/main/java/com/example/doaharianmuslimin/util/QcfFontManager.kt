package com.example.doaharianmuslimin.util

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Manajer Font Resmi Mushaf Madinah QCF V4 Tajweed (COLRv1) dan QCF V2.
 *
 * Mengunduh dan mengelola font TTF resmi per halaman (p1.ttf s/d p604.ttf) langsung dari CDN Quran Foundation:
 * - Mode Tajwid: QCF V4 Tajweed COLRv1 (OpenType Color Font bergradasi tajwid resmi King Fahd Complex):
 *   https://verses.quran.foundation/fonts/quran/hafs/v4/colrv1/ttf/p{page}.ttf
 * - Mode Standar (Non-Tajwid): QCF V2 Monochrome:
 *   https://static.quran.com/fonts/quran/hafs/v2/ttf/p{page}.ttf
 *
 * Menyimpan font secara offline di direktori aplikasi serta menyediakan in-memory caching
 * agar rendering ayat 100% mulus (60 FPS) tanpa lag.
 */
object QcfFontManager {

    private const val FONT_BASE_URL_V4_TAJWEED = "https://verses.quran.foundation/fonts/quran/hafs/v4/colrv1/ttf/p"
    private const val FONT_DIR_NAME_V4_TAJWEED = "qcf_v4_tajweed_fonts"

    private const val FONT_BASE_URL_V2 = "https://static.quran.com/fonts/quran/hafs/v2/ttf/p"
    private const val FONT_DIR_NAME_V2 = "qcf_v2_fonts"

    // In-memory cache FontFamily dengan format key "{page}_{v4|v2}"
    private val memoryFontCache = android.util.LruCache<String, FontFamily>(128)

    private fun getCacheKey(pageNumber: Int, isTajweed: Boolean): String {
        val safePage = pageNumber.coerceIn(1, 604)
        return "${safePage}_${if (isTajweed) "v4" else "v2"}"
    }

    /**
     * Mengambil direktori penyimpanan font offline
     */
    fun getFontDir(context: Context, isTajweed: Boolean = true): File {
        val dirName = if (isTajweed) FONT_DIR_NAME_V4_TAJWEED else FONT_DIR_NAME_V2
        val dir = File(context.filesDir, dirName)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Mendapatkan file font untuk nomor halaman tertentu
     */
    fun getFontFile(context: Context, pageNumber: Int, isTajweed: Boolean = true): File {
        val safePage = pageNumber.coerceIn(1, 604)
        return File(getFontDir(context, isTajweed), "p${safePage}.ttf")
    }

    /**
     * Memeriksa apakah file font halaman sudah tersedia di penyimpanan lokal dan valid
     */
    fun isFontAvailable(context: Context, pageNumber: Int, isTajweed: Boolean = true): Boolean {
        val file = getFontFile(context, pageNumber, isTajweed)
        return file.exists() && file.length() > 10240 // Minimal 10 KB
    }

    /**
     * Mengambil FontFamily dari in-memory cache jika sudah tersedia
     */
    fun getLoadedFont(pageNumber: Int, isTajweed: Boolean = true): FontFamily? {
        return memoryFontCache.get(getCacheKey(pageNumber, isTajweed))
    }

    /**
     * Mengambil atau mengunduh font QCF V4 Tajweed atau QCF V2 untuk halaman tertentu.
     * Mengembalikan FontFamily yang siap digunakan oleh Jetpack Compose.
     */
    suspend fun getOrDownloadFont(context: Context, pageNumber: Int, isTajweed: Boolean = true): FontFamily? {
        val safePage = pageNumber.coerceIn(1, 604)
        val cacheKey = getCacheKey(safePage, isTajweed)

        // 1. Cek in-memory cache
        memoryFontCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val fontFile = getFontFile(context, safePage, isTajweed)

            // 2. Jika belum ada di disk atau ukuran tidak valid, unduh dari CDN resmi
            if (!fontFile.exists() || fontFile.length() < 10240) {
                val downloaded = downloadFont(safePage, fontFile, isTajweed)
                if (!downloaded) {
                    return@withContext null
                }
            }

            // 3. Muat file TTF ke dalam Typeface Android dan buat FontFamily
            try {
                val typeface = Typeface.createFromFile(fontFile)
                val fontFamily = FontFamily(typeface)
                memoryFontCache.put(cacheKey, fontFamily)
                fontFamily
            } catch (_: Exception) {
                // Jika file korup, hapus agar diunduh ulang di panggilan berikutnya
                try { fontFile.delete() } catch (_: Exception) {}
                null
            }
        }
    }

    /**
     * Mengunduh font dari CDN resmi Quran Foundation
     */
    private fun downloadFont(pageNumber: Int, targetFile: File, isTajweed: Boolean): Boolean {
        val baseUrl = if (isTajweed) FONT_BASE_URL_V4_TAJWEED else FONT_BASE_URL_V2
        val downloadUrl = "${baseUrl}${pageNumber}.ttf"
        val tempFile = File(targetFile.parentFile, "p${pageNumber}.tmp")

        var connection: HttpURLConnection? = null
        try {
            val url = URL(downloadUrl)
            connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.instanceFollowRedirects = true

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }

                if (tempFile.exists() && tempFile.length() > 10240) {
                    if (targetFile.exists()) targetFile.delete()
                    val success = tempFile.renameTo(targetFile)
                    if (!success) {
                        tempFile.copyTo(targetFile, overwrite = true)
                        tempFile.delete()
                    }
                    return true
                }
            }
        } catch (_: Exception) {
            try { tempFile.delete() } catch (_: Exception) {}
        } finally {
            connection?.disconnect()
        }
        return false
    }

    /**
     * Melakukan prefetch cerdas untuk halaman sebelum dan sesudahnya di latar belakang
     */
    fun prefetchAdjacentFonts(context: Context, currentPage: Int, isTajweed: Boolean = true) {
        val safePage = currentPage.coerceIn(1, 604)
        val scope = CoroutineScope(Dispatchers.IO)

        val pagesToPrefetch = listOf(safePage - 1, safePage + 1, safePage + 2)
            .filter { it in 1..604 }

        for (targetPage in pagesToPrefetch) {
            if (getLoadedFont(targetPage, isTajweed) == null) {
                scope.launch {
                    getOrDownloadFont(context, targetPage, isTajweed)
                }
            }
        }
    }

    /**
     * Menghitung berapa banyak font halaman yang sudah tersimpan di disk
     */
    fun countCachedFonts(context: Context, isTajweed: Boolean = true): Int {
        val dir = getFontDir(context, isTajweed)
        val files = dir.listFiles { _, name -> name.startsWith("p") && name.endsWith(".ttf") }
        return files?.count { it.length() > 10240 } ?: 0
    }
}
