package com.example.doaharianmuslimin.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.model.BadgeCategory
import com.example.doaharianmuslimin.data.model.BadgeProgressState
import com.example.doaharianmuslimin.data.model.XpAccountStats
import com.example.doaharianmuslimin.data.model.XpActivityCategory
import com.example.doaharianmuslimin.data.model.XpHistoryPeriodFilter
import com.example.doaharianmuslimin.data.model.XpTransaction
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.service.StreakReminderHelper
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Desain Premium Dark Mode Adzkaruna XP & Achievement
private val XpBgDark = Color(0xFF0E0B1A)
private val XpCardDark = Color(0xFF18142B)
private val XpCardElevated = Color(0xFF211C3A)
private val XpBorderDark = Color(0xFF332B57)
private val PurpleAccent = Color(0xFF9F6EFF)
private val PurpleDeep = Color(0xFF6B3DF2)
private val PurpleSoft = Color(0xFFD0B7FF)
private val GoldBadge = Color(0xFFF5B942)
private val GoldBadgeBg = Color(0xFF332710)
private val MutedText = Color(0xFFA7A0C2)
private val BrightText = Color(0xFFF7F5FF)
private val GreenActive = Color(0xFF4ADE80)
private val CyanProtect = Color(0xFF38BDF8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XpAchievementScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val xpRepo = remember { XpRepository.getInstance(context) }
    val stateVersion by xpRepo.stateVersion.collectAsState()

    val accountStats = remember(stateVersion) { xpRepo.getAccountStats() }
    val badges = remember(stateVersion) { xpRepo.getBadgeStates() }

    var selectedBadgeCategory by remember { mutableStateOf<BadgeCategory?>(null) }
    var selectedHistoryCategory by remember { mutableStateOf<XpActivityCategory?>(null) }
    var selectedHistoryPeriod by remember { mutableStateOf(XpHistoryPeriodFilter.SEMUA) }

    val xpHistory = remember(stateVersion, selectedHistoryCategory, selectedHistoryPeriod) {
        xpRepo.getXpHistory(
            categoryFilter = selectedHistoryCategory,
            periodFilter = selectedHistoryPeriod
        )
    }

    val filteredBadges = remember(badges, selectedBadgeCategory) {
        if (selectedBadgeCategory == null) badges
        else badges.filter { it.definition.category == selectedBadgeCategory }
    }

    val unlockedBadgeCount = remember(badges) { badges.count { it.isUnlocked } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = XpBgDark,
        topBar = {
            // 1. Header Level & Pencapaian
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Level & Pencapaian",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (accountStats.account.isLoggedIn) {
                                "${accountStats.account.displayName} • Tersinkronisasi"
                            } else {
                                "${accountStats.account.displayName} • Penyimpanan Lokal"
                            },
                            fontSize = 10.5.sp,
                            color = MutedText,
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
                            tint = BrightText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = XpBgDark
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(XpBgDark),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 2. Level Card & 3. Total XP dan progress level
            item(key = "level_card") {
                LevelProgressCard(stats = accountStats)
            }

            // 4. Statistik XP
            item(key = "xp_stats") {
                XpStatisticsSection(stats = accountStats)
            }

            // 5. Daily Streak Card (dengan Kalender Aktivitas)
            item(key = "daily_streak") {
                DailyStreakCard(stats = accountStats)
            }

            // 6. Streak Protection
            item(key = "streak_protection") {
                StreakProtectionCard(stats = accountStats)
            }

            // 7. Streak Reminder
            item(key = "streak_reminder") {
                StreakReminderCard(
                    stats = accountStats,
                    onToggleReminder = { enabled ->
                        xpRepo.setStreakReminderEnabled(enabled)
                        StreakReminderHelper.scheduleReminder(context)
                    }
                )
            }

            // 8. Koleksi Badge Header & Filter
            item(key = "badge_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = GoldBadge,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Koleksi Badge",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrightText
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldBadgeBg,
                            border = BorderStroke(1.dp, GoldBadge.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "$unlockedBadgeCount / ${badges.size} Terbuka",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldBadge,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            XpFilterPill(
                                label = "Semua",
                                selected = selectedBadgeCategory == null,
                                accentColor = GoldBadge,
                                onClick = { selectedBadgeCategory = null }
                            )
                        }
                        items(BadgeCategory.entries) { cat ->
                            XpFilterPill(
                                label = cat.displayName,
                                selected = selectedBadgeCategory == cat,
                                accentColor = GoldBadge,
                                onClick = {
                                    selectedBadgeCategory = if (selectedBadgeCategory == cat) null else cat
                                }
                            )
                        }
                    }
                }
            }

            // Daftar Badge (Terkunci & Terbuka)
            items(
                items = filteredBadges,
                key = { "badge_${it.definition.id}" }
            ) { badgeState ->
                BadgeItemCard(badgeState = badgeState)
            }

            // 9. Riwayat XP Header & Filter
            item(key = "history_header") {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = PurpleAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Riwayat XP",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrightText
                            )
                        }
                        Text(
                            text = "${xpHistory.size} transaksi",
                            fontSize = 11.5.sp,
                            color = MutedText
                        )
                    }

                    // Filter Periode
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(XpHistoryPeriodFilter.entries) { period ->
                            XpFilterPill(
                                label = period.label,
                                selected = selectedHistoryPeriod == period,
                                accentColor = PurpleAccent,
                                onClick = { selectedHistoryPeriod = period }
                            )
                        }
                    }

                    // Filter Kategori Aktivitas
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            XpFilterPill(
                                label = "Semua Aktivitas",
                                selected = selectedHistoryCategory == null,
                                accentColor = PurpleAccent,
                                onClick = { selectedHistoryCategory = null }
                            )
                        }
                        items(XpActivityCategory.entries) { cat ->
                            XpFilterPill(
                                label = cat.displayName,
                                selected = selectedHistoryCategory == cat,
                                accentColor = PurpleAccent,
                                onClick = {
                                    selectedHistoryCategory = if (selectedHistoryCategory == cat) null else cat
                                }
                            )
                        }
                    }
                }
            }

            if (xpHistory.isEmpty()) {
                item(key = "history_empty") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = XpCardDark),
                        border = BorderStroke(1.dp, XpBorderDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = PurpleSoft.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Belum ada riwayat XP pada filter ini",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrightText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Selesaikan doa, tilawah Al-Qur'an, dzikir, hadits, sirah, murotal, atau laporan ibadah untuk memperoleh XP.",
                                fontSize = 11.5.sp,
                                color = MutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = xpHistory,
                    key = { "tx_${it.id}" }
                ) { tx ->
                    XpHistoryItemCard(tx = tx)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun LevelProgressCard(stats: XpAccountStats) {
    val lp = stats.levelProgress
    val animatedProgress by animateFloatAsState(
        targetValue = lp.progressFraction,
        animationSpec = tween(durationMillis = 550),
        label = "xpLevelProgress"
    )
    val nf = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")) }

    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = XpCardDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF281A4E), Color(0xFF17122B))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (lp.isMaxLevel) "LEVEL MAX" else "LEVEL ${lp.level}",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = BrightText,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total ${nf.format(lp.totalXp)} XP terkumpul",
                            fontSize = 12.5.sp,
                            color = PurpleSoft,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PurpleDeep.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = GoldBadge,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (lp.isMaxLevel) "1.000" else "${lp.level}/1.000",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrightText
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = PurpleAccent,
                        trackColor = Color(0xFF2D244D),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (lp.isMaxLevel) {
                            Text(
                                text = "Level maksimal tercapai • XP tetap bertambah",
                                fontSize = 11.5.sp,
                                color = GoldBadge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "100%",
                                fontSize = 11.5.sp,
                                color = GoldBadge,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "${nf.format(lp.xpInCurrentLevel)} / ${nf.format(lp.xpRequiredForNextLevel)} XP",
                                fontSize = 11.5.sp,
                                color = MutedText,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Kurang ${nf.format(lp.remainingXp)} XP ke Level ${lp.level + 1}",
                                fontSize = 11.5.sp,
                                color = PurpleSoft,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun XpStatisticsSection(stats: XpAccountStats) {
    val nf = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Statistik XP",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = BrightText
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            XpStatMiniCard(
                label = "Hari Ini",
                value = "+${nf.format(stats.todayXp)} XP",
                accent = PurpleAccent,
                modifier = Modifier.weight(1f)
            )
            XpStatMiniCard(
                label = "7 Hari",
                value = "+${nf.format(stats.weekXp)} XP",
                accent = PurpleSoft,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            XpStatMiniCard(
                label = "Bulan Ini",
                value = "+${nf.format(stats.monthXp)} XP",
                accent = GoldBadge,
                modifier = Modifier.weight(1f)
            )
            XpStatMiniCard(
                label = "Aktivitas Selesai",
                value = "${nf.format(stats.totalActivitiesCount)}",
                accent = GreenActive,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun XpStatMiniCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = XpCardDark),
        border = BorderStroke(1.dp, XpBorderDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun DailyStreakCard(stats: XpAccountStats) {
    val cal = remember { Calendar.getInstance() }
    val monthTitle = remember {
        SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("id-ID")).format(cal.time)
    }
    val yearMonthPrefix = remember {
        SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
    }
    val todayDayOfMonth = remember { cal.get(Calendar.DAY_OF_MONTH) }
    val maxDaysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstDayOffset = remember {
        val c = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) }
        val dow = c.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
        if (dow == Calendar.SUNDAY) 6 else dow - 2 // Mon=0..Sun=6
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = XpCardDark),
        border = BorderStroke(1.dp, XpBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = PurpleDeep.copy(alpha = 0.25f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = PurpleAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Daily Streak",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrightText
                        )
                        Text(
                            text = if (stats.isTodayStreakActive) {
                                "Status hari ini: Aktif ✓"
                            } else {
                                "Status hari ini: Belum selesai aktivitas"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (stats.isTodayStreakActive) GreenActive else GoldBadge
                        )
                    }
                }
            }

            // 3 Metrik Utama Streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StreakMetricBox(
                    value = "${stats.currentStreak}",
                    label = "Streak Saat Ini",
                    color = PurpleAccent,
                    modifier = Modifier.weight(1f)
                )
                StreakMetricBox(
                    value = "${stats.longestStreak}",
                    label = "Rekor Terpanjang",
                    color = GoldBadge,
                    modifier = Modifier.weight(1f)
                )
                StreakMetricBox(
                    value = "${stats.totalActiveDays}",
                    label = "Total Hari Aktif",
                    color = GreenActive,
                    modifier = Modifier.weight(1f)
                )
            }

            // Kalender Aktivitas Bulan Berjalan
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kalender Aktivitas ($monthTitle)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrightText
                    )
                    Text(
                        text = "Lokal",
                        fontSize = 10.5.sp,
                        color = MutedText
                    )
                }

                val dayHeaders = listOf("S", "S", "R", "K", "J", "S", "M")
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayHeaders.forEach { d ->
                        Text(
                            text = d,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val totalCells = firstDayOffset + maxDaysInMonth
                val rows = (totalCells + 6) / 7
                var dayNum = 1
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            for (c in 0 until 7) {
                                val cellIdx = r * 7 + c
                                if (cellIdx >= firstDayOffset && dayNum <= maxDaysInMonth) {
                                    val d = dayNum
                                    val dateKey = "$yearMonthPrefix-${String.format(Locale.US, "%02d", d)}"
                                    val isActive = dateKey in stats.activeDatesInCurrentMonth
                                    val isProtected = dateKey in stats.protectedDatesInCurrentMonth
                                    val isToday = d == todayDayOfMonth

                                    val cellBg = when {
                                        isActive -> PurpleDeep
                                        isProtected -> CyanProtect.copy(alpha = 0.25f)
                                        else -> XpCardElevated
                                    }
                                    val borderColor = when {
                                        isToday -> GoldBadge
                                        isProtected -> CyanProtect
                                        else -> Color.Transparent
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(cellBg)
                                            .then(
                                                if (borderColor != Color.Transparent) {
                                                    Modifier.border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$d",
                                            fontSize = 11.sp,
                                            fontWeight = if (isActive || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isActive) Color.White else if (isProtected) CyanProtect else MutedText
                                        )
                                    }
                                    dayNum++
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Legend Kalender
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarLegendDot(PurpleDeep, "Aktif")
                    CalendarLegendDot(CyanProtect, "Dilindungi")
                    CalendarLegendDot(GoldBadge, "Hari Ini")
                }
            }
        }
    }
}

