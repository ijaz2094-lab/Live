package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppNotification
import com.example.data.model.DirectConversation
import com.example.data.model.DirectMessage
import com.example.data.model.FollowRelation
import com.example.data.model.LiveRoom
import com.example.data.model.LuckyPlayRecord
import com.example.data.model.PlatformSettings
import com.example.data.model.PromoBanner
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageInboxScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    activeUsers: List<UserProfile>,
    liveRooms: List<LiveRoom>,
    banners: List<PromoBanner>,
    notifications: List<AppNotification>,
    followersList: List<FollowRelation>,
    conversations: List<DirectConversation>,
    onToggleOnline: (Boolean) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSocialTab: (Int) -> Unit
) {
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showNewChatSheet by remember { mutableStateOf(false) }
    var showSystemSheet by remember { mutableStateOf(false) }

    val userMap = remember(activeUsers) { activeUsers.associateBy { it.userId } }
    val liveRoomByHost = remember(liveRooms) { liveRooms.associateBy { it.hostId } }

    val unreadSystemCount = remember(notifications) { notifications.count { !it.read } }
    val latestAnnouncement = remember(banners, notifications) {
        banners.firstOrNull()?.title
            ?: notifications.firstOrNull { it.category.equals("PROMO", true) || it.recipientId == "ALL" }?.body
            ?: "Magic Feast & Live Star Events are active!"
    }
    val latestSystemMsg = remember(notifications) {
        notifications.firstOrNull()?.body ?: "Welcome to Live Star Inbox! Stay online to receive host & fan messages."
    }
    val latestFollowerText = remember(followersList) {
        val newest = followersList.firstOrNull()
        if (newest != null) "${newest.followerName} started following you" else "${followersList.size} followers"
    }

    val otherUsers = remember(activeUsers, currentUser.userId, liveRoomByHost) {
        activeUsers
            .filter { it.userId != currentUser.userId }
            .sortedWith(
                compareByDescending<UserProfile> { liveRoomByHost.containsKey(it.userId) }
                    .thenByDescending { it.online }
                    .thenBy { it.displayName }
            )
    }

    val filteredConversations = remember(conversations, searchQuery, userMap, currentUser.userId) {
        if (searchQuery.isBlank()) {
            conversations
        } else {
            conversations.filter { conv ->
                val peerId = conv.participantIds.firstOrNull { it != currentUser.userId }.orEmpty()
                val peerName = userMap[peerId]?.displayName
                    ?: conv.participantNames[peerId]
                    ?: ""
                peerName.contains(searchQuery, ignoreCase = true) ||
                    conv.lastMessage.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val filteredUsers = remember(otherUsers, searchQuery) {
        if (searchQuery.isBlank()) {
            otherUsers
        } else {
            otherUsers.filter {
                it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.starId.contains(searchQuery, ignoreCase = true)
            }
        }
    }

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
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.message,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            color = if (currentUser.online) EmeraldLive.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (currentUser.online) EmeraldLive else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    RoundedCornerShape(50)
                                )
                                .clickable { onToggleOnline(!currentUser.online) }
                                .testTag("inbox_self_online_toggle")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (currentUser.online) EmeraldLive else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (currentUser.online) strings.online else strings.offline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentUser.online) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                showSearchBar = !showSearchBar
                                if (!showSearchBar) searchQuery = ""
                            },
                            modifier = Modifier.testTag("inbox_search_button")
                        ) {
                            Icon(
                                imageVector = if (showSearchBar) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = strings.searchUsers
                            )
                        }
                        IconButton(
                            onClick = { showNewChatSheet = true },
                            modifier = Modifier.testTag("inbox_new_chat_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "New message")
                        }
                    }
                }

                AnimatedVisibility(visible = showSearchBar) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search inbox chats or hosts...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("inbox_search_input")
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("message_inbox_screen")
        ) {
            // 1. HORIZONTAL ACTIVE HOSTS & ONLINE/OFFLINE FRIENDS STRIP (matching screenshot)
            if (filteredUsers.isNotEmpty()) {
                item(key = "online_strip") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredUsers.take(20), key = { "strip_${it.userId}" }) { user ->
                            val liveRoom = liveRoomByHost[user.userId]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(66.dp)
                                    .clickable { onOpenChat(user.userId) }
                                    .testTag("inbox_quick_user_${user.userId}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    UserAvatar(
                                        avatarUrl = user.avatarUrl,
                                        displayName = user.displayName,
                                        size = 56.dp,
                                        online = null,
                                        modifier = if (liveRoom != null) {
                                            Modifier
                                                .border(2.dp, CoralPulse, CircleShape)
                                                .padding(2.dp)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    if (liveRoom != null) {
                                        Surface(
                                            color = CoralPulse,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .align(Alignment.BottomEnd)
                                                .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Equalizer,
                                                    contentDescription = "Live",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .align(Alignment.BottomEnd)
                                                .clip(CircleShape)
                                                .background(if (user.online) EmeraldLive else Color.Gray)
                                                .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when {
                                        liveRoom != null -> "LIVE"
                                        user.online -> strings.online
                                        else -> strings.offline
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = when {
                                        liveRoom != null -> CoralPulse
                                        user.online -> EmeraldLive
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 2. OFFICIAL / SYSTEM / EARNINGS / NEW FOLLOWERS INBOX ROWS (matching screenshot)
            if (searchQuery.isBlank()) {
                item(key = "pinned_official_rows") {
                    Column {
                        OfficialInboxRow(
                            icon = Icons.Filled.Notifications,
                            iconBg = Color(0xFFFFA726),
                            title = "Official Announcement",
                            subtitle = latestAnnouncement,
                            timeText = banners.firstOrNull()?.createdAt?.let(::formatInboxTime) ?: "Official",
                            unreadCount = 0,
                            onClick = { showSystemSheet = true }
                        )
                        OfficialInboxRow(
                            icon = Icons.Filled.ChatBubble,
                            iconBg = Color(0xFF29B6F6),
                            title = "System Message",
                            subtitle = latestSystemMsg,
                            timeText = notifications.firstOrNull()?.createdAt?.let(::formatInboxTime) ?: "Now",
                            unreadCount = unreadSystemCount,
                            onClick = { showSystemSheet = true }
                        )
                        OfficialInboxRow(
                            icon = Icons.Filled.AttachMoney,
                            iconBg = Color(0xFF1DE9B6),
                            title = "Earnings Notifications",
                            subtitle = "Earned Coins: ${currentUser.diamonds} • Coins: ${currentUser.coins}",
                            timeText = "Wallet",
                            unreadCount = 0,
                            onClick = onOpenWallet
                        )
                        OfficialInboxRow(
                            icon = Icons.Filled.PersonAdd,
                            iconBg = Color(0xFF00E676),
                            title = "New Followers",
                            subtitle = latestFollowerText,
                            timeText = "${followersList.size}",
                            unreadCount = 0,
                            onClick = { onOpenSocialTab(1) }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 3. DIRECT MESSAGE CONVERSATION THREADS
            if (filteredConversations.isEmpty()) {
                item(key = "inbox_empty_or_hosts") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Hosts & Creators (Tap to Chat)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { onOpenSocialTab(0) }) {
                                Text("Community Hub")
                            }
                        }
                        if (filteredUsers.isEmpty()) {
                            EmptyStateCard(
                                title = "No messages yet",
                                subtitle = "Tap + or select a host to start a private inbox chat!",
                                icon = Icons.AutoMirrored.Filled.Chat
                            )
                        } else {
                            filteredUsers.take(8).forEach { user ->
                                val liveRoom = liveRoomByHost[user.userId]
                                DirectoryChatQuickRow(
                                    user = user,
                                    strings = strings,
                                    isLive = liveRoom != null,
                                    onChatClick = { onOpenChat(user.userId) },
                                    onWatchLive = { liveRoom?.let { onOpenRoom(it.id) } }
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredConversations, key = { it.id }) { conv ->
                    val peerId = conv.participantIds.firstOrNull { it != currentUser.userId }.orEmpty()
                    val peerUser = userMap[peerId]
                    val peerName = peerUser?.displayName ?: conv.participantNames[peerId].orEmpty().ifBlank { "Live Star User" }
                    val peerAvatar = peerUser?.avatarUrl ?: conv.participantAvatars[peerId].orEmpty()
                    val peerOnline = peerUser?.online ?: false
                    val peerLiveRoom = liveRoomByHost[peerId]
                    val unread = (conv.unreadByUser[currentUser.userId] ?: 0L).toInt()

                    ConversationInboxRow(
                        peerName = peerName,
                        peerAvatarUrl = peerAvatar,
                        peerOnline = peerOnline,
                        isLive = peerLiveRoom != null,
                        lastMessage = conv.lastMessage,
                        timeText = formatInboxTime(conv.updatedAt),
                        unreadCount = unread,
                        strings = strings,
                        onClick = { onOpenChat(peerId) },
                        modifier = Modifier.testTag("conversation_row_$peerId")
                    )
                }

                // Quick footer button to discover more hosts to message
                item(key = "find_more_hosts_footer") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        TextButton(onClick = { showNewChatSheet = true }) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Inbox Chat")
                        }
                        TextButton(onClick = { onOpenSocialTab(0) }) {
                            Icon(Icons.Filled.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Followers & Support")
                        }
                    }
                }
            }
        }
    }

    // New Chat / Start Inbox Conversation Sheet
    if (showNewChatSheet) {
        ModalBottomSheet(onDismissRequest = { showNewChatSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Private Chat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        showNewChatSheet = false
                        onOpenSocialTab(0)
                    }) {
                        Text("Social Hub")
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    items(otherUsers, key = { "new_${it.userId}" }) { user ->
                        val liveRoom = liveRoomByHost[user.userId]
                        DirectoryChatQuickRow(
                            user = user,
                            strings = strings,
                            isLive = liveRoom != null,
                            onChatClick = {
                                showNewChatSheet = false
                                onOpenChat(user.userId)
                            },
                            onWatchLive = {
                                showNewChatSheet = false
                                liveRoom?.let { onOpenRoom(it.id) }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // System Messages & Official Announcements Sheet
    if (showSystemSheet) {
        ModalBottomSheet(onDismissRequest = { showSystemSheet = false }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("System & Announcements", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        showSystemSheet = false
                        onOpenSocialTab(4)
                    }) {
                        Text("Support")
                    }
                }
                if (notifications.isEmpty()) {
                    EmptyStateCard("All caught up!", "Official announcements and system updates appear here.", Icons.Filled.Notifications)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                    ) {
                        items(notifications, key = { it.id }) { notif ->
                            Surface(
                                color = if (notif.read) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMarkNotificationRead(notif.id) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (notif.read) Color.Transparent else CoralPulse)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(notif.title, fontWeight = FontWeight.Bold)
                                        Text(notif.body, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        text = formatInboxTime(notif.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OfficialInboxRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    timeText: String,
    unreadCount: Int,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(iconBg)
        ) {
            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = Color(0x223B7BFF),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Official",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Color(0xFF4D94FF),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$subtitle • $timeText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (unreadCount > 0) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = CoralPulse,
                shape = CircleShape,
                modifier = Modifier.size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (unreadCount > 99) "99+" else "$unreadCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationInboxRow(
    peerName: String,
    peerAvatarUrl: String,
    peerOnline: Boolean,
    isLive: Boolean,
    lastMessage: String,
    timeText: String,
    unreadCount: Int,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        UserAvatar(
            avatarUrl = peerAvatarUrl,
            displayName = peerName,
            size = 50.dp,
            online = peerOnline
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = peerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = if (peerOnline) EmeraldLive.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (peerOnline) strings.online else strings.offline,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = if (peerOnline) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
                if (isLive) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        color = CoralPulse,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (timeText.isNotEmpty()) "$lastMessage • $timeText" else lastMessage,
                style = MaterialTheme.typography.bodySmall,
                color = if (unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (unreadCount > 0) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = CoralPulse,
                shape = CircleShape,
                modifier = Modifier.size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (unreadCount > 99) "99+" else "$unreadCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectoryChatQuickRow(
    user: UserProfile,
    strings: AppStrings,
    isLive: Boolean,
    onChatClick: () -> Unit,
    onWatchLive: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onChatClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                UserAvatar(
                    avatarUrl = user.avatarUrl,
                    displayName = user.displayName,
                    size = 44.dp,
                    online = user.online
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = user.displayName,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${user.starId} • ${if (user.online) strings.online else strings.offline}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (user.online) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isLive) {
                    Surface(
                        color = CoralPulse,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clickable(onClick = onWatchLive)
                    ) {
                        Text(
                            text = "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
                Button(
                    onClick = onChatClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("Chat", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectChatScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    peer: UserProfile,
    peerLiveRoom: LiveRoom?,
    messages: List<DirectMessage>,
    gifts: List<VirtualGift> = emptyList(),
    luckyPlays: List<LuckyPlayRecord> = emptyList(),
    platformSettings: PlatformSettings = PlatformSettings(),
    onSendMessage: (String, String) -> Unit,
    onSendDirectGift: (gift: VirtualGift, quantity: Long, useFromBag: Boolean) -> Unit = { _, _, _ -> },
    onMarkRead: () -> Unit,
    onWatchLive: (String) -> Unit,
    onOpenWallet: () -> Unit = {},
    onOpenShop: () -> Unit = {},
    onBack: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var showStickers by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var giftInitialTab by remember { mutableStateOf("Gift") }
    val listState = rememberLazyListState()

    BackHandler { onBack() }

    LaunchedEffect(peer.userId, messages.size) {
        onMarkRead()
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("direct_chat_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatar(
                            avatarUrl = peer.avatarUrl,
                            displayName = peer.displayName,
                            size = 38.dp,
                            online = peer.online,
                            frameId = peer.equippedFrameId
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = peer.displayName.ifBlank { "Live Star Host" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (peer.online) EmeraldLive else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (peer.online) "${strings.online} • ${peer.starId}" else "${strings.offline} • ${peer.starId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (peer.online) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenShop,
                        modifier = Modifier.testTag("direct_chat_shop_button")
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = "VIP Rides & Frames Shop", tint = StarGold)
                    }
                    if (peerLiveRoom != null) {
                        Button(
                            onClick = { onWatchLive(peerLiveRoom.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .height(34.dp)
                                .testTag("chat_watch_live_button")
                        ) {
                            Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("LIVE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .testTag("direct_chat_screen")
        ) {
            if (messages.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    EmptyStateCard(
                        title = "Say hello to ${peer.displayName.ifBlank { "Host" }}!",
                        subtitle = if (peer.online) {
                            "${peer.displayName} is currently Online. Send a message, sticker, or Lucky Gift!"
                        } else {
                            "${peer.displayName} is currently Offline. Your message or Gift will wait in their inbox."
                        },
                        icon = Icons.AutoMirrored.Filled.Chat
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderId == currentUser.userId
                        DirectMessageBubble(
                            msg = msg,
                            isMine = isMine,
                            peerName = peer.displayName,
                            onGiftSender = if (!isMine) {
                                {
                                    giftInitialTab = "Gift"
                                    showGiftSheet = true
                                }
                            } else null
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showStickers) {
                val stickers = listOf("❤️ Love", "🔥 Fire", "👑 VIP", "🎉 Party", "🌹 Rose", "👏 Clap")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(stickers) { sticker ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable {
                                onSendMessage(sticker, "STICKER")
                                showStickers = false
                            }
                        ) {
                            Text(
                                text = sticker,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        onClick = { showStickers = !showStickers },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("direct_chat_sticker_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mood,
                            contentDescription = "Stickers",
                            tint = if (showStickers) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        placeholder = { Text("Type a message...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("direct_chat_input")
                    )
                    IconButton(
                        onClick = {
                            giftInitialTab = "Lucky Play"
                            showGiftSheet = true
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(StarGold, ElectricViolet)))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .testTag("open_direct_chat_lucky_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Lucky Play",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            giftInitialTab = "Gift"
                            showGiftSheet = true
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFF4D8D), StarGold)))
                            .testTag("open_direct_chat_gifts_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Send Gift",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (messageInput.isNotBlank()) {
                                onSendMessage(messageInput, "TEXT")
                                messageInput = ""
                            }
                        },
                        enabled = messageInput.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (messageInput.isNotBlank()) CoralPulse else MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("direct_chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showGiftSheet) {
        LuckyGiftBottomSheet(
            room = null,
            seats = emptyList(),
            remoteGifts = gifts,
            currentUser = currentUser,
            luckyPlays = luckyPlays,
            settings = platformSettings,
            initialPkSide = "LEFT",
            initialTab = giftInitialTab,
            extraRecipient = peer,
            initialRecipientId = peer.userId,
            activeUsers = listOf(currentUser, peer),
            onDismiss = { showGiftSheet = false },
            onSendGift = { gift, _, qty, _, _, useFromBag ->
                onSendDirectGift(gift, qty, useFromBag)
            },
            onOpenLuckyTasks = {},
            onOpenWallet = onOpenWallet
        )
    }
}

@Composable
private fun DirectMessageBubble(
    msg: DirectMessage,
    isMine: Boolean,
    peerName: String = "",
    onGiftSender: (() -> Unit)? = null
) {
    val isGiftMsg = msg.messageType == "GIFT"
    Column(
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMine) 18.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 18.dp
                ),
                modifier = Modifier
                    .widthIn(max = 270.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isMine) 18.dp else 4.dp,
                            bottomEnd = if (isMine) 4.dp else 18.dp
                        )
                    )
                    .then(
                        if (isGiftMsg) {
                            Modifier.border(
                                1.5.dp,
                                StarGold.copy(alpha = 0.8f),
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isMine) 18.dp else 4.dp,
                                    bottomEnd = if (isMine) 4.dp else 18.dp
                                )
                            )
                        } else Modifier
                    )
                    .background(
                        when {
                            isGiftMsg -> Brush.linearGradient(listOf(Color(0xFF4D1E75), Color(0xFF8C4900)))
                            msg.messageType == "STICKER" -> Brush.linearGradient(listOf(Color(0xFF471A75), CoralPulse))
                            isMine -> Brush.linearGradient(listOf(ElectricViolet, CoralPulse))
                            else -> Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                    if (isGiftMsg) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = "Gift",
                                tint = StarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.titleSmall,
                                color = StarGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (msg.giftCoins > 0L) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Surface(
                                color = StarGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "+${msg.giftCoins} Coins Gift",
                                    color = StarGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = msg.text,
                            style = if (msg.messageType == "STICKER") MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                            color = if (isMine || msg.messageType == "STICKER") Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatInboxTime(msg.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (isMine || msg.messageType == "STICKER" || isGiftMsg) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!isMine && onGiftSender != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = StarGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(1.dp, StarGold.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onGiftSender)
                        .testTag("gift_direct_message_${msg.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = "Send gift to $peerName",
                            tint = StarGold,
                            modifier = Modifier.size(13.dp)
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
        }
    }
}

private fun formatInboxTime(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val date = ts.toDate()
    val diffMs = System.currentTimeMillis() - date.time
    val pattern = if (diffMs > 24L * 3600L * 1000L) "MM/dd" else "HH:mm"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
}
