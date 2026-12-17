package com.example.shiftbridge.ui.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shiftbridge.R
import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.databinding.ActivityClassScheduleBinding
import com.example.shiftbridge.ui.adapter.ClassPeriodAdapter
import com.example.shiftbridge.ui.viewmodel.MainViewModel
import com.example.shiftbridge.util.DateTimeUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ClassScheduleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClassScheduleBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var classAdapter: ClassPeriodAdapter

    private val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private var selectedDate: String = DateTimeUtils.getTodayDateString()
    private var selectedStartTime: String = "10:00"
    private var selectedEndTime: String = "12:00"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClassScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupDateTimePickers()
        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDateTimePickers() {
        binding.etClassDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
        binding.etClassStartTime.setText(DateTimeUtils.formatDisplayTime(selectedStartTime))
        binding.etClassEndTime.setText(DateTimeUtils.formatDisplayTime(selectedEndTime))

        // Date Picker
        binding.etClassDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    cal.set(year, month, dayOfMonth)
                    selectedDate = dbDateFormat.format(cal.time)
                    binding.etClassDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Start Time Picker
        binding.etClassStartTime.setOnClickListener {
            val parts = selectedStartTime.split(":")
            val hour = if (parts.size == 2) parts[0].toInt() else 10
            val minute = if (parts.size == 2) parts[1].toInt() else 0

            TimePickerDialog(
                this,
                { _, h, m ->
                    selectedStartTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                    binding.etClassStartTime.setText(DateTimeUtils.formatDisplayTime(selectedStartTime))
                },
                hour,
                minute,
                false
            ).show()
        }

        // End Time Picker
        binding.etClassEndTime.setOnClickListener {
            val parts = selectedEndTime.split(":")
            val hour = if (parts.size == 2) parts[0].toInt() else 12
            val minute = if (parts.size == 2) parts[1].toInt() else 0

            TimePickerDialog(
                this,
                { _, h, m ->
                    selectedEndTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                    binding.etClassEndTime.setText(DateTimeUtils.formatDisplayTime(selectedEndTime))
                },
                hour,
                minute,
                false
            ).show()
        }
    }

    private fun setupRecyclerView() {
        classAdapter = ClassPeriodAdapter(
            onDeleteClick = { classPeriod ->
                showDeleteDialog(classPeriod)
            }
        )

        binding.rvClasses.apply {
            layoutManager = LinearLayoutManager(this@ClassScheduleActivity)
            adapter = classAdapter
        }
    }

    private fun setupListeners() {
        binding.btnAddClass.setOnClickListener {
            addClassPeriod()
        }
    }

    private fun addClassPeriod() {
        val className = binding.etClassName.text.toString().trim()
        if (className.isEmpty()) {
            binding.tilClassName.error = getString(R.string.err_empty_class_name)
            return
        } else {
            binding.tilClassName.error = null
        }

        val startMins = DateTimeUtils.parseTimeToMinutes(selectedStartTime)
        val endMins = DateTimeUtils.parseTimeToMinutes(selectedEndTime)
        if (endMins <= startMins) {
            Toast.makeText(this, getString(R.string.err_invalid_times), Toast.LENGTH_SHORT).show()
            return
        }

        val classPeriod = ClassPeriodEntity(
            className = className,
            classDate = selectedDate,
            startTime = selectedStartTime,
            endTime = selectedEndTime
        )

        viewModel.insertClassPeriod(classPeriod) {
            Toast.makeText(this, "Class period saved successfully", Toast.LENGTH_SHORT).show()
            binding.etClassName.setText("")
        }
    }

    private fun observeData() {
        viewModel.allClassPeriods.observe(this) { classPeriods ->
            if (classPeriods.isNullOrEmpty()) {
                binding.layoutEmptyClasses.visibility = View.VISIBLE
                binding.rvClasses.visibility = View.GONE
            } else {
                binding.layoutEmptyClasses.visibility = View.GONE
                binding.rvClasses.visibility = View.VISIBLE
                classAdapter.submitList(classPeriods)
            }
        }
    }

    private fun showDeleteDialog(classPeriod: ClassPeriodEntity) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.btn_delete))
            .setMessage(getString(R.string.dialog_delete_confirm))
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                viewModel.deleteClassPeriod(classPeriod) {
                    Toast.makeText(this, "Class period deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.dialog_no), null)
            .show()
    }
}