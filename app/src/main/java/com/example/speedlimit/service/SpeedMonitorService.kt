package com.example.speedlimit.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.example.speedlimit.comm.ChannelSwitcher
import com.example.speedlimit.config.FleetConfig
import com.example.speedlimit.config.CustomerConfig
import java.util.*
import kotlin.concurrent.fixedRateTimer
import com.example.speedlimit.hardware.VehicleSpeedSensor


class SpeedMonitorService : Service() {
    private val tag = "SpeedMonitorService"
    private var timer: Timer? = null
    private val vehicleId = "VEHICLE-1234"
    private var currentCustomer: CustomerConfig? = null
    private var sensor: VehicleSpeedSensor? = null
    private var usingSimulation = false


    override fun onCreate() {
        super.onCreate()
        startInForeground()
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
        timer = fixedRateTimer("speed-sim", initialDelay = 500, period = 1000) {
            val speed = simulateSpeedKmph()
            checkSpeed(speed)
        }
    }

    private fun simulateSpeedKmph(): Double {
        val base = 70
        val variation = (-30..60).random()
        return (base + variation).toDouble()
    }

    fun checkSpeed(speedKmph: Double) {
        val cfg = currentCustomer ?: return
        if (speedKmph > cfg.maxSpeedKmph) {
            Log.w(tag, "Speed exceeded: $speedKmph km/h (limit ${cfg.maxSpeedKmph}) for customer ${cfg.customerId}")
            postLocalWarning(speedKmph, cfg.maxSpeedKmph)
            notifyFleet(speedKmph, cfg)
        } else {
            Log.i(tag, "Speed ok: $speedKmph (limit ${cfg.maxSpeedKmph})")
        }
    }

    private fun postLocalWarning(speed: Double, limit: Int) {
        Log.w(tag, "LOCAL WARNING: Speed $speed exceeded limit $limit")
    }

    private fun notifyFleet(speed: Double, cfg: CustomerConfig) {
        val channel = ChannelSwitcher.getChannelForType(cfg.channel)
        channel.sendSpeedAlert(vehicleId, cfg.customerId, speed, cfg.maxSpeedKmph)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { action ->
            if (action == ACTION_TRIGGER_EXCEED) {
                val speed = intent.getDoubleExtra(EXTRA_TRIGGER_SPEED, (currentCustomer?.maxSpeedKmph?.plus(20))?.toDouble() ?: (sensor?.getCurrentSpeedKmph() ?: 120.0))
                Log.i(tag, "Received ACTION_TRIGGER_EXCEED with speed=$speed")
                checkSpeed(speed)
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