@Composable
private fun StreakMetricBox(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = XpCardElevated,
        border = BorderStroke(1.dp, XpBorderDark)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = MutedText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 10.5.sp, color = MutedText)
    }
}

@Composable
private fun StreakProtectionCard(stats: XpAccountStats) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = XpCardDark),
        border = BorderStroke(1.dp, CyanProtect.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CyanProtect.copy(alpha = 0.15f),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = CyanProtect,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Streak Protection",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrightText
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyanProtect.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "${stats.streakProtectionCount} / ${stats.maxStreakProtection} Stok",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanProtect,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Diperoleh 1 stok setiap 7 hari streak berturut-turut (maks. 2). Otomatis melindungi streak jika 1 hari terlewat.",
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun StreakReminderCard(
    stats: XpAccountStats,
    onToggleReminder: (Boolean) -> Unit
) {
    val timeText = String.format(Locale.US, "%02d:%02d", stats.streakReminderHour, stats.streakReminderMinute)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = XpCardDark),
        border = BorderStroke(1.dp, XpBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PurpleAccent.copy(alpha = 0.16f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = PurpleAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Streak Reminder ($timeText)",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrightText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pengingat pukul $timeText jika aktivitas hari ini belum selesai.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MutedText
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = stats.streakReminderEnabled,
                onCheckedChange = onToggleReminder,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BrightText,
                    checkedTrackColor = PurpleAccent,
                    uncheckedThumbColor = MutedText,
                    uncheckedTrackColor = XpCardElevated
                )
            )
        }
    }
}

