package com.example.speedlimit.config

data class CustomerConfig(val customerId: String, val maxSpeedKmph: Int, val channel: CommunicationChannelType)

enum class CommunicationChannelType {
    FIREBASE,
    AWS
}

object FleetConfig {
    private val configs = mutableMapOf<String, CustomerConfig>(
        "customer_alpha" to CustomerConfig("customer_alpha", 80, CommunicationChannelType.FIREBASE),
        "customer_beta" to CustomerConfig("customer_beta", 100, CommunicationChannelType.AWS)
    )

    fun getConfigForCustomer(customerId: String): CustomerConfig? = configs[customerId]

    fun setConfig(customerConfig: CustomerConfig) {
        configs[customerConfig.customerId] = customerConfig
    }
}
