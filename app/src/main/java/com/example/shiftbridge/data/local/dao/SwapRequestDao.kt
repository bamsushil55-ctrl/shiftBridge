package com.example.shiftbridge.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.shiftbridge.data.local.entity.SwapRequestEntity

@Dao
interface SwapRequestDao {
    @Query("SELECT * FROM swap_requests ORDER BY requestId DESC")
    fun getAllSwapRequests(): LiveData<List<SwapRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwapRequest(request: SwapRequestEntity): Long

    @Update
    suspend fun updateSwapRequest(request: SwapRequestEntity)

    @Delete
    suspend fun deleteSwapRequest(request: SwapRequestEntity)

    @Query("DELETE FROM swap_requests WHERE requestId = :requestId")
    suspend fun deleteSwapRequestById(requestId: Int)
}