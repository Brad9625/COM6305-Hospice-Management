package com.example.hospicemanagement.util

data class SampleAccount(val staffIdentifier: String, val username: String, val password: String, val displayName: String, val role: UserRole)

/** Fictional sample credentials for classroom demonstrations only. */
object OfflineSampleAuth {
    val sampleAccounts = listOf(
        SampleAccount("DEMO-ADMIN", "admin", "Admin123!", "Demo Administrator", UserRole.ADMIN),
        SampleAccount("DEMO-DOCTOR", "doctor", "Doctor123!", "Demo Doctor", UserRole.DOCTOR),
        SampleAccount("DEMO-NURSE", "nurse", "Nurse123!", "Demo Nurse", UserRole.NURSE),
        SampleAccount("DEMO-ASSISTANT", "assistant", "Assistant123!", "Demo Healthcare Assistant", UserRole.HEALTHCARE_ASSISTANT),
        SampleAccount("DEMO-RECEPTION", "reception", "Reception123!", "Demo Receptionist", UserRole.RECEPTIONIST)
    )
}
