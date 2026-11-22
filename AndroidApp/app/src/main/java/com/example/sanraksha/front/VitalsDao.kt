package com.example.sanraksha.front

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
abstract class VitalsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertVitals(vitals : Vitals)

    @Query("SELECT * FROM vitals WHERE patient_id = :patientId ORDER BY id ASC")
    abstract fun getVitalsForPatient(patientId : Long): Flow<List<Vitals>>

    @Query("SELECT * FROM vitals WHERE sync_status = 'PENDING' ORDER BY id ASC")
    abstract suspend fun getPendingVitals(): List<Vitals>

    @Query("SELECT DISTINCT backend_patient_id FROM vitals WHERE sync_status = 'SYNCED' AND backend_patient_id IS NOT NULL")
    abstract suspend fun getSyncedBackendPatientIds(): List<Long>

    @Query("SELECT * FROM vitals WHERE assessment_uuid = :uuid LIMIT 1")
    abstract suspend fun getVitalsByUuid(uuid: String): Vitals?

    @Query("UPDATE vitals SET sync_status = :status, synced_at = :syncedAt, backend_patient_id = :backendPatientId WHERE assessment_uuid = :uuid")
    abstract suspend fun updateSyncStatus(uuid: String, status: String, syncedAt: String?, backendPatientId: Long?)

    @Delete
    abstract suspend fun deleteVitals(vitals: Vitals)
}