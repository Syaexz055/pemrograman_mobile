package com.example.calltrackapps

import androidx.lifecycle.ViewModel
import kotlin.math.roundToInt

data class CalForm(
    var age: String = "",
    var gender: String = "male",
    var height: String = "",
    var weight: String = "",
    var activity: String = "1.2",
    var goal: String = "maintain"
)

data class CalResult(
    val maintenance: Int,
    val adjusted: Int,
    val note: String
)

class CalViewModel : ViewModel() {
    val form = CalForm()
    var result: CalResult? = null

    fun calculate(): Boolean {
        val age = form.age.toIntOrNull()
        val h = form.height.toDoubleOrNull()
        val w = form.weight.toDoubleOrNull()
        val activity = form.activity.toDoubleOrNull()

        if (age == null || h == null || w == null || activity == null) return false

        val bmr = if (form.gender == "male") {
            10.0 * w + 6.25 * h - 5.0 * age + 5.0
        } else {
            10.0 * w + 6.25 * h - 5.0 * age - 161.0
        }

        val maintenance = (bmr * activity).roundToInt()
        var adjusted = maintenance
        val note = when (form.goal) {
            "diet" -> {
                adjusted = maintenance - 500
                "Defisit -500 kcal untuk menurunkan berat badan."
            }
            "bulk" -> {
                adjusted = maintenance + 250
                "Surplus +250 kcal untuk menambah massa otot."
            }
            else -> "Menjaga berat badan."
        }

        if (adjusted < 1200) adjusted = 1200
        result = CalResult(maintenance, adjusted, note)
        return true
    }
}
