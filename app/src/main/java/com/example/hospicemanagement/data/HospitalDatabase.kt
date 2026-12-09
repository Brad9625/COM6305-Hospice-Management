package com.example.hospicemanagement.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Patient::class, Appointment::class], version = 2, exportSchema = false)
abstract class HospitalDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun appointmentDao(): AppointmentDao
}
