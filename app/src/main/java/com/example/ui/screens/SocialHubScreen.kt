package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.FollowRelation
import com.example.data.model.LiveRoom
import com.example.data.model.ReportTicket
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UserAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialHubScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    activeUsers: List<UserProfile>,
    liveRooms: List<LiveRoom> = emptyList(),
    followingList: List<FollowRelation>,
    followersList: List<FollowRelation>,
    notifications: List<AppNotification>,
    myReports: List<ReportTicket>,
    initialTab: Int = 0,
    onToggleFollow: (UserProfile, Boolean) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onSubmitReportOrSupport: (targetId: String, targetType: String, reason: String, details: String) -> Unit,
    onOpenDirectChat: (String) -> Unit = {},
    onOpenRoom: (String) -> Unit = {}
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedUser by remember { mutableStateOf<UserProfile?>(null) }

    val followingIds = remember(followingList) { followingList.map { it.targetId }.toSet() }
    val tabs = listOf(strings.discover, strings.followers, strings.following, strings.notifications, strings.support)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.social, fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            placeholder = { Text(strings.searchUsers) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("social_user_search_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val filteredUsers = activeUsers.filter {
                            it.userId != currentUser.userId && (
                                searchQuery.isBlank() ||
                                    it.displayName.contains(searchQuery, ignoreCase = true) ||
                                    it.starId.contains(searchQuery, ignoreCase = true)
                                )
                        }
                        if (filteredUsers.isEmpty()) {
                            EmptyStateCard(
                                title = "No matching creators",
                                subtitle = "Try another name or Live Star ID",
                                icon = Icons.Filled.PersonAdd
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(filteredUsers, key = { it.userId }) { user ->
                                    val isFollowing = followingIds.contains(user.userId)
                                    UserDirectoryCard(
                                        user = user,
                                        strings = strings,
                                        isFollowing = isFollowing,
                                        onToggleFollow = { onToggleFollow(user, isFollowing) },
                                        onInspect = { inspectedUser = user }
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (followersList.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard("No followers yet", "Go live or engage in chat to grow your fanbase!")
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(followersList, key = { it.id }) { rel ->
                                val matched = activeUsers.firstOrNull { it.userId == rel.followerId }
                                val fallbackUser = matched ?: UserProfile(
                                    userId = rel.followerId,
                                    starId = "LS-${rel.followerId.take(6).uppercase()}",
                                    displayName = rel.followerName
                                )
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { inspectedUser = fallbackUser }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            UserAvatar(matched?.avatarUrl.orEmpty(), rel.followerName, size = 44.dp, online = matched?.online)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(rel.followerName, fontWeight = FontWeight.Bold)
                                                Text(matched?.starId ?: rel.followerId.take(8), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        if (matched != null) {
                                            val isF = followingIds.contains(matched.userId)
                                            OutlinedButton(onClick = { onToggleFollow(matched, isF) }) {
                                                Text(if (isF) strings.following else strings.follow)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (followingList.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard("Not following anyone", "Search creators to follow their live rooms!")
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(followingList, key = { it.id }) { rel ->
                                val matched = activeUsers.firstOrNull { it.userId == rel.targetId }
                                val fallbackUser = matched ?: UserProfile(
                                    userId = rel.targetId,
                                    starId = "LS-${rel.targetId.take(6).uppercase()}",
                                    displayName = rel.targetName
                                )
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { inspectedUser = fallbackUser }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            UserAvatar(matched?.avatarUrl.orEmpty(), rel.targetName, size = 44.dp, online = matched?.online)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(rel.targetName, fontWeight = FontWeight.Bold)
                                                Text(matched?.starId ?: rel.targetId.take(8), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        if (matched != null) {
                                            OutlinedButton(onClick = { onToggleFollow(matched, true) }) {
                                                Text("Unfollow")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    if (notifications.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard("All caught up!", "No notifications yet.", Icons.Filled.Notifications)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(notifications, key = { it.id }) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (item.read) {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onMarkNotificationRead(item.id) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(if (item.read) Color.Transparent else CoralPulse)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.title, fontWeight = FontWeight.Bold)
                                            Text(item.body, style = MaterialTheme.typography.bodyMedium)
                                            Text(item.category, style = MaterialTheme.typography.labelSmall, color = StarGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    SupportAndReportsTab(
                        myReports = myReports,
                        onSubmit = { reason, details ->
                            onSubmitReportOrSupport("SUPPORT_DESK", "SUPPORT", reason, details)
                        }
                    )
                }
            }
        }
    }

    inspectedUser?.let { target ->
        val freshTarget = activeUsers.firstOrNull { it.userId == target.userId } ?: target
        UserPublicProfileSheet(
            profile = freshTarget,
            currentUserId = currentUser.userId,
            liveRooms = liveRooms,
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
                onSubmitReportOrSupport(
                    reported.userId,
                    "USER",
                    "Inappropriate profile or conduct",
                    "Reported user ${reported.displayName}"
                )
            },
            onDismiss = { inspectedUser = null }
        )
    }
}

@Composable
private fun UserDirectoryCard(
    user: UserProfile,
    strings: AppStrings,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onInspect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                UserAvatar(
                    avatarUrl = user.avatarUrl,
                    displayName = user.displayName,
                    size = 48.dp,
                    online = user.online
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleMedium,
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
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onToggleFollow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceContainerHigh else CoralPulse,
                    contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("follow_button_${user.userId}")
            ) {
                Text(if (isFollowing) strings.following else strings.follow)
            }
        }
    }
}

@Composable
private fun SupportAndReportsTab(
    myReports: List<ReportTicket>,
    onSubmit: (String, String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = CyanGlow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Customer Support & Complaints", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Subject / Issue Type") },
                        placeholder = { Text("Payment, account, or stream help") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Describe your issue") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (reason.isNotBlank() && details.isNotBlank()) {
                                onSubmit(reason, details)
                                reason = ""
                                details = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit Ticket")
                    }
                }
            }
        }

        item {
            Text("My Tickets & Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(myReports, key = { it.id }) { ticket ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(ticket.reason, fontWeight = FontWeight.Bold)
                        Surface(
                            color = if (ticket.status == "RESOLVED") EmeraldLive.copy(alpha = 0.2f) else StarGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = ticket.status,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(ticket.details, style = MaterialTheme.typography.bodyMedium)
                    if (ticket.adminReply.isNotBlank()) {
                        Text("Admin Reply: ${ticket.adminReply}", style = MaterialTheme.typography.bodyMedium, color = CyanGlow)
                    }
                }
            }
        }
    }
}
