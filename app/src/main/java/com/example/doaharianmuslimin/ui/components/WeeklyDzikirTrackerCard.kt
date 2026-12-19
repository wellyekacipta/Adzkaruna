package com.example.doaharianmuslimin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.TrackerRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DayDzikirStatus(
    val dayName: String,
    val dateKey: String,
    val isToday: Boolean,
    val isPagi: Boolean,
    val isPetang: Boolean
)

/**
 * Fitur Tracker Dzikir Mingguan ("Pekan ini").
 * Menampilkan pencapaian dzikir pagi dan petang selama sepekan (Min - Sab),
 * dengan indikator status harian, highlight hari ini, legend warna, dan motivasi rentetan.
 */
@Composable
fun WeeklyDzikirTrackerCard(
    trackerRepository: TrackerRepository,
    isDark: Boolean,
    onDataChanged: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val dzikirRevision by TrackerRepository.dzikirRevision.collectAsState()

    val weeklyData = remember(dzikirRevision) {
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayKey = trackerRepository.getTodayDateKey()
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.SUNDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        val dayNames = listOf("Ahd", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
        val list = mutableListOf<DayDzikirStatus>()

        for (i in 0..6) {
            val dateKey = sdfDate.format(cal.time)
            val isToday = (dateKey == todayKey)
            val isPagi = trackerRepository.isDzikirChecked(dateKey, "pagi")
            val isPetang = trackerRepository.isDzikirChecked(dateKey, "petang")
            list.add(
                DayDzikirStatus(
                    dayName = dayNames[i],
                    dateKey = dateKey,
                    isToday = isToday,
                    isPagi = isPagi,
                    isPetang = isPetang
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    val completedDzikirCount = remember(weeklyData) {
        weeklyData.count { it.isPagi } + weeklyData.count { it.isPetang }
    }

    // Mengikuti tema global aplikasi (Biru / Merah / Hijau Default / Dark Mode)
    val scheme = MaterialTheme.colorScheme
    val cardBg = scheme.surface
    val cardBorder = scheme.outline.copy(alpha = if (isDark) 0.5f else 0.45f)
    val todayPillBg = scheme.primaryContainer.copy(alpha = if (isDark) 0.55f else 0.85f)
    val todayText = scheme.primary
    val otherText = scheme.onSurfaceVariant

    // Penanda kategori tetap konsisten di semua tema: Kuning untuk Pagi, Ungu untuk Petang
    val pagiActiveColor = Color(0xFFF3C445)
    val pagiInactiveBorder = if (isDark) Color(0xFF7D632D) else Color(0xFFD4A338)

    val petangActiveColor = Color(0xFF9B96E8)
    val petangInactiveBorder = if (isDark) Color(0xFF56507E) else Color(0xFF827DCB)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 1. Header Judul & Subtitle
        Text(
            text = "Capaian Dzikir",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = "Selesaikan dzikir harianmu pekan ini ($completedDzikirCount/14)",
            fontSize = 10.sp,
            lineHeight = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Card Container Baris Hari
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                weeklyData.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (day.isToday) {
                                    Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(todayPillBg)
                                        .padding(vertical = 6.dp)
                                } else {
                                    Modifier.padding(vertical = 6.dp)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Nama Hari
                            Text(
                                text = day.dayName,
                                fontSize = 12.sp,
                                fontWeight = if (day.isToday) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (day.isToday) todayText else otherText
                            )

                            // Lingkaran Dzikir Pagi (kuning penuh hanya saat sesi dzikir pagi selesai)
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (day.isPagi) {
                                            Modifier.background(pagiActiveColor)
                                        } else {
                                            Modifier.border(1.5.dp, pagiInactiveBorder, CircleShape)
                                        }
                                    )
                            )

                            // Lingkaran Dzikir Petang (ungu penuh hanya saat sesi dzikir petang selesai)
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (day.isPetang) {
                                            Modifier.background(petangActiveColor)
                                        } else {
                                            Modifier.border(1.5.dp, petangInactiveBorder, CircleShape)
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Legend (Pagi & Petang)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Pagi
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(pagiActiveColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Pagi",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.width(18.dp))

            // Petang
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(petangActiveColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Petang",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Keterangan Motivasi
        Text(
            text = "Selesaikan dzikir pagi dan petang dalam sehari untuk memulai rentetan.",
            fontSize = 12.sp,
            lineHeight = 16.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
