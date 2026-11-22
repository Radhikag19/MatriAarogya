package com.example.sanraksha.front

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PatientViewModel(
    private val patientRepository: PatientRepository = Graph.patientRepository
): ViewModel() {

    val getAllPatients: Flow<List<Patient>> = patientRepository.getPatients()

    fun addPatient(patient: Patient){
        viewModelScope.launch(Dispatchers.IO) {
            val localId = patientRepository.addAPatient(patient)
            if (localId > 0L) {
                patientRepository.getOrRegisterBackendPatient(localId)
            }
        }
    }
    fun updatePatient(patient: Patient){
        viewModelScope.launch(Dispatchers.IO) {
            patientRepository.updatePatient(patient)
        }
    }
    fun deletePatient(patient: Patient){
        viewModelScope.launch(Dispatchers.IO) {
            patientRepository.deletePatient(patient)
        }
    }
    fun getAPatientById(id:Long):Flow<Patient>{
        return patientRepository.getPatientById(id)
    }

    suspend fun resolveBackendPatientId(localPatientId: Long): Long? {
        return patientRepository.getOrRegisterBackendPatient(localPatientId)
    }

    suspend fun reconcileLegacyPatient(localPatientId: Long, backendPatientId: Long): Boolean {
        return patientRepository.reconcileLegacyPatient(localPatientId, backendPatientId)
    }
}