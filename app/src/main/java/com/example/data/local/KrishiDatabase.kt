package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlantDiagnosisEntity::class,
        ProfitCalculationEntity::class,
        CropPlanEntity::class,
        CropMilestoneEntity::class,
        ChatMessageEntity::class,
        WeatherCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KrishiDatabase : RoomDatabase() {
    abstract fun plantDiagnosisDao(): PlantDiagnosisDao
    abstract fun profitCalculationDao(): ProfitCalculationDao
    abstract fun cropPlanDao(): CropPlanDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun weatherCacheDao(): WeatherCacheDao

    companion object {
        @Volatile
        private var INSTANCE: KrishiDatabase? = null

        fun getInstance(context: Context): KrishiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KrishiDatabase::class.java,
                    "krishi_bondhu_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
