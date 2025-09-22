package com.example.speedlimit.demo

import com.example.speedlimit.config.CommunicationChannelType
import com.example.speedlimit.config.CustomerConfig
import com.example.speedlimit.rental.RentalManager

/**
 * DemoRunner demonstrates how to start a rental with a specific customer config.
 * In interviews you can show this class and explain how dynamic switching is achieved.
 */
object DemoRunner {
    @JvmStatic
    fun demoSetup() {
        // Example: start a rental with a lower max-speed and use Firebase channel
        val c = CustomerConfig("alpha_interview", 70, CommunicationChannelType.FIREBASE)
        RentalManager.startRentalForCustomer(c)

        // Alternatively, another customer with AWS channel:
        val c2 = CustomerConfig("beta_interview", 95, CommunicationChannelType.AWS)
        RentalManager.startRentalForCustomer(c2)
    }
}
