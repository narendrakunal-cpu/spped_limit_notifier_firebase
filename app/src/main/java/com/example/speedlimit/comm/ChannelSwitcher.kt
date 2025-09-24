package com.example.speedlimit.comm

import com.example.speedlimit.config.CommunicationChannelType

object ChannelSwitcher {
    private val firebaseInstance: CommunicationChannel by lazy { FirebaseChannel }

    fun getChannelForType(type: CommunicationChannelType): CommunicationChannel {
        return when (type) {
            CommunicationChannelType.FIREBASE -> firebaseInstance
            CommunicationChannelType.AWS -> AwsChannel()
        }
    }
}
