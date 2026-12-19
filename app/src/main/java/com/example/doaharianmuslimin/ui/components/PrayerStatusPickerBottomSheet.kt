package com.example.doaharianmuslimin.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.model.PrayerCheckStatus

/**
 * Bottom sheet pemilih status absen sholat (Tepat waktu, Berjamaah, Terlambat, Terlewat, Hapus tanda).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerStatusPickerBottomSheet(
    prayerName: String,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSelectStatus: (PrayerCheckStatus) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Tandai $prayerName",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            )

            // 1. Tepat Waktu (Hijau)
            PrayerStatusOptionPill(
                icon = Icons.Default.Check,
                label = PrayerCheckStatus.TEPAT_WAKTU.label,
                containerColor = if (isDark) Color(0xFF1B5E20).copy(alpha = 0.35f) else Color(0xFFE8F5E9),
                contentColor = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                onClick = { onSelectStatus(PrayerCheckStatus.TEPAT_WAKTU) }
            )

            // 2. Berjamaah (Ungu)
            PrayerStatusOptionPill(
                icon = Icons.Default.Groups,
                label = PrayerCheckStatus.BERJAMAAH.label,
                containerColor = if (isDark) Color(0xFF311B92).copy(alpha = 0.35f) else Color(0xFFEDE7F6),
                contentColor = if (isDark) Color(0xFFB39DDB) else Color(0xFF5E35B1),
                onClick = { onSelectStatus(PrayerCheckStatus.BERJAMAAH) }
            )

            // 3. Terlambat (Kuning / Oranye)
            PrayerStatusOptionPill(
                icon = Icons.Default.Schedule,
                label = PrayerCheckStatus.TERLAMBAT.label,
                containerColor = if (isDark) Color(0xFFE65100).copy(alpha = 0.3f) else Color(0xFFFFF3E0),
                contentColor = if (isDark) Color(0xFFFFB74D) else Color(0xFFE65100),
                onClick = { onSelectStatus(PrayerCheckStatus.TERLAMBAT) }
            )

            // 4. Terlewat (Netral / Abu-abu)
            PrayerStatusOptionPill(
                icon = Icons.Default.Remove,
                label = PrayerCheckStatus.TERLEWAT.label,
                containerColor = if (isDark) Color(0xFF424242).copy(alpha = 0.35f) else Color(0xFFEFEBE9),
                contentColor = if (isDark) Color(0xFFBDBDBD) else Color(0xFF616161),
                onClick = { onSelectStatus(PrayerCheckStatus.TERLEWAT) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 5. Hapus Tanda
            TextButton(
                onClick = { onSelectStatus(PrayerCheckStatus.BELUM) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hapus tanda",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PrayerStatusOptionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}
