package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AUDIO_ROOM_PRESETS
import com.example.data.model.AppNotification
import com.example.data.model.AudioRoomPreset
import com.example.data.model.LiveRoom
import com.example.data.model.PromoBanner
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.resolvedCrownSeats
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.UserAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDiscoveryScreen(
    strings: AppStrings,
    currentUser: UserProfile?,
    roomsState: UiState<List<LiveRoom>>,
    banners: List<PromoBanner>,
    notifications: List<AppNotification>,
    activeUsers: List<UserProfile> = emptyList(),
    followingIds: Set<String> = emptySet(),
    isRefreshing: Boolean = false,
    onReloadFeed: () -> Unit = {},
    onOpenRoom: (String) -> Unit,
    onLaunchAudioPreset: (AudioRoomPreset) -> Unit = {},
    onOpenLivePartySetup: () -> Unit,
    onOpenCameraScreen: () -> Unit,
    onOpenHostVerification: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenGames: () -> Unit = {},
    onOpenRewards: (String) -> Unit = {},
    onOpenShop: () -> Unit = {},
    onOpenNotifications: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleFollow: (UserProfile, Boolean) -> Unit = { _, _ -> },
    onOpenDirectChat: (String) -> Unit = {},
    onReportUser: (String, String, String) -> Unit = { _, _, _ -> }
) {
    val feedTabs = listOf("Explore", "For You", "New", "Nearby")
    var selectedFeedTab by remember { mutableStateOf("Explore") }
    val categories = listOf("All", "Chatting", "Singing", "Dancing", "Make Friends", "Music", "Gaming", "Party", "Talent")
    var selectedCategory by remember { mutableStateOf("All") }
    var showLeaderboardSheet by remember { mutableStateOf(false) }
    var inspectedUser by remember { mutableStateOf<UserProfile?>(null) }

    val unreadCount = notifications.count { !it.read }
    val eligibility = remember(currentUser) {
        currentUser?.evaluateLiveEligibility()
    }
    val isLiveAllowed = eligibility?.canGoLiveNow ?: true

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 4.dp)
                ) {
                    // Top Discovery Tabs: Explore | For You | New | Nearby
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        items(feedTabs) { tab ->
                            val selected = selectedFeedTab == tab
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { selectedFeedTab = tab }
                                    .padding(vertical = 4.dp)
                                    .testTag("feed_tab_${tab.lowercase().replace(" ", "_")}")
                            ) {
                                Text(
                                    text = tab,
                                    style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onBackground
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) CoralPulse else Color.Transparent)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onReloadFeed,
                            modifier = Modifier.testTag("home_reload_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reload live streams")
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = strings.searchUsers)
                        }
                        IconButton(
                            onClick = { showLeaderboardSheet = true },
                            modifier = Modifier.testTag("home_leaderboard_button")
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = "Top Creators", tint = StarGold)
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = CoralPulse) {
                                            Text("$unreadCount", color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = strings.notifications)
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Bottom-Right Floating Pink/Coral LIVE Button (or Verify / Level Lock prompt)
            Surface(
                shape = RoundedCornerShape(50),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        onClick = {
                            if (isLiveAllowed) onOpenLivePartySetup() else onOpenHostVerification()
                        }
                    )
                    .testTag("go_live_fab")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                if (isLiveAllowed) {
                                    listOf(Color(0xFFFF4D8D), CoralPulse)
                                } else {
                                    listOf(Color(0xFF4C2273), CoralPulse)
                                }
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 13.dp)
                ) {
                    Icon(
                        imageVector = if (isLiveAllowed) Icons.Filled.Videocam else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isLiveAllowed -> "LIVE"
                            eligibility?.isFullyVerified == true && !eligibility.isLevelUnlocked -> "LV.5 LOCK"
                            else -> "VERIFY LIVE"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onReloadFeed,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 900.dp -> 4
                    maxWidth >= 600.dp -> 3
                    else -> 2
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (eligibility != null && !eligibility.canGoLiveNow) {
                        item(span = { GridItemSpan(columns) }) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenHostVerification() }
                                    .testTag("home_host_verification_banner")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF3A123E), Color(0xFF1F1642))
                                            )
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = if (!eligibility.isLevelUnlocked && eligibility.isGenderSelected) {
                                                Icons.Filled.Lock
                                            } else {
                                                Icons.Filled.Face
                                            },
                                            contentDescription = null,
                                            tint = StarGold
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = when {
                                                    !eligibility.isGenderSelected -> "Women: Join & Go Live Instantly"
                                                    !eligibility.isFemale && !eligibility.isLevelUnlocked -> "Men Live Lock: Lv. ${eligibility.effectiveLevel} / 5"
                                                    else -> "Complete Host & Face Verification"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (!eligibility.isFemale && eligibility.isGenderSelected && !eligibility.isLevelUnlocked) {
                                                    "Verify Face & Photo now — unlocks Live at Lv. 5"
                                                } else {
                                                    "Add Face check, Original Live Photo & Username"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFE0D9F7)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = if (eligibility.isFullyVerified) StarGold else EmeraldLive,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = if (eligibility.isFullyVerified && !eligibility.isLevelUnlocked) "Lv. 5" else "Verify",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF110D1B),
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (banners.isNotEmpty()) {
                        item(span = { GridItemSpan(columns) }) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                            ) {
                                items(banners, key = { it.id }) { banner ->
                                    PromoBannerCard(
                                        banner = banner,
                                        onClick = {
                                            when (banner.actionRoute) {
                                                "wallet" -> onOpenWallet()
                                                "host_verification" -> onOpenHostVerification()
                                                "rewards" -> onOpenRewards("Regular")
                                                "games" -> onOpenGames()
                                                "refer" -> onOpenRewards("Refer")
                                                "shop" -> onOpenShop()
                                                else -> Unit
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Games Arena, Host Rewards & $25 Refer Quick Action Strip
                    item(span = { GridItemSpan(columns) }) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp)
                        ) {
                            Surface(
                                color = Color(0xFF1F163D),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenGames)
                                    .testTag("home_open_games_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Games, contentDescription = "5 Coin Games", tint = CyanGlow, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("5 Games", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                }
                            }
                            Surface(
                                color = Color(0xFF2E174E),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, ElectricViolet.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable { onOpenRewards("Regular") }
                                    .testTag("home_open_rewards_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = "Host Rewards", tint = StarGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Rewards", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                }
                            }
                            Surface(
                                color = Color(0xFF1A3229),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, EmeraldLive.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable { onOpenRewards("Refer") }
                                    .testTag("home_open_refer_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Refer $25", tint = StarGold, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Refer $25", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                }
                            }
                            Surface(
                                color = Color(0xFF3A240B),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenShop)
                                    .testTag("home_open_shop_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Icon(Icons.Filled.Storefront, contentDescription = "VIP Shop", tint = StarGold, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Shop", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                }
                            }
                        }
                    }

                    // Category Filter Row
                    item(span = { GridItemSpan(columns) }) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        ) {
                            items(categories) { category ->
                                val selected = selectedCategory == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CoralPulse,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Ready Audio Room Layouts Strip (4, 6, 8, 10, 15, 20, 30, 50, 100 Seats with Crown counts)
                    val activeRoomsSnapshot = (roomsState as? UiState.Success)?.data.orEmpty()
                    item(span = { GridItemSpan(columns) }) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Audio Rooms • Crown Layouts",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap to Join or Host",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanGlow
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_audio_presets_row")
                            ) {
                                items(AUDIO_ROOM_PRESETS, key = { "audio_preset_${it.seats}" }) { preset ->
                                    val matchingLive = activeRoomsSnapshot.firstOrNull {
                                        it.roomType == "PARTY_VOICE" && it.maxGuestSeats.toInt() == preset.seats
                                    }
                                    Surface(
                                        color = if (matchingLive != null) Color(0xFF28184A) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                1.dp,
                                                if (matchingLive != null) StarGold.copy(alpha = 0.7f) else ElectricViolet.copy(alpha = 0.35f),
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                if (matchingLive != null) {
                                                    onOpenRoom(matchingLive.id)
                                                } else if (isLiveAllowed) {
                                                    onLaunchAudioPreset(preset)
                                                } else {
                                                    onOpenHostVerification()
                                                }
                                            }
                                            .testTag("home_audio_preset_${preset.seats}")
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = StarGold,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = preset.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "${preset.crownLabel} • ${preset.categoryHint}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StarGold
                                            )
                                            Text(
                                                text = if (matchingLive != null) "LIVE • Join" else "Start Room",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = if (matchingLive != null) CyanGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (roomsState) {
                        is UiState.Loading -> {
                            item(span = { GridItemSpan(columns) }) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                ) {
                                    CircularProgressIndicator(color = CoralPulse)
                                }
                            }
                        }
                        is UiState.Error -> {
                            item(span = { GridItemSpan(columns) }) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    EmptyStateCard(
                                        title = "Unable to load live rooms",
                                        subtitle = roomsState.message,
                                        icon = Icons.Filled.LiveTv
                                    )
                                    Button(
                                        onClick = onReloadFeed,
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Reload Live Feed")
                                    }
                                }
                            }
                        }
                        is UiState.Success -> {
                            val byCategory = roomsState.data.filter { room ->
                                selectedCategory == "All" ||
                                    room.category.equals(selectedCategory, ignoreCase = true) ||
                                    (selectedCategory == "Party" && room.roomType.startsWith("PARTY")) ||
                                    (selectedCategory == "Chatting" && room.category.equals("Chat", ignoreCase = true))
                            }

                            val sorted = when (selectedFeedTab) {
                                "New" -> byCategory.sortedByDescending { it.startedAt?.seconds ?: 0L }
                                "For You" -> byCategory.sortedWith(
                                    compareByDescending<LiveRoom> { followingIds.contains(it.hostId) }
                                        .thenByDescending { it.viewerCount }
                                )
                                "Nearby" -> byCategory.sortedWith(
                                    compareByDescending<LiveRoom> { it.roomType.startsWith("PARTY") }
                                        .thenByDescending { it.startedAt?.seconds ?: 0L }
                                )
                                else -> byCategory
                            }

                            if (sorted.isEmpty()) {
                                item(span = { GridItemSpan(columns) }) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp)
                                    ) {
                                        EmptyStateCard(
                                            title = strings.liveRooms,
                                            subtitle = strings.noLiveStreams,
                                            icon = Icons.Filled.Videocam
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedButton(onClick = onReloadFeed) {
                                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Reload")
                                            }
                                            Button(
                                                onClick = onOpenLivePartySetup,
                                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                                            ) {
                                                Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Go Live Now")
                                            }
                                            OutlinedButton(onClick = onOpenCameraScreen) {
                                                Text("Camera Studio")
                                            }
                                        }
                                    }
                                }
                            } else {
                                if (selectedFeedTab == "For You") {
                                    val featuredPkRooms = sorted.filter { it.pkActive && it.pkMode == "VIDEO" }
                                    val regularRooms = sorted.filterNot { it.pkActive && it.pkMode == "VIDEO" }
                                    items(
                                        items = featuredPkRooms,
                                        key = { "pk_featured_${it.id}" },
                                        span = { GridItemSpan(columns) }
                                    ) { pkRoom ->
                                        FeaturedVideoPkCard(
                                            room = pkRoom,
                                            onClick = { onOpenRoom(pkRoom.id) }
                                        )
                                    }
                                    items(regularRooms, key = { it.id }) { room ->
                                        LiveRoomCard(
                                            room = room,
                                            activeUsers = activeUsers,
                                            onClick = { onOpenRoom(room.id) }
                                        )
                                    }
                                } else {
                                    items(sorted, key = { it.id }) { room ->
                                        LiveRoomCard(
                                            room = room,
                                            activeUsers = activeUsers,
                                            onClick = { onOpenRoom(room.id) }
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

    if (showLeaderboardSheet) {
        ModalBottomSheet(onDismissRequest = { showLeaderboardSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = StarGold, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Live Star Ranking", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                val topCreators = activeUsers.sortedByDescending { it.diamonds }.take(10)
                if (topCreators.isEmpty()) {
                    Text(
                        text = "Start streaming or sending gifts to climb the creator leaderboard!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                    ) {
                        items(topCreators.withIndex().toList(), key = { it.value.userId }) { (index, user) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showLeaderboardSheet = false
                                        inspectedUser = user
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${index + 1}",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (index < 3) StarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(30.dp)
                                    )
                                    UserAvatar(user.avatarUrl, user.displayName, size = 36.dp, online = user.online)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(user.displayName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(user.starId, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${user.diamonds}", fontWeight = FontWeight.Bold, color = StarGold)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    inspectedUser?.let { target ->
        val freshTarget = activeUsers.firstOrNull { it.userId == target.userId } ?: target
        val allLiveRooms = (roomsState as? UiState.Success)?.data.orEmpty()
        UserPublicProfileSheet(
            profile = freshTarget,
            currentUserId = currentUser?.userId.orEmpty(),
            liveRooms = allLiveRooms,
            isFollowing = followingIds.contains(freshTarget.userId),
            onToggleFollow = {
                onToggleFollow(freshTarget, followingIds.contains(freshTarget.userId))
            },
            onWatchLive = { roomId ->
                inspectedUser = null
                onOpenRoom(roomId)
            },
            onMessage = { peer ->
                inspectedUser = null
                onOpenDirectChat(peer.userId)
            },
            onReport = { reported ->
                onReportUser(
                    reported.userId,
                    "Inappropriate profile or conduct",
                    "Reported user ${reported.displayName}"
                )
            },
            onDismiss = { inspectedUser = null }
        )
    }
}

@Composable
private fun PromoBannerCard(
    banner: PromoBanner,
    onClick: () -> Unit = {}
) {
    Card(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .width(316.dp)
            .height(126.dp)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            RoomCoverImage(
                coverKey = banner.imageKey,
                contentDescription = banner.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xEE140B2A), Color(0x88140B2A), Color(0x33140B2A))
                        )
                    )
            )
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Surface(
                    color = StarGold,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "FEATURED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF281900),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = banner.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE0D9F7),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LiveRoomCard(
    room: LiveRoom,
    activeUsers: List<UserProfile>,
    onClick: () -> Unit
) {
    val isParty = room.roomType.startsWith("PARTY")
    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .clickable(onClick = onClick)
            .testTag("live_room_card_${room.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val cardCoverPhoto = room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }
            if (room.pkActive && room.pkMode == "VIDEO") {
                // 50/50 Side-by-Side Video PK Split Preview (Host vs Challenger)
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        if (cardCoverPhoto.isNotBlank()) {
                            AsyncImage(
                                model = cardCoverPhoto,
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
                    }
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(StarGold, CoralPulse, ElectricViolet)))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        if (room.pkOpponentAvatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = room.pkOpponentAvatarUrl,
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
                    }
                }
            } else if (cardCoverPhoto.isNotBlank()) {
                // Host Original Live Photo or Avatar Photo full-bleed
                AsyncImage(
                    model = cardCoverPhoto,
                    contentDescription = room.hostName,
                    contentScale = ContentScale.Crop,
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

            // Bottom dark scrim for crisp text & avatar stack contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x33000000), Color.Transparent, Color(0xCC070410))
                        )
                    )
            )

            // Top-Left Category Pill + Top-Right PK / LIVE / PARTY Pill
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(7.dp)
            ) {
                Surface(
                    color = Color(0x88000000),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = room.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (room.roomLocked) {
                        Surface(
                            color = Color(0xCC241136),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked room",
                                    tint = StarGold,
                                    modifier = Modifier.size(10.dp)
                                )
                                if (room.privateTwoUserOnly) {
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "2",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = when {
                            room.pkActive -> Color(0xDDFF2E63)
                            isParty -> ElectricViolet.copy(alpha = 0.85f)
                            else -> Color(0xAA000000)
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            if (room.pkActive) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = StarGold, modifier = Modifier.size(10.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isParty) StarGold else CoralPulse)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    room.pkActive && isParty -> "AUDIO PK"
                                    room.pkActive -> "PK LIVE"
                                    isParty -> "PARTY"
                                    else -> "LIVE"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Bottom Overlay: Overlapping Guest Avatars + Seat Count + Host Name + Equalizer Viewers
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                if (isParty || room.maxGuestSeats > 2) {
                    val sampleAvatars = activeUsers.filter { it.avatarUrl.isNotBlank() }.take(2)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 5.dp)
                    ) {
                        Box(modifier = Modifier.height(26.dp)) {
                            UserAvatar(
                                avatarUrl = room.hostAvatarUrl,
                                displayName = room.hostName,
                                size = 26.dp,
                                online = false,
                                modifier = Modifier.border(1.2.dp, Color.White, CircleShape)
                            )
                            sampleAvatars.forEachIndexed { idx, guest ->
                                UserAvatar(
                                    avatarUrl = guest.avatarUrl,
                                    displayName = guest.displayName,
                                    size = 26.dp,
                                    online = false,
                                    modifier = Modifier
                                        .offset(x = ((idx + 1) * 18).dp)
                                        .border(1.2.dp, Color.White, CircleShape)
                                )
                            }
                            Surface(
                                color = Color(0xCC28184A),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .offset(x = ((sampleAvatars.size + 1) * 18).dp)
                                    .height(26.dp)
                                    .border(1.2.dp, StarGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 7.dp)
                                ) {
                                    Text(
                                        text = "${room.maxGuestSeats} • ${room.resolvedCrownSeats()}C",
                                        fontSize = 9.sp,
                                        color = StarGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = room.hostName.ifBlank { room.title },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Equalizer,
                            contentDescription = "Viewers",
                            tint = CyanGlow,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = formatViewerCount(room.viewerCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedVideoPkCard(
    room: LiveRoom,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clickable(onClick = onClick)
            .testTag("featured_pk_card_${room.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    val leftPhoto = room.hostCoverPhotoUrl.ifBlank { room.hostAvatarUrl }
                    if (leftPhoto.isNotBlank()) {
                        AsyncImage(
                            model = leftPhoto,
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
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(StarGold, CoralPulse, ElectricViolet)))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    if (room.pkOpponentAvatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = room.pkOpponentAvatarUrl,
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
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x44000000), Color.Transparent, Color(0xDD070410))
                        )
                    )
            )

            // Center Join Automatically / Watch PK CTA (compact & centered)
            Surface(
                color = Color(0xAA161224),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 18.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Filled.Equalizer, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Join PK Stream",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Surface(
                    color = Color(0x88000000),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = room.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${room.hostName} vs ${room.pkOpponentName.ifBlank { "Challenger" }}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Equalizer, contentDescription = "Viewers", tint = CyanGlow, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatViewerCount(room.viewerCount),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = room.pkLabel.ifBlank { "PUNISHMENT PK" }.uppercase(),
                    style = MaterialTheme.typography.bodySmall,
                    color = StarGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatViewerCount(count: Long): String {
    return when {
        count >= 1000L -> String.format(java.util.Locale.US, "%.1fk", count / 1000.0)
        else -> count.toString()
    }
}
