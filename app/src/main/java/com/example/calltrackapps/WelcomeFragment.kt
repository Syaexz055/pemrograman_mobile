package com.example.calltrackapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class WelcomeFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_welcome, container, false)
        val btn = v.findViewById<Button>(R.id.btn_start)
        btn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, InputFragment())
                .addToBackStack(null)
                .commit()
        }
        return v
    }
}
