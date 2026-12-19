package com.example.doaharianmuslimin.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class StreakReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            StreakReminderHelper.scheduleReminder(context)
            return
        }

        StreakReminderHelper.onReminderTriggered(context)
    }
}
