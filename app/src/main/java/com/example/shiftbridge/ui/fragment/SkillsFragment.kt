package com.example.shiftbridge.ui.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shiftbridge.R
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.data.local.entity.SkillLogEntity
import com.example.shiftbridge.databinding.DialogAddEditSkillBinding
import com.example.shiftbridge.databinding.FragmentSkillsBinding
import com.example.shiftbridge.ui.adapter.SkillAdapter
import com.example.shiftbridge.ui.viewmodel.MainViewModel
import com.example.shiftbridge.util.DateTimeUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SkillsFragment : Fragment() {

    private var _binding: FragmentSkillsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var skillAdapter: SkillAdapter

    private var availableShifts: List<ShiftEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSkillsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        skillAdapter = SkillAdapter(
            onEditClick = { skill ->
                showAddEditSkillDialog(skill)
            },
            onDeleteClick = { skill ->
                showDeleteDialog(skill)
            }
        )

        binding.rvSkills.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = skillAdapter
        }
    }

    private fun setupListeners() {
        binding.btnAddSkill.setOnClickListener {
            showAddEditSkillDialog(null)
        }
    }

    private fun observeData() {
        viewModel.allSkills.observe(viewLifecycleOwner) { skills ->
            if (skills.isNullOrEmpty()) {
                binding.layoutEmptySkills.visibility = View.VISIBLE
                binding.rvSkills.visibility = View.GONE
            } else {
                binding.layoutEmptySkills.visibility = View.GONE
                binding.rvSkills.visibility = View.VISIBLE
                skillAdapter.submitList(skills)
            }
        }

        viewModel.allShifts.observe(viewLifecycleOwner) { shifts ->
            availableShifts = shifts ?: emptyList()
        }
    }

    private fun showAddEditSkillDialog(existingSkill: SkillLogEntity?) {
        val dialogBinding = DialogAddEditSkillBinding.inflate(layoutInflater)
        val isEdit = existingSkill != null

        dialogBinding.tvSkillDialogTitle.text = if (isEdit) {
            getString(R.string.title_edit_skill)
        } else {
            getString(R.string.title_add_skill)
        }

        var selectedDate = existingSkill?.entryDate ?: DateTimeUtils.getTodayDateString()
        val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        dialogBinding.etSkillName.setText(existingSkill?.skillName ?: "")
        dialogBinding.etDateLearned.setText(DateTimeUtils.formatDisplayDate(selectedDate))
        dialogBinding.etSkillNotes.setText(existingSkill?.note ?: "")

        // Setup Date Picker
        dialogBinding.etDateLearned.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    cal.set(year, month, dayOfMonth)
                    selectedDate = dbDateFormat.format(cal.time)
                    dialogBinding.etDateLearned.setText(DateTimeUtils.formatDisplayDate(selectedDate))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Setup Shift Dropdown
        val shiftOptions = mutableListOf<String>()
        shiftOptions.add(getString(R.string.none_option))
        availableShifts.forEach { shift ->
            val dateFmt = DateTimeUtils.formatDisplayDate(shift.shiftDate)
            shiftOptions.add("#${shift.shiftId} - ${shift.workplace} ($dateFmt)")
        }

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            shiftOptions
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        dialogBinding.spinnerRelatedShift.adapter = spinnerAdapter

        // Preselect related shift if editing
        if (existingSkill?.relatedShiftId != null) {
            val index = availableShifts.indexOfFirst { it.shiftId == existingSkill.relatedShiftId }
            if (index >= 0) {
                dialogBinding.spinnerRelatedShift.setSelection(index + 1)
            }
        }

        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnCancelSkill.setOnClickListener {
            alertDialog.dismiss()
        }

        dialogBinding.btnSaveSkill.setOnClickListener {
            val skillName = dialogBinding.etSkillName.text.toString().trim()
            if (skillName.isEmpty()) {
                dialogBinding.tilSkillName.error = getString(R.string.err_empty_skill_name)
                return@setOnClickListener
            }

            val note = dialogBinding.etSkillNotes.text.toString().trim().ifEmpty { null }
            val selectedShiftPos = dialogBinding.spinnerRelatedShift.selectedItemPosition
            val relatedShiftId = if (selectedShiftPos > 0 && selectedShiftPos - 1 < availableShifts.size) {
                availableShifts[selectedShiftPos - 1].shiftId
            } else {
                null
            }

            val skill = SkillLogEntity(
                skillId = existingSkill?.skillId ?: 0,
                skillName = skillName,
                entryDate = selectedDate,
                note = note,
                relatedShiftId = relatedShiftId
            )

            if (isEdit) {
                viewModel.updateSkill(skill) {
                    Toast.makeText(requireContext(), "Skill updated", Toast.LENGTH_SHORT).show()
                }
            } else {
                viewModel.insertSkill(skill) {
                    Toast.makeText(requireContext(), "Skill logged successfully", Toast.LENGTH_SHORT).show()
                }
            }

            alertDialog.dismiss()
        }

        alertDialog.show()
    }

    private fun showDeleteDialog(skill: SkillLogEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.btn_delete))
            .setMessage(getString(R.string.dialog_delete_confirm))
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                viewModel.deleteSkill(skill) {
                    Toast.makeText(requireContext(), "Skill deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.dialog_no), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}