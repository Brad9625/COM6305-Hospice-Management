package com.example.hospicemanagement.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "staff_accounts", indices = [Index(value = ["staffIdentifier"], unique = true), Index(value = ["username"], unique = true)])
data class StaffAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val staffIdentifier: String,
    val displayName: String,
    val username: String,
    val passwordSalt: String,
    val passwordHash: String,
    val role: String,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)
