package com.example.shiftbridge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shifts")
data class ShiftEntity(
    @PrimaryKey(autoGenerate = true)
    val shiftId: Int = 0,
    val workplace: String,
    val shiftDate: String, // Format: YYYY-MM-DD
    val startTime: String, // Format: HH:mm
    val endTime: String,   // Format: HH:mm
    val status: String,    // PLANNED, COMPLETED, CANCELLED
    val note: String? = null
)