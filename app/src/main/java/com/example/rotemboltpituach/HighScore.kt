package com.example.rotemboltpituach

/** One finished game. lat and lon are null when the location was not available. */
data class HighScore(
    val score: Int,
    val distance: Int,
    val coins: Int,
    val lat: Double?,
    val lon: Double?
)

/** The object we convert to JSON and back. */
data class HighScoreList(val scores: List<HighScore>)
