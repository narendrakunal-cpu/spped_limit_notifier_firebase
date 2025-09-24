package com.example.speedlimit.hardware

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.util.Log

/**
 * VehicleSpeedSensor
 *
 * Tries to subscribe to the vehicle speed property (PERF_VEHICLE_SPEED) via the
 * CarPropertyManager. PERF_VEHICLE_SPEED is reported in meters/second by the VHAL,
 * so this class converts it to km/h (×3.6) before delivering it to the listener.
 *
 * If the android.car APIs are not available on the running device, construction will throw
 * an exception: callers should catch and fallback to a simulated source (the SpeedMonitorService
 * already contains a simulation fallback).
 */
class VehicleSpeedSensor(
    private val context: Context,
    private val listener: (kmph: Double) -> Unit
) {
    private val tag = "VehicleSpeedSensor"
    private var car: Car? = null
    private var carPropertyManager: CarPropertyManager? = null

    // CarPropertyManager callback
    private val callback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(event: CarPropertyManager.CarPropertyEvent<*>) {
            try {
                if (event.propertyId == VehiclePropertyIds.PERF_VEHICLE_SPEED) {
                    val raw = event.value as? Float ?: return
                    // VHAL typically reports speed in meters/second -> convert to km/h
                    val kmph = raw.toDouble() * 3.6
                    Log.d(tag, "onChangeEvent raw=$raw m/s -> $kmph km/h")
                    listener(kmph)
                }
            } catch (t: Throwable) {
                Log.w(tag, "Error handling car property event: ${t.message}", t)
            }
        }

        override fun onErrorEvent(propId: Int, areaId: Int, errorCode: Int) {
            Log.w(tag, "onErrorEvent propId=$propId area=$areaId code=$errorCode")
        }
    }

    init {
        try {
            car = Car.createCar(context)
            carPropertyManager = car?.getCarManager(Car.PROPERTY_SERVICE) as? CarPropertyManager
            // register callback for speed property; use on-change rate
            carPropertyManager?.registerCallback(callback, VehiclePropertyIds.PERF_VEHICLE_SPEED, CarPropertyManager.SENSOR_RATE_ONCHANGE)
            Log.i(tag, "Registered VehicleSpeedSensor with CarPropertyManager")
        } catch (e: Exception) {
            // Propagate exception so caller can fallback to simulation
            Log.w(tag, "Failed to initialize VehicleSpeedSensor: ${e.message}")
            throw e
        }
    }

    fun getCurrentSpeedKmph(): Double {
        return try {
            val raw = carPropertyManager?.getFloatProperty(VehiclePropertyIds.PERF_VEHICLE_SPEED, 0) ?: 0f
            raw.toDouble() * 3.6
        } catch (e: Exception) {
            Log.w(tag, "getCurrentSpeedKmph failed: ${e.message}")
            0.0
        }
    }

    fun release() {
        try {
            carPropertyManager?.unregisterCallback(callback)
        } catch (e: Exception) {
            Log.w(tag, "Failed to unregister callback: ${e.message}")
        }
        try {
            car?.disconnect()
        } catch (e: Exception) {
            Log.w(tag, "Failed to disconnect car: ${e.message}")
        }
    }
}
