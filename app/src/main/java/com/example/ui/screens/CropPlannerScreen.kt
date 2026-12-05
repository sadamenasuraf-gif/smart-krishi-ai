package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.CropMilestoneEntity
import com.example.data.local.CropPlanWithMilestones
import com.example.data.model.CropKnowledgeBase
import com.example.ui.components.KrishiTopBar
import com.example.util.formatBanglaDate
import com.example.util.toBanglaString
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropPlannerScreen(
    plans: List<CropPlanWithMilestones>,
    onCreatePlan: (cropNameBn: String, plantingDateMillis: Long, notesBn: String) -> Unit,
    onToggleMilestone: (milestoneId: Long, completed: Boolean) -> Unit,
    onDeletePlan: (planId: Long) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val templates = CropKnowledgeBase.cropTemplates
    var selectedCrop by rememberSaveable { mutableStateOf(templates.first().cropNameBn) }
    var plantingDateMillis by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var notesInput by rememberSaveable { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedTemplate = remember(selectedCrop) {
        templates.find { it.cropNameBn == selectedCrop } ?: templates.first()
    }

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "ফসল পরিকল্পনা ও সূচি",
                subtitleBn = "রোপণ থেকে ফসল সংগ্রহ পর্যন্ত ধাপে ধাপে সময়সূচী",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Create New Plan Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "নতুন ফসল পরিকল্পনা তৈরি করুন",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ফসল বেছে নিন:",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                templates.forEach { tmpl ->
                                    FilterChip(
                                        selected = selectedCrop == tmpl.cropNameBn,
                                        onClick = { selectedCrop = tmpl.cropNameBn },
                                        label = { Text(tmpl.cropNameBn) }
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "মৌসুম: ${selectedTemplate.seasonBn} • সময়কাল: প্রায় ${selectedTemplate.durationDays.toBanglaString()} দিন",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = selectedTemplate.summaryBn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("planner_date_picker_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("রোপণ/বপনের তারিখ: ${plantingDateMillis.formatBanglaDate()}")
                            }

                            OutlinedTextField(
                                value = notesInput,
                                onValueChange = { notesInput = it },
                                label = { Text("জমির নোট (ঐচ্ছিক)") },
                                placeholder = { Text("যেমন: উত্তর পাড়ের ৩০ শতাংশ জমি") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("planner_notes_input")
                            )

                            Button(
                                onClick = {
                                    onCreatePlan(selectedCrop, plantingDateMillis, notesInput)
                                    notesInput = ""
                                    Toast.makeText(
                                        context,
                                        "$selectedCrop এর সময়সূচী তৈরি হয়েছে!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("planner_create_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সময়সূচী তৈরি করুন", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }

                // Active Crop Plans
                item {
                    Text(
                        text = "আপনার সক্রিয় ফসল সূচি (${plans.size.toBanglaString()})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (plans.isEmpty()) {
                    item {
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
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "এখনও কোনো ফসল পরিকল্পনা তৈরি হয়নি",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "ওপর থেকে ফসল ও তারিখ বেছে নিয়ে আপনার সেচ, সার ও ফসল কাটার সময়সূচী তৈরি করুন।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(plans, key = { it.plan.id }) { planWithMilestones ->
                        CropPlanCard(
                            item = planWithMilestones,
                            onToggleMilestone = onToggleMilestone,
                            onDeletePlan = { onDeletePlan(planWithMilestones.plan.id) }
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = plantingDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { plantingDateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("নিশ্চিত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("বাতিল")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun CropPlanCard(
    item: CropPlanWithMilestones,
    onToggleMilestone: (Long, Boolean) -> Unit,
    onDeletePlan: () -> Unit
) {
    val plan = item.plan
    val sortedMilestones = remember(item.milestones) {
        item.milestones.sortedBy { it.dayOffset }
    }
    val completedCount = sortedMilestones.count { it.isCompleted }
    val harvestMillis = plan.plantingDateMillis + TimeUnit.DAYS.toMillis(plan.harvestEstimateDays.toLong())

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.cropNameBn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "রোপণ: ${plan.plantingDateMillis.formatBanglaDate()} • সংগ্রহ: ${harvestMillis.formatBanglaDate()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (plan.notesBn.isNotBlank()) {
                        Text(
                            text = plan.notesBn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDeletePlan,
                    modifier = Modifier.testTag("delete_plan_${plan.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "পরিকল্পনা মুছুন",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "সম্পন্ন: ${completedCount.toBanglaString()} / ${sortedMilestones.size.toBanglaString()} ধাপ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()

            sortedMilestones.forEach { milestone ->
                MilestoneRow(
                    milestone = milestone,
                    plantingDateMillis = plan.plantingDateMillis,
                    onToggle = { checked -> onToggleMilestone(milestone.id, checked) }
                )
            }
        }
    }
}

@Composable
private fun MilestoneRow(
    milestone: CropMilestoneEntity,
    plantingDateMillis: Long,
    onToggle: (Boolean) -> Unit
) {
    val targetMillis = plantingDateMillis + TimeUnit.DAYS.toMillis(milestone.dayOffset.toLong())
    val categoryIcon = when (milestone.category) {
        "WATER" -> Icons.Default.WaterDrop
        "FERTILIZER" -> Icons.Default.Science
        "HARVEST" -> Icons.Default.Agriculture
        else -> Icons.Default.Eco
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = milestone.isCompleted,
            onCheckedChange = onToggle,
            modifier = Modifier.testTag("milestone_check_${milestone.id}")
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${targetMillis.formatBanglaDate()} (${milestone.dayOffset.toBanglaString()}তম দিন)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = milestone.titleBn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (milestone.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                text = milestone.descriptionBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
