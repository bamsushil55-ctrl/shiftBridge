package com.example.shiftbridge.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shiftbridge.R
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.databinding.FragmentHomeBinding
import com.example.shiftbridge.ui.activity.AddEditShiftActivity
import com.example.shiftbridge.ui.activity.ClassScheduleActivity
import com.example.shiftbridge.ui.adapter.ShiftAdapter
import com.example.shiftbridge.ui.viewmodel.MainViewModel
import com.example.shiftbridge.util.DateTimeUtils
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var shiftAdapter: ShiftAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvCurrentDate.text = DateTimeUtils.getTodayDisplayHeader()

        setupRecyclerView()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        shiftAdapter = ShiftAdapter(
            onEditClick = { shift ->
                val intent = Intent(requireContext(), AddEditShiftActivity::class.java).apply {
                    putExtra(AddEditShiftActivity.EXTRA_SHIFT_ID, shift.shiftId)
                }
                startActivity(intent)
            },
            onDeleteClick = { shift ->
                showDeleteConfirmationDialog(shift)
            }
        )

        binding.rvShifts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = shiftAdapter
        }
    }

    private fun setupListeners() {
        binding.fabAddShift.setOnClickListener {
            val intent = Intent(requireContext(), AddEditShiftActivity::class.java)
            startActivity(intent)
        }

        binding.btnManageClasses.setOnClickListener {
            val intent = Intent(requireContext(), ClassScheduleActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeData() {
        viewModel.allShifts.observe(viewLifecycleOwner) { shifts ->
            if (shifts.isNullOrEmpty()) {
                binding.layoutEmptyShifts.visibility = View.VISIBLE
                binding.rvShifts.visibility = View.GONE
            } else {
                binding.layoutEmptyShifts.visibility = View.GONE
                binding.rvShifts.visibility = View.VISIBLE
                shiftAdapter.submitList(shifts)
            }

            // Calculate & Display Hours Summary
            val (plannedHours, completedHours) = DateTimeUtils.calculateWeeklyHours(shifts)
            binding.tvPlannedHours.text = String.format(Locale.getDefault(), "%.1f hrs", plannedHours)
            binding.tvCompletedHours.text = String.format(Locale.getDefault(), "%.1f hrs", completedHours)
        }
    }

    private fun showDeleteConfirmationDialog(shift: ShiftEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.btn_delete))
            .setMessage(getString(R.string.dialog_delete_confirm))
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                viewModel.deleteShift(shift)
            }
            .setNegativeButton(getString(R.string.dialog_no), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
