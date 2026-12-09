package com.example.hospicemanagement.util

/** Offline sample accounts for synthetic coursework data only; not production authentication. */
object OfflineSampleAuth {
    fun login(username: String, password: String): UserRole? {
        val name = username.trim()
        return when {
            name.equals("admin", ignoreCase = true) && password == "Admin123!" -> UserRole.ADMIN
            name.equals("reception", ignoreCase = true) && password == "Reception123!" -> UserRole.RECEPTIONIST
            name.equals("doctor", ignoreCase = true) && password == "Doctor123!" -> UserRole.DOCTOR
            name.equals("nurse", ignoreCase = true) && password == "Nurse123!" -> UserRole.NURSE
            name.equals("assistant", ignoreCase = true) && password == "Assistant123!" -> UserRole.HEALTHCARE_ASSISTANT
            else -> null
        }
    }
}
