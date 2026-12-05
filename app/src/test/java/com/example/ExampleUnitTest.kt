package com.example

import com.example.data.model.BangladeshDistricts
import com.example.data.model.CropKnowledgeBase
import com.example.data.remote.DistrictWeatherReport
import com.example.data.remote.WeatherInterpreter
import com.example.util.formatTakaBn
import com.example.util.toBanglaDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun banglaDigits_convertsCorrectly() {
        assertEquals("২০২৬", "2026".toBanglaDigits())
        assertEquals("৳১,৫০০", 1500.0.formatTakaBn())
    }

    @Test
    fun districtsAndKnowledgeBase_arePopulated() {
        assertTrue(BangladeshDistricts.all.size >= 20)
        assertEquals("ঢাকা", BangladeshDistricts.findById("dhaka").nameBn)
        assertTrue(CropKnowledgeBase.pestAlerts.isNotEmpty())
        assertTrue(CropKnowledgeBase.cropTemplates.isNotEmpty())
    }

    @Test
    fun weatherInterpreter_generatesBanglaAdvice() {
        val rainyReport = DistrictWeatherReport(
            districtId = "sylhet",
            districtNameBn = "সিলেট",
            currentTemp = 28.0,
            humidity = 86,
            windSpeed = 12.0,
            todayRainProbability = 80,
            weatherCode = 63,
            dailyForecasts = emptyList(),
            updatedAtMillis = 0L,
            isFromOfflineCache = false
        )
        val advice = WeatherInterpreter.buildFarmingAdviceBn(rainyReport)
        assertTrue(advice.isNotEmpty())
        assertTrue(advice.any { it.contains("বৃষ্টি") })
    }
}
