package com.example.calltrackapps

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.transition.TransitionInflater
import android.widget.ImageView


class FinalSplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_final_splash)

        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val img = findViewById<ImageView>(R.id.welcomeImage)
        val imgFlag = findViewById<ImageView>(R.id.imgFlag)


        // set greeting
        val greeting = intent.getStringExtra("GREETING") ?: "Selamat datang"
        tvGreeting.text = greeting

        val flagRes = intent.getIntExtra("FLAG_RES", R.drawable.flag_id)
        imgFlag.setImageResource(flagRes)


        // MULAI ANIMASI
        img.alpha = 0f
        img.scaleX = 0.85f
        img.scaleY = 0.85f

        img.animate()
            .alpha(1f)
            .scaleX(0.8f)
            .scaleY(0.8f)
            .setDuration(1000)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        tvGreeting.alpha = 0f
        tvGreeting.translationY = 40f

        tvGreeting.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(500)
            .setDuration(1000)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        imgFlag.alpha = 0f
        imgFlag.animate()
            .alpha(1f)
            .setStartDelay(400)
            .setDuration(800)
            .start()


        // pindah ke MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 4000)
    }
}


