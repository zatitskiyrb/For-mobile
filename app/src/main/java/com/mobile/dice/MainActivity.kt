package com.mobile.dice

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.mobile.dice.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val shakeDetector = ShakeDetector { roll() }
    private var isAnimating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRoll.setOnClickListener { roll() }
        ShakeDetector.register(this, shakeDetector)
    }

    private fun roll() {
        if (isAnimating) return
        isAnimating = true

        vibrate()

        val newFace = (1..6).random()

        binding.diceView.animate()
            .rotationBy(360f)
            .scaleX(0.75f)
            .scaleY(0.75f)
            .setDuration(200)
            .withEndAction {
                binding.diceView.face = newFace
                binding.tvResult.text = newFace.toString()

                binding.diceView.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .setInterpolator(OvershootInterpolator())
                    .withEndAction { isAnimating = false }
                    .start()
            }
            .start()
    }

    @Suppress("DEPRECATION")
    private fun vibrate() {
        val v = getSystemService(VIBRATOR_SERVICE) as? Vibrator ?: return
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            v.vibrate(40)
        }
    }

    override fun onResume() {
        super.onResume()
        ShakeDetector.register(this, shakeDetector)
    }

    override fun onPause() {
        super.onPause()
        ShakeDetector.unregister(this, shakeDetector)
    }
}
