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
import com.example.shiftbridge.data.local.entity.SwapRequestEntity
import com.example.shiftbridge.databinding.DialogAddEditSwapRequestBinding
import com.example.shiftbridge.databinding.FragmentSwapRequestsBinding
import com.example.shiftbridge.ui.adapter.SwapRequestAdapter
import com.example.shiftbridge.ui.viewmodel.MainViewModel
import com.example.shiftbridge.util.DateTimeUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SwapRequestsFragment : Fragment() {

    private var _binding: FragmentSwapRequestsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var swapAdapter: SwapRequestAdapter

    private var allRequestsList: List<SwapRequestEntity> = emptyList()
    private var availableShifts: List<ShiftEntity> = emptyList()
    private var currentFilter: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSwapRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterChips()
        setupListeners()
        observeData()
    }

    private fun setupRecyclerView() {
        val shiftsMap = availableShifts.associateBy { it.shiftId }
        swapAdapter = SwapRequestAdapter(
            shiftsMap = shiftsMap,
            onChangeStatusClick = { request ->
                showStatusChangeDialog(request)
            },
            onEditClick = { request ->
                showAddEditSwapDialog(request)
            },
            onDeleteClick = { request ->
                showDeleteDialog(request)
            }
        )

        binding.rvSwapRequests.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = swapAdapter
        }
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when {
                checkedIds.contains(R.id.chipDraft) -> "DRAFT"
                checkedIds.contains(R.id.chipSent) -> "SENT"
                checkedIds.contains(R.id.chipApproved) -> "APPROVED"
                checkedIds.contains(R.id.chipRejected) -> "REJECTED"
                else -> "ALL"
            }
            applyFilter()
        }
    }

    private fun setupListeners() {
        binding.btnNewRequest.setOnClickListener {
            if (availableShifts.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.err_no_shifts_to_swap),
                    Toast.LENGTH_LONG
                ).show()
            } else {
                showAddEditSwapDialog(null)
            }
        }
    }

    private fun observeData() {
        viewModel.allShifts.observe(viewLifecycleOwner) { shifts ->
            availableShifts = shifts ?: emptyList()
            setupRecyclerView()
            applyFilter()
        }

        viewModel.allSwapRequests.observe(viewLifecycleOwner) { requests ->
            allRequestsList = requests ?: emptyList()
            applyFilter()
        }
    }

    private fun applyFilter() {
        val filtered = if (currentFilter == "ALL") {
            allRequestsList
        } else {
            allRequestsList.filter { it.status.equals(currentFilter, ignoreCase = true) }
        }

        if (filtered.isEmpty()) {
            binding.layoutEmptyRequests.visibility = View.VISIBLE
            binding.rvSwapRequests.visibility = View.GONE
        } else {
            binding.layoutEmptyRequests.visibility = View.GONE
            binding.rvSwapRequests.visibility = View.VISIBLE
            swapAdapter.submitList(filtered)
        }
    }

    private fun showStatusChangeDialog(request: SwapRequestEntity) {
        val statuses = arrayOf("DRAFT", "SENT", "APPROVED", "REJECTED")
        val currentIndex = statuses.indexOf(request.status.uppercase()).coerceAtLeast(0)

        AlertDialog.Builder(requireContext())
            .setTitle("Update Status")
            .setSingleChoiceItems(statuses, currentIndex) { dialog, which ->
                val newStatus = statuses[which]
                val updatedRequest = request.copy(status = newStatus)
                viewModel.updateSwapRequest(updatedRequest) {
                    Toast.makeText(requireContext(), "Status updated to $newStatus", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun showAddEditSwapDialog(existingRequest: SwapRequestEntity?) {
        val dialogBinding = DialogAddEditSwapRequestBinding.inflate(layoutInflater)
        val isEdit = existingRequest != null

        dialogBinding.tvSwapDialogTitle.text = if (isEdit) {
            getString(R.string.title_edit_swap)
        } else {
            getString(R.string.title_add_swap)
        }

        var selectedDate = existingRequest?.requestedDate ?: DateTimeUtils.getTodayDateString()
        val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        dialogBinding.etRequestedDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
        dialogBinding.etRequestMsg.setText(existingRequest?.message ?: "")

        // Date Picker
        dialogBinding.etRequestedDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    cal.set(year, month, dayOfMonth)
                    selectedDate = dbDateFormat.format(cal.time)
                    dialogBinding.etRequestedDate.setText(DateTimeUtils.formatDisplayDate(selectedDate))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Shift Dropdown
        val shiftOptions = availableShifts.map { shift ->
            val dateFmt = DateTimeUtils.formatDisplayDate(shift.shiftDate)
            "${shift.workplace} ($dateFmt, ${shift.startTime}-${shift.endTime})"
        }
        val shiftSpinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            shiftOptions
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        dialogBinding.spinnerShiftToSwap.adapter = shiftSpinnerAdapter

        if (existingRequest != null) {
            val index = availableShifts.indexOfFirst { it.shiftId == existingRequest.shiftId }
            if (index >= 0) {
                dialogBinding.spinnerShiftToSwap.setSelection(index)
            }
        }

        // Status Dropdown
        val statusOptions = arrayOf("DRAFT", "SENT", "APPROVED", "REJECTED")
        val statusSpinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            statusOptions
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        dialogBinding.spinnerSwapStatus.adapter = statusSpinnerAdapter

        if (existingRequest != null) {
            val statusIndex = statusOptions.indexOf(existingRequest.status.uppercase()).coerceAtLeast(0)
            dialogBinding.spinnerSwapStatus.setSelection(statusIndex)
        }

        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnCancelSwap.setOnClickListener {
            alertDialog.dismiss()
        }

        dialogBinding.btnSaveSwap.setOnClickListener {
            val selectedShiftIndex = dialogBinding.spinnerShiftToSwap.selectedItemPosition
            if (selectedShiftIndex < 0 || selectedShiftIndex >= availableShifts.size) {
                Toast.makeText(requireContext(), getString(R.string.err_no_shifts_to_swap), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val chosenShift = availableShifts[selectedShiftIndex]
            val message = dialogBinding.etRequestMsg.text.toString().trim().ifEmpty { null }
            val chosenStatus = statusOptions[dialogBinding.spinnerSwapStatus.selectedItemPosition]

            val request = SwapRequestEntity(
                requestId = existingRequest?.requestId ?: 0,
                shiftId = chosenShift.shiftId,
                requestedDate = selectedDate,
                message = message,
                status = chosenStatus
            )

            if (isEdit) {
                viewModel.updateSwapRequest(request) {
                    Toast.makeText(requireContext(), "Swap request updated", Toast.LENGTH_SHORT).show()
                }
            } else {
                viewModel.insertSwapRequest(request) {
                    Toast.makeText(requireContext(), "Swap request saved", Toast.LENGTH_SHORT).show()
                }
            }

            alertDialog.dismiss()
        }

        alertDialog.show()
    }

    private fun showDeleteDialog(request: SwapRequestEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.btn_delete))
            .setMessage(getString(R.string.dialog_delete_confirm))
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                viewModel.deleteSwapRequest(request) {
                    Toast.makeText(requireContext(), "Swap request deleted", Toast.LENGTH_SHORT).show()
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