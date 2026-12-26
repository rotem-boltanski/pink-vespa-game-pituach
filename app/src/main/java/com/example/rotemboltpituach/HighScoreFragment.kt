package com.example.rotemboltpituach

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** The list of the ten best games. */
class HighScoreFragment : Fragment() {

    var callbackHighScoreClicked: Callback_HighScoreClicked? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_high_score, container, false)
        val scores = HighScoresManager.getScores()

        val recyclerView = view.findViewById<RecyclerView>(R.id.listScores)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = HighScoreAdapter(scores) { highScore -> onScoreClicked(highScore) }

        view.findViewById<TextView>(R.id.txtEmpty).visibility =
            if (scores.isEmpty()) View.VISIBLE else View.GONE

        return view
    }

    private fun onScoreClicked(highScore: HighScore) {
        if (highScore.lat != null && highScore.lon != null) {
            callbackHighScoreClicked?.highScoreItemClicked(highScore.lat, highScore.lon)
        } else {
            SignalManager.getInstance().toast(getString(R.string.toast_score_without_location))
        }
    }
}
