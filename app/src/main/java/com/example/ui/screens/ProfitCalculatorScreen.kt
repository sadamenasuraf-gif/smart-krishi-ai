package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.KrishiTopBar
import com.example.util.formatTakaBn
import com.example.util.toBanglaDecimal

private val CALCULATOR_CROPS = listOf("ধান", "আলু", "টমেটো", "পাট", "ভুট্টা", "সরিষা", "পেঁয়াজ", "অন্যান্য")
private val LAND_UNITS = listOf("শতাংশ", "বিঘা", "একর")

@Composable
fun ProfitCalculatorScreen(
    defaultLandUnitBn: String,
    onSaveCalculation: (
        cropNameBn: String,
        landSize: Double,
        landUnitBn: String,
        seedCost: Double,
        fertilizerCost: Double,
        laborCost: Double,
        otherCost: Double,
        expectedIncome: Double,
        onSaved: () -> Unit
    ) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedCrop by rememberSaveable { mutableStateOf("ধান") }
    var selectedUnit by rememberSaveable(defaultLandUnitBn) { mutableStateOf(defaultLandUnitBn) }
    var landSizeInput by rememberSaveable { mutableStateOf("33") }
    var seedCostInput by rememberSaveable { mutableStateOf("") }
    var fertilizerCostInput by rememberSaveable { mutableStateOf("") }
    var laborCostInput by rememberSaveable { mutableStateOf("") }
    var otherCostInput by rememberSaveable { mutableStateOf("") }
    var expectedIncomeInput by rememberSaveable { mutableStateOf("") }

    val landSize = landSizeInput.toDoubleOrNull() ?: 0.0
    val seedCost = seedCostInput.toDoubleOrNull() ?: 0.0
    val fertilizerCost = fertilizerCostInput.toDoubleOrNull() ?: 0.0
    val laborCost = laborCostInput.toDoubleOrNull() ?: 0.0
    val otherCost = otherCostInput.toDoubleOrNull() ?: 0.0
    val expectedIncome = expectedIncomeInput.toDoubleOrNull() ?: 0.0

    val totalCost = seedCost + fertilizerCost + laborCost + otherCost
    val estimatedProfit = expectedIncome - totalCost
    val isProfit = estimatedProfit >= 0.0

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "ফসলের লাভ-ক্ষতি হিসাব",
                subtitleBn = "খরচ ও প্রত্যাশিত আয়ের সহজ ক্যালকুলেটর",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(
                        onClick = {
                            seedCostInput = ""
                            fertilizerCostInput = ""
                            laborCostInput = ""
                            otherCostInput = ""
                            expectedIncomeInput = ""
                        },
                        modifier = Modifier.testTag("profit_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "সব মুছুন"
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
                    Text(
                        text = "ফসল নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CALCULATOR_CROPS.forEach { crop ->
                            FilterChip(
                                selected = selectedCrop == crop,
                                onClick = { selectedCrop = crop },
                                label = { Text(crop) }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = landSizeInput,
                            onValueChange = { landSizeInput = it },
                            label = { Text("জমির পরিমাণ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profit_land_size_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LAND_UNITS.forEach { unit ->
                                FilterChip(
                                    selected = selectedUnit == unit,
                                    onClick = { selectedUnit = unit },
                                    label = { Text(unit) }
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "চাষাবাদের খরচসমূহ (টাকায়)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            CostNumberField(
                                value = seedCostInput,
                                onValueChange = { seedCostInput = it },
                                labelBn = "বীজ / চারার খরচ (৳)",
                                testTag = "profit_seed_input"
                            )
                            CostNumberField(
                                value = fertilizerCostInput,
                                onValueChange = { fertilizerCostInput = it },
                                labelBn = "সার ও বালাইনাশক খরচ (৳)",
                                testTag = "profit_fertilizer_input"
                            )
                            CostNumberField(
                                value = laborCostInput,
                                onValueChange = { laborCostInput = it },
                                labelBn = "শ্রমিক, চাষ ও সেচ খরচ (৳)",
                                testTag = "profit_labor_input"
                            )
                            CostNumberField(
                                value = otherCostInput,
                                onValueChange = { otherCostInput = it },
                                labelBn = "অন্যান্য / পরিবহন খরচ (৳)",
                                testTag = "profit_other_input"
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            CostNumberField(
                                value = expectedIncomeInput,
                                onValueChange = { expectedIncomeInput = it },
                                labelBn = "প্রত্যাশিত মোট বিক্রয় মূল্য (৳)",
                                testTag = "profit_income_input"
                            )
                        }
                    }
                }

                // Live Summary Result Card
                item {
                    val resultContainer = if (isProfit) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                    val resultOnContainer = if (isProfit) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = resultContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "সম্ভাব্য হিসাব ($selectedCrop • ${landSize.toBanglaDecimal(1)} $selectedUnit)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = resultOnContainer
                            )
                            SummaryRow("মোট উৎপাদন খরচ:", totalCost.formatTakaBn(), resultOnContainer)
                            SummaryRow("প্রত্যাশিত মোট আয়:", expectedIncome.formatTakaBn(), resultOnContainer)
                            HorizontalDivider(color = resultOnContainer.copy(alpha = 0.25f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isProfit) "সম্ভাব্য নিট লাভ:" else "সম্ভাব্য ক্ষতি:",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = resultOnContainer
                                )
                                Text(
                                    text = kotlin.math.abs(estimatedProfit).formatTakaBn(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = resultOnContainer
                                )
                            }

                            if (totalCost > 0) {
                                val marginPct = (estimatedProfit / totalCost) * 100.0
                                Text(
                                    text = "খরচের তুলনায় লাভ/ক্ষতির হার: ${marginPct.toBanglaDecimal(1)}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = resultOnContainer
                                )
                                // Visual Cost vs Income Bar
                                val maxVal = maxOf(totalCost, expectedIncome).coerceAtLeast(1.0)
                                val costFraction = (totalCost / maxVal).toFloat().coerceIn(0.05f, 1f)
                                val incomeFraction = (expectedIncome / maxVal).toFloat().coerceIn(0f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(costFraction)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                    if (incomeFraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(incomeFraction)
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (totalCost <= 0.0 && expectedIncome <= 0.0) {
                                Toast.makeText(
                                    context,
                                    "সংরক্ষণ করতে অনুগ্রহ করে অন্তত খরচ বা প্রত্যাশিত আয় লিখুন।",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }
                            onSaveCalculation(
                                selectedCrop,
                                landSize,
                                selectedUnit,
                                seedCost,
                                fertilizerCost,
                                laborCost,
                                otherCost,
                                expectedIncome
                            ) {
                                Toast.makeText(
                                    context,
                                    "হিসাবটি ইতিহাসে সংরক্ষণ করা হয়েছে!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("profit_save_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("হিসাবটি সংরক্ষণ করুন", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CostNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    labelBn: String,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(input)
            }
        },
        label = { Text(labelBn) },
        placeholder = { Text("০") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun SummaryRow(
    labelBn: String,
    valueBn: String,
    color: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = labelBn, style = MaterialTheme.typography.bodyLarge, color = color)
        Text(
            text = valueBn,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}
