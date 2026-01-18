package com.example.calltrackapps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider

class InputFragment : Fragment() {
    private lateinit var vm: CalViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_input, container, false)
        vm = ViewModelProvider(requireActivity()).get(CalViewModel::class.java)

        val etAge = v.findViewById<EditText>(R.id.et_age)
        val rgGender = v.findViewById<RadioGroup>(R.id.rg_gender)
        val etHeight = v.findViewById<EditText>(R.id.et_height)
        val etWeight = v.findViewById<EditText>(R.id.et_weight)
        val spinnerActivity = v.findViewById<Spinner>(R.id.spinner_activity)
        val spinnerGoal = v.findViewById<Spinner>(R.id.spinner_goal)
        val btnCalc = v.findViewById<Button>(R.id.btn_calculate)

        // setup adapters
        val activityLabels = resources.getStringArray(R.array.activity_labels)
        val activityAdapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,              // layout di bar
            activityLabels
        )
        activityAdapter.setDropDownViewResource(
            R.layout.spinner_dropdown_item      // layout di dropdown
        )
        spinnerActivity.adapter = activityAdapter

        val goalLabels = resources.getStringArray(R.array.goal_labels)
        val goalAdapter = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item,
            goalLabels
        )
        goalAdapter.setDropDownViewResource(
            R.layout.spinner_dropdown_item
        )
        spinnerGoal.adapter = goalAdapter

        // Restore if previously filled
        if (vm.form.age.isNotEmpty()) etAge.setText(vm.form.age)
        if (vm.form.height.isNotEmpty()) etHeight.setText(vm.form.height)
        if (vm.form.weight.isNotEmpty()) etWeight.setText(vm.form.weight)
        // spinner selections best-effort
        val actValues = resources.getStringArray(R.array.activity_values)
        val actIndex = actValues.indexOf(vm.form.activity)
        if (actIndex >= 0) spinnerActivity.setSelection(actIndex)
        val goalValues = resources.getStringArray(R.array.goal_values)
        val goalIndex = goalValues.indexOf(vm.form.goal)
        if (goalIndex >= 0) spinnerGoal.setSelection(goalIndex)
        if (vm.form.gender == "female") rgGender.check(R.id.rb_female)

        btnCalc.setOnClickListener {
            // save to viewmodel
            vm.form.age = etAge.text.toString().trim()
            vm.form.height = etHeight.text.toString().trim()
            vm.form.weight = etWeight.text.toString().trim()
            vm.form.activity = resources.getStringArray(R.array.activity_values)[spinnerActivity.selectedItemPosition]
            vm.form.goal = resources.getStringArray(R.array.goal_values)[spinnerGoal.selectedItemPosition]
            vm.form.gender = if (rgGender.checkedRadioButtonId == R.id.rb_female) "female" else "male"

            val ok = vm.calculate()
            if (!ok) {
                Toast.makeText(requireContext(), "Isi semua field dengan benar.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ResultFragment())
                .addToBackStack(null)
                .commit()
        }

        return v
    }
}
