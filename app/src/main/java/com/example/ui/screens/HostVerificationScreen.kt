package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.model.UserPrivateInfo
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import java.io.File

private fun persistPickedPhotoToAppStorage(context: Context, uri: Uri, filename: String): String {
    return try {
        val dir = File(context.filesDir, "verifications").apply { mkdirs() }
        val outFile = File(dir, filename)
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(outFile).toString()
    } catch (_: Exception) {
        uri.toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HostVerificationScreen(
    currentUser: UserProfile,
    privateInfo: UserPrivateInfo?,
    onSubmitVerification: (
        gender: String,
        username: String,
        displayName: String,
        cityCountry: String,
        bio: String,
        originalLivePhotoUrl: String,
        faceSelfieUri: String,
        verifiedPhoneNumber: String,
        onComplete: (canGoLiveNow: Boolean) -> Unit
    ) -> Unit,
    onGoLiveNow: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var selectedGender by remember(currentUser.gender) {
        mutableStateOf(
            when (currentUser.gender.uppercase()) {
                "FEMALE" -> "FEMALE"
                "MALE" -> "MALE"
                else -> "FEMALE"
            }
        )
    }
    var usernameInput by remember(currentUser.username) { mutableStateOf(currentUser.username) }
    var displayNameInput by remember(currentUser.displayName) { mutableStateOf(currentUser.displayName) }
    var cityCountryInput by remember(currentUser.hostCityCountry) { mutableStateOf(currentUser.hostCityCountry) }
    var bioInput by remember(currentUser.bio) { mutableStateOf(currentUser.bio) }
    var originalPhotoUri by remember(currentUser.originalLivePhotoUrl) { mutableStateOf(currentUser.originalLivePhotoUrl) }
    var faceSelfieUri by remember(privateInfo?.faceVerificationUri, currentUser.faceVerified) {
        mutableStateOf(
            privateInfo?.faceVerificationUri?.ifBlank {
                if (currentUser.faceVerified) "verified_on_file" else ""
            } ?: if (currentUser.faceVerified) "verified_on_file" else ""
        )
    }

    var phoneInput by remember(privateInfo?.verifiedPhoneNumber) {
        mutableStateOf(privateInfo?.verifiedPhoneNumber.orEmpty())
    }

    var showFaceCamera by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) showFaceCamera = true
    }

    val originalPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            originalPhotoUri = persistPickedPhotoToAppStorage(
                context = context,
                uri = uri,
                filename = "live_cover_${currentUser.userId}.jpg"
            )
        }
    }

    BackHandler { onBack() }

    val effectiveLevel = currentUser.effectiveLevel()
    val isFemale = selectedGender == "FEMALE"
    val isLevelUnlocked = isFemale || effectiveLevel >= 5L
    val isFaceDone = faceSelfieUri.isNotBlank()
    val isOriginalPhotoDone = originalPhotoUri.isNotBlank()
    val isDetailsDone = usernameInput.trim().length >= 3 && displayNameInput.trim().length >= 2

    val allVerifiedInputsReady = isDetailsDone && isOriginalPhotoDone && isFaceDone
    val alreadyEligibleToGoLive = currentUser.evaluateLiveEligibility().canGoLiveNow

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("host_verify_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Host & Face Verification", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                // Access Rule & Level Lock Status Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        if (isFemale) {
                                            listOf(Color(0xFF3E1138), Color(0xFF1F1642))
                                        } else if (isLevelUnlocked) {
                                            listOf(Color(0xFF0A332C), Color(0xFF162044))
                                        } else {
                                            listOf(Color(0xFF3A1E0B), Color(0xFF23133D))
                                        }
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isLevelUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = if (isLevelUnlocked) EmeraldLive else StarGold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isFemale) {
                                                "Women: Instant Live Access"
                                            } else if (isLevelUnlocked) {
                                                "Men: Level $effectiveLevel Unlocked!"
                                            } else {
                                                "Men: Locked Until Level 5"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Surface(
                                        color = if (isLevelUnlocked) EmeraldLive.copy(alpha = 0.25f) else CoralPulse.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "Lv. $effectiveLevel" + if (isFemale) " • Open" else " / 5",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isLevelUnlocked) EmeraldLive else StarGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = if (isFemale) {
                                        "Women can join and start Live Streaming immediately after completing Face Verification, Original Live Photo & Profile details."
                                    } else if (isLevelUnlocked) {
                                        "You have reached Level $effectiveLevel! Complete Face Verification & Original Live Photo to go LIVE."
                                    } else {
                                        "Live streaming for Men is locked until Level 5. You can complete Face Verification & Original Live Photo right now — send or receive gifts to reach Level 5 and unlock LIVE!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE4DFF5)
                                )

                                if (!isFemale) {
                                    val progress = (effectiveLevel.toFloat() / 5f).coerceIn(0.15f, 1f)
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = if (isLevelUnlocked) EmeraldLive else StarGold,
                                        trackColor = Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }

                                // 3-Step Verification Checklist Pills
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    StepStatusBadge("Details", isDetailsDone, Modifier.weight(1f))
                                    StepStatusBadge("Live Photo", isOriginalPhotoDone, Modifier.weight(1f))
                                    StepStatusBadge("Face", isFaceDone, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Step 1: Gender + Username + Profile Details
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = CyanGlow)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("1. Gender & Creator Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                GenderChoiceCard(
                                    label = "Woman (Female)",
                                    subtitle = "Join & Live Instantly",
                                    selected = selectedGender == "FEMALE",
                                    icon = Icons.Filled.Female,
                                    accent = CoralPulse,
                                    testTag = "gender_female_card",
                                    onClick = { selectedGender = "FEMALE" },
                                    modifier = Modifier.weight(1f)
                                )
                                GenderChoiceCard(
                                    label = "Man (Male)",
                                    subtitle = "Unlocks at Level 5",
                                    selected = selectedGender == "MALE",
                                    icon = Icons.Filled.Male,
                                    accent = CyanGlow,
                                    testTag = "gender_male_card",
                                    onClick = { selectedGender = "MALE" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = usernameInput,
                                onValueChange = { raw ->
                                    usernameInput = raw.lowercase()
                                        .filter { it.isLetterOrDigit() || it == '_' || it == '.' }
                                        .take(30)
                                },
                                label = { Text("Username (e.g. ayesha_star)") },
                                prefix = { Text("@") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("host_verify_username_input")
                            )

                            OutlinedTextField(
                                value = displayNameInput,
                                onValueChange = { displayNameInput = it.take(60) },
                                label = { Text("Full / Stage Name") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("host_verify_name_input")
                            )

                            OutlinedTextField(
                                value = cityCountryInput,
                                onValueChange = { cityCountryInput = it.take(80) },
                                label = { Text("City & Country (e.g. Lahore, Pakistan)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("host_verify_city_input")
                            )

                            OutlinedTextField(
                                value = bioInput,
                                onValueChange = { bioInput = it.take(250) },
                                label = { Text("About / Talent Details (Singing, Chatting, etc.)") },
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("host_verify_bio_input")
                            )
                        }
                    }
                }

                // Step 2: Original / Clear Photo for Live Streaming ("Original Live Photo")
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = StarGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("2. Original Live Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                if (isOriginalPhotoDone) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Photo added", tint = EmeraldLive)
                                }
                            }
                            Text(
                                text = "Upload a clear, original photo of yourself. This photo is shown on your Live stream card.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (originalPhotoUri.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.5.dp, EmeraldLive.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                                ) {
                                    AsyncImage(
                                        model = originalPhotoUri,
                                        contentDescription = "Original Live Cover Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "Original Live Photo Ready",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldLive,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    originalPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pick_original_live_photo_button")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = StarGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (originalPhotoUri.isBlank()) "Choose Original Live Photo" else "Change Original Live Photo")
                            }
                        }
                    }
                }

                // Step 3: Optional Contact Phone Number (No OTP verification required)
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = CyanGlow)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("3. Contact Phone (Optional)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Add an optional mobile number for profile contact. No phone OTP is required.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it.take(24) },
                                label = { Text("Mobile Number (Optional)") },
                                placeholder = { Text("03XXXXXXXXX") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("host_verify_phone_input")
                            )
                        }
                    }
                }

                // Step 4: Live Camera Face Verification
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Face, contentDescription = null, tint = CoralPulse)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("4. Live Face Verification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                if (isFaceDone) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Face verified", tint = EmeraldLive)
                                }
                            }
                            Text(
                                text = "Capture a live selfie inside the face frame using your front camera to verify your identity.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (showFaceCamera && hasCameraPermission) {
                                FaceVerificationCameraBox(
                                    userId = currentUser.userId,
                                    onCaptured = { capturedUri ->
                                        faceSelfieUri = capturedUri
                                        if (originalPhotoUri.isBlank()) {
                                            originalPhotoUri = capturedUri
                                        }
                                        showFaceCamera = false
                                        cameraError = null
                                    },
                                    onError = { err -> cameraError = err },
                                    onCancel = { showFaceCamera = false }
                                )
                            } else {
                                if (faceSelfieUri.isNotBlank() && faceSelfieUri != "verified_on_file") {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        AsyncImage(
                                            model = faceSelfieUri,
                                            contentDescription = "Captured Face Selfie",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, EmeraldLive, CircleShape)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Face Selfie Captured", fontWeight = FontWeight.Bold, color = EmeraldLive)
                                            Text(
                                                text = "Live face check complete. You can retake anytime.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else if (faceSelfieUri == "verified_on_file") {
                                    Surface(
                                        color = EmeraldLive.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldLive)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Face Verification Completed", color = EmeraldLive, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                cameraError?.let { err ->
                                    Text(err, style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                                }

                                Button(
                                    onClick = {
                                        if (hasCameraPermission) {
                                            showFaceCamera = true
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFaceDone) ElectricViolet else CoralPulse
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("start_face_verification_button")
                                ) {
                                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isFaceDone) "Retake Face Selfie" else "Start Live Face Check")
                                }
                            }
                        }
                    }
                }

                // Final Submit & Go Live Action
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onSubmitVerification(
                                    selectedGender,
                                    usernameInput,
                                    displayNameInput,
                                    cityCountryInput,
                                    bioInput,
                                    originalPhotoUri,
                                    faceSelfieUri,
                                    phoneInput.trim()
                                ) { unlockedNow ->
                                    if (unlockedNow) {
                                        onGoLiveNow()
                                    }
                                }
                            },
                            enabled = allVerifiedInputsReady,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("submit_host_verification_button")
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    !allVerifiedInputsReady -> "Complete Verification Steps Above"
                                    isFemale -> "Verify & Unlock Instant Live"
                                    isLevelUnlocked -> "Verify & Go Live (Lv. $effectiveLevel)"
                                    else -> "Save Verification (Unlock Live at Lv. 5)"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (alreadyEligibleToGoLive) {
                            OutlinedButton(
                                onClick = onGoLiveNow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("verified_go_live_now_button")
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, tint = CoralPulse)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Live Studio Now", fontWeight = FontWeight.Bold, color = CoralPulse)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepStatusBadge(label: String, done: Boolean, modifier: Modifier = Modifier) {
    Surface(
        color = if (done) EmeraldLive.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.10f),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (done) EmeraldLive else Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (done) EmeraldLive else Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GenderChoiceCard(
    label: String,
    subtitle: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FaceVerificationCameraBox(
    userId: String,
    onCaptured: (String) -> Unit,
    onError: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        var providerRef: ProcessCameraProvider? = null
        future.addListener({
            try {
                val provider = future.get()
                providerRef = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                val selector = when {
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> CameraSelector.DEFAULT_BACK_CAMERA
                }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                imageCapture = capture
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Front camera unavailable for Face Verification")
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            providerRef?.unbindAll()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
            // Face framing oval guide
            Canvas(modifier = Modifier.fillMaxSize()) {
                val ovalW = size.width * 0.54f
                val ovalH = size.height * 0.72f
                val left = (size.width - ovalW) / 2f
                val top = (size.height - ovalH) / 2f
                drawRoundRect(
                    color = CyanGlow,
                    topLeft = Offset(left, top),
                    size = Size(ovalW, ovalH),
                    cornerRadius = CornerRadius(ovalW / 2f, ovalW / 2f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Text(
                    text = "Center your face inside the frame",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onCancel,
                enabled = !isCapturing,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val capture = imageCapture
                    if (capture == null) {
                        onError("Camera is still initializing. Please try again.")
                        return@Button
                    }
                    isCapturing = true
                    val dir = File(context.filesDir, "verifications").apply { mkdirs() }
                    val file = File(dir, "face_${userId}_${System.currentTimeMillis()}.jpg")
                    val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                    capture.takePicture(
                        outputOptions,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                isCapturing = false
                                onCaptured(Uri.fromFile(file).toString())
                            }

                            override fun onError(exception: ImageCaptureException) {
                                isCapturing = false
                                onError(exception.localizedMessage ?: "Failed to capture face photo")
                            }
                        }
                    )
                },
                enabled = !isCapturing,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                modifier = Modifier
                    .weight(1f)
                    .testTag("capture_face_selfie_button")
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isCapturing) "Capturing..." else "Capture Face")
            }
        }
    }
}
