package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAiRepository
import com.example.ai.PlantDoctorAnalysis
import com.example.data.KrishiRepository
import com.example.data.local.PlantDiagnosisEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private const val TAG = "PlantDoctorViewModel"

sealed interface PlantDoctorUiState {
    data object Idle : PlantDoctorUiState
    data object Loading : PlantDoctorUiState
    data class Success(
        val analysis: PlantDoctorAnalysis,
        val savedToHistory: Boolean = false
    ) : PlantDoctorUiState
    data class Error(val messageBn: String) : PlantDoctorUiState
}

class PlantDoctorViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepo = GeminiAiRepository()
    private val krishiRepo = KrishiRepository(application)

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _uiState = MutableStateFlow<PlantDoctorUiState>(PlantDoctorUiState.Idle)
    val uiState: StateFlow<PlantDoctorUiState> = _uiState.asStateFlow()

    fun setImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
        _uiState.value = PlantDoctorUiState.Idle
    }

    fun reset() {
        _selectedImageUri.value = null
        _uiState.value = PlantDoctorUiState.Idle
    }

    fun analyzeSelectedImage(farmerNote: String) {
        val uri = _selectedImageUri.value ?: run {
            _uiState.value = PlantDoctorUiState.Error("অনুগ্রহ করে প্রথমে গাছ বা পাতার একটি ছবি নির্বাচন করুন।")
            return
        }

        viewModelScope.launch {
            _uiState.value = PlantDoctorUiState.Loading
            try {
                val bitmap = loadBitmapFromUri(uri)
                    ?: throw IllegalArgumentException("ছবিটি পড়া যায়নি। অনুগ্রহ করে অন্য ছবি চেষ্টা করুন।")

                val analysis = aiRepo.analyzePlantImage(bitmap, farmerNote)
                val savedPath = persistThumbnailLocally(bitmap)
                krishiRepo.saveDiagnosis(
                    PlantDiagnosisEntity(
                        cropNameBn = analysis.cropNameBn,
                        diseaseNameBn = analysis.diseaseNameBn,
                        confidenceLevelBn = analysis.confidenceLevelBn,
                        symptomsBn = analysis.symptomsBn,
                        explanationBn = analysis.explanationBn,
                        treatmentBn = analysis.treatmentBn,
                        preventionBn = analysis.preventionBn,
                        expertConsultationNeeded = analysis.expertConsultationNeeded,
                        imagePath = savedPath
                    )
                )
                _uiState.value = PlantDoctorUiState.Success(analysis = analysis, savedToHistory = true)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Plant analysis timed out", e)
                _uiState.value = PlantDoctorUiState.Error(
                    "ছবি বিশ্লেষণে নির্ধারিত সময়ের চেয়ে বেশি সময় লেগেছে। ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Plant diagnosis failed", e)
                val detail = e.localizedMessage ?: "অজানা ত্রুটি"
                _uiState.value = PlantDoctorUiState.Error(
                    "এআই রোগ নির্ণয়ে সমস্যা হয়েছে: $detail"
                )
            }
        }
    }

    private suspend fun loadBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        val context = getApplication<Application>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }

    private suspend fun persistThumbnailLocally(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(getApplication<Application>().filesDir, "plant_photos")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "diag_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            Log.w(TAG, "Failed to persist plant thumbnail", e)
            null
        }
    }
}
