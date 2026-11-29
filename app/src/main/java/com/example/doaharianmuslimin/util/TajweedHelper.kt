package com.example.doaharianmuslimin.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import java.util.ArrayDeque

/**
 * Helper untuk parsing dan pewarnaan kaidah Tajwid Al-Qur'an resmi dari API Quran.com
 * (Mushaf Al Madinah V2 / KFGQPC Hafs).
 *
 * Mendukung 2 mode:
 * 1. Tajwid Berwarna (isTajweed = true): Pewarnaan akurat sesuai standar Mushaf Madinah & Kemenag RI.
 * 2. Tanpa Tajwid (isTajweed = false): Teks rasm Utsmani bersih polos hitam/putih klasik.
 */
object TajweedHelper {

    // Palet Warna Tajwid Standar Mushaf Madinah & Kemenag RI
    // Mode Terang (Light Mode)
    private val LightHamWasl = Color(0xFFA5A5A5)        // Abu-abu: Hamzah washal & lam syamsiyah (tidak dibaca)
    private val LightSilent = Color(0xFFA5A5A5)         // Abu-abu: Silent letters
    private val LightGhunnah = Color(0xFFFF0080)        // Magenta/Pink cerah: Ghunnah Musyaddadah (نّ, مّ)
    private val LightIkhfa = Color(0xFF09B000)          // Hijau Tua: Ikhfa Haqiqi & Ikhfa Syafawi
    private val LightIdghamBighunnah = Color(0xFF3F48E6) // Biru tua / Hijau tosca: Idgham Bighunnah
    private val LightIdghamBilaghunnah = Color(0xFFA5A5A5) // Abu-abu kebiruan: Idgham Bilaghunnah
    private val LightIqlab = Color(0xFF2CA4AB)          // Teal / Cyan gelap: Iqlab (mim kecil)
    private val LightQalqalah = Color(0xFFFF7B00)       // Oranye bata: Qalqalah (pantulan suara قطبجد)
    private val LightMadNormal = Color(0xFFCE9E00)      // Cokelat lembut: Mad Thobi'i (2 harakat)
    private val LightMadJaiz = Color(0xFF2FADFF)        // Ungu: Mad Jaiz Munfashil (4-5 harakat)
    private val LightMadWajib = Color(0xFFB50000)       // Merah tua: Mad Wajib Muttashil & Mad Lazim (6 harakat)

    // Mode Gelap (Dark Mode)
    private val DarkHamWasl = Color(0xFF90A4AE)
    private val DarkSilent = Color(0xFFA0AFBA)
    private val DarkGhunnah = Color(0xFFFF4081)
    private val DarkIkhfa = Color(0xFF4CAF50)
    private val DarkIdghamBighunnah = Color(0xFF5C6BC0)
    private val DarkIdghamBilaghunnah = Color(0xFFB0BEC5)
    private val DarkIqlab = Color(0xFF26C6DA)
    private val DarkQalqalah = Color(0xFFFF9800)
    private val DarkMadNormal = Color(0xFFFFD54F)
    private val DarkMadJaiz = Color(0xFF4FC3F7)
    private val DarkMadWajib = Color(0xFFEF5350)

