package com.example.doaharianmuslimin.data.model

import androidx.compose.runtime.Immutable

enum class XpActivityCategory(
    val displayName: String,
    val baseXp: Int
) {
    MEMBACA_DOA("Membaca Doa", 3),
    MEMBACA_QURAN("Membaca Al-Qur'an", 1),
    MENDENGARKAN_MUROTAL("Mendengarkan Murotal", 15),
    MEMBACA_HADITS("Membaca Hadits", 3),
    DZIKIR_PAGI("Dzikir Pagi", 5),
    DZIKIR_PETANG("Dzikir Petang", 5),
    MEMBACA_SIRAH("Membaca Sirah Nabawiyah", 5),
    REPORT_IBADAH("Report Ibadah", 5),
    PUASA_RAMADHAN("Puasa Ramadhan", 10),
    PUASA_SUNNAH("Puasa Sunnah", 10)
}

enum class BadgeCategory(val displayName: String) {
    KONSISTENSI("Konsistensi"),
    AL_QURAN("Al-Qur'an"),
    DZIKIR_DAN_DOA("Dzikir dan Doa"),
    PEMBELAJARAN("Pembelajaran"),
    XP("XP")
}

@Immutable
data class XpLevelProgress(
    val level: Int,
    val isMaxLevel: Boolean,
    val totalXp: Long,
    val xpInCurrentLevel: Long,
    val xpRequiredForNextLevel: Long,
    val remainingXp: Long,
    val progressFraction: Float
)

enum class XpValidationStatus(val code: String) {
    AUTO_VERIFIED("AUTO_VERIFIED"),
    SELF_REPORT("SELF_REPORT"),
    CAPPED("CAPPED"),
    REJECTED("REJECTED")
}

enum class XpTransactionSource(val code: String) {
    AUTOMATIC("AUTOMATIC"),
    SELF_REPORT("SELF_REPORT")
}

@Immutable
data class XpAwardRequest(
    val userId: String,
    val activityType: XpActivityCategory,
    val activityId: String,
    val activityName: String,
    val activityDate: String,
    val requestedXpAmount: Int = 0,
    val validationStatus: XpValidationStatus,
    val source: XpTransactionSource,
    val dedupKey: String,
    val dailyCountKey: String = activityType.name,
    val bypassDailyGlobalCap: Boolean = false
)

@Immutable
data class XpTransaction(
    val id: String,
    val accountId: String,
    val category: XpActivityCategory,
    val activityId: String = "",
    val activityName: String,
    val xpAmount: Int,
    val localDate: String,
    val timestamp: Long,
    val dedupKey: String,
    val validationStatus: String = XpValidationStatus.AUTO_VERIFIED.code,
    val source: String = XpTransactionSource.AUTOMATIC.code
)

@Immutable
data class XpAwardResult(
    val awarded: Boolean,
    val xpGained: Int,
    val newTotalXp: Long,
    val previousLevel: Int,
    val newLevel: Int,
    val leveledUp: Boolean,
    val newlyUnlockedBadges: List<BadgeDefinition>,
    val message: String
)

@Immutable
data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val category: BadgeCategory,
    val targetProgress: Int
)

@Immutable
data class BadgeProgressState(
    val definition: BadgeDefinition,
    val currentProgress: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long?,
    val unlockedDate: String?
) {
    val progressFraction: Float
        get() = if (definition.targetProgress <= 0) 0f
        else (currentProgress.toFloat() / definition.targetProgress.toFloat()).coerceIn(0f, 1f)
}

@Immutable
data class UserAccount(
    val accountId: String,
    val displayName: String,
    val email: String?,
    val authProvider: String, // "GUEST" or "ACCOUNT"
    val isLoggedIn: Boolean,
    val createdAt: Long,
    val lastSyncedAt: Long
)

@Immutable
data class XpAccountStats(
    val account: UserAccount,
    val levelProgress: XpLevelProgress,
    val todayXp: Long,
    val weekXp: Long,
    val monthXp: Long,
    val totalActivitiesCount: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalActiveDays: Int,
    val isTodayStreakActive: Boolean,
    val streakProtectionCount: Int,
    val maxStreakProtection: Int,
    val streakReminderEnabled: Boolean,
    val streakReminderHour: Int,
    val streakReminderMinute: Int,
    val activeDatesInCurrentMonth: Set<String>,
    val protectedDatesInCurrentMonth: Set<String>,
    val murotalListenedMinutesToday: Int,
    val murotalTargetMinutes: Int,
    val murotalRewardedToday: Boolean
)

@Immutable
data class BadgeStatsSnapshot(
    val totalXp: Long,
    val longestStreak: Int,
    val totalActiveDays: Int,
    val hasRecoveredFromBreak: Boolean,
    val subuhOnTimeDays: Int,
    val reportIbadahDays: Int,
    val puasaDays: Int,
    val totalAyatRead: Int,
    val quranActiveDays: Int,
    val completedJuzCount: Int,
    val isJuz1Completed: Boolean,
    val totalDzikirSessions: Int,
    val totalDzikirPagi: Int,
    val totalDzikirPetang: Int,
    val totalBothDzikirDays: Int,
    val uniqueDoaCompleted: Int,
    val totalDoaCompleted: Int,
    val totalHaditsCompleted: Int,
    val totalSirahCompleted: Int,
    val totalMurotalCompleted: Int
)

enum class XpHistoryPeriodFilter(val label: String) {
    SEMUA("Semua Periode"),
    HARI_INI("Hari Ini"),
    TUJUH_HARI("7 Hari"),
    TIGA_PULUH_HARI("30 Hari")
}
