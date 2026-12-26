package com.example.rotemboltpituach

import com.google.gson.Gson

/** Saves and loads the ten best games. */
object HighScoresManager {

    private const val MAX_SCORES = 10

    private val gson = Gson()

    fun getScores(): List<HighScore> {
        val json = SharedPreferencesManager
            .getInstance()
            .getString(Constants.SP_KEYS.HIGH_SCORES_KEY, "")
        if (json.isEmpty()) return emptyList()
        return gson.fromJson(json, HighScoreList::class.java).scores
    }

    fun addScore(newScore: HighScore) {
        val topScores = (getScores() + newScore)
            .sortedByDescending { it.score }
            .take(MAX_SCORES)

        SharedPreferencesManager
            .getInstance()
            .putString(Constants.SP_KEYS.HIGH_SCORES_KEY, gson.toJson(HighScoreList(topScores)))
    }
}
