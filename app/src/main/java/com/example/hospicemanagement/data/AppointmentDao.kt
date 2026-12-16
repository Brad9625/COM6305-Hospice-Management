package com.example.hospicemanagement.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

enum class AppointmentChangeResult { SUCCESS, CONFLICT, NOT_BOOKED }

@Dao
interface AppointmentDao {
    @Insert suspend fun insert(appointment: Appointment)
    @Update suspend fun update(appointment: Appointment)

    @Query("SELECT * FROM appointments ORDER BY date, time, id")
    fun observeAll(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): Appointment?

    @Query("SELECT COUNT(*) FROM appointments WHERE patientId = :patientId AND date = :date AND time = :time AND status = 'BOOKED' AND id != :excludedId")
    suspend fun countBookedSlot(patientId: Int, date: String, time: String, excludedId: Int): Int

    @Query("UPDATE appointments SET date = :date, time = :time WHERE id = :id AND status = 'BOOKED'")
    suspend fun updateSlot(id: Int, date: String, time: String): Int

    @Query("UPDATE appointments SET status = 'CANCELLED' WHERE id = :id AND status = 'BOOKED'")
    suspend fun cancel(id: Int): Int

    @Query("UPDATE appointments SET status = 'COMPLETED', completedAt = :completedAt, completedByRole = :completedByRole WHERE id = :id AND status = 'BOOKED'")
    suspend fun complete(id: Int, completedAt: Long, completedByRole: String): Int

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun delete(id: Int): Int

    @Transaction
    suspend fun bookIfAvailable(appointment: Appointment): Boolean {
        if (countBookedSlot(appointment.patientId, appointment.date, appointment.time, -1) > 0) return false
        insert(appointment)
        return true
    }

    @Transaction
    suspend fun rescheduleIfAvailable(id: Int, date: String, time: String): AppointmentChangeResult {
        val existing = findById(id) ?: return AppointmentChangeResult.NOT_BOOKED
        if (existing.status != "BOOKED") return AppointmentChangeResult.NOT_BOOKED
        if (countBookedSlot(existing.patientId, date, time, id) > 0) return AppointmentChangeResult.CONFLICT
        return if (updateSlot(id, date, time) == 1) AppointmentChangeResult.SUCCESS else AppointmentChangeResult.NOT_BOOKED
    }
}