    /**
     * Mengambil warna tajwid berdasarkan nama kelas dari API Quran.com
     */
    fun getRuleColor(className: String, isDark: Boolean): Color? {
        val cleanClass = className.lowercase().trim()
        return when {
            // Hamzah Washal & Lam Syamsiyah & Silent Letters
            cleanClass == "ham_wasl" || cleanClass == "laam_shamsiyah" ->
                if (isDark) DarkHamWasl else LightHamWasl
            cleanClass == "slnt" || cleanClass == "silent" ->
                if (isDark) DarkSilent else LightSilent

            // Ghunnah Musyaddadah (نّ, مّ)
            cleanClass == "ghunnah" ->
                if (isDark) DarkGhunnah else LightGhunnah

            // Ikhfa Haqiqi & Ikhfa Syafawi
            cleanClass.contains("ikhafa") || cleanClass.contains("ikhfa") ->
                if (isDark) DarkIkhfa else LightIkhfa

            // Idgham Bighunnah & Idgham Syafawi (Mimi)
            cleanClass.contains("idgham_ghunnah") || cleanClass.contains("idgham_shafawi") || cleanClass.contains("idgham_with_ghunnah") ->
                if (isDark) DarkIdghamBighunnah else LightIdghamBighunnah

            // Idgham Bilaghunnah & Mutajanisain / Mutaqaribain
            cleanClass.contains("idgham_wo_ghunnah") || cleanClass.contains("mutajanisayn") || cleanClass.contains("mutaqaribayn") ->
                if (isDark) DarkIdghamBilaghunnah else LightIdghamBilaghunnah

            // Iqlab (mim kecil)
            cleanClass == "iqlab" ->
                if (isDark) DarkIqlab else LightIqlab

            // Qalqalah (pantulan suara قطبجد)
            cleanClass.contains("qalaqah") || cleanClass.contains("qalqalah") ->
                if (isDark) DarkQalqalah else LightQalqalah

            // Mad Lazim / Mad Wajib (6 harakat)
            cleanClass == "madda_necessary" || cleanClass == "madda_obligatory_mottasel" ->
                if (isDark) DarkMadWajib else LightMadWajib

            // Mad Jaiz Munfashil / Mad 'Aridh (4-5 harakat)
            cleanClass == "madda_permissible" || cleanClass == "madda_obligatory_monfasel" ->
                if (isDark) DarkMadJaiz else LightMadJaiz

            // Mad Thabi'i / Normal (2 harakat)
            cleanClass == "madda_normal" || cleanClass.contains("alef-maksora") ->
                if (isDark) DarkMadNormal else LightMadNormal

            else -> null
        }
    }

    /**
     * Mengembalikan representasi warna hex String untuk injeksi CSS SVG Tajweed V4 Quran.com
     */
    fun getRuleHexColor(className: String, isDark: Boolean): String? {
        val cleanClass = className.lowercase().trim()
        return when {
            cleanClass == "ham_wasl" || cleanClass == "laam_shamsiyah" ->
                if (isDark) "#90A4AE" else "#A5A5A5"
            cleanClass == "slnt" || cleanClass == "silent" ->
                if (isDark) "#A0AFBA" else "#A5A5A5"
            cleanClass == "ghunnah" ->
                if (isDark) "#FF4081" else "#FF0080"
            cleanClass.contains("ikhafa") || cleanClass.contains("ikhfa") ->
                if (isDark) "#4CAF50" else "#09B000"
            cleanClass.contains("idgham_ghunnah") || cleanClass.contains("idgham_shafawi") || cleanClass.contains("idgham_with_ghunnah") ->
                if (isDark) "#5C6BC0" else "#3F48E6"
            cleanClass.contains("idgham_wo_ghunnah") || cleanClass.contains("mutajanisayn") || cleanClass.contains("mutaqaribayn") ->
                if (isDark) "#B0BEC5" else "#A5A5A5"
            cleanClass == "iqlab" ->
                if (isDark) "#26C6DA" else "#2CA4AB"
            cleanClass.contains("qalaqah") || cleanClass.contains("qalqalah") ->
                if (isDark) "#FF9800" else "#FF7B00"
            cleanClass == "madda_necessary" || cleanClass == "madda_obligatory_mottasel" || cleanClass == "madda_obligatory" ->
                if (isDark) "#EF5350" else "#B50000"
            cleanClass == "madda_permissible" || cleanClass == "madda_obligatory_monfasel" || cleanClass == "madda_jaiz" ->
                if (isDark) "#4FC3F7" else "#2FADFF"
            cleanClass == "madda_normal" || cleanClass.contains("alef-maksora") ->
                if (isDark) "#FFD54F" else "#CE9E00"
            else -> null
        }
    }

