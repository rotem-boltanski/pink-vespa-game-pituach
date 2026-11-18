package com.example.rotemboltpituach

import kotlin.random.Random

data class ObstacleData(
    val id: Long,
    val lane: Int,
    var y: Float,
    var hasCollided: Boolean = false
)

class GameLogic {
    companion object {
        const val MAX_LIVES = 3
        const val TOTAL_LANES = 3
        const val INITIAL_LANE = 1 // 0 = left, 1 = center, 2 = right
    }

    var carLane: Int = INITIAL_LANE
        private set

    var lives: Int = MAX_LIVES
        private set

    val activeObstacles = mutableListOf<ObstacleData>()

    private var nextObstacleId = 0L

    fun moveLeft(): Boolean {
        if (carLane > 0) {
            carLane--
            return true
        }
        return false
    }

    fun moveRight(): Boolean {
        if (carLane < TOTAL_LANES - 1) {
            carLane++
            return true
        }
        return false
    }

    fun spawnObstacle(startY: Float): ObstacleData {
        val lane = Random.nextInt(TOTAL_LANES)
        val obstacle = ObstacleData(nextObstacleId++, lane, startY)
        activeObstacles.add(obstacle)
        return obstacle
    }

    fun updateObstaclePositions(speed: Float, maxY: Float): List<ObstacleData> {
        val removed = mutableListOf<ObstacleData>()
        val iterator = activeObstacles.iterator()
        while (iterator.hasNext()) {
            val obs = iterator.next()
            obs.y += speed
            if (obs.y > maxY) {
                removed.add(obs)
                iterator.remove()
            }
        }
        return removed
    }

    fun checkCollision(
        carTop: Float,
        carBottom: Float,
        obstacleHeight: Float
    ): ObstacleData? {
        for (obs in activeObstacles) {
            if (obs.lane == carLane && !obs.hasCollided) {
                val obsTop = obs.y
                val obsBottom = obs.y + obstacleHeight
                if (obsBottom >= carTop && obsTop <= carBottom) {
                    obs.hasCollided = true
                    return obs
                }
            }
        }
        return null
    }

    fun deductLife(): Int {
        if (lives > 0) {
            lives--
        }
        return lives
    }

    fun resetLives() {
        lives = MAX_LIVES
    }

    fun clearObstacles() {
        activeObstacles.clear()
    }
}