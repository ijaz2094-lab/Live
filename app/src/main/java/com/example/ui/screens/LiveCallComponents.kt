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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveRoom
import com.example.data.model.UserProfile
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@Composable
fun IncomingCallFloatingBanner(
    ringingCalls: List<LiveAudioCall>,
    onAttendCall: (LiveAudioCall) -> Unit,
    onCutCall: (String) -> Unit,
    onOpenCallManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val first = ringingCalls.firstOrNull()
    AnimatedVisibility(visible = first != null, modifier = modifier) {
        if (first != null) {
            val pulseTransition = rememberInfiniteTransition(label = "ring_pulse")
            val pulseAlpha by pulseTransition.animateFloat(
                initialValue = 1f,
                targetValue = 0.55f,
                animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                label = "ring_alpha"
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xEE18102E),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, EmeraldLive.copy(alpha = pulseAlpha), RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenCallManager)
                    .testTag("incoming_call_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldLive.copy(alpha = 0.2f))
                                .border(1.5.dp, EmeraldLive, CircleShape)
                        ) {
                            UserAvatar(first.callerAvatarUrl, first.callerName, size = 34.dp, online = true)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneInTalk,
                                    contentDescription = null,
                                    tint = EmeraldLive,
                                    modifier = Modifier
                                        .size(13.dp)
                                        .alpha(pulseAlpha)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (ringingCalls.size > 1) {
                                        "${first.callerName} +${ringingCalls.size - 1} Calling"
                                    } else {
                                        "${first.callerName} Calling..."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Tap Attend for live audio or Manage all",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFFD92647),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onCutCall(first.callerId) }
                                .testTag("banner_cut_call_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.CallEnd, contentDescription = "Cut Call", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Cut", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            color = EmeraldLive,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onAttendCall(first) }
                                .testTag("banner_attend_call_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Attend Call", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Attend", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveAudioConferenceStrip(
    room: LiveRoom,
    audioCalls: List<LiveAudioCall>,
    currentUser: UserProfile,
    isHostOrMod: Boolean,
    hostMicMuted: Boolean,
    localMicLevel: Float,
    onToggleHostMic: () -> Unit,
    onSetCallOnAir: (String, Boolean) -> Unit,
    onToggleCallerMic: (String, Boolean) -> Unit,
    onCutCall: (String) -> Unit,
    onOpenCallManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCalls = audioCalls.filter { it.callStatus == "ON_AIR" || it.callStatus == "HOLD" }
    val onAirCount = activeCalls.count { it.callStatus == "ON_AIR" }
    val ringingCount = audioCalls.count { it.callStatus == "RINGING" }

    AnimatedVisibility(visible = activeCalls.isNotEmpty(), modifier = modifier) {
        Surface(
            color = Color(0xBB140C28),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanGlow.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .testTag("live_audio_conference_strip")
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Live Audio Call • $onAirCount On Air (${activeCalls.size} Connected)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isHostOrMod) {
                        Surface(
                            color = ElectricViolet.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenCallManager)
                        ) {
                            Text(
                                text = if (ringingCount > 0) "Manage (+$ringingCount)" else "Manage",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Host audio card
                    item(key = "host_call_card") {
                        val isLocalHost = room.hostId == currentUser.userId
                        val effectiveMuted = if (isLocalHost) hostMicMuted else room.hostMicMuted
                        val waveGlow = if (!effectiveMuted) (0.4f + localMicLevel * 0.6f).coerceIn(0.4f, 1f) else 0f
                        Surface(
                            color = Color(0xCC221542),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(92.dp)
                                .border(
                                    1.5.dp,
                                    if (!effectiveMuted) StarGold.copy(alpha = waveGlow) else Color.White.copy(alpha = 0.2f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = isLocalHost, onClick = onToggleHostMic)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Box {
                                    UserAvatar(room.hostAvatarUrl, room.hostName, size = 32.dp, online = true)
                                    Icon(
                                        imageVector = if (effectiveMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                        contentDescription = "Host Mic",
                                        tint = if (effectiveMuted) CoralPulse else EmeraldLive,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                            .padding(1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = room.hostName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (effectiveMuted) "HOST • MUTED" else "HOST • LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Multi-user connected callers (1, 2, 3, 4... unlimited!)
                    itemsIndexed(activeCalls, key = { _, call -> call.callerId }) { index, call ->
                        val isOnAir = call.callStatus == "ON_AIR"
                        val isSelf = call.callerId == currentUser.userId
                        val canControl = isHostOrMod || isSelf
                        val borderColor = when {
                            isOnAir && !call.micMuted -> EmeraldLive
                            isOnAir -> StarGold
                            else -> Color(0xFFFFA726)
                        }
                        Surface(
                            color = Color(0xCC1B1235),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(114.dp)
                                .border(1.5.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                                .testTag("audio_caller_card_${call.callerId}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanGlow,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Surface(
                                        color = if (isOnAir) EmeraldLive.copy(alpha = 0.25f) else Color(0x44FFA726),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (isOnAir) "ON AIR" else "HOLD",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOnAir) EmeraldLive else Color(0xFFFFCC80),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Box {
                                    UserAvatar(call.callerAvatarUrl, call.callerName, size = 30.dp, online = true)
                                    Icon(
                                        imageVector = if (call.micMuted || !isOnAir) Icons.Filled.MicOff else Icons.Filled.Mic,
                                        contentDescription = "Caller mic",
                                        tint = if (call.micMuted || !isOnAir) CoralPulse else EmeraldLive,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                            .padding(1.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = call.callerName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (canControl) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isHostOrMod) {
                                            Surface(
                                                color = if (isOnAir) Color(0x55FFA726) else EmeraldLive,
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable { onSetCallOnAir(call.callerId, !isOnAir) }
                                            ) {
                                                Text(
                                                    text = if (isOnAir) "Off" else "On",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = Color.White.copy(alpha = 0.14f),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .clickable { onToggleCallerMic(call.callerId, !call.micMuted) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (call.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                                    contentDescription = "Toggle Mic",
                                                    tint = if (call.micMuted) CoralPulse else Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = Color(0xFFD92647),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .clickable { onCutCall(call.callerId) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.CallEnd,
                                                    contentDescription = "Cut Call",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ViewerAudioCallBar(
    myCall: LiveAudioCall?,
    onAirCount: Int,
    speakerEnabled: Boolean,
    onRequestCall: () -> Unit,
    onToggleSelfMic: (Boolean) -> Unit,
    onToggleSpeaker: () -> Unit,
    onHangUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = myCall?.callStatus ?: "ENDED"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        when (status) {
            "RINGING" -> {
                Surface(
                    color = Color(0xCC5A3500),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, StarGold, RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Calling Host...", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onHangUp,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD92647)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("viewer_cancel_call_button")
                ) {
                    Icon(Icons.Filled.CallEnd, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Cut", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            "ON_AIR", "HOLD" -> {
                val isOnAir = status == "ON_AIR"
                val muted = myCall?.micMuted == true
                Surface(
                    color = if (isOnAir) EmeraldLive.copy(alpha = 0.25f) else Color(0xAA4D3000),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, if (isOnAir) EmeraldLive else StarGold, RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = if (isOnAir) EmeraldLive else StarGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isOnAir) "Live Call ($onAirCount)" else "On Hold",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = if (muted) CoralPulse else EmeraldLive,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onToggleSelfMic(!muted) }
                        .testTag("viewer_call_mic_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Mute my call",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    color = if (speakerEnabled) ElectricViolet else Color.Black.copy(alpha = 0.6f),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSpeaker)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speaker",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    color = Color(0xFFD92647),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onHangUp)
                        .testTag("viewer_hangup_call_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.CallEnd, contentDescription = "Cut Call", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
            else -> {
                Button(
                    onClick = onRequestCall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLive
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("request_audio_call_button")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (onAirCount > 0) "Audio Call ($onAirCount)" else "Audio Call",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveCallManagerSheet(
    audioCalls: List<LiveAudioCall>,
    isHost: Boolean,
    hostMicMuted: Boolean,
    speakerEnabled: Boolean,
    onToggleHostMic: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onAttendCall: (LiveAudioCall) -> Unit,
    onAttendAll: () -> Unit,
    onSetCallOnAir: (String, Boolean) -> Unit,
    onToggleCallerMic: (String, Boolean) -> Unit,
    onCutCall: (String) -> Unit,
    onCutAllCalls: () -> Unit,
    onDismiss: () -> Unit
) {
    val ringingCalls = audioCalls.filter { it.callStatus == "RINGING" }
    val connectedCalls = audioCalls.filter { it.callStatus == "ON_AIR" || it.callStatus == "HOLD" }
    val onAirCount = connectedCalls.count { it.callStatus == "ON_AIR" }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Live Multi-User Audio Calls", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${ringingCalls.size} Ringing • $onAirCount On Air • ${connectedCalls.size - onAirCount} On Hold",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = ElectricViolet.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.People, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${connectedCalls.size} Live", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Host Audio Controls Bar
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (isHost) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (hostMicMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                contentDescription = null,
                                tint = if (hostMicMuted) CoralPulse else EmeraldLive
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Host Mic", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = !hostMicMuted,
                                onCheckedChange = { onToggleHostMic() },
                                colors = SwitchDefaults.colors(checkedThumbColor = EmeraldLive)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (speakerEnabled) CyanGlow else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Speaker", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = speakerEnabled,
                            onCheckedChange = { onToggleSpeaker() }
                        )
                    }
                }
            }

            // Bulk Call Controls
            if (ringingCalls.isNotEmpty() || connectedCalls.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (ringingCalls.isNotEmpty()) {
                        Button(
                            onClick = onAttendAll,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("attend_all_calls_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Attend All (${ringingCalls.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (ringingCalls.isNotEmpty() || connectedCalls.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onCutAllCalls,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cut_all_calls_button")
                        ) {
                            Icon(Icons.Filled.CallEnd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cut All", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (ringingCalls.isEmpty() && connectedCalls.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Icon(Icons.Filled.PhoneInTalk, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Active Calls Right Now", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Multiple viewers (1, 2, 3, 4+) can tap Audio Call to call you while you stream. Attend, turn On/Off, or Cut any caller here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    if (ringingCalls.isNotEmpty()) {
                        item(key = "header_ringing") {
                            Text(
                                text = "Incoming Calls (${ringingCalls.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldLive,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        itemsIndexed(ringingCalls, key = { _, c -> "ring_${c.callerId}" }) { index, call ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        UserAvatar(call.callerAvatarUrl, call.callerName, size = 40.dp, online = true)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("#${index + 1} ${call.callerName}", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Calling Host • ${call.callerStarId}", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        IconButton(onClick = { onCutCall(call.callerId) }) {
                                            Icon(Icons.Filled.CallEnd, contentDescription = "Cut", tint = CoralPulse)
                                        }
                                        Button(
                                            onClick = { onAttendCall(call) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Attend", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (connectedCalls.isNotEmpty()) {
                        item(key = "header_connected") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Connected Callers (${connectedCalls.size}) — User-to-User Audio",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyanGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        itemsIndexed(connectedCalls, key = { _, c -> "conn_${c.callerId}" }) { index, call ->
                            val isOnAir = call.callStatus == "ON_AIR"
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        UserAvatar(call.callerAvatarUrl, call.callerName, size = 40.dp, online = true)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Caller #${index + 1}: ${call.callerName}",
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isOnAir) {
                                                    if (call.micMuted) "ON AIR (Mic Muted)" else "ON AIR • Talking Live"
                                                } else {
                                                    "OFF / ON HOLD"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isOnAir) EmeraldLive else Color(0xFFFFA726)
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        // On / Off toggle for host
                                        Button(
                                            onClick = { onSetCallOnAir(call.callerId, !isOnAir) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isOnAir) Color(0xFFFF9800) else EmeraldLive
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isOnAir) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(if (isOnAir) "Off" else "On", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(onClick = { onToggleCallerMic(call.callerId, !call.micMuted) }) {
                                            Icon(
                                                imageVector = if (call.micMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                                contentDescription = "Mute Mic",
                                                tint = if (call.micMuted) CoralPulse else EmeraldLive
                                            )
                                        }
                                        IconButton(onClick = { onCutCall(call.callerId) }) {
                                            Icon(Icons.Filled.CallEnd, contentDescription = "Cut Call", tint = CoralPulse)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
