package com.example.rotemboltpituach

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MenuActivity : AppCompatActivity() {

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                SignalManager.getInstance().toast(getString(R.string.toast_no_location))
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.menuRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnSlow).setOnClickListener { startGame(GameMode.BUTTONS_SLOW) }
        findViewById<Button>(R.id.btnFast).setOnClickListener { startGame(GameMode.BUTTONS_FAST) }
        findViewById<Button>(R.id.btnSensors).setOnClickListener { startGame(GameMode.SENSORS) }
        findViewById<Button>(R.id.btnHighScores).setOnClickListener {
            startActivity(Intent(this, LeaderBoardActivity::class.java))
        }

        if (!LocationHelper.hasPermission(this)) {
            locationPermissionLauncher.launch(LocationHelper.PERMISSION)
        }
    }

    private fun startGame(mode: GameMode) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(MainActivity.EXTRA_MODE, mode.name)
        startActivity(intent)
    }
}
