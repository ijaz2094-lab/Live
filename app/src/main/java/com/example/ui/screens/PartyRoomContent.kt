package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.UserProfile
import com.example.data.model.resolvedCrownSeats
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

private enum class PartyChatFilter(val label: String) {
    ALL("All"),
    ROOM("Room"),
    CHAT("Chat")
}

@Composable
fun PartyRoomContent(
    room: LiveRoom,
    seats: List<GuestSeat>,
    messages: List<LiveMessage>,
    audioCalls: List<LiveAudioCall> = emptyList(),
    liveRooms: List<LiveRoom> = emptyList(),
    currentUser: UserProfile,
    isHost: Boolean,
    isMod: Boolean,
    isMuted: Boolean,
    isVoiceParty: Boolean,
    hasStreamPermissions: Boolean,
    useFrontCamera: Boolean,
    hostMicMuted: Boolean,
    localMicLevel: Float = 0f,
    isFollowingHost: Boolean = false,
    pipEnabled: Boolean = true,
    platformSettings: PlatformSettings = PlatformSettings(),
    activeUsers: List<UserProfile> = emptyList(),
    activeGiftBurst: LiveMessage?,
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
    onOpenCallManager: () -> Unit = {},
    onOpenLockSettings: () -> Unit = {},
    onOpenHostProfile: () -> Unit = {},
    onEndOrLeaveRoom: () -> Unit,
    cameraPreviewContent: @Composable (Modifier) -> Unit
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
    val myCall = remember(audioCalls, currentUser.userId) {
        audioCalls.firstOrNull { it.callerId == currentUser.userId }
    }

    var chatTab by remember { mutableStateOf(PartyChatFilter.ALL) }
    var showChatComposer by remember { mutableStateOf(false) }
    var showEmojiStrip by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }
    var cheeredHost by remember { mutableStateOf(false) }

    val crownCount = room.resolvedCrownSeats()
    val crownSeats = remember(seats, crownCount) { seats.take(crownCount) }
    val lowerSeats = remember(seats, crownCount) { if (seats.size > crownCount) seats.drop(crownCount) else emptyList() }
    val lowerSeatRows = remember(lowerSeats) { lowerSeats.chunked(5) }

    val filteredMessages = remember(messages, chatTab) {
        when (chatTab) {
            PartyChatFilter.ALL -> messages
            PartyChatFilter.ROOM -> messages.filter { it.messageType == "SYSTEM" || it.messageType == "GIFT" }
            PartyChatFilter.CHAT -> messages.filter { it.messageType == "CHAT" }
        }
    }

    val latestGift = activeGiftBurst ?: messages.lastOrNull { it.messageType == "GIFT" }
    val hourlyProgress = ((room.totalDiamondsEarned % 3000L) / 3000f).coerceIn(0f, 1f)
    val hourlyPercent = (hourlyProgress * 100).toInt()
    val stageScrollState = rememberScrollState()
    val isInPipMode = LocalIsInPipMode.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("party_room_stage")
    ) {
        // Cosmic Stage Backdrop with Soft Center Spotlight
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF140929),
                        Color(0xFF100720),
                        Color(0xFF070311)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x554D2B8C),
                        Color(0x2226144C),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.28f),
                radius = size.width * 0.65f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // 1. TOP BAR: Host Capsule + Follow Pill + Viewers + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_room_top_overlay")
            ) {
                Surface(
                    color = Color(0x881F1638),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenHostProfile)
                        .testTag("streamer_profile_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        UserAvatar(
                            avatarUrl = room.hostAvatarUrl,
                            displayName = room.hostName,
                            size = 32.dp,
                            online = true,
                            frameId = hostFrameId
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 6.dp)
                        ) {
                            Text(
                                text = room.hostName,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${room.totalDiamondsEarned} Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    fontSize = 10.sp
                                )
                                if (room.roomLocked) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Room Locked",
                                        tint = CoralPulse,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                        if (!isHost) {
                            Surface(
                                color = if (isFollowingHost) Color.White.copy(alpha = 0.18f) else Color(0xFFFF4D8D),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onToggleFollowHost)
                                    .testTag("live_room_follow_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFollowingHost) Icons.Filled.Check else Icons.Filled.Add,
                                        contentDescription = if (isFollowingHost) "Following host" else "Follow host",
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
                                color = if (cheeredHost) CoralPulse else Color(0xFFFF4D8D),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        if (!cheeredHost && !isMuted) {
                                            cheeredHost = true
                                            onSendMessage("♥ cheered for ${room.hostName}'s party!")
                                        }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Cheer Host",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = Color(0x881F1638),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("camera_viewer_counter")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Visibility, contentDescription = "Viewers", tint = CyanGlow, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${room.viewerCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (pipEnabled && !isInPipMode) {
                        IconButton(
                            onClick = onEnterPip,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("party_pip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureInPictureAlt,
                                contentDescription = "Picture in Picture",
                                tint = CyanGlow
                            )
                        }
                    }

                    if (isHost) {
                        IconButton(
                            onClick = onOpenLockSettings,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("room_lock_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (room.roomLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = "Room Lock & Password",
                                tint = if (room.roomLocked) StarGold else Color.White
                            )
                        }
                    }

                    if (!isVoiceParty && isHost && !hasStreamPermissions) {
                        OutlinedButton(
                            onClick = onRequestStreamPermissions,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cam", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    IconButton(
                        onClick = onEndOrLeaveRoom,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("leave_or_end_room_button")
                    ) {
                        Icon(
                            imageVector = if (isHost) Icons.Filled.CallEnd else Icons.Filled.Close,
                            contentDescription = if (isHost) "End Party" else "Leave Party",
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. SCREENSHOT GIFT MARQUEE + HOURLY WAGE + GIFT GALLERY (X/12) + LUCKY GIFT TASKS
            if (!isInPipMode) {
                RoomGiftMarqueeAndTasksStrip(
                    room = room,
                    currentUser = currentUser,
                    latestGift = latestGift,
                    settings = platformSettings,
                    onOpenGallery = onOpenGiftGallery,
                    onOpenLuckyTasks = onOpenLuckyTasks
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (isHost || isMod) {
                IncomingCallFloatingBanner(
                    ringingCalls = ringingCalls,
                    onAttendCall = onAttendAudioCall,
                    onCutCall = onCutAudioCall,
                    onOpenCallManager = onOpenCallManager,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // 4. PARTY STAGE: LIVE PK (AUDIO OR VIDEO) + UPPER CROWN SEATS + HOST + LOWER 5-COLUMN SEATS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(stageScrollState)
            ) {
                if (room.pkActive) {
                    if (room.pkMode == "VIDEO") {
                        VideoPkSplitStage(
                            room = room,
                            isHost = isHost,
                            hasStreamPermissions = hasStreamPermissions,
                            useFrontCamera = useFrontCamera,
                            liveRooms = liveRooms,
                            isFullScreenStage = false,
                            showHeaderOverlay = true,
                            onRequestStreamPermissions = onRequestStreamPermissions,
                            onQuickBoostSide = onQuickBoostPkSide,
                            onInspectSide = onInspectPkSide,
                            onEndPk = onEndPk,
                            modifier = Modifier
                                .heightIn(min = 270.dp, max = 340.dp)
                                .padding(top = 2.dp, bottom = 4.dp)
                        )
                    } else {
                        AudioPkPartyBanner(
                            room = room,
                            isHost = isHost,
                            onInspectSide = onInspectPkSide,
                            onEndPk = onEndPk,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    PkSendersAndReactionsBar(
                        room = room,
                        currentUserId = currentUser.userId,
                        leftSenders = leftPkSenders,
                        rightSenders = rightPkSenders,
                        onReactSide = onReactPkSide,
                        onInspectSide = onInspectPkSide,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Upper Row: [Crown Seat #2]  [Host #1]  [Crown Seat #3]
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier.weight(1f)
                    ) {
                        crownSeats.getOrNull(0)?.let { seat ->
                            val seatFrameId = if (seat.guestId == currentUser.userId) currentUser.equippedFrameId
                                else activeUsers.firstOrNull { it.userId == seat.guestId }?.equippedFrameId ?: ""
                            PartySeatNode(
                                seat = seat,
                                displayNumber = (seat.seatIndex + 2).toInt(),
                                isCrown = true,
                                isHostOrMod = isHost || isMod,
                                isCurrentUser = seat.guestId == currentUser.userId,
                                frameId = seatFrameId,
                                onTap = {
                                    handleSeatTap(
                                        seat = seat,
                                        isHost = isHost,
                                        isMod = isMod,
                                        mySeat = mySeat,
                                        currentUserId = currentUser.userId,
                                        onJoinSeat = onJoinSeat,
                                        onVacateSeat = onVacateSeat,
                                        onInviteSeat = onInviteSeat,
                                        onToggleSeatLock = onToggleSeatLock,
                                        onGiftSeatGuest = { s ->
                                            onGiftUser(s.guestId, s.guestName, s.guestAvatarUrl)
                                        }
                                    )
                                },
                                onToggleMic = { onToggleSeatMic(seat.id, !seat.micMuted) },
                                onGiftSeat = {
                                    if (seat.guestId.isNotBlank()) {
                                        onGiftUser(seat.guestId, seat.guestName, seat.guestAvatarUrl)
                                    }
                                }
                            )
                        }
                    }

                    // Host Centerpiece (#1)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("host_live_stage")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, StarGold, CircleShape)
                                    .background(Color(0xFF1F143A))
                            ) {
                                if (isHost && !isVoiceParty && hasStreamPermissions) {
                                    cameraPreviewContent(Modifier.fillMaxSize())
                                } else {
                                    UserAvatar(
                                        avatarUrl = room.hostAvatarUrl,
                                        displayName = room.hostName,
                                        size = 72.dp,
                                        online = true,
                                        frameId = hostFrameId
                                    )
                                }
                            }
                            // Gold Crown badge above Host
                            Surface(
                                color = Color(0xFF281748),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .border(1.dp, StarGold, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Host Crown",
                                    tint = StarGold,
                                    modifier = Modifier
                                        .padding(2.dp)
                                        .size(13.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                color = StarGold,
                                shape = CircleShape,
                                modifier = Modifier.size(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Home,
                                    contentDescription = null,
                                    tint = Color(0xFF1B1033),
                                    modifier = Modifier.padding(2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = room.hostName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = StarGold, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${room.totalDiamondsEarned} Coins",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarGold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier.weight(1f)
                    ) {
                        crownSeats.getOrNull(1)?.let { seat ->
                            val seatFrameId = if (seat.guestId == currentUser.userId) currentUser.equippedFrameId
                                else activeUsers.firstOrNull { it.userId == seat.guestId }?.equippedFrameId ?: ""
                            PartySeatNode(
                                seat = seat,
                                displayNumber = (seat.seatIndex + 2).toInt(),
                                isCrown = true,
                                isHostOrMod = isHost || isMod,
                                isCurrentUser = seat.guestId == currentUser.userId,
                                frameId = seatFrameId,
                                onTap = {
                                    handleSeatTap(
                                        seat = seat,
                                        isHost = isHost,
                                        isMod = isMod,
                                        mySeat = mySeat,
                                        currentUserId = currentUser.userId,
                                        onJoinSeat = onJoinSeat,
                                        onVacateSeat = onVacateSeat,
                                        onInviteSeat = onInviteSeat,
                                        onToggleSeatLock = onToggleSeatLock,
                                        onGiftSeatGuest = { s ->
                                            onGiftUser(s.guestId, s.guestName, s.guestAvatarUrl)
                                        }
                                    )
                                },
                                onToggleMic = { onToggleSeatMic(seat.id, !seat.micMuted) },
                                onGiftSeat = {
                                    if (seat.guestId.isNotBlank()) {
                                        onGiftUser(seat.guestId, seat.guestName, seat.guestAvatarUrl)
                                    }
                                }
                            )
                        }
                    }
                }

                // Second Crown Row: remaining crown seats (#4..#5 for 4 Crown, or #4..#7 for 6 Crown)
                val secondCrownRow = crownSeats.drop(2)
                if (secondCrownRow.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val secondRowCircleSize = if (secondCrownRow.size >= 4) 50.dp else 58.dp
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        secondCrownRow.forEach { seat ->
                            val seatFrameId = if (seat.guestId == currentUser.userId) currentUser.equippedFrameId
                                else activeUsers.firstOrNull { it.userId == seat.guestId }?.equippedFrameId ?: ""
                            Box(
                                contentAlignment = Alignment.TopCenter,
                                modifier = Modifier.weight(1f)
                            ) {
                                PartySeatNode(
                                    seat = seat,
                                    displayNumber = (seat.seatIndex + 2).toInt(),
                                    isCrown = true,
                                    circleSizeOverride = secondRowCircleSize,
                                    isHostOrMod = isHost || isMod,
                                    isCurrentUser = seat.guestId == currentUser.userId,
                                    frameId = seatFrameId,
                                    onTap = {
                                        handleSeatTap(
                                            seat = seat,
                                            isHost = isHost,
                                            isMod = isMod,
                                            mySeat = mySeat,
                                            currentUserId = currentUser.userId,
                                            onJoinSeat = onJoinSeat,
                                            onVacateSeat = onVacateSeat,
                                            onInviteSeat = onInviteSeat,
                                            onToggleSeatLock = onToggleSeatLock,
                                            onGiftSeatGuest = { s ->
                                                onGiftUser(s.guestId, s.guestName, s.guestAvatarUrl)
                                            }
                                        )
                                    },
                                    onToggleMic = { onToggleSeatMic(seat.id, !seat.micMuted) },
                                    onGiftSeat = {
                                        if (seat.guestId.isNotBlank()) {
                                            onGiftUser(seat.guestId, seat.guestName, seat.guestAvatarUrl)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Section indicator pill showing Crown + Regular seats breakdown
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color(0x66271A46),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.25f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (lowerSeats.isEmpty()) {
                                "$crownCount Crown Seats • ${seats.size} Seat Audio Room"
                            } else {
                                "$crownCount Crown Seats • ${lowerSeats.size} Guest Seats (${seats.size} Total)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE7D9FF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                // Lower Guest Seats (5 per row: up to 100 total seats cleanly scrollable)
                if (lowerSeatRows.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val compactGuestSize = if (seats.size >= 30) 40.dp else 46.dp
                    Column(
                        verticalArrangement = Arrangement.spacedBy(if (seats.size >= 30) 6.dp else 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_participants_grid")
                    ) {
                        lowerSeatRows.forEach { rowSeats ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowSeats.forEach { seat ->
                                    val seatFrameId = if (seat.guestId == currentUser.userId) currentUser.equippedFrameId
                                        else activeUsers.firstOrNull { it.userId == seat.guestId }?.equippedFrameId ?: ""
                                    Box(
                                        contentAlignment = Alignment.TopCenter,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        PartySeatNode(
                                            seat = seat,
                                            displayNumber = (seat.seatIndex + 2).toInt(),
                                            isCrown = false,
                                            circleSizeOverride = compactGuestSize,
                                            isHostOrMod = isHost || isMod,
                                            isCurrentUser = seat.guestId == currentUser.userId,
                                            frameId = seatFrameId,
                                            onTap = {
                                                handleSeatTap(
                                                    seat = seat,
                                                    isHost = isHost,
                                                    isMod = isMod,
                                                    mySeat = mySeat,
                                                    currentUserId = currentUser.userId,
                                                    onJoinSeat = onJoinSeat,
                                                    onVacateSeat = onVacateSeat,
                                                    onInviteSeat = onInviteSeat,
                                                    onToggleSeatLock = onToggleSeatLock,
                                                    onGiftSeatGuest = { s ->
                                                        onGiftUser(s.guestId, s.guestName, s.guestAvatarUrl)
                                                    }
                                                )
                                            },
                                            onToggleMic = { onToggleSeatMic(seat.id, !seat.micMuted) },
                                            onGiftSeat = {
                                                if (seat.guestId.isNotBlank()) {
                                                    onGiftUser(seat.guestId, seat.guestName, seat.guestAvatarUrl)
                                                }
                                            }
                                        )
                                    }
                                }
                                repeat(5 - rowSeats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (!isInPipMode) {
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
            // 5. CHAT SECTION WITH VERTICAL "All / Room / Chat" TABS
            val chatListState = rememberLazyListState()
            LaunchedEffect(filteredMessages.size) {
                if (filteredMessages.isNotEmpty()) {
                    chatListState.animateScrollToItem(filteredMessages.size - 1)
                }
            }

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp, max = 148.dp)
            ) {
                // Vertical Chat Filter Tabs (All, Room, Chat)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.width(36.dp)
                ) {
                    PartyChatFilter.entries.forEach { tab ->
                        val selected = chatTab == tab
                        Surface(
                            color = if (selected) Color(0xFF605BFF) else Color(0x661C1533),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { chatTab = tab }
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = if (selected) Color.White else Color(0xFFBEB7D8),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Messages Feed
                LazyColumn(
                    state = chatListState,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    item(key = "intro_card") {
                        Surface(
                            color = Color(0x7717112B),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "Live Stream Introduction",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD6CFF0),
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${room.title} • Tap any open seat to join!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    items(filteredMessages, key = { it.id }) { msg ->
                        PartyChatRow(
                            msg = msg,
                            currentUserId = currentUser.userId,
                            onGiftSender = { senderId, senderName, senderAvatar ->
                                onGiftUser(senderId, senderName, senderAvatar)
                            }
                        )
                    }
                }
            }

            // Expandable Quick Emoji Cheers Strip
            AnimatedVisibility(visible = showEmojiStrip) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    val cheers = listOf("👏 Clap", "🔥 Fire", "❤️ Love", "👑 Crown", "🎉 Party", "🪙 Rich")
                    items(cheers) { cheer ->
                        Surface(
                            color = Color(0xAA261B47),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                                .clickable {
                                    if (!isMuted) {
                                        onSendMessage(cheer)
                                        showEmojiStrip = false
                                    }
                                }
                        ) {
                            Text(
                                text = cheer,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Expandable Chat Input Composer
            AnimatedVisibility(visible = showChatComposer) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        enabled = !isMuted,
                        placeholder = {
                            Text(
                                if (isMuted) "You are muted in this room" else "Say something nice...",
                                color = Color(0xFFB3AACF)
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xAA140E26),
                            unfocusedContainerColor = Color(0x99140E26),
                            focusedBorderColor = Color(0xFF605BFF),
                            unfocusedBorderColor = Color(0xFF45396B)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_chat_input")
                    )

                    IconButton(
                        onClick = {
                            if (chatInput.isNotBlank() && !isMuted) {
                                onSendMessage(chatInput)
                                chatInput = ""
                                showChatComposer = false
                            }
                        },
                        enabled = !isMuted && chatInput.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet)
                            .testTag("send_chat_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }

                    IconButton(
                        onClick = onOpenLuckyPlay,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .testTag("composer_lucky_play_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Lucky Play", tint = Color.White, modifier = Modifier.size(19.dp))
                    }

                    IconButton(
                        onClick = onOpenGifts,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFF4D8D), StarGold)))
                            .testTag("composer_gifts_button")
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Send Gift", tint = Color.White, modifier = Modifier.size(19.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 6. BOTTOM ACTION DOCK: Scrollable Secondary Tools (weight 1f) + Pinned Always-Visible Lucky Play & Gift Box!
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item(key = "dock_chat") {
                        PartyDockButton(
                            onClick = { showChatComposer = !showChatComposer },
                            testTag = "party_chat_toggle_button"
                        ) {
                            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Chat", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }

                    item(key = "dock_mic") {
                        val micIsMuted = when {
                            isHost -> hostMicMuted
                            mySeat != null -> mySeat.micMuted
                            else -> true
                        }
                        PartyDockButton(
                            onClick = {
                                when {
                                    isHost -> onToggleHostMic()
                                    mySeat != null -> onToggleSeatMic(mySeat.id, !mySeat.micMuted)
                                    joinableSeat != null -> onJoinSeat(joinableSeat.id)
                                }
                            },
                            tint = if (!micIsMuted && (isHost || mySeat != null)) Color(0x5520D47A) else Color(0x881F1638)
                        ) {
                            Icon(
                                imageVector = if (micIsMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = "Microphone",
                                tint = if (micIsMuted) Color.White else EmeraldLive,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    item(key = "dock_emoji") {
                        PartyDockButton(onClick = { showEmojiStrip = !showEmojiStrip }) {
                            Icon(Icons.Filled.Mood, contentDescription = "Emoji cheer", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }

                    item(key = "dock_controls") {
                        PartyDockButton(
                            onClick = {
                                if (isHost || isMod) onOpenControls() else onOpenReport()
                            },
                            testTag = "room_mod_controls_button"
                        ) {
                            Icon(
                                imageVector = if (isHost || isMod) Icons.Filled.GridView else Icons.Filled.Flag,
                                contentDescription = if (isHost || isMod) "Room controls" else "Report room",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (!isHost) {
                        item(key = "dock_seat") {
                            PartyDockButton(
                                onClick = {
                                    if (mySeat != null) {
                                        onVacateSeat(mySeat.id)
                                    } else if (joinableSeat != null) {
                                        onJoinSeat(joinableSeat.id)
                                    }
                                },
                                tint = if (mySeat != null) EmeraldLive.copy(alpha = 0.35f) else Color(0x881F1638),
                                testTag = if (mySeat != null) "leave_call_button" else "join_call_button"
                            ) {
                                ArmchairSeatIcon(
                                    hasCrown = false,
                                    tint = if (mySeat != null) EmeraldLive else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    item(key = "dock_cam_share") {
                        if (isHost && !isVoiceParty && hasStreamPermissions) {
                            PartyDockButton(onClick = onToggleCameraFlip) {
                                Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        } else {
                            PartyDockButton(onClick = onShareRoom) {
                                Icon(Icons.Filled.Share, contentDescription = "Share party", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    item(key = "dock_call") {
                        val callsBadge = ringingCalls.size + audioCalls.count { it.callStatus == "ON_AIR" }
                        BadgedBox(
                            badge = {
                                if (callsBadge > 0) {
                                    Badge(containerColor = if (ringingCalls.isNotEmpty()) CoralPulse else EmeraldLive) {
                                        Text("$callsBadge", color = Color.White, fontSize = 10.sp)
                                    }
                                }
                            }
                        ) {
                            PartyDockButton(
                                onClick = {
                                    if (isHost || isMod) {
                                        onOpenCallManager()
                                    } else {
                                        val st = myCall?.callStatus
                                        if (st == "RINGING" || st == "ON_AIR" || st == "HOLD") {
                                            onCutAudioCall(currentUser.userId)
                                        } else {
                                            onRequestAudioCall()
                                        }
                                    }
                                },
                                tint = if (myCall?.callStatus == "ON_AIR" || callsBadge > 0) {
                                    EmeraldLive.copy(alpha = 0.35f)
                                } else {
                                    Color(0x881F1638)
                                },
                                testTag = "party_audio_call_button"
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = if (isHost || isMod) "Manage Audio Calls" else "Call Host",
                                    tint = if (myCall?.callStatus == "ON_AIR") EmeraldLive else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (isHost || room.pkActive) {
                        item(key = "dock_pk") {
                            PkBadgeButton(
                                isActive = room.pkActive,
                                testTag = "party_pk_button",
                                onClick = { if (isHost) onOpenPk() else onOpenGifts() }
                            )
                        }
                    }

                    item(key = "dock_shop") {
                        PartyDockButton(
                            onClick = onOpenShop,
                            tint = Color(0x883A250C),
                            testTag = "party_shop_button"
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = "VIP Rides & Frames Shop", tint = StarGold, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Pinned Right Actions: Always-visible Lucky Play + Gift Box in Audio & Party Rooms
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable(onClick = onOpenLuckyPlay)
                            .testTag("open_lucky_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Lucky Play",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFF4D8D), StarGold)))
                            .clickable(onClick = onOpenGifts)
                            .testTag("open_gifts_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Send Gift",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            }
        }
    }
}

private fun handleSeatTap(
    seat: GuestSeat,
    isHost: Boolean,
    isMod: Boolean,
    mySeat: GuestSeat?,
    currentUserId: String,
    onJoinSeat: (String) -> Unit,
    onVacateSeat: (String) -> Unit,
    onInviteSeat: (String) -> Unit,
    onToggleSeatLock: (String, Boolean) -> Unit,
    onGiftSeatGuest: (GuestSeat) -> Unit = {}
) {
    when {
        seat.seatStatus == "OPEN" && !isHost && mySeat == null -> onJoinSeat(seat.id)
        seat.seatStatus == "INVITED" && seat.guestId == currentUserId && mySeat == null -> onJoinSeat(seat.id)
        seat.seatStatus == "OCCUPIED" && seat.guestId == currentUserId -> onVacateSeat(seat.id)
        seat.seatStatus == "OPEN" && (isHost || isMod) -> onInviteSeat(seat.id)
        seat.seatStatus == "OCCUPIED" && (isHost || isMod) -> onVacateSeat(seat.id)
        seat.seatStatus == "OCCUPIED" && seat.guestId.isNotBlank() && seat.guestId != currentUserId -> onGiftSeatGuest(seat)
        seat.seatStatus == "LOCKED" && (isHost || isMod) -> onToggleSeatLock(seat.id, false)
    }
}

@Composable
private fun PartySeatNode(
    seat: GuestSeat,
    displayNumber: Int,
    isCrown: Boolean,
    circleSizeOverride: Dp? = null,
    isHostOrMod: Boolean,
    isCurrentUser: Boolean,
    frameId: String = "",
    onTap: () -> Unit,
    onToggleMic: () -> Unit,
    onGiftSeat: () -> Unit = {}
) {
    val circleSize: Dp = circleSizeOverride ?: if (isCrown) 58.dp else 46.dp
    val ringColor = when {
        seat.seatStatus == "OCCUPIED" -> EmeraldLive
        seat.seatStatus == "INVITED" -> StarGold
        seat.seatStatus == "LOCKED" -> CoralPulse.copy(alpha = 0.65f)
        isCrown -> StarGold.copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.16f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onTap)
            .padding(vertical = 2.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(circleSize)
                    .clip(CircleShape)
                    .background(Color(0x55221B3D))
                    .border(if (isCrown || seat.seatStatus == "OCCUPIED") 1.5.dp else 1.dp, ringColor, CircleShape)
            ) {
                when (seat.seatStatus) {
                    "OCCUPIED" -> {
                        UserAvatar(
                            avatarUrl = seat.guestAvatarUrl,
                            displayName = seat.guestName,
                            size = circleSize - 4.dp,
                            online = true,
                            frameId = frameId
                        )
                        if (isCurrentUser || isHostOrMod) {
                            Icon(
                                imageVector = if (seat.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = "Mic",
                                tint = if (seat.micMuted) CoralPulse else EmeraldLive,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(Color(0xCC0D071A))
                                    .padding(2.dp)
                                    .clickable(onClick = onToggleMic)
                            )
                        }
                        if (!isCurrentUser && seat.guestId.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = "Gift ${seat.guestName}",
                                tint = StarGold,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.BottomStart)
                                    .clip(CircleShape)
                                    .background(Color(0xDD28133D))
                                    .padding(2.dp)
                                    .clickable(onClick = onGiftSeat)
                                    .testTag("gift_seat_${seat.id}")
                            )
                        }
                    }
                    "INVITED" -> {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Invited",
                            tint = StarGold,
                            modifier = Modifier.size(if (isCrown) 24.dp else 18.dp)
                        )
                    }
                    "LOCKED" -> {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = CoralPulse,
                            modifier = Modifier.size(if (isCrown) 20.dp else 16.dp)
                        )
                    }
                    else -> {
                        ArmchairSeatIcon(
                            hasCrown = isCrown,
                            tint = if (isCrown) Color(0xFFF6E7CB) else Color(0x99C7C0E3),
                            modifier = Modifier.size(if (isCrown) 28.dp else 21.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        if (seat.seatStatus == "OCCUPIED") {
            Text(
                text = seat.guestName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(circleSize + 6.dp),
                textAlign = TextAlign.Center
            )
        } else {
            Surface(
                color = if (isCrown) Color(0xFFF2B63D) else Color(0x66221B3D),
                shape = CircleShape,
                modifier = Modifier.size(if (isCrown) 18.dp else 16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$displayNumber",
                        fontSize = if (isCrown) 10.sp else 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCrown) Color(0xFF1F1233) else Color(0xFFD0C9E8)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArmchairSeatIcon(
    hasCrown: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (hasCrown) {
            val crownPath = Path().apply {
                moveTo(w * 0.28f, h * 0.30f)
                lineTo(w * 0.24f, h * 0.12f)
                lineTo(w * 0.39f, h * 0.22f)
                lineTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.61f, h * 0.22f)
                lineTo(w * 0.76f, h * 0.12f)
                lineTo(w * 0.72f, h * 0.30f)
                close()
            }
            drawPath(crownPath, color = StarGold)
        }

        // Backrest
        val backTop = if (hasCrown) h * 0.34f else h * 0.22f
        val backBottom = h * 0.64f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, backTop),
            size = Size(w * 0.60f, backBottom - backTop),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Left & Right Armrests
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.11f, h * 0.46f),
            size = Size(w * 0.16f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.73f, h * 0.46f),
            size = Size(w * 0.16f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Seat Cushion
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.22f, h * 0.62f),
            size = Size(w * 0.56f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Legs
        drawLine(
            color = tint,
            start = Offset(w * 0.22f, h * 0.80f),
            end = Offset(w * 0.22f, h * 0.90f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.78f, h * 0.80f),
            end = Offset(w * 0.78f, h * 0.90f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PartyChatRow(
    msg: LiveMessage,
    currentUserId: String = "",
    onGiftSender: (senderId: String, senderName: String, senderAvatar: String) -> Unit = { _, _, _ -> }
) {
    val canGiftSender = msg.senderId.isNotBlank() &&
        msg.senderId != currentUserId &&
        msg.messageType != "SYSTEM"

    when {
        msg.entryRideId.isNotBlank() -> {
            Surface(
                color = Color(0xCC3E2405),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${msg.senderName} ${msg.text}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarGold,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2
                    )
                }
            }
        }
        msg.messageType == "SYSTEM" -> {
            Surface(
                color = Color(0x88388E3C),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "▲ ${msg.senderName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE9FBE9),
                        maxLines = 2
                    )
                }
            }
        }
        msg.messageType == "GIFT" -> {
            Surface(
                color = Color(0xAA6A3200),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${msg.senderName}: ${msg.text}",
                        style = MaterialTheme.typography.labelMedium,
                        color = StarGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (canGiftSender) {
                        Spacer(modifier = Modifier.width(6.dp))
                        PartyMessageGiftPill(
                            msgId = msg.id,
                            senderName = msg.senderName,
                            onClick = { onGiftSender(msg.senderId, msg.senderName, msg.senderAvatarUrl) }
                        )
                    }
                }
            }
        }
        else -> {
            Surface(
                color = Color(0x66110B20),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${msg.senderName}: ",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanGlow,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    if (canGiftSender) {
                        Spacer(modifier = Modifier.width(6.dp))
                        PartyMessageGiftPill(
                            msgId = msg.id,
                            senderName = msg.senderName,
                            onClick = { onGiftSender(msg.senderId, msg.senderName, msg.senderAvatarUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PartyMessageGiftPill(
    msgId: String,
    senderName: String,
    onClick: () -> Unit
) {
    Surface(
        color = StarGold.copy(alpha = 0.24f),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("gift_party_message_$msgId")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CardGiftcard,
                contentDescription = "Gift $senderName",
                tint = StarGold,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "Gift",
                color = StarGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun PartyDockButton(
    onClick: () -> Unit,
    tint: Color = Color(0x881F1638),
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val baseModifier = Modifier
        .size(44.dp)
        .clip(CircleShape)
        .background(tint)
        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
        .clickable(onClick = onClick)

    Box(
        contentAlignment = Alignment.Center,
        modifier = if (testTag != null) baseModifier.testTag(testTag) else baseModifier
    ) {
        content()
    }
}
