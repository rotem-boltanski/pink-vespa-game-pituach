package com.example.rotemboltpituach

import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager
import android.widget.Toast

class SignalManager private constructor(context: Context) {

    private val context: Context = context.applicationContext

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context): SignalManager {
            return instance ?: synchronized(this) {
                instance ?: SignalManager(context).also { instance = it }
            }
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException(
                "SignalManager must be initialized by calling init(context) before use."
            )
        }
    }

    fun toast(text: String) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    fun vibrate() {
        val vibratorManager =
            context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator.vibrate(
            VibrationEffect.createOneShot(150L, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }
}
