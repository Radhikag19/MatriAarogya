package com.example.sanraksha.front

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


object Graph {
    lateinit var database : PatientDataBase

    private val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE vitals ADD COLUMN predicted_risk_label TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    private val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE `Patient-table` ADD COLUMN `patient-state` TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `Patient-table` ADD COLUMN `client_patient_uuid` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `Patient-table` ADD COLUMN `backend_patient_id` INTEGER")
            db.execSQL("ALTER TABLE `Patient-table` ADD COLUMN `is_legacy` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE `Patient-table` SET is_legacy = 1")
            val cursor = db.query("SELECT id FROM `Patient-table` WHERE client_patient_uuid = ''")
            try {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val generatedUuid = java.util.UUID.randomUUID().toString()
                    db.execSQL("UPDATE `Patient-table` SET client_patient_uuid = ? WHERE id = ?", arrayOf(generatedUuid, id))
                }
            } finally {
                cursor.close()
            }
        }
    }

    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE vitals ADD COLUMN assessment_uuid TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE vitals ADD COLUMN backend_patient_id INTEGER")
            db.execSQL("ALTER TABLE vitals ADD COLUMN risk_probability REAL DEFAULT NULL")
            db.execSQL("ALTER TABLE vitals ADD COLUMN sync_status TEXT NOT NULL DEFAULT 'LEGACY_LOCAL'")
            db.execSQL("ALTER TABLE vitals ADD COLUMN synced_at TEXT")

            db.execSQL("UPDATE vitals SET sync_status = 'LEGACY_LOCAL'")
            val cursor = db.query("SELECT id FROM vitals WHERE assessment_uuid = ''")
            try {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val generatedUuid = java.util.UUID.randomUUID().toString()
                    db.execSQL("UPDATE vitals SET assessment_uuid = ? WHERE id = ?", arrayOf(generatedUuid, id))
                }
            } finally {
                cursor.close()
            }
            db.execSQL("DROP INDEX IF EXISTS idx_vitals_assessment_uuid")
            db.execSQL("DROP INDEX IF EXISTS idx_vitals_sync_status")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_vitals_patient_id ON vitals(patient_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_vitals_sync_status ON vitals(sync_status)")
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_vitals_assessment_uuid ON vitals(assessment_uuid)")
        }
    }

    val patientRepository by lazy {
        PatientRepository(patientDao = database.patientDao())
    }

    val vitalsRepository by lazy{
        VitalsRepository(vitalsDao = database.vitalsDao())
    }


    fun provide(context: Context){
        try {
            database = Room.databaseBuilder(context, PatientDataBase::class.java, "patientlist.db")
                .addMigrations(MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11)
                .fallbackToDestructiveMigration()
                .build()
        }catch (e: Exception) {
            Log.e("DB_ERROR", "Room DB init failed", e)
        }
    }

}