package com.example.sanraksha.front

import kotlinx.coroutines.flow.Flow

class VitalsRepository(
    private val vitalsDao : VitalsDao ) {

    suspend fun insertVitals(vitals : Vitals){
        vitalsDao.insertVitals(vitals)
    }

    fun getVitalsForPatient(patientId:Long): Flow<List<Vitals>> {
        return vitalsDao.getVitalsForPatient(patientId)
    }

    suspend fun getPendingVitals(): List<Vitals> {
        return vitalsDao.getPendingVitals()
    }

    suspend fun getSyncedBackendPatientIds(): List<Long> {
        return vitalsDao.getSyncedBackendPatientIds()
    }

    suspend fun getVitalsByUuid(uuid: String): Vitals? {
        return vitalsDao.getVitalsByUuid(uuid)
    }

    suspend fun updateSyncStatus(uuid: String, status: String, syncedAt: String? = null, backendPatientId: Long? = null) {
        vitalsDao.updateSyncStatus(uuid, status, syncedAt, backendPatientId)
    }

    suspend fun deleteVitals(vitals:Vitals){
        vitalsDao.deleteVitals(vitals)
    }


}