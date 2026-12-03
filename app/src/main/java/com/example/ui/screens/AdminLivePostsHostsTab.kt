package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AUDIO_ROOM_PRESETS
import com.example.data.model.LiveRoom
import com.example.data.model.UserProfile
import com.example.data.model.defaultCrownSeatsForTotal
import com.example.data.model.resolvedCrownSeats
import com.example.ui.components.RoomCoverImage
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

private val LIVE_CATEGORIES = listOf("Chatting", "Singing", "Dancing", "Make Friends", "Music", "Gaming", "Party", "Talent")
private val LIVE_COVERS = listOf("stage", "music", "party")
private val LIVE_FORMATS = listOf("LIVE" to "Video Live", "PARTY_VIDEO" to "Video Party", "PARTY_VOICE" to "Voice Party")
private val HOST_SAMPLE_NAMES = listOf("Ayaan Star", "Zoya Live", "Rohan Beats", "Meera Vibe", "Kabir Show", "Anaya Voice", "Simran Queen", "Arjun DJ")
private val HOST_SAMPLE_BIOS = listOf(
    "Live music, chill vibes & PK challenges every night!",
    "Singing & fun hangout party room — tap a seat to join!",
    "Daily live talk show & top supporter shoutouts.",
    "Non-stop entertainment, games & VIP gifts."
)
private val STREAM_SAMPLE_TITLES = listOf(
    "Midnight Music & Singing Vibes",
    "Top Creator PK Challenge Live",
    "VIP Hangout & Open Mic Party",
    "Late Night Chill & Talent Show",
    "Weekend Star Gala Live"
)

