package com.example.doaharianmuslimin.ui.screens

import com.example.doaharianmuslimin.ui.components.SvgMushafPageView

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.FontFamily
import com.example.doaharianmuslimin.ui.theme.MadinahFontFamily
import com.example.doaharianmuslimin.util.QcfFontManager
import com.example.doaharianmuslimin.util.TajweedHelper
import com.example.doaharianmuslimin.data.model.QcfVerse

import androidx.activity.compose.BackHandler
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.MushafStyle
import com.example.doaharianmuslimin.data.QuranRepository
import com.example.doaharianmuslimin.data.TrackerRepository
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.data.model.ArabicFontStyle
import com.example.doaharianmuslimin.data.model.MushafPageData
import com.example.doaharianmuslimin.data.model.QuranAyat
import com.example.doaharianmuslimin.data.model.QuranSurah
import com.example.doaharianmuslimin.ui.theme.AccentGold
import com.example.doaharianmuslimin.ui.theme.PrimaryTosca
import com.example.doaharianmuslimin.ui.theme.PrimaryToscaDark
import com.example.doaharianmuslimin.ui.theme.UthmanicFontFamily
import com.example.doaharianmuslimin.ui.theme.IndoPakFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class QuranViewMode {
    PER_BARIS,    // Mode Ayat demi ayat + Terjemahan Kemenag
    PER_HALAMAN   // Mode Lembaran Halaman Mushaf Kemenag RI / Madinah (Per Halaman)
}

enum class QuranFilterCategory(val label: String) {
    SEMUA("Semua (114)"),
    RIWAYAT("🕒 Riwayat"),
    FAVORIT("⭐ Favorit"),
    MAKKIYAH("Makkiyah (86)"),
    MADANIYYAH("Madaniyyah (28)"),
    JUZ_30("Juz 30 (37)")
}

