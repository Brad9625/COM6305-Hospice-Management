package com.example.hospicemanagement.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// These checks validate the entered format; they do not verify an NHS number against an official service.
object PatientValidator {
    fun validate(
        firstName: String,
        lastName: String,
        nhsNumber: String,
        phoneNumber: String,
        nextOfKinName: String = "",
        nextOfKinPhone: String = "",
        referralDate: String = "",
        admissionDate: String = "",
        assignedCareTeam: String = ""
    ): Boolean {
        val first = firstName.trim()
        val last = lastName.trim()
        val nhs = nhsNumber.trim()
        val phone = phoneNumber.trim()
        val kinName = nextOfKinName.trim()
        val kinPhone = nextOfKinPhone.trim()
        val referral = referralDate.trim()
        val admission = admissionDate.trim()
        val careTeam = assignedCareTeam.trim()

        if (first.isBlank() || last.isBlank()) return false
        if (!nhs.matches(Regex("[0-9]{10}"))) return false
        if (!phone.matches(Regex("[0-9]{11}"))) return false
        if (kinName.isBlank() != kinPhone.isBlank()) return false
        if (kinPhone.isNotBlank() && !kinPhone.matches(Regex("[0-9]{11}"))) return false
        if (careTeam.length > 100) return false

        val referralParsed = parseIsoDateOrNull(referral)
        val admissionParsed = parseIsoDateOrNull(admission)
        if (referral.isNotBlank() && referralParsed == null) return false
        if (admission.isNotBlank() && admissionParsed == null) return false
        if (referralParsed != null && admissionParsed != null && referralParsed.after(admissionParsed)) return false

        return true
    }

    private fun parseIsoDateOrNull(value: String): Date? {
        if (value.isBlank()) return null
        if (!value.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) return null

        val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val position = ParsePosition(0)
        return format.parse(value, position)?.takeIf { position.index == value.length }
    }
}
