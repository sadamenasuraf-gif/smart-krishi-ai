package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KrishiRepository
import com.example.data.local.CropPlanWithMilestones
import com.example.data.local.PlantDiagnosisEntity
import com.example.data.local.ProfitCalculationEntity
import com.example.data.local.UserPreferences
import com.example.data.model.BangladeshDistrict
import com.example.data.model.BangladeshDistricts
import com.example.data.remote.DistrictWeatherReport
import com.example.util.isNetworkAvailable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val report: DistrictWeatherReport) : WeatherUiState
    data class Error(val messageBn: String) : WeatherUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository = KrishiRepository(application)

    val preferences: StateFlow<UserPreferences> = repository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    val diagnosesHistory: StateFlow<List<PlantDiagnosisEntity>> = repository.allDiagnoses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profitHistory: StateFlow<List<ProfitCalculationEntity>> = repository.allProfitCalculations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cropPlans: StateFlow<List<CropPlanWithMilestones>> = repository.allCropPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _isOnline = MutableStateFlow(isNetworkAvailable(application))
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    init {
        viewModelScope.launch {
            repository.userPreferences.collectLatest { prefs ->
                val district = BangladeshDistricts.findById(prefs.selectedDistrictId)
                refreshWeather(district)
            }
        }
    }

    fun checkConnectivity() {
        _isOnline.value = isNetworkAvailable(getApplication())
    }

    fun selectDistrict(district: BangladeshDistrict) {
        viewModelScope.launch {
            repository.setSelectedDistrict(district.id)
        }
    }

    fun refreshCurrentWeather() {
        val district = BangladeshDistricts.findById(preferences.value.selectedDistrictId)
        refreshWeather(district)
    }

    private fun refreshWeather(district: BangladeshDistrict) {
        checkConnectivity()
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            val result = repository.fetchWeatherForDistrict(district)
            result.fold(
                onSuccess = { report ->
                    _weatherState.value = WeatherUiState.Success(report)
                },
                onFailure = { error ->
                    val offlineHint = if (!_isOnline.value) {
                        "ইন্টারনেট সংযোগ নেই এবং এই জেলার জন্য আগে থেকে সংরক্ষিত কোনো আবহাওয়া তথ্য পাওয়া যায়নি।"
                    } else {
                        "আবহাওয়ার তথ্য আনতে সমস্যা হয়েছে (${error.localizedMessage ?: "নেটওয়ার্ক ত্রুটি"})। অনুগ্রহ করে আবার চেষ্টা করুন।"
                    }
                    _weatherState.value = WeatherUiState.Error(offlineHint)
                }
            )
        }
    }

    fun saveProfitRecord(
        cropNameBn: String,
        landSize: Double,
        landUnitBn: String,
        seedCost: Double,
        fertilizerCost: Double,
        laborCost: Double,
        otherCost: Double,
        expectedIncome: Double,
        onSaved: () -> Unit
    ) {
        val totalCost = seedCost + fertilizerCost + laborCost + otherCost
        val profit = expectedIncome - totalCost
        viewModelScope.launch {
            repository.saveProfitCalculation(
                ProfitCalculationEntity(
                    cropNameBn = cropNameBn,
                    landSize = landSize,
                    landUnitBn = landUnitBn,
                    seedCost = seedCost,
                    fertilizerCost = fertilizerCost,
                    laborCost = laborCost,
                    otherCost = otherCost,
                    expectedIncome = expectedIncome,
                    totalCost = totalCost,
                    estimatedProfit = profit
                )
            )
            onSaved()
        }
    }

    fun deleteProfitRecord(id: Long) {
        viewModelScope.launch { repository.deleteProfitCalculation(id) }
    }

    fun deleteDiagnosis(id: Long) {
        viewModelScope.launch { repository.deleteDiagnosis(id) }
    }

    fun createCropPlan(cropNameBn: String, plantingDateMillis: Long, notesBn: String) {
        viewModelScope.launch {
            repository.createCropPlan(cropNameBn, plantingDateMillis, notesBn)
        }
    }

    fun toggleMilestone(milestoneId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleMilestone(milestoneId, completed)
        }
    }

    fun deleteCropPlan(planId: Long) {
        viewModelScope.launch {
            repository.deleteCropPlan(planId)
        }
    }

    fun setDefaultLandUnit(unitBn: String) {
        viewModelScope.launch { repository.setDefaultLandUnit(unitBn) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun setFarmerName(name: String) {
        viewModelScope.launch { repository.setFarmerName(name) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { repository.clearAllFarmingHistory() }
    }
}
