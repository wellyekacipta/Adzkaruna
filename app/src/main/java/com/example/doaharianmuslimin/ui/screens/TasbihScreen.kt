package com.example.doaharianmuslimin.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.doaharianmuslimin.R
import com.example.doaharianmuslimin.data.DzikirItemReadStatus
import com.example.doaharianmuslimin.data.DzikirPagiPetangRepository
import com.example.doaharianmuslimin.data.DzikirScrollSessionTracker
import com.example.doaharianmuslimin.data.DzikirSequenceItem
import com.example.doaharianmuslimin.data.DzikirViewportItem
import com.example.doaharianmuslimin.data.DzikirWaktu
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.TrackerRepository
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.ui.components.AdzkarunaArabicText
import com.example.doaharianmuslimin.ui.theme.AccentGold
import com.example.doaharianmuslimin.ui.theme.XpThemeTokens
import com.example.doaharianmuslimin.ui.theme.rememberXpThemeTokens
import com.example.doaharianmuslimin.ui.theme.topAppBarColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

private val DzikirCardShape = RoundedCornerShape(14.dp)
private val DzikirBannerShape = RoundedCornerShape(12.dp)
private val PagiCategoryDotColor = Color(0xFFF3C445)
private val PetangCategoryDotColor = Color(0xFF9B96E8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    onBack: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val hapticFeedback = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val prefs = remember { PreferencesManager(context) }
    val xpRepo = remember { XpRepository.getInstance(context) }
    val trackerRepo = remember { TrackerRepository(context) }
    val xpStateVersion by xpRepo.stateVersion.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val xpTokens = rememberXpThemeTokens()

    val vibrator = remember {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager =
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    var todayKey by remember { mutableStateOf(trackerRepo.getTodayDateKey()) }

    // Sinkronisasi pergantian tanggal lokal saat halaman kembali aktif / resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val latestKey = trackerRepo.getTodayDateKey()
                if (latestKey != todayKey) {
                    todayKey = latestKey
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 0 = Dzikir Pagi, 1 = Dzikir Petang (default mengikuti waktu saat dibuka)
    var selectedTab by remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        mutableIntStateOf(if (hour < 14) 0 else 1)
    }

    val pagiListState = rememberLazyListState()
    val petangListState = rememberLazyListState()

    val isPagiDoneToday = remember(xpStateVersion, todayKey) {
        xpRepo.isDzikirPagiDoneToday(todayKey) || trackerRepo.isDzikirChecked(todayKey, "pagi")
    }
    val isPetangDoneToday = remember(xpStateVersion, todayKey) {
        xpRepo.isDzikirPetangDoneToday(todayKey) || trackerRepo.isDzikirChecked(todayKey, "petang")
    }

    var pagiCompletedIds by remember(todayKey) {
        mutableStateOf(trackerRepo.getCompletedDzikirItemIds(todayKey, DzikirWaktu.PAGI))
    }
    var petangCompletedIds by remember(todayKey) {
        mutableStateOf(trackerRepo.getCompletedDzikirItemIds(todayKey, DzikirWaktu.PETANG))
    }

    val pagiScrollTracker = remember(todayKey) {
        DzikirScrollSessionTracker(initialCompletedIds = pagiCompletedIds)
    }
    val petangScrollTracker = remember(todayKey) {
        DzikirScrollSessionTracker(initialCompletedIds = petangCompletedIds)
    }

    fun triggerGentleItemHaptic() {
        performGentleScrollCompleteHaptic(
            vibrator = vibrator,
            view = view,
            hapticFeedback = hapticFeedback
        )
    }

    fun copyDzikirItem(item: DzikirSequenceItem) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = buildString {
            append("${item.title}\n\n")
            append("${item.arabic}\n\n")
            if (item.latin.isNotBlank()) append("${item.latin}\n\n")
            append("Artinya:\n\"${item.translation}\"\n\n")
            if (item.fadhilah.isNotBlank()) append("Fadhilah: ${item.fadhilah}\n")
            append("(Adzkaruna - ${item.waktu.title})")
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("Dzikir", text))
        coroutineScope.launch { snackbarHostState.showSnackbar("Bacaan dzikir disalin") }
    }

    fun shareDzikirItem(item: DzikirSequenceItem) {
        val text = buildString {
            append("🤲 ${item.title}\n\n")
            append("${item.arabic}\n\n")
            if (item.latin.isNotBlank()) append("${item.latin}\n\n")
            append("Artinya:\n\"${item.translation}\"\n\n")
            if (item.fadhilah.isNotBlank()) append("Fadhilah: ${item.fadhilah}\n")
            append("\n📲 Dibagikan dari Adzkaruna - ${item.waktu.title}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Dzikir"))
    }

    fun handleItemScrolledComplete(waktu: DzikirWaktu, itemId: String, tracker: DzikirScrollSessionTracker) {
        val latestTodayKey = trackerRepo.getTodayDateKey()
        if (latestTodayKey != todayKey) {
            todayKey = latestTodayKey
            return
        }

        val items = if (waktu == DzikirWaktu.PAGI) {
            DzikirPagiPetangRepository.pagiItems
        } else {
            DzikirPagiPetangRepository.petangItems
        }

        val existingIds = if (waktu == DzikirWaktu.PAGI) pagiCompletedIds else petangCompletedIds
        val wasSessionAllDone = items.isNotEmpty() && items.all { existingIds.contains(it.id) }

        val newlyCompleted = trackerRepo.markDzikirItemCompleted(latestTodayKey, waktu, itemId)
        if (!newlyCompleted) return

        val updatedIds = trackerRepo.getCompletedDzikirItemIds(latestTodayKey, waktu)
        if (waktu == DzikirWaktu.PAGI) {
            pagiCompletedIds = updatedIds
        } else {
            petangCompletedIds = updatedIds
        }

        if (tracker.markHapticConsumed(itemId)) {
            triggerGentleItemHaptic()
        }

        val nowSessionAllDone = items.isNotEmpty() && items.all { updatedIds.contains(it.id) }
        if (!wasSessionAllDone && nowSessionAllDone) {
            if (waktu == DzikirWaktu.PAGI) {
                trackerRepo.setDzikirChecked(latestTodayKey, "pagi", true)
                coroutineScope.launch(Dispatchers.IO) {
                    xpRepo.recordDzikirPagiCompleted()
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Alhamdulillah, Dzikir Pagi telah selesai hari ini.")
                }
            } else {
                trackerRepo.setDzikirChecked(latestTodayKey, "petang", true)
                coroutineScope.launch(Dispatchers.IO) {
                    xpRepo.recordDzikirPetangCompleted()
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Alhamdulillah, Dzikir Petang telah selesai hari ini.")
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo_kufi),
                                contentDescription = "Logo Adzkaruna",
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Adzkaruna",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(AccentGold, shape = RoundedCornerShape(3.dp))
                                            .padding(horizontal = 3.dp, vertical = 0.5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "PRO",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF3E2723),
                                            letterSpacing = 0.2.sp,
                                            style = TextStyle(
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                lineHeight = 9.sp
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = "Doa & Dzikir Harian Muslimin",
                                    fontSize = 9.5.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.topAppBarColor
                    )
                )

                // Navigasi Horizontal 2 Tab Terpisah: Dzikir Pagi & Dzikir Petang
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.WbSunny,
                                contentDescription = "Dzikir Pagi",
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "Dzikir Pagi",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = "Dzikir Petang",
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "Dzikir Petang",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (selectedTab == 0) {
                DzikirScrollSequenceTab(
                    waktu = DzikirWaktu.PAGI,
                    todayKey = todayKey,
                    items = DzikirPagiPetangRepository.pagiItems,
                    completedIds = pagiCompletedIds,
                    isSessionDoneToday = isPagiDoneToday,
                    listState = pagiListState,
                    scrollTracker = pagiScrollTracker,
                    xpTokens = xpTokens,
                    onItemCompleted = { itemId ->
                        handleItemScrolledComplete(DzikirWaktu.PAGI, itemId, pagiScrollTracker)
                    },
                    onCopyItem = ::copyDzikirItem,
                    onShareItem = ::shareDzikirItem
                )
            } else {
                DzikirScrollSequenceTab(
                    waktu = DzikirWaktu.PETANG,
                    todayKey = todayKey,
                    items = DzikirPagiPetangRepository.petangItems,
                    completedIds = petangCompletedIds,
                    isSessionDoneToday = isPetangDoneToday,
                    listState = petangListState,
                    scrollTracker = petangScrollTracker,
                    xpTokens = xpTokens,
                    onItemCompleted = { itemId ->
                        handleItemScrolledComplete(DzikirWaktu.PETANG, itemId, petangScrollTracker)
                    },
                    onCopyItem = ::copyDzikirItem,
                    onShareItem = ::shareDzikirItem
                )
            }
        }
    }
}

