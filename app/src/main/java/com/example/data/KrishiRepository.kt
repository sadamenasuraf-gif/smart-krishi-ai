package com.example.data

import android.content.Context
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CropMilestoneEntity
import com.example.data.local.CropPlanEntity
import com.example.data.local.CropPlanWithMilestones
import com.example.data.local.KrishiDatabase
import com.example.data.local.PlantDiagnosisEntity
import com.example.data.local.ProfitCalculationEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WeatherCacheEntity
import com.example.data.model.BangladeshDistrict
import com.example.data.model.CropKnowledgeBase
import com.example.data.remote.DailyForecastItem
import com.example.data.remote.DistrictWeatherReport
import com.example.data.remote.OpenMeteoService
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class KrishiRepository(
    context: Context,
    private val weatherService: OpenMeteoService = OpenMeteoService.create()
) {
    private val db = KrishiDatabase.getInstance(context)
    private val plantDao = db.plantDiagnosisDao()
    private val profitDao = db.profitCalculationDao()
    private val planDao = db.cropPlanDao()
    private val chatDao = db.chatMessageDao()
    private val weatherCacheDao = db.weatherCacheDao()
    private val prefsRepo = UserPreferencesRepository(context)

    val userPreferences: Flow<UserPreferences> = prefsRepo.preferencesFlow
    val allDiagnoses: Flow<List<PlantDiagnosisEntity>> = plantDao.getAllDiagnoses()
    val allProfitCalculations: Flow<List<ProfitCalculationEntity>> = profitDao.getAllCalculations()
    val allCropPlans: Flow<List<CropPlanWithMilestones>> = planDao.getAllPlansWithMilestones()
    val allChatMessages: Flow<List<ChatMessageEntity>> = chatDao.getAllMessages()

    suspend fun setSelectedDistrict(districtId: String) = prefsRepo.setSelectedDistrict(districtId)
    suspend fun setDefaultLandUnit(unitBn: String) = prefsRepo.setDefaultLandUnit(unitBn)
    suspend fun setDarkTheme(enabled: Boolean) = prefsRepo.setDarkTheme(enabled)
    suspend fun setFarmerName(name: String) = prefsRepo.setFarmerName(name)

    suspend fun saveDiagnosis(entity: PlantDiagnosisEntity): Long = plantDao.insertDiagnosis(entity)
    suspend fun deleteDiagnosis(id: Long) = plantDao.deleteById(id)

    suspend fun saveProfitCalculation(entity: ProfitCalculationEntity): Long =
        profitDao.insertCalculation(entity)
    suspend fun deleteProfitCalculation(id: Long) = profitDao.deleteById(id)

    suspend fun createCropPlan(cropNameBn: String, plantingDateMillis: Long, notesBn: String): Long {
        val template = CropKnowledgeBase.cropTemplates.find { it.cropNameBn == cropNameBn }
            ?: CropKnowledgeBase.cropTemplates.first()
        val plan = CropPlanEntity(
            cropNameBn = template.cropNameBn,
            plantingDateMillis = plantingDateMillis,
            harvestEstimateDays = template.durationDays,
            notesBn = notesBn.ifBlank { template.summaryBn }
        )
        val milestones = template.milestones.map {
            CropMilestoneEntity(
                planId = 0,
                dayOffset = it.dayOffset,
                titleBn = it.titleBn,
                descriptionBn = it.descriptionBn,
                category = it.category,
                isCompleted = false
            )
        }
        return planDao.insertPlanWithMilestones(plan, milestones)
    }

    suspend fun toggleMilestone(milestoneId: Long, completed: Boolean) =
        planDao.setMilestoneCompleted(milestoneId, completed)

    suspend fun deleteCropPlan(planId: Long) = planDao.deletePlan(planId)

    suspend fun addChatMessage(role: String, text: String): Long =
        chatDao.insertMessage(ChatMessageEntity(role = role, text = text))

    suspend fun clearChatHistory() = chatDao.clearAll()

    suspend fun clearAllFarmingHistory() {
        plantDao.clearAll()
        profitDao.clearAll()
        planDao.clearAll()
        chatDao.clearAll()
    }

    suspend fun fetchWeatherForDistrict(district: BangladeshDistrict): Result<DistrictWeatherReport> {
        return try {
            val response = weatherService.getForecast(
                latitude = district.latitude,
                longitude = district.longitude
            )
            val current = response.current
                ?: throw IllegalStateException("আবহাওয়ার বর্তমান তথ্য পাওয়া যায়নি")
            val daily = response.daily

            val dailyItems = if (daily != null) {
                daily.time.indices.map { i ->
                    DailyForecastItem(
                        dateIso = daily.time.getOrElse(i) { "" },
                        weatherCode = daily.weatherCode.getOrElse(i) { 0 },
                        maxTemp = daily.temperature2mMax.getOrElse(i) { current.temperature2m },
                        minTemp = daily.temperature2mMin.getOrElse(i) { current.temperature2m },
                        rainProbability = daily.precipitationProbabilityMax.getOrElse(i) { 0 },
                        rainSumMm = daily.precipitationSum.getOrElse(i) { 0.0 }
                    )
                }
            } else {
                emptyList()
            }

            val now = System.currentTimeMillis()
            val report = DistrictWeatherReport(
                districtId = district.id,
                districtNameBn = district.nameBn,
                currentTemp = current.temperature2m,
                humidity = current.relativeHumidity2m,
                windSpeed = current.windSpeed10m,
                todayRainProbability = dailyItems.firstOrNull()?.rainProbability ?: 0,
                weatherCode = current.weatherCode,
                dailyForecasts = dailyItems,
                updatedAtMillis = now,
                isFromOfflineCache = false
            )

            // Persist latest weather to Room for offline-friendly UX
            weatherCacheDao.upsertWeather(
                WeatherCacheEntity(
                    districtId = district.id,
                    districtNameBn = district.nameBn,
                    currentTemp = report.currentTemp,
                    humidity = report.humidity,
                    windSpeed = report.windSpeed,
                    rainProbability = report.todayRainProbability,
                    weatherCode = report.weatherCode,
                    dailyJson = serializeDailyItems(dailyItems),
                    updatedAtMillis = now
                )
            )

            Result.success(report)
        } catch (e: Exception) {
            val cached = weatherCacheDao.getCachedWeather(district.id)
            if (cached != null) {
                Result.success(
                    DistrictWeatherReport(
                        districtId = cached.districtId,
                        districtNameBn = cached.districtNameBn,
                        currentTemp = cached.currentTemp,
                        humidity = cached.humidity,
                        windSpeed = cached.windSpeed,
                        todayRainProbability = cached.rainProbability,
                        weatherCode = cached.weatherCode,
                        dailyForecasts = deserializeDailyItems(cached.dailyJson),
                        updatedAtMillis = cached.updatedAtMillis,
                        isFromOfflineCache = true
                    )
                )
            } else {
                Result.failure(e)
            }
        }
    }

    private fun serializeDailyItems(items: List<DailyForecastItem>): String {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("dateIso", item.dateIso)
                    put("weatherCode", item.weatherCode)
                    put("maxTemp", item.maxTemp)
                    put("minTemp", item.minTemp)
                    put("rainProbability", item.rainProbability)
                    put("rainSumMm", item.rainSumMm)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializeDailyItems(jsonStr: String): List<DailyForecastItem> {
        return try {
            val arr = JSONArray(jsonStr)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                DailyForecastItem(
                    dateIso = obj.optString("dateIso"),
                    weatherCode = obj.optInt("weatherCode"),
                    maxTemp = obj.optDouble("maxTemp"),
                    minTemp = obj.optDouble("minTemp"),
                    rainProbability = obj.optInt("rainProbability"),
                    rainSumMm = obj.optDouble("rainSumMm")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