private val SurahCardShape = RoundedCornerShape(16.dp)
private val HistoryCardShape = RoundedCornerShape(14.dp)
private val BannerCardShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    modifier: Modifier = Modifier,
    initialTargetPage: Int? = null,
    onResetTargetPage: (() -> Unit)? = null,
    onNavigateToHome: (() -> Unit)? = null,
    onImmersiveModeChanged: ((Boolean) -> Unit)? = null,
    onReadingModeChanged: ((Boolean) -> Unit)? = null,
    arabicFontStyle: ArabicFontStyle? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var selectedSurah by remember { mutableStateOf<QuranSurah?>(null) }
    var isLoadingSurah by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var viewMode by remember { mutableStateOf(QuranViewMode.PER_HALAMAN) }
    var clearHighlightTrigger by remember { mutableIntStateOf(0) }
    var isImmersiveBarsVisible by remember { mutableStateOf(true) }

    val prefs = remember { PreferencesManager(context) }
    val xpRepo = remember { XpRepository.getInstance(context) }
    val trackerRepo = remember { TrackerRepository(context) }
    val xpStateVersion by xpRepo.stateVersion.collectAsState()
    val todayReadVerseKeys = remember(xpStateVersion) { xpRepo.getTodayReadQuranVerseKeys() }
    val todayQuranVerseXp = remember(xpStateVersion) { xpRepo.getTodayQuranVerseXp() }
    val quranFontFamily = IndoPakFontFamily // Font Al-Qur'an Indo-Pak Asli
    var currentMushafStyle by remember { mutableStateOf(prefs.getMushafStyle()) }
    var showMushafStyleDialog by remember { mutableStateOf(false) }
    var showDownloadPromptDialog by remember { mutableStateOf(false) }
    var isDownloadingAllMushaf by remember { mutableStateOf(false) }
    var downloadProgressCount by remember { mutableIntStateOf(0) }
    var totalMushafPages by remember { mutableIntStateOf(604) }
    var cachedPageCount by remember { mutableIntStateOf(0) }

    // Bookmark & Last Read Handler (Adzkaruna QUL Engine)
    val sharedPrefs = remember { context.getSharedPreferences("adzkaruna_quran_prefs", Context.MODE_PRIVATE) }
    var lastReadPage by remember { mutableIntStateOf(sharedPrefs.getInt("last_read_page", 1)) }
    var lastReadSurah by remember { mutableStateOf(sharedPrefs.getString("last_read_surah", "Al-Fatihah") ?: "Al-Fatihah") }
    var currentMushafPage by remember { mutableIntStateOf(lastReadPage) }

    var quranHistoryList by remember { mutableStateOf(prefs.getQuranReadingHistory()) }
    var quranFavList by remember { mutableStateOf(prefs.getQuranFavorites()) }
    var showConfirmClearQuranDialog by remember { mutableStateOf(false) }

    val surahPagerState = rememberPagerState(
        initialPage = ((selectedSurah?.number ?: 1) - 1).coerceIn(0, 113),
        pageCount = { 114 }
    )

    // Sinkronisasi pager saat selectedSurah berubah dari luar (misal klik dari daftar surah)
    LaunchedEffect(selectedSurah?.number) {
        selectedSurah?.let { s ->
            val targetIdx = (s.number - 1).coerceIn(0, 113)
            if (surahPagerState.currentPage != targetIdx) {
                surahPagerState.scrollToPage(targetIdx)
            }
        }
    }

    // Sinkronisasi saat user swipe HorizontalPager antar-surah
    LaunchedEffect(surahPagerState.currentPage) {
        if (selectedSurah != null) {
            val targetNum = surahPagerState.currentPage + 1
            if (selectedSurah?.number != targetNum) {
                val targetMeta = QuranRepository.allSurahMeta.find { it.number == targetNum }
                if (targetMeta != null) {
                    selectedSurah = targetMeta
                    val startPage = QuranRepository.getStartPageForSurah(targetNum)
                    currentMushafPage = startPage
                    prefs.addQuranReadingHistory(targetNum, targetMeta.name, startPage)
                    prefs.recordQuranDailyPage(targetNum, targetMeta.name, startPage)
                    quranHistoryList = prefs.getQuranReadingHistory()
                }
            }
        }
    }

    LaunchedEffect(selectedSurah) {
        onReadingModeChanged?.invoke(selectedSurah != null)
    }

    LaunchedEffect(viewMode) {
        if (viewMode == QuranViewMode.PER_HALAMAN && !prefs.isMushafStyleChosen()) {
            showMushafStyleDialog = true
        }
        if (viewMode == QuranViewMode.PER_HALAMAN && !prefs.isMushafDownloadPrompted() && cachedPageCount == 0) {
            val isTajweed = currentMushafStyle == MushafStyle.TAJWEED
            val count = withContext(Dispatchers.IO) { QuranRepository.countCachedPages(context, isTajweed) }
            cachedPageCount = count
            if (count < 600) {
                showDownloadPromptDialog = true
            }
        }
    }

    LaunchedEffect(currentMushafStyle) {
        val isTajweed = currentMushafStyle == MushafStyle.TAJWEED
        cachedPageCount = withContext(Dispatchers.IO) { QuranRepository.countCachedPages(context, isTajweed) }
    }

    // Notify parent activity/home screen to enter/exit immersive fullscreen
    LaunchedEffect(selectedSurah, viewMode, isImmersiveBarsVisible) {
        val shouldBeImmersive = (selectedSurah != null && viewMode == QuranViewMode.PER_HALAMAN && !isImmersiveBarsVisible)
        onImmersiveModeChanged?.invoke(shouldBeImmersive)
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(QuranFilterCategory.SEMUA) }

    // State for Selected Verse Tafsir BottomSheet (Kemenag API)
    var selectedAyatForTafsir by remember { mutableStateOf<QuranAyat?>(null) }
    var selectedTafsirSurahNumber by remember { mutableIntStateOf(1) }
    var selectedTafsirSurahName by remember { mutableStateOf("Al-Fatihah") }
    var blockedAyat by remember { mutableStateOf<QuranAyat?>(null) }
    var blockedVerseKey by remember { mutableStateOf<String?>(null) }
    var showPageVersesSheet by remember { mutableStateOf(false) }
    var tafsirContent by remember { mutableStateOf<String?>(null) }
    var isLoadingTafsir by remember { mutableStateOf(false) }

    // Audio Murottal Player for Ayat
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlayingAyatAudio by remember { mutableStateOf(false) }

    // Menangani tombol kembali sistem Android di layar Al-Qur'an (kembali ke Home)
    BackHandler(enabled = true) {
        if (selectedAyatForTafsir != null) {
            selectedAyatForTafsir = null
            clearHighlightTrigger++
        } else if (showPageVersesSheet) {
            showPageVersesSheet = false
        } else if (viewMode == QuranViewMode.PER_HALAMAN && !isImmersiveBarsVisible) {
            isImmersiveBarsVisible = true
        } else if (selectedSurah != null) {
            selectedSurah = null
            loadError = null
            selectedAyatForTafsir = null
        } else {
            onNavigateToHome?.invoke()
        }
    }

    fun saveBookmark(page: Int, surahName: String? = null, surahNumber: Int? = null) {
        val sNum = surahNumber ?: QuranRepository.getSurahNumberForPage(page)
        val sName = surahName ?: QuranRepository.allSurahMeta.find { it.number == sNum }?.name ?: "Al-Fatihah"

        val isNowFav = prefs.toggleQuranFavorite(sNum, sName, page)
        quranFavList = prefs.getQuranFavorites()

        if (isNowFav) {
            sharedPrefs.edit()
                .putInt("last_read_page", page)
                .putString("last_read_surah", sName)
                .putInt("last_read_surah_number", sNum)
                .apply()
            lastReadPage = page
            lastReadSurah = sName
            prefs.addQuranReadingHistory(sNum, sName, page)
            prefs.recordQuranDailyPage(sNum, sName, page)
            quranHistoryList = prefs.getQuranReadingHistory()

            Toast.makeText(context, "Halaman $page ($sName) ditandai 🔖", Toast.LENGTH_SHORT).show()
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Halaman $page ($sName) ditandai & tersimpan di Favorit 🔖")
            }
        } else {
            // Halaman dilepas dari penanda / dihapus dari Favorit (klik ke-2)
            val remainingFav = quranFavList.firstOrNull()
            if (remainingFav != null) {
                sharedPrefs.edit()
                    .putInt("last_read_page", remainingFav.pageNumber)
                    .putString("last_read_surah", remainingFav.surahName)
                    .putInt("last_read_surah_number", remainingFav.surahNumber)
                    .apply()
                lastReadPage = remainingFav.pageNumber
                lastReadSurah = remainingFav.surahName
            } else {
                val latestHistory = prefs.getQuranReadingHistory().firstOrNull()
                if (latestHistory != null) {
                    sharedPrefs.edit()
                        .putInt("last_read_page", latestHistory.pageNumber)
                        .putString("last_read_surah", latestHistory.surahName)
                        .putInt("last_read_surah_number", latestHistory.surahNumber)
                        .apply()
                    lastReadPage = latestHistory.pageNumber
                    lastReadSurah = latestHistory.surahName
                } else {
                    sharedPrefs.edit().putInt("last_read_page", 0).apply()
                    lastReadPage = 0
                }
            }

            Toast.makeText(context, "Penanda Halaman $page ($sName) dihapus 🗑️", Toast.LENGTH_SHORT).show()
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Penanda Halaman $page ($sName) dihapus dari Favorit 🗑️")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    fun playAyatAudio(audioUrl: String) {
        if (isPlayingAyatAudio) {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            isPlayingAyatAudio = false
            return
        }

        if (audioUrl.isBlank()) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Audio ayat belum tersedia.")
            }
            return
        }

        try {
            isPlayingAyatAudio = true
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { start() }
                setOnCompletionListener {
                    isPlayingAyatAudio = false
                    release()
                    mediaPlayer = null
                }
                setOnErrorListener { _, _, _ ->
                    isPlayingAyatAudio = false
                    release()
                    mediaPlayer = null
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            isPlayingAyatAudio = false
        }
    }

    // Load Tafsir from Kemenag API whenever an ayat is selected
    LaunchedEffect(selectedAyatForTafsir) {
        val ayat = selectedAyatForTafsir
        if (ayat != null) {
            isLoadingTafsir = true
            tafsirContent = QuranRepository.getTafsir(selectedTafsirSurahNumber, ayat.number)
            isLoadingTafsir = false
        } else {
            tafsirContent = null
            if (isPlayingAyatAudio) {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                isPlayingAyatAudio = false
            }
        }
    }

    // Filtered list of 114 surahs
    val displayedSurahs = remember(searchQuery, selectedFilter) {
        QuranRepository.allSurahMeta.filter { surah ->
            val matchesFilter = when (selectedFilter) {
                QuranFilterCategory.SEMUA -> true
                QuranFilterCategory.RIWAYAT -> true
                QuranFilterCategory.FAVORIT -> true
                QuranFilterCategory.MAKKIYAH -> surah.revelation == "Makkiyah"
                QuranFilterCategory.MADANIYYAH -> surah.revelation == "Madaniyyah"
                QuranFilterCategory.JUZ_30 -> surah.number >= 78
            }

            val matchesSearch = if (searchQuery.isBlank()) true else {
                surah.name.contains(searchQuery, ignoreCase = true) ||
                        surah.englishMeaning.contains(searchQuery, ignoreCase = true) ||
                        surah.number.toString() == searchQuery.trim() ||
                        surah.arabicName.contains(searchQuery)
            }

            matchesFilter && matchesSearch
        }
    }

    fun openSurah(surah: QuranSurah, targetPage: Int? = null) {
        coroutineScope.launch {
            isLoadingSurah = true
            loadError = null
            val pageToOpen = targetPage ?: QuranRepository.getStartPageForSurah(surah.number)
            currentMushafPage = pageToOpen
            selectedSurah = surah
            prefs.addQuranReadingHistory(surah.number, surah.name, pageToOpen)
            prefs.recordQuranDailyPage(surah.number, surah.name, pageToOpen)

            val fullSurah = QuranRepository.getSurahDetail(surah.number)
            if (fullSurah != null && fullSurah.ayats.isNotEmpty()) {
                selectedSurah = fullSurah
                currentMushafPage = pageToOpen
            } else if (surah.ayats.isEmpty()) {
                loadError = "Gagal memuat ayat surah. Pastikan koneksi internet aktif untuk unduhan pertama."
            }
            isLoadingSurah = false
        }
    }

    LaunchedEffect(initialTargetPage) {
        if (initialTargetPage != null && initialTargetPage in 1..604) {
            val surahNum = QuranRepository.getSurahNumberForPage(initialTargetPage)
            val targetSurah = QuranRepository.allSurahMeta.find { it.number == surahNum }
                ?: QuranRepository.allSurahMeta.firstOrNull()
            if (targetSurah != null) {
                openSurah(targetSurah, initialTargetPage)
            }
            onResetTargetPage?.invoke()
        }
    }

    fun copyAyat(ayat: QuranAyat, surahName: String, surahNumber: Int = selectedSurah?.number ?: 1, tafsirText: String? = null) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        coroutineScope.launch {
            val tafsir = tafsirText ?: QuranRepository.getTafsir(surahNumber, ayat.number)
            val text = buildString {
                append("QS. $surahName Ayat ${ayat.number}:\n\n")
                append("${ayat.arabic}\n\n")
                if (ayat.latin.isNotBlank()) append("${ayat.latin}\n\n")
                append("Artinya:\n\"${ayat.translation}\"\n\n")
                if (tafsir.isNotBlank() && !tafsir.startsWith("Tafsir tidak")) {
                    append("Tafsir Kemenag RI:\n$tafsir\n\n")
                }
                append("(Adzkaruna - Al-Qur'an Kemenag RI)")
            }
            clipboard.setPrimaryClip(ClipData.newPlainText("Ayat Al-Qur'an", text))
            snackbarHostState.showSnackbar("Ayat dan Tafsir berhasil disalin ✨")
        }
    }

    fun shareAyat(ayat: QuranAyat, surahName: String, surahNumber: Int = selectedSurah?.number ?: 1, tafsirText: String? = null) {
        coroutineScope.launch {
            val tafsir = tafsirText ?: QuranRepository.getTafsir(surahNumber, ayat.number)
            val text = buildString {
                append("📖 QS. $surahName Ayat ${ayat.number}\n\n")
                append("${ayat.arabic}\n\n")
                if (ayat.latin.isNotBlank()) append("${ayat.latin}\n\n")
                append("Artinya:\n\"${ayat.translation}\"\n\n")
                if (tafsir.isNotBlank() && !tafsir.startsWith("Tafsir tidak")) {
                    append("Tafsir Kemenag RI:\n$tafsir\n\n")
                }
                append("📲 Dibagikan dari Adzkaruna - Doa & Dzikir Harian Muslimin")
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan QS. $surahName:${ayat.number}"))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (selectedSurah == null) {
                // ==================== LIST OF ALL 114 SURAHS ====================
                // Kolom Pencarian Surat Pinned (Tetap di atas saat di-scroll)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        placeholder = { Text("Cari Surat; Al-Baqarah", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Terakhir Dibaca Banner
                    val latestHist = quranHistoryList.firstOrNull()
                    val bannerPage = latestHist?.pageNumber ?: if (lastReadPage > 0) lastReadPage else null
                    if (bannerPage != null && bannerPage > 0) {
                        item {
                            val bannerSurahNum = latestHist?.surahNumber ?: QuranRepository.getSurahNumberForPage(bannerPage)
                            val bannerSurah = latestHist?.surahName
                                ?: QuranRepository.allSurahMeta.find { it.number == bannerSurahNum }?.name
                                ?: lastReadSurah

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        val targetSurah = QuranRepository.allSurahMeta.find { it.number == bannerSurahNum }
                                            ?: QuranRepository.allSurahMeta.firstOrNull()
                                        if (targetSurah != null) {
                                            openSurah(targetSurah, bannerPage)
                                        }
                                    },
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Terakhir Dibaca (Lanjutkan)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "QS. $bannerSurah • Halaman $bannerPage",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Lanjut ›",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Category Filter Chips
                    item {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(QuranFilterCategory.entries) { category ->
                                val isSelected = category == selectedFilter
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedFilter = category },
                                    label = { Text(category.label, fontSize = 11.5.sp) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (category == QuranFilterCategory.FAVORIT) AccentGold else MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    if (selectedFilter == QuranFilterCategory.RIWAYAT) {
                        val historyItems = quranHistoryList
                        if (historyItems.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), modifier = Modifier.size(54.dp))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("Belum Ada Riwayat Baca", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Surat dan halaman yang Anda buka akan otomatis tercatat di sini.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        } else {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${historyItems.size} Riwayat Tersimpan",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(
                                        onClick = { showConfirmClearQuranDialog = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteSweep,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Hapus Riwayat",
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            items(
                                items = historyItems,
                                key = { "${it.surahNumber}_${it.pageNumber}_${it.timestamp}" },
                                contentType = { "QuranHistoryItem" }
                            ) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(HistoryCardShape)
                                        .clickable {
                                            val foundSurah = QuranRepository.allSurahMeta.find { it.number == item.surahNumber }
                                            if (foundSurah != null) {
                                                openSurah(foundSurah, item.pageNumber)
                                            }
                                        },
                                    shape = HistoryCardShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = CircleShape,
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("${item.surahNumber}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(item.surahName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
                                                Text("Halaman ${item.pageNumber} • ${sdf.format(Date(item.timestamp))}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    } else if (selectedFilter == QuranFilterCategory.FAVORIT) {
                        val favItems = quranFavList
                        if (favItems.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = AccentGold.copy(alpha = 0.5f), modifier = Modifier.size(54.dp))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("Belum Ada Surat / Halaman Favorit", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Tandai halaman atau surat yang sering dibaca dengan tombol penanda agar muncul di sini.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        } else {
                            items(
                                items = favItems,
                                key = { "${it.surahNumber}_${it.pageNumber}" },
                                contentType = { "QuranBookmarkItem" }
                            ) { item ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(HistoryCardShape)
                                        .clickable {
                                            val foundSurah = QuranRepository.allSurahMeta.find { it.number == item.surahNumber }
                                            if (foundSurah != null) {
                                                openSurah(foundSurah, item.pageNumber)
                                            }
                                        },
                                    shape = HistoryCardShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Surface(
                                                color = AccentGold.copy(alpha = 0.15f),
                                                shape = CircleShape,
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(item.surahName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                                Text("Halaman ${item.pageNumber}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AccentGold)
                                    }
                                }
                            }
                        }
                    } else {
                        // Surahs list items with stable key
                        items(
                            items = displayedSurahs,
                            key = { it.number },
                            contentType = { "SurahItem" }
                        ) { surah ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SurahCardShape)
                                .clickable { openSurah(surah) },
                            shape = SurahCardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = CircleShape,
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${surah.number}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = surah.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${surah.englishMeaning} • ${surah.revelation} (${surah.totalAyat} Ayat)",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = surah.arabicName,
                                        fontFamily = quranFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000),
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            } else {
                // ==================== SURAH DETAIL READER ====================
                val surah = selectedSurah!!

                // Main Top Header Bar for Surah Detail Reader (Replaces Adzkaruna Top Header)
                AnimatedVisibility(
                    visible = (viewMode == QuranViewMode.PER_BARIS || isImmersiveBarsVisible),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Surface(
                        color = if (isDark) PrimaryToscaDark else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = {
                                        selectedSurah = null
                                        loadError = null
                                        selectedAyatForTafsir = null
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Kembali ke Daftar Surat",
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    val displaySurah = if (viewMode == QuranViewMode.PER_HALAMAN) {
                                        val sNum = QuranRepository.getSurahNumberForPage(currentMushafPage)
                                        QuranRepository.allSurahMeta.find { it.number == sNum } ?: surah
                                    } else surah
                                    Text(
                                        text = displaySurah.name,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${displaySurah.revelation} • ${displaySurah.totalAyat} Ayat",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Mushaf Style Selector (Tajwid Berwarna vs Mushaf Biasa)
                                if (viewMode == QuranViewMode.PER_HALAMAN) {
                                    Surface(
                                        onClick = { showMushafStyleDialog = true },
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.7f)),
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (currentMushafStyle == MushafStyle.TAJWEED) Icons.Default.Palette else Icons.Default.AutoStories,
                                                contentDescription = "Gaya Mushaf",
                                                tint = AccentGold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (currentMushafStyle == MushafStyle.TAJWEED) "Tajwid" else "Biasa",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                // Toggle Mode Icon (Per Baris vs Per Halaman Mushaf Kemenag)
                                IconButton(
                                    onClick = {
                                        viewMode = if (viewMode == QuranViewMode.PER_BARIS) QuranViewMode.PER_HALAMAN else QuranViewMode.PER_BARIS
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = if (viewMode == QuranViewMode.PER_BARIS) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Filled.ViewList,
                                        contentDescription = "Ganti Mode",
                                        tint = AccentGold
                                    )
                                }
                            }
                        }
                    }
                }

                // Bilah Navigasi Surah (Surah Sebelumnya | Surah Aktif | Surah Berikutnya) Sesuai Referensi
                AnimatedVisibility(
                    visible = (viewMode == QuranViewMode.PER_BARIS || isImmersiveBarsVisible),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val currentSurahNum = if (viewMode == QuranViewMode.PER_HALAMAN) {
                        QuranRepository.getSurahNumberForPage(currentMushafPage)
                    } else {
                        selectedSurah?.number ?: 1
                    }
                    SurahNavigationBar(
                        currentSurahNumber = currentSurahNum,
                        onNavigateToSurah = { targetNum ->
                            val targetMeta = QuranRepository.allSurahMeta.find { it.number == targetNum }
                            if (targetMeta != null) {
                                if (viewMode == QuranViewMode.PER_HALAMAN) {
                                    val startPage = QuranRepository.getStartPageForSurah(targetNum)
                                    currentMushafPage = startPage
                                    selectedSurah = targetMeta
                                } else {
                                    coroutineScope.launch {
                                        surahPagerState.animateScrollToPage(targetNum - 1)
                                    }
                                }
                            }
                        }
                    )
                }

                if (isLoadingSurah && viewMode == QuranViewMode.PER_HALAMAN) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Memuat Surat ${surah.name}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Mengambil lafadz Uthmanic & terjemahan Kemenag RI",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (loadError != null && surah.ayats.isEmpty() && viewMode == QuranViewMode.PER_HALAMAN) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Gagal Memuat Surat",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = loadError ?: "",
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { openSurah(surah) }) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Coba Lagi")
                            }
                        }
                    }
                } else {
                    if (viewMode == QuranViewMode.PER_BARIS) {
                        // ==================== MODE 1: QURAN PER BARIS (SWIPEABLE HORIZONTAL VIEW PAGER) ====================
                        HorizontalPager(
                            state = surahPagerState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            beyondViewportPageCount = 1
                        ) { pageIndex ->
                            val pageSurahNumber = pageIndex + 1
                            SurahPerBarisPage(
                                surahNumber = pageSurahNumber,
                                currentMushafStyle = currentMushafStyle,
                                isDark = isDark,
                                quranFavList = quranFavList,
                                isPlayingAyatAudio = isPlayingAyatAudio,
                                todayReadVerseKeys = todayReadVerseKeys,
                                todayQuranVerseXp = todayQuranVerseXp,
                                onMarkAyatRead = { sNum, sName, aNum ->
                                    val vKey = "$sNum:$aNum"
                                    coroutineScope.launch(Dispatchers.IO) {
                                        xpRepo.recordQuranVerseRead(vKey, sName, aNum)
                                    }
                                },
                                onMarkPageComplete = { page, sName ->
                                    coroutineScope.launch(Dispatchers.IO) {
                                        val wasDone = xpRepo.isQuranPageCompletedToday(page)
                                        val res = xpRepo.recordQuranPageCompleted(page, sName)
                                        if (!wasDone && res.awarded) {
                                            trackerRepo.addTilawahPages(1)
                                        }
                                    }
                                },
                                onPlayAyatAudio = { url -> playAyatAudio(url) },
                                onSaveBookmark = { page, sName, sNum -> saveBookmark(page, sName, sNum) },
                                onOpenTafsir = { sNum, sName, ayat ->
                                    selectedTafsirSurahNumber = sNum
                                    selectedTafsirSurahName = sName
                                    selectedAyatForTafsir = ayat
                                },
                                onCopyAyat = { ayat, sName, sNum -> copyAyat(ayat, sName, sNum) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        // ==================== MODE 2: MUSHAF 15 BARIS PER HALAMAN RESMI (604 HALAMAN) ====================
                        val pageSurahNum = QuranRepository.getSurahNumberForPage(currentMushafPage)
                        val pageSurahMeta = QuranRepository.allSurahMeta.find { it.number == pageSurahNum }

                        var pageData by remember(currentMushafPage) { mutableStateOf<MushafPageData?>(null) }
                        var isLoadingPage by remember(currentMushafPage) { mutableStateOf(true) }

                        LaunchedEffect(currentMushafPage, currentMushafStyle) {
                            blockedVerseKey = null
                            val isTajweed = currentMushafStyle == MushafStyle.TAJWEED
                            val pSurahNum = QuranRepository.getSurahNumberForPage(currentMushafPage)
                            val pSurahMeta = QuranRepository.allSurahMeta.find { it.number == pSurahNum }
                            val pSurahName = pSurahMeta?.name ?: surah.name
                            prefs.recordQuranDailyPage(pSurahNum, pSurahName, currentMushafPage)
                            prefs.addQuranReadingHistory(pSurahNum, pSurahName, currentMushafPage)
                            quranHistoryList = prefs.getQuranReadingHistory()

                            isLoadingPage = true
                            pageData = QuranRepository.getMushafPage(currentMushafPage, context)
                            isLoadingPage = false

                            // Preload font & halaman sekitar secara cerdas
                            QuranRepository.preloadMushafAdjacentPages(context, currentMushafPage, isTajweed)
                        }

                        val mushafBg = Color(0xFFFFFDF7)
                        val goldColor = AccentGold
                        val greenDark = Color(0xFF2E7D32)
                        val greenLight = Color(0xFF4CAF50)
                        val rosetteBg = Color(0xFFFFF8E1)
                        val rosetteStroke = Color(0xFFE65100)
                        val rosetteTxt = Color(0xFFBF360C)
                        val isEvenPage = currentMushafPage % 2 == 0
                        val currentJuz = pageData?.juzNumber ?: QuranRepository.getJuzForPage(currentMushafPage)
                        val currentSurahName = if (pageData?.versesMap?.keys?.any { it.startsWith("${surah.number}:") } == true) {
                            surah.name
                        } else {
                            pageData?.mainSurahName ?: pageSurahMeta?.name ?: surah.name
                        }
                        val isPageBookmarked = quranFavList.any { it.pageNumber == currentMushafPage }

                        // Mode Imersif: Kartu mengisi 100% layar
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(mushafBg)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // 1. HEADER 3 TABLET (Muncul saat bar aktif / layar disentuh) (Muncul saat bar aktif / layar disentuh)
                                AnimatedVisibility(
                                    visible = isImmersiveBarsVisible,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(mushafBg)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(30.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = mushafBg,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, greenDark)
                                            ) {
                                                Text(
                                                    text = currentSurahName,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = greenDark,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }

                                            Surface(
                                                color = mushafBg,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, greenDark)
                                            ) {
                                                Text(
                                                    text = "$currentMushafPage",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = greenDark,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                                )
                                            }

                                            Surface(
                                                color = mushafBg,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, greenDark)
                                            ) {
                                                Text(
                                                    text = "JUZ $currentJuz",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = greenDark,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Canvas(modifier = Modifier.fillMaxWidth().height(1.5.dp)) {
                                            drawLine(
                                                color = greenDark.copy(alpha = 0.25f),
                                                start = Offset(0f, size.height / 2),
                                                end = Offset(size.width, size.height / 2),
                                                strokeWidth = 0.8.dp.toPx()
                                            )
                                        }
                                    }
                                }

                                // 2. KONTEN SVG MUSHAF MADINAH RESMI DENGAN SISTEM TAJWEED V4 QURAN.COM
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SvgMushafPageView(
                                        pageNumber = currentMushafPage,
                                        isDark = isDark,
                                        isTajweed = (currentMushafStyle == MushafStyle.TAJWEED),
                                        clearHighlightSignal = clearHighlightTrigger,
                                        onAyatLongPress = { sNum, aNum ->
                                            coroutineScope.launch {
                                                val vKey = "$sNum:$aNum"
                                                val foundAyat = pageData?.versesMap?.get(vKey)
                                                    ?: QuranRepository.getSurahDetail(sNum)?.ayats?.find { it.number == aNum }
                                                if (foundAyat != null) {
                                                    selectedTafsirSurahNumber = sNum
                                                    selectedTafsirSurahName = QuranRepository.allSurahMeta.find { it.number == sNum }?.name ?: "Surat $sNum"
                                                    selectedAyatForTafsir = foundAyat
                                                }
                                            }
                                        },
                                        onToggleFullscreen = {
                                            isImmersiveBarsVisible = !isImmersiveBarsVisible
                                        },
                                        onSwipeNext = {
                                            if (currentMushafPage < 604) currentMushafPage++
                                        },
                                        onSwipePrev = {
                                            if (currentMushafPage > 1) currentMushafPage--
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // 3. BOTTOM PANEL: TOOLBAR AKSI & NAVIGASI HALAMAN (Muncul saat bar aktif / layar disentuh)
                                AnimatedVisibility(
                                    visible = isImmersiveBarsVisible,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(mushafBg)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        // Tombol Aksi di Panel Bawah
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 4.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Kotak Tombol "Tafsir dan Terjemahan" (Dimensi, padding, dan border radius disamakan presisi dengan tombol PRO)
                                            Box(
                                                modifier = Modifier
                                                    .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(3.dp))
                                                    .clickable { showPageVersesSheet = true }
                                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "Tafsir dan Terjemahan",
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White,
                                                        letterSpacing = 0.2.sp,
                                                        style = TextStyle(
                                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                            lineHeight = 9.sp
                                                        )
                                                    )
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                // Tombol Unduh (Styling compact persis tombol PRO)
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            if (cachedPageCount >= 600) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                                            shape = RoundedCornerShape(3.dp)
                                                        )
                                                        .clickable { showDownloadPromptDialog = true }
                                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = if (cachedPageCount >= 600) Icons.Default.CheckCircle else Icons.Default.CloudDownload,
                                                            contentDescription = null,
                                                            tint = if (cachedPageCount >= 600) Color(0xFF2E7D32) else Color(0xFFE65100),
                                                            modifier = Modifier.size(10.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = if (cachedPageCount >= 600) "Offline" else "Unduh",
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Black,
                                                            color = if (cachedPageCount >= 600) Color(0xFF2E7D32) else Color(0xFFE65100),
                                                            letterSpacing = 0.2.sp,
                                                            style = TextStyle(
                                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                                lineHeight = 9.sp
                                                            )
                                                        )
                                                    }
                                                }

                                                // Status Otomatis Penyelesaian Halaman Mushaf
                                                val isPageCompletedToday = remember(xpStateVersion, currentMushafPage) {
                                                    xpRepo.isQuranPageCompletedToday(currentMushafPage)
                                                }
                                                var mushafDwellSeconds by remember(currentMushafPage) { mutableIntStateOf(0) }
                                                LaunchedEffect(currentMushafPage, isPageCompletedToday, isLoadingPage) {
                                                    if (!isPageCompletedToday && !isLoadingPage) {
                                                        while (mushafDwellSeconds < 20) {
                                                            delay(1000L)
                                                            mushafDwellSeconds++
                                                        }
                                                        val verseKeys = pageData?.versesMap?.keys?.toList() ?: emptyList()
                                                        val res = withContext(Dispatchers.IO) {
                                                            xpRepo.recordQuranPageCompleted(currentMushafPage, currentSurahName, verseKeys)
                                                        }
                                                        if (res.awarded) {
                                                            trackerRepo.addTilawahPages(1)
                                                        }
                                                    }
                                                }
                                                if (isPageCompletedToday) {
                                                    Box(
                                                        modifier = Modifier
                                                            .border(
                                                                0.8.dp,
                                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                                RoundedCornerShape(3.dp)
                                                            )
                                                            .background(
                                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                                                shape = RoundedCornerShape(3.dp)
                                                            )
                                                            .padding(horizontal = 4.dp, vertical = 1.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(10.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(3.dp))
                                                            Text(
                                                                text = "Terbaca ✓",
                                                                fontSize = 8.5.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = MaterialTheme.colorScheme.primary,
                                                                letterSpacing = 0.2.sp,
                                                                style = TextStyle(
                                                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                                    lineHeight = 9.sp
                                                                )
                                                            )
                                                        }
                                                    }
                                                }

                                                // Tombol Tandai Bookmark (Styling compact persis tombol PRO)
                                                Box(
                                                    modifier = Modifier
                                                        .border(0.8.dp, if (isPageBookmarked) AccentGold else greenDark, RoundedCornerShape(3.dp))
                                                        .background(mushafBg, shape = RoundedCornerShape(3.dp))
                                                        .clickable {
                                                            saveBookmark(currentMushafPage, currentSurahName, pageSurahNum)
                                                        }
                                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                            contentDescription = null,
                                                            tint = if (isPageBookmarked) AccentGold else greenDark,
                                                            modifier = Modifier.size(10.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = if (isPageBookmarked) "Ditandai" else "Tandai Hal. $currentMushafPage",
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Black,
                                                            color = greenDark,
                                                            letterSpacing = 0.2.sp,
                                                            style = TextStyle(
                                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                                lineHeight = 9.sp
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        Canvas(modifier = Modifier.fillMaxWidth().height(1.5.dp)) {
                                            drawLine(greenDark.copy(alpha = 0.22f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 0.6.dp.toPx())
                                        }

                                        // FOOTER NAVIGASI HALAMAN (Gaya kitab Arab)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(28.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Halaman Selanjutnya (Geser kiri-ke-kanan gaya Arab)
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable(enabled = currentMushafPage < 604) {
                                                    currentMushafPage++
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ChevronLeft,
                                                    contentDescription = "Hal. Berikutnya",
                                                    tint = if (currentMushafPage < 604) greenDark else Color.LightGray,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "‹ Hal. ${currentMushafPage + 1}",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (currentMushafPage < 604) greenDark else Color.LightGray
                                                )
                                            }

                                            Text(
                                                text = "Juz $currentJuz • Hal. $currentMushafPage / 604",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = greenDark.copy(alpha = 0.85f)
                                            )

                                            // Halaman Sebelumnya
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable(enabled = currentMushafPage > 1) {
                                                    currentMushafPage--
                                                }
                                            ) {
                                                Text(
                                                    text = "Hal. ${currentMushafPage - 1} ›",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (currentMushafPage > 1) greenDark else Color.LightGray
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.ChevronRight,
                                                    contentDescription = "Hal. Sebelumnya",
                                                    tint = if (currentMushafPage > 1) greenDark else Color.LightGray,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        



                                            

                        // ==================== BOTTOM SHEET: DAFTAR AYAT & TAFSIR HALAMAN INI ====================
                        if (showPageVersesSheet && selectedAyatForTafsir == null) {
                            var ayatSearchQuery by remember { mutableStateOf("") }
                            var selectedScopeIndex by remember { mutableIntStateOf(0) } // 0 = Halaman Ini, 1 = Semua Ayat Surat

                            val versesOnPage = remember(pageData, surah, currentMushafPage) {
                                val mapVerses = pageData?.versesMap?.values?.toList()
                                if (!mapVerses.isNullOrEmpty()) {
                                    mapVerses
                                } else {
                                    surah.ayats.map { if (it.surahNumber > 0) it else it.copy(surahNumber = surah.number) }
                                }
                            }

                            val filteredVerses = remember(ayatSearchQuery, selectedScopeIndex, versesOnPage, surah) {
                                val query = ayatSearchQuery.trim()
                                val baseList = if (selectedScopeIndex == 0) {
                                    versesOnPage
                                } else {
                                    surah.ayats.map { if (it.surahNumber > 0) it else it.copy(surahNumber = surah.number) }
                                }
                                if (query.isBlank()) {
                                    baseList
                                } else {
                                    val numberQuery = query.filter { it.isDigit() }.toIntOrNull()
                                    baseList.filter { ayat ->
                                        (numberQuery != null && ayat.number == numberQuery) ||
                                        ayat.number.toString() == query ||
                                        ayat.translation.contains(query, ignoreCase = true) ||
                                        ayat.latin.contains(query, ignoreCase = true) ||
                                        ayat.arabic.contains(query)
                                    }
                                }
                            }

                            val distinctFilteredVerses = remember(filteredVerses, surah) {
                                val seen = mutableSetOf<String>()
                                filteredVerses.filter { ayat ->
                                    val sNum = if (ayat.surahNumber > 0) ayat.surahNumber else surah.number
                                    seen.add("${sNum}_${ayat.number}")
                                }
                            }

                            ModalBottomSheet(
                                onDismissRequest = { showPageVersesSheet = false },
                                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.88f)
                                        .padding(horizontal = 16.dp)
                                ) {
                                    // Header BottomSheet
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Tafsir & Terjemahan Ayat",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "QS. $currentSurahName • Hal. $currentMushafPage • Juz $currentJuz",
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { showPageVersesSheet = false }) {
                                            Icon(Icons.Default.Close, contentDescription = "Tutup")
                                        }
                                    }

                                    // Fitur Pencarian Ayat Sesuai Surat yang Dibaca
                                    OutlinedTextField(
                                        value = ayatSearchQuery,
                                        onValueChange = { ayatSearchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = "Cari ayat di QS. ${surah.name} (nomor/terjemahan)...",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Cari",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            if (ayatSearchQuery.isNotEmpty()) {
                                                IconButton(onClick = { ayatSearchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    )

                                    // Tab / Filter Scope atau Status Pencarian
                                    if (ayatSearchQuery.isBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = selectedScopeIndex == 0,
                                                onClick = { selectedScopeIndex = 0 },
                                                label = {
                                                    Text(
                                                        text = "Halaman Ini (${versesOnPage.size} Ayat)",
                                                        fontSize = 11.sp,
                                                        fontWeight = if (selectedScopeIndex == 0) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                leadingIcon = if (selectedScopeIndex == 0) {
                                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                                } else null,
                                                shape = RoundedCornerShape(8.dp),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            )

                                            FilterChip(
                                                selected = selectedScopeIndex == 1,
                                                onClick = { selectedScopeIndex = 1 },
                                                label = {
                                                    Text(
                                                        text = "Semua Ayat QS. ${surah.name} (${surah.ayats.size})",
                                                        fontSize = 11.sp,
                                                        fontWeight = if (selectedScopeIndex == 1) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                },
                                                leadingIcon = if (selectedScopeIndex == 1) {
                                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                                } else null,
                                                shape = RoundedCornerShape(8.dp),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (filteredVerses.isNotEmpty())
                                                    "Ditemukan ${filteredVerses.size} ayat di QS. ${surah.name}"
                                                else
                                                    "Tidak ada ayat yang cocok",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (filteredVerses.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                            )
                                            TextButton(
                                                onClick = { ayatSearchQuery = "" },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Reset", fontSize = 11.sp)
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    if (filteredVerses.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    imageVector = Icons.Default.SearchOff,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                                    modifier = Modifier.size(46.dp)
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Text(
                                                    text = "Ayat Tidak Ditemukan",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Tidak ada ayat yang cocok dengan \"$ayatSearchQuery\" pada QS. ${surah.name}.\nCoba cari nomor ayat (contoh: 255) atau kata terjemahan lainnya.",
                                                    fontSize = 11.5.sp,
                                                    textAlign = TextAlign.Center,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            contentPadding = PaddingValues(vertical = 8.dp)
                                        ) {
                                            items(
                                                items = distinctFilteredVerses,
                                                key = { ayatItem ->
                                                    val sNum = if (ayatItem.surahNumber > 0) ayatItem.surahNumber else surah.number
                                                    "${sNum}_${ayatItem.number}"
                                                }
                                            ) { ayatItem ->
                                                val ayatSurahNum = if (ayatItem.surahNumber > 0) ayatItem.surahNumber else surah.number
                                                val ayatSurahMeta = QuranRepository.allSurahMeta.find { it.number == ayatSurahNum }
                                                val ayatSurahName = ayatSurahMeta?.name ?: surah.name

                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        // Row 1: Badge Nomor Ayat & Tombol Aksi
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Surface(
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    shape = RoundedCornerShape(6.dp)
                                                                ) {
                                                                    Text(
                                                                        text = "QS. $ayatSurahName • Ayat ${ayatItem.number}",
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = Color.White,
                                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                                    )
                                                                }

                                                                val isOnPage = versesOnPage.any { it.number == ayatItem.number && (it.surahNumber <= 0 || it.surahNumber == ayatSurahNum) }
                                                                if (isOnPage) {
                                                                    Surface(
                                                                        color = Color(0xFFE8F5E9),
                                                                        shape = RoundedCornerShape(6.dp),
                                                                        border = BorderStroke(0.8.dp, Color(0xFF81C784))
                                                                    ) {
                                                                        Text(
                                                                            text = "📍 Hal. $currentMushafPage",
                                                                            fontSize = 9.5.sp,
                                                                            fontWeight = FontWeight.SemiBold,
                                                                            color = Color(0xFF2E7D32),
                                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }

                                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                                val sheetVerseKey = "$ayatSurahNum:${ayatItem.number}"
                                                                val isSheetAyatRead = todayReadVerseKeys.contains(sheetVerseKey)
                                                                if (isSheetAyatRead) {
                                                                    Surface(
                                                                        shape = RoundedCornerShape(6.dp),
                                                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                                                    ) {
                                                                        Text(
                                                                            text = "Dibaca ✓",
                                                                            fontSize = 9.5.sp,
                                                                            fontWeight = FontWeight.Bold,
                                                                            color = MaterialTheme.colorScheme.primary,
                                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                                        )
                                                                    }
                                                                }

                                                                FilledTonalButton(
                                                                    onClick = {
                                                                        selectedTafsirSurahNumber = ayatSurahNum
                                                                        selectedTafsirSurahName = ayatSurahName
                                                                        selectedAyatForTafsir = ayatItem
                                                                    },
                                                                    shape = RoundedCornerShape(6.dp),
                                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                    modifier = Modifier.height(28.dp),
                                                                    colors = ButtonDefaults.filledTonalButtonColors(
                                                                        containerColor = MaterialTheme.colorScheme.primary,
                                                                        contentColor = Color.White
                                                                    )
                                                                ) {
                                                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(12.dp))
                                                                    Spacer(modifier = Modifier.width(3.dp))
                                                                    Text("Tafsir", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                                }

                                                                if (ayatItem.audioUrl.isNotBlank()) {
                                                                    IconButton(
                                                                        onClick = { playAyatAudio(ayatItem.audioUrl) },
                                                                        modifier = Modifier.size(28.dp)
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = if (isPlayingAyatAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                                                                            contentDescription = "Murottal",
                                                                            tint = MaterialTheme.colorScheme.primary,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                }

                                                                IconButton(
                                                                    onClick = { copyAyat(ayatItem, ayatSurahName, ayatSurahNum) },
                                                                    modifier = Modifier.size(28.dp)
                                                                ) {
                                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                                                                }

                                                                IconButton(
                                                                    onClick = { shareAyat(ayatItem, ayatSurahName, ayatSurahNum) },
                                                                    modifier = Modifier.size(28.dp)
                                                                ) {
                                                                    Icon(Icons.Default.Share, contentDescription = "Bagikan", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(8.dp))

                                                        // Teks Arab - Font Quran Indo-Pak (LPMQ) biasa tanpa tajwid
                                                        Text(
                                                            text = ayatItem.arabic,
                                                            fontFamily = quranFontFamily,
                                                            fontSize = 20.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            lineHeight = 30.sp,
                                                            textAlign = TextAlign.End,
                                                            color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000),
                                                            modifier = Modifier.fillMaxWidth()
                                                        )

                                                        if (ayatItem.latin.isNotBlank()) {
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(
                                                                text = ayatItem.latin,
                                                                fontSize = 11.5.sp,
                                                                fontStyle = FontStyle.Italic,
                                                                lineHeight = 16.sp,
                                                                color = if (isDark) Color(0xFF80CBC4) else Color(0xFF004D40)
                                                            )
                                                        }

                                                        Spacer(modifier = Modifier.height(6.dp))

                                                        // Terjemahan Kemenag RI
                                                        Text(
                                                            text = ayatItem.translation,
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                                                            ),
                                                            fontSize = 11.5.sp,
                                                            lineHeight = 16.sp,
                                                            color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        
                            // ==================== DIALOG 0: PILIH GAYA MUSHAF (TAJWID WARNA VS BIASA) ====================
        if (showMushafStyleDialog) {
            var tempSelectedStyle by remember { mutableStateOf(currentMushafStyle) }

            AlertDialog(
                onDismissRequest = {
                    showMushafStyleDialog = false
                    prefs.setMushafStyleChosen(true)
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(34.dp)
                    )
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Pilih Gaya Mushaf Per Halaman",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "15 Baris KFGQPC Hafs Utsmani (Madinah)",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Pilih gaya tampilan lembaran Al-Qur'an sesuai kenyamanan membaca Anda:",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Opsi 1: Gaya Mushaf Utsmani Tajwid Berwarna
                        Surface(
                            onClick = { tempSelectedStyle = MushafStyle.TAJWEED },
                            shape = RoundedCornerShape(12.dp),
                            color = if (tempSelectedStyle == MushafStyle.TAJWEED) PrimaryTosca.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (tempSelectedStyle == MushafStyle.TAJWEED) 2.dp else 1.dp,
                                color = if (tempSelectedStyle == MushafStyle.TAJWEED) PrimaryTosca else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = tempSelectedStyle == MushafStyle.TAJWEED,
                                    onClick = { tempSelectedStyle = MushafStyle.TAJWEED },
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryTosca)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Tajwid Berwarna",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (tempSelectedStyle == MushafStyle.TAJWEED) PrimaryTosca else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = AccentGold.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "Rekomendasi",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AccentGold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "15 Baris Mushaf KFGQPC Hafs Utsmani dengan kaidah hukum tajwid warna lengkap (Mad, Ghunnah, Qalqalah, Ikhfa, Idgham, Iqlab).",
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Opsi 2: Gaya Mushaf Utsmani Biasa
                        Surface(
                            onClick = { tempSelectedStyle = MushafStyle.BIASA },
                            shape = RoundedCornerShape(12.dp),
                            color = if (tempSelectedStyle == MushafStyle.BIASA) AccentGold.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (tempSelectedStyle == MushafStyle.BIASA) 2.dp else 1.dp,
                                color = if (tempSelectedStyle == MushafStyle.BIASA) AccentGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = tempSelectedStyle == MushafStyle.BIASA,
                                    onClick = { tempSelectedStyle = MushafStyle.BIASA },
                                    colors = RadioButtonDefaults.colors(selectedColor = AccentGold)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Mushaf Biasa (Standar)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (tempSelectedStyle == MushafStyle.BIASA) AccentGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "15 Baris Mushaf KFGQPC Hafs Utsmani standar hitam elegan cetakan Kompleks Percetakan Al-Qur'an Raja Fahd Madinah.",
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            currentMushafStyle = tempSelectedStyle
                            prefs.setMushafStyle(tempSelectedStyle)
                            prefs.setMushafStyleChosen(true)
                            showMushafStyleDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Terapkan Gaya")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showMushafStyleDialog = false
                            prefs.setMushafStyleChosen(true)
                        }
                    ) {
                        Text("Tutup")
                    }
                }
            )
        }

        // ==================== DIALOG 1: UNDUH MUSHAF OFFLINE (POP UP PERTAMA KALI) ====================
        if (showDownloadPromptDialog) {
            val isPromptTajweed = currentMushafStyle == MushafStyle.TAJWEED
            val promptStyleTitle = if (isPromptTajweed) "Tajwid Berwarna" else "Biasa Standar"

            AlertDialog(
                onDismissRequest = {
                    showDownloadPromptDialog = false
                    prefs.setMushafDownloadPrompted(true)
                },
                icon = {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                },
                title = {
                    Text(
                        text = "Unduh Mushaf $promptStyleTitle (604 Halaman)?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Unduh seluruh lembaran Mushaf Madinah $promptStyleTitle (KFGQPC) agar Anda dapat membaca dengan sangat cepat, lancar tanpa kendala/ngelag, dan 100% offline tanpa kuota internet.\n\nJika memilih 'Nanti Saja', lembaran mushaf tetap dapat dibaca secara langsung (diunduh otomatis per halaman saat dibuka).",
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        if (cachedPageCount > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Sudah tersimpan di perangkat: $cachedPageCount / 604 halaman",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDownloadPromptDialog = false
                            prefs.setMushafDownloadPrompted(true)
                            isDownloadingAllMushaf = true
                            coroutineScope.launch {
                                QuranRepository.downloadAllMushafPages(context, isPromptTajweed) { downloaded, total ->
                                    downloadProgressCount = downloaded
                                    totalMushafPages = total
                                    cachedPageCount = downloaded
                                }
                                isDownloadingAllMushaf = false
                                prefs.setMushafAllDownloaded(true)
                                snackbarHostState.showSnackbar("Alhamdulillah! Seluruh 604 halaman mushaf $promptStyleTitle telah tersimpan offline 📖✨")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Unduh Sekarang")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDownloadPromptDialog = false
                            prefs.setMushafDownloadPrompted(true)
                        }
                    ) {
                        Text("Nanti Saja")
                    }
                }
            )
        }

        // ==================== DIALOG 2: PROGRES DOWNLOAD MUSHAF ====================
        if (isDownloadingAllMushaf) {
            AlertDialog(
                onDismissRequest = { /* jangan tutup saat klik luar */ },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Mengunduh Mushaf Offline...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        val percent = if (totalMushafPages > 0) (downloadProgressCount * 100 / totalMushafPages) else 0
                        LinearProgressIndicator(
                            progress = { if (totalMushafPages > 0) downloadProgressCount.toFloat() / totalMushafPages else 0f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$downloadProgressCount / $totalMushafPages Halaman", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$percent%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Halaman yang tersimpan langsung dapat dibaca tanpa internet.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { isDownloadingAllMushaf = false }) {
                        Text("Lanjutkan di Latar Belakang")
                    }
                }
            )
        }

        // ==================== DIALOG 3: KONFIRMASI HAPUS RIWAYAT QURAN ====================
        if (showConfirmClearQuranDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmClearQuranDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hapus Riwayat Qur'an?", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text(
                        "Daftar riwayat bacaan Al-Qur'an dan penanda terakhir dibaca akan dibersihkan. Halaman favorit Anda tetap aman tersimpan.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            prefs.clearQuranReadingHistory()
                            quranHistoryList = emptyList()
                            lastReadPage = 0
                            showConfirmClearQuranDialog = false
                            Toast.makeText(context, "Riwayat Al-Qur'an telah dibersihkan", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmClearQuranDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }

        // ==================== BOTTOM SHEET: TAFSIR LENGKAP KEMENAG RI & AUDIO MUROTTAL ====================
        if (selectedAyatForTafsir != null) {
            val ayat = selectedAyatForTafsir!!
            val surahName = selectedTafsirSurahName.ifBlank { selectedSurah?.name ?: "Al-Qur'an" }
            val tafsirSurahNum = selectedTafsirSurahNumber.takeIf { it > 0 } ?: selectedSurah?.number ?: 1
            val tafsirVerseKey = "$tafsirSurahNum:${ayat.number}"

            // Automatic tracking saat pengguna membaca tafsir/terjemahan ayat (>= 3 detik aktif)
            LaunchedEffect(tafsirVerseKey) {
                if (!todayReadVerseKeys.contains(tafsirVerseKey)) {
                    delay(3000L)
                    withContext(Dispatchers.IO) {
                        xpRepo.recordQuranVerseRead(tafsirVerseKey, surahName, ayat.number)
                    }
                }
            }

            ModalBottomSheet(
                onDismissRequest = {
                    selectedAyatForTafsir = null
                    clearHighlightTrigger++
                    if (isPlayingAyatAudio) {
                        mediaPlayer?.stop()
                        mediaPlayer?.release()
                        mediaPlayer = null
                        isPlayingAyatAudio = false
                    }
                },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 32.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Tafsir: Nama Surah, Ayat, & Aksi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Surat $surahName : Ayat ${ayat.number}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Khath Madinah Resmi • Tafsir Kemenag RI",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (ayat.audioUrl.isNotBlank()) {
                                IconButton(
                                    onClick = { playAyatAudio(ayat.audioUrl) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingAyatAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "Audio Ayat",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { copyAyat(ayat, surahName) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Salin", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }

                            IconButton(
                                onClick = { shareAyat(ayat, surahName) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Bagikan", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }

                            IconButton(
                                onClick = {
                                    selectedAyatForTafsir = null
                                    clearHighlightTrigger++
                                    if (isPlayingAyatAudio) {
                                        mediaPlayer?.stop()
                                        mediaPlayer?.release()
                                        mediaPlayer = null
                                        isPlayingAyatAudio = false
                                    }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Lafadz Ayat Arab - Khath Resmi King Fahd Glorious Complex V2 (KFGQPC V2) & Tajweed V4
                    val tafsirSurahNum = selectedTafsirSurahNumber.takeIf { it > 0 } ?: (selectedSurah?.number ?: 1)
                    var tafsirQcfVerse by remember(tafsirSurahNum, ayat.number) {
                        mutableStateOf<QcfVerse?>(null)
                    }
                    var tafsirQcfFont by remember(tafsirSurahNum, ayat.number) {
                        mutableStateOf<FontFamily?>(null)
                    }

                    LaunchedEffect(tafsirSurahNum, ayat.number) {
                        val verses = QuranRepository.getSurahQcfVerses(tafsirSurahNum, context)
                        val matched = verses.find { it.verseNumber == ayat.number }
                        if (matched != null) {
                            tafsirQcfVerse = matched
                            val font = QcfFontManager.getOrDownloadFont(context, matched.pageNumber, isTajweed = true)
                            tafsirQcfFont = font
                        }
                    }

                    val tafsirArabicAnnotated: AnnotatedString = remember(tafsirQcfVerse, tafsirQcfFont, isDark) {
                        val qVerse = tafsirQcfVerse
                        val fontLoaded = tafsirQcfFont != null
                        if (qVerse != null && qVerse.words.isNotEmpty()) {
                            buildAnnotatedString {
                                for ((index, word) in qVerse.words.withIndex()) {
                                    if (index > 0) append(" ")
                                    val start = length
                                    val glyph = if (fontLoaded && word.codeV2.isNotBlank()) {
                                        word.codeV2
                                    } else {
                                        if (word.charTypeName == "end") "۝${toArabicDigits(word.verseNumber)}" else word.textUthmani
                                    }
                                    append(glyph)
                                    val end = length

                                    val wordColor = if (word.charTypeName == "end") {
                                        if (isDark) Color(0xFFFFCC80) else Color(0xFFBF360C)
                                    } else {
                                        val rule = TajweedHelper.getDominantTajweedRule(word.textUthmaniTajweed)
                                        rule?.let { TajweedHelper.getRuleColor(it, isDark) } ?: if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                                    }

                                    addStyle(SpanStyle(color = wordColor), start, end)
                                }
                            }
                        } else {
                            TajweedHelper.parseTajweed(
                                rawText = ayat.arabicTajweed.ifBlank { ayat.arabic },
                                isTajweed = true,
                                isDark = isDark,
                                baseColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                            )
                        }
                    }

                    val activeTafsirFont = tafsirQcfFont ?: MadinahFontFamily
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = tafsirArabicAnnotated,
                            fontFamily = activeTafsirFont,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 44.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (ayat.latin.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = ayat.latin,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Terjemahan Kemenag RI
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Terjemahan Kemenag RI:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ayat.translation,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                                ),
                                color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Section Header Tafsir Kemenag RI
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tafsir Lengkap Kemenag RI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider(
                        color = AccentGold.copy(alpha = 0.4f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Tafsir Content (Live from API Kemenag)
                    if (isLoadingTafsir) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Mengambil tafsir resmi Kemenag RI...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        Text(
                            text = tafsirContent ?: "Tafsir belum tersedia.",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 18.sp,
                            color = if (isDark) Color(0xFFECEFF1) else Color.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }

    }

        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/**
 * Tampilan Presisi Halaman Mushaf Madinah QCF V2 / QCF V4 Tajweed (604 Halaman Cetak).
 *
 * Mengikuti susunan 15 baris mushaf cetak Raja Fahd Madinah secara presisi:
 * - Menggunakan font per-halaman resmi QCF (p1.ttf s/d p604.ttf) dari Quran.com API / Quran Foundation.
 * - Mengelompokkan kata per line_number secara ketat tanpa Compose word-wrap liar.
 * - Tidak ada kata yang berpindah baris atau terpotong.
 * - Mendukung mode Mushaf Biasa (teks hijau gelap/hitam klasik) & Tajwid Berwarna resmi.
 */
@Composable
fun Mushaf15LinesView(
    pageData: MushafPageData,
    isTajweed: Boolean,
    isDark: Boolean,
    onAyatClick: ((QuranAyat) -> Unit)? = null,
    onToggleFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val frameGold = AccentGold
    val greenDark = Color(0xFF1B5E20)
    val pageBg = if (isDark) Color(0xFF13171C) else Color(0xFFFFFDF7)
    val textColor = if (isDark) Color(0xFFECEFF1) else Color(0xFF142E1B)

    // Memuat font resmi QCF per nomor halaman
    var qcfFontFamily by remember(pageData.pageNumber, isTajweed) {
        mutableStateOf(QcfFontManager.getLoadedFont(pageData.pageNumber, isTajweed))
    }
    var isFontLoading by remember(pageData.pageNumber, isTajweed) {
        mutableStateOf(qcfFontFamily == null)
    }

    LaunchedEffect(pageData.pageNumber, isTajweed) {
        if (qcfFontFamily == null) {
            isFontLoading = true
            val font = QcfFontManager.getOrDownloadFont(context, pageData.pageNumber, isTajweed = isTajweed)
            qcfFontFamily = font
            isFontLoading = false
        }
        // Prefetch font halaman sekitar
        QcfFontManager.prefetchAdjacentFonts(context, pageData.pageNumber, isTajweed = isTajweed)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ==================== 1. PAGE HEADER (Bagian Atas Mushaf) ====================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sisi Kanan (RTL): Nama Surat
            Text(
                text = "سُورَةُ ${pageData.mainSurahName}",
                fontFamily = MadinahFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) AccentGold else greenDark
            )

            // Sisi Tengah: Indikator Hizb
            Text(
                text = "الحزب ${toArabicDigits(pageData.hizbNumber)}",
                fontFamily = MadinahFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color(0xFFFFCC80) else Color(0xFF8D6E63)
            )

            // Sisi Kiri: Nomor Juz
            Text(
                text = "الجزء ${toArabicDigits(pageData.juzNumber)}",
                fontFamily = MadinahFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) AccentGold else greenDark
            )
        }

        // ==================== 2. MUSHAF 15-LINES FRAME (Bingkai Cetak Madinah) ====================
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(enabled = onToggleFullscreen != null) { onToggleFullscreen?.invoke() }
                .border(1.6.dp, frameGold.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                .padding(2.5.dp)
                .border(0.9.dp, greenDark.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val availableHeight = maxHeight
            val computedLineHeight = ((availableHeight - 12.dp) / 15).coerceAtLeast(24.dp)
            val computedFontSize = (computedLineHeight.value * 0.44f).coerceIn(12f, 19.5f).sp

            if (isFontLoading && qcfFontFamily == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = greenDark,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Memuat Mushaf Madinah QCF Hal. ${pageData.pageNumber}...",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDark) Color(0xFFFFCC80) else greenDark
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = if (pageData.pageNumber <= 2) Arrangement.Center else Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    for (line in pageData.lines) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(computedLineHeight),
                            contentAlignment = Alignment.Center
                        ) {
                            if (line.isSurahHeader) {
                                // Ornamen Kepala Surat Resmi Mushaf Madinah
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((computedLineHeight * 0.92f).coerceAtMost(32.dp)),
                                    color = if (isDark) Color(0xFF262015) else Color(0xFFFFF8E7),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(1.2.dp, frameGold)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (line.totalAyat > 0) "آيَاتُهَا ${toArabicDigits(line.totalAyat)}" else "QS. ${line.surahNameLatin}",
                                            fontFamily = MadinahFontFamily,
                                            fontSize = (computedFontSize.value * 0.65f).sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDark) Color(0xFFFFCC80) else Color(0xFF8D6E63)
                                        )
                                        Text(
                                            text = "سُورَةُ ${line.surahNameArabic}",
                                            fontFamily = MadinahFontFamily,
                                            fontSize = (computedFontSize.value * 0.88f).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) AccentGold else greenDark
                                        )
                                        Text(
                                            text = if (line.revelation.contains("Mek", ignoreCase = true) || line.revelation.contains("Mak", ignoreCase = true)) "مَكِّيَّة" else "مَدَنِيَّة",
                                            fontFamily = MadinahFontFamily,
                                            fontSize = (computedFontSize.value * 0.65f).sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDark) Color(0xFFFFCC80) else Color(0xFF8D6E63)
                                        )
                                    }
                                }
                            } else if (line.isBismillah) {
                                // Garis Basmalah Resmi Mushaf Madinah dengan Tajwid Quran.com
                                val bismillahAnnotated = if (isTajweed) {
                                    TajweedHelper.buildBismillahAnnotatedString(isTajweed = true, isDark = isDark, useQcfGlyphs = false)
                                } else {
                                    buildAnnotatedString {
                                        append("بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ")
                                        addStyle(SpanStyle(color = textColor, fontWeight = FontWeight.Bold), 0, length)
                                    }
                                }
                                Text(
                                    text = bismillahAnnotated,
                                    fontFamily = MadinahFontFamily,
                                    fontSize = (computedFontSize.value * 1.05f).sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else if (line.words.isNotEmpty()) {
                                // Baris Teks Ayat (Strict Non-Wrapping QCF V2 / V4 Tajweed)
                                val firstWord = line.words.firstOrNull()
                                val lineVerse = firstWord?.verseKey?.let { vKey ->
                                    pageData.versesMap[vKey]
                                }

                                val activeFont = qcfFontFamily ?: MadinahFontFamily
                                val isUsingQcfFont = qcfFontFamily != null

                                // Membangun baris teks dengan pemetaan kaidah QCF
                                val lineAnnotatedString = buildAnnotatedString {
                                    for ((index, word) in line.words.withIndex()) {
                                        if (index > 0) append(" ")
                                        val start = length
                                        val wordGlyph = if (isUsingQcfFont && word.codeV2.isNotBlank()) {
                                            word.codeV2
                                        } else {
                                            if (word.charTypeName == "end") "۝${toArabicDigits(word.verseNumber)}" else word.textUthmani
                                        }
                                        append(wordGlyph)
                                        val end = length

                                        if (isTajweed) {
                                            if (word.charTypeName == "end") {
                                                addStyle(
                                                    SpanStyle(
                                                        color = if (isDark) Color(0xFFFFCC80) else Color(0xFFBF360C),
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    start,
                                                    end
                                                )
                                            } else {
                                                val rule = TajweedHelper.getDominantTajweedRule(word.textUthmaniTajweed)
                                                val ruleColor = rule?.let { TajweedHelper.getRuleColor(it, isDark) } ?: textColor
                                                addStyle(
                                                    SpanStyle(
                                                        color = ruleColor,
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    start,
                                                    end
                                                )
                                            }
                                        } else {
                                            addStyle(
                                                SpanStyle(
                                                    color = textColor,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                start,
                                                end
                                            )
                                        }
                                    }
                                }

                                val isCentered = (pageData.pageNumber <= 2) || (line.words.size < 4 && line.lineNumber == 15)

                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = lineAnnotatedString,
                                        fontFamily = activeFont,
                                        fontSize = computedFontSize,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = if (isCentered) TextAlign.Center else TextAlign.Justify,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = onAyatClick != null && lineVerse != null) {
                                                lineVerse?.let { onAyatClick?.invoke(it) }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================== 3. PAGE FOOTER (Nomor Halaman Cetak) ====================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "— ${toArabicDigits(pageData.pageNumber)} —",
                fontFamily = MadinahFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFB0BEC5) else Color(0xFF5D4037)
            )
        }
    }
}

/**
 * Bilah Navigasi Surah Horizontal:
 * Menampilkan [ < ] Surah sebelumnya | Surah aktif (Hijau) | Surah berikutnya [ > ]
 * Sesuai referensi gambar UI navigasi surah.
 */
@Composable
fun SurahNavigationBar(
    currentSurahNumber: Int,
    onNavigateToSurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val prevSurah = remember(currentSurahNumber) {
        if (currentSurahNumber > 1) QuranRepository.allSurahMeta.find { it.number == currentSurahNumber - 1 } else null
    }
    val currentSurah = remember(currentSurahNumber) {
        QuranRepository.allSurahMeta.find { it.number == currentSurahNumber }
    }
    val nextSurah = remember(currentSurahNumber) {
        if (currentSurahNumber < 114) QuranRepository.allSurahMeta.find { it.number == currentSurahNumber + 1 } else null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tombol Navigasi Sebelumnya (<)
            IconButton(
                onClick = {
                    if (prevSurah != null) onNavigateToSurah(prevSurah.number)
                },
                enabled = prevSurah != null,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Surah Sebelumnya",
                    tint = if (prevSurah != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Kolom Surah Sebelumnya
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = prevSurah != null) {
                        prevSurah?.let { onNavigateToSurah(it.number) }
                    }
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Surah sebelumnya",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = prevSurah?.name ?: "-",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (prevSurah != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Kolom Surah Aktif (Tengah - Hijau Primary)
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Surah aktif",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = currentSurah?.name ?: "-",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Kolom Surah Berikutnya
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = nextSurah != null) {
                        nextSurah?.let { onNavigateToSurah(it.number) }
                    }
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Surah berikutnya",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nextSurah?.name ?: "-",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (nextSurah != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Tombol Navigasi Berikutnya (>)
            IconButton(
                onClick = {
                    if (nextSurah != null) onNavigateToSurah(nextSurah.number)
                },
                enabled = nextSurah != null,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Surah Berikutnya",
                    tint = if (nextSurah != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Halaman Baca Al-Qur'an Per Baris untuk tiap surah (QCF V4 Tajweed Resmi)
 * Digunakan di dalam HorizontalPager antar surah.
 */
@Composable
fun SurahPerBarisPage(
    surahNumber: Int,
    currentMushafStyle: MushafStyle,
    isDark: Boolean,
    quranFavList: List<com.example.doaharianmuslimin.data.QuranHistoryItem>,
    isPlayingAyatAudio: Boolean,
    todayReadVerseKeys: Set<String> = emptySet(),
    todayQuranVerseXp: Int = 0,
    onMarkAyatRead: (Int, String, Int) -> Unit = { _, _, _ -> },
    onMarkPageComplete: (Int, String) -> Unit = { _, _ -> },
    onPlayAyatAudio: (String) -> Unit,
    onSaveBookmark: (Int, String, Int) -> Unit,
    onOpenTafsir: (Int, String, QuranAyat) -> Unit,
    onCopyAyat: (QuranAyat, String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surahMeta = remember(surahNumber) {
        QuranRepository.allSurahMeta.find { it.number == surahNumber }
    }
    val surahName = surahMeta?.name ?: ""

    var qcfVerses by remember(surahNumber) { mutableStateOf<List<QcfVerse>>(emptyList()) }
    var isLoadingVerses by remember(surahNumber) { mutableStateOf(true) }
    val qcfFontsMap = remember(currentMushafStyle, surahNumber) { mutableStateMapOf<Int, FontFamily?>() }
    val isTajweed = currentMushafStyle == MushafStyle.TAJWEED

    // Font Halaman 1 (Basmalah Resmi Mushaf Madinah)
    var bismillahFont by remember(isTajweed) {
        mutableStateOf(QcfFontManager.getLoadedFont(1, isTajweed))
    }
    LaunchedEffect(isTajweed) {
        if (bismillahFont == null) {
            val f1 = QcfFontManager.getOrDownloadFont(context, 1, isTajweed = isTajweed)
            if (f1 != null) {
                bismillahFont = f1
                qcfFontsMap[1] = f1
            }
        }
    }

    LaunchedEffect(surahNumber, currentMushafStyle) {
        isLoadingVerses = true
        val verses = QuranRepository.getSurahQcfVerses(surahNumber, context)
        qcfVerses = verses
        isLoadingVerses = false

        val pages = verses.map { it.pageNumber }.distinct()
        pages.firstOrNull()?.let { firstPage ->
            if (qcfFontsMap[firstPage] == null) {
                val firstFont = QcfFontManager.getOrDownloadFont(context, firstPage, isTajweed = isTajweed)
                if (firstFont != null) {
                    qcfFontsMap[firstPage] = firstFont
                }
            }
        }

        if (pages.size > 1) {
            for (p in pages.drop(1)) {
                if (qcfFontsMap[p] == null) {
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        val font = QcfFontManager.getOrDownloadFont(context, p, isTajweed = isTajweed)
                        if (font != null) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                qcfFontsMap[p] = font
                            }
                        }
                    }
                }
            }
        }
    }

    if (isLoadingVerses && qcfVerses.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Memuat ayat Surat $surahName...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        val listState = rememberLazyListState()
        val hasBasmalahHeader = surahNumber != 1 && surahNumber != 9
        val headerItemCount = if (hasBasmalahHeader) 2 else 1
        val latestReadVerseKeys by rememberUpdatedState(todayReadVerseKeys)
        val verseDwellMs = remember(surahNumber) { mutableStateMapOf<String, Long>() }
        val pageDwellMs = remember(surahNumber) { mutableStateMapOf<Int, Long>() }
        val autoAwardedPages = remember(surahNumber) { mutableStateMapOf<Int, Boolean>() }
        val autoReadVersesSession = remember(surahNumber) { mutableStateMapOf<String, Boolean>() }

        // Pelacakan pembacaan otomatis: memerlukan waktu baca aktif (dwell >= 3.5 detik/ayat)
        // sehingga scroll cepat atau sekadar membuka halaman TIDAK menghasilkan XP.
        LaunchedEffect(surahNumber, qcfVerses, listState) {
            while (true) {
                delay(1000L)
                val visibleAyatIndices = listState.layoutInfo.visibleItemsInfo
                    .mapNotNull { info ->
                        val vIdx = info.index - headerItemCount
                        if (vIdx in qcfVerses.indices) qcfVerses[vIdx] else null
                    }

                var awardedInTick = false
                for (visibleAyat in visibleAyatIndices) {
                    val vKey = "$surahNumber:${visibleAyat.verseNumber}"
                    val pageNum = visibleAyat.pageNumber
                    pageDwellMs[pageNum] = (pageDwellMs[pageNum] ?: 0L) + 1000L

                    val newDwell = (verseDwellMs[vKey] ?: 0L) + 1000L
                    verseDwellMs[vKey] = newDwell

                    if (!awardedInTick &&
                        newDwell >= 3500L &&
                        !latestReadVerseKeys.contains(vKey) &&
                        autoReadVersesSession[vKey] != true
                    ) {
                        autoReadVersesSession[vKey] = true
                        onMarkAyatRead(surahNumber, surahName, visibleAyat.verseNumber)
                        awardedInTick = true
                    }

                    // Deteksi penyelesaian halaman: jika seluruh ayat di halaman (pada surah ini)
                    // sudah dibaca ATAU pengguna aktif membaca >= 20 detik di halaman tersebut
                    if (autoAwardedPages[pageNum] != true) {
                        val versesOfPage = qcfVerses.filter { it.pageNumber == pageNum }
                        val allPageVersesRead = versesOfPage.isNotEmpty() && versesOfPage.all {
                            val k = "$surahNumber:${it.verseNumber}"
                            latestReadVerseKeys.contains(k) || autoReadVersesSession[k] == true
                        }
                        val readOnPageCount = versesOfPage.count {
                            val k = "$surahNumber:${it.verseNumber}"
                            latestReadVerseKeys.contains(k) || autoReadVersesSession[k] == true
                        }
                        if (allPageVersesRead || ((pageDwellMs[pageNum] ?: 0L) >= 20_000L && readOnPageCount >= 2)) {
                            autoAwardedPages[pageNum] = true
                            onMarkPageComplete(pageNum, surahName)
                        }
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Basmalah Header (kecuali Al-Fatihah [1] dan At-Taubah [9])
            if (surahNumber != 1 && surahNumber != 9) {
                item(key = "bismillah_header_$surahNumber") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val isUsingBismillahQcf = bismillahFont != null
                            val styledBismillah = TajweedHelper.buildBismillahAnnotatedString(
                                isTajweed = isTajweed,
                                isDark = isDark,
                                useQcfGlyphs = isUsingBismillahQcf,
                                baseColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                            )
                            val activeBismillahFont = bismillahFont ?: MadinahFontFamily

                            Text(
                                text = styledBismillah,
                                fontFamily = activeBismillahFont,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 48.sp,
                                style = TextStyle(
                                    textDirection = TextDirection.Rtl,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.None
                                    )
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                                ),
                                color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                            )
                        }
                    }
                }
            }

            // SETIAP SATU AYAT = SATU BARIS MANDIRI (1 AYAT = 1 BARIS)
            items(qcfVerses, key = { "ayat_${it.surahNumber}_${it.verseNumber}" }) { ayat ->
                val baseTextColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                val pageFont = qcfFontsMap[ayat.pageNumber] ?: QcfFontManager.getLoadedFont(ayat.pageNumber, isTajweed)
                val isUsingQcfFont = pageFont != null

                LaunchedEffect(ayat.pageNumber, isTajweed) {
                    if (pageFont == null) {
                        val loaded = QcfFontManager.getOrDownloadFont(context, ayat.pageNumber, isTajweed)
                        if (loaded != null) {
                            qcfFontsMap[ayat.pageNumber] = loaded
                        }
                    }
                }

                // Bangun teks Arab ayat menggunakan font resmi QCF V4 Tajweed (code_v2) per kata
                val ayatAnnotatedString = buildAnnotatedString {
                    if (ayat.words.isNotEmpty()) {
                        for ((index, word) in ayat.words.withIndex()) {
                            if (index > 0) append(" ")
                            val start = length
                            val glyph = if (isUsingQcfFont && word.codeV2.isNotBlank()) {
                                word.codeV2
                            } else {
                                word.textUthmani
                            }
                            append(glyph)
                            val end = length

                            val wordColor = if (word.charTypeName == "end") {
                                if (isDark) Color(0xFFFFCC80) else Color(0xFFBF360C)
                            } else if (isTajweed) {
                                val rule = TajweedHelper.getDominantTajweedRule(word.textUthmaniTajweed)
                                rule?.let { TajweedHelper.getRuleColor(it, isDark) } ?: baseTextColor
                            } else {
                                baseTextColor
                            }

                            addStyle(
                                SpanStyle(color = wordColor),
                                start,
                                end
                            )
                        }
                    } else {
                        val styled = TajweedHelper.parseTajweed(
                            rawText = ayat.textTajweed.ifBlank { ayat.textUthmani },
                            isTajweed = isTajweed,
                            isDark = isDark,
                            baseColor = baseTextColor
                        )
                        append(styled)
                    }
                }

                val activeFont = pageFont ?: MadinahFontFamily
                val currentAyatObj = QuranAyat(
                    number = ayat.verseNumber,
                    arabic = ayat.textUthmani,
                    translation = ayat.translation,
                    latin = ayat.latin,
                    audioUrl = ayat.audioUrl,
                    surahNumber = surahNumber
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        // Header Ayat: Nomor Ayat & Info Halaman + Tombol Aksi Cepat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${ayat.verseNumber}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(11.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "Hal. ${ayat.pageNumber}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            // Tombol Aksi Cepat (Tafsir, Audio, Salin, Favorit)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilledTonalButton(
                                    onClick = {
                                        onOpenTafsir(surahNumber, surahName, currentAyatObj)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tafsir", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.width(2.dp))

                                if (ayat.audioUrl.isNotBlank()) {
                                    IconButton(
                                        onClick = { onPlayAyatAudio(ayat.audioUrl) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingAyatAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                                            contentDescription = "Audio",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        onCopyAyat(currentAyatObj, surahName, surahNumber)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Salin",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onSaveBookmark(ayat.pageNumber, surahName, surahNumber)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    val isAyatPageBookmarked = quranFavList.any { it.pageNumber == ayat.pageNumber }
                                    Icon(
                                        imageVector = if (isAyatPageBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Favorit",
                                        tint = AccentGold,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Teks Arab Ayat Mandiri (Khat Mushaf Madinah QCF V4 Tajweed)
                        Text(
                            text = ayatAnnotatedString,
                            fontFamily = activeFont,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 44.sp,
                            style = TextStyle(
                                textDirection = TextDirection.Rtl,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.None
                                )
                            ),
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (ayat.latin.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = ayat.latin,
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = if (isDark) Color(0xFF80CBC4) else Color(0xFF004D40)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Terjemahan Bahasa Indonesia Kemenag RI
                        Text(
                            text = ayat.translation,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                            ),
                            color = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val verseKey = "$surahNumber:${ayat.verseNumber}"
                        val isAyatReadToday = todayReadVerseKeys.contains(verseKey)
                        val isActivelyReading = !isAyatReadToday && (verseDwellMs[verseKey] ?: 0L) > 0L
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isAyatReadToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isAyatReadToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else Color.Transparent
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isAyatReadToday) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = if (isAyatReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            isAyatReadToday -> "Ayat Dibaca ✓"
                                            isActivelyReading -> "Membaca..."
                                            else -> "Belum dibaca"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = if (isAyatReadToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isAyatReadToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "Hal. ${ayat.pageNumber}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun extractTajweedRuleFromText(rawTajweedText: String): String? {
    if (rawTajweedText.isBlank() || !rawTajweedText.contains("<")) return null
    val match = Regex("""class=([^\s>]+)""").find(rawTajweedText)
    return match?.groupValues?.getOrNull(1)
}

/**
 * Paginates verses into fixed pages for true Mushaf Madinah / Kemenag reading.
 */
fun paginateAyats(ayats: List<QuranAyat>): List<List<QuranAyat>> {
    if (ayats.isEmpty()) return emptyList()
    if (ayats.size <= 7) return listOf(ayats)

    val pages = mutableListOf<List<QuranAyat>>()
    var currentChunk = mutableListOf<QuranAyat>()
    var currentLength = 0
    val maxCharsPerPage = 360

    for (ayat in ayats) {
        val ayatLen = ayat.arabic.length + 15
        if (currentChunk.isNotEmpty() && (currentLength + ayatLen > maxCharsPerPage || currentChunk.size >= 8)) {
            pages.add(currentChunk.toList())
            currentChunk = mutableListOf()
            currentLength = 0
        }
        currentChunk.add(ayat)
        currentLength += ayatLen
    }
    if (currentChunk.isNotEmpty()) {
        pages.add(currentChunk.toList())
    }
    return pages
}

// Convert numbers to Arabic numeral digits (١, ٢, ٣...)
fun toArabicDigits(number: Int): String {
    val arabicNumerals = arrayOf('\u0660', '\u0661', '\u0662', '\u0663', '\u0664', '\u0665', '\u0666', '\u0667', '\u0668', '\u0669')
    return number.toString().map { arabicNumerals[it - '0'] }.joinToString("")
}
