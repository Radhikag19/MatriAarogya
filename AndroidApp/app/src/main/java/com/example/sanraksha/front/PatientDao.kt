package com.example.sanraksha.front

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class PatientDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addAPatient(patientEntity: Patient): Long

    @Query("Select * from `patient-table`")
    abstract fun getAllPatient(): Flow<List<Patient>>

    @Update
    abstract suspend fun updatePatient(patientEntity: Patient)

    @Delete
    abstract suspend fun deletePatient(PatientEntity: Patient)

    @Query("Select * from `patient-table` where id=:id")
    abstract fun getPatientById(id: Long): Flow<Patient>

    @Query("SELECT * FROM `Patient-table` WHERE id = :id LIMIT 1")
    abstract suspend fun getPatientByIdDirect(id: Long): Patient?

    @Query("SELECT * FROM `Patient-table` WHERE client_patient_uuid = :uuid LIMIT 1")
    abstract suspend fun getPatientByUuid(uuid: String): Patient?

    @Query("UPDATE `Patient-table` SET backend_patient_id = :backendId WHERE id = :id")
    abstract suspend fun updateBackendPatientId(id: Long, backendId: Long)

    @Query("UPDATE `Patient-table` SET backend_patient_id = :backendId, is_legacy = 0 WHERE id = :id")
    abstract suspend fun reconcileLegacyPatient(id: Long, backendId: Long)

    @Query("SELECT * FROM `Patient-table` WHERE backend_patient_id IS NULL")
    abstract fun getUnregisteredPatients(): Flow<List<Patient>>

    @Query("SELECT * FROM `Patient-table` WHERE is_legacy = 1 AND backend_patient_id IS NULL")
    abstract fun getUnreconciledLegacyPatients(): Flow<List<Patient>>
}