@Composable
fun AdminLivePostsHostsTab(
    users: List<UserProfile>,
    rooms: List<LiveRoom>,
    onSaveHost: (
        hostId: String?,
        displayName: String,
        starId: String,
        bio: String,
        avatarUrl: String,
        role: String,
        coins: Long,
        diamonds: Long,
        online: Boolean,
        accountStatus: String,
        onSaved: (String) -> Unit
    ) -> Unit,
    onSaveLivePost: (
        roomId: String?,
        host: UserProfile,
        title: String,
        category: String,
        coverKey: String,
        roomType: String,
        maxGuestSeats: Long,
        viewerCount: Long,
        totalDiamondsEarned: Long,
        status: String,
        crownSeatCount: Long?
    ) -> Unit,
    onPublishPresetAudioRooms: (UserProfile) -> Unit = {},
    onOpenRoom: (String) -> Unit,
    onForceEndRoom: (String) -> Unit
) {
    // 1. New Host Generator State
    var hostName by remember { mutableStateOf("") }
    var hostStarId by remember { mutableStateOf("") }
    var hostBio by remember { mutableStateOf("Live Star Creator") }
    var hostAvatarUrl by remember { mutableStateOf("") }
    var hostRole by remember { mutableStateOf("HOST") }
    var hostCoins by remember { mutableStateOf("5000") }
    var hostEarnedCoins by remember { mutableStateOf("0") }
    var hostOnline by remember { mutableStateOf(true) }

    // 2. Live Stream Post Creator State
    val orderedHosts = remember(users) {
        val hostsFirst = users.sortedWith(
            compareByDescending<UserProfile> { it.role == "HOST" || it.role == "AGENCY_OWNER" }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )
        hostsFirst
    }
    var selectedHostId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(orderedHosts) {
        if (selectedHostId == null || orderedHosts.none { it.userId == selectedHostId }) {
            selectedHostId = orderedHosts.firstOrNull()?.userId
        }
    }
    var postTitle by remember { mutableStateOf("") }
    var postCategory by remember { mutableStateOf("Singing") }
    var postCoverKey by remember { mutableStateOf("stage") }
    var postRoomType by remember { mutableStateOf("LIVE") }
    var postViewers by remember { mutableStateOf("120") }
    var postSeats by remember { mutableStateOf("8") }
    var postCrownSeats by remember { mutableStateOf("4") }

    // Edit Dialog States
    var editingHost by remember { mutableStateOf<UserProfile?>(null) }
    var editingRoom by remember { mutableStateOf<LiveRoom?>(null) }
    var showHostsOnly by remember { mutableStateOf(true) }

    val displayedHosts = remember(orderedHosts, showHostsOnly) {
        if (showHostsOnly) {
            orderedHosts.filter { it.role == "HOST" || it.role == "AGENCY_OWNER" }.ifEmpty { orderedHosts }
        } else {
            orderedHosts
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // SECTION A: NEW HOST GENERATOR
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = CyanGlow)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate New Host", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val pickIdx = (System.currentTimeMillis() % HOST_SAMPLE_NAMES.size).toInt()
                                val suffix = (100..999).random()
                                hostName = HOST_SAMPLE_NAMES[pickIdx]
                                hostStarId = "LS-H$suffix"
                                hostBio = HOST_SAMPLE_BIOS[(pickIdx + suffix) % HOST_SAMPLE_BIOS.size]
                                hostRole = "HOST"
                                hostCoins = "10000"
                                hostEarnedCoins = "2500"
                                hostOnline = true
                            },
                            modifier = Modifier.testTag("admin_auto_generate_host")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-Fill")
                        }
                    }

                    OutlinedTextField(
                        value = hostName,
                        onValueChange = { hostName = it },
                        label = { Text("Host Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_host_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = hostStarId,
                            onValueChange = { hostStarId = it },
                            label = { Text("Star ID (optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hostCoins,
                            onValueChange = { hostCoins = it.filter { c -> c.isDigit() } },
                            label = { Text("Coins") },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    OutlinedTextField(
                        value = hostBio,
                        onValueChange = { hostBio = it },
                        label = { Text("Host Bio") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hostAvatarUrl,
                        onValueChange = { hostAvatarUrl = it },
                        label = { Text("Avatar Image URL (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("HOST", "AGENCY_OWNER", "USER").forEach { roleKey ->
                            FilterChip(
                                selected = hostRole == roleKey,
                                onClick = { hostRole = roleKey },
                                label = { Text(roleKey) }
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Show Host Online")
                        Switch(checked = hostOnline, onCheckedChange = { hostOnline = it })
                    }

                    Button(
                        onClick = {
                            if (hostName.isNotBlank()) {
                                onSaveHost(
                                    null,
                                    hostName,
                                    hostStarId,
                                    hostBio,
                                    hostAvatarUrl,
                                    hostRole,
                                    hostCoins.toLongOrNull() ?: 5000L,
                                    hostEarnedCoins.toLongOrNull() ?: 0L,
                                    hostOnline,
                                    "ACTIVE"
                                ) { newHostId ->
                                    selectedHostId = newHostId
                                }
                                hostName = ""
                                hostStarId = ""
                                hostAvatarUrl = ""
                            }
                        },
                        enabled = hostName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_create_host_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create & Add Host")
                    }
                }
            }
        }

        // SECTION B: PUBLISH UNLIMITED LIVE STREAM POSTS
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LiveTv, contentDescription = null, tint = CoralPulse)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Publish Live Stream Post", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val idx = (System.currentTimeMillis() % STREAM_SAMPLE_TITLES.size).toInt()
                                postTitle = STREAM_SAMPLE_TITLES[idx]
                            }
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quick Title")
                        }
                    }

                    Text("Select Host for Stream Post", style = MaterialTheme.typography.labelLarge, color = CyanGlow)
                    if (orderedHosts.isEmpty()) {
                        Text("Create a host above first to publish a stream post.", color = CoralPulse, style = MaterialTheme.typography.bodySmall)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(orderedHosts, key = { it.userId }) { host ->
                                FilterChip(
                                    selected = selectedHostId == host.userId,
                                    onClick = { selectedHostId = host.userId },
                                    label = { Text("${host.displayName} (${host.role})") }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = postTitle,
                        onValueChange = { postTitle = it },
                        label = { Text("Live Stream Post Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_live_post_title_input")
                    )

                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LIVE_CATEGORIES) { cat ->
                            FilterChip(
                                selected = postCategory == cat,
                                onClick = { postCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Text("Stream Format", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LIVE_FORMATS) { (key, label) ->
                            FilterChip(
                                selected = postRoomType == key,
                                onClick = { postRoomType = key },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("Cover Theme", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LIVE_COVERS) { cover ->
                            FilterChip(
                                selected = postCoverKey == cover,
                                onClick = { postCoverKey = cover },
                                label = { Text(cover.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }

                    Text("Audio Room Seat & Crown Presets", style = MaterialTheme.typography.labelMedium, color = StarGold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AUDIO_ROOM_PRESETS, key = { "admin_preset_${it.seats}" }) { preset ->
                            val isChosen = postRoomType == "PARTY_VOICE" && postSeats == preset.seats.toString()
                            FilterChip(
                                selected = isChosen,
                                onClick = {
                                    postRoomType = "PARTY_VOICE"
                                    postSeats = preset.seats.toString()
                                    postCrownSeats = preset.crownSeats.toString()
                                    postCategory = preset.categoryHint
                                    if (postTitle.isBlank() || postTitle.contains("Audio Room")) {
                                        postTitle = "${preset.label} Audio Room (${preset.crownLabel})"
                                    }
                                },
                                label = { Text("${preset.seats} (${preset.crownSeats} Crown)") }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = postViewers,
                            onValueChange = { postViewers = it.filter { c -> c.isDigit() } },
                            label = { Text("Viewers Count") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = postSeats,
                            onValueChange = { postSeats = it.filter { c -> c.isDigit() } },
                            label = { Text("Seats (1-100)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = postCrownSeats,
                            onValueChange = { postCrownSeats = it.filter { c -> c.isDigit() } },
                            label = { Text("Crown (0-12)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val chosenHost = orderedHosts.firstOrNull { it.userId == selectedHostId }
                    Button(
                        onClick = {
                            if (chosenHost != null && postTitle.isNotBlank()) {
                                val parsedSeats = (postSeats.toLongOrNull() ?: 8L).coerceIn(1L, 100L)
                                val parsedCrown = (postCrownSeats.toLongOrNull() ?: defaultCrownSeatsForTotal(parsedSeats.toInt()).toLong())
                                    .coerceIn(0L, parsedSeats.coerceAtMost(12L))
                                onSaveLivePost(
                                    null,
                                    chosenHost,
                                    postTitle,
                                    postCategory,
                                    postCoverKey,
                                    postRoomType,
                                    parsedSeats,
                                    postViewers.toLongOrNull() ?: 100L,
                                    0L,
                                    "LIVE",
                                    parsedCrown
                                )
                                postTitle = ""
                            }
                        },
                        enabled = chosenHost != null && postTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_publish_live_post_button")
                    ) {
                        Icon(Icons.Filled.LiveTv, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Live Stream Post", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (chosenHost != null) {
                                onPublishPresetAudioRooms(chosenHost)
                            }
                        },
                        enabled = chosenHost != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_publish_all_audio_rooms_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Auto-Create All Audio Rooms (4/6/8/10/20/30/50/100)", color = StarGold)
                    }
                }
            }
        }

        // SECTION C: LIVE STREAM POSTS LIST (EDIT / JOIN / END)
        item {
            Text("Live Stream Posts (${rooms.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(rooms, key = { "post_${it.id}" }) { room ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoomCoverImage(
                            coverKey = room.coverKey,
                            contentDescription = room.title,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.title, fontWeight = FontWeight.Bold)
                            Text(
                                "${room.hostName} • ${room.category} • ${room.roomType}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow
                            )
                            Text(
                                "${room.status} • ${room.viewerCount} viewers • ${room.maxGuestSeats} seats (${room.resolvedCrownSeats()} crown)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editingRoom = room }) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Post")
                        }
                        if (room.status == "LIVE") {
                            OutlinedButton(onClick = { onOpenRoom(room.id) }) { Text("Open") }
                            Button(
                                onClick = { onForceEndRoom(room.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                            ) { Text("End") }
                        }
                    }
                }
            }
        }

        // SECTION D: HOSTS DIRECTORY (EDITABLE)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Hosts Directory (${displayedHosts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilterChip(
                    selected = showHostsOnly,
                    onClick = { showHostsOnly = !showHostsOnly },
                    label = { Text(if (showHostsOnly) "Hosts Only" else "All Users") }
                )
            }
        }
        items(displayedHosts, key = { "host_${it.userId}" }) { host ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        UserAvatar(host.avatarUrl, host.displayName, size = 44.dp, online = host.online)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(host.displayName, fontWeight = FontWeight.Bold)
                            Text("${host.starId} • ${host.role} • ${host.accountStatus}", style = MaterialTheme.typography.labelSmall)
                            Text("${host.coins} Coins • ${host.diamonds} Earned", style = MaterialTheme.typography.labelSmall, color = StarGold)
                        }
                    }
                    OutlinedButton(onClick = { editingHost = host }) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
            }
        }
    }

    // EDIT HOST DIALOG
    if (editingHost != null) {
        val target = editingHost!!
        var editName by remember(target.userId) { mutableStateOf(target.displayName) }
        var editStarId by remember(target.userId) { mutableStateOf(target.starId) }
        var editBio by remember(target.userId) { mutableStateOf(target.bio) }
        var editAvatar by remember(target.userId) { mutableStateOf(target.avatarUrl) }
        var editRole by remember(target.userId) { mutableStateOf(target.role) }
        var editCoins by remember(target.userId) { mutableStateOf(target.coins.toString()) }
        var editEarned by remember(target.userId) { mutableStateOf(target.diamonds.toString()) }
        var editOnline by remember(target.userId) { mutableStateOf(target.online) }

        AlertDialog(
            onDismissRequest = { editingHost = null },
            title = { Text("Edit Host: ${target.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Host Name") }, singleLine = true)
                    OutlinedTextField(value = editStarId, onValueChange = { editStarId = it }, label = { Text("Star ID") }, singleLine = true)
                    OutlinedTextField(value = editBio, onValueChange = { editBio = it }, label = { Text("Bio") }, singleLine = true)
                    OutlinedTextField(value = editAvatar, onValueChange = { editAvatar = it }, label = { Text("Avatar URL") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editCoins,
                            onValueChange = { editCoins = it.filter { c -> c.isDigit() } },
                            label = { Text("Coins") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editEarned,
                            onValueChange = { editEarned = it.filter { c -> c.isDigit() } },
                            label = { Text("Earned Coins") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("HOST", "AGENCY_OWNER", "USER")) { r ->
                            FilterChip(selected = editRole == r, onClick = { editRole = r }, label = { Text(r) })
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Online")
                        Switch(checked = editOnline, onCheckedChange = { editOnline = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveHost(
                            target.userId,
                            editName,
                            editStarId,
                            editBio,
                            editAvatar,
                            editRole,
                            editCoins.toLongOrNull() ?: target.coins,
                            editEarned.toLongOrNull() ?: target.diamonds,
                            editOnline,
                            target.accountStatus
                        ) {}
                        editingHost = null
                    },
                    enabled = editName.isNotBlank()
                ) { Text("Save Host") }
            },
            dismissButton = {
                TextButton(onClick = { editingHost = null }) { Text("Cancel") }
            }
        )
    }

    // EDIT LIVE STREAM POST DIALOG
    if (editingRoom != null) {
        val room = editingRoom!!
        var editTitle by remember(room.id) { mutableStateOf(room.title) }
        var editCategory by remember(room.id) { mutableStateOf(room.category) }
        var editCover by remember(room.id) { mutableStateOf(room.coverKey) }
        var editFormat by remember(room.id) { mutableStateOf(room.roomType) }
        var editViewers by remember(room.id) { mutableStateOf(room.viewerCount.toString()) }
        var editSeats by remember(room.id) { mutableStateOf(room.maxGuestSeats.toString()) }
        var editCrownSeats by remember(room.id) { mutableStateOf(room.resolvedCrownSeats().toString()) }
        var editStatus by remember(room.id) { mutableStateOf(room.status) }
        var editHostId by remember(room.id) { mutableStateOf(room.hostId) }

        AlertDialog(
            onDismissRequest = { editingRoom = null },
            title = { Text("Edit Live Stream Post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Post Title") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(orderedHosts, key = { it.userId }) { h ->
                            FilterChip(selected = editHostId == h.userId, onClick = { editHostId = h.userId }, label = { Text(h.displayName) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LIVE_CATEGORIES) { cat ->
                            FilterChip(selected = editCategory == cat, onClick = { editCategory = cat }, label = { Text(cat) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LIVE_FORMATS) { (k, label) ->
                            FilterChip(selected = editFormat == k, onClick = { editFormat = k }, label = { Text(label) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(LIVE_COVERS) { cov ->
                            FilterChip(selected = editCover == cov, onClick = { editCover = cov }, label = { Text(cov) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editViewers,
                            onValueChange = { editViewers = it.filter { c -> c.isDigit() } },
                            label = { Text("Viewers") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editSeats,
                            onValueChange = { editSeats = it.filter { c -> c.isDigit() } },
                            label = { Text("Seats (1-100)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editCrownSeats,
                            onValueChange = { editCrownSeats = it.filter { c -> c.isDigit() } },
                            label = { Text("Crown") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("LIVE", "ENDED").forEach { st ->
                            FilterChip(
                                selected = editStatus == st,
                                onClick = { editStatus = st },
                                label = { Text(st) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hostObj = orderedHosts.firstOrNull { it.userId == editHostId } ?: UserProfile(
                            userId = room.hostId,
                            starId = room.hostStarId,
                            displayName = room.hostName,
                            avatarUrl = room.hostAvatarUrl
                        )
                        val parsedSeats = (editSeats.toLongOrNull() ?: room.maxGuestSeats).coerceIn(1L, 100L)
                        val parsedCrown = (editCrownSeats.toLongOrNull() ?: room.resolvedCrownSeats().toLong())
                            .coerceIn(0L, parsedSeats.coerceAtMost(12L))
                        onSaveLivePost(
                            room.id,
                            hostObj,
                            editTitle,
                            editCategory,
                            editCover,
                            editFormat,
                            parsedSeats,
                            editViewers.toLongOrNull() ?: room.viewerCount,
                            room.totalDiamondsEarned,
                            editStatus,
                            parsedCrown
                        )
                        editingRoom = null
                    },
                    enabled = editTitle.isNotBlank()
                ) { Text("Save Post") }
            },
            dismissButton = {
                TextButton(onClick = { editingRoom = null }) { Text("Cancel") }
            }
        )
    }
}
