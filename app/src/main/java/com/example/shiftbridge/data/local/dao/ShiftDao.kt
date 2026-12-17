package com.example.shiftbridge.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.shiftbridge.data.local.entity.ShiftEntity

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts ORDER BY shiftDate ASC, startTime ASC")
    fun getAllShifts(): LiveData<List<ShiftEntity>>

    @Query("SELECT * FROM shifts WHERE shiftId = :shiftId LIMIT 1")
    suspend fun getShiftById(shiftId: Int): ShiftEntity?

    @Query("SELECT * FROM shifts WHERE shiftDate = :shiftDate")
    suspend fun getShiftsForDate(shiftDate: String): List<ShiftEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: ShiftEntity): Long

    @Update
    suspend fun updateShift(shift: ShiftEntity)

    @Delete
    suspend fun deleteShift(shift: ShiftEntity)

    @Query("DELETE FROM shifts WHERE shiftId = :shiftId")
    suspend fun deleteShiftById(shiftId: Int)
}