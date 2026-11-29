package com.example.doaharianmuslimin.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.math.sqrt

private data class StarConfig(
    val xRatio: Float,
    val yRatio: Float,
    val isCross: Boolean,
    val baseSizeDp: Float,
    val cycleMs: Float,
    val phaseOffsetMs: Float
)

// Titik-titik bintang di area kosong yang aman (tidak menabrak tulisan judul, countdown, kota, maupun tombol absen)
private val DarkCardStars = listOf(
    StarConfig(0.58f, 0.10f, isCross = true, baseSizeDp = 2.2f, cycleMs = 3600f, phaseOffsetMs = 0f),
    StarConfig(0.68f, 0.22f, isCross = false, baseSizeDp = 1.8f, cycleMs = 4200f, phaseOffsetMs = 900f),
    StarConfig(0.92f, 0.09f, isCross = true, baseSizeDp = 1.9f, cycleMs = 3100f, phaseOffsetMs = 1800f),
    StarConfig(0.66f, 0.50f, isCross = false, baseSizeDp = 1.9f, cycleMs = 4600f, phaseOffsetMs = 600f),
    StarConfig(0.84f, 0.52f, isCross = true, baseSizeDp = 2.1f, cycleMs = 3800f, phaseOffsetMs = 1400f),
    StarConfig(0.94f, 0.50f, isCross = false, baseSizeDp = 1.7f, cycleMs = 4400f, phaseOffsetMs = 2100f),
    StarConfig(0.42f, 0.08f, isCross = false, baseSizeDp = 1.8f, cycleMs = 3400f, phaseOffsetMs = 1100f)
)

/**
 * Efek langit malam khusus Mode Gelap pada Kartu Salat Berikutnya:
 * - Bintang-bintang berkelip (twinkle) lembut dengan kilau silang (cross sparkle).
 * - Komet jatuh animasi periodik dari kanan atas (sebelah logo kufi) jatuh ke atas tombol absen.
 */
@Composable
fun DarkPrayerCardStarfield(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "darkPrayerCardSkyAnim")

    // Penggerak waktu animasi kelap-kelip bintang
    val starTimeMs by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20000f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "starTimeMs"
    )

    // Penggerak siklus komet (siklus total 7500ms: ~1.4 detik meluncur, sisa waktu istirahat)
    val cometCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cometCycle"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // 1. Gambar Bintang-Bintang Twinkle & Cross Sparkle
        DarkCardStars.forEach { star ->
            val cx = star.xRatio * width
            val cy = star.yRatio * height

            val progress = ((starTimeMs + star.phaseOffsetMs) % star.cycleMs) / star.cycleMs
            val sine = (sin(progress * 2.0 * Math.PI).toFloat() + 1f) / 2f
            // Animasi lebih samar & tenang (alpha 0.05f s/d 0.28f)
            val alpha = 0.05f + 0.23f * sine
            val scale = 0.70f + 0.30f * sine

            val center = Offset(cx, cy)
            val starColor = Color(0xFFFFE7C3).copy(alpha = alpha)
            val haloColor = Color(0x18FFE2A0).copy(alpha = alpha * 0.35f)

            // Halo lembut bintang
            drawCircle(
                color = haloColor,
                radius = (star.baseSizeDp * 1.8f * scale).dp.toPx(),
                center = center
            )

            // Inti titik bintang
            drawCircle(
                color = starColor,
                radius = (star.baseSizeDp * 0.55f * scale).dp.toPx(),
                center = center
            )

            // Kilau silang (cross sparkle) untuk bintang tertentu
            if (star.isCross) {
                val rayLen = (3.2f * scale).dp.toPx()
                val rayThickness = 0.8.dp.toPx()
                val rayColor = Color(0x99FFF8EB).copy(alpha = alpha * 0.65f)

                // Sinar horizontal
                drawLine(
                    color = rayColor,
                    start = Offset(cx - rayLen, cy),
                    end = Offset(cx + rayLen, cy),
                    strokeWidth = rayThickness,
                    cap = StrokeCap.Round
                )
                // Sinar vertikal
                drawLine(
                    color = rayColor,
                    start = Offset(cx, cy - rayLen),
                    end = Offset(cx, cy + rayLen),
                    strokeWidth = rayThickness,
                    cap = StrokeCap.Round
                )
            }
        }

        // 2. Gambar Komet Meluncur
        // Titik awal ("komet muncul dari sini"): kanan atas di kiri logo kufi (x ~ 72%, y ~ 8%)
        val startX = 0.72f * width
        val startY = 0.08f * height

        // Titik jatuh ("komet jatuh disini"): bagian tengah-bawah di atas kartu absen (x ~ 42%, y ~ 60%)
        val endX = 0.42f * width
        val endY = 0.60f * height

        val activeWindow = 0.18f // 18% dari 7.5s = ~1.35 detik lintasan komet
        if (cometCycle < activeWindow) {
            val localProgress = (cometCycle / activeWindow).coerceIn(0f, 1f)
            val easedProgress = FastOutSlowInEasing.transform(localProgress)

            val headX = startX + (endX - startX) * easedProgress
            val headY = startY + (endY - startY) * easedProgress

            val dx = endX - startX
            val dy = endY - startY
            val dist = sqrt(dx * dx + dy * dy)
            val ux = if (dist > 0f) dx / dist else -0.7f
            val uy = if (dist > 0f) dy / dist else 0.7f

            val maxTailLen = 75.dp.toPx()
            val currentTailLen = when {
                localProgress < 0.2f -> maxTailLen * (localProgress / 0.2f)
                localProgress > 0.8f -> maxTailLen * ((1f - localProgress) / 0.2f)
                else -> maxTailLen
            }

            val tailX = headX - ux * currentTailLen
            val tailY = headY - uy * currentTailLen

            val cometAlpha = when {
                localProgress < 0.15f -> localProgress / 0.15f
                localProgress > 0.75f -> (1f - localProgress) / 0.25f
                else -> 1f
            }

            if (cometAlpha > 0.01f) {
                val headOffset = Offset(headX, headY)
                val tailOffset = Offset(tailX, tailY)

                // Ekor aura luar komet (soft glow cyan/tosca)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x225EDCC2).copy(alpha = cometAlpha * 0.45f),
                            Color(0x66BFFFE8).copy(alpha = cometAlpha * 0.75f),
                            Color(0xAAFFFFFF).copy(alpha = cometAlpha * 0.90f)
                        ),
                        start = tailOffset,
                        end = headOffset
                    ),
                    start = tailOffset,
                    end = headOffset,
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Garis inti komet berkilau terang
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x4497F6E0).copy(alpha = cometAlpha * 0.65f),
                            Color(0xCCCAFFEF).copy(alpha = cometAlpha * 0.92f),
                            Color.White.copy(alpha = cometAlpha)
                        ),
                        start = tailOffset,
                        end = headOffset
                    ),
                    start = tailOffset,
                    end = headOffset,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Kepala komet menyala
                drawCircle(
                    color = Color(0x66BFFFE8).copy(alpha = cometAlpha * 0.7f),
                    radius = 3.8.dp.toPx(),
                    center = headOffset
                )
                drawCircle(
                    color = Color.White.copy(alpha = cometAlpha),
                    radius = 1.8.dp.toPx(),
                    center = headOffset
                )
            }
        }
    }
}
