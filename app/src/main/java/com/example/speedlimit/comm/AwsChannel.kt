package com.example.speedlimit.comm

import android.util.Log

class AwsChannel : CommunicationChannel {
    private val tag = "AwsChannel"

    override fun sendSpeedAlert(vehicleId: String, customerId: String, speedKmph: Double, limitKmph: Int) {
        Log.i(tag, "(SIMULATED) sendSpeedAlert -> vehicle=$vehicleId customer=$customerId speed=$speedKmph limit=$limitKmph")
    }
}
