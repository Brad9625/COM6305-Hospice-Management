package com.example.hospicemanagement.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AppointmentValidator {
    fun isValid(date: String, time: String, reason: String): Boolean =
        reason.isNotBlank() && reason.length <= 200 && isFutureSlot(date, time)

    fun isFutureSlot(date: String, time: String): Boolean {
        val value = "${date.trim()}T${time.trim()}"
        if (!value.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}"))) return false
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ROOT).apply {
            isLenient = false
            timeZone = TimeZone.getDefault()
        }
        val position = ParsePosition(0)
        val scheduled: Date = format.parse(value, position)?.takeIf { position.index == value.length } ?: return false
        return scheduled.after(Date())
    }
}
