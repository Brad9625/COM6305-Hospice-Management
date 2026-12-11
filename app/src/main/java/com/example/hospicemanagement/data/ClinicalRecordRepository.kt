package com.example.hospicemanagement.data

class ClinicalRecordRepository(private val dao: ClinicalRecordDao) {
    val records = dao.observeAll()

    suspend fun insert(record: ClinicalRecord): Long = dao.insert(record)

    suspend fun update(record: ClinicalRecord): Int = dao.update(record)

    suspend fun findById(id: Int): ClinicalRecord? = dao.findById(id)
}
