package com.example.hospicemanagement.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds appointment storage while preserving patient records from database version 1. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE IF NOT EXISTS `appointments` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `patientId` INTEGER NOT NULL,
            `date` TEXT NOT NULL,
            `time` TEXT NOT NULL,
            `reason` TEXT NOT NULL,
            `status` TEXT NOT NULL,
            FOREIGN KEY(`patientId`) REFERENCES `patients`(`id`)
                ON UPDATE NO ACTION ON DELETE CASCADE
        )""".trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_appointments_patientId` ON `appointments` (`patientId`)")
    }
}
