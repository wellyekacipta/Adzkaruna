package com.example.doaharianmuslimin.ui.screens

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
import com.example.doaharianmuslimin.data.AppThemeMode
import com.example.doaharianmuslimin.data.model.BadgeCategory
import com.example.doaharianmuslimin.data.model.BadgeProgressState
import com.example.doaharianmuslimin.data.model.XpAccountStats
import com.example.doaharianmuslimin.data.model.XpActivityCategory
import com.example.doaharianmuslimin.data.model.XpHistoryPeriodFilter
import com.example.doaharianmuslimin.data.model.XpTransaction
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.service.StreakReminderHelper
import com.example.doaharianmuslimin.ui.components.BadgeDetailModal
import com.example.doaharianmuslimin.ui.theme.XpThemeTokens
import com.example.doaharianmuslimin.ui.theme.rememberXpThemeTokens
import com.example.doaharianmuslimin.ui.theme.topAppBarColor
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XpAchievementScreen(
    onBack: () -> Unit,
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onOpenThemeDialog: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val xpRepo = remember { XpRepository.getInstance(context) }
    val stateVersion by xpRepo.stateVersion.collectAsState()

    val tokens = rememberXpThemeTokens()
    val scheme = MaterialTheme.colorScheme

    var accountStats by remember { mutableStateOf<XpAccountStats?>(null) }
    var badges by remember { mutableStateOf<List<BadgeProgressState>>(emptyList()) }
    var selectedBadgeCategory by remember { mutableStateOf<BadgeCategory?>(null) }
    var selectedHistoryCategory by remember { mutableStateOf<XpActivityCategory?>(null) }
    var selectedHistoryPeriod by remember { mutableStateOf(XpHistoryPeriodFilter.SEMUA) }
    var selectedBadgeDetail by remember { mutableStateOf<BadgeProgressState?>(null) }
    var xpHistory by remember { mutableStateOf<List<XpTransaction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(stateVersion, selectedHistoryCategory, selectedHistoryPeriod) {
        accountStats = xpRepo.getAccountStats()
        badges = xpRepo.getBadgeStates()
        xpHistory = xpRepo.getXpHistory(
            categoryFilter = selectedHistoryCategory,
            periodFilter = selectedHistoryPeriod
        )
        isLoading = false
    }

    val filteredBadges = remember(badges, selectedBadgeCategory) {
        if (selectedBadgeCategory == null) badges
        else badges.filter { it.definition.category == selectedBadgeCategory }
    }

    val unlockedBadgeCount = remember(badges) { badges.count { it.isUnlocked } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = scheme.background,
        topBar = {
            // 1. Header Level & Pencapaian (mengikuti TopAppBar global Adzkaruna)
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Level & Pencapaian",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = accountStats?.let { stats ->
                            if (stats.account.isLoggedIn) {
                                "${stats.account.displayName} • Tersinkronisasi"
                            } else {
                                "${stats.account.displayName} • Penyimpanan Lokal"
                            }
                        } ?: "Memuat data..."
                        Text(
                            text = subtitle,
                            fontSize = 10.5.sp,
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
                    if (onOpenThemeDialog != null) {
                        IconButton(onClick = onOpenThemeDialog) {
                            Icon(
                                imageVector = when (currentThemeMode) {
                                    AppThemeMode.DARK -> Icons.Default.DarkMode
                                    AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                    else -> Icons.Default.LightMode
                                },
                                contentDescription = "Pengaturan Tema",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.topAppBarColor
                )
            )
        }
    ) { innerPadding ->
        val stats = accountStats
        if (isLoading || stats == null) {
            XpLoadingStateView(
                tokens = tokens,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(scheme.background)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(scheme.background),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Level Card & 3. Total XP dan progress level
                item(key = "level_card") {
                    LevelProgressCard(stats = stats, tokens = tokens)
                }

                // 4. Statistik XP
                item(key = "xp_stats") {
                    XpStatisticsSection(stats = stats, tokens = tokens)
                }

                // 5. Daily Streak Card (dengan Kalender Aktivitas)
                item(key = "daily_streak") {
                    DailyStreakCard(stats = stats, tokens = tokens)
                }

                // 6. Streak Protection
                item(key = "streak_protection") {
                    StreakProtectionCard(stats = stats, tokens = tokens)
                }

                // 7. Streak Reminder
                item(key = "streak_reminder") {
                    StreakReminderCard(
                        stats = stats,
                        tokens = tokens,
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
                                    tint = tokens.badgeIconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Koleksi Badge",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onBackground
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = tokens.badgeContainer,
                                border = BorderStroke(1.dp, tokens.badgeBorder)
                            ) {
                                Text(
                                    text = "$unlockedBadgeCount / ${badges.size} Terbuka",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.badgeAccent,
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
                                    accentColor = tokens.badgeAccent,
                                    selectedBg = tokens.badgeContainer,
                                    onClick = { selectedBadgeCategory = null }
                                )
                            }
                            items(BadgeCategory.entries) { cat ->
                                XpFilterPill(
                                    label = cat.displayName,
                                    selected = selectedBadgeCategory == cat,
                                    accentColor = tokens.badgeAccent,
                                    selectedBg = tokens.badgeContainer,
                                    onClick = {
                                        selectedBadgeCategory = if (selectedBadgeCategory == cat) null else cat
                                    }
                                )
                            }
                        }
                    }
                }

                // Daftar Badge (Terkunci & Terbuka) atau Empty State
                if (filteredBadges.isEmpty()) {
                    item(key = "badge_empty") {
                        XpEmptyStateCard(
                            icon = Icons.Default.EmojiEvents,
                            accentColor = tokens.badgeIconTint,
                            title = "Belum ada badge pada kategori ini",
                            subtitle = "Pilih kategori lain untuk melihat seluruh koleksi badge Adzkaruna."
                        )
                    }
                } else {
                    items(
                        items = filteredBadges,
                        key = { "badge_${it.definition.id}" }
                    ) { badgeState ->
                        BadgeItemCard(
                            badgeState = badgeState,
                            tokens = tokens,
                            onClick = { selectedBadgeDetail = badgeState }
                        )
                    }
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
                                    tint = tokens.xpAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Riwayat XP",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onBackground
                                )
                            }
                            Text(
                                text = "${xpHistory.size} transaksi",
                                fontSize = 11.5.sp,
                                color = scheme.onSurfaceVariant
                            )
                        }

                        // Filter Periode
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(XpHistoryPeriodFilter.entries) { period ->
                                XpFilterPill(
                                    label = period.label,
                                    selected = selectedHistoryPeriod == period,
                                    accentColor = tokens.xpAccent,
                                    selectedBg = tokens.xpContainer,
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
                                    accentColor = tokens.xpAccent,
                                    selectedBg = tokens.xpContainer,
                                    onClick = { selectedHistoryCategory = null }
                                )
                            }
                            items(XpActivityCategory.entries) { cat ->
                                XpFilterPill(
                                    label = cat.displayName,
                                    selected = selectedHistoryCategory == cat,
                                    accentColor = tokens.xpAccent,
                                    selectedBg = tokens.xpContainer,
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
                        XpEmptyStateCard(
                            icon = Icons.Default.Bolt,
                            accentColor = tokens.xpAccent,
                            title = "Belum ada riwayat XP pada filter ini",
                            subtitle = "Selesaikan doa, tilawah Al-Qur'an, dzikir, hadits, sirah, murotal, atau laporan ibadah untuk memperoleh XP."
                        )
                    }
                } else {
                    items(
                        items = xpHistory,
                        key = { "tx_${it.id}" }
                    ) { tx ->
                        XpHistoryItemCard(tx = tx, tokens = tokens)
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    // 10. Badge Detail Modal
    selectedBadgeDetail?.let { badgeState ->
        BadgeDetailModal(
            badgeState = badgeState,
            onDismiss = { selectedBadgeDetail = null }
        )
    }
}

@Composable
private fun XpLoadingStateView(
    tokens: XpThemeTokens,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(
                color = tokens.xpAccent,
                trackColor = tokens.xpTrack
            )
            Text(
                text = "Memuat Level & Pencapaian...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun XpEmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.7f),
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LevelProgressCard(
    stats: XpAccountStats,
    tokens: XpThemeTokens
) {
    val scheme = MaterialTheme.colorScheme
    val lp = stats.levelProgress
    val animatedProgress by animateFloatAsState(
        targetValue = lp.progressFraction,
        animationSpec = tween(durationMillis = 550),
        label = "xpLevelProgress"
    )
    val nf = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")) }

    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, tokens.xpBorder),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(colors = tokens.xpLevelGradient))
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
                            color = scheme.onSurface,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total ${nf.format(lp.totalXp)} XP terkumpul",
                            fontSize = 12.5.sp,
                            color = tokens.xpAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = tokens.xpContainer,
                        border = BorderStroke(1.dp, tokens.xpBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = tokens.badgeIconTint,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (lp.isMaxLevel) "1.000" else "${lp.level}/1.000",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = tokens.xpAccentSoft,
                        trackColor = tokens.xpTrack,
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
                                color = tokens.badgeAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "100%",
                                fontSize = 11.5.sp,
                                color = tokens.badgeAccent,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "${nf.format(lp.xpInCurrentLevel)} / ${nf.format(lp.xpRequiredForNextLevel)} XP",
                                fontSize = 11.5.sp,
                                color = scheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Kurang ${nf.format(lp.remainingXp)} XP ke Level ${lp.level + 1}",
                                fontSize = 11.5.sp,
                                color = tokens.xpAccent,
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
private fun XpStatisticsSection(
    stats: XpAccountStats,
    tokens: XpThemeTokens
) {
    val scheme = MaterialTheme.colorScheme
    val nf = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Statistik XP",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = scheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            XpStatMiniCard(
                label = "Hari Ini",
                value = "+${nf.format(stats.todayXp)} XP",
                accent = tokens.xpAccent,
                modifier = Modifier.weight(1f)
            )
            XpStatMiniCard(
                label = "7 Hari",
                value = "+${nf.format(stats.weekXp)} XP",
                accent = tokens.xpAccentSoft,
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
                accent = tokens.badgeAccent,
                modifier = Modifier.weight(1f)
            )
            XpStatMiniCard(
                label = "Aktivitas Selesai",
                value = "${nf.format(stats.totalActivitiesCount)}",
                accent = tokens.successAccent,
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
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                color = scheme.onSurfaceVariant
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
private fun DailyStreakCard(
    stats: XpAccountStats,
    tokens: XpThemeTokens
) {
    val scheme = MaterialTheme.colorScheme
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
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.45f)),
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
                        color = tokens.streakContainer,
                        border = BorderStroke(1.dp, tokens.streakBorder.copy(alpha = 0.6f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = tokens.streakAccent,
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
                            color = scheme.onSurface
                        )
                        Text(
                            text = if (stats.isTodayStreakActive) {
                                "Status hari ini: Aktif ✓"
                            } else {
                                "Status hari ini: Belum selesai aktivitas"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (stats.isTodayStreakActive) tokens.successAccent else tokens.warningAccent
                        )
                    }
                }
            }

            // 3 Metrik Utama Streak (aksen oranye hangat untuk streak)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StreakMetricBox(
                    value = "${stats.currentStreak}",
                    label = "Streak Saat Ini",
                    color = tokens.streakAccent,
                    modifier = Modifier.weight(1f)
                )
                StreakMetricBox(
                    value = "${stats.longestStreak}",
                    label = "Rekor Terpanjang",
                    color = tokens.badgeAccent,
                    modifier = Modifier.weight(1f)
                )
                StreakMetricBox(
                    value = "${stats.totalActiveDays}",
                    label = "Total Hari Aktif",
                    color = tokens.successAccent,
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
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Lokal",
                        fontSize = 10.5.sp,
                        color = scheme.onSurfaceVariant
                    )
                }

                val dayHeaders = listOf("S", "S", "R", "K", "J", "S", "M")
                Row(modifier = Modifier.fillMaxWidth()) {
                    dayHeaders.forEach { d ->
                        Text(
                            text = d,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val inactiveCellBg = if (tokens.isDark) {
                    scheme.surfaceVariant
                } else {
                    scheme.surfaceVariant.copy(alpha = 0.55f)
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
                                        isActive -> tokens.streakActiveDayBg
                                        isProtected -> tokens.protectionContainer
                                        else -> inactiveCellBg
                                    }
                                    val borderColor = when {
                                        isToday -> tokens.badgeIconTint
                                        isProtected -> tokens.protectionAccent
                                        else -> Color.Transparent
                                    }
                                    val textColor = when {
                                        isActive -> Color.White
                                        isProtected -> tokens.protectionAccent
                                        isToday -> scheme.onSurface
                                        else -> scheme.onSurfaceVariant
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
                                            color = textColor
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
                    CalendarLegendDot(tokens.streakActiveDayBg, "Aktif")
                    CalendarLegendDot(tokens.protectionAccent, "Dilindungi")
                    CalendarLegendDot(tokens.badgeIconTint, "Hari Ini")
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
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = scheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.35f))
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
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 10.5.sp, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun StreakProtectionCard(
    stats: XpAccountStats,
    tokens: XpThemeTokens
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.dp, tokens.protectionAccent.copy(alpha = 0.45f)),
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
                color = tokens.protectionContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = tokens.protectionAccent,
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
                        color = scheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = tokens.protectionContainer
                    ) {
                        Text(
                            text = "${stats.streakProtectionCount} / ${stats.maxStreakProtection} Stok",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.protectionAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Diperoleh 1 stok setiap 7 hari streak berturut-turut (maks. 2). Otomatis melindungi streak jika 1 hari terlewat.",
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StreakReminderCard(
    stats: XpAccountStats,
    tokens: XpThemeTokens,
    onToggleReminder: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val timeText = String.format(Locale.US, "%02d:%02d", stats.streakReminderHour, stats.streakReminderMinute)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.45f)),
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
                    color = tokens.streakContainer,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = tokens.streakAccent,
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
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pengingat pukul $timeText jika aktivitas hari ini belum selesai.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = stats.streakReminderEnabled,
                onCheckedChange = onToggleReminder,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = tokens.streakAccent,
                    uncheckedThumbColor = scheme.onSurfaceVariant,
                    uncheckedTrackColor = scheme.surfaceVariant
                )
            )
        }
    }
}

