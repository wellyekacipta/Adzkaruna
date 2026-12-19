package com.example.doaharianmuslimin.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.doaharianmuslimin.data.PreferencesManager

/**
 * Komponen bersama (Shared Arabic Component) untuk merender teks Arab pada:
 * - Menu Doa (DoaDetailBottomSheet, TopicDoaScreen, Favorit)
 * - Dzikir Pagi & Dzikir Petang (TasbihScreen)
 *
 * Membaca preferensi [ArabicFontStyle] global secara reaktif sehingga perubahan font
 * langsung memperbarui seluruh tampilan Doa, Dzikir Pagi, dan Dzikir Petang tanpa restart,
 * sambil menjaga arah RTL, harakat, tanda baca, dan keterbacaan line-height.
 */
@Composable
fun AdzkarunaArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    lineHeight: TextUnit = (fontSize.value * 1.6f).sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Right,
    fontWeight: FontWeight = FontWeight.Normal,
    overrideFontFamily: FontFamily? = null
) {
    val context = LocalContext.current
    val globalFontFlow = remember(context) { PreferencesManager.observeArabicFontStyle(context) }
    val globalFontStyle by globalFontFlow.collectAsState()
    val effectiveFontFamily = overrideFontFamily ?: globalFontStyle.fontFamily

    Text(
        text = text,
        fontFamily = effectiveFontFamily,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        color = color,
        textAlign = textAlign,
        style = TextStyle(textDirection = TextDirection.Rtl),
        modifier = modifier
    )
}
