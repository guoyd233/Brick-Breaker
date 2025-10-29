package com.example.project4

import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

class BrickBreaker(
    private val screenW: Int,
    private val screenH: Int
) {
    private val bricksAlive = Array(ROWS) { BooleanArray(COLS) { true } }
    private val bricksRect = Array(ROWS) { Array(COLS) { RectF() } }

    private val brickW: Float
    private val brickH: Float

    // paddle
    private val paddleW = screenW * 0.3f
    private val paddleH = screenH * 0.02f
    private val paddleY = screenH - screenH * 0.08f
    private var paddleLeft = (screenW - paddleW) / 2f

    // ball
    private val ballR = max(8f, screenW * 0.018f)
    private var ballX = screenW / 2f
    private var ballY = 0f
    private val speed = screenW * 0.5f / 1000f
    private var vx = +speed
    private var vy = +speed

    private var started = false
    private var gameOver = false
    private var bricksHitCount = 0
    private var paddleHitFlag = false

    init {
        brickW = screenW.toFloat() / COLS
        brickH = screenH * 0.03f

        var y = 0f
        for (r in 0 until ROWS) {
            var x = 0f
            for (c in 0 until COLS) {
                bricksRect[r][c].set(x, y, x + brickW, y + brickH)
                x += brickW
            }
            y += brickH
        }

        // ball
        ballY = (y + screenH * 0.05f)
        ballX = screenW / 2f // 45
        vx = +speed
        vy = +speed
    }

    fun getBricks(): Array<Array<RectF>> = bricksRect
    fun isAlive(r: Int, c: Int): Boolean = bricksAlive[r][c]
    fun getPaddleRect(): RectF = RectF(paddleLeft, paddleY, paddleLeft + paddleW, paddleY + paddleH)
    fun getBallX(): Float = ballX
    fun getBallY(): Float = ballY
    fun getBallR(): Float = ballR

    fun bricksHit(): Int = bricksHitCount
    fun bricksLeft(): Int {
        var left = 0
        for (r in 0 until ROWS) for (c in 0 until COLS) if (bricksAlive[r][c]) left++
        return left
    }

    fun isGameOver(): Boolean = gameOver
    fun isStarted(): Boolean = started

    fun isPaddleHit(): Boolean {
        val t = paddleHitFlag
        paddleHitFlag = false
        return t
    }

    fun startIfNeeded() {
        if (!started && !gameOver) {
            started = true
        }
    }

    fun movePaddleTo(x: Float) {
        val half = paddleW / 2f
        paddleLeft = x - half
        paddleLeft = min(paddleLeft, (screenW - paddleW))
        paddleLeft = max(paddleLeft, 0f)
    }

    fun update(dtMs: Int) {
        if (!started || gameOver) return

        // normal move
        var nextX = ballX + vx * dtMs
        var nextY = ballY + vy * dtMs

        // hit wall
        if (nextX - ballR < 0f) {
            nextX = ballR
            vx = abs(vx)
        } else if (nextX + ballR > screenW) {
            nextX = screenW - ballR
            vx = -abs(vx)
        }
        if (nextY - ballR < 0f) {
            nextY = ballR
            vy = abs(vy)
        }

        // hit paddle
        val p = getPaddleRect()
        if (vy > 0f && nextY + ballR >= p.top && ballX in p.left..p.right) {
            nextY = p.top - ballR
            val centerDiff = (ballX - (p.left + p.width() / 2f))
            vx = speed * sign(if (centerDiff == 0f) 1f else centerDiff)
            vy = -abs(speed)
            paddleHitFlag = true
        }

        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                if (!bricksAlive[r][c]) continue
                val brickRect = bricksRect[r][c]

                if (intersectsRect(nextX, nextY, ballR, brickRect)) {
                    bricksAlive[r][c] = false
                    bricksHitCount++

                    val hitFromTopOrBottom = (ballY <= brickRect.top || ballY >= brickRect.bottom)
                    if (hitFromTopOrBottom) {
                        vy = -vy
                    } else {
                        vx = -vx
                    }
                    return
                }
            }
        }


        ballX = nextX
        ballY = nextY
        if (ballY - ballR > screenH) {
            started = false
            gameOver = true
        }
    }

    private fun intersectsRect(cx: Float, cy: Float, r: Float, rect: RectF): Boolean {
        val closestX = min(max(cx, rect.left), rect.right)
        val closestY = min(max(cy, rect.top), rect.bottom)
        val dx = cx - closestX
        val dy = cy - closestY
        return dx * dx + dy * dy <= r * r
    }

    companion object {
        const val ROWS = 4
        const val COLS = 6
    }
}