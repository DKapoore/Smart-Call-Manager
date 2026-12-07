package com.smartcallmanager.app.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object ScmMigrations {
    /**
     * Explicit migration example preserving user rules and voicemail data across schema upgrades.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE forwarding_rules ADD COLUMN lastCarrierMessage TEXT NOT NULL DEFAULT 'Awaiting carrier USSD/IMS confirmation'"
            )
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
}
