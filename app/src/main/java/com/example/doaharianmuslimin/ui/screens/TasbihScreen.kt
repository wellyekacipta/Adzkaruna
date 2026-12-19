package com.example.doaharianmuslimin.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import com.example.doaharianmuslimin.ui.theme.topAppBarColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.R
import com.example.doaharianmuslimin.data.DzikirPagiPetangRepository
import com.example.doaharianmuslimin.data.DzikirSequenceItem
import com.example.doaharianmuslimin.data.DzikirWaktu
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.TrackerRepository
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.ui.theme.AccentGold
import kotlinx.coroutines.launch

private val DzikirCardShape = RoundedCornerShape(14.dp)
private val DzikirBannerShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    onBack: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }
    val xpRepo = remember { XpRepository.getInstance(context) }
    val trackerRepo = remember { TrackerRepository(context) }
    val xpStateVersion by xpRepo.stateVersion.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val arabicFontFamily = remember { prefs.getArabicFontStyle().fontFamily }
    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Dzikir Pagi & Petang, 1 = Tasbih Digital

    fun vibrateShort() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(40)
        }
    }

    fun vibrateSuccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 70, 70, 70), -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(80)
        }
    }

    val isPagiDoneToday = remember(xpStateVersion) { xpRepo.isDzikirPagiDoneToday() }
    val isPetangDoneToday = remember(xpStateVersion) { xpRepo.isDzikirPetangDoneToday() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        topBar = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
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

                    // Tab Navigation Row
                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    "Dzikir Pagi & Petang",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                            },
                            text = {
                                Text(
                                    "Tasbih Digital",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            icon = { Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedTab == 0) {
                // ==================== TAB 0: DZIKIR PAGI & PETANG ====================
                val defaultWaktu = remember {
                    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                    if (hour < 14) DzikirWaktu.PAGI else DzikirWaktu.PETANG
                }
                var selectedWaktu by remember { mutableStateOf(defaultWaktu) }
                val dzikirCounters = remember { mutableStateMapOf<String, Int>() }

                val activeList = remember(selectedWaktu) {
                    if (selectedWaktu == DzikirWaktu.PAGI) {
                        DzikirPagiPetangRepository.pagiItems
                    } else {
                        DzikirPagiPetangRepository.petangItems
                    }
                }
                val isCurrentWaktuDoneToday = if (selectedWaktu == DzikirWaktu.PAGI) isPagiDoneToday else isPetangDoneToday
                val completedItemCount = activeList.count { (dzikirCounters[it.id] ?: 0) >= it.repeatCount }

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

                fun checkAndAwardSequenceIfComplete(waktu: DzikirWaktu) {
                    val items = if (waktu == DzikirWaktu.PAGI) {
                        DzikirPagiPetangRepository.pagiItems
                    } else {
                        DzikirPagiPetangRepository.petangItems
                    }
                    val allDone = items.all { (dzikirCounters[it.id] ?: 0) >= it.repeatCount }
                    if (allDone) {
                        val todayKey = trackerRepo.getTodayDateKey()
                        val res = if (waktu == DzikirWaktu.PAGI) {
                            trackerRepo.setDzikirChecked(todayKey, "pagi", true)
                            xpRepo.recordDzikirPagiCompleted()
                        } else {
                            trackerRepo.setDzikirChecked(todayKey, "petang", true)
                            xpRepo.recordDzikirPetangCompleted()
                        }
                        vibrateSuccess()
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(res.message)
                        }
                    }
                }

                LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Pemilih Dzikir Pagi vs Dzikir Petang + Progres XP
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DzikirWaktu.entries.forEach { waktu ->
                                        val isSel = selectedWaktu == waktu
                                        val doneToday = if (waktu == DzikirWaktu.PAGI) isPagiDoneToday else isPetangDoneToday
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { selectedWaktu = waktu }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (waktu == DzikirWaktu.PAGI) Icons.Default.WbSunny else Icons.Default.NightsStay,
                                                    contentDescription = null,
                                                    tint = if (isSel) Color.White else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (doneToday) "${waktu.title} ✓" else waktu.title,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    color = if (isCurrentWaktuDoneToday) Color(0xFF7E57C2).copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = DzikirBannerShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isCurrentWaktuDoneToday) Color(0xFF7E57C2).copy(alpha = 0.4f)
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isCurrentWaktuDoneToday) {
                                                    "${selectedWaktu.title} Selesai Hari Ini (+5 XP) ✓"
                                                } else {
                                                    "Progres Rangkaian ${selectedWaktu.title}: $completedItemCount / ${activeList.size}"
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrentWaktuDoneToday) Color(0xFF7E57C2) else MaterialTheme.colorScheme.primary
                                            )
                                            if (!isCurrentWaktuDoneToday) {
                                                Text(
                                                    text = "+5 XP",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF7E57C2)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (selectedWaktu == DzikirWaktu.PAGI) {
                                                "Dzikir pagi dibaca setelah Subuh hingga Dhuha. Selesaikan seluruh rangkaian untuk mendapatkan +5 XP."
                                            } else {
                                                "Dzikir petang dibaca setelah Ashar hingga malam. Selesaikan seluruh rangkaian untuk mendapatkan +5 XP."
                                            },
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        items(
                            items = activeList,
                            key = { it.id },
                            contentType = { "DzikirCard" }
                        ) { item ->
                            val currentCount = dzikirCounters[item.id] ?: 0
                            val targetCount = item.repeatCount.coerceAtLeast(1)
                            val isCompleted = currentCount >= targetCount

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = DzikirCardShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCompleted) AccentGold.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isCompleted) AccentGold.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = if (isCompleted) AccentGold else MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "Dibaca ${targetCount}x",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }

                                        Row {
                                            IconButton(
                                                onClick = { copyDzikirItem(item) },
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
                                                onClick = { shareDzikirItem(item) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Share,
                                                    contentDescription = "Bagikan",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = item.arabic,
                                        fontFamily = arabicFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 28.sp,
                                        textAlign = TextAlign.End,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (item.latin.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = item.latin,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = Color(0xFF00695C)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = item.translation,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (item.fadhilah.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            color = AccentGold.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "💡 ${item.fadhilah} (${item.source})",
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                vibrateShort()
                                                val next = (currentCount + 1).coerceAtMost(targetCount)
                                                dzikirCounters[item.id] = next
                                                if (next >= targetCount) {
                                                    vibrateSuccess()
                                                    checkAndAwardSequenceIfComplete(selectedWaktu)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isCompleted) AccentGold else MaterialTheme.colorScheme.primary
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.TouchApp,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isCompleted) "Selesai ($currentCount/$targetCount)" else "Hitung ($currentCount/$targetCount)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        if (currentCount > 0) {
                                            TextButton(
                                                onClick = { dzikirCounters[item.id] = 0 },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text("Ulangi", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            } else {
                // ==================== TAB 1: TASBIH DIGITAL (RESPONSIVE) ====================
                var count by remember { mutableIntStateOf(0) }
                var target by remember { mutableIntStateOf(33) }
                var totalRounds by remember { mutableIntStateOf(0) }
                var vibrationEnabled by remember { mutableStateOf(true) }

                val dzikirOptions = listOf(
                    "سُبْحَانَ اللَّهِ" to "Subhanallah",
                    "الْحَمْدُ لِلَّهِ" to "Alhamdulillah",
                    "اللَّهُ أَكْبَرُ" to "Allahu Akbar",
                    "لَا إِلَهَ إِلَّا اللَّهُ" to "Laa ilaaha illallaah",
                    "أَسْتَغْفِرُ اللَّهَ" to "Astaghfirullah"
                )
                var selectedDzikirIndex by remember { mutableIntStateOf(0) }

                fun vibrate() {
                    if (!vibrationEnabled) return
                    vibrateShort()
                }

                fun increment() {
                    vibrate()
                    count++
                    if (target > 0 && count >= target) {
                        totalRounds++
                        count = 0
                        if (vibrationEnabled) {
                            vibrateSuccess()
                        }
                    }
                }

                val progress = if (target > 0) (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f
                val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Dzikir Selection Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = dzikirOptions[selectedDzikirIndex].first,
                                fontSize = 28.sp,
                                fontFamily = arabicFontFamily,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dzikirOptions[selectedDzikirIndex].second,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                dzikirOptions.forEachIndexed { index, pair ->
                                    FilterChip(
                                        selected = selectedDzikirIndex == index,
                                        onClick = { selectedDzikirIndex = index },
                                        label = { Text(pair.second.split(" ")[0], fontSize = 10.5.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Target Selector & Vibration Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(33, 99, 100, 0).forEach { t ->
                                val isSelected = target == t
                                OutlinedButton(
                                    onClick = {
                                        target = t
                                        count = 0
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(if (t == 0) "Bebas" else "$t", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        IconButton(
                            onClick = { vibrationEnabled = !vibrationEnabled }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = "Getar",
                                tint = if (vibrationEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        }
                    }

                    // Circular Counter Button (Responsive size with sizeIn)
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 170.dp, minHeight = 170.dp, maxWidth = 210.dp, maxHeight = 210.dp)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary)
                                )
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                increment()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (target > 0) {
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 8.dp,
                                color = AccentGold,
                                trackColor = Color.White.copy(alpha = 0.25f)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$count",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            if (target > 0) {
                                Text(
                                    text = "Target: $target",
                                    fontSize = 12.5.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ketuk untuk Menghitung",
                                fontSize = 11.sp,
                                color = AccentGold
                            )
                        }
                    }

                    // Round summary and Reset button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Putaran Selesai: $totalRounds",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                count = 0
                                totalRounds = 0
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Hitungan", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
