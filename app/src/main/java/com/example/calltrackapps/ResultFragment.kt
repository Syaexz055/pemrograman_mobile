package com.example.calltrackapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class ResultFragment : Fragment() {
    private lateinit var vm: CalViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_result, container, false)
        vm = ViewModelProvider(requireActivity()).get(CalViewModel::class.java)

        val tvCalories = v.findViewById<TextView>(R.id.tv_calories)
        val tvMaintenance = v.findViewById<TextView>(R.id.tv_maintenance)
        val tvNote = v.findViewById<TextView>(R.id.tv_note)
        val btnBack = v.findViewById<Button>(R.id.btn_back)
        val btnSave = v.findViewById<Button>(R.id.btn_save)

        val r = vm.result
        if (r != null) {
            tvCalories.text = "${r.adjusted} kcal"
            tvMaintenance.text = "Maintenance: ${r.maintenance} kcal"
            tvNote.text = "Catatan: ${r.note}"
        } else {
            tvCalories.text = "N/A"
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack() // kembali ke input
        }

        btnSave.setOnClickListener {
            // placeholder: simpan ke SharedPreferences atau DB
            // contoh sederhana:
            // val prefs = requireContext().getSharedPreferences("caltrack", Context.MODE_PRIVATE)
            // prefs.edit().putInt("last_cal", r?.adjusted ?: 0).apply()
        }

        return v
    }
}
