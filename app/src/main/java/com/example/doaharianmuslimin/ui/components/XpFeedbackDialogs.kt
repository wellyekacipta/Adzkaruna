package com.example.doaharianmuslimin.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.model.BadgeProgressState
import com.example.doaharianmuslimin.data.model.XpAwardResult
import com.example.doaharianmuslimin.ui.theme.rememberXpThemeTokens
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Popup Banner XP Berhasil Diperoleh (mengikuti global MaterialTheme.colorScheme).
 */
@Composable
fun XpEarnedToastBanner(
    awardResult: XpAwardResult?,
    onDismiss: () -> Unit,
    onOpenXpScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = rememberXpThemeTokens()
    val scheme = MaterialTheme.colorScheme

    AnimatedVisibility(
        visible = awardResult != null && awardResult.awarded && !awardResult.leveledUp && awardResult.newlyUnlockedBadges.isEmpty(),
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        awardResult?.let { res ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, tokens.xpBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        onDismiss()
                        onOpenXpScreen()
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = tokens.xpContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = tokens.xpAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "+${res.xpGained} XP Diperoleh!",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.xpAccent
                        )
                        Text(
                            text = res.message.substringAfter("• ").ifBlank { "Aktivitas ibadah tercatat" },
                            fontSize = 11.5.sp,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Popup Modal untuk Level Up dan Badge Unlocked (sepenuhnya mengikuti tema global).
 */
@Composable
fun XpCelebrationDialog(
    awardResult: XpAwardResult,
    onDismiss: () -> Unit,
    onOpenXpScreen: () -> Unit
) {
    val tokens = rememberXpThemeTokens()
    val scheme = MaterialTheme.colorScheme
    val nf = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")) }
    val hasBadge = awardResult.newlyUnlockedBadges.isNotEmpty()
    val isLevelUp = awardResult.leveledUp

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        icon = {
            Surface(
                shape = CircleShape,
                color = if (hasBadge && !isLevelUp) tokens.badgeContainer else tokens.xpContainer,
                border = BorderStroke(1.dp, if (hasBadge && !isLevelUp) tokens.badgeBorder else tokens.xpBorder),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (hasBadge && !isLevelUp) Icons.Default.EmojiEvents else Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = if (hasBadge && !isLevelUp) tokens.badgeIconTint else tokens.xpAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = when {
                    isLevelUp && hasBadge -> "Naik Level & Badge Terbuka!"
                    isLevelUp -> if (awardResult.newLevel >= 1000) "Selamat! LEVEL MAX!" else "Naik ke Level ${awardResult.newLevel}!"
                    else -> "Badge Baru Terbuka!"
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (awardResult.awarded) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.xpContainer,
                        border = BorderStroke(1.dp, tokens.xpBorder)
                    ) {
                        Text(
                            text = "+${awardResult.xpGained} XP • Total ${nf.format(awardResult.newTotalXp)} XP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.xpAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                if (isLevelUp) {
                    Text(
                        text = if (awardResult.newLevel >= 1000) {
                            "Anda telah mencapai Level 1.000 (LEVEL MAX). Terus istiqamah mengumpulkan amal dan XP!"
                        } else {
                            "Anda naik dari Level ${awardResult.previousLevel} ke Level ${awardResult.newLevel}."
                        },
                        fontSize = 12.5.sp,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                awardResult.newlyUnlockedBadges.forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.badgeUnlockedCardBg,
                        border = BorderStroke(1.dp, tokens.badgeBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = tokens.badgeIconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = badge.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.badgeAccent
                                )
                                Text(
                                    text = badge.description,
                                    fontSize = 11.sp,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onOpenXpScreen()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.xpAccentSoft,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Lihat Pencapaian", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = scheme.onSurfaceVariant)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

/**
 * Modal Detail Badge (terbuka maupun terkunci) yang sepenuhnya mengikuti tema global Adzkaruna.
 */
@Composable
fun BadgeDetailModal(
    badgeState: BadgeProgressState,
    onDismiss: () -> Unit
) {
    val tokens = rememberXpThemeTokens()
    val scheme = MaterialTheme.colorScheme
    val def = badgeState.definition
    val isUnlocked = badgeState.isUnlocked

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        icon = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isUnlocked) tokens.badgeContainer else scheme.surfaceVariant,
                border = BorderStroke(1.dp, if (isUnlocked) tokens.badgeBorder else scheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isUnlocked) tokens.badgeIconTint else scheme.onSurfaceVariant,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isUnlocked) tokens.badgeContainer else scheme.surfaceVariant
                ) {
                    Text(
                        text = def.category.displayName,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) tokens.badgeAccent else scheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = def.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) tokens.badgeAccent else scheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = def.description,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isUnlocked) tokens.badgeUnlockedCardBg else scheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, if (isUnlocked) tokens.badgeBorder else scheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Progres",
                                fontSize = 11.5.sp,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = "${badgeState.currentProgress} / ${def.targetProgress}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlocked) tokens.badgeAccent else tokens.xpAccent
                            )
                        }

                        LinearProgressIndicator(
                            progress = { badgeState.progressFraction },
                            color = if (isUnlocked) tokens.badgeIconTint else tokens.xpAccent,
                            trackColor = if (isUnlocked) tokens.badgeContainer else tokens.xpTrack,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )

                        Text(
                            text = if (isUnlocked && badgeState.unlockedAt != null) {
                                val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                                "Status: Terbuka • ${sdf.format(Date(badgeState.unlockedAt))}"
                            } else {
                                "Status: Belum terbuka"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUnlocked) tokens.successAccent else scheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUnlocked) tokens.badgeIconTint else scheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
