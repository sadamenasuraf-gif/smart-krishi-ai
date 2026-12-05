package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "krishi_prefs")

data class UserPreferences(
    val selectedDistrictId: String = "dhaka",
    val defaultLandUnitBn: String = "শতাংশ",
    val isDarkTheme: Boolean = false,
    val farmerName: String = "কৃষক ভাই"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DISTRICT_ID = stringPreferencesKey("selected_district_id")
        val LAND_UNIT = stringPreferencesKey("default_land_unit_bn")
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val FARMER_NAME = stringPreferencesKey("farmer_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            selectedDistrictId = prefs[Keys.DISTRICT_ID] ?: "dhaka",
            defaultLandUnitBn = prefs[Keys.LAND_UNIT] ?: "শতাংশ",
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            farmerName = prefs[Keys.FARMER_NAME] ?: "কৃষক ভাই"
        )
    }

    suspend fun setSelectedDistrict(districtId: String) {
        context.dataStore.edit { it[Keys.DISTRICT_ID] = districtId }
    }

    suspend fun setDefaultLandUnit(unitBn: String) {
        context.dataStore.edit { it[Keys.LAND_UNIT] = unitBn }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setFarmerName(name: String) {
        context.dataStore.edit { it[Keys.FARMER_NAME] = name.trim().ifEmpty { "কৃষক ভাই" } }
    }
}
