package com.example.project4

import android.content.Context
import android.content.SharedPreferences
import android.media.SoundPool
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.util.Timer

class MainActivity : AppCompatActivity() {
    private lateinit var gameView: GameView
    private lateinit var model: BrickBreaker
    private lateinit var detector: GestureDetector

    // sound
    private lateinit var pool: SoundPool
    private var hitSoundId: Int = 0

    private var timer: Timer? = null
    private lateinit var task: GameTimerTask

    // storage
    private lateinit var prefs: SharedPreferences
    private var bestScore: Int = 0
    private var lastGameOver = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val window: WindowInsetsControllerCompat =
            WindowCompat.getInsetsController(window, window.decorView)
        window.hide(WindowInsetsCompat.Type.systemBars())

        val width = resources.displayMetrics.widthPixels
        val height = resources.displayMetrics.heightPixels

        model = BrickBreaker(width, height)
        gameView = GameView(this, model)
        setContentView(gameView)

        // sound
        pool = SoundPool.Builder().build()
        hitSoundId = pool.load(this, R.raw.hit, 1)

        // storage
        prefs = getSharedPreferences("project4", Context.MODE_PRIVATE)
        bestScore = prefs.getInt("best", 0)

        // event handling
        val handler = TouchHandler()
        detector = GestureDetector(this, handler)
        detector.setOnDoubleTapListener(handler)

        task = GameTimerTask(this)
        timer = Timer().apply {
            schedule(task, 0L, GameView.DELTA_MS)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return detector.onTouchEvent(event) || super.onTouchEvent(event)
    }

    fun updateModel() {
        model.update(GameView.DELTA_MS.toInt())

        if (model.isPaddleHit()) {
            pool.play(hitSoundId, 1f, 1f, 1, 0, 1f)
        }

        // gameover text
        val over = model.isGameOver()
        if (over && !lastGameOver) {
            val score = model.bricksHit()
            val left  = model.bricksLeft()
            val isNewBest = score > bestScore
            if (isNewBest) {
                bestScore = score
                prefs.edit().putInt("best", bestScore).apply()
            }
            gameView.updateGameOverText(
                score = score,
                left = left,
                best = bestScore,
                isNewBest = isNewBest
            )
        }
        lastGameOver = over
    }

    fun updateView() {
        gameView.postInvalidate()
    }

    inner class TouchHandler :
        GestureDetector.SimpleOnGestureListener() {

        override fun onDown(e: MotionEvent): Boolean {
            return true
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            // start game
            model.startIfNeeded()
            // move paddle
            model.movePaddleTo(e.x)
            return true
        }

        override fun onScroll(
            e1: MotionEvent?, e2: MotionEvent,
            distanceX: Float, distanceY: Float
        ): Boolean {
            model.movePaddleTo(e2.x)
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            model.startIfNeeded()
            model.movePaddleTo(e.x)
            return true
        }
    }

    override fun onPause() {
        super.onPause()
        timer?.cancel()
        timer = null
    }

    override fun onResume() {
        super.onResume()
        if (timer == null) {
            task = GameTimerTask(this)
            timer = Timer().apply {
                schedule(task, 0L, GameView.DELTA_MS)
            }
        }
    }
}