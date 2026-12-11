package com.example.hospicemanagement.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clinical_records",
    foreignKeys = [ForeignKey(
        entity = Patient::class,
        parentColumns = ["id"],
        childColumns = ["patientId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("patientId"), Index("updatedAt")]
)
data class ClinicalRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: Int,
    val symptoms: String,
    val observations: String,
    val careNotes: String,
    val carePlan: String,
    val createdByRole: String,
    val updatedByRole: String,
    val createdAt: Long,
    val updatedAt: Long
)