    /**
     * Membangun rangkaian aturan CSS Tajweed V4 resmi Quran.com untuk mewarnai elemen SVG
     * Mushaf Madinah (KFGQPC 1441) per huruf dan per kata (g[data-word-key="..."] g[data-index="..."]).
     */
    fun generateTajweedCssForPage(versesTajweed: List<Pair<String, String>>, isDark: Boolean): String {
        val sb = StringBuilder()
        val isBaseChar: (Char) -> Boolean = { c ->
            val code = c.code
            !(code in 0x064B..0x0652 && code != 0x0670) && code != 0x0653 && code != 0x06DF && code != 0x06E1
        }

        val tokenRegex = Regex("""(?:<tajweed\s+class=([^\s>]+)>([^<]+)</tajweed>)|([^<]+)""")

        for ((vKey, rawTajweed) in versesTajweed) {
            if (rawTajweed.isBlank()) continue
            val clean = rawTajweed.replace(Regex("""<[^>]+>""")) { m ->
                m.value.replace(Regex("""\s+"""), "___SPACE___")
            }
            val words = clean.trim().split(Regex("""\s+""")).filter { it.isNotBlank() }.map {
                it.replace("___SPACE___", " ")
            }

            for (wIdx in words.indices) {
                val wordKey = "$vKey:${wIdx + 1}"
                val wMarkup = words[wIdx]
                var letterIdx = 0

                for (match in tokenRegex.findAll(wMarkup)) {
                    val ruleClass = match.groups[1]?.value?.replace("\"", "")?.replace("'", "")
                    val ruleText = match.groups[2]?.value
                    val plainText = match.groups[3]?.value

                    if (ruleClass != null && ruleText != null) {
                        val color = getRuleHexColor(ruleClass, isDark)
                        for (ch in ruleText) {
                            if (isBaseChar(ch)) {
                                if (color != null) {
                                    sb.append("g[data-word-key=\"").append(wordKey)
                                        .append("\"] g[data-index=\"").append(letterIdx)
                                        .append("\"] path { fill: ").append(color).append(" !important; }\n")
                                }
                                letterIdx++
                            }
                        }
                    } else if (plainText != null) {
                        for (ch in plainText) {
                            if (isBaseChar(ch)) {
                                letterIdx++
                            }
                        }
                    }
                }
            }
        }
        return sb.toString()
    }

    /**
     * Mengekstrak aturan tajwid utama/dominan dari string tajwid satu kata
     * untuk dipetakan ke glyph font QCF V2 (King Fahd Complex V2).
     */
    fun getDominantTajweedRule(rawTajweedText: String): String? {
        if (rawTajweedText.isBlank() || !rawTajweedText.contains("<")) return null
        val rules = Regex("""class=([^\s>]+)""").findAll(rawTajweedText).map { it.groupValues[1] }.toList()
        if (rules.isEmpty()) return null

        val priorityList = listOf(
            "madda_necessary",
            "madda_obligatory_mottasel",
            "ghunnah",
            "ikhafa",
            "ikhfa",
            "idgham_ghunnah",
            "idgham_shafawi",
            "idgham_wo_ghunnah",
            "iqlab",
            "qalaqah",
            "qalqalah",
            "madda_obligatory_monfasel",
            "madda_permissible",
            "madda_normal",
            "custom-alef-maksora",
            "laam_shamsiyah",
            "ham_wasl",
            "slnt"
        )

        for (p in priorityList) {
            val found = rules.firstOrNull { it.contains(p) }
            if (found != null) return found
        }
        return rules.firstOrNull()
    }

    private val tagRegex = Regex("""<(/?)(\w+)(?:\s+class=([^\s>]+))?[^>]*>""")
    private val combiningAfterClosingRegex = Regex("""(</(?:rule|tajweed)>)([\u064B-\u065F\u0670\u06D6-\u06ED]+)""")
    private val loneAlefRegex = Regex("""(<(?:rule|tajweed)[^>]*>)([\u0670])(</(?:rule|tajweed)>)""")

