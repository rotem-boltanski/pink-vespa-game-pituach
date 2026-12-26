package com.example.rotemboltpituach

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock

/** Translates accelerometer values into game actions, and reports them through the callback. */
class TiltDetector(context: Context, private val callback: Callback_Tilt) : SensorEventListener {

    companion object {
        private const val SIDE_THRESHOLD = 3f       // how far to tilt sideways to change lane
        private const val MOVE_INTERVAL_MS = 400L   // minimum time between two lane changes

        private const val FORWARD_THRESHOLD = 4f    // y below this: phone is tilted forward
        private const val BACK_THRESHOLD = 8.5f     // y above this: phone is tilted back

        private const val FAST_DELAY_MS = 300L
        private const val SLOW_DELAY_MS = 800L
    }

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastMoveTime = 0L

    fun start() {
        // If the device has no accelerometer there is nothing to listen to
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        checkSideTilt(event.values[0])
        checkSpeedTilt(event.values[1])
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun checkSideTilt(x: Float) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastMoveTime < MOVE_INTERVAL_MS) return

        if (x > SIDE_THRESHOLD) {
            lastMoveTime = now
            callback.tiltLeft()
        } else if (x < -SIDE_THRESHOLD) {
            lastMoveTime = now
            callback.tiltRight()
        }
    }

    private fun checkSpeedTilt(y: Float) {
        val delay = when {
            y < FORWARD_THRESHOLD -> FAST_DELAY_MS
            y > BACK_THRESHOLD -> SLOW_DELAY_MS
            else -> GameMode.SENSORS.tickDelayMs
        }
        callback.speedChanged(delay)
    }
}
