package com.example.hospicemanagement.util

/** Prototype permissions adapted from the earlier project. The server must enforce production policy too. */
enum class UserRole {
    ADMIN,
    DOCTOR,
    NURSE,
    HEALTHCARE_ASSISTANT,
    RECEPTIONIST;

    // This release has no patient-assignment workflow, so assistants cannot browse the full patient list.
    val canViewPatients: Boolean
        get() = this != HEALTHCARE_ASSISTANT

    val canViewCareTeamDetails: Boolean
        get() = this != RECEPTIONIST

    val canRegisterPatients: Boolean
        get() = this != HEALTHCARE_ASSISTANT

    val canManagePatientProfiles: Boolean
        get() = this == ADMIN

    val canManageAppointments: Boolean
        get() = this != HEALTHCARE_ASSISTANT

    val canCompleteAppointments: Boolean
        get() = this == ADMIN || this == DOCTOR || this == NURSE

    val canDeleteAppointments: Boolean
        get() = this == ADMIN

    val canManageStaff: Boolean
        get() = this == ADMIN

    val canViewClinicalRecords: Boolean
        get() = this == DOCTOR || this == NURSE

    val canManageClinicalRecords: Boolean
        get() = this == DOCTOR || this == NURSE

    val canAccessProtectedNotes: Boolean
        get() = this == ADMIN
}
