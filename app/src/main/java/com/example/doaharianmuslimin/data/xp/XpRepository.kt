package com.example.doaharianmuslimin.data.xp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.doaharianmuslimin.data.KhgtCalendarRepository
import com.example.doaharianmuslimin.data.PreferencesManager
import com.example.doaharianmuslimin.data.QuranRepository
import com.example.doaharianmuslimin.data.model.BadgeCategory
import com.example.doaharianmuslimin.data.model.BadgeDefinition
import com.example.doaharianmuslimin.data.model.BadgeProgressState
import com.example.doaharianmuslimin.data.model.BadgeStatsSnapshot
import com.example.doaharianmuslimin.data.model.KhgtCalendarDay
import com.example.doaharianmuslimin.data.model.UserAccount
import com.example.doaharianmuslimin.data.model.XpAccountStats
import com.example.doaharianmuslimin.data.model.XpActivityCategory
import com.example.doaharianmuslimin.data.model.XpAwardRequest
import com.example.doaharianmuslimin.data.model.XpAwardResult
import com.example.doaharianmuslimin.data.model.XpHistoryPeriodFilter
import com.example.doaharianmuslimin.data.model.XpTransaction
import com.example.doaharianmuslimin.data.model.XpTransactionSource
import com.example.doaharianmuslimin.data.model.XpValidationStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class XpRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val dbHelper = AdzkarunaDatabaseHelper(appContext)
    private val prefs = appContext.getSharedPreferences(PREFS_XP, Context.MODE_PRIVATE)

    private val _stateVersion = MutableStateFlow(0L)
    val stateVersion: StateFlow<Long> = _stateVersion.asStateFlow()

    private val _awardEvents = MutableSharedFlow<XpAwardResult>(extraBufferCapacity = 16)
    val awardEvents: SharedFlow<XpAwardResult> = _awardEvents.asSharedFlow()

    companion object {
        private const val PREFS_XP = "adzkaruna_xp_prefs"
        private const val KEY_ACTIVE_ACCOUNT_ID = "active_account_id"
        private const val KEY_LAST_SIGNED_ACCOUNT_ID = "last_signed_account_id"
        const val GUEST_ACCOUNT_ID = "guest_local"

        const val QURAN_VERSE_XP = 1
        const val QURAN_VERSE_DAILY_CAP_XP = 30
        const val QURAN_PAGE_BONUS_XP = 5
        const val DOA_XP = 3
        const val HADITS_XP = 3
        const val HADITS_DAILY_CAP_COUNT = 5
        const val DZIKIR_PAGI_XP = 5
        const val DZIKIR_PETANG_XP = 5
        const val SIRAH_XP = 5
        const val SIRAH_DAILY_CAP_COUNT = 2
        const val REPORT_IBADAH_XP = 5
        const val MUROTAL_XP = 15
        const val MUROTAL_TARGET_MS = 60L * 60L * 1000L
        const val PUASA_XP = 10

        private val JUZ_PAGE_RANGES: List<IntRange> = listOf(
            1..21, 22..41, 42..61, 62..81, 82..101,
            102..120, 121..141, 142..161, 162..181, 182..200,
            201..221, 222..241, 242..261, 262..281, 282..301,
            302..321, 322..341, 342..361, 362..381, 382..401,
            402..421, 422..441, 442..461, 462..481, 482..501,
            502..521, 522..541, 542..561, 562..581, 582..604
        )

        @Volatile
        private var instance: XpRepository? = null

        fun getInstance(context: Context): XpRepository {
            return instance ?: synchronized(this) {
                instance ?: XpRepository(context.applicationContext).also { instance = it }
            }
        }
    }

    private val lock = Any()
    @Volatile
    private var policyConfig = XpPolicyConfig()
    private val recentAwardTimesByCategory = mutableMapOf<String, ArrayDeque<Long>>()
    private val lastNotifiedLevelByAccount = mutableMapOf<String, Int>()

    fun getPolicyConfig(): XpPolicyConfig = policyConfig

    fun updatePolicyConfig(config: XpPolicyConfig) {
        synchronized(lock) {
            policyConfig = config
        }
    }

    fun getAuditLogCount(): Int {
        return synchronized(lock) {
            singleIntQuery(
                dbHelper.readableDatabase,
                "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_AUDIT_LOG} WHERE account_id = ?",
                arrayOf(getActiveAccountId())
            )
        }
    }

    init {
        synchronized(lock) {
            val db = dbHelper.writableDatabase
            ensureAccountExists(db, GUEST_ACCOUNT_ID, PreferencesManager(appContext).getUserName(), null, "GUEST", false)
            val active = getActiveAccountId()
            ensureAccountRowExists(db, active)
        }
    }

    fun getLocalDateKey(timeMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getDefault()
        return sdf.format(Date(timeMillis))
    }

    fun getActiveAccountId(): String {
        return prefs.getString(KEY_ACTIVE_ACCOUNT_ID, GUEST_ACCOUNT_ID) ?: GUEST_ACCOUNT_ID
    }

    fun getLastSignedInAccount(): UserAccount? {
        val lastId = prefs.getString(KEY_LAST_SIGNED_ACCOUNT_ID, null) ?: return null
        if (lastId == GUEST_ACCOUNT_ID) return null
        return synchronized(lock) {
            readAccount(dbHelper.readableDatabase, lastId)
        }
    }

    // ==================== MANAJEMEN AKUN & SINKRONISASI ====================

    fun getActiveAccount(): UserAccount {
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            val activeId = getActiveAccountId()
            readAccount(db, activeId) ?: run {
                ensureAccountExists(db, GUEST_ACCOUNT_ID, PreferencesManager(appContext).getUserName(), null, "GUEST", false)
                readAccount(db, GUEST_ACCOUNT_ID)!!
            }
        }
    }

    fun signInWithAccount(email: String, displayName: String): UserAccount {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val cleanName = displayName.trim().ifBlank { normalizedEmail.substringBefore("@").ifBlank { "Hamba Allah" } }
        val targetAccountId = "acct_$normalizedEmail"

        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            db.beginTransaction()
            try {
                val now = System.currentTimeMillis()
                val existing = readAccount(db, targetAccountId)
                if (existing == null) {
                    ensureAccountExists(db, targetAccountId, cleanName, normalizedEmail, "ACCOUNT", true)
                    // Sinkronkan progres dari akun tamu yang belum pernah masuk ke akun baru ini
                    mergeAccountData(db, sourceAccountId = GUEST_ACCOUNT_ID, targetAccountId = targetAccountId)
                } else {
                    val cv = ContentValues().apply {
                        put("display_name", cleanName)
                        put("email", normalizedEmail)
                        put("is_logged_in", 1)
                        put("last_synced_at", now)
                    }
                    db.update(AdzkarunaDatabaseHelper.TABLE_ACCOUNTS, cv, "account_id = ?", arrayOf(targetAccountId))
                    ensureXpStateExists(db, targetAccountId)
                    // Sinkronkan aktivitas baru dari sesi tamu ke akun ini tanpa duplikasi (dedup_key)
                    mergeAccountData(db, sourceAccountId = GUEST_ACCOUNT_ID, targetAccountId = targetAccountId)
                }

                prefs.edit()
                    .putString(KEY_ACTIVE_ACCOUNT_ID, targetAccountId)
                    .putString(KEY_LAST_SIGNED_ACCOUNT_ID, targetAccountId)
                    .apply()
                PreferencesManager(appContext).setUserName(cleanName)

                db.setTransactionSuccessful()
                _stateVersion.value++
                readAccount(db, targetAccountId)!!
            } finally {
                db.endTransaction()
            }
        }
    }

    fun updateActiveAccountName(newName: String) {
        val clean = newName.trim().ifBlank { "Hamba Allah" }
        synchronized(lock) {
            val db = dbHelper.writableDatabase
            val activeId = getActiveAccountId()
            val cv = ContentValues().apply {
                put("display_name", clean)
                put("last_synced_at", System.currentTimeMillis())
            }
            db.update(AdzkarunaDatabaseHelper.TABLE_ACCOUNTS, cv, "account_id = ?", arrayOf(activeId))
            PreferencesManager(appContext).setUserName(clean)
            _stateVersion.value++
        }
    }

    /**
     * Logout akun tanpa menghapus XP, riwayat transaksi, streak, atau badge yang tersimpan di database.
     * XP akun tetap tersimpan dan otomatis aktif kembali saat pengguna login lagi.
     */
    fun logoutAccount(): UserAccount {
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            val currentId = getActiveAccountId()
            if (currentId != GUEST_ACCOUNT_ID) {
                val cv = ContentValues().apply {
                    put("is_logged_in", 0)
                    put("last_synced_at", System.currentTimeMillis())
                }
                db.update(AdzkarunaDatabaseHelper.TABLE_ACCOUNTS, cv, "account_id = ?", arrayOf(currentId))
                prefs.edit().putString(KEY_LAST_SIGNED_ACCOUNT_ID, currentId).apply()
            }
            prefs.edit().putString(KEY_ACTIVE_ACCOUNT_ID, GUEST_ACCOUNT_ID).apply()
            ensureAccountRowExists(db, GUEST_ACCOUNT_ID)
            val guest = readAccount(db, GUEST_ACCOUNT_ID)!!
            PreferencesManager(appContext).setUserName(guest.displayName)
            _stateVersion.value++
            guest
        }
    }

    fun syncAccountNow(): UserAccount {
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            val activeId = getActiveAccountId()
            val cv = ContentValues().apply {
                put("last_synced_at", System.currentTimeMillis())
            }
            db.update(AdzkarunaDatabaseHelper.TABLE_ACCOUNTS, cv, "account_id = ?", arrayOf(activeId))
            _stateVersion.value++
            readAccount(db, activeId) ?: getActiveAccount()
        }
    }

    // ==================== 10 AKTIVITAS RESMI PENGHASIL XP (HYBRID ENGINE) ====================

    /**
     * A. Membaca Doa (Automatic XP): +3 XP per doa selesai, 1x per doa per hari lokal.
     */
    fun recordDoaCompleted(doaId: Int, doaTitle: String, nowMillis: Long = System.currentTimeMillis()): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return awardXP(
            request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.MEMBACA_DOA,
                activityId = doaId.toString(),
                activityName = doaTitle,
                activityDate = localDate,
                validationStatus = XpValidationStatus.AUTO_VERIFIED,
                source = XpTransactionSource.AUTOMATIC,
                dedupKey = "doa_${doaId}_$localDate"
            ),
            nowMillis = nowMillis,
            alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
        ) { db, _ ->
            db.execSQL(
                """
                INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_DOA_COMPLETED_ALL_TIME}(account_id, doa_id, completion_count, last_completed_date)
                VALUES(?, ?, 1, ?)
                ON CONFLICT(account_id, doa_id) DO UPDATE SET
                    completion_count = completion_count + 1,
                    last_completed_date = excluded.last_completed_date
                """.trimIndent(),
                arrayOf<Any>(accountId, doaId, localDate)
            )
        }
    }

    /**
     * B1. Membaca Al-Qur'an (per ayat, Automatic XP): +1 XP/ayat, maks 30 XP/hari, ayat sama 1x/hari.
     */
    fun recordQuranVerseRead(
        verseKey: String,
        surahName: String,
        ayahNumber: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            ensureAccountRowExists(db, accountId)

            if (hasQuranVerseToday(db, accountId, localDate, verseKey)) {
                logAuditLocked(
                    db = db,
                    accountId = accountId,
                    category = XpActivityCategory.MEMBACA_QURAN,
                    activityId = verseKey,
                    xpAmount = 0,
                    localDate = localDate,
                    timestamp = nowMillis,
                    validationStatus = XpValidationStatus.REJECTED.code,
                    source = XpTransactionSource.AUTOMATIC.code,
                    note = "DUPLICATE_QURAN_VERSE"
                )
                return@synchronized emptyResult(db, accountId, "Aktivitas ini sudah tercatat sebelumnya.")
            }

            val dailyVerseXp = getDailyCategoryXp(db, accountId, localDate, XpActivityCategory.MEMBACA_QURAN, "quran_verse_")
            val withinVerseCap = dailyVerseXp < policyConfig.quranVerseDailyCapXp
            val request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.MEMBACA_QURAN,
                activityId = verseKey,
                activityName = "Ayat $surahName : $ayahNumber",
                activityDate = localDate,
                validationStatus = if (withinVerseCap) XpValidationStatus.AUTO_VERIFIED else XpValidationStatus.CAPPED,
                source = XpTransactionSource.AUTOMATIC,
                dedupKey = "quran_verse_${verseKey}_$localDate",
                dailyCountKey = XpPolicyConfig.SUBTYPE_QURAN_VERSE
            )

            awardXPLocked(
                db = db,
                request = request,
                nowMillis = nowMillis,
                subType = XpPolicyConfig.SUBTYPE_QURAN_VERSE,
                overrideZeroByCategoryCap = !withinVerseCap,
                alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya.",
                cappedMessage = "Batas harian 30 XP ayat telah tercapai (bacaan tetap tercatat)."
            ) { txDb, grantedXp ->
                txDb.execSQL(
                    """
                    INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_DAILY}(account_id, local_date, verse_key, xp_awarded)
                    VALUES(?, ?, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(accountId, localDate, verseKey, grantedXp)
                )
                txDb.execSQL(
                    """
                    INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_ALL_TIME}(account_id, verse_key, first_read_date)
                    VALUES(?, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(accountId, verseKey, localDate)
                )
            }
        }
    }

    /**
     * B2. Menyelesaikan satu halaman Al-Qur'an (Automatic XP): bonus +5 XP, 1x per halaman per hari.
     */
    fun recordQuranPageCompleted(
        pageNumber: Int,
        surahName: String,
        verseKeysOnPage: List<String> = emptyList(),
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val safePage = pageNumber.coerceIn(1, 604)
        val localDate = getLocalDateKey(nowMillis)
        val juzNumber = QuranRepository.getJuzForPage(safePage)
        val accountId = getActiveAccountId()

        return awardXP(
            request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.MEMBACA_QURAN,
                activityId = "page_$safePage",
                activityName = "Selesai Halaman $safePage ($surahName)",
                activityDate = localDate,
                validationStatus = XpValidationStatus.AUTO_VERIFIED,
                source = XpTransactionSource.AUTOMATIC,
                dedupKey = "quran_page_${safePage}_$localDate"
            ),
            nowMillis = nowMillis,
            subType = XpPolicyConfig.SUBTYPE_QURAN_PAGE,
            alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
        ) { db, _ ->
            db.execSQL(
                """
                INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_QURAN_PAGES_ALL_TIME}(account_id, page_number, juz_number, first_read_date, last_read_date)
                VALUES(?, ?, ?, ?, ?)
                ON CONFLICT(account_id, page_number) DO UPDATE SET last_read_date = excluded.last_read_date
                """.trimIndent(),
                arrayOf<Any>(accountId, safePage, juzNumber, localDate, localDate)
            )
            for (vKey in verseKeysOnPage) {
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_ALL_TIME}(account_id, verse_key, first_read_date)
                    VALUES(?, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(accountId, vKey, localDate)
                )
            }
        }
    }

    /**
     * C. Mendengarkan Murotal dengan deduplikasi segmen audio agar pengulangan bagian audio
     * yang sama berulang-ulang tidak dihitung sebagai durasi tambahan.
     */
    fun recordMurotalSegmentPlayback(
        surahNumber: Int,
        surahName: String,
        positionMs: Long,
        deltaMs: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        if (deltaMs <= 0L || positionMs < 0L) {
            return synchronized(lock) { emptyResult(dbHelper.readableDatabase, getActiveAccountId(), "") }
        }
        val safeDelta = deltaMs.coerceAtMost(10_000L)
        val localDate = getLocalDateKey(nowMillis)
        val endSec = (positionMs / 1000L).coerceAtLeast(0L)
        val startSec = ((positionMs - safeDelta).coerceAtLeast(0L) / 1000L).coerceAtMost(endSec)

        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            val accountId = getActiveAccountId()
            ensureAccountRowExists(db, accountId)

            var newlyCoveredSeconds = 0
            for (sec in startSec..endSec) {
                val segKey = "${surahNumber}_$sec"
                val cvSeg = ContentValues().apply {
                    put("account_id", accountId)
                    put("local_date", localDate)
                    put("segment_key", segKey)
                }
                val rowId = db.insertWithOnConflict(
                    AdzkarunaDatabaseHelper.TABLE_MUROTAL_SEGMENTS_DAILY,
                    null,
                    cvSeg,
                    SQLiteDatabase.CONFLICT_IGNORE
                )
                if (rowId != -1L) {
                    newlyCoveredSeconds++
                }
            }

            if (newlyCoveredSeconds == 0) {
                // Bagian audio yang sama sudah didengarkan hari ini -> tidak menambah durasi duplikat
                return@synchronized emptyResult(db, accountId, "")
            }

            recordMurotalPlaybackDeltaLocked(db, accountId, localDate, safeDelta, surahName, nowMillis)
        }
    }

    /**
     * C. Mendengarkan Murotal (Automatic XP): +15 XP setelah durasi putar sebenarnya >= 60 menit dalam satu hari lokal.
     */
    fun recordMurotalPlaybackDelta(
        deltaMs: Long,
        surahName: String,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        if (deltaMs <= 0L) {
            return synchronized(lock) {
                val db = dbHelper.readableDatabase
                emptyResult(db, getActiveAccountId(), "")
            }
        }
        val safeDelta = deltaMs.coerceAtMost(10_000L)
        val localDate = getLocalDateKey(nowMillis)
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            val accountId = getActiveAccountId()
            ensureAccountRowExists(db, accountId)
            recordMurotalPlaybackDeltaLocked(db, accountId, localDate, safeDelta, surahName, nowMillis)
        }
    }

    private fun recordMurotalPlaybackDeltaLocked(
        db: SQLiteDatabase,
        accountId: String,
        localDate: String,
        safeDelta: Long,
        surahName: String,
        nowMillis: Long
    ): XpAwardResult {
        var currentMs = 0L
        var alreadyRewarded = false
        db.rawQuery(
            "SELECT listened_ms, rewarded FROM ${AdzkarunaDatabaseHelper.TABLE_MUROTAL_PROGRESS} WHERE account_id = ? AND local_date = ?",
            arrayOf(accountId, localDate)
        ).use { c ->
            if (c.moveToFirst()) {
                currentMs = c.getLong(0)
                alreadyRewarded = c.getInt(1) == 1
            }
        }

        val updatedMs = currentMs + safeDelta
        db.execSQL(
            """
            INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_MUROTAL_PROGRESS}(account_id, local_date, listened_ms, rewarded, updated_at)
            VALUES(?, ?, ?, ?, ?)
            ON CONFLICT(account_id, local_date) DO UPDATE SET
                listened_ms = excluded.listened_ms,
                updated_at = excluded.updated_at
            """.trimIndent(),
            arrayOf<Any>(accountId, localDate, updatedMs, if (alreadyRewarded) 1 else 0, nowMillis)
        )

        if (!alreadyRewarded && updatedMs >= MUROTAL_TARGET_MS) {
            val res = awardXPLocked(
                db = db,
                request = XpAwardRequest(
                    userId = accountId,
                    activityType = XpActivityCategory.MENDENGARKAN_MUROTAL,
                    activityId = "murotal_60m",
                    activityName = "Murotal 60 Menit ($surahName)",
                    activityDate = localDate,
                    validationStatus = XpValidationStatus.AUTO_VERIFIED,
                    source = XpTransactionSource.AUTOMATIC,
                    dedupKey = "murotal_60m_$localDate"
                ),
                nowMillis = nowMillis,
                alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
            ) { txDb, _ ->
                txDb.execSQL(
                    "UPDATE ${AdzkarunaDatabaseHelper.TABLE_MUROTAL_PROGRESS} SET rewarded = 1 WHERE account_id = ? AND local_date = ?",
                    arrayOf<Any>(accountId, localDate)
                )
            }
            return res
        } else {
            _stateVersion.value++
            return emptyResult(db, accountId, "")
        }
    }

    /**
     * D. Membaca Hadits (Automatic XP): +3 XP per hadits selesai, maks 5 hadits/hari, hadits sama 1x/hari.
     */
    fun recordHaditsCompleted(
        haditsId: Int,
        haditsTitle: String,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            ensureAccountRowExists(db, accountId)

            val dedupKey = "hadits_${haditsId}_$localDate"
            if (hasTransactionByDedup(db, accountId, dedupKey)) {
                return@synchronized emptyResult(db, accountId, "Aktivitas ini sudah tercatat sebelumnya.")
            }

            val countToday = getDailyActivityCount(db, accountId, localDate, XpActivityCategory.MEMBACA_HADITS.name)
            val withinCap = countToday < policyConfig.haditsDailyCapCount

            awardXPLocked(
                db = db,
                request = XpAwardRequest(
                    userId = accountId,
                    activityType = XpActivityCategory.MEMBACA_HADITS,
                    activityId = haditsId.toString(),
                    activityName = haditsTitle,
                    activityDate = localDate,
                    validationStatus = if (withinCap) XpValidationStatus.AUTO_VERIFIED else XpValidationStatus.CAPPED,
                    source = XpTransactionSource.AUTOMATIC,
                    dedupKey = dedupKey
                ),
                nowMillis = nowMillis,
                overrideZeroByCategoryCap = !withinCap,
                alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya.",
                cappedMessage = "Batas 5 hadits ber-XP hari ini telah tercapai (bacaan tetap tercatat)."
            ) { txDb, _ ->
                txDb.execSQL(
                    """
                    INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_HADITS_COMPLETED_ALL_TIME}(account_id, hadits_id, completion_count, last_completed_date)
                    VALUES(?, ?, 1, ?)
                    ON CONFLICT(account_id, hadits_id) DO UPDATE SET
                        completion_count = completion_count + 1,
                        last_completed_date = excluded.last_completed_date
                    """.trimIndent(),
                    arrayOf<Any>(accountId, haditsId, localDate)
                )
            }
        }
    }

    /**
     * E. Dzikir Pagi (Automatic XP via Scroll-to-Complete): +5 XP setelah seluruh rangkaian selesai, maks 1x/hari.
     */
    fun recordDzikirPagiCompleted(nowMillis: Long = System.currentTimeMillis()): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return awardXP(
            request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.DZIKIR_PAGI,
                activityId = "dzikir_pagi_session",
                activityName = "Menyelesaikan Rangkaian Dzikir Pagi",
                activityDate = localDate,
                validationStatus = XpValidationStatus.AUTO_VERIFIED,
                source = XpTransactionSource.AUTOMATIC,
                dedupKey = "dzikir_pagi_$localDate"
            ),
            nowMillis = nowMillis,
            alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
        )
    }

    /**
     * F. Dzikir Petang (Automatic XP via Scroll-to-Complete): +5 XP setelah seluruh rangkaian selesai, maks 1x/hari.
     */
    fun recordDzikirPetangCompleted(nowMillis: Long = System.currentTimeMillis()): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return awardXP(
            request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.DZIKIR_PETANG,
                activityId = "dzikir_petang_session",
                activityName = "Menyelesaikan Rangkaian Dzikir Petang",
                activityDate = localDate,
                validationStatus = XpValidationStatus.AUTO_VERIFIED,
                source = XpTransactionSource.AUTOMATIC,
                dedupKey = "dzikir_petang_$localDate"
            ),
            nowMillis = nowMillis,
            alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
        )
    }

    /**
     * G. Membaca Sirah Nabawiyah (Automatic XP): +5 XP per materi selesai, maks 2 materi/hari, materi sama 1x/hari.
     */
    fun recordSirahCompleted(
        sirahId: String,
        sirahTitle: String,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            ensureAccountRowExists(db, accountId)

            val dedupKey = "sirah_${sirahId}_$localDate"
            if (hasTransactionByDedup(db, accountId, dedupKey)) {
                return@synchronized emptyResult(db, accountId, "Aktivitas ini sudah tercatat sebelumnya.")
            }

            val countToday = getDailyActivityCount(db, accountId, localDate, XpActivityCategory.MEMBACA_SIRAH.name)
            val withinCap = countToday < policyConfig.sirahDailyCapCount

            awardXPLocked(
                db = db,
                request = XpAwardRequest(
                    userId = accountId,
                    activityType = XpActivityCategory.MEMBACA_SIRAH,
                    activityId = sirahId,
                    activityName = sirahTitle,
                    activityDate = localDate,
                    validationStatus = if (withinCap) XpValidationStatus.AUTO_VERIFIED else XpValidationStatus.CAPPED,
                    source = XpTransactionSource.AUTOMATIC,
                    dedupKey = dedupKey
                ),
                nowMillis = nowMillis,
                overrideZeroByCategoryCap = !withinCap,
                alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya.",
                cappedMessage = "Batas 2 materi sirah ber-XP hari ini telah tercapai (bacaan tetap tercatat)."
            ) { txDb, _ ->
                txDb.execSQL(
                    """
                    INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_SIRAH_COMPLETED_ALL_TIME}(account_id, sirah_id, completion_count, last_completed_date)
                    VALUES(?, ?, 1, ?)
                    ON CONFLICT(account_id, sirah_id) DO UPDATE SET
                        completion_count = completion_count + 1,
                        last_completed_date = excluded.last_completed_date
                    """.trimIndent(),
                    arrayOf<Any>(accountId, sirahId, localDate)
                )
            }
        }
    }

    /**
     * H. Report Ibadah (Self-Report XP): +5 XP saat laporan berhasil disimpan pertama kali pada hari lokal.
     * Edit laporan tidak memberikan XP tambahan.
     */
    fun submitIbadahReport(
        subuhOnTime: Boolean,
        summaryText: String,
        noteText: String,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val accountId = getActiveAccountId()
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            ensureAccountRowExists(db, accountId)

            val alreadySubmitted = hasIbadahReportForDate(db, accountId, localDate)
            db.execSQL(
                """
                INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS}(account_id, local_date, subuh_on_time, summary_text, note_text, submitted_at, updated_at)
                VALUES(?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(account_id, local_date) DO UPDATE SET
                    subuh_on_time = excluded.subuh_on_time,
                    summary_text = excluded.summary_text,
                    note_text = excluded.note_text,
                    updated_at = excluded.updated_at
                """.trimIndent(),
                arrayOf<Any>(accountId, localDate, if (subuhOnTime) 1 else 0, summaryText, noteText, nowMillis, nowMillis)
            )

            if (alreadySubmitted) {
                evaluateBadges(db, accountId, localDate, nowMillis)
                _stateVersion.value++
                return@synchronized emptyResult(db, accountId, "Laporan ibadah diperbarui. Aktivitas ini sudah tercatat sebelumnya.")
            }

            awardXPLocked(
                db = db,
                request = XpAwardRequest(
                    userId = accountId,
                    activityType = XpActivityCategory.REPORT_IBADAH,
                    activityId = "report_ibadah_$localDate",
                    activityName = "Mengirim Report Ibadah Harian",
                    activityDate = localDate,
                    validationStatus = XpValidationStatus.SELF_REPORT,
                    source = XpTransactionSource.SELF_REPORT,
                    dedupKey = "report_ibadah_$localDate"
                ),
                nowMillis = nowMillis,
                alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
            )
        }
    }

    fun isIbadahReportSubmittedToday(localDate: String = getLocalDateKey()): Boolean {
        return synchronized(lock) {
            hasIbadahReportForDate(dbHelper.readableDatabase, getActiveAccountId(), localDate)
        }
    }

    fun getTodayIbadahReportNote(localDate: String = getLocalDateKey()): String {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            db.rawQuery(
                "SELECT note_text FROM ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS} WHERE account_id = ? AND local_date = ?",
                arrayOf(getActiveAccountId(), localDate)
            ).use { c ->
                if (c.moveToFirst()) c.getString(0) ?: "" else ""
            }
        }
    }

    /**
     * I. Puasa Ramadhan: +10 XP, maks 1 reward puasa per hari, hanya aktif saat periode Ramadhan.
     */
    fun recordPuasaRamadhan(
        calendarDay: KhgtCalendarDay? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val resolvedDay = calendarDay ?: resolveKhgtDay(localDate)
        if (resolvedDay == null || resolvedDay.hijriMonth != 9) {
            return synchronized(lock) {
                emptyResult(
                    dbHelper.readableDatabase,
                    getActiveAccountId(),
                    "Puasa Ramadhan hanya aktif selama periode bulan Ramadhan."
                )
            }
        }

        val accountId = getActiveAccountId()
        // Shared fasting dedupKey across Ramadhan, Ayamul Bidh, and Senin-Kamis so only 1 fasting reward is granted per day
        return awardXP(
            request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.PUASA_RAMADHAN,
                activityId = "puasa_ramadhan_$localDate",
                activityName = "Melaporkan Puasa Ramadhan (${resolvedDay.hijriFormatted})",
                activityDate = localDate,
                validationStatus = XpValidationStatus.SELF_REPORT,
                source = XpTransactionSource.SELF_REPORT,
                dedupKey = "puasa_daily_$localDate"
            ),
            nowMillis = nowMillis,
            alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
        )
    }

    /**
     * J. Puasa Ayamul Bidh dan Senin Kamis: +10 XP, maks 1 reward puasa per hari,
     * divalidasi dengan kalender Hijriah & hari lokal yang berlaku.
     */
    fun recordPuasaSunnah(
        requestedType: String,
        calendarDay: KhgtCalendarDay? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): XpAwardResult {
        val localDate = getLocalDateKey(nowMillis)
        val resolvedDay = calendarDay ?: resolveKhgtDay(localDate)
        if (resolvedDay == null) {
            return synchronized(lock) {
                emptyResult(dbHelper.readableDatabase, getActiveAccountId(), "Data kalender tanggal ini belum tersedia.")
            }
        }

        val isEidOrTasyrik = (resolvedDay.hijriMonth == 10 && resolvedDay.hijriDay == 1) ||
            (resolvedDay.hijriMonth == 12 && resolvedDay.hijriDay in 10..13)
        if (isEidOrTasyrik || resolvedDay.hijriMonth == 9) {
            return synchronized(lock) {
                emptyResult(
                    dbHelper.readableDatabase,
                    getActiveAccountId(),
                    if (resolvedDay.hijriMonth == 9) "Gunakan kategori Puasa Ramadhan selama bulan Ramadhan."
                    else "Tanggal ini termasuk hari terlarang berpuasa menurut kalender."
                )
            }
        }

        val wantsAyyamulBidh = requestedType.contains("Ayyamul", ignoreCase = true) ||
            requestedType.contains("Ayamul", ignoreCase = true)
        val wantsSeninKamis = requestedType.contains("Senin", ignoreCase = true) ||
            requestedType.contains("Kamis", ignoreCase = true)

        val isValidDate = when {
            wantsAyyamulBidh -> resolvedDay.isAyyamulBidh
            wantsSeninKamis -> resolvedDay.isSeninKamis
            else -> false
        }

        if (!isValidDate) {
            return synchronized(lock) {
                emptyResult(
                    dbHelper.readableDatabase,
                    getActiveAccountId(),
                    if (wantsAyyamulBidh) "Tanggal hari ini (${resolvedDay.hijriFormatted}) bukan jadwal Puasa Ayamul Bidh (13-15 Hijriah)."
                    else "Hari ini bukan jadwal Puasa Senin-Kamis."
                )
            }
        }

        val label = if (wantsAyyamulBidh) {
            "Melaporkan Puasa Ayamul Bidh (${resolvedDay.hijriFormatted})"
        } else {
            val dayLabel = if (resolvedDay.dayOfWeek == Calendar.MONDAY) "Senin" else "Kamis"
            "Melaporkan Puasa $dayLabel"
        }

        val accountId = getActiveAccountId()
        return awardXP(
            request = XpAwardRequest(
                userId = accountId,
                activityType = XpActivityCategory.PUASA_SUNNAH,
                activityId = if (wantsAyyamulBidh) "ayyamul_bidh_$localDate" else "senin_kamis_$localDate",
                activityName = label,
                activityDate = localDate,
                validationStatus = XpValidationStatus.SELF_REPORT,
                source = XpTransactionSource.SELF_REPORT,
                dedupKey = "puasa_daily_$localDate"
            ),
            nowMillis = nowMillis,
            alreadyClaimedMessage = "Aktivitas ini sudah tercatat sebelumnya."
        )
    }

    fun resolveKhgtDay(localDate: String): KhgtCalendarDay? {
        val year = localDate.substringBefore("-").toIntOrNull()
            ?: Calendar.getInstance().get(Calendar.YEAR)
        return KhgtCalendarRepository.generateComputedKhgtYear(year).find { it.dateKey == localDate }
    }

    // ==================== STREAK REMINDER & EVALUATION ====================

    fun evaluateStreakForCurrentDate(nowMillis: Long = System.currentTimeMillis()): XpAccountStats {
        val localDate = getLocalDateKey(nowMillis)
        synchronized(lock) {
            val db = dbHelper.writableDatabase
            val accountId = getActiveAccountId()
            ensureAccountRowExists(db, accountId)

            val snapshot = readStreakSnapshot(db, accountId)
            val eval = StreakCalculator.evaluateForDate(snapshot, localDate)
            if (eval.state != snapshot || eval.newlyProtectedDates.isNotEmpty()) {
                db.beginTransaction()
                try {
                    saveStreakSnapshot(db, accountId, eval.state, nowMillis)
                    for (pDate in eval.newlyProtectedDates) {
                        db.execSQL(
                            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_STREAK_PROTECTION_USAGE}(account_id, protected_date, used_at) VALUES(?, ?, ?)",
                            arrayOf<Any>(accountId, pDate, nowMillis)
                        )
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            }
            return buildAccountStatsLocked(db, accountId, localDate)
        }
    }

    fun setStreakReminderEnabled(enabled: Boolean) {
        synchronized(lock) {
            val db = dbHelper.writableDatabase
            val accountId = getActiveAccountId()
            ensureAccountRowExists(db, accountId)
            val cv = ContentValues().apply {
                put("streak_reminder_enabled", if (enabled) 1 else 0)
                put("updated_at", System.currentTimeMillis())
            }
            db.update(AdzkarunaDatabaseHelper.TABLE_XP_STATE, cv, "account_id = ?", arrayOf(accountId))
            _stateVersion.value++
        }
    }

    fun setStreakReminderTime(hour: Int, minute: Int) {
        synchronized(lock) {
            val db = dbHelper.writableDatabase
            val accountId = getActiveAccountId()
            ensureAccountRowExists(db, accountId)
            val cv = ContentValues().apply {
                put("streak_reminder_hour", hour.coerceIn(0, 23))
                put("streak_reminder_minute", minute.coerceIn(0, 59))
                put("updated_at", System.currentTimeMillis())
            }
            db.update(AdzkarunaDatabaseHelper.TABLE_XP_STATE, cv, "account_id = ?", arrayOf(accountId))
            _stateVersion.value++
        }
    }

    fun isStreakActiveOnDate(localDate: String = getLocalDateKey()): Boolean {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            hasQualifyingActivityOnDate(db, accountId, localDate)
        }
    }

    // ==================== QUERY STATS, BADGES, HISTORY ====================

    fun getAccountStats(nowMillis: Long = System.currentTimeMillis()): XpAccountStats {
        val localDate = getLocalDateKey(nowMillis)
        return evaluateStreakForCurrentDate(nowMillis).also {
            // already evaluated & built for localDate
        }
    }

    fun getBadgeStates(nowMillis: Long = System.currentTimeMillis()): List<BadgeProgressState> {
        val localDate = getLocalDateKey(nowMillis)
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            val accountId = getActiveAccountId()
            ensureAccountRowExists(db, accountId)
            evaluateBadges(db, accountId, localDate, nowMillis)
            readBadgeProgressStatesLocked(db, accountId)
        }
    }

    fun getXpHistory(
        categoryFilter: XpActivityCategory? = null,
        periodFilter: XpHistoryPeriodFilter = XpHistoryPeriodFilter.SEMUA,
        nowMillis: Long = System.currentTimeMillis()
    ): List<XpTransaction> {
        val today = getLocalDateKey(nowMillis)
        val minDate: String? = when (periodFilter) {
            XpHistoryPeriodFilter.SEMUA -> null
            XpHistoryPeriodFilter.HARI_INI -> today
            XpHistoryPeriodFilter.TUJUH_HARI -> StreakCalculator.addDays(today, -6)
            XpHistoryPeriodFilter.TIGA_PULUH_HARI -> StreakCalculator.addDays(today, -29)
        }

        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            val args = mutableListOf(accountId)
            val where = StringBuilder("account_id = ?")
            if (categoryFilter != null) {
                where.append(" AND activity_type = ?")
                args.add(categoryFilter.name)
            }
            if (minDate != null) {
                where.append(" AND local_date >= ?")
                args.add(minDate)
            }

            val list = mutableListOf<XpTransaction>()
            db.rawQuery(
                "SELECT id, account_id, activity_type, activity_id, activity_name, xp_amount, local_date, timestamp, dedup_key, validation_status, source FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE $where ORDER BY timestamp DESC LIMIT 300",
                args.toTypedArray()
            ).use { c ->
                while (c.moveToNext()) {
                    val catName = c.getString(2)
                    val category = try {
                        XpActivityCategory.valueOf(catName)
                    } catch (_: Exception) {
                        continue
                    }
                    list.add(
                        XpTransaction(
                            id = c.getString(0),
                            accountId = c.getString(1),
                            category = category,
                            activityId = c.getString(3) ?: "",
                            activityName = c.getString(4),
                            xpAmount = c.getInt(5),
                            localDate = c.getString(6),
                            timestamp = c.getLong(7),
                            dedupKey = c.getString(8),
                            validationStatus = c.getString(9) ?: XpValidationStatus.AUTO_VERIFIED.code,
                            source = c.getString(10) ?: XpTransactionSource.AUTOMATIC.code
                        )
                    )
                }
            }
            list
        }
    }

    fun getTodayCompletedDoaIds(localDate: String = getLocalDateKey()): Set<Int> {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            val result = mutableSetOf<Int>()
            db.rawQuery(
                "SELECT dedup_key FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND activity_type = ? AND local_date = ?",
                arrayOf(accountId, XpActivityCategory.MEMBACA_DOA.name, localDate)
            ).use { c ->
                while (c.moveToNext()) {
                    val key = c.getString(0) // doa_{id}_{date}
                    val id = key.removePrefix("doa_").substringBefore("_").toIntOrNull()
                    if (id != null) result.add(id)
                }
            }
            result
        }
    }

    fun getTodayCompletedHaditsIds(localDate: String = getLocalDateKey()): Set<Int> {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            val result = mutableSetOf<Int>()
            db.rawQuery(
                "SELECT dedup_key FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND activity_type = ? AND local_date = ?",
                arrayOf(accountId, XpActivityCategory.MEMBACA_HADITS.name, localDate)
            ).use { c ->
                while (c.moveToNext()) {
                    val key = c.getString(0) // hadits_{id}_{date}
                    val id = key.removePrefix("hadits_").substringBefore("_").toIntOrNull()
                    if (id != null) result.add(id)
                }
            }
            result
        }
    }

    fun getCompletedSirahIds(): Set<String> {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            val result = mutableSetOf<String>()
            db.rawQuery(
                "SELECT sirah_id FROM ${AdzkarunaDatabaseHelper.TABLE_SIRAH_COMPLETED_ALL_TIME} WHERE account_id = ?",
                arrayOf(accountId)
            ).use { c ->
                while (c.moveToNext()) {
                    result.add(c.getString(0))
                }
            }
            result
        }
    }

    fun getTodaySirahCompletedIds(localDate: String = getLocalDateKey()): Set<String> {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            val result = mutableSetOf<String>()
            db.rawQuery(
                "SELECT dedup_key FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND activity_type = ? AND local_date = ?",
                arrayOf(accountId, XpActivityCategory.MEMBACA_SIRAH.name, localDate)
            ).use { c ->
                while (c.moveToNext()) {
                    val key = c.getString(0) // sirah_{id}_{date}
                    val id = key.removePrefix("sirah_").substringSuffixDate(localDate)
                    if (id.isNotBlank()) result.add(id)
                }
            }
            result
        }
    }

    private fun String.substringSuffixDate(localDate: String): String {
        val suffix = "_$localDate"
        return if (endsWith(suffix)) removeSuffix(suffix) else this
    }

    fun isDzikirPagiDoneToday(localDate: String = getLocalDateKey()): Boolean {
        return synchronized(lock) {
            hasTransactionByDedup(dbHelper.readableDatabase, getActiveAccountId(), "dzikir_pagi_$localDate")
        }
    }

    fun isDzikirPetangDoneToday(localDate: String = getLocalDateKey()): Boolean {
        return synchronized(lock) {
            hasTransactionByDedup(dbHelper.readableDatabase, getActiveAccountId(), "dzikir_petang_$localDate")
        }
    }

    fun getTodayQuranVerseXp(localDate: String = getLocalDateKey()): Int {
        return synchronized(lock) {
            getDailyCategoryXp(dbHelper.readableDatabase, getActiveAccountId(), localDate, XpActivityCategory.MEMBACA_QURAN, "quran_verse_")
        }
    }

    fun isQuranPageCompletedToday(pageNumber: Int, localDate: String = getLocalDateKey()): Boolean {
        return synchronized(lock) {
            hasTransactionByDedup(dbHelper.readableDatabase, getActiveAccountId(), "quran_page_${pageNumber}_$localDate")
        }
    }

    fun getTodayReadQuranVerseKeys(localDate: String = getLocalDateKey()): Set<String> {
        return synchronized(lock) {
            val db = dbHelper.readableDatabase
            val accountId = getActiveAccountId()
            val result = mutableSetOf<String>()
            db.rawQuery(
                "SELECT verse_key FROM ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_DAILY} WHERE account_id = ? AND local_date = ?",
                arrayOf(accountId, localDate)
            ).use { c ->
                while (c.moveToNext()) result.add(c.getString(0))
            }
            result
        }
    }

    // ==================== CENTRALIZED XP TRANSACTION ENGINE ====================

    /**
     * Mesin transaksi XP terpusat Adzkaruna.
     *
     * Seluruh aktivitas otomatis maupun self-report wajib masuk melalui fungsi ini:
     * 1. Validasi identitas akun & status aktivitas.
     * 2. Nominal XP diambil langsung dari [policyConfig] (bukan dari payload UI/client).
     * 3. Idempotency check (dedup_key unik per akun).
     * 4. Rate limiter anti-burst + batas XP harian global ([XpPolicyConfig.dailyGlobalXpCap]).
     * 5. Transaksi SQLite atomik (riwayat XP, audit log, streak, level 1–1000, dan badge).
     */
    fun awardXP(
        request: XpAwardRequest,
        nowMillis: Long = System.currentTimeMillis(),
        subType: String? = null,
        overrideZeroByCategoryCap: Boolean = false,
        alreadyClaimedMessage: String = "Aktivitas ini sudah tercatat sebelumnya.",
        cappedMessage: String = "Aktivitas tercatat. Batas perolehan XP harian telah tercapai.",
        onExtraWrites: (SQLiteDatabase, Int) -> Unit = { _, _ -> }
    ): XpAwardResult {
        return synchronized(lock) {
            val db = dbHelper.writableDatabase
            awardXPLocked(
                db = db,
                request = request,
                nowMillis = nowMillis,
                subType = subType,
                overrideZeroByCategoryCap = overrideZeroByCategoryCap,
                alreadyClaimedMessage = alreadyClaimedMessage,
                cappedMessage = cappedMessage,
                onExtraWrites = onExtraWrites
            )
        }
    }

    private fun awardXPLocked(
        db: SQLiteDatabase,
        request: XpAwardRequest,
        nowMillis: Long,
        subType: String? = null,
        overrideZeroByCategoryCap: Boolean = false,
        alreadyClaimedMessage: String = "Aktivitas ini sudah tercatat sebelumnya.",
        cappedMessage: String = "Aktivitas tercatat. Batas perolehan XP harian telah tercapai.",
        onExtraWrites: (SQLiteDatabase, Int) -> Unit = { _, _ -> }
    ): XpAwardResult {
        val accountId = request.userId.ifBlank { getActiveAccountId() }
        ensureAccountRowExists(db, accountId)

        if (request.validationStatus == XpValidationStatus.REJECTED) {
            logAuditLocked(
                db = db,
                accountId = accountId,
                category = request.activityType,
                activityId = request.activityId,
                xpAmount = 0,
                localDate = request.activityDate,
                timestamp = nowMillis,
                validationStatus = XpValidationStatus.REJECTED.code,
                source = request.source.code,
                note = "VALIDATION_REJECTED"
            )
            return emptyResult(db, accountId, "Aktivitas belum memenuhi syarat validasi XP.")
        }

        if (hasTransactionByDedup(db, accountId, request.dedupKey)) {
            logAuditLocked(
                db = db,
                accountId = accountId,
                category = request.activityType,
                activityId = request.activityId,
                xpAmount = 0,
                localDate = request.activityDate,
                timestamp = nowMillis,
                validationStatus = "DUPLICATE_BLOCKED",
                source = request.source.code,
                note = request.dedupKey
            )
            return emptyResult(db, accountId, alreadyClaimedMessage)
        }

        // Rate limiting anti-abuse berbasis jendela waktu nyata per akun + kategori
        val isRateLimited = isBurstRateLimitedLocked(accountId, request.activityType)
        val todayXpTotal = sumXpSince(db, accountId, request.activityDate, exact = true)
        val hitsGlobalDailyCap = !request.bypassDailyGlobalCap && todayXpTotal >= policyConfig.dailyGlobalXpCap

        val officialUnitXp = policyConfig.officialXpFor(request.activityType, subType)
        val effectiveXp = when {
            overrideZeroByCategoryCap || hitsGlobalDailyCap || isRateLimited -> 0
            else -> officialUnitXp.coerceAtMost((policyConfig.dailyGlobalXpCap - todayXpTotal.toInt()).coerceAtLeast(0))
        }

        val effectiveStatus = when {
            effectiveXp > 0 -> request.validationStatus.code
            isRateLimited -> "RATE_LIMITED"
            else -> XpValidationStatus.CAPPED.code
        }

        val messageWhenZero = when {
            isRateLimited -> "Aktivitas tercatat. Pemberian XP dijeda sementara untuk mencegah pengulangan terlalu cepat."
            else -> cappedMessage
        }

        return executeXpOrActivity(
            db = db,
            accountId = accountId,
            category = request.activityType,
            activityId = request.activityId,
            activityName = request.activityName,
            xpAmount = effectiveXp,
            localDate = request.activityDate,
            timestamp = nowMillis,
            dedupKey = request.dedupKey,
            dailyCountKey = request.dailyCountKey,
            validationStatus = effectiveStatus,
            source = request.source.code,
            messageWhenNoXp = messageWhenZero,
            onExtraWrites = onExtraWrites
        )
    }

    private fun isBurstRateLimitedLocked(accountId: String, category: XpActivityCategory): Boolean {
        val burstLimit = when (category) {
            XpActivityCategory.MEMBACA_DOA -> policyConfig.maxDoaBurstInWindow
            XpActivityCategory.MEMBACA_QURAN -> policyConfig.maxQuranVerseBurstInWindow
            XpActivityCategory.MEMBACA_HADITS -> policyConfig.haditsDailyCapCount
            XpActivityCategory.MEMBACA_SIRAH -> policyConfig.sirahDailyCapCount
            else -> return false // Kategori lain sudah memiliki unique lock 1x/hari
        }
        val key = "${accountId}_${category.name}"
        val queue = recentAwardTimesByCategory.getOrPut(key) { ArrayDeque() }
        val wallNow = System.currentTimeMillis()
        while (queue.isNotEmpty() && (wallNow - queue.first()) > policyConfig.burstWindowMs) {
            queue.removeFirst()
        }
        if (queue.size >= burstLimit) {
            return true
        }
        queue.addLast(wallNow)
        return false
    }

    private fun logAuditLocked(
        db: SQLiteDatabase,
        accountId: String,
        category: XpActivityCategory,
        activityId: String,
        xpAmount: Int,
        localDate: String,
        timestamp: Long,
        validationStatus: String,
        source: String,
        note: String = ""
    ) {
        val cv = ContentValues().apply {
            put("id", UUID.randomUUID().toString())
            put("account_id", accountId)
            put("activity_type", category.name)
            put("activity_id", activityId)
            put("xp_amount", xpAmount)
            put("local_date", localDate)
            put("timestamp", timestamp)
            put("validation_status", validationStatus)
            put("source", source)
            put("note", note)
        }
        db.insert(AdzkarunaDatabaseHelper.TABLE_XP_AUDIT_LOG, null, cv)
    }

    private inline fun executeXpOrActivity(
        db: SQLiteDatabase,
        accountId: String,
        category: XpActivityCategory,
        activityId: String,
        activityName: String,
        xpAmount: Int,
        localDate: String,
        timestamp: Long,
        dedupKey: String,
        dailyCountKey: String,
        validationStatus: String,
        source: String,
        messageWhenNoXp: String,
        onExtraWrites: (SQLiteDatabase, Int) -> Unit = { _, _ -> }
    ): XpAwardResult {
        db.beginTransaction()
        try {
            val prevTotalXp = readTotalXp(db, accountId)
            val prevLevel = LevelCalculator.calculateLevel(prevTotalXp)

            val txId = UUID.randomUUID().toString()
            val alreadyInTx = hasTransactionByDedup(db, accountId, dedupKey)
            val grantedXp = if (alreadyInTx) 0 else xpAmount.coerceAtLeast(0)

            if (!alreadyInTx) {
                val cv = ContentValues().apply {
                    put("id", txId)
                    put("account_id", accountId)
                    put("activity_type", category.name)
                    put("activity_id", activityId)
                    put("activity_name", activityName)
                    put("xp_amount", grantedXp)
                    put("local_date", localDate)
                    put("timestamp", timestamp)
                    put("dedup_key", dedupKey)
                    put("validation_status", validationStatus)
                    put("source", source)
                }
                val inserted = db.insertWithOnConflict(
                    AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS,
                    null,
                    cv,
                    SQLiteDatabase.CONFLICT_IGNORE
                )
                if (inserted == -1L) {
                    db.setTransactionSuccessful()
                    return emptyResult(db, accountId, "Aktivitas ini sudah tercatat sebelumnya.")
                }
                logAuditLocked(
                    db = db,
                    accountId = accountId,
                    category = category,
                    activityId = activityId,
                    xpAmount = grantedXp,
                    localDate = localDate,
                    timestamp = timestamp,
                    validationStatus = validationStatus,
                    source = source,
                    note = dedupKey
                )
            } else {
                db.setTransactionSuccessful()
                return emptyResult(db, accountId, "Aktivitas ini sudah tercatat sebelumnya.")
            }

            // Extra repository state writes (e.g., all-time counters)
            onExtraWrites(db, grantedXp)

            // Daily activity log & Streak evaluation
            val alreadyActiveToday = hasQualifyingActivityOnDate(db, accountId, localDate)
            db.execSQL(
                """
                INSERT INTO ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY}(account_id, local_date, activity_type, count, qualifies_streak)
                VALUES(?, ?, ?, 1, 1)
                ON CONFLICT(account_id, local_date, activity_type) DO UPDATE SET count = count + 1
                """.trimIndent(),
                arrayOf<Any>(accountId, localDate, dailyCountKey)
            )

            val streakSnap = readStreakSnapshot(db, accountId)
            val streakEval = StreakCalculator.recordQualifyingActivity(
                snapshot = streakSnap,
                todayDate = localDate,
                alreadyActiveOnTodayDate = alreadyActiveToday
            )
            saveStreakSnapshot(db, accountId, streakEval.state, timestamp)
            for (pDate in streakEval.newlyProtectedDates) {
                db.execSQL(
                    "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_STREAK_PROTECTION_USAGE}(account_id, protected_date, used_at) VALUES(?, ?, ?)",
                    arrayOf<Any>(accountId, pDate, timestamp)
                )
            }

            val newTotalXp = prevTotalXp + grantedXp
            db.execSQL(
                "UPDATE ${AdzkarunaDatabaseHelper.TABLE_XP_STATE} SET total_xp = ?, updated_at = ? WHERE account_id = ?",
                arrayOf<Any>(newTotalXp, timestamp, accountId)
            )

            val newBadges = evaluateBadges(db, accountId, localDate, timestamp)

            db.setTransactionSuccessful()
            _stateVersion.value++

            val newLevel = LevelCalculator.calculateLevel(newTotalXp)
            val alreadyNotifiedLevel = lastNotifiedLevelByAccount[accountId] ?: prevLevel
            val levelIncreased = newLevel > prevLevel && newLevel > alreadyNotifiedLevel
            if (levelIncreased) {
                lastNotifiedLevelByAccount[accountId] = newLevel
            }
            val msg = when {
                levelIncreased -> "MasyaAllah! Kamu berhasil naik ke Level $newLevel!"
                newBadges.isNotEmpty() -> "Achievement terbuka! Kamu mendapatkan badge baru."
                grantedXp > 0 -> "Aktivitas tercatat dengan baik."
                else -> messageWhenNoXp
            }
            val result = XpAwardResult(
                awarded = grantedXp > 0,
                xpGained = grantedXp,
                newTotalXp = newTotalXp,
                previousLevel = prevLevel,
                newLevel = newLevel,
                leveledUp = levelIncreased,
                newlyUnlockedBadges = newBadges,
                message = msg
            )
            // Silent XP tracking: hanya pancarkan event UI untuk Level Up atau Badge terbuka
            if (result.leveledUp || result.newlyUnlockedBadges.isNotEmpty()) {
                _awardEvents.tryEmit(result)
            }
            return result
        } finally {
            db.endTransaction()
        }
    }

    // ==================== DATABASE HELPERS ====================

    private fun ensureAccountRowExists(db: SQLiteDatabase, accountId: String) {
        val exists = readAccount(db, accountId) != null
        if (!exists) {
            ensureAccountExists(
                db,
                accountId,
                PreferencesManager(appContext).getUserName(),
                null,
                if (accountId == GUEST_ACCOUNT_ID) "GUEST" else "ACCOUNT",
                accountId != GUEST_ACCOUNT_ID
            )
        } else {
            ensureXpStateExists(db, accountId)
        }
    }

    private fun ensureAccountExists(
        db: SQLiteDatabase,
        accountId: String,
        displayName: String,
        email: String?,
        authProvider: String,
        isLoggedIn: Boolean
    ) {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("account_id", accountId)
            put("display_name", displayName)
            put("email", email)
            put("auth_provider", authProvider)
            put("is_logged_in", if (isLoggedIn) 1 else 0)
            put("created_at", now)
            put("last_synced_at", now)
        }
        db.insertWithOnConflict(AdzkarunaDatabaseHelper.TABLE_ACCOUNTS, null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        ensureXpStateExists(db, accountId)
    }

    private fun ensureXpStateExists(db: SQLiteDatabase, accountId: String) {
        val now = System.currentTimeMillis()
        db.execSQL(
            """
            INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_XP_STATE}(
                account_id, total_xp, current_streak, longest_streak, total_active_days,
                streak_protection_count, last_protection_milestone_streak, has_recovered_from_break,
                streak_reminder_enabled, streak_reminder_hour, streak_reminder_minute, updated_at
            ) VALUES(?, 0, 0, 0, 0, 0, 0, 0, 1, 21, 0, ?)
            """.trimIndent(),
            arrayOf<Any>(accountId, now)
        )
    }

    private fun mergeAccountData(db: SQLiteDatabase, sourceAccountId: String, targetAccountId: String) {
        if (sourceAccountId == targetAccountId) return
        // Copy transactions from source that do not collide on dedup_key
        db.rawQuery(
            "SELECT activity_type, activity_id, activity_name, xp_amount, local_date, timestamp, dedup_key, validation_status, source FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ?",
            arrayOf(sourceAccountId)
        ).use { c ->
            while (c.moveToNext()) {
                val cv = ContentValues().apply {
                    put("id", UUID.randomUUID().toString())
                    put("account_id", targetAccountId)
                    put("activity_type", c.getString(0))
                    put("activity_id", c.getString(1) ?: "")
                    put("activity_name", c.getString(2))
                    put("xp_amount", c.getInt(3))
                    put("local_date", c.getString(4))
                    put("timestamp", c.getLong(5))
                    put("dedup_key", c.getString(6))
                    put("validation_status", c.getString(7) ?: XpValidationStatus.AUTO_VERIFIED.code)
                    put("source", c.getString(8) ?: XpTransactionSource.AUTOMATIC.code)
                }
                db.insertWithOnConflict(AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS, null, cv, SQLiteDatabase.CONFLICT_IGNORE)
            }
        }

        // Recalculate total_xp from transactions for targetAccountId
        var sumXp = 0L
        db.rawQuery(
            "SELECT COALESCE(SUM(xp_amount), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ?",
            arrayOf(targetAccountId)
        ).use { c ->
            if (c.moveToFirst()) sumXp = c.getLong(0)
        }
        db.execSQL(
            "UPDATE ${AdzkarunaDatabaseHelper.TABLE_XP_STATE} SET total_xp = ? WHERE account_id = ?",
            arrayOf<Any>(sumXp, targetAccountId)
        )

        // Merge streak if target had 0 active days
        val targetSnap = readStreakSnapshot(db, targetAccountId)
        val sourceSnap = readStreakSnapshot(db, sourceAccountId)
        if (targetSnap.totalActiveDays == 0 && sourceSnap.totalActiveDays > 0) {
            saveStreakSnapshot(db, targetAccountId, sourceSnap, System.currentTimeMillis())
        }

        // Merge secondary tables
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY}(account_id, local_date, activity_type, count, qualifies_streak) SELECT ?, local_date, activity_type, count, qualifies_streak FROM ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_ALL_TIME}(account_id, verse_key, first_read_date) SELECT ?, verse_key, first_read_date FROM ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_ALL_TIME} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_QURAN_PAGES_ALL_TIME}(account_id, page_number, juz_number, first_read_date, last_read_date) SELECT ?, page_number, juz_number, first_read_date, last_read_date FROM ${AdzkarunaDatabaseHelper.TABLE_QURAN_PAGES_ALL_TIME} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_DOA_COMPLETED_ALL_TIME}(account_id, doa_id, completion_count, last_completed_date) SELECT ?, doa_id, completion_count, last_completed_date FROM ${AdzkarunaDatabaseHelper.TABLE_DOA_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_HADITS_COMPLETED_ALL_TIME}(account_id, hadits_id, completion_count, last_completed_date) SELECT ?, hadits_id, completion_count, last_completed_date FROM ${AdzkarunaDatabaseHelper.TABLE_HADITS_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_SIRAH_COMPLETED_ALL_TIME}(account_id, sirah_id, completion_count, last_completed_date) SELECT ?, sirah_id, completion_count, last_completed_date FROM ${AdzkarunaDatabaseHelper.TABLE_SIRAH_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS}(account_id, local_date, subuh_on_time, summary_text, note_text, submitted_at, updated_at) SELECT ?, local_date, subuh_on_time, summary_text, note_text, submitted_at, updated_at FROM ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
        db.execSQL(
            "INSERT OR IGNORE INTO ${AdzkarunaDatabaseHelper.TABLE_UNLOCKED_BADGES}(account_id, badge_id, unlocked_at, unlocked_date) SELECT ?, badge_id, unlocked_at, unlocked_date FROM ${AdzkarunaDatabaseHelper.TABLE_UNLOCKED_BADGES} WHERE account_id = ?",
            arrayOf<Any>(targetAccountId, sourceAccountId)
        )
    }

    private fun readAccount(db: SQLiteDatabase, accountId: String): UserAccount? {
        db.rawQuery(
            "SELECT account_id, display_name, email, auth_provider, is_logged_in, created_at, last_synced_at FROM ${AdzkarunaDatabaseHelper.TABLE_ACCOUNTS} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            if (!c.moveToFirst()) return null
            return UserAccount(
                accountId = c.getString(0),
                displayName = c.getString(1),
                email = c.getString(2),
                authProvider = c.getString(3),
                isLoggedIn = c.getInt(4) == 1,
                createdAt = c.getLong(5),
                lastSyncedAt = c.getLong(6)
            )
        }
    }

    private fun readTotalXp(db: SQLiteDatabase, accountId: String): Long {
        db.rawQuery(
            "SELECT total_xp FROM ${AdzkarunaDatabaseHelper.TABLE_XP_STATE} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    private fun readStreakSnapshot(db: SQLiteDatabase, accountId: String): StreakStateSnapshot {
        db.rawQuery(
            """
            SELECT current_streak, longest_streak, total_active_days, last_active_date, last_bridged_date,
                   streak_protection_count, last_protection_milestone_streak, has_recovered_from_break
            FROM ${AdzkarunaDatabaseHelper.TABLE_XP_STATE}
            WHERE account_id = ?
            """.trimIndent(),
            arrayOf(accountId)
        ).use { c ->
            if (!c.moveToFirst()) return StreakStateSnapshot()
            return StreakStateSnapshot(
                currentStreak = c.getInt(0),
                longestStreak = c.getInt(1),
                totalActiveDays = c.getInt(2),
                lastActiveDate = c.getString(3),
                lastBridgedDate = c.getString(4),
                streakProtectionCount = c.getInt(5),
                lastProtectionMilestoneStreak = c.getInt(6),
                hasRecoveredFromBreak = c.getInt(7) == 1
            )
        }
    }

    private fun saveStreakSnapshot(db: SQLiteDatabase, accountId: String, snap: StreakStateSnapshot, updatedAt: Long) {
        val cv = ContentValues().apply {
            put("current_streak", snap.currentStreak)
            put("longest_streak", snap.longestStreak)
            put("total_active_days", snap.totalActiveDays)
            put("last_active_date", snap.lastActiveDate)
            put("last_bridged_date", snap.lastBridgedDate)
            put("streak_protection_count", snap.streakProtectionCount)
            put("last_protection_milestone_streak", snap.lastProtectionMilestoneStreak)
            put("has_recovered_from_break", if (snap.hasRecoveredFromBreak) 1 else 0)
            put("updated_at", updatedAt)
        }
        db.update(AdzkarunaDatabaseHelper.TABLE_XP_STATE, cv, "account_id = ?", arrayOf(accountId))
    }

    private fun hasTransactionByDedup(db: SQLiteDatabase, accountId: String, dedupKey: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND dedup_key = ? LIMIT 1",
            arrayOf(accountId, dedupKey)
        ).use { c ->
            return c.moveToFirst()
        }
    }

    private fun hasQuranVerseToday(db: SQLiteDatabase, accountId: String, localDate: String, verseKey: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_DAILY} WHERE account_id = ? AND local_date = ? AND verse_key = ? LIMIT 1",
            arrayOf(accountId, localDate, verseKey)
        ).use { c ->
            return c.moveToFirst()
        }
    }

    private fun hasIbadahReportForDate(db: SQLiteDatabase, accountId: String, localDate: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS} WHERE account_id = ? AND local_date = ? LIMIT 1",
            arrayOf(accountId, localDate)
        ).use { c ->
            return c.moveToFirst()
        }
    }

    private fun hasQualifyingActivityOnDate(db: SQLiteDatabase, accountId: String, localDate: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY} WHERE account_id = ? AND local_date = ? AND qualifies_streak = 1 LIMIT 1",
            arrayOf(accountId, localDate)
        ).use { c ->
            return c.moveToFirst()
        }
    }

    private fun getDailyActivityCount(db: SQLiteDatabase, accountId: String, localDate: String, activityKey: String): Int {
        db.rawQuery(
            "SELECT count FROM ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY} WHERE account_id = ? AND local_date = ? AND activity_type = ?",
            arrayOf(accountId, localDate, activityKey)
        ).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun getDailyCategoryXp(
        db: SQLiteDatabase,
        accountId: String,
        localDate: String,
        category: XpActivityCategory,
        dedupPrefix: String
    ): Int {
        db.rawQuery(
            "SELECT COALESCE(SUM(xp_amount), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND local_date = ? AND activity_type = ? AND dedup_key LIKE ?",
            arrayOf(accountId, localDate, category.name, "$dedupPrefix%")
        ).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun emptyResult(db: SQLiteDatabase, accountId: String, message: String): XpAwardResult {
        val total = readTotalXp(db, accountId)
        val lvl = LevelCalculator.calculateLevel(total)
        return XpAwardResult(
            awarded = false,
            xpGained = 0,
            newTotalXp = total,
            previousLevel = lvl,
            newLevel = lvl,
            leveledUp = false,
            newlyUnlockedBadges = emptyList(),
            message = message
        )
    }

    private fun buildAccountStatsLocked(db: SQLiteDatabase, accountId: String, localDate: String): XpAccountStats {
        val account = readAccount(db, accountId)
            ?: UserAccount(accountId, "Hamba Allah", null, "GUEST", false, 0L, 0L)
        val totalXp = readTotalXp(db, accountId)
        val levelProgress = LevelCalculator.calculateXPProgress(totalXp)
        val streakSnap = readStreakSnapshot(db, accountId)

        var reminderEnabled = true
        var reminderHour = 21
        var reminderMinute = 0
        db.rawQuery(
            "SELECT streak_reminder_enabled, streak_reminder_hour, streak_reminder_minute FROM ${AdzkarunaDatabaseHelper.TABLE_XP_STATE} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            if (c.moveToFirst()) {
                reminderEnabled = c.getInt(0) == 1
                reminderHour = c.getInt(1)
                reminderMinute = c.getInt(2)
            }
        }

        val weekStart = StreakCalculator.addDays(localDate, -6)
        val monthPrefix = localDate.substring(0, 7) // yyyy-MM

        val todayXp = sumXpSince(db, accountId, localDate, exact = true)
        val weekXp = sumXpSince(db, accountId, weekStart, exact = false)
        val monthXp = sumXpByMonthPrefix(db, accountId, monthPrefix)

        var totalActivities = 0
        db.rawQuery(
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            if (c.moveToFirst()) totalActivities = c.getInt(0)
        }

        val activeDates = mutableSetOf<String>()
        db.rawQuery(
            "SELECT DISTINCT local_date FROM ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY} WHERE account_id = ? AND local_date LIKE ?",
            arrayOf(accountId, "$monthPrefix%")
        ).use { c ->
            while (c.moveToNext()) activeDates.add(c.getString(0))
        }

        val protectedDates = mutableSetOf<String>()
        db.rawQuery(
            "SELECT protected_date FROM ${AdzkarunaDatabaseHelper.TABLE_STREAK_PROTECTION_USAGE} WHERE account_id = ? AND protected_date LIKE ?",
            arrayOf(accountId, "$monthPrefix%")
        ).use { c ->
            while (c.moveToNext()) protectedDates.add(c.getString(0))
        }

        var murotalMs = 0L
        var murotalRewarded = false
        db.rawQuery(
            "SELECT listened_ms, rewarded FROM ${AdzkarunaDatabaseHelper.TABLE_MUROTAL_PROGRESS} WHERE account_id = ? AND local_date = ?",
            arrayOf(accountId, localDate)
        ).use { c ->
            if (c.moveToFirst()) {
                murotalMs = c.getLong(0)
                murotalRewarded = c.getInt(1) == 1
            }
        }

        return XpAccountStats(
            account = account,
            levelProgress = levelProgress,
            todayXp = todayXp,
            weekXp = weekXp,
            monthXp = monthXp,
            totalActivitiesCount = totalActivities,
            currentStreak = streakSnap.currentStreak,
            longestStreak = streakSnap.longestStreak,
            totalActiveDays = streakSnap.totalActiveDays,
            isTodayStreakActive = hasQualifyingActivityOnDate(db, accountId, localDate),
            streakProtectionCount = streakSnap.streakProtectionCount,
            maxStreakProtection = StreakCalculator.MAX_STREAK_PROTECTION,
            streakReminderEnabled = reminderEnabled,
            streakReminderHour = reminderHour,
            streakReminderMinute = reminderMinute,
            activeDatesInCurrentMonth = activeDates,
            protectedDatesInCurrentMonth = protectedDates,
            murotalListenedMinutesToday = (murotalMs / 60_000L).toInt().coerceIn(0, 60),
            murotalTargetMinutes = 60,
            murotalRewardedToday = murotalRewarded
        )
    }

    private fun sumXpSince(db: SQLiteDatabase, accountId: String, dateKey: String, exact: Boolean): Long {
        val op = if (exact) "=" else ">="
        db.rawQuery(
            "SELECT COALESCE(SUM(xp_amount), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND local_date $op ?",
            arrayOf(accountId, dateKey)
        ).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    private fun sumXpByMonthPrefix(db: SQLiteDatabase, accountId: String, monthPrefix: String): Long {
        db.rawQuery(
            "SELECT COALESCE(SUM(xp_amount), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND local_date LIKE ?",
            arrayOf(accountId, "$monthPrefix%")
        ).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    // ==================== BADGE EVALUATION ====================

    private fun computeBadgeSnapshotLocked(db: SQLiteDatabase, accountId: String): BadgeStatsSnapshot {
        val totalXp = readTotalXp(db, accountId)
        val streakSnap = readStreakSnapshot(db, accountId)

        val subuhDays = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS} WHERE account_id = ? AND subuh_on_time = 1",
            arrayOf(accountId)
        )
        val reportDays = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_IBADAH_REPORTS} WHERE account_id = ?",
            arrayOf(accountId)
        )
        val puasaDays = singleIntQuery(
            db,
            "SELECT COUNT(DISTINCT local_date) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND (activity_type = ? OR activity_type = ?)",
            arrayOf(accountId, XpActivityCategory.PUASA_RAMADHAN.name, XpActivityCategory.PUASA_SUNNAH.name)
        )

        val totalAyatRead = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_QURAN_VERSES_ALL_TIME} WHERE account_id = ?",
            arrayOf(accountId)
        )
        val quranActiveDays = singleIntQuery(
            db,
            "SELECT COUNT(DISTINCT local_date) FROM ${AdzkarunaDatabaseHelper.TABLE_DAILY_ACTIVITY} WHERE account_id = ? AND (activity_type = ? OR activity_type = ?)",
            arrayOf(accountId, "QURAN_VERSE", XpActivityCategory.MEMBACA_QURAN.name)
        )

        val readPages = mutableSetOf<Int>()
        db.rawQuery(
            "SELECT page_number FROM ${AdzkarunaDatabaseHelper.TABLE_QURAN_PAGES_ALL_TIME} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            while (c.moveToNext()) readPages.add(c.getInt(0))
        }

        var completedJuzCount = 0
        var isJuz1Completed = false
        JUZ_PAGE_RANGES.forEachIndexed { idx, range ->
            if (range.all { it in readPages }) {
                completedJuzCount++
                if (idx == 0) isJuz1Completed = true
            }
        }

        val totalDzikirPagi = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND activity_type = ?",
            arrayOf(accountId, XpActivityCategory.DZIKIR_PAGI.name)
        )
        val totalDzikirPetang = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND activity_type = ?",
            arrayOf(accountId, XpActivityCategory.DZIKIR_PETANG.name)
        )
        val totalBothDzikirDays = singleIntQuery(
            db,
            """
            SELECT COUNT(*) FROM (
                SELECT local_date FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS}
                WHERE account_id = ? AND activity_type = ?
                INTERSECT
                SELECT local_date FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS}
                WHERE account_id = ? AND activity_type = ?
            )
            """.trimIndent(),
            arrayOf(accountId, XpActivityCategory.DZIKIR_PAGI.name, accountId, XpActivityCategory.DZIKIR_PETANG.name)
        )

        val uniqueDoaCompleted = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_DOA_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf(accountId)
        )
        val totalDoaCompleted = singleIntQuery(
            db,
            "SELECT COALESCE(SUM(completion_count), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_DOA_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf(accountId)
        )
        val totalHaditsCompleted = singleIntQuery(
            db,
            "SELECT COALESCE(SUM(completion_count), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_HADITS_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf(accountId)
        )
        val totalSirahCompleted = singleIntQuery(
            db,
            "SELECT COALESCE(SUM(completion_count), 0) FROM ${AdzkarunaDatabaseHelper.TABLE_SIRAH_COMPLETED_ALL_TIME} WHERE account_id = ?",
            arrayOf(accountId)
        )
        val totalMurotalCompleted = singleIntQuery(
            db,
            "SELECT COUNT(*) FROM ${AdzkarunaDatabaseHelper.TABLE_XP_TRANSACTIONS} WHERE account_id = ? AND activity_type = ?",
            arrayOf(accountId, XpActivityCategory.MENDENGARKAN_MUROTAL.name)
        )

        return BadgeStatsSnapshot(
            totalXp = totalXp,
            longestStreak = streakSnap.longestStreak,
            totalActiveDays = streakSnap.totalActiveDays,
            hasRecoveredFromBreak = streakSnap.hasRecoveredFromBreak,
            subuhOnTimeDays = subuhDays,
            reportIbadahDays = reportDays,
            puasaDays = puasaDays,
            totalAyatRead = totalAyatRead,
            quranActiveDays = quranActiveDays,
            completedJuzCount = completedJuzCount,
            isJuz1Completed = isJuz1Completed,
            totalDzikirSessions = totalDzikirPagi + totalDzikirPetang,
            totalDzikirPagi = totalDzikirPagi,
            totalDzikirPetang = totalDzikirPetang,
            totalBothDzikirDays = totalBothDzikirDays,
            uniqueDoaCompleted = uniqueDoaCompleted,
            totalDoaCompleted = totalDoaCompleted,
            totalHaditsCompleted = totalHaditsCompleted,
            totalSirahCompleted = totalSirahCompleted,
            totalMurotalCompleted = totalMurotalCompleted
        )
    }

    private fun evaluateBadges(
        db: SQLiteDatabase,
        accountId: String,
        localDate: String,
        nowMillis: Long
    ): List<BadgeDefinition> {
        val snapshot = computeBadgeSnapshotLocked(db, accountId)
        val unlockedIds = mutableSetOf<String>()
        db.rawQuery(
            "SELECT badge_id FROM ${AdzkarunaDatabaseHelper.TABLE_UNLOCKED_BADGES} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            while (c.moveToNext()) unlockedIds.add(c.getString(0))
        }

        val newlyUnlocked = mutableListOf<BadgeDefinition>()
        for (badge in BadgeDefinitions.allBadges) {
            if (badge.id in unlockedIds) continue
            val progress = BadgeDefinitions.currentProgressFor(badge.id, snapshot)
            if (progress >= badge.targetProgress) {
                val cv = ContentValues().apply {
                    put("account_id", accountId)
                    put("badge_id", badge.id)
                    put("unlocked_at", nowMillis)
                    put("unlocked_date", localDate)
                }
                val res = db.insertWithOnConflict(
                    AdzkarunaDatabaseHelper.TABLE_UNLOCKED_BADGES,
                    null,
                    cv,
                    SQLiteDatabase.CONFLICT_IGNORE
                )
                if (res != -1L) {
                    newlyUnlocked.add(badge)
                }
            }
        }
        return newlyUnlocked
    }

    private fun readBadgeProgressStatesLocked(db: SQLiteDatabase, accountId: String): List<BadgeProgressState> {
        val snapshot = computeBadgeSnapshotLocked(db, accountId)
        val unlockedMap = mutableMapOf<String, Pair<Long, String>>()
        db.rawQuery(
            "SELECT badge_id, unlocked_at, unlocked_date FROM ${AdzkarunaDatabaseHelper.TABLE_UNLOCKED_BADGES} WHERE account_id = ?",
            arrayOf(accountId)
        ).use { c ->
            while (c.moveToNext()) {
                unlockedMap[c.getString(0)] = c.getLong(1) to c.getString(2)
            }
        }

        return BadgeDefinitions.allBadges.map { def ->
            val unlocked = unlockedMap[def.id]
            val progress = BadgeDefinitions.currentProgressFor(def.id, snapshot)
                .coerceAtMost(def.targetProgress)
            BadgeProgressState(
                definition = def,
                currentProgress = if (unlocked != null) def.targetProgress else progress,
                isUnlocked = unlocked != null,
                unlockedAt = unlocked?.first,
                unlockedDate = unlocked?.second
            )
        }
    }

    private fun singleIntQuery(db: SQLiteDatabase, sql: String, args: Array<String>): Int {
        db.rawQuery(sql, args).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }
}
