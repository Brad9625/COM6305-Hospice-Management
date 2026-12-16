package com.example.hospicemanagement.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Patient::class, Appointment::class, ClinicalRecord::class, StaffAccount::class], version = 6, exportSchema = false)
abstract class HospitalDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun clinicalRecordDao(): ClinicalRecordDao
    abstract fun staffAccountDao(): StaffAccountDao
}

