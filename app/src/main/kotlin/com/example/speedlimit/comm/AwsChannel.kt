package com.example.speedlimit.comm

import android.util.Log

/**
 * AwsChannel - sketch of how to notify using AWS (SNS, IoT, or API Gateway).
 *
 * NOTE: This class intentionally contains no direct AWS SDK calls to keep the
 * project buildable offline. Replace TODOs with actual AWS SDK calls and configuration.
 */
class AwsChannel : CommunicationChannel {
    private val tag = "AwsChannel"

    override fun sendSpeedAlert(vehicleId: String, customerId: String, speedKmph: Double, limitKmph: Int) {
        // TODO: Implement AWS SNS / IoT / API Gateway publish. Use Cognito or IAM-based credentials for auth.
        Log.i(tag, "(SIMULATED) sendSpeedAlert -> vehicle=$vehicleId customer=$customerId speed=$speedKmph limit=$limitKmph")
    }
}
