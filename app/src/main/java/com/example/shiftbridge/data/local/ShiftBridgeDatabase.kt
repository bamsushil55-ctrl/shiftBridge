package com.example.shiftbridge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.shiftbridge.data.local.dao.ClassPeriodDao
import com.example.shiftbridge.data.local.dao.ShiftDao
import com.example.shiftbridge.data.local.dao.SkillLogDao
import com.example.shiftbridge.data.local.dao.SwapRequestDao
import com.example.shiftbridge.data.local.entity.ClassPeriodEntity
import com.example.shiftbridge.data.local.entity.ShiftEntity
import com.example.shiftbridge.data.local.entity.SkillLogEntity
import com.example.shiftbridge.data.local.entity.SwapRequestEntity

@Database(
    entities = [
        ShiftEntity::class,
        ClassPeriodEntity::class,
        SkillLogEntity::class,
        SwapRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShiftBridgeDatabase : RoomDatabase() {

    abstract fun shiftDao(): ShiftDao
    abstract fun classPeriodDao(): ClassPeriodDao
    abstract fun skillLogDao(): SkillLogDao
    abstract fun swapRequestDao(): SwapRequestDao

    companion object {
        @Volatile
        private var INSTANCE: ShiftBridgeDatabase? = null

        fun getInstance(context: Context): ShiftBridgeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShiftBridgeDatabase::class.java,
                    "shiftbridge_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}