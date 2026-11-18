package com.example.rotemboltpituach

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.VibratorManager
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private val gameLogic = GameLogic()

    private lateinit var roadContainer: FrameLayout
    private lateinit var playerCarView: ImageView
    private lateinit var heart1View: ImageView
    private lateinit var heart2View: ImageView
    private lateinit var heart3View: ImageView
    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button
    private lateinit var laneDivider1: View
    private lateinit var laneDivider2: View

    private val obstacleViews = mutableMapOf<Long, ImageView>()

    private val handler = Handler(Looper.getMainLooper())
    private var isGameRunning = false
    private var spawnTickCounter = 0

    // Frame rate (~60 FPS)
    private val frameDelayMs = 16L

    private val gameLoopRunnable = object : Runnable {
        override fun run() {
            if (isGameRunning) {
                tickGame()
                handler.postDelayed(this, frameDelayMs)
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

        initViews()
        setupListeners()
    }

    private fun initViews() {
        roadContainer = findViewById(R.id.roadContainer)
        playerCarView = findViewById(R.id.playerCar)
        heart1View = findViewById(R.id.heart1)
        heart2View = findViewById(R.id.heart2)
        heart3View = findViewById(R.id.heart3)
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)
        laneDivider1 = findViewById(R.id.laneDivider1)
        laneDivider2 = findViewById(R.id.laneDivider2)

        roadContainer.post {
            setupRoadLayout()
            updateCarPosition()
        }
    }

    private fun setupListeners() {
        btnLeft.setOnClickListener {
            if (gameLogic.moveLeft()) {
                updateCarPosition()
            }
        }

        btnRight.setOnClickListener {
            if (gameLogic.moveRight()) {
                updateCarPosition()
            }
        }
    }

    private fun setupRoadLayout() {
        val roadWidth = roadContainer.width.toFloat()
        if (roadWidth <= 0f) return

        val laneWidth = roadWidth / GameLogic.TOTAL_LANES
        laneDivider1.x = laneWidth - (laneDivider1.width / 2f)
        laneDivider2.x = (laneWidth * 2) - (laneDivider2.width / 2f)
    }

    private fun getLaneCenterX(lane: Int): Float {
        val roadWidth = roadContainer.width.toFloat()
        val laneWidth = roadWidth / GameLogic.TOTAL_LANES
        return (lane * laneWidth) + (laneWidth / 2f)
    }

    private fun updateCarPosition() {
        val roadWidth = roadContainer.width
        val roadHeight = roadContainer.height
        if (roadWidth <= 0 || roadHeight <= 0) return

        val carWidth = playerCarView.width.takeIf { it > 0 } ?: dpToPx(54)
        val carHeight = playerCarView.height.takeIf { it > 0 } ?: dpToPx(90)

        playerCarView.x = getLaneCenterX(gameLogic.carLane) - (carWidth / 2f)
        playerCarView.y = (roadHeight - carHeight - dpToPx(16)).toFloat()
    }

    private fun tickGame() {
        val roadWidth = roadContainer.width
        val roadHeight = roadContainer.height.toFloat()
        if (roadWidth <= 0 || roadHeight <= 0f) return

        // 1. Check if road layout dividers & car need initial positioning
        if (laneDivider1.x == 0f) {
            setupRoadLayout()
            updateCarPosition()
        }

        val obstacleWidthPx = dpToPx(54)
        val obstacleHeightPx = dpToPx(78)

        // 2. Obstacle Spawning (~every 90 frames / 1.5 sec)
        spawnTickCounter++
        if (spawnTickCounter >= 90) {
            spawnTickCounter = 0
            val startY = -obstacleHeightPx.toFloat()
            val newObs = gameLogic.spawnObstacle(startY)
            createObstacleView(newObs, obstacleWidthPx, obstacleHeightPx)
        }

        // 3. Update Obstacle Positions
        val speedPx = dpToPx(6).toFloat()
        val removedObstacles = gameLogic.updateObstaclePositions(speedPx, roadHeight)
        for (removed in removedObstacles) {
            val view = obstacleViews.remove(removed.id)
            if (view != null) {
                roadContainer.removeView(view)
            }
        }

        // Update remaining obstacle Views on screen
        for (obs in gameLogic.activeObstacles) {
            obstacleViews[obs.id]?.y = obs.y
        }

        // 4. Collision Detection
        val carTop = playerCarView.y
        val carBottom = carTop + playerCarView.height

        val collidedObstacle = gameLogic.checkCollision(
            carTop = carTop,
            carBottom = carBottom,
            obstacleHeight = obstacleHeightPx.toFloat(),
        )

        if (collidedObstacle != null) {
            handleCollision()
        }
    }

    private fun createObstacleView(obs: ObstacleData, widthPx: Int, heightPx: Int) {
        val obsView = ImageView(this).apply {
            setImageResource(R.drawable.ic_palm_tree)
            layoutParams = FrameLayout.LayoutParams(widthPx, heightPx)
            x = getLaneCenterX(obs.lane) - (widthPx / 2f)
            y = obs.y
            contentDescription = getString(R.string.cd_palm_obstacle)
        }
        roadContainer.addView(obsView)
        obstacleViews[obs.id] = obsView
    }

    private fun handleCollision() {
        triggerVibration()

        val remainingLives = gameLogic.deductLife()
        updateHeartsUI(remainingLives)

        if (remainingLives > 0) {
            Toast.makeText(this, getString(R.string.toast_collision), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, getString(R.string.toast_game_reset), Toast.LENGTH_SHORT).show()
            resetGameLivesAndClearObstacles()
        }
    }

    private fun updateHeartsUI(lives: Int) {
        heart1View.visibility = if (lives >= 1) View.VISIBLE else View.INVISIBLE
        heart2View.visibility = if (lives >= 2) View.VISIBLE else View.INVISIBLE
        heart3View.visibility = if (lives >= 3) View.VISIBLE else View.INVISIBLE
    }

    private fun resetGameLivesAndClearObstacles() {
        gameLogic.resetLives()
        updateHeartsUI(gameLogic.lives)

        // Clear all obstacles from screen & logic
        for ((_, view) in obstacleViews) {
            roadContainer.removeView(view)
        }
        obstacleViews.clear()
        gameLogic.clearObstacles()
        spawnTickCounter = 0
    }

    @SuppressLint("MissingPermission")
    private fun triggerVibration() {
        try {
            val vibratorManager = getSystemService(VibratorManager::class.java)
            val vibrator = vibratorManager.defaultVibrator
            vibrator.vibrate(VibrationEffect.createOneShot(150L, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onResume() {
        super.onResume()
        startGameLoop()
    }

    override fun onPause() {
        super.onPause()
        stopGameLoop()
    }

    private fun startGameLoop() {
        if (!isGameRunning) {
            isGameRunning = true
            handler.removeCallbacks(gameLoopRunnable)
            handler.post(gameLoopRunnable)
        }
    }

    private fun stopGameLoop() {
        isGameRunning = false
        handler.removeCallbacks(gameLoopRunnable)
    }
}