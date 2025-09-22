package com.example.speedlimit.comm

import com.example.speedlimit.config.CommunicationChannelType

/**
 * ChannelSwitcher returns the correct CommunicationChannel implementation for a customer
 * and allows dynamic switching if the customer's config changes at runtime.
 */
object ChannelSwitcher {
    fun getChannelForType(type: CommunicationChannelType): CommunicationChannel {
        return when(type) {
            CommunicationChannelType.FIREBASE -> FirebaseChannel()
            CommunicationChannelType.AWS -> AwsChannel()
        }
    }
}
