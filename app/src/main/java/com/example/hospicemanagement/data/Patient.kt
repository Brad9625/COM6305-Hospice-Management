package com.example.hospicemanagement.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A fictional patient profile. Room assigns the local record id. */
@Entity(tableName = "patients", indices = [Index(value = ["nhsNumber"], unique = true)])
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val nhsNumber: String,
    val phoneNumber: String,
    @ColumnInfo(defaultValue = "''") val nextOfKinName: String = "",
    @ColumnInfo(defaultValue = "''") val nextOfKinPhone: String = "",
    @ColumnInfo(defaultValue = "''") val referralDate: String = "",
    @ColumnInfo(defaultValue = "''") val admissionDate: String = "",
    @ColumnInfo(defaultValue = "''") val assignedCareTeam: String = ""
)
