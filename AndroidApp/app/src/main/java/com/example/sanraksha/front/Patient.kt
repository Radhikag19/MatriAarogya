package com.example.sanraksha.front

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "Patient-table")
data class Patient(
    @PrimaryKey(autoGenerate = true )
    val id:Long = 0L,
    @ColumnInfo(name = "Patient-title")
    val name:String = "",
    @ColumnInfo(name = "patient-week")
    val pregnancyWeek : Int = 0,
    @ColumnInfo(name = "last-Checkup-date")
    val lastCheckup : String = "",
    @ColumnInfo(name = "patient-state")
    val state: String = "",
    @ColumnInfo(name = "client_patient_uuid")
    val clientPatientUuid: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "backend_patient_id")
    val backendPatientId: Long? = null,
    @ColumnInfo(name = "is_legacy", defaultValue = "0")
    val isLegacy: Boolean = false
)
