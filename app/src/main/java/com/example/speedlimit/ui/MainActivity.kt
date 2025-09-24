package com.example.speedlimit.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import com.example.speedlimit.R
import com.example.speedlimit.config.CommunicationChannelType
import com.example.speedlimit.config.CustomerConfig
import com.example.speedlimit.rental.RentalManager
import com.example.speedlimit.service.SpeedMonitorService
import com.example.speedlimit.service.EXTRA_TRIGGER_SPEED
import com.example.speedlimit.service.ACTION_TRIGGER_EXCEED

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Start the foreground service (if not already started)
        val svc = Intent(this, SpeedMonitorService::class.java)
        startForegroundService(svc)

        val btnSetAlpha = findViewById<Button>(R.id.btn_set_alpha)
        val btnTriggerAlpha = findViewById<Button>(R.id.btn_trigger_alpha)
        val btnSetBeta = findViewById<Button>(R.id.btn_set_beta)
        val btnTriggerBeta = findViewById<Button>(R.id.btn_trigger_beta)

        btnSetAlpha.setOnClickListener {
            val c = CustomerConfig("alpha_interview", 70, CommunicationChannelType.FIREBASE)
            RentalManager.startRentalForCustomer(c)
        }

        btnTriggerAlpha.setOnClickListener {
            // send intent to service to trigger immediate exceed at speed 120
            val i = Intent(ACTION_TRIGGER_EXCEED).apply {
                setClass(this@MainActivity, SpeedMonitorService::class.java)
                putExtra(EXTRA_TRIGGER_SPEED, 120.0)
            }
            startService(i)
        }

        btnSetBeta.setOnClickListener {
            val c = CustomerConfig("beta_interview", 95, CommunicationChannelType.AWS)
            RentalManager.startRentalForCustomer(c)
        }

        btnTriggerBeta.setOnClickListener {
            val i = Intent(ACTION_TRIGGER_EXCEED).apply {
                setClass(this@MainActivity, SpeedMonitorService::class.java)
                putExtra(EXTRA_TRIGGER_SPEED, 140.0)
            }
            startService(i)
        }
    }
}
