package com.example.doaharianmuslimin.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.doaharianmuslimin.data.QuranRepository
import kotlinx.coroutines.launch

/**
 * JavaScript Interface Bridge untuk komunikasi interaksi sentuhan SVG Mushaf Madinah dengan Android
 */
class QuranSvgBridge(
    private val onAyatLongPress: (surahNumber: Int, ayahNumber: Int) -> Unit,
    private val onToggleFullscreen: () -> Unit,
    private val onSwipeNext: () -> Unit,
    private val onSwipePrev: () -> Unit
) {
    @JavascriptInterface
    fun onAyatLongPress(surah: Int, ayah: Int) {
        onAyatLongPress.invoke(surah, ayah)
    }

    @JavascriptInterface
    fun onTapToggleFullscreen() {
        onToggleFullscreen.invoke()
    }

    @JavascriptInterface
    fun onSwipeNext() {
        onSwipeNext.invoke()
    }

    @JavascriptInterface
    fun onSwipePrev() {
        onSwipePrev.invoke()
    }
}

/**
 * Komponen Penampil Halaman Al-Qur'an Vektor SVG Mushaf Madinah (1–604 Halaman Cetak).
 *
 * Fitur & UX Interaksi:
 * 1. Format SVG murni cetakan Raja Fahd Madinah dengan ketajaman vektor 100%.
 * 2. Tap biasa: langsung mengaktifkan / toggle mode Immersive Full Screen (menyembunyikan/menampilkan header, toolbar, & navigasi).
 * 3. Long Press (~500 ms) pada ayat: menampilkan terjemahan ayat via Bottom Sheet & memberikan highlight emas pada ayat.
 * 4. Pembersihan Highlight: Highlight otomatis hilang setelah interaksi selesai (tidak ada histori seleksi tertinggal).
 * 5. Swipe horizontal (kiri/kanan): navigasi ke halaman berikutnya / sebelumnya tanpa konflik gesture.
 * 6. Mencegah browser context menu atau text selection bawaan.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SvgMushafPageView(
    pageNumber: Int,
    isDark: Boolean,
    isTajweed: Boolean = true,
    verseTajweedMap: Map<String, String> = emptyMap(),
    clearHighlightSignal: Int = 0,
    onAyatLongPress: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onToggleFullscreen: () -> Unit,
    onSwipeNext: () -> Unit,
    onSwipePrev: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var svgContent by remember(pageNumber) { mutableStateOf<String?>(null) }
    var tajweedCss by remember(pageNumber, isDark) { mutableStateOf("") }
    var isLoading by remember(pageNumber) { mutableStateOf(true) }
    var isError by remember(pageNumber) { mutableStateOf(false) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    fun loadSvg() {
        isLoading = true
        isError = false
        coroutineScope.launch {
            val svg = QuranRepository.getMushafPageSvg(context, pageNumber)
            val css = QuranRepository.getMushafPageTajweedCss(context, pageNumber, isDark)
            if (svg != null) {
                svgContent = svg
                tajweedCss = css
                isLoading = false
                isError = false
            } else {
                isLoading = false
                isError = true
            }
            QuranRepository.preloadAdjacentSvgs(context, pageNumber)
        }
    }

    LaunchedEffect(pageNumber, isDark) {
        loadSvg()
    }

    // Pembersihan highlight saat sinyal clearHighlightSignal berubah
    LaunchedEffect(clearHighlightSignal) {
        webViewInstance?.evaluateJavascript("if (window.clearAyahHighlights) { window.clearAyahHighlights(); }", null)
    }

    // Update aturan tajwid secara reaktif ke WebView SVG
    LaunchedEffect(isTajweed, tajweedCss) {
        if (webViewInstance != null) {
            val cssToSend = if (isTajweed) tajweedCss else ""
            val quoted = org.json.JSONObject.quote(cssToSend)
            webViewInstance?.evaluateJavascript("if (window.applyTajweedRules) { window.applyTajweedRules($quoted); }", null)
        }
    }

    val pageBgColor = if (isDark) "#13171C" else "#FFFDF7"

    val bridge = remember(onAyatLongPress, onToggleFullscreen, onSwipeNext, onSwipePrev) {
        QuranSvgBridge(
            onAyatLongPress = onAyatLongPress,
            onToggleFullscreen = onToggleFullscreen,
            onSwipeNext = onSwipeNext,
            onSwipePrev = onSwipePrev
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF13171C) else Color(0xFFFFFDF7)),
        contentAlignment = Alignment.Center
    ) {
        if (svgContent != null) {
            val htmlData = remember(svgContent, isDark, isTajweed, tajweedCss) {
                buildHtmlDocument(svgContent!!, pageBgColor, isTajweed, isDark, tajweedCss)
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewInstance = this
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(AndroidColor.TRANSPARENT)
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false
                        isLongClickable = false
                        setOnLongClickListener { true }

                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = false
                        settings.displayZoomControls = false

                        addJavascriptInterface(bridge, "AndroidBridge")
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {}
                        loadDataWithBaseURL("https://cdn.quran.ws", htmlData, "text/html", "UTF-8", null)
                    }
                },
                update = { webView ->
                    webViewInstance = webView
                    webView.loadDataWithBaseURL("https://cdn.quran.ws", htmlData, "text/html", "UTF-8", null)
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (isLoading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Memuat Halaman $pageNumber SVG Mushaf Madinah...",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFFFFCC80) else Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Vektor Asli Mushaf 15 Baris Madinah",
                    fontSize = 10.5.sp,
                    color = Color.Gray
                )
            }
        }

        if (isError && !isLoading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Gagal memuat halaman SVG $pageNumber",
                    fontSize = 12.5.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { loadSvg() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Coba Lagi", fontSize = 11.5.sp)
                }
            }
        }
    }
}

private fun buildHtmlDocument(
    svgContent: String,
    bgColor: String,
    isTajweed: Boolean,
    isDark: Boolean = false,
    tajweedCss: String = ""
): String {
    val activeHighlightColor = "#C5A059"
    val initialTajweed = if (isTajweed) tajweedCss else ""

    val darkModeCss = if (isDark) """
        svg path[fill="#231f20"] { fill: #E6E1E5 !important; }
        svg text[fill="#231f20"] { fill: #E6E1E5 !important; }
    """ else ""

    return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes">
        <style>
          * {
            -webkit-tap-highlight-color: transparent;
            user-select: none;
            -webkit-user-select: none;
            -webkit-touch-callout: none;
            box-sizing: border-box;
          }
          html, body {
            margin: 0;
            padding: 0;
            width: 100%;
            height: 100%;
            background-color: $bgColor;
            display: flex;
            justify-content: center;
            align-items: center;
            overflow: hidden;
            -webkit-touch-callout: none;
          }
          svg {
            width: 100vw;
            height: 100vh;
            max-width: 100%;
            max-height: 100%;
            object-fit: contain;
          }
          $darkModeCss
          .ayahPolygon {
            pointer-events: all;
            cursor: pointer;
            transition: fill 0.2s ease, fill-opacity 0.2s ease;
            fill: transparent;
          }
          .ayahPolygon.active-highlight {
            fill: $activeHighlightColor !important;
            fill-opacity: 0.42 !important;
          }
        </style>
        <style id="tajweed-rules">
          $initialTajweed
        </style>
        </head>
        <body oncontextmenu="return false;">
          $svgContent

          <script>
            let touchTimer = null;
            let isLongPress = false;
            let startX = 0;
            let startY = 0;
            let isDragging = false;
            let hasMoved = false;
            let touchedAyah = null;

            window.applyTajweedRules = function(css) {
              let styleEl = document.getElementById('tajweed-rules');
              if (!styleEl) {
                styleEl = document.createElement('style');
                styleEl.id = 'tajweed-rules';
                document.head.appendChild(styleEl);
              }
              styleEl.innerHTML = css || '';
            };

            // Global function to clear all highlights
            window.clearAyahHighlights = function() {
              document.querySelectorAll('.active-highlight').forEach(function(el) {
                el.classList.remove('active-highlight');
              });
            };

            function getAyahPolygon(x, y) {
              let target = document.elementFromPoint(x, y);
              let curr = target;
              while (curr && curr !== document.body) {
                if ((curr.classList && curr.classList.contains('ayahPolygon')) || (curr.hasAttribute && curr.hasAttribute('ayah'))) {
                  return curr;
                }
                curr = curr.parentElement;
              }
              return null;
            }

            document.addEventListener('contextmenu', function(e) {
              e.preventDefault();
              return false;
            });

            document.addEventListener('touchstart', function(e) {
              if (e.touches.length === 1) {
                startX = e.touches[0].clientX;
                startY = e.touches[0].clientY;
                isDragging = true;
                hasMoved = false;
                isLongPress = false;

                touchedAyah = getAyahPolygon(startX, startY);

                // Timer Long Press: 500 ms
                touchTimer = setTimeout(function() {
                  if (!hasMoved && isDragging) {
                    isLongPress = true;
                    if (touchedAyah) {
                      let surah = touchedAyah.getAttribute('surah');
                      let ayah = touchedAyah.getAttribute('ayah');
                      if (surah && ayah) {
                        window.clearAyahHighlights();
                        touchedAyah.classList.add('active-highlight');
                        if (window.AndroidBridge) {
                          AndroidBridge.onAyatLongPress(parseInt(surah), parseInt(ayah));
                        }
                      }
                    }
                  }
                }, 500);
              }
            }, { passive: false });

            document.addEventListener('touchmove', function(e) {
              if (isDragging && e.touches.length === 1) {
                let dx = e.touches[0].clientX - startX;
                let dy = e.touches[0].clientY - startY;
                if (Math.abs(dx) > 12 || Math.abs(dy) > 12) {
                  hasMoved = true;
                  if (touchTimer) {
                    clearTimeout(touchTimer);
                    touchTimer = null;
                  }
                }
              }
            }, { passive: true });

            document.addEventListener('touchend', function(e) {
              if (!isDragging) return;
              isDragging = false;
              if (touchTimer) {
                clearTimeout(touchTimer);
                touchTimer = null;
              }

              // Jika event adalah Long Press yang sudah dipicu, jangan lanjutkan ke tap/swipe
              if (isLongPress) {
                isLongPress = false;
                return;
              }

              let endX = e.changedTouches[0].clientX;
              let endY = e.changedTouches[0].clientY;
              let dx = endX - startX;
              let dy = endY - startY;

              // Swipe horizontal kiri / kanan (Arah Mushaf: Kanan = Hal. Berikutnya, Kiri = Hal. Sebelumnya)
              if (Math.abs(dx) > 40 && Math.abs(dx) > Math.abs(dy) * 1.4) {
                window.clearAyahHighlights();
                if (dx > 0) {
                  // Swipe ke kanan -> Halaman berikutnya (angka bertambah)
                  if (window.AndroidBridge) AndroidBridge.onSwipeNext();
                } else {
                  // Swipe ke kiri -> Halaman sebelumnya (angka berkurang)
                  if (window.AndroidBridge) AndroidBridge.onSwipePrev();
                }
                return;
              }

              // Ketuk biasa (Tap to Full Screen / Toggle Immersive)
              if (Math.abs(dx) < 25 && Math.abs(dy) < 25) {
                window.clearAyahHighlights();
                if (window.AndroidBridge) {
                  AndroidBridge.onTapToggleFullscreen();
                }
              }
            });

            document.addEventListener('touchcancel', function(e) {
              isDragging = false;
              if (touchTimer) {
                clearTimeout(touchTimer);
                touchTimer = null;
              }
              isLongPress = false;
              window.clearAyahHighlights();
            });
          </script>
        </body>
        </html>
    """.trimIndent()
}
