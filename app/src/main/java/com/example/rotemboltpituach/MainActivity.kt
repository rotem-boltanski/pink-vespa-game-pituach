package com.example.rotemboltpituach

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MODE = "EXTRA_MODE"
    }

    private val gameLogic = GameLogic()
    private lateinit var gameMode: GameMode
    private var tickDelayMs = 0L
    private var tiltDetector: TiltDetector? = null // only in sensors mode

    private lateinit var roadContainer: LinearLayout
    private lateinit var hearts: List<ImageView>
    private lateinit var txtCoins: TextView
    private lateinit var txtDistance: TextView
    private lateinit var soundPlayer: SoundPlayer
    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button

    // cellViews[row][lane] shows gameLogic.getCell(row, lane)
    private lateinit var cellViews: List<List<ImageView>>

    private val handler = Handler(Looper.getMainLooper())

    private val gameLoop = object : Runnable {
        override fun run() {
            gameLogic.tick()
            handlePlayerCell()
            render()
            if (!gameLogic.isGameOver) {
                handler.postDelayed(this, tickDelayMs)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        gameMode = GameMode.valueOf(intent.getStringExtra(EXTRA_MODE) ?: GameMode.BUTTONS_SLOW.name)
        tickDelayMs = gameMode.tickDelayMs
        soundPlayer = SoundPlayer(this)
        findViews()
        buildRoad()
        setupControls()
        render()
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(gameLoop, tickDelayMs)
        tiltDetector?.start()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(gameLoop)
        tiltDetector?.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }

    private fun findViews() {
        txtCoins = findViewById(R.id.txtCoins)
        txtDistance = findViewById(R.id.txtDistance)
        roadContainer = findViewById(R.id.roadContainer)
        hearts = listOf(findViewById(R.id.heart1), findViewById(R.id.heart2), findViewById(R.id.heart3))
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)
    }

    /** Creates one vertical column per lane, each holding one ImageView per row. */
    private fun buildRoad() {
        val columns = List(GameLogic.LANES) { createColumn() }

        cellViews = List(GameLogic.ROWS) {
            List(GameLogic.LANES) { lane ->
                val cell = ImageView(this)
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
                columns[lane].addView(cell, params)
                cell
            }
        }
    }

    private fun createColumn(): LinearLayout {
        val column = LinearLayout(this)
        column.orientation = LinearLayout.VERTICAL
        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        roadContainer.addView(column, params)
        return column
    }

    private fun setupControls() {
        if (gameMode == GameMode.SENSORS) {
            findViewById<View>(R.id.controlsLayout).visibility = View.GONE
            initTiltDetector()
        } else {
            btnLeft.setOnClickListener { movePlayerLeft() }
            btnRight.setOnClickListener { movePlayerRight() }
        }
    }

    private fun initTiltDetector() {
        tiltDetector = TiltDetector(this, object : Callback_Tilt {
            override fun tiltLeft() = movePlayerLeft()

            override fun tiltRight() = movePlayerRight()

            override fun speedChanged(tickDelayMs: Long) {
                this@MainActivity.tickDelayMs = tickDelayMs
            }
        })
    }

    private fun movePlayerLeft() {
        gameLogic.moveLeft()
        onPlayerMoved()
    }

    private fun movePlayerRight() {
        gameLogic.moveRight()
        onPlayerMoved()
    }

    private fun onPlayerMoved() {
        if (gameLogic.isGameOver) return
        handlePlayerCell()
        render()
    }

    private fun handlePlayerCell() {
        when (gameLogic.consumePlayerCell()) {
            CellType.PALM -> handleCrash()
            CellType.COIN -> gameLogic.addCoin()
            CellType.EMPTY -> Unit
        }
    }

    private fun handleCrash() {
        soundPlayer.playCrash()
        SignalManager.getInstance().vibrate()
        gameLogic.loseLife()
        if (gameLogic.isGameOver) {
            SignalManager.getInstance().toast(getString(R.string.toast_game_over, gameLogic.score))
            saveScore()
            finish() // closes this screen and returns to the menu
        } else {
            SignalManager.getInstance().toast(getString(R.string.toast_collision))
        }
    }

    private fun saveScore() {
        val location = LocationHelper.getLastKnownLocation(this)
        HighScoresManager.addScore(
            HighScore(
                score = gameLogic.score,
                distance = gameLogic.distance,
                coins = gameLogic.coins,
                lat = location?.latitude,
                lon = location?.longitude
            )
        )
    }

    /** Draws the current state of GameLogic. The only function that changes what is on the road. */
    private fun render() {
        for (row in 0 until GameLogic.ROWS) {
            for (lane in 0 until GameLogic.LANES) {
                val isPlayer = row == GameLogic.PLAYER_ROW && lane == gameLogic.carLane
                val image = if (isPlayer) {
                    R.drawable.ic_scooter
                } else {
                    when (gameLogic.getCell(row, lane)) {
                        CellType.PALM -> R.drawable.ic_palm_tree
                        CellType.COIN -> R.drawable.ic_coin
                        CellType.EMPTY -> 0 // 0 = no image
                    }
                }
                cellViews[row][lane].setImageResource(image)
            }
        }

        txtCoins.text = getString(R.string.coins_format, gameLogic.coins)
        txtDistance.text = getString(R.string.distance_format, gameLogic.distance)

        hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameLogic.lives) View.VISIBLE else View.INVISIBLE
        }
    }
}
