package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.UserProfile
import com.example.ui.components.ChatOverlay
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay

@Composable
fun VideoLiveRoomContent(
    room: LiveRoom,
    seats: List<GuestSeat>,
    messages: List<LiveMessage>,
    audioCalls: List<LiveAudioCall> = emptyList(),
    liveRooms: List<LiveRoom> = emptyList(),
    currentUser: UserProfile,
    isHost: Boolean,
    isMod: Boolean,
    isMuted: Boolean,
    hasStreamPermissions: Boolean,
    useFrontCamera: Boolean,
    hostMicMuted: Boolean,
    localMicLevel: Float = 0f,
    speakerEnabled: Boolean = true,
    isFollowingHost: Boolean = false,
    pipEnabled: Boolean = true,
    platformSettings: PlatformSettings = PlatformSettings(),
    activeUsers: List<UserProfile> = emptyList(),
    onEnterPip: () -> Unit = {},
    onToggleFollowHost: () -> Unit = {},
    onToggleCameraFlip: () -> Unit,
    onRequestStreamPermissions: () -> Unit,
    onToggleHostMic: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenGifts: () -> Unit,
    onOpenLuckyPlay: () -> Unit = onOpenGifts,
    onGiftUser: (userId: String, displayName: String, avatarUrl: String) -> Unit = { _, _, _ -> },
    onOpenShop: () -> Unit = {},
    onOpenGiftGallery: () -> Unit = {},
    onOpenLuckyTasks: () -> Unit = {},
    onQuickBoostPkSide: (String) -> Unit = {},
    leftPkSenders: List<PkGiftSenderSummary> = emptyList(),
    rightPkSenders: List<PkGiftSenderSummary> = emptyList(),
    onReactPkSide: (side: String, isLike: Boolean) -> Unit = { _, _ -> },
    onInspectPkSide: (side: String) -> Unit = {},
    onOpenControls: () -> Unit,
    onOpenReport: () -> Unit,
    onShareRoom: () -> Unit,
    onJoinSeat: (String) -> Unit,
    onVacateSeat: (String) -> Unit,
    onInviteSeat: (String) -> Unit,
    onToggleSeatLock: (String, Boolean) -> Unit,
    onToggleSeatMic: (String, Boolean) -> Unit,
    onOpenPk: () -> Unit,
    onEndPk: () -> Unit,
    onRequestAudioCall: () -> Unit = {},
    onAttendAudioCall: (LiveAudioCall) -> Unit = {},
    onSetAudioCallOnAir: (String, Boolean) -> Unit = { _, _ -> },
    onToggleAudioCallMic: (String, Boolean) -> Unit = { _, _ -> },
    onCutAudioCall: (String) -> Unit = {},
    onToggleSpeaker: () -> Unit = {},
    onOpenCallManager: () -> Unit = {},
    onOpenLockSettings: () -> Unit = {},
    onOpenHostProfile: () -> Unit = {},
    onEndOrLeaveRoom: () -> Unit
) {
    val hostFrameId = remember(activeUsers, room.hostId, currentUser.userId, currentUser.equippedFrameId) {
        if (room.hostId == currentUser.userId) {
            currentUser.equippedFrameId
        } else {
            activeUsers.firstOrNull { it.userId == room.hostId }?.equippedFrameId ?: ""
        }
    }
    val mySeat = seats.firstOrNull { it.guestId == currentUser.userId && it.seatStatus == "OCCUPIED" }
    val joinableSeat = seats.firstOrNull {
        it.seatStatus == "INVITED" && it.guestId == currentUser.userId
    } ?: seats.firstOrNull { it.seatStatus == "OPEN" }
    val occupiedCount = seats.count { it.seatStatus == "OCCUPIED" }

    val ringingCalls = remember(audioCalls) { audioCalls.filter { it.callStatus == "RINGING" } }
    val onAirCalls = remember(audioCalls) { audioCalls.filter { it.callStatus == "ON_AIR" } }
    val myCall = remember(audioCalls, currentUser.userId) {
        audioCalls.firstOrNull { it.callerId == currentUser.userId }
    }
    val isVideoPk = room.pkActive && room.pkMode != "AUDIO"
    val isAudioPk = room.pkActive && room.pkMode == "AUDIO"

    var chatInput by remember { mutableStateOf("") }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var measuredFps by remember { mutableIntStateOf(0) }
    var frameResolution by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var showGuestStrip by remember { mutableStateOf(occupiedCount > 0) }

    LaunchedEffect(occupiedCount) {
        if (occupiedCount > 0) showGuestStrip = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "video_live_pulse")
    val isInPipMode = LocalIsInPipMode.current
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "video_live_dot_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("host_live_stage")
    ) {
        // 1. FULL-SCREEN REAL-TIME VIDEO LAYER (Video PK renders in minimized center frame below)
        if (isVideoPk && !isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF140C24), ObsidianBg, Color(0xFF1A0F2E))
                        )
                    )
            )
        } else if (!isVideoPk && isHost && hasStreamPermissions) {
            CameraXStreamPreview(
                useFrontCamera = useFrontCamera,
                isStreaming = true,
                torchEnabled = torchEnabled,
                onFlashAvailabilityChanged = { available ->
                    hasFlashUnit = available
                    if (!available) torchEnabled = false
                },
                onFrameMetrics = { fps, resolution ->
                    measuredFps = fps
                    frameResolution = resolution
                },
                onCameraError = { err -> cameraError = err },
                modifier = Modifier.fillMaxSize()
            )
        } else if (!isVideoPk) {
            val coverPhotoUrl = room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }
            if (coverPhotoUrl.isNotBlank()) {
                coil.compose.AsyncImage(
                    model = coverPhotoUrl,
                    contentDescription = room.title,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                RoomCoverImage(
                    coverKey = room.coverKey,
                    contentDescription = room.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x660A0614))
            )
            if (isHost && !hasStreamPermissions) {
                Button(
                    onClick = onRequestStreamPermissions,
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("grant_live_video_permission_button")
                ) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enable Camera & Mic to Stream", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Top & Bottom Scrim Gradients for sharp HUD legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xB8080512),
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xD8080512)
                        )
                    )
                )
        )

        // 2. FOREGROUND LIVE STREAM HUD (Compact in PiP mode; full HUD otherwise)
        if (isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                if (isVideoPk) {
                    VideoPkSplitStage(
                        room = room,
                        isHost = isHost,
                        hasStreamPermissions = hasStreamPermissions,
                        useFrontCamera = useFrontCamera,
                        liveRooms = liveRooms,
                        isFullScreenStage = true,
                        showHeaderOverlay = true,
                        onRequestStreamPermissions = onRequestStreamPermissions,
                        onQuickBoostSide = onQuickBoostPkSide,
                        onEndPk = onEndPk,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (isAudioPk) {
                    AudioPkPartyBanner(
                        room = room,
                        isHost = isHost,
                        onEndPk = onEndPk,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .alpha(liveDotAlpha)
                                .clip(CircleShape)
                                .background(CoralPulse)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${room.hostName} • ${room.totalDiamondsEarned} Coins",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top Overlay: Streamer Profile + Follow Button + Viewer Counter + Close
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_room_top_overlay")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .border(1.dp, CoralPulse.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenHostProfile)
                            .testTag("streamer_profile_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 5.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            UserAvatar(
                                avatarUrl = room.hostAvatarUrl,
                                displayName = room.hostName,
                                size = 34.dp,
                                online = true,
                                frameId = hostFrameId
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 6.dp)
                            ) {
                                Text(
                                    text = room.hostName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = "Coins", tint = StarGold, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("${room.totalDiamondsEarned} Coins", style = MaterialTheme.typography.labelSmall, color = StarGold)
                                }
                            }

                            if (!isHost) {
                                Surface(
                                    color = if (isFollowingHost) Color.White.copy(alpha = 0.16f) else CoralPulse,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onToggleFollowHost)
                                        .testTag("live_room_follow_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFollowingHost) Icons.Filled.Check else Icons.Filled.Add,
                                            contentDescription = if (isFollowingHost) "Following streamer" else "Follow streamer",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (isFollowingHost) "Following" else "Follow",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    color = ElectricViolet.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Host",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanGlow,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Viewer Counter Pill
                        Surface(
                            color = Color.Black.copy(alpha = 0.58f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .testTag("camera_viewer_counter")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = "Viewers", tint = CyanGlow, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${room.viewerCount}", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        IconButton(
                            onClick = onEndOrLeaveRoom,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .testTag("leave_or_end_room_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = if (isHost) "Stop stream" else "Leave",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Second Overlay Row: LIVE Duration Badge + Stream Title / Telemetry + Join Video Call
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = CoralPulse.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("video_live_coin_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .alpha(liveDotAlpha)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.MonetizationOn,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "LIVE • ${room.totalDiamondsEarned} Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.widthIn(max = 220.dp)
                        ) {
                            Text(
                                text = if (isHost && frameResolution.isNotEmpty()) {
                                    "${room.title} • $frameResolution • ${measuredFps.coerceAtLeast(1)} fps"
                                } else {
                                    "${room.title} • ${room.category}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE6E1F7),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        if (room.roomLocked) {
                            Surface(
                                color = Color(0xCC2A143B),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = StarGold, modifier = Modifier.size(11.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (room.privateTwoUserOnly) "2-User" else "Locked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    if (!isHost) {
                        Spacer(modifier = Modifier.width(6.dp))
                        ViewerAudioCallBar(
                            myCall = myCall,
                            onAirCount = onAirCalls.size,
                            speakerEnabled = speakerEnabled,
                            onRequestCall = onRequestAudioCall,
                            onToggleSelfMic = { mute -> onToggleAudioCallMic(currentUser.userId, mute) },
                            onToggleSpeaker = onToggleSpeaker,
                            onHangUp = { onCutAudioCall(currentUser.userId) }
                        )
                    }
                }
            }

            // Top Marquee + Hourly Wage + Gift Gallery + Lucky Gift Tasks strip
            if (!isVideoPk) {
                val latestGiftMsg = remember(messages) { messages.lastOrNull { it.messageType == "GIFT" } }
                Spacer(modifier = Modifier.height(6.dp))
                RoomGiftMarqueeAndTasksStrip(
                    room = room,
                    currentUser = currentUser,
                    latestGift = latestGiftMsg,
                    settings = platformSettings,
                    onOpenGallery = onOpenGiftGallery,
                    onOpenLuckyTasks = onOpenLuckyTasks
                )
            }

            // Incoming Audio Call Banner for Host / Moderators while Live Streaming
            if (isHost || isMod) {
                IncomingCallFloatingBanner(
                    ringingCalls = ringingCalls,
                    onAttendCall = onAttendAudioCall,
                    onCutCall = onCutAudioCall,
                    onOpenCallManager = onOpenCallManager,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (cameraError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = cameraError ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Top PK Clash Bar when Video PK or Audio PK is active (unobstructed above full-screen pictures)
            if (isVideoPk) {
                Spacer(modifier = Modifier.height(4.dp))
                PkHudHeaderBar(
                    room = room,
                    isHost = isHost,
                    onQuickBoostSide = onQuickBoostPkSide,
                    onEndPk = onEndPk
                )
            } else if (isAudioPk) {
                Spacer(modifier = Modifier.height(6.dp))
                AudioPkPartyBanner(
                    room = room,
                    isHost = isHost,
                    onInspectSide = onInspectPkSide,
                    onEndPk = onEndPk
                )
                Spacer(modifier = Modifier.height(6.dp))
                PkSendersAndReactionsBar(
                    room = room,
                    currentUserId = currentUser.userId,
                    leftSenders = leftPkSenders,
                    rightSenders = rightPkSenders,
                    onReactSide = onReactPkSide,
                    onInspectSide = onInspectPkSide
                )
            }

            // Middle Area: Tall PK Frame aligned between top PK bar and bottom senders/chat + Right-Side Tool Rail
            Row(
                verticalAlignment = if (isVideoPk) Alignment.Top else Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = if (isVideoPk) 4.dp else 8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (isVideoPk) Arrangement.Top else Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = 6.dp)
                ) {
                    if (isVideoPk) {
                        VideoPkSplitStage(
                            room = room,
                            isHost = isHost,
                            hasStreamPermissions = hasStreamPermissions,
                            useFrontCamera = useFrontCamera,
                            liveRooms = liveRooms,
                            isFullScreenStage = false,
                            showHeaderOverlay = false,
                            onRequestStreamPermissions = onRequestStreamPermissions,
                            onQuickBoostSide = onQuickBoostPkSide,
                            onInspectSide = onInspectPkSide,
                            onEndPk = onEndPk,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        PkSendersAndReactionsBar(
                            room = room,
                            currentUserId = currentUser.userId,
                            leftSenders = leftPkSenders,
                            rightSenders = rightPkSenders,
                            onReactSide = onReactPkSide,
                            onInspectSide = onInspectPkSide
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(end = 2.dp)
                ) {
                    if (isHost || room.pkActive) {
                        PkBadgeButton(
                            isActive = room.pkActive,
                            testTag = "video_pk_button",
                            onClick = { if (isHost) onOpenPk() else onOpenGifts() }
                        )
                    }
                    if (isHost && hasStreamPermissions) {
                        VideoToolCircle(
                            icon = Icons.Filled.Cameraswitch,
                            contentDescription = "Switch camera",
                            tint = Color.White,
                            testTag = "camera_switch_button",
                            onClick = onToggleCameraFlip
                        )
                        VideoToolCircle(
                            icon = if (hostMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Toggle mic",
                            tint = if (hostMicMuted) CoralPulse else EmeraldLive,
                            testTag = "camera_mic_button",
                            onClick = onToggleHostMic
                        )
                        if (hasFlashUnit && !isVideoPk) {
                            VideoToolCircle(
                                icon = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                contentDescription = "Flash",
                                tint = if (torchEnabled) StarGold else Color.White,
                                testTag = "camera_flash_button",
                                onClick = { torchEnabled = !torchEnabled }
                            )
                        }
                    }

                    // Multi-User Audio Call Manager (Host/Mod) or Toggle Call/Seats (Viewer)
                    val totalCallsBadge = ringingCalls.size + onAirCalls.size
                    BadgedBox(
                        badge = {
                            if (totalCallsBadge > 0) {
                                Badge(containerColor = if (ringingCalls.isNotEmpty()) CoralPulse else EmeraldLive) {
                                    Text("$totalCallsBadge", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    ) {
                        VideoToolCircle(
                            icon = Icons.Filled.Call,
                            contentDescription = if (isHost || isMod) "Manage Live Calls" else "Live Audio Calls",
                            tint = if (totalCallsBadge > 0 || showGuestStrip) EmeraldLive else Color.White,
                            testTag = "toggle_call_seats_button",
                            onClick = {
                                if (isHost || isMod) {
                                    onOpenCallManager()
                                } else {
                                    showGuestStrip = !showGuestStrip
                                }
                            }
                        )
                    }

                    if (pipEnabled) {
                        VideoToolCircle(
                            icon = Icons.Filled.PictureInPictureAlt,
                            contentDescription = "Picture in Picture",
                            tint = CyanGlow,
                            testTag = "video_pip_button",
                            onClick = onEnterPip
                        )
                    }

                    VideoToolCircle(
                        icon = Icons.Filled.Storefront,
                        contentDescription = "VIP Rides & Frames Shop",
                        tint = StarGold,
                        testTag = "video_shop_button",
                        onClick = onOpenShop
                    )

                    VideoToolCircle(
                        icon = Icons.Filled.Share,
                        contentDescription = "Share room",
                        tint = Color.White,
                        testTag = "share_live_button",
                        onClick = onShareRoom
                    )

                    if (isHost) {
                        VideoToolCircle(
                            icon = if (room.roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = "Room Lock & Password",
                            tint = if (room.roomLocked) StarGold else Color.White,
                            testTag = "room_lock_toggle_button",
                            onClick = onOpenLockSettings
                        )
                    }

                    if (isHost || isMod) {
                        VideoToolCircle(
                            icon = Icons.Filled.Shield,
                            contentDescription = "Host controls",
                            tint = StarGold,
                            testTag = "room_mod_controls_button",
                            onClick = onOpenControls
                        )
                    } else {
                        VideoToolCircle(
                            icon = Icons.Filled.Flag,
                            contentDescription = "Report room",
                            tint = Color.White,
                            testTag = "report_live_button",
                            onClick = onOpenReport
                        )
                    }
                }
            }

            // Multi-User Live Audio Conference Strip (1, 2, 3, 4+ users talking with Host & each other)
            LiveAudioConferenceStrip(
                room = room,
                audioCalls = audioCalls,
                currentUser = currentUser,
                isHostOrMod = isHost || isMod,
                hostMicMuted = hostMicMuted,
                localMicLevel = localMicLevel,
                onToggleHostMic = onToggleHostMic,
                onSetCallOnAir = onSetAudioCallOnAir,
                onToggleCallerMic = onToggleAudioCallMic,
                onCutCall = onCutAudioCall,
                onOpenCallManager = onOpenCallManager,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Optional Collapsible Guest Callers Strip
            AnimatedVisibility(visible = showGuestStrip && seats.isNotEmpty()) {
                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                    Text(
                        text = "Joined on Seat ($occupiedCount/${seats.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldLive,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_participants_grid")
                    ) {
                        items(seats, key = { it.id }) { seat ->
                            CompactCallSeatCard(
                                seat = seat,
                                isHostOrMod = isHost || isMod,
                                isCurrentUser = seat.guestId == currentUser.userId,
                                onTap = {
                                    when {
                                        seat.seatStatus == "OPEN" && !isHost && mySeat == null -> onJoinSeat(seat.id)
                                        seat.seatStatus == "INVITED" && seat.guestId == currentUser.userId && mySeat == null -> onJoinSeat(seat.id)
                                        seat.seatStatus == "OCCUPIED" && seat.guestId == currentUser.userId -> onVacateSeat(seat.id)
                                        seat.seatStatus == "OPEN" && (isHost || isMod) -> onInviteSeat(seat.id)
                                        seat.seatStatus == "OCCUPIED" && (isHost || isMod) -> onVacateSeat(seat.id)
                                        seat.seatStatus == "LOCKED" && (isHost || isMod) -> onToggleSeatLock(seat.id, false)
                                    }
                                },
                                onToggleMic = { onToggleSeatMic(seat.id, !seat.micMuted) }
                            )
                        }
                    }
                }
            }

            // Live Chat Overlay
            ChatOverlay(
                messages = messages,
                isMuted = isMuted,
                currentUserId = currentUser.userId,
                onSendMessage = onSendMessage,
                onOpenGifts = onOpenGifts,
                onOpenLuckyPlay = onOpenLuckyPlay,
                onGiftSender = onGiftUser
            )

            if (isHost) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onEndOrLeaveRoom,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92647)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("stop_live_stream_button")
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Stop Live Stream", fontWeight = FontWeight.Bold)
                }
            }
        }
        }
    }
}

@Composable
private fun VideoToolCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.Black.copy(alpha = 0.52f),
        shape = CircleShape,
        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun CompactCallSeatCard(
    seat: GuestSeat,
    isHostOrMod: Boolean,
    isCurrentUser: Boolean,
    onTap: () -> Unit,
    onToggleMic: () -> Unit
) {
    Surface(
        color = Color.Black.copy(alpha = 0.56f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(74.dp)
            .height(74.dp)
            .border(
                1.dp,
                when (seat.seatStatus) {
                    "OCCUPIED" -> EmeraldLive
                    "INVITED" -> StarGold
                    "LOCKED" -> CoralPulse.copy(alpha = 0.6f)
                    else -> Color.White.copy(alpha = 0.2f)
                },
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onTap)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp)
        ) {
            when (seat.seatStatus) {
                "OCCUPIED" -> {
                    Box {
                        UserAvatar(
                            avatarUrl = seat.guestAvatarUrl,
                            displayName = seat.guestName,
                            size = 32.dp,
                            online = true
                        )
                        if (isCurrentUser || isHostOrMod) {
                            Icon(
                                imageVector = if (seat.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = "Mic",
                                tint = if (seat.micMuted) CoralPulse else EmeraldLive,
                                modifier = Modifier
                                    .size(15.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                                    .clickable(onClick = onToggleMic)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = seat.guestName,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                "INVITED" -> {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(20.dp))
                    Text("Invited", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = StarGold)
                }
                "LOCKED" -> {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(18.dp))
                    Text("Locked", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = Color(0xFFB8B0CE))
                }
                else -> {
                    Icon(Icons.Filled.Add, contentDescription = "Join call", tint = CyanGlow, modifier = Modifier.size(20.dp))
                    Text("Seat #${seat.seatIndex + 1}", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun VideoLiveChatRow(msg: LiveMessage) {
    val bgColor = when (msg.messageType) {
        "GIFT" -> Color(0xCC4B2800)
        "SYSTEM" -> Color(0xAA291A4A)
        else -> Color(0x880F0A1B)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            if (msg.messageType == "GIFT") {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = StarGold, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = "${msg.senderName}: ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (msg.messageType == "GIFT") StarGold else CyanGlow
            )
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
        }
    }
}
