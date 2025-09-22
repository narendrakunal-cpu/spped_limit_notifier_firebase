package com.example.speedlimit.rental

import com.example.speedlimit.config.CustomerConfig
import com.example.speedlimit.config.FleetConfig

/**
 * RentalManager - manages assignment of a customer for the current rental period.
 * In a real system this would be driven by backend events / rental start/stop calls.
 */
object RentalManager {
    // Set current customer for the vehicle (example API)
    fun startRentalForCustomer(customerConfig: CustomerConfig) {
        // Persist config to FleetConfig (demo)
        FleetConfig.setConfig(customerConfig)
        // In a real system you would notify SpeedMonitorService to reload config or send an intent
    }
}
