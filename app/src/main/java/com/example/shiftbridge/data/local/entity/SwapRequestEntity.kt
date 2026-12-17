package com.example.shiftbridge.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "swap_requests")
data class SwapRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val requestId: Int = 0,
    val shiftId: Int,
    val requestedDate: String, // Format: YYYY-MM-DD
    val message: String? = null,
    val status: String // DRAFT, SENT, APPROVED, REJECTED
)