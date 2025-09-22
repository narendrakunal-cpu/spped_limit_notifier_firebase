package com.example.speedlimit.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.example.speedlimit.service.SpeedMonitorService

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No UI required. This activity only starts the background service for demo.
        val svc = Intent(this, SpeedMonitorService::class.java)
        startForegroundService(svc)
        finish()
    }
}
