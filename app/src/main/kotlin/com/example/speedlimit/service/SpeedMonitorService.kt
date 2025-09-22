package com.example.speedlimit.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.google.firebase.FirebaseApp
import com.example.speedlimit.comm.ChannelSwitcher
import com.example.speedlimit.config.FleetConfig
import com.example.speedlimit.config.CustomerConfig
import com.example.speedlimit.config.CommunicationChannelType
import java.util.*
import kotlin.concurrent.fixedRateTimer

/**
 * SpeedMonitorService:
 * - Runs as a foreground service (required for Automotive persistent tasks)
 * - Simulates receiving speed updates for demo purposes (replace with LocationManager/CarLocation)
 * - Checks against per-customer limit and triggers:
 *    1) local warning (logged + notification)
 *    2) fleet notification via channel chosen by customer's config
 *
 * Note: service keeps logic platform-agnostic so you can replace simulated inputs with real Car APIs.
 */
class SpeedMonitorService : Service() {
    private val tag = "SpeedMonitorService"
    private var timer: Timer? = null
    private val vehicleId = "VEHICLE-1234"
    private var currentCustomer: CustomerConfig? = null

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        startInForeground()
        // For demo choose a default customer (could be set per rental period)
        currentCustomer = FleetConfig.getConfigForCustomer("customer_alpha")
        startSpeedSimulation()
    }

    private fun startInForeground() {
        val notifMgr = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "speed_monitor_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "SpeedMonitor", NotificationManager.IMPORTANCE_LOW)
            notifMgr.createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Speed Monitor")
            .setContentText("Monitoring vehicle speed")
            .build()
        startForeground(1, notification)
    }

    private fun startSpeedSimulation() {
        // Produce a changing speed value every second to simulate movement.
        timer = fixedRateTimer("speed-sim", initialDelay = 500, period = 1000) {
            val speed = simulateSpeedKmph()
            checkSpeed(speed)
        }
    }

    private fun simulateSpeedKmph(): Double {
        // Random walk around 60..120 for demo
        val base = 70
        val variation = (-30..60).random()
        return (base + variation).toDouble()
    }

    private fun checkSpeed(speedKmph: Double) {
        val cfg = currentCustomer ?: return
        if (speedKmph > cfg.maxSpeedKmph) {
            Log.w(tag, "Speed exceeded: $speedKmph km/h (limit ${cfg.maxSpeedKmph}) for customer ${cfg.customerId}")
            // 1) Local warning -> post notification / log
            postLocalWarning(speedKmph, cfg.maxSpeedKmph)
            // 2) Notify fleet backend via configured channel
            notifyFleet(speedKmph, cfg)
        } else {
            Log.i(tag, "Speed ok: $speedKmph (limit ${cfg.maxSpeedKmph})")
        }
    }

    private fun postLocalWarning(speed: Double, limit: Int) {
        // In automotive you might display a heads-up warning via Car API; here we log + system notification
        Log.w(tag, "LOCAL WARNING: Speed $speed exceeded limit $limit")
    }

    private fun notifyFleet(speed: Double, cfg: CustomerConfig) {
        val channel = ChannelSwitcher.getChannelForType(cfg.channel)
        channel.sendSpeedAlert(vehicleId, cfg.customerId, speed, cfg.maxSpeedKmph)
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
