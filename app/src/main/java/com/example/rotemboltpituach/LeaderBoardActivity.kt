package com.example.rotemboltpituach

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** Holds the two fragments and connects them. The fragments do not know each other. */
class LeaderBoardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_leader_board)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.leaderBoardRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initFragments(savedInstanceState)
    }

    private fun initFragments(savedInstanceState: Bundle?) {
        // When the activity is recreated, Android restores the fragments by itself
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .add(R.id.frameList, HighScoreFragment(), Constants.FragmentTags.TAG_HIGH_SCORE)
                .add(R.id.frameMap, MapFragment(), Constants.FragmentTags.TAG_MAP)
                .commitNow()
        }

        val highScoreFragment = supportFragmentManager
            .findFragmentByTag(Constants.FragmentTags.TAG_HIGH_SCORE) as HighScoreFragment
        val mapFragment = supportFragmentManager
            .findFragmentByTag(Constants.FragmentTags.TAG_MAP) as MapFragment

        highScoreFragment.callbackHighScoreClicked = object : Callback_HighScoreClicked {
            override fun highScoreItemClicked(lat: Double, lon: Double) {
                mapFragment.zoom(lat, lon)
            }
        }
    }
}
