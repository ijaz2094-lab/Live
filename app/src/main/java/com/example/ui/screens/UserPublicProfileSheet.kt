package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.LiveRoom
import com.example.data.model.UserProfile
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserPublicProfileSheet(
    profile: UserProfile,
    currentUserId: String,
    liveRooms: List<LiveRoom> = emptyList(),
    isFollowing: Boolean = false,
    onToggleFollow: (() -> Unit)? = null,
    onWatchLive: ((String) -> Unit)? = null,
    onMessage: ((UserProfile) -> Unit)? = null,
    onReport: ((UserProfile) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val activeLiveRoom = remember(liveRooms, profile.userId) {
        liveRooms.firstOrNull { it.hostId == profile.userId && it.status == "LIVE" }
    }
    val isLiveNow = activeLiveRoom != null
    val isSelf = profile.userId == currentUserId
    var zoomedImageUrl by remember { mutableStateOf<String?>(null) }

    val statusText = when {
        isLiveNow -> "LIVE NOW"
        profile.online -> "ONLINE"
        else -> "OFFLINE"
    }
    val statusColor = when {
        isLiveNow -> CoralPulse
        profile.online -> EmeraldLive
        else -> Color(0xFF7B7590)
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("user_public_profile_sheet")
        ) {
            // Header Banner Card with Main Profile Photo & Live/Offline Indicator
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1230)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isLiveNow) CoralPulse.copy(alpha = 0.65f) else StarGold.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF311B5C), Color(0xFF181129))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = statusColor.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(1.dp, statusColor, RoundedCornerShape(50))
                                    .testTag("public_profile_status_badge")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isLiveNow) "LIVE • ${activeLiveRoom?.viewerCount ?: 0} watching" else statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Surface(
                                color = ElectricViolet.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Lv. ${profile.effectiveLevel()} • ${profile.role}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanGlow,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .clickable(enabled = profile.avatarUrl.isNotBlank()) {
                                    zoomedImageUrl = profile.avatarUrl
                                }
                        ) {
                            UserAvatar(
                                avatarUrl = profile.avatarUrl,
                                displayName = profile.displayName.ifBlank { "Live Star" },
                                size = 84.dp,
                                online = isLiveNow || profile.online
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.displayName.ifBlank { "Live Star Creator" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (profile.hostVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified Host",
                                    tint = CyanGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        val metaParts = buildList {
                            if (profile.username.isNotBlank()) add("@${profile.username}")
                            if (profile.starId.isNotBlank()) add("ID: ${profile.starId}")
                            when {
                                profile.gender.equals("FEMALE", ignoreCase = true) -> add("Woman")
                                profile.gender.equals("MALE", ignoreCase = true) -> add("Man")
                            }
                        }
                        if (metaParts.isNotEmpty()) {
                            Text(
                                text = metaParts.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanGlow
                            )
                        }

                        if (profile.hostCityCountry.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFD5CEF0),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = profile.hostCityCountry,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFD5CEF0)
                                )
                            }
                        }

                        if (profile.bio.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Verification Status Pills (Public booleans only - no PII)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PublicBadgePill("Host Verified", profile.hostVerified, StarGold)
                            PublicBadgePill("Face Verified", profile.faceVerified, EmeraldLive)
                            PublicBadgePill("Phone Verified", profile.hostPhoneVerified, CyanGlow)
                        }
                    }
                }
            }

            // Watch Live Stream CTA if Host is currently LIVE
            if (isLiveNow && activeLiveRoom != null && onWatchLive != null) {
                Button(
                    onClick = {
                        onDismiss()
                        onWatchLive(activeLiveRoom.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("public_profile_watch_live_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Watch LIVE: ${activeLiveRoom.title}",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Complete Public Stats Row
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PublicProfileStat("Followers", "${profile.followersCount}")
                        PublicProfileStat("Following", "${profile.followingCount}")
                        PublicProfileStat("Earned Coins", "${profile.diamonds}", StarGold)
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PublicProfileStat("Wallet Coins", "${profile.coins}", CyanGlow)
                        PublicProfileStat("Gifts Rx", "${profile.totalGiftsReceived}")
                        PublicProfileStat("Gifts Sent", "${profile.totalGiftsSent}")
                    }
                }
            }

            // Original Live Photo (if verified)
            if (profile.originalLivePhotoUrl.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { zoomedImageUrl = profile.originalLivePhotoUrl }
                            .padding(12.dp)
                    ) {
                        AsyncImage(
                            model = profile.originalLivePhotoUrl,
                            contentDescription = "Original Live Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Original Live Cover Photo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap to view full screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Host Photo Gallery (Up to 6 Pictures)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Host Photos (${profile.galleryPhotos.size}/6)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (profile.galleryPhotos.isEmpty()) {
                        Text(
                            text = "No extra gallery photos uploaded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val rows = profile.galleryPhotos.take(6).chunked(3)
                        rows.forEach { rowPhotos ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowPhotos.forEachIndexed { idx, photoUrl ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, StarGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable { zoomedImageUrl = photoUrl }
                                            .testTag("public_gallery_photo_$idx")
                                    ) {
                                        AsyncImage(
                                            model = photoUrl,
                                            contentDescription = "Host photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                repeat(3 - rowPhotos.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Follow / Message / Report Action Buttons
            if (!isSelf) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (onToggleFollow != null) {
                        Button(
                            onClick = onToggleFollow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) MaterialTheme.colorScheme.secondaryContainer else CoralPulse,
                                contentColor = if (isFollowing) MaterialTheme.colorScheme.onSecondaryContainer else Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("public_profile_follow_button")
                        ) {
                            Icon(
                                imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFollowing) "Following" else "Follow", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (onMessage != null) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onMessage(profile)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("public_profile_message_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Message", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (onReport != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onReport(profile)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("public_profile_report_button")
                    ) {
                        Icon(Icons.Filled.Flag, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Report User", color = CoralPulse)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (zoomedImageUrl != null) {
        Dialog(
            onDismissRequest = { zoomedImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .clickable { zoomedImageUrl = null }
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = zoomedImageUrl,
                    contentDescription = "Full screen host photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
                IconButton(
                    onClick = { zoomedImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close photo", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun PublicBadgePill(label: String, active: Boolean, color: Color) {
    Surface(
        color = if (active) color.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(
            1.dp,
            if (active) color.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.15f),
            RoundedCornerShape(50)
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (active) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) color else Color(0xFFA7A0BC),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PublicProfileStat(
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
