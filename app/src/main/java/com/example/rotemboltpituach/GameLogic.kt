package com.example.rotemboltpituach

import kotlin.random.Random

/** What a single grid cell can contain. */
enum class CellType { EMPTY, PALM, COIN }

class GameLogic {
    companion object {
        const val MAX_LIVES = 3
        const val LANES = 5
        const val ROWS = 9
        const val PLAYER_ROW = ROWS - 1
        const val INITIAL_LANE = LANES / 2
        const val METERS_PER_TICK = 10
        const val POINTS_PER_COIN = 50
    }

    // grid[row][lane]: row 0 is the top of the road, PLAYER_ROW is the bottom
    private val grid = Array(ROWS) { Array(LANES) { CellType.EMPTY } }

    private var tickCount = 0

    var carLane = INITIAL_LANE
        private set

    var lives = MAX_LIVES
        private set

    var coins = 0
        private set

    var distance = 0 // in meters
        private set

    val score: Int
        get() = distance + coins * POINTS_PER_COIN

    val isGameOver: Boolean
        get() = lives == 0

    fun getCell(row: Int, lane: Int): CellType = grid[row][lane]

    fun moveLeft() {
        if (carLane > 0) carLane--
    }

    fun moveRight() {
        if (carLane < LANES - 1) carLane++
    }

    /** One step of the game: everything moves down one row and a new top row appears. */
    fun tick() {
        for (row in ROWS - 1 downTo 1) {
            for (lane in 0 until LANES) {
                grid[row][lane] = grid[row - 1][lane]
            }
        }
        grid[0].fill(CellType.EMPTY)

        // Palms and coins take turns, so they never land on the same cell
        val newItem = if (tickCount % 2 == 0) CellType.PALM else CellType.COIN
        grid[0][Random.nextInt(LANES)] = newItem

        tickCount++
        distance += METERS_PER_TICK
    }

    /** Returns what the scooter is standing on, and clears that cell so it counts only once. */
    fun consumePlayerCell(): CellType {
        val cell = grid[PLAYER_ROW][carLane]
        grid[PLAYER_ROW][carLane] = CellType.EMPTY
        return cell
    }

    fun loseLife() {
        if (lives > 0) lives--
    }

    fun addCoin() {
        coins++
    }
}
