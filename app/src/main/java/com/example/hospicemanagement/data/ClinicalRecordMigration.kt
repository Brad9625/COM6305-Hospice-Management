package com.example.hospicemanagement.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Adds patient-linked clinical records while preserving patient and appointment data. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS clinical_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "patientId INTEGER NOT NULL, " +
                "symptoms TEXT NOT NULL, " +
                "observations TEXT NOT NULL, " +
                "careNotes TEXT NOT NULL, " +
                "carePlan TEXT NOT NULL, " +
                "createdByRole TEXT NOT NULL, " +
                "updatedByRole TEXT NOT NULL, " +
                "createdAt INTEGER NOT NULL, " +
                "updatedAt INTEGER NOT NULL, " +
                "FOREIGN KEY(patientId) REFERENCES patients(id) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_clinical_records_patientId ON clinical_records (patientId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_clinical_records_updatedAt ON clinical_records (updatedAt)")
    }
}
