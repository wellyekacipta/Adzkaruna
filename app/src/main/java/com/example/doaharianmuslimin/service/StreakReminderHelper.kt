package com.example.doaharianmuslimin.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.doaharianmuslimin.MainActivity
import com.example.doaharianmuslimin.R
import com.example.doaharianmuslimin.data.xp.XpRepository
import java.util.Calendar

object StreakReminderHelper {

    const val CHANNEL_ID = "adzkaruna_streak_reminder_v1"
    const val CHANNEL_NAME = "Pengingat Streak Ibadah"
    const val ACTION_STREAK_REMINDER = "com.example.doaharianmuslimin.ACTION_STREAK_REMINDER"
    private const val REQUEST_CODE = 2100
    private const val NOTIFICATION_ID = 21001

    const val DEFAULT_REMINDER_MESSAGE =
        "Sudahkah kamu meluangkan waktu untuk membaca Al-Qur'an, berdzikir, atau melakukan aktivitas positif hari ini?"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Pengingat harian pukul 21.00 jika belum menyelesaikan aktivitas streak hari ini"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(context: Context) {
        createNotificationChannel(context)
        val xpRepo = XpRepository.getInstance(context)
        val stats = xpRepo.getAccountStats()

        if (!stats.streakReminderEnabled) {
            cancelReminder(context)
            return
        }

        val targetCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, stats.streakReminderHour)
            set(Calendar.MINUTE, stats.streakReminderMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (targetCal.timeInMillis <= System.currentTimeMillis()) {
            targetCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, StreakReminderReceiver::class.java).apply {
            action = ACTION_STREAK_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    targetCal.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    targetCal.timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                targetCal.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, StreakReminderReceiver::class.java).apply {
            action = ACTION_STREAK_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun onReminderTriggered(context: Context) {
        createNotificationChannel(context)
        val xpRepo = XpRepository.getInstance(context)
        val stats = xpRepo.getAccountStats()

        // Jangan kirim notifikasi jika dinonaktifkan atau aktivitas hari ini sudah diselesaikan
        if (!stats.streakReminderEnabled || stats.isTodayStreakActive) {
            scheduleReminder(context)
            return
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            REQUEST_CODE + 1,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Jaga Streak Ibadahmu Hari Ini")
            .setContentText(DEFAULT_REMINDER_MESSAGE)
            .setStyle(NotificationCompat.BigTextStyle().bigText(DEFAULT_REMINDER_MESSAGE))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)

        // Jadwalkan kembali untuk besok
        scheduleReminder(context)
    }
}
