package com.example.hospicemanagement.util

object ClinicalRecordValidator {
    fun isValid(symptoms: String, observations: String, careNotes: String, carePlan: String): Boolean {
        val fields = listOf(symptoms, observations, careNotes, carePlan)
        val limits = listOf(1000, 1000, 2000, 2000)
        return fields.any { it.isNotBlank() } &&
            fields.zip(limits).all { (value, limit) -> value.length <= limit }
    }
}