@Composable
private fun BadgeItemCard(
    badgeState: BadgeProgressState,
    tokens: XpThemeTokens,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val def = badgeState.definition
    val isUnlocked = badgeState.isUnlocked
    val borderColor = if (isUnlocked) tokens.badgeBorder else scheme.outline.copy(alpha = 0.45f)
    val containerColor = if (isUnlocked) tokens.badgeUnlockedCardBg else scheme.surface

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isUnlocked) tokens.badgeContainer else scheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(
                    1.dp,
                    if (isUnlocked) tokens.badgeBorder else scheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isUnlocked) tokens.badgeIconTint else scheme.onSurfaceVariant.copy(alpha = 0.7f),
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
                        color = if (isUnlocked) tokens.badgeAccent else scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isUnlocked) tokens.badgeContainer else scheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = def.category.displayName,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUnlocked) tokens.badgeAccent else scheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = def.description,
                    fontSize = 11.5.sp,
                    color = scheme.onSurfaceVariant,
                    lineHeight = 15.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { badgeState.progressFraction },
                    color = if (isUnlocked) tokens.badgeIconTint else tokens.xpAccentSoft,
                    trackColor = if (isUnlocked) tokens.badgeContainer else tokens.xpTrack,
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
                        color = if (isUnlocked) tokens.badgeAccent else tokens.xpAccent
                    )
                    Text(
                        text = if (isUnlocked && badgeState.unlockedAt != null) {
                            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
                            "Diperoleh ${sdf.format(Date(badgeState.unlockedAt))}"
                        } else {
                            "Terkunci • Ketuk detail"
                        },
                        fontSize = 10.5.sp,
                        color = if (isUnlocked) tokens.badgeAccent else scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun XpHistoryItemCard(
    tx: XpTransaction,
    tokens: XpThemeTokens
) {
    val scheme = MaterialTheme.colorScheme
    val dateStr = remember(tx.timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(tx.timestamp))
    }
    val timeStr = remember(tx.timestamp) {
        SimpleDateFormat("HH:mm", Locale.US).format(Date(tx.timestamp))
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surface),
        border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.45f)),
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
                    color = tokens.xpAccent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tx.activityName,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                val sourceLabel = if (tx.source == "SELF_REPORT") "Laporan Mandiri" else "Otomatis"
                Text(
                    text = "$dateStr • $timeStr • $sourceLabel",
                    fontSize = 10.5.sp,
                    color = scheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tokens.xpContainer,
                border = BorderStroke(1.dp, tokens.xpBorder)
            ) {
                Text(
                    text = "+${tx.xpAmount} XP",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.xpAccent,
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
    selectedBg: Color,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) selectedBg else scheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) accentColor else scheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accentColor else scheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
