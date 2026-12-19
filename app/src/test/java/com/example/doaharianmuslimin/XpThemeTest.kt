package com.example.doaharianmuslimin

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.doaharianmuslimin.data.AppThemeMode
import com.example.doaharianmuslimin.ui.theme.colorSchemeFor
import com.example.doaharianmuslimin.ui.theme.xpThemeTokensFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class XpThemeTest {

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    @Test
    fun xpTokensFollowLightAndDarkColorSchemesDynamically() {
        val lightScheme = colorSchemeFor(AppThemeMode.LIGHT, isSystemDark = false)
        val darkScheme = colorSchemeFor(AppThemeMode.DARK, isSystemDark = false)
        val redScheme = colorSchemeFor(AppThemeMode.RED, isSystemDark = false)
        val blueScheme = colorSchemeFor(AppThemeMode.BLUE, isSystemDark = false)
        val systemDarkScheme = colorSchemeFor(AppThemeMode.SYSTEM, isSystemDark = true)
        val systemLightScheme = colorSchemeFor(AppThemeMode.SYSTEM, isSystemDark = false)

        val lightTokens = xpThemeTokensFor(lightScheme)
        val darkTokens = xpThemeTokensFor(darkScheme)
        val redTokens = xpThemeTokensFor(redScheme)
        val blueTokens = xpThemeTokensFor(blueScheme)

        assertFalse(lightTokens.isDark)
        assertFalse(redTokens.isDark)
        assertFalse(blueTokens.isDark)
        assertTrue(darkTokens.isDark)

        assertEquals(darkTokens, xpThemeTokensFor(systemDarkScheme))
        assertEquals(lightTokens, xpThemeTokensFor(systemLightScheme))

        // Light mode and Dark mode must use distinct containers and surfaces (never permanent dark)
        assertNotEquals(lightScheme.background, darkScheme.background)
        assertNotEquals(lightScheme.surface, darkScheme.surface)
        assertNotEquals(lightTokens.xpContainer, darkTokens.xpContainer)
        assertNotEquals(lightTokens.streakContainer, darkTokens.streakContainer)
        assertNotEquals(lightTokens.badgeContainer, darkTokens.badgeContainer)
        assertTrue("Light background must stay bright", lightScheme.background.luminance() > 0.8f)
        assertTrue("Light surface must stay bright", lightScheme.surface.luminance() > 0.8f)
    }

    @Test
    fun xpTokensPreserveAccessibleContrastInLightAndDarkModes() {
        listOf(
            colorSchemeFor(AppThemeMode.LIGHT, isSystemDark = false),
            colorSchemeFor(AppThemeMode.DARK, isSystemDark = true),
            colorSchemeFor(AppThemeMode.RED, isSystemDark = false),
            colorSchemeFor(AppThemeMode.BLUE, isSystemDark = false)
        ).forEach { scheme ->
            val tokens = xpThemeTokensFor(scheme)

            // Primary/Secondary text on surface & background
            assertTrue(contrastRatio(scheme.onSurface, scheme.surface) >= 4.5)
            assertTrue(contrastRatio(scheme.onSurfaceVariant, scheme.surface) >= 4.0)
            assertTrue(contrastRatio(scheme.onBackground, scheme.background) >= 4.5)

            // Semantic accents on their container & surface
            assertTrue("xpAccent vs xpContainer", contrastRatio(tokens.xpAccent, tokens.xpContainer) >= 4.5)
            assertTrue("xpAccent vs surface", contrastRatio(tokens.xpAccent, scheme.surface) >= 4.5)
            assertTrue("streakAccent vs streakContainer", contrastRatio(tokens.streakAccent, tokens.streakContainer) >= 4.5)
            assertTrue("streakAccent vs surface", contrastRatio(tokens.streakAccent, scheme.surface) >= 4.5)
            assertTrue("badgeAccent vs badgeContainer", contrastRatio(tokens.badgeAccent, tokens.badgeContainer) >= 4.0)
            assertTrue("badgeAccent vs surface", contrastRatio(tokens.badgeAccent, scheme.surface) >= 4.0)
            assertTrue("successAccent vs successContainer", contrastRatio(tokens.successAccent, tokens.successContainer) >= 4.5)
            assertTrue("protectionAccent vs protectionContainer", contrastRatio(tokens.protectionAccent, tokens.protectionContainer) >= 4.0)
        }
    }
}
