package com.example.hospicemanagement.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(entity = Patient::class, parentColumns = ["id"], childColumns = ["patientId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = StaffAccount::class, parentColumns = ["id"], childColumns = ["assignedStaffAccountId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("patientId"), Index("assignedStaffAccountId")]
)
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: Int,
    val date: String,
    val time: String,
    val reason: String,
    val status: String = "BOOKED",
    val assignedStaffAccountId: Int? = null,
    val completedAt: Long? = null,
    val completedByRole: String? = null
)