@Composable
private fun DzikirScrollSequenceTab(
    waktu: DzikirWaktu,
    todayKey: String,
    items: List<DzikirSequenceItem>,
    completedIds: Set<String>,
    isSessionDoneToday: Boolean,
    listState: LazyListState,
    scrollTracker: DzikirScrollSessionTracker,
    xpTokens: XpThemeTokens,
    onItemCompleted: (String) -> Unit,
    onCopyItem: (DzikirSequenceItem) -> Unit,
    onShareItem: (DzikirSequenceItem) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val orderedIds = remember(items) { items.map { it.id } }
    val latestCompletedIds by rememberUpdatedState(completedIds)
    val latestOnItemCompleted by rememberUpdatedState(onItemCompleted)

    var activeReadingItemId by remember(waktu, todayKey) {
        mutableStateOf(orderedIds.firstOrNull { !completedIds.contains(it) })
    }

    LaunchedEffect(completedIds) {
        scrollTracker.syncPersistedCompleted(completedIds)
    }

    // Intersection / Scroll-position tracking tanpa membebani frame scroll
    LaunchedEffect(waktu, todayKey, listState) {
        snapshotFlow {
            val info = listState.layoutInfo
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                info.visibleItemsInfo.mapNotNull { itemInfo ->
                    val item = items.getOrNull(itemInfo.index) ?: return@mapNotNull null
                    DzikirViewportItem(
                        id = item.id,
                        index = itemInfo.index,
                        topPx = itemInfo.offset,
                        heightPx = itemInfo.size
                    )
                } to Pair(info.viewportStartOffset, info.viewportEndOffset)
            )
        }
            .distinctUntilChanged()
            .collect { (firstIdx, firstOffset, viewportPair) ->
                val (visibleViewportItems, bounds) = viewportPair
                val eval = scrollTracker.evaluate(
                    orderedIds = orderedIds,
                    completedIds = latestCompletedIds,
                    visibleItems = visibleViewportItems,
                    firstVisibleItemIndex = firstIdx,
                    firstVisibleItemScrollOffset = firstOffset,
                    viewportStartOffset = bounds.first,
                    viewportEndOffset = bounds.second,
                    nowMs = SystemClock.elapsedRealtime()
                )
                activeReadingItemId = eval.activeReadingItemId
                val completedId = eval.newlyCompletedItemId
                if (completedId != null) {
                    latestOnItemCompleted(completedId)
                }
            }
    }

    val totalCount = items.size
    val completedCount = items.count { completedIds.contains(it.id) }
    val allItemsDone = totalCount > 0 && completedCount == totalCount
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        label = "dzikir_scroll_progress_${waktu.name}"
    )
    val progressPercent = (progressFraction * 100f).roundToInt()

    val firstUnreadIndex = remember(items, completedIds) {
        items.indexOfFirst { !completedIds.contains(it.id) }
    }
    val hasSkippedUnreadAbove by remember(firstUnreadIndex, listState.firstVisibleItemIndex) {
        derivedStateOf {
            firstUnreadIndex in 0 until listState.firstVisibleItemIndex
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Indikator Progres Dzikir di bagian atas daftar dzikir
        DzikirProgressHeaderCard(
            waktu = waktu,
            completedCount = completedCount,
            totalCount = totalCount,
            progressPercent = progressPercent,
            progressValue = animatedProgress,
            isCompleted = allItemsDone || isSessionDoneToday,
            hasSkippedUnreadAbove = hasSkippedUnreadAbove,
            xpTokens = xpTokens,
            onJumpToUnread = if (firstUnreadIndex >= 0) {
                {
                    coroutineScope.launch {
                        listState.animateScrollToItem(firstUnreadIndex)
                    }
                }
            } else {
                null
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )

        // Daftar bacaan dzikir dengan batas atas tepat di viewportStartOffset = 0
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(
                items = items,
                key = { _, item -> item.id },
                contentType = { _, _ -> "DzikirScrollCard" }
            ) { _, item ->
                val status = when {
                    completedIds.contains(item.id) -> DzikirItemReadStatus.SELESAI
                    item.id == activeReadingItemId -> DzikirItemReadStatus.SEDANG_DIBACA
                    else -> DzikirItemReadStatus.BELUM_DIBACA
                }

                DzikirSequenceCard(
                    item = item,
                    status = status,
                    xpTokens = xpTokens,
                    onCopy = { onCopyItem(item) },
                    onShare = { onShareItem(item) }
                )
            }

            // Penutup sesi agar item terakhir dapat digulir melewati batas atas area pembacaan dengan nyaman
            item(key = "dzikir_footer_${waktu.name}", contentType = "DzikirFooter") {
                Box(
                    modifier = Modifier
                        .fillParentMaxHeight(1.0f)
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 24.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    DzikirSessionFooterCard(
                        waktu = waktu,
                        allItemsDone = allItemsDone,
                        totalCount = totalCount,
                        unreadCount = (totalCount - completedCount).coerceAtLeast(0),
                        xpTokens = xpTokens,
                        onScrollToUnread = if (firstUnreadIndex >= 0) {
                            {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(firstUnreadIndex)
                                }
                            }
                        } else {
                            null
                        },
                        onScrollToTop = {
                            coroutineScope.launch {
                                listState.animateScrollToItem(0)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DzikirProgressHeaderCard(
    waktu: DzikirWaktu,
    completedCount: Int,
    totalCount: Int,
    progressPercent: Int,
    progressValue: Float,
    isCompleted: Boolean,
    hasSkippedUnreadAbove: Boolean,
    xpTokens: XpThemeTokens,
    onJumpToUnread: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val categoryDotColor = if (waktu == DzikirWaktu.PAGI) PagiCategoryDotColor else PetangCategoryDotColor

    Surface(
        modifier = modifier,
        color = if (isCompleted) {
            scheme.primaryContainer.copy(alpha = if (xpTokens.isDark) 0.4f else 0.55f)
        } else {
            scheme.surface
        },
        shape = DzikirBannerShape,
        border = BorderStroke(
            1.dp,
            if (isCompleted) scheme.primary.copy(alpha = 0.5f) else scheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(categoryDotColor)
                    )
                    Text(
                        text = waktu.title.uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        color = scheme.onSurface
                    )
                }

                if (isCompleted) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = scheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(0.8.dp, scheme.primary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Selesai ✓",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$completedCount dari $totalCount bacaan selesai.",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface
                )
                Text(
                    text = "$progressPercent%",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = scheme.primary,
                trackColor = scheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (hasSkippedUnreadAbove && onJumpToUnread != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ada bacaan di atas yang terlewat saat gulir cepat.",
                        fontSize = 10.5.sp,
                        color = xpTokens.warningAccent,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onJumpToUnread,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Baca", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    text = if (isCompleted) {
                        "Alhamdulillah, ${waktu.title} telah selesai hari ini."
                    } else {
                        "Baca sambil menggulir ke bawah. Setiap bacaan yang dilewati otomatis selesai."
                    },
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = if (isCompleted) scheme.primary else scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DzikirSequenceCard(
    item: DzikirSequenceItem,
    status: DzikirItemReadStatus,
    xpTokens: XpThemeTokens,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isCompleted = status == DzikirItemReadStatus.SELESAI
    val isActive = status == DzikirItemReadStatus.SEDANG_DIBACA
    val targetCount = item.repeatCount.coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DzikirCardShape,
        colors = CardDefaults.cardColors(
            containerColor = when (status) {
                DzikirItemReadStatus.SELESAI ->
                    scheme.primaryContainer.copy(alpha = if (xpTokens.isDark) 0.28f else 0.34f)
                DzikirItemReadStatus.SEDANG_DIBACA -> scheme.surface
                DzikirItemReadStatus.BELUM_DIBACA -> scheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isCompleted || isActive) 1.2.dp else 1.dp,
            color = when (status) {
                DzikirItemReadStatus.SELESAI -> scheme.primary.copy(alpha = 0.6f)
                DzikirItemReadStatus.SEDANG_DIBACA -> scheme.primary.copy(alpha = 0.38f)
                DzikirItemReadStatus.BELUM_DIBACA -> scheme.outline.copy(alpha = 0.32f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = scheme.primary,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Dibaca ${targetCount}x",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    // Indikator status pasif tanpa tombol centang manual
                    DzikirStatusChip(status = status)
                }

                Row {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Salin",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Bagikan",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = scheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            AdzkarunaArabicText(
                text = item.arabic,
                fontSize = 21.sp,
                lineHeight = 32.sp,
                textAlign = TextAlign.Right,
                fontWeight = FontWeight.Normal,
                color = scheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            if (item.latin.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.latin,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = scheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.translation,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = scheme.onSurfaceVariant
            )

            if (item.fadhilah.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = xpTokens.badgeContainer.copy(alpha = if (xpTokens.isDark) 0.55f else 0.75f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${item.fadhilah} (${item.source})",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = scheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DzikirStatusChip(status: DzikirItemReadStatus) {
    val scheme = MaterialTheme.colorScheme
    when (status) {
        DzikirItemReadStatus.SELESAI -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selesai",
                    tint = scheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Selesai",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary
                )
            }
        }
        DzikirItemReadStatus.SEDANG_DIBACA -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(scheme.primary)
                )
                Text(
                    text = "Sedang dibaca",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )
            }
        }
        DzikirItemReadStatus.BELUM_DIBACA -> {
            Text(
                text = "Belum dibaca",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DzikirSessionFooterCard(
    waktu: DzikirWaktu,
    allItemsDone: Boolean,
    totalCount: Int,
    unreadCount: Int,
    xpTokens: XpThemeTokens,
    onScrollToUnread: (() -> Unit)?,
    onScrollToTop: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (allItemsDone) {
            scheme.primaryContainer.copy(alpha = if (xpTokens.isDark) 0.4f else 0.55f)
        } else {
            scheme.surface
        },
        border = BorderStroke(
            1.dp,
            if (allItemsDone) scheme.primary.copy(alpha = 0.5f) else scheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (allItemsDone) Icons.Default.CheckCircle else if (waktu == DzikirWaktu.PAGI) Icons.Default.WbSunny else Icons.Default.DarkMode,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = if (allItemsDone) {
                    "Alhamdulillah, ${waktu.title} Selesai"
                } else {
                    "Akhir Rangkaian ${waktu.title}"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (allItemsDone) {
                    "Seluruh $totalCount bacaan telah selesai hari ini dan tercatat di Kalender Capaian Dzikir."
                } else {
                    "Masih ada $unreadCount bacaan yang belum selesai. Gulir melewati bacaan tersebut untuk menyelesaikannya."
                },
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (allItemsDone) {
                TextButton(onClick = onScrollToTop) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kembali ke Atas", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            } else if (onScrollToUnread != null) {
                TextButton(onClick = onScrollToUnread) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lanjutkan yang Belum Dibaca", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun performGentleScrollCompleteHaptic(
    vibrator: Vibrator?,
    view: View,
    hapticFeedback: HapticFeedback
) {
    val vibratedViaService = runCatching {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitude = if (vibrator.hasAmplitudeControl()) 95 else VibrationEffect.DEFAULT_AMPLITUDE
                vibrator.vibrate(VibrationEffect.createOneShot(25L, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(25L)
            }
            true
        } else {
            false
        }
    }.getOrDefault(false)

    if (!vibratedViaService) {
        val performedViewHaptic = runCatching {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }.getOrDefault(false)

        if (!performedViewHaptic) {
            runCatching {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
}
