package com.example.spoonful

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.transition.TransitionManager
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.spoonful.persistance.UserPersistant
import com.google.android.material.button.MaterialButton

class IntroActivity : AppCompatActivity() {

    private lateinit var wheel: PlateWheelView
    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var dotsContainer: LinearLayout
    private val dots = mutableListOf<View>()

    // Load titles and subtitles from strings.xml for multi-language support
    private val titles by lazy {
        listOf(
            getString(R.string.intro_title_1),
            getString(R.string.intro_title_2),
            getString(R.string.intro_title_3),
            getString(R.string.intro_title_4)
        )
    }
    private val subtitles by lazy {
        listOf(
            getString(R.string.intro_subtitle_1),
            getString(R.string.intro_subtitle_2),
            getString(R.string.intro_subtitle_3),
            getString(R.string.intro_subtitle_4)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge with a transparent status bar
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        setContentView(R.layout.activity_intro)

        val root = findViewById<View>(R.id.root)
        WindowCompat.getInsetsController(window, root).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        wheel = findViewById(R.id.plateWheel)
        tvTitle = findViewById(R.id.tvTitle)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        dotsContainer = findViewById(R.id.dots)
        val btnStart = findViewById<MaterialButton>(R.id.btnStart)

        wheel.setPlates(
            listOf(R.drawable.plate1, R.drawable.plate2, R.drawable.plate3, R.drawable.plate4)
        )

        buildDots()
        setTexts(0)
        selectDot(0)

        wheel.onPageChanged = { i ->
            animateTexts(i)
            selectDot(i)
        }

        btnStart.setOnClickListener {
            // 1. Save to Database that onboarding is done
            val userPersistant = UserPersistant(this)
            userPersistant.setOnboardingDone() // <-- The method we wrote earlier

            // 2. Go to Login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        } }

    override fun onResume() {
        super.onResume()
        wheel.startAutoPlay(3200)
    }

    override fun onPause() {
        wheel.stopAutoPlay()
        super.onPause()
    }

    // ---------- Texts ----------
    private fun setTexts(i: Int) {
        tvTitle.text = titles[i]
        tvSubtitle.text = subtitles[i]
    }

    private fun animateTexts(i: Int) {
        tvTitle.animate().alpha(0f).setDuration(180).withEndAction {
            setTexts(i)
            tvTitle.animate().alpha(1f).setDuration(260).start()
            tvSubtitle.animate().alpha(1f).setDuration(260).start()
        }.start()
        tvSubtitle.animate().alpha(0f).setDuration(180).start()
    }

    // ---------- Dots ----------
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildDots() {
        repeat(wheel.count) {
            val d = View(this).apply {
                background = ContextCompat.getDrawable(this@IntroActivity, R.drawable.bg_dot)
                layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply {
                    marginStart = dp(4); marginEnd = dp(4)
                }
            }
            dots.add(d)
            dotsContainer.addView(d)
        }
    }

    private fun selectDot(selected: Int) {
        TransitionManager.beginDelayedTransition(dotsContainer)   // animates the width change
        dots.forEachIndexed { i, d ->
            d.layoutParams = (d.layoutParams as LinearLayout.LayoutParams).apply {
                width = if (i == selected) dp(26) else dp(8)
            }
            d.alpha = if (i == selected) 1f else 0.5f
        }
    }
}