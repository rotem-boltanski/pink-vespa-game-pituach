package com.example.rotemboltpituach

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Connects the list of scores to the rows of the RecyclerView. */
class HighScoreAdapter(
    private val scores: List<HighScore>,
    private val onClick: (HighScore) -> Unit
) : RecyclerView.Adapter<HighScoreAdapter.ScoreViewHolder>() {

    /** Holds the views of one row, so findViewById runs only when a row is created. */
    class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtRank: TextView = itemView.findViewById(R.id.txtRank)
        val txtScore: TextView = itemView.findViewById(R.id.txtScore)
        val txtDetails: TextView = itemView.findViewById(R.id.txtDetails)
    }

    override fun getItemCount(): Int = scores.size

    // Creates a new empty row
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_high_score, parent, false)
        return ScoreViewHolder(view)
    }

    // Fills a row (new or recycled) with the score in this position
    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        val highScore = scores[position]
        val context = holder.itemView.context

        holder.txtRank.text = context.getString(R.string.rank_format, position + 1)
        holder.txtScore.text = context.getString(R.string.score_format, highScore.score)
        holder.txtDetails.text =
            context.getString(R.string.details_format, highScore.distance, highScore.coins)
        holder.itemView.setOnClickListener { onClick(highScore) }
    }
}
