package com.example.hospicemanagement.data

class AppointmentRepository(private val dao: AppointmentDao) {
    val appointments = dao.observeAll()

    suspend fun book(patientId: Int, date: String, time: String, reason: String, assignedStaffAccountId: Int?): Boolean =
        dao.bookIfAvailable(Appointment(patientId = patientId, date = date, time = time, reason = reason, assignedStaffAccountId = assignedStaffAccountId))

    suspend fun reschedule(id: Int, date: String, time: String): AppointmentChangeResult = dao.rescheduleIfAvailable(id, date, time)
    suspend fun findById(id: Int): Appointment? = dao.findById(id)
    suspend fun cancel(id: Int): Int = dao.cancel(id)
    suspend fun complete(id: Int, completedAt: Long, completedByRole: String): Int = dao.complete(id, completedAt, completedByRole)
    suspend fun delete(id: Int): Int = dao.delete(id)
}
