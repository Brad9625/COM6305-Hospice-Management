package com.example.hospicemanagement.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffAccountDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(account: StaffAccount): Long
    @Update suspend fun update(account: StaffAccount): Int
    @Query("SELECT * FROM staff_accounts ORDER BY displayName, id") fun observeAll(): Flow<List<StaffAccount>>
    @Query("SELECT * FROM staff_accounts WHERE username = :username LIMIT 1") suspend fun findByUsername(username: String): StaffAccount?
    @Query("SELECT * FROM staff_accounts WHERE id = :id LIMIT 1") suspend fun findById(id: Int): StaffAccount?
    @Query("SELECT * FROM staff_accounts WHERE staffIdentifier = :staffIdentifier LIMIT 1") suspend fun findByStaffIdentifier(staffIdentifier: String): StaffAccount?
    @Query("SELECT COUNT(*) FROM staff_accounts WHERE role = 'ADMIN' AND isActive = 1 AND id != :excludedId") suspend fun countOtherActiveAdmins(excludedId: Int): Int
}
