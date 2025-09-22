package com.example.speedlimit.comm

/**
 * A simple interface that abstracts sending alerts to the fleet backend.
 * Implementations: FirebaseChannel, AwsChannel
 */
interface CommunicationChannel {
    /**
     * Notify fleet that vehicle <vehicleId> exceeded speed <speedKmph> (limit <limitKmph>).
     * Implementation should handle retries / auth / batching in production.
     */
    fun sendSpeedAlert(vehicleId: String, customerId: String, speedKmph: Double, limitKmph: Int)
}
