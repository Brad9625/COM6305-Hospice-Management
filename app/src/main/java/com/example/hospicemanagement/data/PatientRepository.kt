package com.example.hospicemanagement.data

/** Keeps Room-specific calls out of the registration screen. */
class PatientRepository(private val dao: PatientDao) {
    val allPatients = dao.getAllPatients()

    suspend fun insertPatient(patient: Patient): Long = dao.insert(patient)
    suspend fun updatePatient(patient: Patient) = dao.updatePatient(patient)
    suspend fun deletePatient(patient: Patient) = dao.deletePatient(patient)
}
