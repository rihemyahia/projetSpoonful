package com.example.spoonful

import android.animation.ValueAnimator
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.animation.PathInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class PlateWheelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val plates = mutableListOf<ImageView>()
    private val stepDeg = 70f            // angle between plates on the wheel
    private var wheelAngle = 0f
    private var step = 0                 // ever-increasing, so the wheel loops forever
    private var animator: ValueAnimator? = null
    private var lastSize = 0

    private val handler = Handler(Looper.getMainLooper())
    private var autoDelay = 3200L
    private var autoPlaying = false
    private val autoRunnable = object : Runnable {
        override fun run() {
            next()
            if (autoPlaying) handler.postDelayed(this, autoDelay)
        }
    }

    val count get() = plates.size
    val index get() = if (count == 0) 0 else ((step % count) + count) % count

    var onPageChanged: ((Int) -> Unit)? = null

    private val detector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vX: Float, vY: Float): Boolean {
            if (abs(vX) < 600f) return false
            if (vX < 0) next() else previous()
            if (autoPlaying) startAutoPlay(autoDelay)   // restart the timer after a manual swipe
            return true
        }
    })

    override fun onTouchEvent(event: MotionEvent): Boolean =
        detector.onTouchEvent(event) || super.onTouchEvent(event)

    fun setPlates(drawables: List<Int>) {
        removeAllViews()
        plates.clear()
        drawables.forEach { res ->
            val iv = ImageView(context).apply {
                setImageResource(res)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            plates.add(iv)
            addView(iv, LayoutParams(300, 300, Gravity.CENTER))
        }
        lastSize = 0
        post { applySizes() }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        post { applySizes() }
    }

    private fun applySizes() {
        if (width == 0 || height == 0 || plates.isEmpty()) return
        // As big as the view allows
        val size = min(width * 0.96f, height * 0.96f).toInt()
        if (size != lastSize) {
            lastSize = size
            plates.forEach {
                it.layoutParams = (it.layoutParams as LayoutParams).apply { width = size; height = size }
            }
        }
        layoutPlates()
    }

    private fun layoutPlates() {
        if (plates.isEmpty() || width == 0) return
        val radius = width * 0.55f
        val period = stepDeg * plates.size
        plates.forEachIndexed { i, v ->
            var delta = (wheelAngle - i * stepDeg) % period
            if (delta > period / 2) delta -= period
            if (delta < -period / 2) delta += period

            val rad = Math.toRadians(delta.toDouble())
            val t = min(1f, abs(delta) / stepDeg)      // 0 = centered, 1 = gone

            v.translationX = (radius * sin(rad)).toFloat()
            v.translationY = (-radius * (1 - cos(rad))).toFloat()   // arcs upward
            v.rotation = delta
            v.scaleX = 1f - 0.4f * t
            v.scaleY = 1f - 0.4f * t
            v.alpha = 1f - t
            v.translationZ = (1f - t) * 10f            // centered plate always on top
            v.visibility = if (t >= 1f) INVISIBLE else VISIBLE
        }
    }

    private fun animateTo(newStep: Int) {
        if (count == 0) return
        step = newStep
        animator?.cancel()
        animator = ValueAnimator.ofFloat(wheelAngle, step * stepDeg).apply {
            duration = 900
            interpolator = PathInterpolator(0.2f, 0f, 0f, 1f)   // smooth ease-out
            addUpdateListener { wheelAngle = it.animatedValue as Float; layoutPlates() }
            start()
        }
        onPageChanged?.invoke(index)
    }

    fun next() = animateTo(step + 1)
    fun previous() = animateTo(step - 1)

    fun startAutoPlay(delayMs: Long = 3200L) {
        autoDelay = delayMs
        autoPlaying = true
        handler.removeCallbacks(autoRunnable)
        handler.postDelayed(autoRunnable, autoDelay)
    }

    fun stopAutoPlay() {
        autoPlaying = false
        handler.removeCallbacks(autoRunnable)
    }

    override fun onDetachedFromWindow() {
        stopAutoPlay()
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}