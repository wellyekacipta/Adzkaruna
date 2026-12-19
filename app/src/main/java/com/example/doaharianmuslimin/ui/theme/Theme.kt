package com.example.doaharianmuslimin.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.doaharianmuslimin.data.AppThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF80CBC4),
    onPrimary = DarkBackground,
    primaryContainer = ToscaContainerDark,
    onPrimaryContainer = OnToscaContainerDark,
    secondary = AccentSore,
    onSecondary = DarkBackground,
    tertiary = DarkSkyC,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceCard,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = CardBorderDark
)

val ColorScheme.topAppBarColor: Color
    get() = if (this.background == DarkBackground) PrimaryToscaDark else this.primary

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTosca,
    onPrimary = Color.White,
    primaryContainer = ToscaContainerLight,
    onPrimaryContainer = OnToscaContainerLight,
    secondary = AccentGold,
    onSecondary = TextPrimaryLight,
    tertiary = PrimaryToscaLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = ToscaContainerLight,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorderLight
)

private val RedColorScheme = lightColorScheme(
    primary = PrimaryRed,
    onPrimary = Color.White,
    primaryContainer = RedContainerLight,
    onPrimaryContainer = OnRedContainerLight,
    secondary = AccentGold,
    onSecondary = TextPrimaryRed,
    tertiary = PrimaryRedLight,
    background = BackgroundRedLight,
    surface = SurfaceLight,
    surfaceVariant = RedContainerLight,
    onBackground = TextPrimaryRed,
    onSurface = TextPrimaryRed,
    onSurfaceVariant = TextSecondaryRed,
    outline = CardBorderRed
)

private val BlueColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = BlueContainerLight,
    onPrimaryContainer = OnBlueContainerLight,
    secondary = AccentGold,
    onSecondary = TextPrimaryBlue,
    tertiary = PrimaryBlueLight,
    background = BackgroundBlueLight,
    surface = SurfaceLight,
    surfaceVariant = BlueContainerLight,
    onBackground = TextPrimaryBlue,
    onSurface = TextPrimaryBlue,
    onSurfaceVariant = TextSecondaryBlue,
    outline = CardBorderBlue
)

fun colorSchemeFor(
    themeMode: AppThemeMode,
    isSystemDark: Boolean
): ColorScheme = when (themeMode) {
    AppThemeMode.LIGHT -> LightColorScheme
    AppThemeMode.DARK -> DarkColorScheme
    AppThemeMode.RED -> RedColorScheme
    AppThemeMode.BLUE -> BlueColorScheme
    AppThemeMode.SYSTEM -> if (isSystemDark) DarkColorScheme else LightColorScheme
}

@Composable
fun DoaHarianMusliminTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val colorScheme = colorSchemeFor(themeMode = themeMode, isSystemDark = isSystemDark)

    val view = LocalView.current
    if (!view.isInEditMode) {
        val window = (view.context as? Activity)?.window
        SideEffect {
            if (window != null) {
                if (window.statusBarColor != android.graphics.Color.TRANSPARENT) {
                    window.statusBarColor = android.graphics.Color.TRANSPARENT
                }
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * Token warna sistem XP, Level, Streak, dan Badge yang otomatis mengikuti
 * MaterialTheme.colorScheme global Adzkaruna (Light / Dark / Red / Blue / System).
 */
data class XpThemeTokens(
    val isDark: Boolean,
    val xpAccent: Color,
    val xpAccentSoft: Color,
    val xpContainer: Color,
    val xpBorder: Color,
    val xpTrack: Color,
    val xpLevelGradient: List<Color>,
    val streakAccent: Color,
    val streakContainer: Color,
    val streakBorder: Color,
    val streakActiveDayBg: Color,
    val badgeAccent: Color,
    val badgeIconTint: Color,
    val badgeContainer: Color,
    val badgeUnlockedCardBg: Color,
    val badgeBorder: Color,
    val successAccent: Color,
    val successContainer: Color,
    val warningAccent: Color,
    val warningContainer: Color,
    val protectionAccent: Color,
    val protectionContainer: Color
)

fun xpThemeTokensFor(scheme: ColorScheme): XpThemeTokens {
    val isDark = scheme.background.luminance() < 0.5f
    return if (isDark) {
        XpThemeTokens(
            isDark = true,
            xpAccent = Color(0xFFC084FC),
            xpAccentSoft = Color(0xFFD8B4FE),
            xpContainer = Color(0xFF281D42),
            xpBorder = Color(0xFF9F6EFF).copy(alpha = 0.55f),
            xpTrack = Color(0xFF31264D),
            xpLevelGradient = listOf(Color(0xFF1F1B3A), scheme.surface),
            streakAccent = Color(0xFFFF9E40),
            streakContainer = Color(0xFF332112),
            streakBorder = Color(0xFFFF9800).copy(alpha = 0.55f),
            streakActiveDayBg = Color(0xFFEA580C),
            badgeAccent = Color(0xFFFBBF24),
            badgeIconTint = AccentGold,
            badgeContainer = Color(0xFF332610),
            badgeUnlockedCardBg = Color(0xFF1F1D14),
            badgeBorder = Color(0xFFF5B942).copy(alpha = 0.6f),
            successAccent = Color(0xFF4ADE80),
            successContainer = Color(0xFF0E3022),
            warningAccent = Color(0xFFFBBF24),
            warningContainer = Color(0xFF332610),
            protectionAccent = Color(0xFF38BDF8),
            protectionContainer = Color(0xFF0F2B3D)
        )
    } else {
        XpThemeTokens(
            isDark = false,
            xpAccent = Color(0xFF6D28D9),
            xpAccentSoft = Color(0xFF7C3AED),
            xpContainer = Color(0xFFF3E8FF),
            xpBorder = Color(0xFFC4B5FD),
            xpTrack = Color(0xFFE2D4FC),
            xpLevelGradient = listOf(Color(0xFFF5EEFF), Color(0xFFEDE4FF)),
            streakAccent = Color(0xFFC2410C),
            streakContainer = Color(0xFFFFF3E0),
            streakBorder = Color(0xFFFFB74D),
            streakActiveDayBg = Color(0xFFEA580C),
            badgeAccent = Color(0xFFB45309),
            badgeIconTint = Color(0xFFD97706),
            badgeContainer = Color(0xFFFEF3C7),
            badgeUnlockedCardBg = Color(0xFFFFFBEB),
            badgeBorder = Color(0xFFF59E0B).copy(alpha = 0.65f),
            successAccent = Color(0xFF15803D),
            successContainer = Color(0xFFDCFCE7),
            warningAccent = Color(0xFFB45309),
            warningContainer = Color(0xFFFEF3C7),
            protectionAccent = Color(0xFF0369A1),
            protectionContainer = Color(0xFFE0F2FE)
        )
    }
}

@Composable
fun rememberXpThemeTokens(): XpThemeTokens {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme) { xpThemeTokensFor(scheme) }
}