@Composable
private fun BadgeItemCard(badgeState: BadgeProgressState) {
    val def = badgeState.definition
    val isUnlocked = badgeState.isUnlocked
    val borderColor = if (isUnlocked) GoldBadge.copy(alpha = 0.65f) else XpBorderDark
    val containerColor = if (isUnlocked) Color(0xFF211B12) else XpCardDark

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isUnlocked) GoldBadgeBg else XpCardElevated,
                border = BorderStroke(1.dp, if (isUnlocked) GoldBadge else XpBorderDark),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isUnlocked) GoldBadge else MutedText.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = def.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) GoldBadge else BrightText,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isUnlocked) GoldBadge.copy(alpha = 0.2f) else XpCardElevated
                    ) {
                        Text(
                            text = def.category.displayName,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUnlocked) GoldBadge else MutedText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = def.description,
                    fontSize = 11.5.sp,
                    color = MutedText,
                    lineHeight = 15.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { badgeState.progressFraction },
                    color = if (isUnlocked) GoldBadge else PurpleAccent,
                    trackColor = Color(0xFF2B2542),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${badgeState.currentProgress} / ${def.targetProgress}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isUnlocked) GoldBadge else PurpleSoft
                    )
                    Text(
                        text = if (isUnlocked && badgeState.unlockedAt != null) {
                            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
                            "Diperoleh ${sdf.format(Date(badgeState.unlockedAt))}"
                        } else {
                            "Terkunci"
                        },
                        fontSize = 10.5.sp,
                        color = if (isUnlocked) GoldBadge else MutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun XpHistoryItemCard(tx: XpTransaction) {
    val dateStr = remember(tx.timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(tx.timestamp))
    }
    val timeStr = remember(tx.timestamp) {
        SimpleDateFormat("HH:mm", Locale.US).format(Date(tx.timestamp))
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = XpCardDark),
        border = BorderStroke(1.dp, XpBorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.category.displayName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleSoft
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tx.activityName,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrightText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$dateStr • $timeStr",
                    fontSize = 10.5.sp,
                    color = MutedText
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PurpleDeep.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, PurpleAccent.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "+${tx.xpAmount} XP",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleSoft,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun XpFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accentColor.copy(alpha = 0.22f) else XpCardDark,
        border = BorderStroke(1.dp, if (selected) accentColor else XpBorderDark),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accentColor else MutedText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
