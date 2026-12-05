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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.UserPreferences
import com.example.data.remote.WeatherInterpreter
import com.example.ui.components.KrishiLogoBadge
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.navigation.KrishiRoutes
import com.example.ui.viewmodel.WeatherUiState
import com.example.util.toBanglaDecimal
import com.example.util.toBanglaString

private data class FeatureTile(
    val titleBn: String,
    val subtitleBn: String,
    val icon: ImageVector,
    val route: String,
    val containerColor: Color,
    val iconTint: Color,
    val testTag: String
)

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    weatherState: WeatherUiState,
    isOnline: Boolean,
    diagnosesCount: Int,
    plansCount: Int,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val features = listOf(
        FeatureTile(
            titleBn = "এআই প্ল্যান্ট ডাক্তার",
            subtitleBn = "ছবি তুলে রোগ নির্ণয় ও পরামর্শ",
            icon = Icons.Default.CameraAlt,
            route = KrishiRoutes.PLANT_DOCTOR,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.primary,
            testTag = "home_tile_plant_doctor"
        ),
        FeatureTile(
            titleBn = "স্মার্ট আবহাওয়া",
            subtitleBn = "জেলার আবহাওয়া ও কৃষি সতর্কতা",
            icon = Icons.Default.WbSunny,
            route = KrishiRoutes.WEATHER,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            iconTint = MaterialTheme.colorScheme.tertiary,
            testTag = "home_tile_weather"
        ),
        FeatureTile(
            titleBn = "লাভ-ক্ষতি হিসাব",
            subtitleBn = "খরচ ও সম্ভাব্য আয়ের ক্যালকুলেটর",
            icon = Icons.Default.Calculate,
            route = KrishiRoutes.PROFIT_CALCULATOR,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.secondary,
            testTag = "home_tile_profit"
        ),
        FeatureTile(
            titleBn = "পোকামাকড় সতর্কতা",
            subtitleBn = "ফসলভিত্তিক বালাই ও দমন পদ্ধতি",
            icon = Icons.Default.BugReport,
            route = KrishiRoutes.PEST_ALERT,
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
            iconTint = MaterialTheme.colorScheme.error,
            testTag = "home_tile_pests"
        ),
        FeatureTile(
            titleBn = "ফসল পরিকল্পনা",
            subtitleBn = "সেচ, সার ও ফসল কাটার সূচি",
            icon = Icons.Default.CalendarMonth,
            route = KrishiRoutes.CROP_PLANNER,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
            iconTint = MaterialTheme.colorScheme.primary,
            testTag = "home_tile_planner"
        ),
        FeatureTile(
            titleBn = "কৃষি এআই সহায়ক",
            subtitleBn = "বাংলায় যেকোনো কৃষি প্রশ্ন করুন",
            icon = Icons.Default.ChatBubble,
            route = KrishiRoutes.AI_CHAT,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
            iconTint = MaterialTheme.colorScheme.tertiary,
            testTag = "home_tile_ai_chat"
        ),
        FeatureTile(
            titleBn = "সংরক্ষিত ইতিহাস",
            subtitleBn = "রোগ নির্ণয় (${diagnosesCount.toBanglaString()}) ও হিসাব",
            icon = Icons.Default.History,
            route = KrishiRoutes.HISTORY,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            testTag = "home_tile_history"
        ),
        FeatureTile(
            titleBn = "সেটিংস ও যোগাযোগ",
            subtitleBn = "জেলা, থিম ও কৃষি হেল্পলাইন",
            icon = Icons.Default.Settings,
            route = KrishiRoutes.SETTINGS_ABOUT,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            testTag = "home_tile_settings"
        )
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Top Welcome Header with App Logo
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KrishiLogoBadge(sizeDp = 48)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "কৃষি বন্ধু এআই",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "স্বাগতম, ${preferences.farmerName}!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { onNavigate(KrishiRoutes.SETTINGS_ABOUT) },
                        modifier = Modifier.testTag("home_settings_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "সেটিংস",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                OfflineStatusBanner(isOnline = isOnline)
            }

            // Hero Farm Illustration Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_farm_1796380382480),
                            contentDescription = "বাংলাদেশের সবুজ ধানের ক্ষেত",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xCC0D2E10)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "বাংলাদেশের স্মার্ট কৃষি সহায়ক",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "সুস্থ ফসল, সমৃদ্ধ কৃষক",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "এআই দিয়ে গাছের রোগ শনাক্ত করুন এবং আবহাওয়া ও লাভ-ক্ষতি জানুন সহজে।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Live Weather Quick Snapshot Card
            item {
                WeatherSnapshotCard(
                    weatherState = weatherState,
                    plansCount = plansCount,
                    onClick = { onNavigate(KrishiRoutes.WEATHER) }
                )
            }

            // Section Title
            item {
                Text(
                    text = "সকল কৃষি সেবা",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // 2-Column Quick Access Grid
            val rows = features.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (tile in pair) {
                        FeatureTileCard(
                            tile = tile,
                            onClick = { onNavigate(tile.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherSnapshotCard(
    weatherState: WeatherUiState,
    plansCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("home_weather_snapshot"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "আবহাওয়া",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    when (weatherState) {
                        is WeatherUiState.Loading -> {
                            Text(
                                text = "আবহাওয়া লোড হচ্ছে...",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "লাইভ তথ্য সংগ্রহ করা হচ্ছে",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is WeatherUiState.Success -> {
                            val r = weatherState.report
                            Text(
                                text = "${r.districtNameBn} • ${r.currentTemp.toBanglaDecimal(1)}°সে",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${WeatherInterpreter.describeCodeBn(r.weatherCode)} | বৃষ্টির সম্ভাবনা ${r.todayRainProbability.toBanglaString()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        is WeatherUiState.Error -> {
                            Text(
                                text = "আবহাওয়া দেখতে ট্যাপ করুন",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "জেলার আবহাওয়া ও চাষাবাদ পরামর্শ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "পরিকল্পনা: ${plansCount.toBanglaString()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun FeatureTileCard(
    tile: FeatureTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(tile.testTag),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tile.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.titleBn,
                    tint = tile.iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = tile.titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tile.subtitleBn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}
