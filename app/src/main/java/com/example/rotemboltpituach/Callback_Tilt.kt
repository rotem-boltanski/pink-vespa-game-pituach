package com.example.rotemboltpituach

interface Callback_Tilt {
    fun tiltLeft()
    fun tiltRight()
    fun speedChanged(tickDelayMs: Long)
}
