package com.example.speedlimit.rental

import com.example.speedlimit.config.CustomerConfig
import com.example.speedlimit.config.FleetConfig

object RentalManager {
    fun startRentalForCustomer(customerConfig: CustomerConfig) {
        FleetConfig.setConfig(customerConfig)
    }
}
