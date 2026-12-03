package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.model.AUDIO_ROOM_PRESETS
import com.example.data.model.AudioRoomPreset
import com.example.data.model.UserProfile
import com.example.data.model.defaultCrownSeatsForTotal
import com.example.ui.components.RoomCoverImage
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LivePartySetupScreen(
    currentUser: UserProfile,
    initialMode: String = "PARTY",
    onOpenHostVerification: () -> Unit = {},
    onLaunchRoom: (
        title: String,
        category: String,
        coverKey: String,
        maxSeats: Int,
        roomType: String,
        crownSeats: Int,
        roomLocked: Boolean,
        roomPassword: String,
        privateTwoUserOnly: Boolean
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val eligibility = remember(currentUser) {
        currentUser.evaluateLiveEligibility()
    }
    val canStartBroadcast = eligibility.canGoLiveNow || currentUser.role == "ADMIN"

    var selectedMode by remember { mutableStateOf(if (initialMode == "LIVE") "LIVE" else "PARTY") }
    var partyMediaType by remember { mutableStateOf("VOICE") } // "VIDEO" or "VOICE"
    var selectedPartySeats by remember { mutableIntStateOf(8) }
    var selectedCrownSeats by remember { mutableIntStateOf(4) }
    var selectedLiveSeats by remember { mutableIntStateOf(4) }
    var roomTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Chatting") }
    var coverKey by remember { mutableStateOf("party") }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var locationTagEnabled by remember { mutableStateOf(true) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var roomLocked by remember { mutableStateOf(false) }
    var roomPassword by remember { mutableStateOf("") }
    var privateTwoUserOnly by remember { mutableStateOf(true) }
    var showLockDialog by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedCoverUri = uri
        }
    }

    val needsCameraPreview = selectedMode == "LIVE" || (selectedMode == "PARTY" && partyMediaType == "VIDEO")
    LaunchedEffect(needsCameraPreview) {
        if (needsCameraPreview && !hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val categories = listOf("Chatting", "Singing", "Dancing", "Make Friends", "Music", "Gaming")
    val rateTargets = listOf("3,000 Coins", "5,000 Coins", "9,000 Coins", "12,000 Coins")

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07091A))
    ) {
        // Background: CameraX in Video/Live mode, Cosmic Nebula in Voice Party mode
        if (needsCameraPreview && hasCameraPermission) {
            SetupCameraPreview(
                useFrontCamera = useFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x99080A1D),
                                Color(0x33080A1D),
                                Color(0xCC070818)
                            )
                        )
                    )
            )
        } else {
            CosmicStageBackdrop(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            // Top Bar: Close (X) on left, Camera/Location icons on right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("setup_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (needsCameraPreview) {
                        if (!hasCameraPermission) {
                            OutlinedButton(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Enable Camera", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            IconButton(
                                onClick = { useFrontCamera = !useFrontCamera },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Cameraswitch, contentDescription = "Flip camera", tint = Color.White)
                            }
                        }
                    }

                    IconButton(
                        onClick = { locationTagEnabled = !locationTagEnabled },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Toggle location visibility",
                            tint = if (locationTagEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Surface(
                        color = if (roomLocked) CoralPulse.copy(alpha = 0.85f) else Color(0x881F2344),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(
                                1.dp,
                                if (roomLocked) StarGold else Color.White.copy(alpha = 0.25f),
                                RoundedCornerShape(50)
                            )
                            .clickable { showLockDialog = true }
                            .testTag("setup_room_lock_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = if (roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = "Room Lock & Password",
                                tint = if (roomLocked) StarGold else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (roomLocked) {
                                    if (privateTwoUserOnly) "2-User Lock" else "Locked"
                                } else {
                                    "Lock"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Room Setup Card (Cover, Title, Category Chips, Income Goal Bar)
            Surface(
                color = Color(0xCC1E203C),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Cover Thumbnail with "Change Cover" overlay
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                .clickable {
                                    coverPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("change_cover_button")
                        ) {
                            if (pickedCoverUri != null) {
                                AsyncImage(
                                    model = pickedCoverUri,
                                    contentDescription = "Room cover",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                RoomCoverImage(
                                    coverKey = coverKey,
                                    contentDescription = "Room cover",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color(0xB3000000))
                                    .padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Change Cover",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (roomTitle.isEmpty()) {
                                        Text(
                                            text = "Please enter the content",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White.copy(alpha = 0.65f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = roomTitle,
                                        onValueChange = { roomTitle = it.take(80) },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        cursorBrush = SolidColor(CoralPulse),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("setup_room_title_input")
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit title",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categories) { category ->
                                    val isSelected = selectedCategory == category
                                    Surface(
                                        color = if (isSelected) Color(0xFF5D5DF8) else Color.Transparent,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .border(
                                                1.dp,
                                                if (isSelected) Color(0xFF8C8CFF) else Color.White.copy(alpha = 0.35f),
                                                RoundedCornerShape(50)
                                            )
                                            .clickable { selectedCategory = category }
                                    ) {
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.10f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    // Income & Level Goal Strip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(StarGold, CoralPulse))
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "1,000 Coins",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${currentUser.diamonds} coins earned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFC8C2E6)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(rateTargets) { rate ->
                                    Surface(
                                        color = Color(0xFF2D3158),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.TrendingUp,
                                                contentDescription = null,
                                                tint = StarGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = rate,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Income Ranking Highlight Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF7B2CBF),
                                    Color(0xFF9D4EDD),
                                    Color(0xFF5A189A)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text(
                            text = "Income Ranking",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "TOP LIVE STAR CREATORS • BONUS REWARDS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Studio Controls
            if (selectedMode == "PARTY") {
                // Video / Voice Toggle Pill
                Surface(
                    color = Color(0xAA171A36),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf("Video" to "VIDEO", "Voice" to "VOICE").forEach { (label, value) ->
                            val selected = partyMediaType == value
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) Color(0xFF5D5DF8) else Color.Transparent)
                                    .clickable { partyMediaType = value }
                                    .padding(horizontal = 24.dp, vertical = 8.dp)
                                    .testTag(if (value == "VIDEO") "party_video_toggle" else "party_voice_toggle")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else Color(0xFFB3B7D6),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Audio / Party Seat + Crown Layout Picker (4, 6, 8, 10, 15, 20, 30, 50, 100)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("party_seat_preset_row")
                ) {
                    items(AUDIO_ROOM_PRESETS, key = { it.seats }) { preset ->
                        val isSelected = selectedPartySeats == preset.seats
                        SeatLayoutOption(
                            preset = preset,
                            selected = isSelected,
                            onClick = {
                                selectedPartySeats = preset.seats
                                selectedCrownSeats = preset.crownSeats
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val guestBelow = (selectedPartySeats - selectedCrownSeats).coerceAtLeast(0)
                Text(
                    text = if (guestBelow > 0) {
                        "Host + $selectedCrownSeats Crown Seats + $guestBelow Guest Seats ($selectedPartySeats Total)"
                    } else {
                        "Host + $selectedCrownSeats Crown Seats ($selectedPartySeats Seat VIP Audio Room)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = StarGold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                // Live Mode Quick Options
                Surface(
                    color = Color(0xAA171A36),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(4.dp)
                    ) {
                        listOf(2 to "Solo + 2", 4 to "4 Callers", 6 to "6 Callers").forEach { (count, label) ->
                            val selected = selectedLiveSeats == count
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) CoralPulse else Color.Transparent)
                                    .clickable { selectedLiveSeats = count }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Real-time CameraX Video Live Stream • Flip, Flash, Viewers & Chat",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanGlow,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!canStartBroadcast) {
                Surface(
                    color = Color(0xDD2E1437),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable { onOpenHostVerification() }
                        .testTag("setup_lock_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = StarGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = eligibility.blockReason(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Verify",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Primary Action Row: "Start Video Live" / "Hold A Party" + "..." Menu Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Button(
                    onClick = {
                        if (!canStartBroadcast) {
                            onOpenHostVerification()
                            return@Button
                        }
                        val finalTitle = roomTitle.trim().ifBlank {
                            if (selectedMode == "PARTY") {
                                "$selectedCategory $selectedPartySeats-Seat Audio Room"
                            } else {
                                "$selectedCategory Live Stream"
                            }
                        }
                        val roomType = when {
                            selectedMode == "LIVE" -> "LIVE"
                            partyMediaType == "VIDEO" -> "PARTY_VIDEO"
                            else -> "PARTY_VOICE"
                        }
                        val seats = if (selectedMode == "PARTY") selectedPartySeats else selectedLiveSeats
                        val crowns = if (selectedMode == "PARTY") selectedCrownSeats else defaultCrownSeatsForTotal(selectedLiveSeats)
                        if (roomLocked && roomPassword.trim().isEmpty()) {
                            showLockDialog = true
                            return@Button
                        }
                        onLaunchRoom(
                            finalTitle,
                            selectedCategory,
                            coverKey,
                            seats,
                            roomType,
                            crowns,
                            roomLocked,
                            roomPassword.trim(),
                            privateTwoUserOnly
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            !canStartBroadcast -> Color(0xFF59326B)
                            selectedMode == "PARTY" -> Color(0xFF5D5DF8)
                            else -> CoralPulse
                        },
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("launch_live_or_party_button")
                ) {
                    if (!canStartBroadcast) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else if (selectedMode == "LIVE") {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = when {
                            !canStartBroadcast && eligibility.isFullyVerified && !eligibility.isLevelUnlocked ->
                                "Locked Until Lv. 5 (${eligibility.effectiveLevel}/5)"
                            !canStartBroadcast -> "Complete Host Verification"
                            selectedMode == "PARTY" -> "Hold Party ($selectedPartySeats • $selectedCrownSeats Crown)"
                            else -> "Start Video Live"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = Color(0xAA23274A),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(54.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .clickable { showMoreSheet = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.MoreHoriz,
                            contentDescription = "Room options",
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Mode Switcher: Live | Party
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ModeTabItem(
                    label = "Live",
                    selected = selectedMode == "LIVE",
                    testTag = "mode_tab_live",
                    onClick = { selectedMode = "LIVE" }
                )
                Spacer(modifier = Modifier.width(36.dp))
                ModeTabItem(
                    label = "Party",
                    selected = selectedMode == "PARTY",
                    testTag = "mode_tab_party",
                    onClick = { selectedMode = "PARTY" }
                )
            }
        }
    }

    if (showMoreSheet) {
        ModalBottomSheet(onDismissRequest = { showMoreSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text("Room Stage Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("party" to "Club Lounge", "music" to "Studio", "stage" to "Concert").forEach { (key, label) ->
                        val active = coverKey == key
                        Button(
                            onClick = {
                                coverKey = key
                                showMoreSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) ElectricViolet else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showLockDialog) {
        var draftLocked by remember(showLockDialog) { mutableStateOf(roomLocked || true) }
        var draftPassword by remember(showLockDialog) { mutableStateOf(roomPassword) }
        var draftTwoUser by remember(showLockDialog) { mutableStateOf(privateTwoUserOnly) }
        var passwordError by remember(showLockDialog) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showLockDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = StarGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Room Privacy & Password", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lock Room with Password", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Applies to both Live & Audio Rooms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = draftLocked,
                            onCheckedChange = { draftLocked = it },
                            modifier = Modifier.testTag("setup_lock_enable_switch")
                        )
                    }

                    if (draftLocked) {
                        OutlinedTextField(
                            value = draftPassword,
                            onValueChange = {
                                draftPassword = it.take(32)
                                passwordError = null
                            },
                            label = { Text("Room Password") },
                            placeholder = { Text("e.g. 1234 or secret") },
                            isError = passwordError != null,
                            supportingText = passwordError?.let { msg -> { Text(msg) } },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setup_room_password_input")
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("2-User Private Mode (Host + 1)", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Only Host and 1 password user can enter; others blocked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draftTwoUser,
                                onCheckedChange = { draftTwoUser = it },
                                modifier = Modifier.testTag("setup_two_user_switch")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftLocked && draftPassword.trim().isEmpty()) {
                            passwordError = "Enter a room password"
                            return@Button
                        }
                        roomLocked = draftLocked
                        roomPassword = if (draftLocked) draftPassword.trim() else ""
                        privateTwoUserOnly = draftLocked && draftTwoUser
                        showLockDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.testTag("setup_save_lock_button")
                ) {
                    Text(if (draftLocked) "Save Lock" else "Keep Open", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLockDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SeatLayoutOption(
    preset: AudioRoomPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cellColor = if (selected) Color.White else Color.White.copy(alpha = 0.35f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0x555D5DF8) else Color(0x33141833))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) StarGold else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("seat_preset_${preset.seats}")
    ) {
        Canvas(modifier = Modifier.size(46.dp)) {
            val cols = preset.gridCols.coerceAtMost(5)
            val rows = preset.gridRows.coerceAtMost(4)
            val gap = (3.dp).toPx()
            val cellW = (size.width - gap * (cols - 1)) / cols
            val cellH = (size.height - gap * (rows - 1)) / rows
            val corner = (2.dp.toPx()).coerceAtMost(cellW * 0.25f)
            var drawn = 0
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val left = c * (cellW + gap)
                    val top = r * (cellH + gap)
                    val isCrownCell = drawn < preset.crownSeats
                    drawRoundRect(
                        color = if (isCrownCell) StarGold else cellColor,
                        topLeft = Offset(left, top),
                        size = Size(cellW, cellH),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                    drawn++
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = preset.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else Color(0xFFA9AED0),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Text(
            text = preset.crownLabel,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = StarGold,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ModeTabItem(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (selected) Color.White else Color(0xFF9EA4C8),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}

@Composable
private fun CosmicStageBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF0A0F2C),
                    Color(0xFF131A44),
                    Color(0xFF07091A)
                )
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x553B4CCA),
                    Color(0x221E235C),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.78f, size.height * 0.56f),
                radius = size.width * 0.55f
            ),
            center = Offset(size.width * 0.78f, size.height * 0.56f),
            radius = size.width * 0.55f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x337B2CBF),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.35f),
                radius = size.width * 0.45f
            ),
            center = Offset(size.width * 0.15f, size.height * 0.35f),
            radius = size.width * 0.45f
        )
    }
}

@Composable
private fun SetupCameraPreview(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, useFrontCamera) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var providerRef: ProcessCameraProvider? = null
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                providerRef = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val preferred = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val selector = when {
                    cameraProvider.hasCamera(preferred) -> preferred
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    else -> CameraSelector.DEFAULT_FRONT_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            } catch (_: Exception) {
                // Gracefully degrade to dark backdrop if camera is unavailable
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            providerRef?.unbindAll()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
