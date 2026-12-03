package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PkBattleRecord
import com.example.data.model.UserProfile
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay

@Composable
fun PkBadgeButton(
    isActive: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (isActive) {
                    Brush.linearGradient(listOf(Color(0xFFFF3D77), StarGold))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF4C3AFF), Color(0xFFFF4D8D)))
                }
            )
            .border(1.5.dp, if (isActive) StarGold else Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = "PK",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun rememberPkRemainingSeconds(endsAtMillis: Long, active: Boolean): Long {
    var remaining by remember(endsAtMillis, active) {
        mutableLongStateOf(
            if (active && endsAtMillis > 0L) ((endsAtMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L) else 0L
        )
    }
    LaunchedEffect(endsAtMillis, active) {
        if (active && endsAtMillis > 0L) {
            while (true) {
                val secs = ((endsAtMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                remaining = secs
                if (secs <= 0L) break
                delay(1000L)
            }
        } else {
            remaining = 0L
        }
    }
    return remaining
}

@Composable
fun PkScoreClashBar(
    leftScore: Long,
    rightScore: Long,
    leftLabel: String,
    rightLabel: String,
    modifier: Modifier = Modifier
) {
    val total = (leftScore + rightScore).coerceAtLeast(1L)
    val rawRatio = if (leftScore == 0L && rightScore == 0L) 0.5f else (leftScore.toFloat() / total.toFloat()).coerceIn(0.12f, 0.88f)
    val animatedRatio by animateFloatAsState(targetValue = rawRatio, label = "pk_ratio")

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF1A102E))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .weight(animatedRatio)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2D6BFF), Color(0xFF5D5DF8))))
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = "$leftScore",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier = Modifier
                        .weight(1f - animatedRatio)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF4D8D), CoralPulse)))
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = "$rightScore",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            // Center Spark / Lightning Badge
            Surface(
                color = StarGold,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(20.dp)
                    .border(1.dp, Color.White, CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF221036),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall,
                color = CyanGlow,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFF85B3),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PkHudHeaderBar(
    room: LiveRoom,
    isHost: Boolean,
    onQuickBoostSide: ((String) -> Unit)? = null,
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingSecs = rememberPkRemainingSeconds(room.pkEndsAtMillis, room.pkActive)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .testTag("pk_hud_header_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = Color(0xCC1B1033),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${room.pkLabel.ifBlank { "VIDEO PK" }} • ${formatDuration(remainingSecs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (isHost) {
                Surface(
                    color = Color(0xCC9E1B3A),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onEndPk)
                        .testTag("end_pk_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "End PK", tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("End PK", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        PkScoreClashBar(
            leftScore = room.pkLeftScore,
            rightScore = room.pkRightScore,
            leftLabel = room.hostName,
            rightLabel = room.pkOpponentName.ifBlank { "Challenger" }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color(0xAA1C2B6B),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = room.hostName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                if (!isHost && onQuickBoostSide != null) {
                    Surface(
                        color = ElectricViolet,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickBoostSide("LEFT") }
                            .testTag("pk_boost_left_button")
                    ) {
                        Text(
                            text = "+ Gift",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!isHost && onQuickBoostSide != null) {
                    Surface(
                        color = CoralPulse,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickBoostSide("RIGHT") }
                            .testTag("pk_boost_right_button")
                    ) {
                        Text(
                            text = "+ Gift",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    color = Color(0xAA6B1641),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = room.pkOpponentName.ifBlank { "Challenger" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun VideoPkSplitStage(
    room: LiveRoom,
    isHost: Boolean,
    hasStreamPermissions: Boolean,
    useFrontCamera: Boolean,
    liveRooms: List<LiveRoom> = emptyList(),
    isFullScreenStage: Boolean = false,
    showHeaderOverlay: Boolean = true,
    onRequestStreamPermissions: () -> Unit,
    onQuickBoostSide: ((String) -> Unit)? = null,
    onInspectSide: ((String) -> Unit)? = null,
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oppLiveRoom = remember(liveRooms, room.pkOpponentRoomId, room.pkOpponentId) {
        liveRooms.firstOrNull {
            (room.pkOpponentRoomId.isNotBlank() && it.id == room.pkOpponentRoomId) ||
                (room.pkOpponentId.isNotBlank() && it.hostId == room.pkOpponentId)
        }
    }
    val leftPhotoUrl = room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }
    val rightPhotoUrl = oppLiveRoom?.hostCoverPhotoUrl?.ifBlank { oppLiveRoom.hostAvatarUrl }
        ?.ifBlank { room.pkOpponentAvatarUrl }
        ?: room.pkOpponentAvatarUrl
    val stageShape = if (isFullScreenStage) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(stageShape)
            .then(
                if (isFullScreenStage) {
                    Modifier
                } else {
                    Modifier.border(1.5.dp, StarGold.copy(alpha = 0.6f), stageShape)
                }
            )
            .background(Color(0xFF0E081C))
            .testTag("video_pk_split_stage")
    ) {
        // 50/50 Side-by-Side Large Split Video/Photo Frames
        Row(modifier = Modifier.fillMaxSize()) {
            // LEFT SIDE: Host Live Video or Full-Height Picture
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (isHost && hasStreamPermissions) {
                    CameraXStreamPreview(
                        useFrontCamera = useFrontCamera,
                        isStreaming = true,
                        torchEnabled = false,
                        onFlashAvailabilityChanged = {},
                        onFrameMetrics = { _, _ -> },
                        onCameraError = {},
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (leftPhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = leftPhotoUrl,
                        contentDescription = room.hostName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RoomCoverImage(
                        coverKey = room.coverKey,
                        contentDescription = room.hostName,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x44000000), Color.Transparent, Color(0x88000000))
                            )
                        )
                )

                if (isHost && !hasStreamPermissions) {
                    Surface(
                        color = CoralPulse,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clickable(onClick = onRequestStreamPermissions)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Enable Cam", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (!isFullScreenStage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Surface(
                            color = Color(0x991C2B6B),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("LEFT") }
                        ) {
                            Text(
                                text = room.hostName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (!isHost && onQuickBoostSide != null) {
                            Surface(
                                color = ElectricViolet,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onQuickBoostSide("LEFT") }
                            ) {
                                Text(
                                    text = "+ Gift",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Center vertical divider line
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(StarGold, CoralPulse, ElectricViolet)))
            )

            // RIGHT SIDE: Opponent Full-Height Picture / Streamer Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (rightPhotoUrl.isNotBlank()) {
                    AsyncImage(
                        model = rightPhotoUrl,
                        contentDescription = room.pkOpponentName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    RoomCoverImage(
                        coverKey = "party",
                        contentDescription = room.pkOpponentName,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x44000000), Color.Transparent, Color(0x88000000))
                            )
                        )
                )

                if (rightPhotoUrl.isBlank()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 8.dp)
                    ) {
                        UserAvatar(
                            avatarUrl = rightPhotoUrl,
                            displayName = room.pkOpponentName,
                            size = 84.dp,
                            online = true
                        )
                    }
                }

                if (!isFullScreenStage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        if (!isHost && onQuickBoostSide != null) {
                            Surface(
                                color = CoralPulse,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onQuickBoostSide("RIGHT") }
                            ) {
                                Text(
                                    text = "+ Gift",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Surface(
                            color = Color(0x996B1641),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("RIGHT") }
                        ) {
                            Text(
                                text = room.pkOpponentName.ifBlank { "Challenger" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showHeaderOverlay) {
            PkHudHeaderBar(
                room = room,
                isHost = isHost,
                onQuickBoostSide = if (isFullScreenStage) onQuickBoostSide else null,
                onEndPk = onEndPk,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun AudioPkPartyBanner(
    room: LiveRoom,
    isHost: Boolean,
    onInspectSide: ((String) -> Unit)? = null,
    onEndPk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingSecs = rememberPkRemainingSeconds(room.pkEndsAtMillis, room.pkActive)

    Surface(
        color = Color(0xCC1E123B),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .testTag("audio_pk_party_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left Audio Team (Host)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("LEFT") }
                        .padding(vertical = 2.dp)
                ) {
                    Box {
                        UserAvatar(room.hostAvatarUrl, room.hostName, size = 34.dp, online = true)
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = EmeraldLive,
                            modifier = Modifier
                                .size(14.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(Color(0xFF140A26))
                                .padding(1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = room.hostName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Voice Team", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = CyanGlow)
                        }
                    }
                }

                // Center Audio PK Timer Badge
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = Color(0xFF3E1C70),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, StarGold, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "AUDIO PK • ${formatDuration(remainingSecs)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = StarGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (isHost) {
                        Text(
                            text = "End PK",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color(0xFFFF85B3),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable(onClick = onEndPk)
                                .padding(top = 2.dp)
                        )
                    }
                }

                // Right Audio Team (Opponent)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = onInspectSide != null) { onInspectSide?.invoke("RIGHT") }
                        .padding(vertical = 2.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = room.pkOpponentName.ifBlank { "Challenger" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Audio PK", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = Color(0xFFFF85B3))
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = Color(0xFFFF85B3), modifier = Modifier.size(12.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box {
                        UserAvatar(room.pkOpponentAvatarUrl, room.pkOpponentName.ifBlank { "Challenger" }, size = 34.dp, online = true)
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = Color(0xFFFF85B3),
                            modifier = Modifier
                                .size(14.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(Color(0xFF140A26))
                                .padding(1.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PkScoreClashBar(
                leftScore = room.pkLeftScore,
                rightScore = room.pkRightScore,
                leftLabel = room.pkLabel.ifBlank { "Audio PK Clash" },
                rightLabel = "Support with Gifts"
            )
        }
    }
}

@Composable
fun PkHistoryTabContent(
    historyList: List<PkBattleRecord>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 380.dp)
    ) {
        if (historyList.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Text(
                    text = "No PK battle history yet.\nCompleted duels will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(historyList, key = { it.id }) { record ->
                    Surface(
                        color = Color(0xFF1E1433),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = Color(0xFF3E1C70),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = record.pkLabel.ifBlank { "PK Battle" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                val dateStr = record.createdAt?.toDate()?.let {
                                    android.text.format.DateFormat.format("MMM dd, HH:mm", it).toString()
                                } ?: "Recently"
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    UserAvatar(record.hostAvatarUrl, record.hostName, size = 30.dp, online = true)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = record.hostName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (record.leftScore >= record.rightScore) StarGold else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${record.leftScore} : ${record.rightScore}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = record.opponentName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (record.rightScore > record.leftScore) StarGold else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    UserAvatar(record.opponentAvatarUrl, record.opponentName, size = 30.dp, online = true)
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "🏆 Winner: ${record.winnerName} • ${record.summaryText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PkBattlePickerSheet(
    currentRoom: LiveRoom,
    currentUser: UserProfile,
    liveRooms: List<LiveRoom>,
    activeUsers: List<UserProfile>,
    pkHistory: List<PkBattleRecord>,
    onDismiss: () -> Unit,
    onStartPk: (
        pkMode: String,
        opponentId: String,
        opponentName: String,
        opponentAvatarUrl: String,
        opponentRoomId: String,
        pkLabel: String,
        durationMinutes: Int
    ) -> Unit
) {
    val isPartyRoom = currentRoom.roomType.startsWith("PARTY")
    var pkMode by remember(currentRoom.id) { mutableStateOf(if (isPartyRoom) "AUDIO" else "VIDEO") }
    val defaultLabel = if (pkMode == "AUDIO") "Live Audio PK" else "Live Video PK"

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Start PK, 1: PK History
    var selectedLabel by remember(pkMode) { mutableStateOf(defaultLabel) }
    var selectedDuration by remember { mutableIntStateOf(3) }

    val otherLiveRooms = remember(liveRooms, currentRoom.id) {
        liveRooms.filter { it.id != currentRoom.id && it.hostId != currentUser.userId }
    }
    val challengerUsers = remember(activeUsers, currentUser.userId) {
        activeUsers.filter { it.userId != currentUser.userId }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = if (isPartyRoom) "Party Room PK Arena" else "Live Room PK Arena",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Start Live Video PK or Live Audio PK & view history",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (pkMode == "AUDIO") "LIVE AUDIO PK" else "LIVE VIDEO PK",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Tabs for Start PK vs PK History
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Start Live PK") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("PK History (${pkHistory.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedTab == 1) {
                PkHistoryTabContent(historyList = pkHistory)
            } else {
                // Live PK Mode Switcher: Live Video PK vs Live Audio PK (both available inside Live Room!)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = pkMode == "VIDEO",
                        onClick = { pkMode = "VIDEO" },
                        leadingIcon = { Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Live Video PK") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoralPulse,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pk_mode_video_chip")
                    )
                    FilterChip(
                        selected = pkMode == "AUDIO",
                        onClick = { pkMode = "AUDIO" },
                        leadingIcon = { Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Live Audio PK") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pk_mode_audio_chip")
                    )
                }

                // PK Theme Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val labels = if (pkMode == "AUDIO") {
                        listOf("Live Audio PK", "Voice Clash", "Punishment PK")
                    } else {
                        listOf("Live Video PK", "Punishment PK", "Dance Battle")
                    }
                    items(labels) { label ->
                        FilterChip(
                            selected = selectedLabel == label,
                            onClick = { selectedLabel = label },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Duration Selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Duration:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    listOf(3, 5, 10).forEach { mins ->
                        FilterChip(
                            selected = selectedDuration == mins,
                            onClick = { selectedDuration = mins },
                            label = { Text("${mins}m") }
                        )
                    }
                }

                // Auto-Match PK Button
                Button(
                    onClick = {
                        val roomTarget = otherLiveRooms.firstOrNull()
                        val userTarget = challengerUsers.firstOrNull()
                        val oppId = roomTarget?.hostId ?: userTarget?.userId ?: "pk_match_arena"
                        val oppName = roomTarget?.hostName ?: userTarget?.displayName ?: "Live Star Challenger"
                        val oppAvatar = roomTarget?.hostAvatarUrl ?: userTarget?.avatarUrl ?: ""
                        val oppRoomId = roomTarget?.id ?: ""
                        onStartPk(pkMode, oppId, oppName, oppAvatar, oppRoomId, selectedLabel, selectedDuration)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (pkMode == "AUDIO") ElectricViolet else CoralPulse
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_auto_pk_button")
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (otherLiveRooms.isNotEmpty()) {
                            "Match Live ${if (pkMode == "AUDIO") "Audio" else "Video"} PK (${otherLiveRooms.first().hostName})"
                        } else {
                            "Start Instant Live ${if (pkMode == "AUDIO") "Audio" else "Video"} PK"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                if (otherLiveRooms.isNotEmpty() || challengerUsers.isNotEmpty()) {
                    Text("Choose Challenger", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                    ) {
                        items(otherLiveRooms, key = { "room_${it.id}" }) { oppRoom ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(oppRoom.hostAvatarUrl, oppRoom.hostName, size = 38.dp, online = true)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(oppRoom.hostName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("LIVE • ${oppRoom.category}", style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                                    }
                                }
                                Button(
                                    onClick = {
                                        onStartPk(
                                            pkMode,
                                            oppRoom.hostId,
                                            oppRoom.hostName,
                                            oppRoom.hostAvatarUrl,
                                            oppRoom.id,
                                            selectedLabel,
                                            selectedDuration
                                        )
                                        onDismiss()
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text("PK", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        items(challengerUsers.take(6), key = { "user_${it.userId}" }) { user ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(user.avatarUrl, user.displayName, size = 38.dp, online = user.online)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(user.displayName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(user.starId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        onStartPk(
                                            pkMode,
                                            user.userId,
                                            user.displayName,
                                            user.avatarUrl,
                                            "",
                                            selectedLabel,
                                            selectedDuration
                                        )
                                        onDismiss()
                                    }
                                ) {
                                    Text("Challenge", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

data class PkGiftSenderSummary(
    val userId: String,
    val displayName: String,
    val username: String,
    val starId: String,
    val avatarUrl: String,
    val totalCoins: Long,
    val giftCount: Int
)

fun aggregatePkGiftSenders(
    messages: List<LiveMessage>,
    activeUsers: List<UserProfile>,
    side: String
): List<PkGiftSenderSummary> {
    val usersById = activeUsers.associateBy { it.userId }
    val grouped = linkedMapOf<String, MutableList<LiveMessage>>()
    messages.forEach { msg ->
        if (msg.messageType == "GIFT" && msg.senderId.isNotBlank()) {
            val matchesSide = msg.pkSide == side || (side == "LEFT" && msg.pkSide.isBlank())
            if (matchesSide) {
                grouped.getOrPut(msg.senderId) { mutableListOf() }.add(msg)
            }
        }
    }
    return grouped.map { (uid, msgs) ->
        val profile = usersById[uid]
        val latest = msgs.last()
        PkGiftSenderSummary(
            userId = uid,
            displayName = profile?.displayName?.ifBlank { latest.senderName } ?: latest.senderName.ifBlank { "Supporter" },
            username = profile?.username.orEmpty(),
            starId = profile?.starId?.ifBlank { latest.senderStarId } ?: latest.senderStarId,
            avatarUrl = latest.senderAvatarUrl.ifBlank { profile?.avatarUrl.orEmpty() },
            totalCoins = msgs.sumOf { it.giftCoins.coerceAtLeast(0L) },
            giftCount = msgs.size
        )
    }.sortedWith(
        compareByDescending<PkGiftSenderSummary> { it.totalCoins }
            .thenByDescending { it.giftCount }
    )
}

@Composable
fun PkSendersAndReactionsBar(
    room: LiveRoom,
    currentUserId: String,
    leftSenders: List<PkGiftSenderSummary>,
    rightSenders: List<PkGiftSenderSummary>,
    onReactSide: (side: String, isLike: Boolean) -> Unit,
    onInspectSide: (side: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xCC160D2A),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, StarGold.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
            .testTag("pk_senders_reactions_bar")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp)
        ) {
            PkSideSendersAndVoteColumn(
                side = "LEFT",
                hostLabel = room.hostName.ifBlank { "Host" },
                likesCount = room.pkLeftLikes,
                dislikesCount = room.pkLeftDislikes,
                myVote = room.pkUserReactions["${currentUserId}_LEFT"].orEmpty(),
                senders = leftSenders,
                accentColor = CyanGlow,
                onLike = { onReactSide("LEFT", true) },
                onDislike = { onReactSide("LEFT", false) },
                onInspect = { onInspectSide("LEFT") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(64.dp)
                    .background(Color.White.copy(alpha = 0.16f))
            )
            Spacer(modifier = Modifier.width(6.dp))

            PkSideSendersAndVoteColumn(
                side = "RIGHT",
                hostLabel = room.pkOpponentName.ifBlank { "Challenger" },
                likesCount = room.pkRightLikes,
                dislikesCount = room.pkRightDislikes,
                myVote = room.pkUserReactions["${currentUserId}_RIGHT"].orEmpty(),
                senders = rightSenders,
                accentColor = CoralPulse,
                onLike = { onReactSide("RIGHT", true) },
                onDislike = { onReactSide("RIGHT", false) },
                onInspect = { onInspectSide("RIGHT") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PkSideSendersAndVoteColumn(
    side: String,
    hostLabel: String,
    likesCount: Long,
    dislikesCount: Long,
    myVote: String,
    senders: List<PkGiftSenderSummary>,
    accentColor: Color,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sideKey = side.lowercase()
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
    ) {
        // Host short header + Senders Count Badge (clickable to open data sheet)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onInspect)
                .padding(horizontal = 2.dp, vertical = 1.dp)
                .testTag("pk_side_info_header_$sideKey")
        ) {
            Text(
                text = hostLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = accentColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(0.8.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = "Total gift senders",
                        tint = accentColor,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${senders.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        // Small Icons + Usernames of Gift Senders below host (clickable to inspect all senders & host data)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .clickable(onClick = onInspect)
                .padding(horizontal = 5.dp, vertical = 4.dp)
                .testTag("pk_senders_strip_$sideKey")
        ) {
            if (senders.isEmpty()) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = "Inspect host and senders",
                    tint = StarGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "0 senders • Tap data",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = Color(0xFFD0C9E8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(senders.take(6), key = { "${side}_${it.userId}" }) { sender ->
                        Surface(
                            color = Color(0x99251745),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(0.7.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(50))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 2.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)
                            ) {
                                UserAvatar(
                                    avatarUrl = sender.avatarUrl,
                                    displayName = sender.displayName,
                                    size = 18.dp,
                                    online = true
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = sender.username.ifBlank { sender.displayName }.take(8),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (senders.size > 6) {
                        item {
                            Surface(
                                color = StarGold.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "+${senders.size - 6}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = StarGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Like / Dislike Pills on each PK side
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val likeSelected = myVote == "LIKE"
            val dislikeSelected = myVote == "DISLIKE"
            Surface(
                color = if (likeSelected) EmeraldLive.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .border(
                        1.dp,
                        if (likeSelected) EmeraldLive else Color.White.copy(alpha = 0.18f),
                        RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onLike)
                    .testTag("pk_${sideKey}_like_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ThumbUp,
                        contentDescription = "Like $hostLabel",
                        tint = if (likeSelected) EmeraldLive else Color(0xFFDCEEE2),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$likesCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Surface(
                color = if (dislikeSelected) CoralPulse.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .border(
                        1.dp,
                        if (dislikeSelected) CoralPulse else Color.White.copy(alpha = 0.18f),
                        RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onDislike)
                    .testTag("pk_${sideKey}_dislike_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ThumbDown,
                        contentDescription = "Dislike $hostLabel",
                        tint = if (dislikeSelected) CoralPulse else Color(0xFFF2D4DC),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$dislikesCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PkSupportersDataSheet(
    room: LiveRoom,
    initialSide: String,
    currentUserId: String,
    activeUsers: List<UserProfile>,
    leftSenders: List<PkGiftSenderSummary>,
    rightSenders: List<PkGiftSenderSummary>,
    onReactSide: (side: String, isLike: Boolean) -> Unit,
    onOpenUserProfile: (UserProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSide by remember(initialSide) {
        mutableStateOf(if (initialSide in listOf("LEFT", "RIGHT")) initialSide else "LEFT")
    }
    val leftHostProfile = remember(activeUsers, room.hostId) {
        activeUsers.firstOrNull { it.userId == room.hostId } ?: UserProfile(
            userId = room.hostId,
            starId = room.hostStarId,
            displayName = room.hostName,
            avatarUrl = room.hostAvatarUrl,
            originalLivePhotoUrl = room.hostCoverPhotoUrl,
            online = true
        )
    }
    val rightChallengerProfile = remember(activeUsers, room.pkOpponentId) {
        activeUsers.firstOrNull { it.userId == room.pkOpponentId } ?: UserProfile(
            userId = room.pkOpponentId,
            displayName = room.pkOpponentName.ifBlank { "Challenger" },
            avatarUrl = room.pkOpponentAvatarUrl,
            online = true
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("pk_supporters_data_sheet")
        ) {
            Text(
                text = "PK Host & Gift Senders Data",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Total Supporters: ${leftSenders.size + rightSenders.size} • Left: ${leftSenders.size} • Right: ${rightSenders.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedSide == "LEFT",
                    onClick = { selectedSide = "LEFT" },
                    label = {
                        Text(
                            "${room.hostName} (${leftSenders.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedSide == "RIGHT",
                    onClick = { selectedSide = "RIGHT" },
                    label = {
                        Text(
                            "${room.pkOpponentName.ifBlank { "Challenger" }} (${rightSenders.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoralPulse,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            val isLeft = selectedSide == "LEFT"
            val hostProfile = if (isLeft) leftHostProfile else rightChallengerProfile
            val sideSenders = if (isLeft) leftSenders else rightSenders
            val sideScore = if (isLeft) room.pkLeftScore else room.pkRightScore
            val sideLikes = if (isLeft) room.pkLeftLikes else room.pkRightLikes
            val sideDislikes = if (isLeft) room.pkLeftDislikes else room.pkRightDislikes
            val myVote = room.pkUserReactions["${currentUserId}_$selectedSide"].orEmpty()

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            UserAvatar(
                                avatarUrl = hostProfile.avatarUrl,
                                displayName = hostProfile.displayName,
                                size = 46.dp,
                                online = hostProfile.online
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = hostProfile.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (hostProfile.hostVerified) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Official Verified Host",
                                            tint = CyanGlow,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = buildString {
                                        if (hostProfile.username.isNotBlank()) append("@${hostProfile.username} • ")
                                        if (hostProfile.starId.isNotBlank()) append("${hostProfile.starId} • ")
                                        append("Lv.${hostProfile.effectiveLevel()}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold
                                )
                                Text(
                                    text = if (isLeft) "Official Room Host (LIVE)" else "PK Challenger",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLeft) EmeraldLive else CoralPulse,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (hostProfile.userId.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onOpenUserProfile(hostProfile)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Profile", fontSize = 11.sp)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = StarGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "PK Coins: $sideScore",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            color = CyanGlow.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Senders: ${sideSenders.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onReactSide(selectedSide, true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (myVote == "LIKE") EmeraldLive else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ThumbUp,
                                contentDescription = "Like",
                                tint = if (myVote == "LIKE") Color.White else EmeraldLive,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Like ($sideLikes)",
                                color = if (myVote == "LIKE") Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { onReactSide(selectedSide, false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (myVote == "DISLIKE") CoralPulse else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ThumbDown,
                                contentDescription = "Dislike",
                                tint = if (myVote == "DISLIKE") Color.White else CoralPulse,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Dislike ($sideDislikes)",
                                color = if (myVote == "DISLIKE") Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Text(
                text = "Gift Senders (${sideSenders.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            if (sideSenders.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No gifts sent to ${hostProfile.displayName} yet during this PK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                ) {
                    items(sideSenders.size, key = { idx -> sideSenders[idx].userId }) { idx ->
                        val sender = sideSenders[idx]
                        val matchedUser = activeUsers.firstOrNull { it.userId == sender.userId } ?: UserProfile(
                            userId = sender.userId,
                            starId = sender.starId,
                            displayName = sender.displayName,
                            username = sender.username,
                            avatarUrl = sender.avatarUrl,
                            online = true
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onDismiss()
                                    onOpenUserProfile(matchedUser)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (idx == 0) StarGold else CyanGlow,
                                        modifier = Modifier.width(26.dp)
                                    )
                                    UserAvatar(
                                        avatarUrl = sender.avatarUrl,
                                        displayName = sender.displayName,
                                        size = 36.dp,
                                        online = true
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = sender.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                if (sender.username.isNotBlank()) append("@${sender.username} • ")
                                                if (sender.starId.isNotBlank()) append("${sender.starId} • ")
                                                append("${sender.giftCount} gift(s)")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${sender.totalCoins} Coins",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StarGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Tap profile",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = CyanGlow
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}


