package com.example.hospicemanagement.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicalRecordDao {
    @Insert
    suspend fun insert(record: ClinicalRecord): Long

    @Update
    suspend fun update(record: ClinicalRecord): Int

    @Query("SELECT * FROM clinical_records ORDER BY updatedAt DESC, id DESC")
    fun observeAll(): Flow<List<ClinicalRecord>>

    @Query("SELECT * FROM clinical_records WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): ClinicalRecord?
}
