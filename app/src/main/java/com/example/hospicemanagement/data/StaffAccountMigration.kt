package com.example.hospicemanagement.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `staff_accounts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `staffIdentifier` TEXT NOT NULL, `displayName` TEXT NOT NULL, `username` TEXT NOT NULL, `passwordSalt` TEXT NOT NULL, `passwordHash` TEXT NOT NULL, `role` TEXT NOT NULL, `isActive` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_staff_accounts_staffIdentifier` ON `staff_accounts` (`staffIdentifier`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_staff_accounts_username` ON `staff_accounts` (`username`)")
    }
}
