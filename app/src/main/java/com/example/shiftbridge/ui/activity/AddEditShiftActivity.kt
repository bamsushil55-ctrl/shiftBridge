package com.example.shiftbridge.ui.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.shiftbridge.R
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.databinding.ActivityAddEditShiftBinding
import com.example.shiftbridge.ui.viewmodel.MainViewModel
import com.example.shiftbridge.util.DateTimeUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditShiftActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SHIFT_ID = "extra_shift_id"
    }

    private lateinit var binding: ActivityAddEditShiftBinding
    private val viewModel: MainViewModel by viewModels()

    private var currentShiftId: Int = 0
    private var isEditMode: Boolean = false

    private val calendar = Calendar.getInstance()
    private val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dbTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    private var selectedDate: String = DateTimeUtils.getTodayDateString()
    private var selectedStartTime: String = "09:00"
    private var selectedEndTime: String = "17:00"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditShiftBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        checkIntentExtras()
        setupDateTimePickers()
        setupListeners()
        updateDurationAndCheckConflict()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun checkIntentExtras() {
        currentShiftId = intent.getIntExtra(EXTRA_SHIFT_ID, 0)
        if (currentShiftId > 0) {
            isEditMode = true
            binding.toolbar.title = getString(R.string.title_edit_shift)
            binding.btnSaveShift.text = getString(R.string.btn_save_shift)
            binding.btnDeleteShift.visibility = View.VISIBLE
            loadExistingShiftData()
        } else {
            isEditMode = false
            binding.toolbar.title = getString(R.string.title_add_shift)
            binding.btnDeleteShift.visibility = View.GONE
            // Set initial defaults
            binding.etShiftDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
            binding.etStartTime.setText(DateTimeUtils.formatDisplayTime(selectedStartTime))
            binding.etEndTime.setText(DateTimeUtils.formatDisplayTime(selectedEndTime))
        }
    }

    private fun loadExistingShiftData() {
        lifecycleScope.launch {
            val shift = viewModel.getShiftById(currentShiftId)
            shift?.let {
                binding.etWorkplace.setText(it.workplace)
                selectedDate = it.shiftDate
                selectedStartTime = it.startTime
                selectedEndTime = it.endTime

                binding.etShiftDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
                binding.etStartTime.setText(DateTimeUtils.formatDisplayTime(selectedStartTime))
                binding.etEndTime.setText(DateTimeUtils.formatDisplayTime(selectedEndTime))
                binding.etNotes.setText(it.note ?: "")

                when (it.status.uppercase()) {
                    "COMPLETED" -> binding.toggleGroupStatus.check(R.id.btnStatusCompleted)
                    "CANCELLED" -> binding.toggleGroupStatus.check(R.id.btnStatusCancelled)
                    else -> binding.toggleGroupStatus.check(R.id.btnStatusPlanned)
                }

                updateDurationAndCheckConflict()
            }
        }
    }

    private fun setupDateTimePickers() {
        // Date Picker
        binding.etShiftDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val dpd = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    cal.set(year, month, dayOfMonth)
                    selectedDate = dbDateFormat.format(cal.time)
                    binding.etShiftDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
                    updateDurationAndCheckConflict()
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dpd.show()
        }

        // Start Time Picker
        binding.etStartTime.setOnClickListener {
            val parts = selectedStartTime.split(":")
            val hour = if (parts.size == 2) parts[0].toInt() else 9
            val minute = if (parts.size == 2) parts[1].toInt() else 0

            TimePickerDialog(
                this,
                { _, h, m ->
                    selectedStartTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                    binding.etStartTime.setText(DateTimeUtils.formatDisplayTime(selectedStartTime))
                    updateDurationAndCheckConflict()
                },
                hour,
                minute,
                false
            ).show()
        }

        // End Time Picker
        binding.etEndTime.setOnClickListener {
            val parts = selectedEndTime.split(":")
            val hour = if (parts.size == 2) parts[0].toInt() else 17
            val minute = if (parts.size == 2) parts[1].toInt() else 0

            TimePickerDialog(
                this,
                { _, h, m ->
                    selectedEndTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                    binding.etEndTime.setText(DateTimeUtils.formatDisplayTime(selectedEndTime))
                    updateDurationAndCheckConflict()
                },
                hour,
                minute,
                false
            ).show()
        }
    }

    private fun updateDurationAndCheckConflict() {
        val durationText = DateTimeUtils.formatDurationText(selectedStartTime, selectedEndTime)
        binding.tvCalculatedDuration.text = "${getString(R.string.label_duration)}: $durationText"

        val startMins = DateTimeUtils.parseTimeToMinutes(selectedStartTime)
        val endMins = DateTimeUtils.parseTimeToMinutes(selectedEndTime)

        if (endMins <= startMins) {
            binding.tilEndTime.error = getString(R.string.err_invalid_times)
            binding.cardConflictWarning.visibility = View.GONE
            return
        } else {
            binding.tilEndTime.error = null
        }

        // Async Conflict Check
        lifecycleScope.launch {
            val conflictingClass = viewModel.checkConflict(selectedDate, selectedStartTime, selectedEndTime)
            if (conflictingClass != null) {
                val classStartFmt = DateTimeUtils.formatDisplayTime(conflictingClass.startTime)
                val classEndFmt = DateTimeUtils.formatDisplayTime(conflictingClass.endTime)
                binding.tvConflictDetails.text = getString(
                    R.string.conflict_warning_msg,
                    conflictingClass.className,
                    classStartFmt,
                    classEndFmt
                )
                binding.cardConflictWarning.visibility = View.VISIBLE
            } else {
                binding.cardConflictWarning.visibility = View.GONE
            }
        }
    }

    private fun setupListeners() {
        binding.btnSaveShift.setOnClickListener {
            saveShift()
        }

        binding.btnDeleteShift.setOnClickListener {
            showDeleteDialog()
        }
    }

    private fun saveShift() {
        val workplace = binding.etWorkplace.text.toString().trim()
        if (workplace.isEmpty()) {
            binding.tilWorkplace.error = getString(R.string.err_empty_workplace)
            return
        } else {
            binding.tilWorkplace.error = null
        }

        val startMins = DateTimeUtils.parseTimeToMinutes(selectedStartTime)
        val endMins = DateTimeUtils.parseTimeToMinutes(selectedEndTime)
        if (endMins <= startMins) {
            Toast.makeText(this, getString(R.string.err_invalid_times), Toast.LENGTH_SHORT).show()
            return
        }

        val status = when (binding.toggleGroupStatus.checkedButtonId) {
            R.id.btnStatusCompleted -> "COMPLETED"
            R.id.btnStatusCancelled -> "CANCELLED"
            else -> "PLANNED"
        }

        val note = binding.etNotes.text.toString().trim().ifEmpty { null }

        val shift = ShiftEntity(
            shiftId = currentShiftId,
            workplace = workplace,
            shiftDate = selectedDate,
            startTime = selectedStartTime,
            endTime = selectedEndTime,
            status = status,
            note = note
        )

        if (isEditMode) {
            viewModel.updateShift(shift) {
                Toast.makeText(this, "Shift updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            viewModel.insertShift(shift) {
                Toast.makeText(this, "Shift saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun showDeleteDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.btn_delete))
            .setMessage(getString(R.string.dialog_delete_confirm))
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                lifecycleScope.launch {
                    val shift = viewModel.getShiftById(currentShiftId)
                    shift?.let {
                        viewModel.deleteShift(it) {
                            Toast.makeText(this@AddEditShiftActivity, "Shift deleted", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
            }
            .setNegativeButton(getString(R.string.dialog_no), null)
            .show()
    }
}