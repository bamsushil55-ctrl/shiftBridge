package com.example.shiftbridge.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shiftbridge.data.local.entity.SkillLogEntity
import com.example.shiftbridge.databinding.ItemSkillBinding
import com.example.shiftbridge.util.DateTimeUtils

class SkillAdapter(
    private val onEditClick: (SkillLogEntity) -> Unit,
    private val onDeleteClick: (SkillLogEntity) -> Unit
) : ListAdapter<SkillLogEntity, SkillAdapter.SkillViewHolder>(SkillDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillViewHolder {
        val binding = ItemSkillBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SkillViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SkillViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SkillViewHolder(private val binding: ItemSkillBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(skill: SkillLogEntity) {
            binding.tvSkillName.text = skill.skillName
            val dateFmt = DateTimeUtils.formatDisplayDate(skill.entryDate)
            binding.tvDateLearned.text = "Learned on: $dateFmt"

            if (!skill.note.isNullOrBlank()) {
                binding.tvSkillNotes.text = skill.note
                binding.tvSkillNotes.visibility = View.VISIBLE
            } else {
                binding.tvSkillNotes.visibility = View.GONE
            }

            if (skill.relatedShiftId != null && skill.relatedShiftId > 0) {
                binding.tvRelatedShift.text = "Related Shift #${skill.relatedShiftId}"
                binding.tvRelatedShift.visibility = View.VISIBLE
            } else {
                binding.tvRelatedShift.visibility = View.GONE
            }

            binding.root.setOnClickListener { onEditClick(skill) }
            binding.btnDeleteSkill.setOnClickListener { onDeleteClick(skill) }
        }
    }

    class SkillDiffCallback : DiffUtil.ItemCallback<SkillLogEntity>() {
        override fun areItemsTheSame(oldItem: SkillLogEntity, newItem: SkillLogEntity): Boolean {
            return oldItem.skillId == newItem.skillId
        }

        override fun areContentsTheSame(oldItem: SkillLogEntity, newItem: SkillLogEntity): Boolean {
            return oldItem == newItem
        }
    }
}