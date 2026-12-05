package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentWeatherDto?,
    val daily: DailyWeatherDto?
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
    @Json(name = "temperature_2m") val temperature2m: Double,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double,
    @Json(name = "weather_code") val weatherCode: Int
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
    val time: List<String>,
    @Json(name = "weather_code") val weatherCode: List<Int>,
    @Json(name = "temperature_2m_max") val temperature2mMax: List<Double>,
    @Json(name = "temperature_2m_min") val temperature2mMin: List<Double>,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int>,
    @Json(name = "precipitation_sum") val precipitationSum: List<Double>
)

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,precipitation_sum",
        @Query("timezone") timezone: String = "Asia/Dhaka",
        @Query("forecast_days") forecastDays: Int = 7
    ): OpenMeteoResponse

    companion object {
        private const val BASE_URL = "https://api.open-meteo.com/"

        fun create(): OpenMeteoService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(OpenMeteoService::class.java)
        }
    }
}

data class DailyForecastItem(
    val dateIso: String,
    val weatherCode: Int,
    val maxTemp: Double,
    val minTemp: Double,
    val rainProbability: Int,
    val rainSumMm: Double
)

data class DistrictWeatherReport(
    val districtId: String,
    val districtNameBn: String,
    val currentTemp: Double,
    val humidity: Int,
    val windSpeed: Double,
    val todayRainProbability: Int,
    val weatherCode: Int,
    val dailyForecasts: List<DailyForecastItem>,
    val updatedAtMillis: Long,
    val isFromOfflineCache: Boolean
)

object WeatherInterpreter {
    fun describeCodeBn(code: Int): String = when (code) {
        0 -> "পরিষ্কার আকাশ"
        1, 2 -> "আংশিক মেঘলা"
        3 -> "মেঘলা আকাশ"
        45, 48 -> "কুয়াশাচ্ছন্ন"
        51, 53, 55 -> "হালকা গুঁড়ি গুঁড়ি বৃষ্টি"
        61, 63 -> "হালকা থেকে মাঝারি বৃষ্টি"
        65 -> "ভারী বৃষ্টিপাত"
        80, 81, 82 -> "দমকা বৃষ্টি"
        95, 96, 99 -> "বজ্রসহ বৃষ্টিপাত"
        else -> "পরিবর্তনশীল আবহাওয়া"
    }

    fun buildFarmingAdviceBn(report: DistrictWeatherReport): List<String> {
        val tips = mutableListOf<String>()
        if (report.todayRainProbability >= 60 || report.weatherCode in listOf(61, 63, 65, 80, 81, 82, 95, 96, 99)) {
            tips.add("আজ বৃষ্টির সম্ভাবনা বেশি (${report.todayRainProbability}%)। জমিতে বালাইনাশক বা ইউরিয়া সার স্প্রে করা থেকে বিরত থাকুন, নতুবা বৃষ্টিতে ধুয়ে যেতে পারে।")
            tips.add("নিচু জমি ও সবজি ক্ষেতে অতিরিক্ত পানি জমে থাকলে দ্রুত নালা কেটে পানি নিষ্কাশনের ব্যবস্থা করুন।")
        } else if (report.todayRainProbability <= 25 && report.currentTemp >= 32.0) {
            tips.add("তাপমাত্রা বেশি (${report.currentTemp.toInt()}°সে) এবং বৃষ্টির সম্ভাবনা কম। সকাল বা বিকেলে জমিতে হালকা সেচ দিন।")
            tips.add("মালচিং বা খড় বিছিয়ে মাটির আর্দ্রতা ধরে রাখুন যাতে চারা নেতিয়ে না পড়ে।")
        } else {
            tips.add("আবহাওয়া কৃষিকাজের জন্য অনুকূল। নিয়মিত আগাছা পরিষ্কার ও সুষম সার প্রয়োগের উপযুক্ত সময়।")
        }

        if (report.humidity >= 80) {
            tips.add("বাতাসে আর্দ্রতা বেশি (${report.humidity}%)। ধান ও সবজিতে ছত্রাকজনিত রোগ (যেমন ব্লাস্ট বা পাতা ঝলসানো) বাড়তে পারে—জমি পর্যবেক্ষণ করুন।")
        }

        if (report.windSpeed >= 18.0) {
            tips.add("বাতাসের গতি তুলনামূলক বেশি। কলা, টমেটো বা লতানো সবজির মাচা ও খুঁটি শক্ত করে বেঁধে দিন।")
        }
        return tips
    }
}