    /**
     * Menormalkan markup HTML tajwid dari API Quran.com agar combining diacritics
     * (harakat, tasydid, maddah) tidak tercecer di luar batas span dan tidak memicu
     * dotted circle (◌) atau pemutusan ligatur pada Android TextLayout / HarfBuzz.
     */
    fun normalizeTajweedMarkup(raw: String): String {
        var text = raw
        for (i in 0..1) {
            text = text.replace(combiningAfterClosingRegex) { match ->
                "${match.groupValues[2]}${match.groupValues[1]}"
            }
        }
        text = text.replace(loneAlefRegex) { match ->
            "${match.groupValues[1]}\u0640${match.groupValues[2]}${match.groupValues[3]}"
        }
        return text
    }

    /**
     * Mem-parsing string beranotasi tajwid dari API Quran.com menjadi [AnnotatedString] Jetpack Compose.
     * Menggunakan pewarnaan tanpa mengubah font weight pada span agar ligatur Arab tidak terputus.
     */
    fun parseTajweed(
        rawText: String,
        isTajweed: Boolean,
        isDark: Boolean,
        baseColor: Color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
    ): AnnotatedString {
        if (rawText.isBlank()) return AnnotatedString("")

        // Jika mode tanpa tajwid: bersihkan seluruh tag
        if (!isTajweed) {
            val cleanText = rawText.replace(tagRegex, "")
                .replace("&quot;", "\"")
                .replace("&amp;", "&")
                .replace("&apos;", "'")
            return AnnotatedString(cleanText)
        }

        // Jika teks tidak mengandung tag XML sama sekali, gunakan fallback tajwid
        if (!rawText.contains("<")) {
            return buildFallbackTajweed(rawText, isDark, baseColor)
        }

        val normalized = normalizeTajweedMarkup(rawText)

        // Parsing berbasis Tag Stack dengan pewarnaan murni (preserving Arabic ligatures)
        return buildAnnotatedString {
            val classStack = ArrayDeque<String>()
            var lastIdx = 0

            val matches = tagRegex.findAll(normalized)
            for (match in matches) {
                val tagStart = match.range.first
                val tagEnd = match.range.last + 1

                if (tagStart > lastIdx) {
                    val textSegment = normalized.substring(lastIdx, tagStart)
                    appendStyledText(textSegment, classStack, isDark, baseColor)
                }

                val isClosing = match.groupValues[1] == "/"
                val className = match.groupValues[3].ifEmpty { match.groupValues[2] }

                if (isClosing) {
                    if (classStack.isNotEmpty()) {
                        classStack.pop()
                    }
                } else {
                    classStack.push(className)
                }

                lastIdx = tagEnd
            }

            if (lastIdx < normalized.length) {
                val remaining = normalized.substring(lastIdx)
                appendStyledText(remaining, classStack, isDark, baseColor)
            }
        }
    }

    private fun AnnotatedString.Builder.appendStyledText(
        text: String,
        classStack: ArrayDeque<String>,
        isDark: Boolean,
        baseColor: Color
    ) {
        if (text.isEmpty()) return
        val unescaped = text.replace("&quot;", "\"").replace("&amp;", "&").replace("&apos;", "'")
        var color: Color? = null

        for (cls in classStack) {
            val c = getRuleColor(cls, isDark)
            if (c != null) {
                color = c
                break
            }
        }

        val finalColor = color ?: baseColor
        val start = length
        append(unescaped)
        // PENTING: Hanya set color, jangan ubah fontWeight per span agar ligatur Arab tidak terputus!
        addStyle(
            SpanStyle(color = finalColor),
            start,
            length
        )
    }

    /**
     * Fallback jika teks Utsmani polos digunakan dalam mode tajwid aktif.
     */
    private fun buildFallbackTajweed(text: String, isDark: Boolean, baseColor: Color): AnnotatedString {
        return buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(color = baseColor), 0, text.length)

            val madColor = if (isDark) DarkMadWajib else LightMadWajib
            val ghunnahColor = if (isDark) DarkGhunnah else LightGhunnah
            val qalqalahColor = if (isDark) DarkQalqalah else LightQalqalah
            val ikhfaColor = if (isDark) DarkIkhfa else LightIkhfa

