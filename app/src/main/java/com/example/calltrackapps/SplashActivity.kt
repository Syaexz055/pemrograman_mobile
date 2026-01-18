package com.example.calltrackapps

import android.Manifest
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import java.util.Calendar
import java.util.Locale
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat


class SplashActivity : AppCompatActivity() {

    private val TAG = "SplashActivity"

    private val DESIGN_W = 412f
    private val DESIGN_H = 917f

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    companion object {
        private const val LOCATION_REQ_CODE = 1001
    }

    // flag & salam
    // flag & salam
    private var greetingText: String = "Selamat datang"
    private var flagRes: Int = R.drawable.flag_id
    private var animationFinished = false
    private var permissionHandled = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_splash)
        } catch (e: Exception) {
            Log.e(TAG, "setContentView failed: ${e.message}")
            goMain()
            return
        }

        val root: View = findViewById(R.id.root)
        val dot: View = findViewById(R.id.greenDot)
        val welcomeImage: ImageView? = findViewById(R.id.welcomeImage)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)


        // cek permission lokasi
        if (hasLocationPermission()) {
            permissionHandled = true
            loadGreetingWithLocation()
        } else {
            requestLocationPermission()
        }

        root.doOnLayout {
            val sx = root.width.toFloat() / DESIGN_W
            val sy = root.height.toFloat() / DESIGN_H

            fun dx(d: Float) = (d * sx).roundToInt()
            fun dy(d: Float) = (d * sy).roundToInt()
            fun dw(d: Float) = max(1, (d * sx).roundToInt())
            fun dh(d: Float) = max(1, (d * sy).roundToInt())

            val initialXOffsetDp = 0

            val f1 = Frame(157f, -44f, 98f, 89f)
            val f2 = Frame(182f, 435f, 49f, 47f)
            val f3 = Frame(157f, 414f, 98f, 89f)
            val f4 = Frame(176f, 430f, 61f, 58f)
            val hero = Frame(56f, 51f, 301f, 369f)

            val initialX = dx(f1.x) + dpToPx(initialXOffsetDp)
            val initialYBase = dy(f1.y).toFloat()

            val dotLp = FrameLayout.LayoutParams(dw(f1.w), dh(f1.h))
            dot.layoutParams = dotLp

            dot.x = initialX.toFloat()
            dot.y = initialYBase
            dot.translationY = -(root.height.toFloat() * 0.6f + dpToPx(20))

            welcomeImage?.let { img ->
                val imgLp = FrameLayout.LayoutParams(dw(hero.w), dh(hero.h))
                img.layoutParams = imgLp
                img.x = dx(hero.x).toFloat()
                img.y = dy(hero.y).toFloat()
                img.visibility = View.INVISIBLE
                img.scaleType = ImageView.ScaleType.CENTER_CROP
            }

            runSequence(
                dot = dot,
                f2 = f2,
                f3 = f3,
                f4 = f4,
                root = root as ViewGroup,
                dx = ::dx,
                dy = ::dy,
                dw = ::dw,
                dh = ::dh,
                welcomeImage = welcomeImage
            )
        }
    }

    // ===== ANIMASI =====

    private fun runSequence(
        dot: View,
        f2: Frame,
        f3: Frame,
        f4: Frame,
        root: ViewGroup,
        dx: (Float) -> Int,
        dy: (Float) -> Int,
        dw: (Float) -> Int,
        dh: (Float) -> Int,
        welcomeImage: ImageView?
    ) {
        val interp = AccelerateDecelerateInterpolator()

        val speedMultiplier = 1.2f

        val tDrop = (360L * speedMultiplier).toLong()
        val tGrow = (450L * speedMultiplier).toLong()
        val tShrink = (350L * speedMultiplier).toLong()
        val tExpand = (550L * speedMultiplier).toLong()

        fun animateDrop(end: () -> Unit) {
            val startX = dot.x
            val startW = dot.width
            val startH = dot.height
            val startYTrans = dot.translationY

            val targetX = dx(f2.x).toFloat()
            val targetW = dw(f2.w)
            val targetH = dh(f2.h)

            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = tDrop
                interpolator = interp
                addUpdateListener {
                    val t = it.animatedValue as Float
                    dot.x = startX + (targetX - startX) * t
                    dot.translationY = startYTrans * (1f - t)
                    val newW = (startW + (targetW - startW) * t).roundToInt()
                    val newH = (startH + (targetH - startH) * t).roundToInt()
                    val lp = dot.layoutParams as FrameLayout.LayoutParams
                    lp.width = newW
                    lp.height = newH
                    dot.layoutParams = lp
                }
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        dot.translationY = 0f
                        end()
                    }
                })
                start()
            }
        }

        fun animateTo(frame: Frame, dur: Long, end: (() -> Unit)? = null) {
            val startX = dot.x
            val startY = dot.y
            val startW = dot.width
            val startH = dot.height

            val targetX = dx(frame.x).toFloat()
            val targetY = dy(frame.y).toFloat()
            val targetW = dw(frame.w)
            val targetH = dh(frame.h)

            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = dur
                interpolator = interp
                addUpdateListener {
                    val t = it.animatedValue as Float
                    dot.x = startX + (targetX - startX) * t
                    dot.y = startY + (targetY - startY) * t
                    val newW = (startW + (targetW - startW) * t).roundToInt()
                    val newH = (startH + (targetH - startH) * t).roundToInt()
                    val lp = dot.layoutParams as FrameLayout.LayoutParams
                    lp.width = newW
                    lp.height = newH
                    dot.layoutParams = lp
                }
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        end?.invoke()
                    }
                })
                start()
            }
        }

        animateDrop {
            animateTo(f3, tGrow) {
                animateTo(f4, tShrink) {

                    val needed = computeCover(root)
                    val startSize = dot.width

                    ValueAnimator.ofFloat(0f, 1f).apply {
                        duration = tExpand
                        interpolator = interp
                        addUpdateListener {
                            val t = animatedValue as Float
                            val newSize = (startSize + (needed - startSize) * t).roundToInt()
                            val lp = dot.layoutParams as FrameLayout.LayoutParams
                            lp.width = newSize
                            lp.height = newSize
                            dot.layoutParams = lp

                            val centerX = (root.width / 2f) - newSize / 2f
                            val centerY = (root.height / 2f) - newSize / 2f
                            dot.x = centerX
                            dot.y = centerY
                        }
                        addListener(object : AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: android.animation.Animator) {
                                root.setBackgroundColor(Color.parseColor("#04C204"))
                                dot.visibility = View.GONE

                                val delayShowWelcome = 220L
                                root.postDelayed({
                                    welcomeImage?.apply {
                                        layoutParams = FrameLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        x = 0f
                                        y = 0f
                                        alpha = 0f
                                        visibility = View.VISIBLE
                                        animate().alpha(1f).setDuration(350).start()
                                    }

                                    // anim selesai, tandai
                                    root.postDelayed({
                                        animationFinished = true
                                        maybeGoNext()
                                    }, 500)
                                }, delayShowWelcome)
                            }
                        })
                        start()
                    }
                }
            }
        }
    }

    private fun computeCover(root: ViewGroup): Int {
        val diag = hypot(root.width.toDouble(), root.height.toDouble()).toFloat()
        return (diag * 1.2f).roundToInt()
    }

    private fun dpToPx(dp: Int) =
        (dp * resources.displayMetrics.density).roundToInt()

    data class Frame(val x: Float, val y: Float, val w: Float, val h: Float)

    // ===== LOKASI & SALAM =====

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_REQ_CODE
        )
    }

    private fun loadGreetingWithLocation() {
        try {
            fusedLocationClient.getCurrentLocation(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { location ->
                if (location != null) {
                    try {
                        val geocoder = Geocoder(this, Locale.getDefault())
                        val results = geocoder.getFromLocation(
                            location.latitude,
                            location.longitude,
                            1
                        )
                        val address = results?.firstOrNull()
                        val countryCode = address?.countryCode

                        val result = buildGreeting(countryCode)
                        greetingText = result.first
                        flagRes = result.second

                    } catch (e: Exception) {
                        setDefaultGreeting()
                    }
                } else {
                    setDefaultGreeting()
                }
            }.addOnFailureListener {
                setDefaultGreeting()
            }
        } catch (e: SecurityException) {
            setDefaultGreeting()
        }
    }


    private fun buildGreeting(countryCode: String?): Pair<String, Int> {
        return if (countryCode.equals("ID", ignoreCase = true)) {
            Pair("Selamat datang", R.drawable.flag_id)
        } else {
            Pair("Welcome", R.drawable.flag_en)
        }
    }


    private fun setDefaultGreeting() {
        val result = buildGreeting(null)
        greetingText = result.first
        flagRes = result.second
    }


    private fun maybeGoNext() {
        if (animationFinished && permissionHandled) {
            goMain()
        }
    }

    private fun goMain() {
        try {
            val intent = Intent(this, FinalSplashActivity::class.java)
            intent.putExtra("GREETING", greetingText)
            intent.putExtra("FLAG_RES", flagRes)


            val img = findViewById<ImageView>(R.id.welcomeImage)

            val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                this,
                img,
                ViewCompat.getTransitionName(img)!!
            )

            startActivity(intent, options.toBundle())
        } catch (e: Exception) {
            Log.e(TAG, "startActivity failed: ${e.message}")
        } finally {
            // finish langsung oke untuk shared-element
            finish()
        }
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_REQ_CODE &&
            grantResults.isNotEmpty() &&
            grantResults.any { it == PackageManager.PERMISSION_GRANTED }
        ) {
            loadGreetingWithLocation()
        } else {
            setDefaultGreeting()
        }

        // user sudah jawab dialog izin (boleh / nolak)
        permissionHandled = true
        maybeGoNext()
    }
}
