package com.example.hospicemanagement.data

import kotlinx.coroutines.flow.map

class ClinicalRecordRepository(private val dao: ClinicalRecordDao) {
    val records = dao.observeAll().map { rows -> rows.map(::decryptRecord) }

    suspend fun insert(record: ClinicalRecord): Long = dao.insert(encryptRecord(record))

    suspend fun update(record: ClinicalRecord): Int = dao.update(encryptRecord(record))

    suspend fun findById(id: Int): ClinicalRecord? = dao.findById(id)?.let(::decryptRecord)

    private fun encryptRecord(record: ClinicalRecord) = record.copy(
        symptoms = ClinicalRecordCrypto.encrypt(record.symptoms),
        observations = ClinicalRecordCrypto.encrypt(record.observations),
        careNotes = ClinicalRecordCrypto.encrypt(record.careNotes),
        carePlan = ClinicalRecordCrypto.encrypt(record.carePlan)
    )

    private fun decryptRecord(record: ClinicalRecord) = record.copy(
        symptoms = ClinicalRecordCrypto.decrypt(record.symptoms),
        observations = ClinicalRecordCrypto.decrypt(record.observations),
        careNotes = ClinicalRecordCrypto.decrypt(record.careNotes),
        carePlan = ClinicalRecordCrypto.decrypt(record.carePlan)
    )
}
