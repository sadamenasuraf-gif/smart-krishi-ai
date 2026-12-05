package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "plant_diagnoses")
data class PlantDiagnosisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropNameBn: String,
    val diseaseNameBn: String,
    val confidenceLevelBn: String,
    val symptomsBn: String,
    val explanationBn: String,
    val treatmentBn: String,
    val preventionBn: String,
    val expertConsultationNeeded: Boolean,
    val imagePath: String?,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "profit_calculations")
data class ProfitCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropNameBn: String,
    val landSize: Double,
    val landUnitBn: String,
    val seedCost: Double,
    val fertilizerCost: Double,
    val laborCost: Double,
    val otherCost: Double,
    val expectedIncome: Double,
    val totalCost: Double,
    val estimatedProfit: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "crop_plans")
data class CropPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropNameBn: String,
    val plantingDateMillis: Long,
    val harvestEstimateDays: Int,
    val notesBn: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "crop_milestones",
    foreignKeys = [
        ForeignKey(
            entity = CropPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class CropMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dayOffset: Int,
    val titleBn: String,
    val descriptionBn: String,
    val category: String, // WATER, FERTILIZER, CARE, HARVEST
    val isCompleted: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val districtId: String,
    val districtNameBn: String,
    val currentTemp: Double,
    val humidity: Int,
    val windSpeed: Double,
    val rainProbability: Int,
    val weatherCode: Int,
    val dailyJson: String,
    val updatedAtMillis: Long
)
