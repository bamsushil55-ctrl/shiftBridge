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
import com.example.shiftbridge.databinding.ItemShiftBinding
import com.example.shiftbridge.util.DateTimeUtils

class ShiftAdapter(
    private val onEditClick: (ShiftEntity) -> Unit,
    private val onDeleteClick: (ShiftEntity) -> Unit
) : ListAdapter<ShiftEntity, ShiftAdapter.ShiftViewHolder>(ShiftDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShiftViewHolder {
        val binding = ItemShiftBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ShiftViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ShiftViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ShiftViewHolder(private val binding: ItemShiftBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(shift: ShiftEntity) {
            val context = binding.root.context
            binding.tvWorkplace.text = shift.workplace
            binding.tvDate.text = DateTimeUtils.formatDisplayDate(shift.shiftDate)

            val startTimeFmt = DateTimeUtils.formatDisplayTime(shift.startTime)
            val endTimeFmt = DateTimeUtils.formatDisplayTime(shift.endTime)
            val durationFmt = DateTimeUtils.formatDurationText(shift.startTime, shift.endTime)
            binding.tvTime.text = "$startTimeFmt - $endTimeFmt ($durationFmt)"

            if (!shift.note.isNullOrBlank()) {
                binding.tvNote.text = shift.note
                binding.tvNote.visibility = View.VISIBLE
            } else {
                binding.tvNote.visibility = View.GONE
            }

            // Status Badge styling
            binding.tvStatus.text = shift.status.uppercase()
            when (shift.status.uppercase()) {
                "COMPLETED" -> {
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_completed)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_completed_text))
                }
                "CANCELLED" -> {
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_cancelled)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled_text))
                }
                else -> { // PLANNED
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_planned)
                    binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_planned_text))
                }
            }

            binding.btnEdit.setOnClickListener { onEditClick(shift) }
            binding.btnDelete.setOnClickListener { onDeleteClick(shift) }
        }
    }

    class ShiftDiffCallback : DiffUtil.ItemCallback<ShiftEntity>() {
        override fun areItemsTheSame(oldItem: ShiftEntity, newItem: ShiftEntity): Boolean {
            return oldItem.shiftId == newItem.shiftId
        }

        override fun areContentsTheSame(oldItem: ShiftEntity, newItem: ShiftEntity): Boolean {
            return oldItem == newItem
        }
    }
}