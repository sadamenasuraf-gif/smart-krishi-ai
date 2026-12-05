package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.PlantDoctorAnalysis
import com.example.ui.components.AiDisclaimerBanner
import com.example.ui.components.KrishiErrorCard
import com.example.ui.components.KrishiLoadingCard
import com.example.ui.components.KrishiTopBar
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.viewmodel.PlantDoctorUiState
import com.example.ui.viewmodel.PlantDoctorViewModel
import java.io.File

@Composable
fun PlantDoctorScreen(
    viewModel: PlantDoctorViewModel,
    isOnline: Boolean,
    onAskFollowUpInChat: (String) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val selectedUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var farmerNote by rememberSaveable { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let { viewModel.setImageUri(it) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempImageUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            Toast.makeText(
                context,
                "ছবি তুলতে ক্যামেরার অনুমতি প্রয়োজন। আপনি চাইলে গ্যালারি থেকেও ছবি দিতে পারেন।",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setImageUri(uri)
        }
    }

    fun launchCameraFlow() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createTempImageUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        topBar = {
            KrishiTopBar(
                titleBn = "এআই প্ল্যান্ট ডাক্তার",
                subtitleBn = "ছবি দেখে গাছের রোগ ও সমাধান",
                canNavigateBack = onNavigateBack != null,
                onNavigateBack = { onNavigateBack?.invoke() }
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

                item {
                    AiDisclaimerBanner(textBn = stringResource(id = R.string.plant_doctor_disclaimer))
                }

                // Image Preview / Botanical Illustration Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (selectedUri != null) {
                                AsyncImage(
                                    model = selectedUri,
                                    contentDescription = "নির্বাচিত গাছের ছবি",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.img_plant_doctor_1796380382213),
                                    contentDescription = "গাছের পাতার উদাহরণ",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "আক্রান্ত পাতা, কাণ্ড বা ফলের পরিষ্কার ছবি তুলুন অথবা গ্যালারি থেকে বেছে নিন।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { launchCameraFlow() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("plant_doctor_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ক্যামেরা")
                                }

                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("plant_doctor_gallery_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("গ্যালারি")
                                }
                            }
                        }
                    }
                }

                // Optional farmer note + Analyze CTA
                item {
                    OutlinedTextField(
                        value = farmerNote,
                        onValueChange = { farmerNote = it },
                        label = { Text("বাড়তি তথ্য (ঐচ্ছিক)") },
                        placeholder = { Text("যেমন: ধান গাছ, পাতায় হলুদ দাগ দেখা যাচ্ছে ৩ দিন ধরে") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plant_doctor_note_input"),
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.analyzeSelectedImage(farmerNote) },
                        enabled = selectedUri != null && uiState !is PlantDoctorUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("plant_doctor_analyze_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState is PlantDoctorUiState.Loading) "এআই পরীক্ষা করছে..." else "Gemini এআই দিয়ে পরীক্ষা করুন",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                // Analysis State Output
                item {
                    when (val state = uiState) {
                        is PlantDoctorUiState.Idle -> Unit
                        is PlantDoctorUiState.Loading -> {
                            KrishiLoadingCard(
                                messageBn = "Gemini এআই ছবিটি বিশ্লেষণ করছে, অনুগ্রহ করে একটু অপেক্ষা করুন..."
                            )
                        }
                        is PlantDoctorUiState.Error -> {
                            KrishiErrorCard(
                                messageBn = state.messageBn,
                                onRetry = { viewModel.analyzeSelectedImage(farmerNote) }
                            )
                        }
                        is PlantDoctorUiState.Success -> {
                            PlantDoctorResultSection(
                                analysis = state.analysis,
                                savedToHistory = state.savedToHistory,
                                onAskFollowUp = {
                                    onAskFollowUpInChat(
                                        "আমার ${state.analysis.cropNameBn} গাছে '${state.analysis.diseaseNameBn}' শনাক্ত হয়েছে। এ বিষয়ে বিস্তারিত করণীয় কী?"
                                    )
                                },
                                onReset = {
                                    farmerNote = ""
                                    viewModel.reset()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlantDoctorResultSection(
    analysis: PlantDoctorAnalysis,
    savedToHistory: Boolean,
    onAskFollowUp: () -> Unit,
    onReset: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = analysis.cropNameBn,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "নিশ্চয়তা: ${analysis.confidenceLevelBn}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = analysis.diseaseNameBn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                if (savedToHistory) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "স্থানীয় ইতিহাসে সংরক্ষিত হয়েছে",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        DiagnosisDetailCard(
            titleBn = "পর্যবেক্ষিত লক্ষণ",
            bodyBn = analysis.symptomsBn,
            icon = Icons.Default.Visibility
        )

        DiagnosisDetailCard(
            titleBn = "বিস্তারিত ব্যাখ্যা",
            bodyBn = analysis.explanationBn,
            icon = Icons.Default.AutoAwesome
        )

        DiagnosisDetailCard(
            titleBn = "চিকিৎসা ও করণীয়",
            bodyBn = analysis.treatmentBn,
            icon = Icons.Default.Healing
        )

        DiagnosisDetailCard(
            titleBn = "ভবিষ্যতে প্রতিরোধ",
            bodyBn = analysis.preventionBn,
            icon = Icons.Default.Shield
        )

        if (analysis.expertConsultationNeeded) {
            AiDisclaimerBanner(
                textBn = "এই সমস্যাটি গুরুত্বসহকারে দেখার পরামর্শ দেওয়া হচ্ছে। চূড়ান্ত নিশ্চিতকরণ ও সঠিক মাত্রার বালাইনাশকের জন্য দ্রুত নিকটস্থ উপজেলা কৃষি অফিস বা কৃষি কল সেন্টারে (১৬১২৩) যোগাযোগ করুন।"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onAskFollowUp,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("plant_doctor_followup_chat")
            ) {
                Text("এআই চ্যাটে বিস্তারিত জানুন")
            }
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("plant_doctor_reset_button")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "নতুন ছবি")
            }
        }
    }
}

@Composable
private fun DiagnosisDetailCard(
    titleBn: String,
    bodyBn: String,
    icon: ImageVector
) {
    if (bodyBn.isBlank()) return
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = bodyBn,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun createTempImageUri(context: Context): Uri {
    val file = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
