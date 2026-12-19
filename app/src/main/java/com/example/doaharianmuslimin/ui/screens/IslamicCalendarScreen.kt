package com.example.doaharianmuslimin.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.KhgtCalendarRepository
import com.example.doaharianmuslimin.data.TrackerRepository
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.data.model.KhgtCalendarDay
import com.example.doaharianmuslimin.data.model.KhgtMonthCalendar
import com.example.doaharianmuslimin.data.model.KhgtRamadanCountdown
import com.example.doaharianmuslimin.data.model.KhgtTodayData
import com.example.doaharianmuslimin.ui.theme.AccentGold
import com.example.doaharianmuslimin.ui.theme.topAppBarColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Halaman Kalender Islam Terintegrasi API Resmi KHGT Muhammadiyah — Digital Falak
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicCalendarScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val trackerRepo = remember { TrackerRepository(context) }
    val xpRepo = remember { XpRepository.getInstance(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val initialCal = remember { Calendar.getInstance() }
    var selectedMasehiMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH) + 1) } // 1..12
    var selectedMasehiYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }

    var todayData by remember { mutableStateOf<KhgtTodayData?>(null) }
    var monthCalendar by remember { mutableStateOf<KhgtMonthCalendar?>(null) }
    var ramadanCountdown by remember { mutableStateOf<KhgtRamadanCountdown?>(null) }
    var isLoadingCalendar by remember { mutableStateOf(true) }

    // Selected date for detail dialog
    var selectedDayDetail by remember { mutableStateOf<KhgtCalendarDay?>(null) }
    var showPuasaDialog by remember { mutableStateOf(false) }

    // Live countdown timer per detik
    var liveSeconds by remember { mutableLongStateOf(0L) }
    var liveMinutes by remember { mutableLongStateOf(0L) }
    var liveHours by remember { mutableLongStateOf(0L) }
    var liveDays by remember { mutableLongStateOf(0L) }

    // Refresh data saat bulan/tahun berganti
    fun loadData(forceRefresh: Boolean = false) {
        coroutineScope.launch {
            isLoadingCalendar = true
            try {
                val t = KhgtCalendarRepository.getTodayCalendar(context, forceRefresh)
                todayData = t

                val m = KhgtCalendarRepository.getMonthCalendar(context, selectedMasehiMonth, selectedMasehiYear)
                monthCalendar = m

                val r = KhgtCalendarRepository.getRamadanCountdown(context)
                ramadanCountdown = r
                liveDays = r.daysRemaining
                liveHours = r.hoursRemaining
                liveMinutes = r.minutesRemaining
                liveSeconds = r.secondsRemaining
            } catch (_: Exception) {}
            isLoadingCalendar = false
        }
    }

    LaunchedEffect(selectedMasehiMonth, selectedMasehiYear) {
        loadData(forceRefresh = false)
    }

    // Live Countdown Timer (Diperbarui setiap 1 detik secara lokal tanpa spam API)
    LaunchedEffect(ramadanCountdown) {
        while (true) {
            delay(1000)
            if (liveSeconds > 0) {
                liveSeconds--
            } else {
                if (liveMinutes > 0) {
                    liveMinutes--
                    liveSeconds = 59
                } else if (liveHours > 0) {
                    liveHours--
                    liveMinutes = 59
                    liveSeconds = 59
                } else if (liveDays > 0) {
                    liveDays--
                    liveHours = 23
                    liveMinutes = 59
                    liveSeconds = 59
                }
            }
        }
    }

    val todayKey = remember { trackerRepo.getTodayDateKey() }
    var prayerCheckinRefreshKey by remember { mutableIntStateOf(0) }
    val isFastingToday = remember(prayerCheckinRefreshKey) { trackerRepo.isPuasaChecked(todayKey) }
    val puasaTypeToday = remember(prayerCheckinRefreshKey) { trackerRepo.getPuasaType(todayKey) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kalender Islam KHGT",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "API KHGT Muhammadiyah",
                            fontSize = 10.sp,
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
                actions = {
                    IconButton(onClick = { loadData(forceRefresh = true) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang",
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ==================== 1. NAVIGASI BULAN & TAHUN ====================
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tombol Bulan Sebelumnya (<)
                    IconButton(
                        onClick = {
                            if (selectedMasehiMonth > 1) {
                                selectedMasehiMonth--
                            } else {
                                selectedMasehiMonth = 12
                                selectedMasehiYear--
                            }
                        }
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan Sebelumnya")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthCalendar?.monthTitleMasehi ?: "Memuat...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = monthCalendar?.hijriRangeTitle ?: "KHGT Muhammadiyah",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Tombol Bulan Berikutnya (>)
                    IconButton(
                        onClick = {
                            if (selectedMasehiMonth < 12) {
                                selectedMasehiMonth++
                            } else {
                                selectedMasehiMonth = 1
                                selectedMasehiYear++
                            }
                        }
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Bulan Berikutnya")
                    }
                }
            }

            // ==================== 2. GRID KALENDER BULANAN (MASEHI ANGKA BIASA & HIJRIAH ANGKA ARAB) ====================
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header Nama Hari: Ahd, Sen, Sel, Rab, Kam, Jum, Sab
                    val weekDays = listOf("Ahd", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEachIndexed { idx, d ->
                            val isWeekend = idx == 0 || idx == 5
                            Text(
                                text = d,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isWeekend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (isLoadingCalendar && monthCalendar == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        val mCal = monthCalendar
                        if (mCal != null) {
                            val daysList = mCal.days
                            val startOffset = mCal.startDayOffset
                            val totalSlots = startOffset + daysList.size
                            val rows = (totalSlots + 6) / 7

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                var dayIndex = 0
                                for (row in 0 until rows) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        for (col in 0 until 7) {
                                            val slotIndex = row * 7 + col
                                            if (slotIndex >= startOffset && dayIndex < daysList.size) {
                                                val dayItem = daysList[dayIndex]
                                                dayIndex++

                                                val cellBg = when {
                                                    dayItem.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                    dayItem.isAyyamulBidh -> Color(0xFFF3E5F5) // Ungu lembut
                                                    dayItem.isImportantIslamicDay -> Color(0xFFFFF3E0) // Jingga lembut
                                                    dayItem.isSeninKamis -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                                    else -> Color.Transparent
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(cellBg)
                                                        .clickable {
                                                            selectedDayDetail = dayItem
                                                        }
                                                        .then(
                                                            if (dayItem.isToday) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                                            else Modifier
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        // Tanggal Masehi (Angka Biasa / Latin)
                                                        Text(
                                                            text = "${dayItem.masehiDay}",
                                                            fontSize = 13.sp,
                                                            fontWeight = if (dayItem.isToday || dayItem.isAyyamulBidh || dayItem.isImportantIslamicDay) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (dayItem.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                        // Tanggal Hijriah KHGT (Angka Arab / Hijriah)
                                                        Text(
                                                            text = toArabicDigits(dayItem.hijriDay),
                                                            fontSize = 11.5.sp,
                                                            fontWeight = if (dayItem.isFirstDayOfHijriMonth) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (dayItem.isFirstDayOfHijriMonth) AccentGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                                        )
                                                    }

                                                    // Indikator Titik
                                                    if (dayItem.isAyyamulBidh) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .background(Color(0xFF8E24AA), CircleShape)
                                                                .align(Alignment.TopEnd)
                                                                .padding(1.dp)
                                                        )
                                                    } else if (dayItem.isImportantIslamicDay) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .background(Color(0xFFE65100), CircleShape)
                                                                .align(Alignment.TopEnd)
                                                                .padding(1.dp)
                                                        )
                                                    }
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Legenda Penanda
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendBadge(color = MaterialTheme.colorScheme.primary, text = "Hari Ini")
                        LegendBadge(color = Color(0xFF8E24AA), text = "Ayyamul Bidh")
                        LegendBadge(color = Color(0xFFE65100), text = "Hari Besar")
                        LegendBadge(color = AccentGold, text = "Awal Bulan")
                    }
                }
            }

            // ==================== 3. CARD COUNTDOWN HITUNG PUASA RAMADAN KHGT (DIBAWAH KALENDER) ====================
            ramadanCountdown?.let { rc ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (rc.isRamadanOngoing) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "COUNTDOWN RAMADAN KHGT",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (rc.isRamadanOngoing) "🌙 Ramadan ${rc.targetRamadanHijriYear} H Sedang Berlangsung!"
                                    else "🌙 Menuju Ramadan ${rc.targetRamadanHijriYear} H",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DarkMode,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!rc.isRamadanOngoing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CountdownBox(number = "$liveDays", label = "Hari")
                                CountdownBox(number = String.format("%02d", liveHours), label = "Jam")
                                CountdownBox(number = String.format("%02d", liveMinutes), label = "Menit")
                                CountdownBox(number = String.format("%02d", liveSeconds), label = "Detik")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Target: ${rc.targetRamadanFormatted} (${rc.targetRamadanDate})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Idul Fitri: ${rc.targetSyawalFormatted} (${rc.targetSyawalDate})",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Alhamdulillah, kita telah berada di bulan suci Ramadan! Perbanyak tilawah Al-Qur'an dan amal kebaikan.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ==================== 4. JADWAL PUASA SUNNAH BULAN INI ====================
            monthCalendar?.let { mCal ->
                val fastingDays = mCal.days.filter { it.fastingType != null }
                if (fastingDays.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "JADWAL PUASA SUNNAH BULAN INI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "${fastingDays.size} Hari",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            fastingDays.take(6).forEach { d ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedDayDetail = d }
                                        .padding(vertical = 5.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = d.fastingType ?: "Puasa Sunnah",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${d.hijriFormatted} KHGT",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    ) {
                                        Text(
                                            text = "${d.masehiDay} ${mCal.monthTitleMasehi.split(" ")[0]}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==================== 5. CATATAN PUASA HARI INI ====================
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "CATATAN PUASA HARI INI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isFastingToday) "Alhamdulillah, Sedang Berpuasa: $puasaTypeToday"
                        else "Belum ada catatan puasa hari ini. Jaga amal ibadah dan dzikir harian.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { showPuasaDialog = true },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isFastingToday) "Ubah Catatan Puasa" else "+ Catat Puasa Hari Ini", fontSize = 11.5.sp)
                    }
                }
            }

            // Keterangan Sumber Resmi
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sumber Data: API Resmi KHGT Muhammadiyah",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
                Text(
                    text = "Majelis Tarjih dan Tajdid PP Muhammadiyah",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }

    // ==================== DIALOG DETAIL TANGGAL ====================
    selectedDayDetail?.let { day ->
        AlertDialog(
            onDismissRequest = { selectedDayDetail = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Detail Tanggal KHGT",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow(label = "Tanggal Masehi", value = "${day.masehiDay} ${monthCalendar?.monthTitleMasehi ?: ""}")
                    DetailRow(label = "Tanggal Hijriah", value = "${toArabicDigits(day.hijriDay)} ${day.hijriMonthName} ${toArabicDigits(day.hijriYear)} H KHGT")
                    if (day.events.isNotEmpty()) {
                        DetailRow(label = "Peristiwa", value = day.events.joinToString(", "))
                    }
                    if (day.fastingType != null) {
                        DetailRow(label = "Puasa Sunnah", value = day.fastingType)
                    }
                    if (day.isToday) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Hari ini",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(6.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDayDetail = null }) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // ==================== DIALOG CATAT PUASA ====================
    if (showPuasaDialog) {
        val todayKhgt = remember(todayKey) { xpRepo.resolveKhgtDay(todayKey) }
        val isRamadanPeriod = todayKhgt?.isRamadan == true
        val isAyyamulBidhToday = todayKhgt?.isAyyamulBidh == true && !isRamadanPeriod
        val isSeninKamisToday = todayKhgt?.isSeninKamis == true && !isRamadanPeriod

        val puasaOptions = buildList {
            if (isRamadanPeriod) {
                add("Puasa Ramadhan")
            }
            add("Puasa Senin - Kamis")
            add("Puasa Ayyamul Bidh")
            add("Puasa Daud")
            add("Puasa Qadha / Nadzar")
            add("Puasa Sunnah Lainnya")
        }
        AlertDialog(
            onDismissRequest = { showPuasaDialog = false },
            title = { Text("Catat Puasa Hari Ini", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (todayKhgt != null) {
                        Text(
                            text = "Kalender KHGT: ${todayKhgt.hijriFormatted}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    puasaOptions.forEach { type ->
                        val xpEligible = when (type) {
                            "Puasa Ramadhan" -> isRamadanPeriod
                            "Puasa Ayyamul Bidh" -> isAyyamulBidhToday
                            "Puasa Senin - Kamis" -> isSeninKamisToday
                            else -> false
                        }
                        val enabledOption = when (type) {
                            "Puasa Ramadhan" -> isRamadanPeriod
                            "Puasa Ayyamul Bidh" -> isAyyamulBidhToday
                            "Puasa Senin - Kamis" -> isSeninKamisToday
                            else -> true
                        }
                        val statusBadge = when (type) {
                            "Puasa Ramadhan" -> if (isRamadanPeriod) "Aktif Ramadhan" else "Hanya Ramadhan"
                            "Puasa Ayyamul Bidh" -> if (isAyyamulBidhToday) "Jadwal Hari Ini" else "Tgl 13-15 H"
                            "Puasa Senin - Kamis" -> if (isSeninKamisToday) "Jadwal Hari Ini" else "Senin / Kamis"
                            else -> "Catatan"
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (xpEligible) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabledOption) 0.5f else 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = enabledOption) {
                                    trackerRepo.setPuasaChecked(todayKey, true, type)
                                    prayerCheckinRefreshKey++
                                    showPuasaDialog = false
                                    coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                        when (type) {
                                            "Puasa Ramadhan" -> xpRepo.recordPuasaRamadhan(todayKhgt)
                                            "Puasa Ayyamul Bidh", "Puasa Senin - Kamis" -> xpRepo.recordPuasaSunnah(type, todayKhgt)
                                            else -> null
                                        }
                                    }
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("$type berhasil dicatat hari ini.")
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = type,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (enabledOption) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                                Text(
                                    text = statusBadge,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (xpEligible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPuasaDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun CountdownBox(number: String, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = number,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendBadge(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}
