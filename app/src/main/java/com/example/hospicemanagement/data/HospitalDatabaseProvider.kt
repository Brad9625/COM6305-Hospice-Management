package com.example.hospicemanagement.data

import android.content.Context
import androidx.room.Room

/** Creates one local database instance for the application. */
object HospitalDatabaseProvider {
    @Volatile private var instance: HospitalDatabase? = null
    fun get(context: Context): HospitalDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(context.applicationContext, HospitalDatabase::class.java, "hospice_management.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .build().also { instance = it }
    }
}

