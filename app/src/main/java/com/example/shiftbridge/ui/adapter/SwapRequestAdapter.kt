package com.example.shiftbridge.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shiftbridge.R
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.data.local.entity.SwapRequestEntity
import com.example.shiftbridge.databinding.ItemSwapRequestBinding
import com.example.shiftbridge.util.DateTimeUtils

class SwapRequestAdapter(
    private val shiftsMap: Map<Int, ShiftEntity>,
    private val onChangeStatusClick: (SwapRequestEntity) -> Unit,
    private val onEditClick: (SwapRequestEntity) -> Unit,
    private val onDeleteClick: (SwapRequestEntity) -> Unit
) : ListAdapter<SwapRequestEntity, SwapRequestAdapter.SwapViewHolder>(SwapDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SwapViewHolder {
        val binding = ItemSwapRequestBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SwapViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SwapViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SwapViewHolder(private val binding: ItemSwapRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(request: SwapRequestEntity) {
            val context = binding.root.context
            val shift = shiftsMap[request.shiftId]

            if (shift != null) {
                val shiftDateFmt = DateTimeUtils.formatDisplayDate(shift.shiftDate)
                binding.tvShiftTitle.text = "Shift: ${shift.workplace} ($shiftDateFmt)"
            } else {
                binding.tvShiftTitle.text = "Shift #${request.shiftId}"
            }

            val replacementDateFmt = DateTimeUtils.formatDisplayDate(request.requestedDate)
            binding.tvReplacementDate.text = "Requested Date: $replacementDateFmt"

            if (!request.message.isNullOrBlank()) {
                binding.tvMessage.text = request.message
                binding.tvMessage.visibility = View.VISIBLE
            } else {
                binding.tvMessage.visibility = View.GONE
            }

            // Status Styling (DRAFT, SENT, APPROVED, REJECTED)
            val status = request.status.uppercase()
            binding.tvSwapStatus.text = status
            when (status) {
                "APPROVED" -> {
                    binding.tvSwapStatus.setBackgroundResource(R.drawable.bg_status_completed)
                    binding.tvSwapStatus.setTextColor(ContextCompat.getColor(context, R.color.status_completed_text))
                }
                "REJECTED" -> {
                    binding.tvSwapStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
                    binding.tvSwapStatus.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled_text))
                }
                "SENT" -> {
                    binding.tvSwapStatus.setBackgroundResource(R.drawable.bg_status_sent)
                    binding.tvSwapStatus.setTextColor(ContextCompat.getColor(context, R.color.status_sent_text))
                }
                else -> { // DRAFT
                    binding.tvSwapStatus.setBackgroundResource(R.drawable.bg_status_planned)
                    binding.tvSwapStatus.setTextColor(ContextCompat.getColor(context, R.color.status_planned_text))
                }
            }

            binding.btnChangeStatus.setOnClickListener { onChangeStatusClick(request) }
            binding.btnEditSwap.setOnClickListener { onEditClick(request) }
            binding.btnDeleteSwap.setOnClickListener { onDeleteClick(request) }
        }
    }

    class SwapDiffCallback : DiffUtil.ItemCallback<SwapRequestEntity>() {
        override fun areItemsTheSame(oldItem: SwapRequestEntity, newItem: SwapRequestEntity): Boolean {
            return oldItem.requestId == newItem.requestId
        }

        override fun areContentsTheSame(oldItem: SwapRequestEntity, newItem: SwapRequestEntity): Boolean {
            return oldItem == newItem
        }
    }
}