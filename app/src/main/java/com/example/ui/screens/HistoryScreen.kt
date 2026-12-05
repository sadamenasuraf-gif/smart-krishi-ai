package com.example.ui.screens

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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CropPlanWithMilestones
import com.example.data.local.PlantDiagnosisEntity
import com.example.data.local.ProfitCalculationEntity
import com.example.ui.components.KrishiTopBar
import com.example.util.formatBanglaDate
import com.example.util.formatBanglaDateTime
import com.example.util.formatTakaBn
import com.example.util.toBanglaDecimal
import com.example.util.toBanglaString
import java.io.File

@Composable
fun HistoryScreen(
    diagnoses: List<PlantDiagnosisEntity>,
    profitCalculations: List<ProfitCalculationEntity>,
    cropPlans: List<CropPlanWithMilestones>,
    onDeleteDiagnosis: (Long) -> Unit,
    onDeleteProfit: (Long) -> Unit,
    onDeletePlan: (Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        "রোগ নির্ণয় (${diagnoses.size.toBanglaString()})",
        "লাভ-ক্ষতি (${profitCalculations.size.toBanglaString()})",
        "ফসল সূচি (${cropPlans.size.toBanglaString()})"
    )

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "সংরক্ষিত কৃষি ইতিহাস",
                subtitleBn = "অফলাইনে সংরক্ষিত আপনার সকল তথ্য",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, maxLines = 1) },
                            modifier = Modifier.testTag("history_tab_$index")
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            if (diagnoses.isEmpty()) {
                                item {
                                    EmptyHistoryCard("এখনও কোনো গাছের রোগ নির্ণয়ের ইতিহাস নেই। এআই প্ল্যান্ট ডাক্তার ব্যবহার করলে ফলাফল এখানে স্বয়ংক্রিয়ভাবে সংরক্ষিত হবে।")
                                }
                            } else {
                                items(diagnoses, key = { it.id }) { item ->
                                    DiagnosisHistoryCard(
                                        item = item,
                                        onDelete = { onDeleteDiagnosis(item.id) }
                                    )
                                }
                            }
                        }
                        1 -> {
                            if (profitCalculations.isEmpty()) {
                                item {
                                    EmptyHistoryCard("এখনও কোনো লাভ-ক্ষতির হিসাব সংরক্ষণ করা হয়নি।")
                                }
                            } else {
                                items(profitCalculations, key = { it.id }) { calc ->
                                    ProfitHistoryCard(
                                        item = calc,
                                        onDelete = { onDeleteProfit(calc.id) }
                                    )
                                }
                            }
                        }
                        else -> {
                            if (cropPlans.isEmpty()) {
                                item {
                                    EmptyHistoryCard("এখনও কোনো ফসল পরিকল্পনা তৈরি করা হয়নি।")
                                }
                            } else {
                                items(cropPlans, key = { it.plan.id }) { plan ->
                                    PlanHistoryCard(
                                        item = plan,
                                        onDelete = { onDeletePlan(plan.plan.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(messageBn: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = messageBn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DiagnosisHistoryCard(
    item: PlantDiagnosisEntity,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!item.imagePath.isNullOrBlank()) {
                    AsyncImage(
                        model = File(item.imagePath),
                        contentDescription = item.cropNameBn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.cropNameBn} • ${item.confidenceLevelBn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = item.diseaseNameBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.timestamp.formatBanglaDateTime(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_diag_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "মুছুন",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (item.treatmentBn.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "পরামর্শ: ${item.treatmentBn}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProfitHistoryCard(
    item: ProfitCalculationEntity,
    onDelete: () -> Unit
) {
    val isProfit = item.estimatedProfit >= 0.0
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.cropNameBn} (${item.landSize.toBanglaDecimal(1)} ${item.landUnitBn})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "মোট খরচ: ${item.totalCost.formatTakaBn()} • আয়: ${item.expectedIncome.formatTakaBn()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = if (isProfit) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = (if (isProfit) "লাভ: " else "ক্ষতি: ") + kotlin.math.abs(item.estimatedProfit).formatTakaBn(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isProfit) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.timestamp.formatBanglaDateTime(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_profit_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "মুছুন",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun PlanHistoryCard(
    item: CropPlanWithMilestones,
    onDelete: () -> Unit
) {
    val completed = item.milestones.count { it.isCompleted }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.plan.cropNameBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "রোপণ: ${item.plan.plantingDateMillis.formatBanglaDate()} • সম্পন্ন: ${completed.toBanglaString()}/${item.milestones.size.toBanglaString()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_history_plan_${item.plan.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "মুছুন",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
