package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.UserPrivateInfo
import com.example.data.model.UserProfile
import com.example.data.model.findShopItemById
import com.example.data.preferences.BetaOptionsState
import com.example.ui.components.UserAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.localization.StringsI18n
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import java.io.File

private fun copyPickedImageToAppStorage(context: Context, uri: Uri, prefix: String): String {
    return runCatching {
        val dir = File(context.filesDir, "profile_photos").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        Uri.fromFile(file).toString()
    }.getOrElse { uri.toString().take(480) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    privateInfo: UserPrivateInfo?,
    isAdmin: Boolean,
    liveRooms: List<LiveRoom> = emptyList(),
    platformSettings: PlatformSettings = PlatformSettings(),
    todayKey: String = "",
    betaOptions: BetaOptionsState = BetaOptionsState(),
    onSavePayoutAccount: (
        method: String,
        account: String,
        title: String,
        bankName: String,
        contactPhone: String,
        onSaved: () -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    onGoToWithdraw: () -> Unit = {},
    onToggleBetaPip: (Boolean) -> Unit = {},
    onToggleBetaAutoPip: (Boolean) -> Unit = {},
    onUpdateProfile: (displayName: String, bio: String, avatarUrl: String) -> Unit,
    onUpdateGalleryPhotos: (List<String>) -> Unit = {},
    onUpdatePreferences: (language: String, darkMode: Boolean) -> Unit,
    onToggleOnline: (Boolean) -> Unit,
    onOpenHostVerification: () -> Unit = {},
    onOpenRewards: (String) -> Unit = {},
    onOpenGames: () -> Unit = {},
    onOpenShop: () -> Unit = {},
    onOpenRoom: (String) -> Unit = {},
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showPayoutDialog by remember { mutableStateOf(false) }
    var payoutDialogMethod by remember { mutableStateOf("JazzCash") }
    var showPublicPreviewSheet by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPipDialog by remember { mutableStateOf(false) }
    var activeGallerySlot by remember { mutableIntStateOf(-1) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyPickedImageToAppStorage(context, uri, "avatar")
            onUpdateProfile(currentUser.displayName, currentUser.bio, savedPath)
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && activeGallerySlot in 0..5) {
            val savedPath = copyPickedImageToAppStorage(context, uri, "gallery_$activeGallerySlot")
            val updated = currentUser.galleryPhotos.take(6).toMutableList()
            if (activeGallerySlot < updated.size) {
                updated[activeGallerySlot] = savedPath
            } else {
                updated.add(savedPath)
            }
            onUpdateGalleryPhotos(updated.take(6))
        }
        activeGallerySlot = -1
    }

    val eligibility = remember(currentUser) { currentUser.evaluateLiveEligibility() }
    val savedPayoutCount = listOf("JazzCash", "EasyPaisa", "Bank Account", "Binance USDT")
        .count { privateInfo?.hasSavedMethod(it) == true }
    val isPayoutSaved = privateInfo?.hasAnySavedPayout() == true
    val gallery = currentUser.galleryPhotos.take(6)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.profile, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = { showPublicPreviewSheet = true },
                        modifier = Modifier.testTag("preview_public_profile_button")
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = "Preview Full Public Profile", tint = CyanGlow)
                    }
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Compact Profile Identity Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                            ) {
                                UserAvatar(
                                    avatarUrl = currentUser.avatarUrl,
                                    displayName = currentUser.displayName,
                                    size = 56.dp,
                                    online = currentUser.online,
                                    frameId = currentUser.equippedFrameId
                                )
                                Surface(
                                    color = ElectricViolet,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(20.dp)
                                        .border(1.dp, Color.White, CircleShape)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoCamera,
                                            contentDescription = "Change Profile Photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = currentUser.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (currentUser.username.isNotBlank()) {
                                        Text(
                                            text = "@${currentUser.username}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanGlow,
                                            maxLines = 1
                                        )
                                    }
                                }
                                val genderTag = when (currentUser.gender.uppercase()) {
                                    "FEMALE" -> " • Woman"
                                    "MALE" -> " • Man"
                                    else -> ""
                                }
                                Text(
                                    text = "ID: ${currentUser.starId} • Lv. ${currentUser.effectiveLevel()}$genderTag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentUser.bio.ifBlank { "Tap edit icon to set bio" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                findShopItemById(currentUser.equippedRideId)?.let { ride ->
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Surface(
                                        color = StarGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable(onClick = onOpenShop)
                                    ) {
                                        Text(
                                            text = "VIP Ride: ${ride.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StarGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                                .padding(vertical = 6.dp)
                        ) {
                            ProfileStatColumn("${currentUser.followersCount}", strings.followers)
                            ProfileStatColumn("${currentUser.followingCount}", strings.following)
                            ProfileStatColumn("${currentUser.coins}", strings.coins)
                            ProfileStatColumn("${currentUser.diamonds}", strings.diamonds)
                        }
                    }
                }
            }

            // 2. Compact Small-Icon 6-Photo Upload Strip
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_gallery_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Photos (${gallery.size}/6)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Tap small icons to upload",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            (0..5).forEach { slotIndex ->
                                val photoUrl = gallery.getOrNull(slotIndex).orEmpty()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF1D1530))
                                        .border(
                                            1.dp,
                                            if (photoUrl.isNotBlank()) CyanGlow.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            activeGallerySlot = slotIndex
                                            galleryPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("gallery_slot_$slotIndex")
                                ) {
                                    if (photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = photoUrl,
                                            contentDescription = "Host photo ${slotIndex + 1}",
                                            contentScale = ContentScale.Crop,
                                            alignment = Alignment.TopCenter,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            color = Color(0xCC000000),
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .size(16.dp)
                                                .clickable {
                                                    val updated = gallery.toMutableList()
                                                    if (slotIndex < updated.size) {
                                                        updated.removeAt(slotIndex)
                                                        onUpdateGalleryPhotos(updated)
                                                    }
                                                }
                                                .testTag("gallery_remove_$slotIndex")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Remove photo ${slotIndex + 1}",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AddPhotoAlternate,
                                                contentDescription = "Upload photo ${slotIndex + 1}",
                                                tint = StarGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${slotIndex + 1}",
                                                fontSize = 9.sp,
                                                color = Color(0xFFD8D0F2),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2.5 Embedded Host Reward & $25 Refer Bar
            item {
                val reqMins = platformSettings.rewardRequiredMinutes.coerceAtLeast(1L)
                val todayLiveMins = if (todayKey.isNotBlank()) currentUser.effectiveDailyLiveMinutes(todayKey) else 0L
                val todayPartyMins = if (todayKey.isNotBlank()) currentUser.effectiveDailyPartyMinutes(todayKey) else 0L
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenRewards("Regular") }
                        .testTag("profile_reward_bar_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF33185B), Color(0xFF6228B3))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.EmojiEvents,
                                            contentDescription = "Host Reward Center",
                                            tint = StarGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Host Reward Bar",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Live +${platformSettings.liveHourlyRewardCoins}/h • Party +${platformSettings.partyHourlyRewardCoins}/h",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE9DBFF)
                                    )
                                }
                            }

                            Surface(
                                color = StarGold,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenRewards("Refer") }
                                    .testTag("profile_refer_25_pill")
                            ) {
                                Text(
                                    text = "Refer $${platformSettings.referralBonusUsd.toInt()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF281900),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Live ${todayLiveMins.coerceAtMost(reqMins)}/${reqMins}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Party ${todayPartyMins.coerceAtMost(reqMins)}/${reqMins}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${platformSettings.referralRequiredMonths}m Live = $${platformSettings.referralBonusUsd.toInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarGold,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Compact Small-Icon Menu Grid (4x3 Quick Action Icons)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompactProfileIconTile(
                                icon = when {
                                    eligibility.canGoLiveNow -> Icons.Filled.VerifiedUser
                                    eligibility.isGenderSelected && !eligibility.isLevelUnlocked -> Icons.Filled.Lock
                                    else -> Icons.Filled.Face
                                },
                                label = "Verify",
                                status = when {
                                    eligibility.canGoLiveNow -> "Ready"
                                    eligibility.isFullyVerified && !eligibility.isLevelUnlocked -> "Lv.${eligibility.effectiveLevel}/5"
                                    else -> "Need"
                                },
                                tint = if (eligibility.canGoLiveNow) EmeraldLive else StarGold,
                                testTag = "open_host_verification_button",
                                onClick = onOpenHostVerification,
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = if (isPayoutSaved) Icons.Filled.CheckCircle else Icons.Filled.AccountBalanceWallet,
                                label = "Payout",
                                status = if (savedPayoutCount > 0) "$savedPayoutCount/4 Saved" else "Add",
                                tint = if (isPayoutSaved) EmeraldLive else CoralPulse,
                                testTag = "open_payout_verification_button",
                                onClick = {
                                    payoutDialogMethod = privateInfo?.payoutMethod
                                        ?.takeIf { it in listOf("JazzCash", "EasyPaisa", "Bank Account", "Binance USDT") }
                                        ?: "JazzCash"
                                    showPayoutDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.AccountBalance,
                                label = "Withdraw",
                                status = "Cash",
                                tint = CyanGlow,
                                testTag = "profile_go_withdraw_button",
                                onClick = onGoToWithdraw,
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = if (currentUser.online) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
                                label = "Status",
                                status = if (currentUser.online) strings.online else strings.offline,
                                tint = if (currentUser.online) EmeraldLive else Color(0xFF9E96B8),
                                testTag = "online_status_switch",
                                onClick = { onToggleOnline(!currentUser.online) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompactProfileIconTile(
                                icon = if (currentUser.darkModeEnabled) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                label = "Theme",
                                status = if (currentUser.darkModeEnabled) "Dark" else "Light",
                                tint = StarGold,
                                testTag = "dark_mode_switch",
                                onClick = {
                                    onUpdatePreferences(currentUser.preferredLanguage, !currentUser.darkModeEnabled)
                                },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.Language,
                                label = "Language",
                                status = currentUser.preferredLanguage.uppercase(),
                                tint = CyanGlow,
                                testTag = "profile_language_button",
                                onClick = { showLanguageDialog = true },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.PictureInPictureAlt,
                                label = "PiP",
                                status = if (betaOptions.pipEnabled) "On" else "Off",
                                tint = if (betaOptions.pipEnabled) EmeraldLive else Color(0xFF9E96B8),
                                testTag = "profile_pip_button",
                                onClick = { showPipDialog = true },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = if (isAdmin) Icons.Filled.AdminPanelSettings else Icons.AutoMirrored.Filled.Logout,
                                label = if (isAdmin) "Admin" else strings.signOut,
                                status = if (isAdmin) "Open" else "Exit",
                                tint = if (isAdmin) StarGold else CoralPulse,
                                testTag = if (isAdmin) "open_admin_panel_card" else "sign_out_button",
                                onClick = if (isAdmin) onOpenAdminPanel else onSignOut,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompactProfileIconTile(
                                icon = Icons.Filled.EmojiEvents,
                                label = "Rewards",
                                status = "+${platformSettings.liveHourlyRewardCoins}/h",
                                tint = StarGold,
                                testTag = "profile_rewards_tile",
                                onClick = { onOpenRewards("Regular") },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.Games,
                                label = "Games",
                                status = "5 Games",
                                tint = CyanGlow,
                                testTag = "profile_games_tile",
                                onClick = onOpenGames,
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.CardGiftcard,
                                label = "Refer $${platformSettings.referralBonusUsd.toInt()}",
                                status = "${platformSettings.referralRequiredMonths}m Live",
                                tint = EmeraldLive,
                                testTag = "profile_refer_tile",
                                onClick = { onOpenRewards("Refer") },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.AccountBalanceWallet,
                                label = "Party Pay",
                                status = "+${platformSettings.partyHourlyRewardCoins}/h",
                                tint = ElectricViolet,
                                testTag = "profile_activity_tile",
                                onClick = { onOpenRewards("Activity") },
                                modifier = Modifier.weight(1f)
                            )

                            CompactProfileIconTile(
                                icon = Icons.Filled.Storefront,
                                label = "Shop Now",
                                status = "Rides",
                                tint = StarGold,
                                testTag = "profile_shop_tile",
                                onClick = onOpenShop,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 4 Separate Withdrawal Account Rows (JazzCash, EasyPaisa, Bank Account, Binance USDT)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_payout_card")
                        ) {
                            Text(
                                text = "Withdrawal Accounts (Separate)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CyanGlow
                            )
                            val methodsSummary = listOf(
                                Triple(
                                    "JazzCash",
                                    privateInfo?.resolvedJazzCashNumber().orEmpty(),
                                    privateInfo?.resolvedJazzCashName().orEmpty()
                                ),
                                Triple(
                                    "EasyPaisa",
                                    privateInfo?.resolvedEasyPaisaNumber().orEmpty(),
                                    privateInfo?.resolvedEasyPaisaName().orEmpty()
                                ),
                                Triple(
                                    "Bank Account",
                                    listOf(
                                        privateInfo?.resolvedBankName().orEmpty(),
                                        privateInfo?.resolvedBankAccountNumber().orEmpty()
                                    ).filter { it.isNotBlank() }.joinToString(" • "),
                                    privateInfo?.resolvedBankAccountName().orEmpty()
                                ),
                                Triple(
                                    "Binance USDT",
                                    privateInfo?.resolvedBinanceUsdtAddress().orEmpty().let { addr ->
                                        if (addr.isBlank()) "" else "${privateInfo?.resolvedBinanceUsdtNetwork().orEmpty()}: $addr"
                                    },
                                    privateInfo?.resolvedBinanceUsdtName().orEmpty()
                                )
                            )
                            methodsSummary.forEach { (methodName, accountInfo, holderName) ->
                                val isConfigured = privateInfo?.hasSavedMethod(methodName) == true
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                                        .clickable {
                                            payoutDialogMethod = methodName
                                            showPayoutDialog = true
                                        }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("profile_payout_row_${methodName.lowercase().replace(" ", "_")}")
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Icon(
                                                imageVector = if (isConfigured) Icons.Filled.CheckCircle else Icons.Filled.AccountBalanceWallet,
                                                contentDescription = methodName,
                                                tint = if (isConfigured) EmeraldLive else StarGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = methodName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = if (isConfigured) {
                                                listOf(accountInfo, holderName).filter { it.isNotBlank() }.joinToString(" • ")
                                            } else {
                                                "Tap to add your $methodName details"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isConfigured) CyanGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = if (isConfigured) "Edit" else "Add",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isConfigured) StarGold else EmeraldLive,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isAdmin) {
                item {
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.signOut, color = CoralPulse, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(strings.language, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StringsI18n.supportedLanguages.forEach { (code, label) ->
                        val selected = currentUser.preferredLanguage == code
                        Surface(
                            color = if (selected) ElectricViolet.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdatePreferences(code, currentUser.darkModeEnabled)
                                    showLanguageDialog = false
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                                if (selected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    if (showPipDialog) {
        AlertDialog(
            onDismissRequest = { showPipDialog = false },
            title = { Text("Stream Display (PiP)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Picture-in-Picture (PiP)", fontWeight = FontWeight.SemiBold)
                            Text("Floating mini window", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = betaOptions.pipEnabled,
                            onCheckedChange = onToggleBetaPip,
                            modifier = Modifier.testTag("beta_pip_switch")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Enter PiP", fontWeight = FontWeight.SemiBold)
                            Text("Auto open on minimize", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = betaOptions.autoPipEnabled && betaOptions.pipEnabled,
                            enabled = betaOptions.pipEnabled,
                            onCheckedChange = onToggleBetaAutoPip,
                            modifier = Modifier.testTag("beta_auto_pip_switch")
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPipDialog = false }) { Text("Done") }
            }
        )
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(currentUser.displayName) }
        var bio by remember { mutableStateOf(currentUser.bio) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") })
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, bio, currentUser.avatarUrl)
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPayoutDialog) {
        val payoutMethods = listOf("JazzCash", "EasyPaisa", "Bank Account", "Binance USDT")
        val quickBanks = listOf("HBL", "Meezan Bank", "UBL", "MCB", "Bank Alfalah", "Allied Bank", "SadaPay", "NayaPay")
        val usdtNetworks = listOf("TRC20", "BEP20", "ERC20", "Binance Pay ID")

        fun initialBankOrNetworkFor(method: String): String = when (method) {
            "Bank Account" -> privateInfo?.resolvedBankName().orEmpty()
            "Binance USDT" -> privateInfo?.resolvedBinanceUsdtNetwork()?.ifBlank { "TRC20" } ?: "TRC20"
            else -> ""
        }

        fun initialTitleFor(method: String): String = when (method) {
            "JazzCash" -> privateInfo?.resolvedJazzCashName().orEmpty()
            "EasyPaisa" -> privateInfo?.resolvedEasyPaisaName().orEmpty()
            "Bank Account" -> privateInfo?.resolvedBankAccountName().orEmpty()
            "Binance USDT" -> privateInfo?.resolvedBinanceUsdtName().orEmpty()
            else -> ""
        }.ifBlank { currentUser.displayName }

        fun initialAccountFor(method: String): String = when (method) {
            "JazzCash" -> privateInfo?.resolvedJazzCashNumber().orEmpty()
            "EasyPaisa" -> privateInfo?.resolvedEasyPaisaNumber().orEmpty()
            "Bank Account" -> privateInfo?.resolvedBankAccountNumber().orEmpty()
            "Binance USDT" -> privateInfo?.resolvedBinanceUsdtAddress().orEmpty()
            else -> ""
        }

        var selectedMethod by remember(showPayoutDialog, payoutDialogMethod) {
            mutableStateOf(if (payoutDialogMethod in payoutMethods) payoutDialogMethod else "JazzCash")
        }
        var bankNameInput by remember(showPayoutDialog, payoutDialogMethod) {
            mutableStateOf(initialBankOrNetworkFor(selectedMethod))
        }
        var accountTitleInput by remember(showPayoutDialog, payoutDialogMethod) {
            mutableStateOf(initialTitleFor(selectedMethod))
        }
        var accountNumberInput by remember(showPayoutDialog, payoutDialogMethod) {
            mutableStateOf(initialAccountFor(selectedMethod))
        }
        var phoneInput by remember(showPayoutDialog) { mutableStateOf(privateInfo?.verifiedPhoneNumber.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showPayoutDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = CyanGlow)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save $selectedMethod Account", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Select Payment Account Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(payoutMethods) { method ->
                            FilterChip(
                                selected = selectedMethod == method,
                                onClick = {
                                    selectedMethod = method
                                    bankNameInput = initialBankOrNetworkFor(method)
                                    accountTitleInput = initialTitleFor(method)
                                    accountNumberInput = initialAccountFor(method)
                                },
                                label = {
                                    val saved = privateInfo?.hasSavedMethod(method) == true
                                    Text(if (saved) "$method ✓" else method)
                                },
                                modifier = Modifier.testTag("payout_method_chip_$method")
                            )
                        }
                    }

                    if (selectedMethod == "Bank Account") {
                        Text("Quick Select Bank", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickBanks) { bank ->
                                FilterChip(
                                    selected = bankNameInput.equals(bank, ignoreCase = true),
                                    onClick = { bankNameInput = bank },
                                    label = { Text(bank) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = bankNameInput,
                            onValueChange = { bankNameInput = it },
                            label = { Text("Bank Name") },
                            placeholder = { Text("e.g. HBL, Meezan Bank, UBL") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payout_bank_name_input")
                        )
                    } else if (selectedMethod == "Binance USDT") {
                        Text("Select USDT Network / Pay ID", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(usdtNetworks) { network ->
                                FilterChip(
                                    selected = bankNameInput.equals(network, ignoreCase = true),
                                    onClick = { bankNameInput = network },
                                    label = { Text(network) },
                                    modifier = Modifier.testTag("payout_usdt_network_$network")
                                )
                            }
                        }
                        OutlinedTextField(
                            value = bankNameInput,
                            onValueChange = { bankNameInput = it.take(30) },
                            label = { Text("USDT Network") },
                            placeholder = { Text("TRC20 / BEP20 / Binance Pay ID") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("payout_usdt_network_input")
                        )
                    }

                    OutlinedTextField(
                        value = accountTitleInput,
                        onValueChange = { accountTitleInput = it },
                        label = {
                            Text(
                                when (selectedMethod) {
                                    "JazzCash" -> "JazzCash Account Name"
                                    "EasyPaisa" -> "EasyPaisa Account Name"
                                    "Binance USDT" -> "Binance Holder Name / Nickname"
                                    else -> "Bank Account Holder Name"
                                }
                            )
                        },
                        placeholder = { Text("Full name on $selectedMethod account") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payout_account_title_input")
                    )

                    OutlinedTextField(
                        value = accountNumberInput,
                        onValueChange = { accountNumberInput = it.take(120) },
                        label = {
                            Text(
                                when (selectedMethod) {
                                    "JazzCash" -> "JazzCash Mobile Number"
                                    "EasyPaisa" -> "EasyPaisa Mobile Number"
                                    "Binance USDT" -> "Binance USDT Address or Pay ID"
                                    else -> "Bank Account Number or IBAN"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                when (selectedMethod) {
                                    "Bank Account" -> "PK36XXXX..."
                                    "Binance USDT" -> "T... (TRC20) / 0x... / Pay ID"
                                    else -> "03XXXXXXXXX"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (selectedMethod == "Bank Account" || selectedMethod == "Binance USDT") {
                                KeyboardType.Text
                            } else {
                                KeyboardType.Phone
                            }
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payout_account_number_input")
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it.take(24) },
                        label = { Text("Contact Phone (Optional)") },
                        placeholder = { Text("03XXXXXXXXX") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payout_phone_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePayoutAccount(
                            selectedMethod,
                            accountNumberInput,
                            accountTitleInput,
                            bankNameInput,
                            phoneInput
                        ) {
                            showPayoutDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                    modifier = Modifier.testTag("save_payout_account_button")
                ) {
                    Text("Save $selectedMethod", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPayoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPublicPreviewSheet) {
        UserPublicProfileSheet(
            profile = currentUser,
            currentUserId = currentUser.userId,
            liveRooms = liveRooms,
            isFollowing = false,
            onWatchLive = { roomId ->
                showPublicPreviewSheet = false
                onOpenRoom(roomId)
            },
            onDismiss = { showPublicPreviewSheet = false }
        )
    }
}

@Composable
private fun CompactProfileIconTile(
    icon: ImageVector,
    label: String,
    status: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
