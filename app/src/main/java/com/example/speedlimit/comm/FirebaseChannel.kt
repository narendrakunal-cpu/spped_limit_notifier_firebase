package com.example.speedlimit.comm

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseChannel : CommunicationChannel {
    private val tag = "FirebaseChannel"
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun sendSpeedAlert(vehicleId: String, customerId: String, speedKmph: Double, limitKmph: Int) {
        val user = auth.currentUser
        if (user == null) {
            auth.signInAnonymously()
                .addOnSuccessListener {
                    Log.i(tag, "Signed in anonymously uid=${it.user?.uid}")
                    writeAlert(vehicleId, customerId, speedKmph, limitKmph)
                }
                .addOnFailureListener { e ->
                    Log.e(tag, "Anonymous signIn failed: ${e.message}", e)
                }
        } else {
            writeAlert(vehicleId, customerId, speedKmph, limitKmph)
        }
    }

    private fun writeAlert(vehicleId: String, customerId: String, speedKmph: Double, limitKmph: Int) {
        val data = hashMapOf(
            "vehicleId" to vehicleId,
            "customerId" to customerId,
            "speedKmph" to speedKmph,
            "limitKmph" to limitKmph,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("speed_alerts")
            .add(data)
            .addOnSuccessListener { docRef ->
                Log.i(tag, "Alert stored in Firestore: ${docRef.id}")
            }
            .addOnFailureListener { e ->
                Log.e(tag, "Failed to store alert: ${e.message}", e)
            }
    }
}
