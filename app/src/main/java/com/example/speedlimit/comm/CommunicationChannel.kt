package com.example.speedlimit.comm

interface CommunicationChannel {
    fun sendSpeedAlert(vehicleId: String, customerId: String, speedKmph: Double, limitKmph: Int)
}
