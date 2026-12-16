package com.example.hospicemanagement.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private data class ClinicalTextRow(
    val id: Int,
    val symptoms: String,
    val observations: String,
    val careNotes: String,
    val carePlan: String
)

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

/** Encrypts any existing clinical text as part of the Room 3-to-4 transaction. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val rows = mutableListOf<ClinicalTextRow>()
        db.query("SELECT id, symptoms, observations, careNotes, carePlan FROM clinical_records").use { cursor ->
            while (cursor.moveToNext()) {
                rows += ClinicalTextRow(
                    id = cursor.getInt(0),
                    symptoms = cursor.getString(1),
                    observations = cursor.getString(2),
                    careNotes = cursor.getString(3),
                    carePlan = cursor.getString(4)
                )
            }
        }
        rows.forEach { row ->
            db.execSQL(
                "UPDATE clinical_records SET symptoms = ?, observations = ?, careNotes = ?, carePlan = ? WHERE id = ?",
                arrayOf<Any?>(
                    encryptIfNeeded(row.symptoms),
                    encryptIfNeeded(row.observations),
                    encryptIfNeeded(row.careNotes),
                    encryptIfNeeded(row.carePlan),
                    row.id
                )
            )
        }
    }

    private fun encryptIfNeeded(value: String): String =
        if (ClinicalRecordCrypto.isEncrypted(value)) value else ClinicalRecordCrypto.encrypt(value)
}
