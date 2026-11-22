package com.example.sanraksha.front

import android.app.Application
import android.util.Log
import com.example.sanraksha.VitalsSyncWorker

class PatientApp : Application() {
    override fun onCreate(){
        super.onCreate()
        Graph.provide(this)
        try {
            VitalsSyncWorker.enqueuePeriodic(this)
        } catch (e: Exception) {
            Log.e("PatientApp", "Failed to enqueue periodic vitals sync: ${e.message}", e)
        }
    }
}
