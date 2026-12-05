package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class CropPlanWithMilestones(
    @Embedded val plan: CropPlanEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "planId"
    )
    val milestones: List<CropMilestoneEntity>
)

@Dao
interface PlantDiagnosisDao {
    @Query("SELECT * FROM plant_diagnoses ORDER BY timestamp DESC")
    fun getAllDiagnoses(): Flow<List<PlantDiagnosisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnosis(diagnosis: PlantDiagnosisEntity): Long

    @Query("DELETE FROM plant_diagnoses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM plant_diagnoses")
    suspend fun clearAll()
}

@Dao
interface ProfitCalculationDao {
    @Query("SELECT * FROM profit_calculations ORDER BY timestamp DESC")
    fun getAllCalculations(): Flow<List<ProfitCalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calculation: ProfitCalculationEntity): Long

    @Query("DELETE FROM profit_calculations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM profit_calculations")
    suspend fun clearAll()
}

@Dao
interface CropPlanDao {
    @Transaction
    @Query("SELECT * FROM crop_plans ORDER BY createdAt DESC")
    fun getAllPlansWithMilestones(): Flow<List<CropPlanWithMilestones>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: CropPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(milestones: List<CropMilestoneEntity>)

    @Transaction
    suspend fun insertPlanWithMilestones(
        plan: CropPlanEntity,
        milestones: List<CropMilestoneEntity>
    ): Long {
        val planId = insertPlan(plan)
        val linked = milestones.map { it.copy(planId = planId) }
        insertMilestones(linked)
        return planId
    }

    @Query("UPDATE crop_milestones SET isCompleted = :completed WHERE id = :milestoneId")
    suspend fun setMilestoneCompleted(milestoneId: Long, completed: Boolean)

    @Query("DELETE FROM crop_plans WHERE id = :planId")
    suspend fun deletePlan(planId: Long)

    @Query("DELETE FROM crop_plans")
    suspend fun clearAll()
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun getAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE districtId = :districtId LIMIT 1")
    suspend fun getCachedWeather(districtId: String): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeather(cache: WeatherCacheEntity)
}
