package com.example.doaharianmuslimin.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.example.doaharianmuslimin.data.DzikirScrollSessionTracker
import com.example.doaharianmuslimin.data.DzikirViewportItem
import com.example.doaharianmuslimin.ui.theme.topAppBarColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.HaditsRepository
import com.example.doaharianmuslimin.data.model.Hadits
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.ui.theme.AccentGold
import com.example.doaharianmuslimin.ui.theme.UthmanicFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HaditsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val xpRepo = remember { XpRepository.getInstance(context) }
    val xpStateVersion by xpRepo.stateVersion.collectAsState()
    val completedHaditsIds = remember(xpStateVersion) { xpRepo.getTodayCompletedHaditsIds() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }

    val filteredHadits = remember(searchQuery, selectedCategory) {
        HaditsRepository.haditsList.filter { hadits ->
            val matchesCategory = selectedCategory == "Semua" || hadits.category == selectedCategory
            val matchesQuery = if (searchQuery.isBlank()) {
                true
            } else {
                val q = searchQuery.trim().lowercase()
                hadits.title.lowercase().contains(q) ||
                hadits.narrator.lowercase().contains(q) ||
                hadits.translation.lowercase().contains(q) ||
                hadits.arabic.contains(q) ||
                hadits.faedah.lowercase().contains(q)
            }
            matchesCategory && matchesQuery
        }
    }

    fun copyHaditsToClipboard(hadits: Hadits) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = buildString {
            appendLine("📖 ${hadits.title}")
            appendLine("📌 ${hadits.narrator} (${hadits.source})")
            appendLine()
            appendLine(hadits.arabic)
            if (hadits.latin.isNotBlank()) {
                appendLine()
                appendLine(hadits.latin)
            }
            appendLine()
            appendLine("Artinya:")
            appendLine(hadits.translation)
            appendLine()
            appendLine("💡 Hikmah & Faedah:")
            appendLine(hadits.faedah)
            appendLine()
            append("Dibagikan melalui Adzkaruna")
        }
        val clip = ClipData.newPlainText("Hadits", text)
        clipboard.setPrimaryClip(clip)
        coroutineScope.launch {
            snackbarHostState.showSnackbar("Teks Hadits berhasil disalin!")
        }
    }

    fun shareHadits(hadits: Hadits) {
        val text = buildString {
            appendLine("📖 *${hadits.title}*")
            appendLine("📌 *${hadits.narrator}* (${hadits.source})")
            appendLine()
            appendLine(hadits.arabic)
            if (hadits.latin.isNotBlank()) {
                appendLine()
                appendLine("_\"${hadits.latin}\"_")
            }
            appendLine()
            appendLine("Artinya:")
            appendLine(hadits.translation)
            appendLine()
            appendLine("💡 *Hikmah & Faedah:*")
            appendLine(hadits.faedah)
            appendLine()
            append("Dibagikan melalui Adzkaruna")
        }
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Bagikan Hadits"))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kumpulan Hadits",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Koleksi Hadits Shahih & Hikmah",
                            fontSize = 9.5.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.topAppBarColor
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Pinned Search Box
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
                    placeholder = { Text("Cari hadits, perawi, atau topik...", fontSize = 13.sp) },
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

            // Kategori Chips Horizontal
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HaditsRepository.categories) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            // Daily Hadits Reading Progress Banner
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hadits selesai hari ini",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${completedHaditsIds.size.coerceAtMost(XpRepository.HADITS_DAILY_CAP_COUNT)} / ${XpRepository.HADITS_DAILY_CAP_COUNT} hadits",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            val listState = rememberLazyListState()
            val orderedHaditsIds = remember(filteredHadits) { filteredHadits.map { it.id.toString() } }
            val completedIdStrings = remember(completedHaditsIds) { completedHaditsIds.map { it.toString() }.toSet() }
            val latestCompletedStrings by rememberUpdatedState(completedIdStrings)
            val haditsScrollTracker = remember(selectedCategory, searchQuery) {
                DzikirScrollSessionTracker(
                    initialCompletedIds = completedIdStrings,
                    minReadDwellMs = 2000L,
                    minCompletionCooldownMs = 1500L
                )
            }
            var activeReadingHaditsId by remember(selectedCategory, searchQuery) {
                mutableStateOf(orderedHaditsIds.firstOrNull { it !in completedIdStrings })
            }

            LaunchedEffect(completedIdStrings) {
                haditsScrollTracker.syncPersistedCompleted(completedIdStrings)
            }

            // Selesaikan kartu hadits terakhir jika pengguna menetap membaca di bagian paling bawah daftar
            LaunchedEffect(activeReadingHaditsId, listState.canScrollForward, filteredHadits) {
                val targetId = activeReadingHaditsId ?: return@LaunchedEffect
                if (!listState.canScrollForward && targetId !in latestCompletedStrings) {
                    delay(4000L)
                    val stillVisible = listState.layoutInfo.visibleItemsInfo.any { info ->
                        filteredHadits.getOrNull(info.index)?.id?.toString() == targetId
                    }
                    if (stillVisible && targetId !in latestCompletedStrings) {
                        val h = filteredHadits.find { it.id.toString() == targetId }
                        if (h != null) {
                            withContext(Dispatchers.IO) {
                                xpRepo.recordHaditsCompleted(h.id, h.title)
                            }
                        }
                    }
                }
            }

            LaunchedEffect(filteredHadits, listState) {
                snapshotFlow {
                    val info = listState.layoutInfo
                    Triple(
                        listState.firstVisibleItemIndex,
                        listState.firstVisibleItemScrollOffset,
                        info.visibleItemsInfo.mapNotNull { itemInfo ->
                            val hadits = filteredHadits.getOrNull(itemInfo.index) ?: return@mapNotNull null
                            DzikirViewportItem(
                                id = hadits.id.toString(),
                                index = itemInfo.index,
                                topPx = itemInfo.offset,
                                heightPx = itemInfo.size
                            )
                        } to Pair(info.viewportStartOffset, info.viewportEndOffset)
                    )
                }
                    .distinctUntilChanged()
                    .collect { (firstIdx, firstOffset, viewportPair) ->
                        val (visibleItems, bounds) = viewportPair
                        val eval = haditsScrollTracker.evaluate(
                            orderedIds = orderedHaditsIds,
                            completedIds = latestCompletedStrings,
                            visibleItems = visibleItems,
                            firstVisibleItemIndex = firstIdx,
                            firstVisibleItemScrollOffset = firstOffset,
                            viewportStartOffset = bounds.first,
                            viewportEndOffset = bounds.second,
                            nowMs = SystemClock.elapsedRealtime()
                        )
                        activeReadingHaditsId = eval.activeReadingItemId
                        val finishedId = eval.newlyCompletedItemId?.toIntOrNull()
                        val finishedHadits = filteredHadits.find { it.id == finishedId }
                        if (finishedHadits != null) {
                            withContext(Dispatchers.IO) {
                                xpRepo.recordHaditsCompleted(finishedHadits.id, finishedHadits.title)
                            }
                        }
                    }
            }

            // List Hadits (Scroll-to-Complete otomatis setelah dwell membaca)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredHadits, key = { it.id }) { hadits ->
                    val isCompletedToday = completedHaditsIds.contains(hadits.id)
                    val isCurrentlyReading = activeReadingHaditsId == hadits.id.toString() && !isCompletedToday
                    HaditsCardItem(
                        hadits = hadits,
                        isCompletedToday = isCompletedToday,
                        isCurrentlyReading = isCurrentlyReading,
                        onCopy = { copyHaditsToClipboard(hadits) },
                        onShare = { shareHadits(hadits) }
                    )
                }

                if (filteredHadits.isNotEmpty()) {
                    item(key = "hadits_scroll_footer") {
                        Box(
                            modifier = Modifier
                                .fillParentMaxHeight(0.65f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = "Gulir hingga akhir bacaan hadits untuk mencatat penyelesaian otomatis.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }

                if (filteredHadits.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada hadits yang sesuai pencarian",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HaditsCardItem(
    hadits: Hadits,
    isCompletedToday: Boolean,
    isCurrentlyReading: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Bar: ID badge + Perawi Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${hadits.id}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = hadits.category,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Judul Hadits
            Text(
                text = hadits.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Perawi & Sumber
            Text(
                text = "${hadits.narrator} • ${hadits.source}",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Teks Arab
            Text(
                text = hadits.arabic,
                fontSize = 20.sp,
                fontFamily = UthmanicFontFamily,
                textAlign = TextAlign.End,
                lineHeight = 34.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            if (hadits.latin.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = hadits.latin,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    lineHeight = 17.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Terjemahan Bahasa Indonesia
            Text(
                text = hadits.translation,
                fontSize = 13.sp,
                lineHeight = 18.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Kotak Faedah / Hikmah
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "💡 Faedah & Hikmah Hadits",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hadits.faedah,
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Indikator Status Otomatis (Selesai otomatis saat membaca & menggulir, Salin & Bagikan)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isCompletedToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        isCurrentlyReading -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isCompletedToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            isCurrentlyReading -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            else -> Color.Transparent
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCompletedToday) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = when {
                                isCompletedToday -> MaterialTheme.colorScheme.primary
                                isCurrentlyReading -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isCompletedToday -> "Selesai Hari Ini ✓"
                                isCurrentlyReading -> "Sedang dibaca..."
                                else -> "Belum dibaca"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = if (isCompletedToday || isCurrentlyReading) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isCompletedToday -> MaterialTheme.colorScheme.primary
                                isCurrentlyReading -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Salin Hadits",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Bagikan Hadits",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
