package com.example.hospicemanagement.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE `appointments_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `patientId` INTEGER NOT NULL, `date` TEXT NOT NULL, `time` TEXT NOT NULL, `reason` TEXT NOT NULL, `status` TEXT NOT NULL, `assignedStaffAccountId` INTEGER, `completedAt` INTEGER, `completedByRole` TEXT, FOREIGN KEY(`patientId`) REFERENCES `patients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`assignedStaffAccountId`) REFERENCES `staff_accounts`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL)")
        db.execSQL("INSERT INTO `appointments_new` (`id`, `patientId`, `date`, `time`, `reason`, `status`) SELECT `id`, `patientId`, `date`, `time`, `reason`, `status` FROM `appointments`")
        db.execSQL("DROP TABLE `appointments`")
        db.execSQL("ALTER TABLE `appointments_new` RENAME TO `appointments`")
        db.execSQL("CREATE INDEX `index_appointments_patientId` ON `appointments` (`patientId`)")
        db.execSQL("CREATE INDEX `index_appointments_assignedStaffAccountId` ON `appointments` (`assignedStaffAccountId`)")
    }
}
