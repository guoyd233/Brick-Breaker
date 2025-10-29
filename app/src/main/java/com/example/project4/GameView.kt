package com.example.project4

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class GameView(
    context: Context,
    private val model: BrickBreaker
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var overScore = 0
    private var overLeft = 0
    private var overBest = 0
    private var overIsNewBest = false

    fun updateGameOverText(score: Int, left: Int, best: Int, isNewBest: Boolean) {
        overScore = score
        overLeft = left
        overBest = best
        overIsNewBest = isNewBest
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)

        // bricks
        val colors = intArrayOf(
            Color.parseColor("#FF0000"), Color.parseColor("#00FF22"), // row 0
            Color.parseColor("#E1FF00"), Color.parseColor("#969696"), // row 1
            Color.parseColor("#006FFF"), Color.parseColor("#FF00CC"), // row 2
            Color.parseColor("#000000"), Color.parseColor("#00FFFF")  // row 3
        )

        for (r in 0 until BrickBreaker.ROWS) {
            val colorA = colors[r * 2]
            val colorB = colors[r * 2 + 1]

            for (c in 0 until BrickBreaker.COLS) {
                if (!model.isAlive(r, c)) continue
                val rect = model.getBricks()[r][c]

                paint.style = Paint.Style.FILL
                paint.color = if (c % 2 == 0) colorA else colorB

                canvas.drawRect(rect, paint)
            }
        }


        // paddle
        val pr = model.getPaddleRect()
        paint.color = Color.BLACK
        paint.style = Paint.Style.FILL
        canvas.drawRect(pr, paint)

        // ball
        paint.color = Color.BLACK
        canvas.drawCircle(model.getBallX(), model.getBallY(), model.getBallR(), paint)

        // gameover
        if (model.isGameOver()) {
            paint.color = Color.BLACK
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = (width * 0.05f)
            val cx = width / 2f
            var y = height * 0.55f
            y += paint.textSize * 1.6f
            canvas.drawText("$overScore bricks hit, $overLeft bricks left", cx, y, paint)
            y += paint.textSize * 1.2f
            val bestLine = if (overIsNewBest) "Best: $overBest (New best score!!)" else "Best: $overBest"
            canvas.drawText(bestLine, cx, y, paint)
        }
    }

    companion object {
        const val DELTA_MS: Long = 16L // 60fps
    }
}