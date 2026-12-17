package com.example.shiftbridge.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.databinding.ItemClassPeriodBinding
import com.example.shiftbridge.util.DateTimeUtils

class ClassPeriodAdapter(
    private val onDeleteClick: (ClassPeriodEntity) -> Unit
) : ListAdapter<ClassPeriodEntity, ClassPeriodAdapter.ClassViewHolder>(ClassDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val binding = ItemClassPeriodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ClassViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ClassViewHolder(private val binding: ItemClassPeriodBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(classPeriod: ClassPeriodEntity) {
            binding.tvClassName.text = classPeriod.className
            val dateFmt = DateTimeUtils.formatDisplayDate(classPeriod.classDate)
            val startFmt = DateTimeUtils.formatDisplayTime(classPeriod.startTime)
            val endFmt = DateTimeUtils.formatDisplayTime(classPeriod.endTime)
            binding.tvClassTime.text = "$dateFmt | $startFmt - $endFmt"

            binding.btnDeleteClass.setOnClickListener { onDeleteClick(classPeriod) }
        }
    }

    class ClassDiffCallback : DiffUtil.ItemCallback<ClassPeriodEntity>() {
        override fun areItemsTheSame(oldItem: ClassPeriodEntity, newItem: ClassPeriodEntity): Boolean {
            return oldItem.classId == newItem.classId
        }

        override fun areContentsTheSame(oldItem: ClassPeriodEntity, newItem: ClassPeriodEntity): Boolean {
            return oldItem == newItem
        }
    }
}