            val chars = text.toCharArray()
            var i = 0
            while (i < chars.size) {
                val c = chars[i]
                if (c == '\u0653' || c == '\u06E4' || c == '~') { // Maddah
                    val start = (i - 1).coerceAtLeast(0)
                    addStyle(SpanStyle(color = madColor), start, i + 1)
                } else if (c == '\u0651' && i > 0 && (chars[i - 1] == 'ن' || chars[i - 1] == 'م')) { // Ghunnah
                    addStyle(SpanStyle(color = ghunnahColor), i - 1, i + 1)
                } else if (c in "قطبجد" && i + 1 < chars.size && (chars[i + 1] == '\u0652' || chars[i + 1] == '\u06DF')) { // Qalqalah
                    addStyle(SpanStyle(color = qalqalahColor), i, i + 2)
                } else if (c == '\u065C' || c == '\u06E2') { // Iqlab mim kecil
                    addStyle(SpanStyle(color = if (isDark) DarkIqlab else LightIqlab), i, i + 1)
                }
                i++
            }
        }
    }

    data class BismillahWord(
        val codeV2: String,
        val textUthmani: String,
        val textUthmaniTajweed: String,
        val dominantRule: String?
    )

    /**
     * Kata-kata resmi Basmalah dari Quran.com API v4 (Mushaf ID 19 / QCF V4 Tajweed).
     * Menggunakan glyph kaligrafi King Fahd Glorious Quran Printing Complex (KFGQPC).
     */
    val OFFICIAL_BISMILLAH_WORDS = listOf(
        BismillahWord(
            codeV2 = "\uFC41",
            textUthmani = "بِسۡمِ",
            textUthmaniTajweed = "بِسۡمِ",
            dominantRule = null
        ),
        BismillahWord(
            codeV2 = "\uFC42",
            textUthmani = "ٱللَّهِ",
            textUthmaniTajweed = "<rule class=ham_wasl>ٱ</rule>للَّهِ",
            dominantRule = "ham_wasl"
        ),
        BismillahWord(
            codeV2 = "\uFC43",
            textUthmani = "ٱلرَّحۡمَـٰنِ",
            textUthmaniTajweed = "<rule class=ham_wasl>ٱ</rule><rule class=laam_shamsiyah>ل</rule>رَّحۡمَ<rule class=madda_normal>ـٰ</rule>نِ",
            dominantRule = "madda_normal"
        ),
        BismillahWord(
            codeV2 = "\uFC44",
            textUthmani = "ٱلرَّحِيمِ",
            textUthmaniTajweed = "<rule class=ham_wasl>ٱ</rule><rule class=laam_shamsiyah>ل</rule>رَّح<rule class=madda_permissible>ِي</rule>مِ",
            dominantRule = "madda_permissible"
        )
    )

    /**
     * Membangun teks Basmalah resmi Mushaf Madinah (King Fahd Complex)
     * dengan kaidah Khat dan Tajwid Quran.com API V4 (QCF V4 Tajweed).
     */
    fun buildBismillahAnnotatedString(
        isTajweed: Boolean,
        isDark: Boolean,
        useQcfGlyphs: Boolean = true,
        baseColor: Color? = null
    ): AnnotatedString {
        val defaultBase = baseColor ?: (if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000))
        return buildAnnotatedString {
            for ((index, word) in OFFICIAL_BISMILLAH_WORDS.withIndex()) {
                if (index > 0) append(" ")
                val start = length
                val glyph = if (useQcfGlyphs) word.codeV2 else word.textUthmani
                append(glyph)
                val end = length

                val wordColor = if (isTajweed && word.dominantRule != null) {
                    getRuleColor(word.dominantRule, isDark) ?: defaultBase
                } else {
                    defaultBase
                }

                addStyle(
                    SpanStyle(color = wordColor),
                    start,
                    end
                )
            }
        }
    }
}
