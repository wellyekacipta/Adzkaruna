package com.example.doaharianmuslimin

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.doaharianmuslimin.data.AppThemeMode
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.xp.XpRepository
import com.example.doaharianmuslimin.service.AdhanReminderHelper
import com.example.doaharianmuslimin.service.MurotalPlayerManager
import com.example.doaharianmuslimin.service.StreakReminderHelper
import com.example.doaharianmuslimin.ui.screens.HomeScreen
import com.example.doaharianmuslimin.ui.screens.SplashScreen
import com.example.doaharianmuslimin.ui.theme.DoaHarianMusliminTheme

class MainActivity : ComponentActivity() {

    companion object {
        var hasShownSplashInSession = false
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permission granted or denied, prayer alarms are already scheduled
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request POST_NOTIFICATIONS on Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Initialize Adhan Notification Channel & Schedule Prayers in Background
        AdhanReminderHelper.createNotificationChannel(this)
        AdhanReminderHelper.scheduleAllPrayerAlarms(this)

        // Initialize XP Engine, Murotal real-duration tracker & Streak Reminder (default 21:00)
        XpRepository.getInstance(this).evaluateStreakForCurrentDate()
        MurotalPlayerManager.init(this)
        StreakReminderHelper.scheduleReminder(this)

        setContent {
            val prefs = remember { PreferencesManager(this@MainActivity) }
            var themeMode by remember { mutableStateOf(prefs.getThemeMode()) }
            var showSplash by rememberSaveable { mutableStateOf(!hasShownSplashInSession) }

            DoaHarianMusliminTheme(themeMode = themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (showSplash) {
                        SplashScreen(
                            onSplashFinished = {
                                hasShownSplashInSession = true
                                showSplash = false
                            }
                        )
                    } else {
                        HomeScreen(
                            currentThemeMode = themeMode,
                            onThemeModeChange = { newMode ->
                                themeMode = newMode
                                prefs.setThemeMode(newMode)
                            }
                        )
                    }
                }
            }
        }
    }
}
