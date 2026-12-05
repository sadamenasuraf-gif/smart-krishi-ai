package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.BangladeshDistrict
import com.example.data.model.BangladeshDistricts
import com.example.ui.components.KrishiLogoBadge
import com.example.ui.components.KrishiTopBar

@Composable
fun SettingsAboutScreen(
    preferences: UserPreferences,
    onSelectDistrict: (BangladeshDistrict) -> Unit,
    onSelectLandUnit: (String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSaveFarmerName: (String) -> Unit,
    onClearAllHistory: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var nameInput by remember(preferences.farmerName) { mutableStateOf(preferences.farmerName) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val currentDistrict = remember(preferences.selectedDistrictId) {
        BangladeshDistricts.findById(preferences.selectedDistrictId)
    }

    fun openDialer(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "ফোন ডায়ালার খোলা যায়নি: $phone", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "ব্রাউজার খোলা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(email: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, "Krishi Bondhu AI - যোগাযোগ")
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "ইমেইল অ্যাপ পাওয়া যায়নি: $email", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "সেটিংস, সম্পর্কে ও যোগাযোগ",
                subtitleBn = "ব্যক্তিগত পছন্দ ও কৃষি সহায়তা তথ্য",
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
                // Settings Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "অ্যাপ সেটিংস",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("আপনার নাম") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_name_input")
                                )
                                Button(
                                    onClick = {
                                        onSaveFarmerName(nameInput)
                                        Toast.makeText(context, "নাম সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("settings_name_save")
                                ) {
                                    Text("সেভ")
                                }
                            }

                            Text(
                                text = "ডিফল্ট জেলা (${currentDistrict.nameBn}):",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BangladeshDistricts.all.take(10).forEach { district ->
                                    FilterChip(
                                        selected = district.id == preferences.selectedDistrictId,
                                        onClick = { onSelectDistrict(district) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text(district.nameBn) }
                                    )
                                }
                            }

                            Text(
                                text = "জমির মাপের ডিফল্ট একক:",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("শতাংশ", "বিঘা", "একর").forEach { unit ->
                                    FilterChip(
                                        selected = preferences.defaultLandUnitBn == unit,
                                        onClick = { onSelectLandUnit(unit) },
                                        label = { Text(unit) }
                                    )
                                }
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DarkMode,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "ডার্ক মোড",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "চোখের আরামের জন্য গাঢ় রঙের থিম",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = preferences.isDarkTheme,
                                    onCheckedChange = onToggleDarkTheme,
                                    modifier = Modifier.testTag("settings_dark_theme_switch")
                                )
                            }

                            OutlinedButton(
                                onClick = { showClearConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_clear_history_button")
                            ) {
                                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("সকল সংরক্ষিত ইতিহাস মুছুন")
                            }
                        }
                    }
                }

                // About Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                KrishiLogoBadge(sizeDp = 44)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "কৃষি বন্ধু এআই (Krishi Bondhu AI)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "সংস্করণ ১.০ • বাংলাদেশের স্মার্ট কৃষি সহায়ক",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "বাংলাদেশের প্রান্তিক কৃষকদের জন্য তৈরি একটি স্টুডেন্ট হ্যাকাথন প্রকল্প। সহজ বাংলায় এআই দিয়ে ফসলের রোগ শনাক্তকরণ, লাইভ আবহাওয়া, লাভ-ক্ষতির হিসাব এবং ফসল পরিকল্পনা সবই এক জায়গায়।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "নিরাপত্তা ও গোপনীয়তা: অ্যাপের সকল Gemini AI কল Firebase AI Logic ও App Check-এর মাধ্যমে সুরক্ষিত—কোনো API কী ক্লায়েন্ট কোডে রাখা হয়নি এবং আপনার ব্যক্তিগত কৃষি ইতিহাস আপনার ফোনেই সংরক্ষিত থাকে।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Contact & Helpline Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "জরুরি কৃষি হেল্পলাইন ও যোগাযোগ",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "ফসলের গুরুতর রোগ বা জরুরি পরামর্শের জন্য সরকারি কৃষি হেল্পলাইনে কল করুন অথবা আমাদের প্রজেক্ট টিমের সাথে যোগাযোগ করুন:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Button(
                                onClick = { openDialer("16123") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("contact_krishi_call_center")
                            ) {
                                Icon(imageVector = Icons.Default.Call, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("কৃষি কল সেন্টারে কল করুন (১৬১২৩)")
                            }

                            OutlinedButton(
                                onClick = { openDialer("3331") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("contact_helpline_3331")
                            ) {
                                Icon(imageVector = Icons.Default.Call, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("জাতীয় কৃষি তথ্য হেল্পলাইন (৩৩৩১)")
                            }

                            OutlinedButton(
                                onClick = { openUrl("https://ais.gov.bd") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("contact_ais_website")
                            ) {
                                Icon(imageVector = Icons.Default.Language, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("কৃষি তথ্য সার্ভিস ওয়েবসাইট (ais.gov.bd)")
                            }

                            OutlinedButton(
                                onClick = { sendEmail("krishibondhu.ai.bd@gmail.com") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("contact_team_email")
                            ) {
                                Icon(imageVector = Icons.Default.Email, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("টিমের সাথে ইমেইল করুন (krishibondhu.ai.bd@gmail.com)")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("সব ইতিহাস মুছে ফেলবেন?") },
            text = { Text("রোগ নির্ণয়, লাভ-ক্ষতির হিসাব, ফসল পরিকল্পনা এবং চ্যাট ইতিহাস স্থায়ীভাবে মুছে যাবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllHistory()
                        showClearConfirm = false
                        Toast.makeText(context, "সকল ইতিহাস মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}
