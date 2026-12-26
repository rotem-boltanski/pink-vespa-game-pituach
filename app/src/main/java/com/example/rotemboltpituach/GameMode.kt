package com.example.rotemboltpituach

/** The ways to play. tickDelayMs is the (starting) time between two steps of the road. */
enum class GameMode(val tickDelayMs: Long) {
    BUTTONS_SLOW(600L),
    BUTTONS_FAST(300L),
    SENSORS(500L)
}
