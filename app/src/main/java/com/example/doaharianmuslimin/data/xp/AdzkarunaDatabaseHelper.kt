package com.example.doaharianmuslimin.data.xp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdzkarunaDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "adzkaruna_xp_system.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_ACCOUNTS = "accounts"
        const val TABLE_XP_STATE = "xp_account_state"
        const val TABLE_XP_TRANSACTIONS = "xp_transactions"
        const val TABLE_XP_AUDIT_LOG = "xp_activity_audit_log"
        const val TABLE_DAILY_ACTIVITY = "daily_activity_log"
        const val TABLE_MUROTAL_PROGRESS = "murotal_daily_progress"
        const val TABLE_MUROTAL_SEGMENTS_DAILY = "murotal_segments_daily"
        const val TABLE_QURAN_VERSES_DAILY = "quran_verses_daily"
        const val TABLE_QURAN_VERSES_ALL_TIME = "quran_verses_all_time"
        const val TABLE_QURAN_PAGES_ALL_TIME = "quran_pages_all_time"
        const val TABLE_UNLOCKED_BADGES = "unlocked_badges"
        const val TABLE_STREAK_PROTECTION_USAGE = "streak_protection_usage"
        const val TABLE_IBADAH_REPORTS = "ibadah_reports"
        const val TABLE_DOA_COMPLETED_ALL_TIME = "doa_completed_all_time"
        const val TABLE_HADITS_COMPLETED_ALL_TIME = "hadits_completed_all_time"
        const val TABLE_SIRAH_COMPLETED_ALL_TIME = "sirah_completed_all_time"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ACCOUNTS (
                account_id TEXT PRIMARY KEY,
                display_name TEXT NOT NULL,
                email TEXT,
                auth_provider TEXT NOT NULL,
                is_logged_in INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                last_synced_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_XP_STATE (
                account_id TEXT PRIMARY KEY,
                total_xp INTEGER NOT NULL DEFAULT 0,
                current_streak INTEGER NOT NULL DEFAULT 0,
                longest_streak INTEGER NOT NULL DEFAULT 0,
                total_active_days INTEGER NOT NULL DEFAULT 0,
                last_active_date TEXT,
                last_bridged_date TEXT,
                streak_protection_count INTEGER NOT NULL DEFAULT 0,
                last_protection_milestone_streak INTEGER NOT NULL DEFAULT 0,
                has_recovered_from_break INTEGER NOT NULL DEFAULT 0,
                streak_reminder_enabled INTEGER NOT NULL DEFAULT 1,
                streak_reminder_hour INTEGER NOT NULL DEFAULT 21,
                streak_reminder_minute INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_XP_TRANSACTIONS (
                id TEXT PRIMARY KEY,
                account_id TEXT NOT NULL,
                activity_type TEXT NOT NULL,
                activity_id TEXT NOT NULL DEFAULT '',
                activity_name TEXT NOT NULL,
                xp_amount INTEGER NOT NULL,
                local_date TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                dedup_key TEXT NOT NULL,
                validation_status TEXT NOT NULL DEFAULT 'AUTO_VERIFIED',
                source TEXT NOT NULL DEFAULT 'AUTOMATIC',
                UNIQUE(account_id, dedup_key)
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_xp_tx_acc_date ON $TABLE_XP_TRANSACTIONS(account_id, local_date)")
        db.execSQL("CREATE INDEX idx_xp_tx_acc_time ON $TABLE_XP_TRANSACTIONS(account_id, timestamp DESC)")

        db.execSQL(
            """
            CREATE TABLE $TABLE_XP_AUDIT_LOG (
                id TEXT PRIMARY KEY,
                account_id TEXT NOT NULL,
                activity_type TEXT NOT NULL,
                activity_id TEXT NOT NULL,
                xp_amount INTEGER NOT NULL,
                local_date TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                validation_status TEXT NOT NULL,
                source TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_xp_audit_acc_time ON $TABLE_XP_AUDIT_LOG(account_id, timestamp DESC)")

        db.execSQL(
            """
            CREATE TABLE $TABLE_DAILY_ACTIVITY (
                account_id TEXT NOT NULL,
                local_date TEXT NOT NULL,
                activity_type TEXT NOT NULL,
                count INTEGER NOT NULL DEFAULT 0,
                qualifies_streak INTEGER NOT NULL DEFAULT 1,
                PRIMARY KEY(account_id, local_date, activity_type)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_MUROTAL_PROGRESS (
                account_id TEXT NOT NULL,
                local_date TEXT NOT NULL,
                listened_ms INTEGER NOT NULL DEFAULT 0,
                rewarded INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(account_id, local_date)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_MUROTAL_SEGMENTS_DAILY (
                account_id TEXT NOT NULL,
                local_date TEXT NOT NULL,
                segment_key TEXT NOT NULL,
                PRIMARY KEY(account_id, local_date, segment_key)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_QURAN_VERSES_DAILY (
                account_id TEXT NOT NULL,
                local_date TEXT NOT NULL,
                verse_key TEXT NOT NULL,
                xp_awarded INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(account_id, local_date, verse_key)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_QURAN_VERSES_ALL_TIME (
                account_id TEXT NOT NULL,
                verse_key TEXT NOT NULL,
                first_read_date TEXT NOT NULL,
                PRIMARY KEY(account_id, verse_key)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_QURAN_PAGES_ALL_TIME (
                account_id TEXT NOT NULL,
                page_number INTEGER NOT NULL,
                juz_number INTEGER NOT NULL,
                first_read_date TEXT NOT NULL,
                last_read_date TEXT NOT NULL,
                PRIMARY KEY(account_id, page_number)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_UNLOCKED_BADGES (
                account_id TEXT NOT NULL,
                badge_id TEXT NOT NULL,
                unlocked_at INTEGER NOT NULL,
                unlocked_date TEXT NOT NULL,
                PRIMARY KEY(account_id, badge_id)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_STREAK_PROTECTION_USAGE (
                account_id TEXT NOT NULL,
                protected_date TEXT NOT NULL,
                used_at INTEGER NOT NULL,
                PRIMARY KEY(account_id, protected_date)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_IBADAH_REPORTS (
                account_id TEXT NOT NULL,
                local_date TEXT NOT NULL,
                subuh_on_time INTEGER NOT NULL DEFAULT 0,
                summary_text TEXT NOT NULL,
                note_text TEXT NOT NULL DEFAULT '',
                submitted_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                PRIMARY KEY(account_id, local_date)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_DOA_COMPLETED_ALL_TIME (
                account_id TEXT NOT NULL,
                doa_id INTEGER NOT NULL,
                completion_count INTEGER NOT NULL DEFAULT 1,
                last_completed_date TEXT NOT NULL,
                PRIMARY KEY(account_id, doa_id)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_HADITS_COMPLETED_ALL_TIME (
                account_id TEXT NOT NULL,
                hadits_id INTEGER NOT NULL,
                completion_count INTEGER NOT NULL DEFAULT 1,
                last_completed_date TEXT NOT NULL,
                PRIMARY KEY(account_id, hadits_id)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_SIRAH_COMPLETED_ALL_TIME (
                account_id TEXT NOT NULL,
                sirah_id TEXT NOT NULL,
                completion_count INTEGER NOT NULL DEFAULT 1,
                last_completed_date TEXT NOT NULL,
                PRIMARY KEY(account_id, sirah_id)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Preservasi penuh data pengguna saat migrasi versi skema
        if (oldVersion < 2) {
            safeAddColumn(db, TABLE_XP_TRANSACTIONS, "activity_id", "TEXT NOT NULL DEFAULT ''")
            safeAddColumn(db, TABLE_XP_TRANSACTIONS, "validation_status", "TEXT NOT NULL DEFAULT 'AUTO_VERIFIED'")
            safeAddColumn(db, TABLE_XP_TRANSACTIONS, "source", "TEXT NOT NULL DEFAULT 'AUTOMATIC'")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_XP_AUDIT_LOG (
                    id TEXT PRIMARY KEY,
                    account_id TEXT NOT NULL,
                    activity_type TEXT NOT NULL,
                    activity_id TEXT NOT NULL,
                    xp_amount INTEGER NOT NULL,
                    local_date TEXT NOT NULL,
                    timestamp INTEGER NOT NULL,
                    validation_status TEXT NOT NULL,
                    source TEXT NOT NULL,
                    note TEXT NOT NULL DEFAULT ''
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_xp_audit_acc_time ON $TABLE_XP_AUDIT_LOG(account_id, timestamp DESC)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_MUROTAL_SEGMENTS_DAILY (
                    account_id TEXT NOT NULL,
                    local_date TEXT NOT NULL,
                    segment_key TEXT NOT NULL,
                    PRIMARY KEY(account_id, local_date, segment_key)
                )
                """.trimIndent()
            )
        }
    }

    private fun safeAddColumn(db: SQLiteDatabase, table: String, column: String, definition: String) {
        val existingColumns = mutableSetOf<String>()
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            val nameIdx = c.getColumnIndex("name")
            while (c.moveToNext()) {
                if (nameIdx >= 0) {
                    existingColumns.add(c.getString(nameIdx))
                }
            }
        }
        if (column !in existingColumns) {
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $definition")
        }
    }
}
