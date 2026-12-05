package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CropKnowledgeBase
import com.example.data.model.PestAlertItem
import com.example.ui.components.KrishiTopBar

private val PEST_CROPS = listOf("সকল", "ধান", "আলু", "টমেটো", "বেগুন", "আম", "পাট")

@Composable
fun PestAlertScreen(
    onAskAiAboutPest: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedCrop by rememberSaveable { mutableStateOf("সকল") }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredPests = remember(selectedCrop, searchQuery) {
        CropKnowledgeBase.pestAlerts.filter { item ->
            val cropMatch = selectedCrop == "সকল" || item.cropBn == selectedCrop
            val queryMatch = searchQuery.isBlank() ||
                item.titleBn.contains(searchQuery, ignoreCase = true) ||
                item.cropBn.contains(searchQuery, ignoreCase = true) ||
                item.symptomsBn.contains(searchQuery, ignoreCase = true)
            cropMatch && queryMatch
        }
    }

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "পোকামাকড় ও রোগ সতর্কতা",
                subtitleBn = "ফসলভিত্তিক বালাই ও নিরাপদ দমন পরামর্শ",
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        placeholder = { Text("পোকা বা রোগের নাম খুঁজুন (যেমন: মাজরা, ব্লাস্ট)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pest_search_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PEST_CROPS.forEach { crop ->
                            FilterChip(
                                selected = selectedCrop == crop,
                                onClick = { selectedCrop = crop },
                                label = { Text(crop) }
                            )
                        }
                    }
                }

                if (filteredPests.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "এই অনুসন্ধানে কোনো তথ্য পাওয়া যায়নি",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "আপনি চাইলে এআই কৃষি সহায়কের কাছে সরাসরি প্রশ্ন করতে পারেন।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredPests, key = { it.id }) { pest ->
                        PestAlertCard(
                            item = pest,
                            onAskAi = {
                                onAskAiAboutPest(
                                    "${pest.cropBn} ফসলের '${pest.titleBn}' দমনের নিরাপদ ও জৈবিক উপায় সম্পর্কে বিস্তারিত বলুন।"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PestAlertCard(
    item: PestAlertItem,
    onAskAi: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = null,
                        tint = if (item.isHighRisk) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${item.cropBn} • ${item.seasonBn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    color = if (item.isHighRisk) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = item.severityBn,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.isHighRisk) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = item.titleBn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            LabeledPestSection(labelBn = "লক্ষণ:", bodyBn = item.symptomsBn)
            LabeledPestSection(labelBn = "প্রতিরোধ:", bodyBn = item.preventionBn)
            LabeledPestSection(labelBn = "নিরাপদ ব্যবস্থাপনা:", bodyBn = item.safeManagementBn)

            OutlinedButton(
                onClick = onAskAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pest_ask_ai_${item.id}"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("এআই-কে বিস্তারিত জিজ্ঞাসা করুন")
            }
        }
    }
}

@Composable
private fun LabeledPestSection(labelBn: String, bodyBn: String) {
    Column {
        Text(
            text = labelBn,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = bodyBn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
