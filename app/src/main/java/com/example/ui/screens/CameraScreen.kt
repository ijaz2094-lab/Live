package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.UserProfile
import com.example.ui.components.BindPipLifecycleController
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.components.enterPipMode
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    currentUser: UserProfile = UserProfile(),
    streamTitle: String = "Live Star Stream",
    viewerCount: Long = 0L,
    coinsEarned: Long = 0L,
    isStreaming: Boolean = false,
    isBusy: Boolean = false,
    pipEnabled: Boolean = true,
    autoPipEnabled: Boolean = true,
    onOpenHostVerification: () -> Unit = {},
    onStartStreaming: (title: String) -> Unit = {},
    onStopStreaming: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val eligibility = remember(currentUser) {
        currentUser.evaluateLiveEligibility()
    }
    val canStartBroadcast = eligibility.canGoLiveNow || currentUser.role == "ADMIN" || currentUser.userId.isBlank()

    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val isInPipMode = LocalIsInPipMode.current
    BindPipLifecycleController(
        enabled = pipEnabled,
        autoEnter = autoPipEnabled,
        active = isStreaming,
        aspectWidth = 9,
        aspectHeight = 16
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermissions = result[Manifest.permission.CAMERA] == true &&
            result[Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    var useFrontCamera by remember { mutableStateOf(true) }
    var micMuted by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var editableTitle by remember(streamTitle) { mutableStateOf(streamTitle) }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var measuredFps by remember { mutableIntStateOf(0) }
    var frameResolution by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var endedTitle by remember { mutableStateOf<String?>(null) }
    var endedCoins by remember { mutableLongStateOf(0L) }
    var endedViewers by remember { mutableLongStateOf(0L) }
    var endedDurationSecs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isStreaming) {
        if (isStreaming) {
            elapsedSeconds = 0L
            while (true) {
                delay(1000L)
                elapsedSeconds += 1L
            }
        } else {
            elapsedSeconds = 0L
            measuredFps = 0
        }
    }

    BackHandler {
        if (isStreaming) {
            onStopStreaming()
        }
        onBack()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    val streamButtonColor by animateColorAsState(
        targetValue = if (isStreaming) Color(0xFFD92647) else CoralPulse,
        label = "stream_button_color"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        if (hasPermissions) {
            CameraXStreamPreview(
                useFrontCamera = useFrontCamera,
                isStreaming = isStreaming,
                torchEnabled = torchEnabled,
                onFlashAvailabilityChanged = { available ->
                    hasFlashUnit = available
                    if (!available) torchEnabled = false
                },
                onFrameMetrics = { fps, resolution ->
                    measuredFps = fps
                    frameResolution = resolution
                },
                onCameraError = { msg -> cameraError = msg },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            PermissionPromptOverlay(
                onRequestPermissions = {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            )
        }

        // Top & Bottom Scrim Gradients for legible controls over live video
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xAA080510),
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xCC080510)
                        )
                    )
                )
        )

        // Top HUD: Back, Live Status Badge, Resolution/FPS, Viewer Counter
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = CircleShape
                ) {
                    IconButton(
                        onClick = {
                            if (isStreaming) onStopStreaming()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("camera_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }

                // Live / Standby indicator pill
                Surface(
                    color = if (isStreaming) CoralPulse.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.60f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (isStreaming) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50)
                        )
                        .testTag("camera_stream_status_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(if (isStreaming) liveDotAlpha else 1f)
                                .clip(CircleShape)
                                .background(if (isStreaming) Color.White else EmeraldLive)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isStreaming) "LIVE • $coinsEarned Coins" else "READY",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Viewer Counter Pill
            Surface(
                color = Color.Black.copy(alpha = 0.62f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .testTag("camera_viewer_counter")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = "Viewer count",
                        tint = CyanGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$viewerCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Right-side Camera & Audio Controls
        if (hasPermissions && !isInPipMode) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
            ) {
                if (pipEnabled) {
                    CameraToolButton(
                        icon = Icons.Filled.PictureInPictureAlt,
                        contentDescription = "Picture in Picture",
                        tint = CyanGlow,
                        testTag = "camera_pip_button",
                        onClick = { enterPipMode(context, 9, 16) }
                    )
                }
                CameraToolButton(
                    icon = Icons.Filled.Cameraswitch,
                    contentDescription = "Switch camera",
                    tint = Color.White,
                    testTag = "camera_switch_button",
                    onClick = { useFrontCamera = !useFrontCamera }
                )
                CameraToolButton(
                    icon = if (micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = if (micMuted) "Unmute microphone" else "Mute microphone",
                    tint = if (micMuted) CoralPulse else EmeraldLive,
                    testTag = "camera_mic_button",
                    onClick = { micMuted = !micMuted }
                )
                if (hasFlashUnit) {
                    CameraToolButton(
                        icon = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = if (torchEnabled) "Turn off flash" else "Turn on flash",
                        tint = if (torchEnabled) Color(0xFFFFD54F) else Color.White,
                        testTag = "camera_flash_button",
                        onClick = { torchEnabled = !torchEnabled }
                    )
                }
            }
        }

        // Bottom Controls Dock: Stream Info + Start/Stop Streaming Button
        if (!isInPipMode) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            if (cameraError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Text(
                        text = cameraError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (isStreaming && frameResolution.isNotEmpty()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Text(
                        text = "$frameResolution • ${measuredFps.coerceAtLeast(1)} fps • ${if (micMuted) "Mic Muted" else "Audio On"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD9D3EE),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            if (!isStreaming) {
                OutlinedTextField(
                    value = editableTitle,
                    onValueChange = { editableTitle = it.take(80) },
                    label = { Text("Stream Title", color = Color(0xFFD5CEF0)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CoralPulse,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.45f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("camera_stream_title_input")
                )
            } else {
                Text(
                    text = editableTitle.ifBlank { streamTitle },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (!isStreaming && !canStartBroadcast) {
                Surface(
                    color = Color(0xDD2E1437),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .testTag("camera_lock_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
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
                    }
                }
            }

            Button(
                onClick = {
                    if (isStreaming) {
                        endedTitle = editableTitle.ifBlank { streamTitle }
                        endedCoins = coinsEarned
                        endedViewers = viewerCount
                        endedDurationSecs = elapsedSeconds
                        onStopStreaming()
                    } else if (!canStartBroadcast) {
                        onOpenHostVerification()
                    } else {
                        endedTitle = null
                        val finalTitle = editableTitle.trim().ifBlank { "Live Star Stream" }
                        onStartStreaming(finalTitle)
                    }
                },
                enabled = hasPermissions && !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isStreaming && !canStartBroadcast) Color(0xFF59326B) else streamButtonColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .semantics(mergeDescendants = true) {}
                    .testTag("start_stop_stream_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isStreaming) "Stopping..." else "Starting...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = when {
                            isStreaming -> Icons.Filled.Stop
                            !canStartBroadcast -> Icons.Filled.Lock
                            else -> Icons.Filled.Videocam
                        },
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = when {
                            isStreaming -> "Stop Streaming"
                            !canStartBroadcast -> "Complete Host Verification"
                            else -> "Start Streaming"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        }

        if (!isStreaming && endedTitle != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD8080510))
                    .padding(20.dp)
                    .testTag("camera_ended_coins_summary")
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A122B)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .border(1.5.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Surface(
                            color = StarGold.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Text(
                            text = "Live Stream Ended",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = endedTitle ?: "Live Star Stream",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD6CFF0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = Color(0xFF281A45),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "+$endedCoins",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = StarGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Earned Coins",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD0C9EA)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$endedViewers",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CyanGlow,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Viewers",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD0C9EA)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = formatDuration(endedDurationSecs),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = EmeraldLive,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Duration",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD0C9EA)
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { endedTitle = null },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("camera_summary_stay_button")
                            ) {
                                Text("Go Live Again", color = Color.White)
                            }
                            Button(
                                onClick = {
                                    endedTitle = null
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("camera_summary_done_button")
                            ) {
                                Text("Back to Discover", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Black.copy(alpha = 0.55f),
        shape = CircleShape,
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint
            )
        }
    }
}

@Composable
private fun PermissionPromptOverlay(
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFF1D1630),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .border(1.dp, CoralPulse.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(CoralPulse.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = null,
                        tint = CoralPulse,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Camera & Microphone Access",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Grant camera and microphone permissions to preview and stream live video with CameraX.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD5CEF0),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onRequestPermissions,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("grant_camera_permission_button")
                ) {
                    Text("Enable Camera & Mic", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun CameraXStreamPreview(
    useFrontCamera: Boolean,
    isStreaming: Boolean,
    torchEnabled: Boolean,
    onFlashAvailabilityChanged: (Boolean) -> Unit,
    onFrameMetrics: (fps: Int, resolution: String) -> Unit,
    onCameraError: (String?) -> Unit,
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
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(boundCamera, torchEnabled) {
        val cam = boundCamera ?: return@LaunchedEffect
        if (cam.cameraInfo.hasFlashUnit()) {
            cam.cameraControl.enableTorch(torchEnabled)
        }
    }

    DisposableEffect(lifecycleOwner, useFrontCamera, isStreaming) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var providerRef: ProcessCameraProvider? = null
        val mainExecutor = ContextCompat.getMainExecutor(context)

        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                providerRef = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val preferredSelector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val selector = when {
                    cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    else -> CameraSelector.DEFAULT_FRONT_CAMERA
                }

                cameraProvider.unbindAll()

                val camera = if (isStreaming) {
                    var frames = 0
                    var windowStartMs = System.currentTimeMillis()
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                        try {
                            frames += 1
                            val now = System.currentTimeMillis()
                            val elapsed = now - windowStartMs
                            if (elapsed >= 1000L) {
                                val fps = ((frames * 1000L) / elapsed).toInt()
                                val res = "${imageProxy.width}x${imageProxy.height}"
                                frames = 0
                                windowStartMs = now
                                mainExecutor.execute {
                                    onFrameMetrics(fps, res)
                                }
                            }
                        } finally {
                            imageProxy.close()
                        }
                    }
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageAnalysis)
                } else {
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                }

                boundCamera = camera
                onFlashAvailabilityChanged(camera.cameraInfo.hasFlashUnit())
                onCameraError(null)
            } catch (e: Exception) {
                onCameraError(e.localizedMessage ?: "Unable to start CameraX preview")
            }
        }

        cameraProviderFuture.addListener(listener, mainExecutor)

        onDispose {
            providerRef?.unbindAll()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier.testTag("camerax_preview_view")
    )
}

internal fun formatDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
