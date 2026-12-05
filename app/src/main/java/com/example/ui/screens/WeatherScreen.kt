package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BangladeshDistrict
import com.example.data.model.BangladeshDistricts
import com.example.data.remote.DailyForecastItem
import com.example.data.remote.DistrictWeatherReport
import com.example.data.remote.WeatherInterpreter
import com.example.ui.components.KrishiErrorCard
import com.example.ui.components.KrishiLoadingCard
import com.example.ui.components.KrishiTopBar
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.viewmodel.WeatherUiState
import com.example.util.formatBanglaDateTime
import com.example.util.toBanglaDecimal
import com.example.util.toBanglaDigits
import com.example.util.toBanglaString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    selectedDistrictId: String,
    weatherState: WeatherUiState,
    isOnline: Boolean,
    onSelectDistrict: (BangladeshDistrict) -> Unit,
    onRefresh: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    var showDistrictSheet by remember { mutableStateOf(false) }
    val currentDistrict = remember(selectedDistrictId) {
        BangladeshDistricts.findById(selectedDistrictId)
    }

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "স্মার্ট আবহাওয়া",
                subtitleBn = "${currentDistrict.nameBn}, ${currentDistrict.divisionBn}",
                canNavigateBack = onNavigateBack != null,
                onNavigateBack = { onNavigateBack?.invoke() },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("weather_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "তথ্য হালনাগাদ করুন"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    OfflineStatusBanner(isOnline = isOnline)
                }

                // District Selector Button Card
                item {
                    OutlinedCard(
                        onClick = { showDistrictSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weather_select_district_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "নির্বাচিত জেলা: ${currentDistrict.nameBn}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${currentDistrict.divisionBn} • পরিবর্তন করতে ট্যাপ করুন",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "পরিবর্তন",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                when (weatherState) {
                    is WeatherUiState.Loading -> {
                        item {
                            KrishiLoadingCard(
                                messageBn = "${currentDistrict.nameBn} জেলার লাইভ আবহাওয়া ও পূর্বাভাস আনা হচ্ছে..."
                            )
                        }
                    }
                    is WeatherUiState.Error -> {
                        item {
                            KrishiErrorCard(
                                messageBn = weatherState.messageBn,
                                onRetry = onRefresh
                            )
                        }
                    }
                    is WeatherUiState.Success -> {
                        val report = weatherState.report
                        item {
                            WeatherHeroCard(report = report)
                        }
                        item {
                            WeatherMetricsRow(report = report)
                        }
                        item {
                            FarmingAdviceCard(report = report)
                        }
                        item {
                            Text(
                                text = "৭ দিনের আবহাওয়ার পূর্বাভাস",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(report.dailyForecasts) { day ->
                            DailyForecastRow(item = day)
                        }
                    }
                }
            }
        }
    }

    if (showDistrictSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var searchQuery by remember { mutableStateOf("") }
        val filtered = remember(searchQuery) {
            if (searchQuery.isBlank()) {
                BangladeshDistricts.all
            } else {
                BangladeshDistricts.all.filter {
                    it.nameBn.contains(searchQuery, ignoreCase = true) ||
                        it.divisionBn.contains(searchQuery, ignoreCase = true)
                }
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showDistrictSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "বাংলাদেশের জেলা নির্বাচন করুন",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("জেলার নাম লিখুন (যেমন: বগুড়া, সিলেট)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weather_district_search"),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { district ->
                        val isSelected = district.id == selectedDistrictId
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectDistrict(district)
                                    showDistrictSheet = false
                                }
                                .testTag("district_option_${district.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = district.nameBn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = district.divisionBn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "নির্বাচিত",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun WeatherHeroCard(report: DistrictWeatherReport) {
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_weather_bengal_1796380382991),
                contentDescription = "বাংলাদেশের আকাশ ও কৃষি আবহাওয়া",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x55002B3D), Color(0xCC0C2E14))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = report.districtNameBn,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (report.isFromOfflineCache) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "ক্যাশড তথ্য",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${report.currentTemp.toBanglaDecimal(1)}° সেলসিয়াস • ${WeatherInterpreter.describeCodeBn(report.weatherCode)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "হালনাগাদ: ${report.updatedAtMillis.formatBanglaDateTime()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun WeatherMetricsRow(report: DistrictWeatherReport) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WeatherMetricCard(
            titleBn = "বৃষ্টির সম্ভাবনা",
            valueBn = "${report.todayRainProbability.toBanglaString()}%",
            icon = Icons.Default.WaterDrop,
            modifier = Modifier.weight(1f)
        )
        WeatherMetricCard(
            titleBn = "আর্দ্রতা",
            valueBn = "${report.humidity.toBanglaString()}%",
            icon = Icons.Default.Thermostat,
            modifier = Modifier.weight(1f)
        )
        WeatherMetricCard(
            titleBn = "বাতাসের গতি",
            valueBn = "${report.windSpeed.toBanglaDecimal(0)} কিমি/ঘ",
            icon = Icons.Default.Air,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun WeatherMetricCard(
    titleBn: String,
    valueBn: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = titleBn,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = valueBn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = titleBn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FarmingAdviceCard(report: DistrictWeatherReport) {
    val tips = remember(report) { WeatherInterpreter.buildFarmingAdviceBn(report) }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "আজকের কৃষি পরামর্শ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            tips.forEach { tip ->
                Text(
                    text = "• $tip",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyForecastRow(item: DailyForecastItem) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.dateIso.toBanglaDigits(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = WeatherInterpreter.describeCodeBn(item.weatherCode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${item.maxTemp.toBanglaDecimal(0)}° / ${item.minTemp.toBanglaDecimal(0)}°সে",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "বৃষ্টি: ${item.rainProbability.toBanglaString()}% (${item.rainSumMm.toBanglaDecimal(1)} মিমি)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}
