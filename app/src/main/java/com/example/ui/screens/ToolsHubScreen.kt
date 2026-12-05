package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.KrishiTopBar
import com.example.ui.navigation.KrishiRoutes

private data class ToolMenuItem(
    val titleBn: String,
    val descBn: String,
    val icon: ImageVector,
    val route: String,
    val testTag: String
)

@Composable
fun ToolsHubScreen(
    onNavigate: (String) -> Unit
) {
    val tools = listOf(
        ToolMenuItem(
            titleBn = "ফসলের লাভ-ক্ষতি হিসাব",
            descBn = "জমি, বীজ, সার ও শ্রমিকের খরচ থেকে লাভ-ক্ষতি হিসাব করুন",
            icon = Icons.Default.Calculate,
            route = KrishiRoutes.PROFIT_CALCULATOR,
            testTag = "tools_profit_calculator"
        ),
        ToolMenuItem(
            titleBn = "পোকামাকড় ও রোগ সতর্কতা",
            descBn = "বাংলাদেশের প্রধান ফসলের বালাই ও নিরাপদ দমন পরামর্শ",
            icon = Icons.Default.BugReport,
            route = KrishiRoutes.PEST_ALERT,
            testTag = "tools_pest_alert"
        ),
        ToolMenuItem(
            titleBn = "ফসল পরিকল্পনা ও সময়সূচী",
            descBn = "চারা রোপণের তারিখ দিয়ে সেচ, সার ও ফসল কাটার সূচি বানান",
            icon = Icons.Default.CalendarMonth,
            route = KrishiRoutes.CROP_PLANNER,
            testTag = "tools_crop_planner"
        ),
        ToolMenuItem(
            titleBn = "সংরক্ষিত কৃষি ইতিহাস",
            descBn = "অফলাইনে সংরক্ষিত রোগ নির্ণয়, হিসাব ও ফসল পরিকল্পনা দেখুন",
            icon = Icons.Default.History,
            route = KrishiRoutes.HISTORY,
            testTag = "tools_history"
        ),
        ToolMenuItem(
            titleBn = "সেটিংস, সম্পর্কে ও যোগাযোগ",
            descBn = "জেলা পরিবর্তন, ডার্ক মোড, কৃষি কল সেন্টার ও প্রকল্প তথ্য",
            icon = Icons.Default.Info,
            route = KrishiRoutes.SETTINGS_ABOUT,
            testTag = "tools_settings_about"
        )
    )

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "কৃষি টুলস ও ইতিহাস",
                subtitleBn = "অফলাইন ও স্মার্ট খামার ব্যবস্থাপনা"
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tools) { item ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onNavigate(item.route) }
                            .testTag(item.testTag)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.titleBn,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleBn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.descBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
