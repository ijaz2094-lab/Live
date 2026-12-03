package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminUsersTab(
    users: List<UserProfile>,
    onSetStatus: (String, String) -> Unit,
    onSetRole: (String, String) -> Unit,
    onSetLevel: (String, Long) -> Unit,
    onSetHostVerified: (String, Boolean) -> Unit,
    onAdjustWallet: (String, Long, Long, String) -> Unit,
    onUpdateFullUser: (
        uid: String,
        displayName: String,
        username: String,
        starId: String,
        bio: String,
        gender: String,
        userLevel: Long,
        role: String,
        accountStatus: String,
        online: Boolean,
        hostVerified: Boolean,
        faceVerified: Boolean,
        agencyId: String
    ) -> Unit,
    onSendDirectNotification: (String, String, String) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") }
    var walletUser by remember { mutableStateOf<UserProfile?>(null) }
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }
    var notifyUser by remember { mutableStateOf<UserProfile?>(null) }
    var confirmDeleteUser by remember { mutableStateOf<UserProfile?>(null) }

    val filters = listOf("ALL", "ONLINE", "HOSTS", "VERIFIED", "WOMEN", "MEN", "SUSPENDED", "BANNED")
    val filtered = remember(users, query, filterMode) {
        users.filter { u ->
            val matchesQuery = query.isBlank() ||
                u.displayName.contains(query, true) ||
                u.username.contains(query, true) ||
                u.starId.contains(query, true) ||
                u.userId.contains(query, true)
            val matchesFilter = when (filterMode) {
                "ONLINE" -> u.online && u.accountStatus == "ACTIVE"
                "HOSTS" -> u.role == "HOST" || u.role == "AGENCY_OWNER"
                "VERIFIED" -> u.hostVerified
                "WOMEN" -> u.gender.equals("FEMALE", ignoreCase = true)
                "MEN" -> u.gender.equals("MALE", ignoreCase = true)
                "SUSPENDED" -> u.accountStatus == "SUSPENDED"
                "BANNED" -> u.accountStatus == "BANNED"
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search users by name, @username, Star ID, or UID") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("admin_users_search_input")
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(filters) { f ->
                FilterChip(
                    selected = filterMode == f,
                    onClick = { filterMode = f },
                    label = { Text(f) },
                    modifier = Modifier.testTag("admin_users_filter_$f")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.userId }) { user ->
                val level = user.effectiveLevel()
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                UserAvatar(user.avatarUrl, user.displayName, size = 44.dp, online = user.online)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = user.displayName + if (user.username.isNotBlank()) " (@${user.username})" else "",
                                        fontWeight = FontWeight.Bold
                                    )
                                    val genderStr = user.gender.ifBlank { "UNSET" }
                                    Text(
                                        text = "${user.starId} • $genderStr • Lv. $level • ${user.role}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanGlow
                                    )
                                    Text(
                                        text = "Status: ${user.accountStatus} • Face: ${if (user.faceVerified) "✓" else "✗"} • Host: ${if (user.hostVerified) "✓" else "✗"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (user.accountStatus) {
                                            "BANNED" -> CoralPulse
                                            "SUSPENDED" -> StarGold
                                            else -> EmeraldLive
                                        }
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${user.coins} Coins", color = StarGold, fontWeight = FontWeight.Bold)
                                Text("${user.diamonds} Earned", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(
                                onClick = { editingUser = user },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                modifier = Modifier.testTag("admin_edit_full_user_${user.userId}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Full Edit")
                            }
                            OutlinedButton(
                                onClick = { walletUser = user },
                                modifier = Modifier.testTag("admin_wallet_user_${user.userId}")
                            ) {
                                Text("Coins +/-")
                            }
                            OutlinedButton(
                                onClick = { notifyUser = user },
                                modifier = Modifier.testTag("admin_notify_user_${user.userId}")
                            ) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Alert")
                            }
                            OutlinedButton(onClick = { onSetLevel(user.userId, (level + 1L).coerceAtMost(500L)) }) {
                                Text("+1 Lv")
                            }
                            if (level < 5L) {
                                OutlinedButton(onClick = { onSetLevel(user.userId, 5L) }) {
                                    Text("Lv.5")
                                }
                            }
                            Button(
                                onClick = { onSetHostVerified(user.userId, !user.hostVerified) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (user.hostVerified) CoralPulse else EmeraldLive
                                )
                            ) {
                                Text(if (user.hostVerified) "Unverify" else "Verify Host")
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("USER", "HOST", "AGENCY_OWNER", "ADMIN").forEach { role ->
                                FilterChip(
                                    selected = user.role == role,
                                    onClick = { onSetRole(user.userId, role) },
                                    label = { Text(role) }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (user.accountStatus != "ACTIVE") {
                                Button(
                                    onClick = { onSetStatus(user.userId, "ACTIVE") },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Activate") }
                            } else {
                                OutlinedButton(
                                    onClick = { onSetStatus(user.userId, "SUSPENDED") },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Suspend") }
                                Button(
                                    onClick = { onSetStatus(user.userId, "BANNED") },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Ban") }
                            }
                            OutlinedButton(
                                onClick = { confirmDeleteUser = user },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                                modifier = Modifier.testTag("admin_delete_user_${user.userId}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete user", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (walletUser != null) {
        val target = walletUser!!
        var coinsDelta by remember(target.userId) { mutableStateOf("1000") }
        var diamondsDelta by remember(target.userId) { mutableStateOf("0") }
        var reason by remember(target.userId) { mutableStateOf("Super Admin adjustment") }
        AlertDialog(
            onDismissRequest = { walletUser = null },
            title = { Text("Adjust ${target.displayName} Wallet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = coinsDelta,
                        onValueChange = { coinsDelta = it },
                        label = { Text("Coins Delta (+ or -)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = diamondsDelta,
                        onValueChange = { diamondsDelta = it },
                        label = { Text("Earned Diamonds Delta (+ or -)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason / Note") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAdjustWallet(
                        target.userId,
                        coinsDelta.toLongOrNull() ?: 0L,
                        diamondsDelta.toLongOrNull() ?: 0L,
                        reason
                    )
                    walletUser = null
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { walletUser = null }) { Text("Cancel") }
            }
        )
    }

    if (editingUser != null) {
        val u = editingUser!!
        var name by remember(u.userId) { mutableStateOf(u.displayName) }
        var username by remember(u.userId) { mutableStateOf(u.username) }
        var starId by remember(u.userId) { mutableStateOf(u.starId) }
        var bio by remember(u.userId) { mutableStateOf(u.bio) }
        var gender by remember(u.userId) { mutableStateOf(u.gender) }
        var levelInput by remember(u.userId) { mutableStateOf(u.effectiveLevel().toString()) }
        var role by remember(u.userId) { mutableStateOf(u.role) }
        var status by remember(u.userId) { mutableStateOf(u.accountStatus) }
        var online by remember(u.userId) { mutableStateOf(u.online) }
        var hostVerified by remember(u.userId) { mutableStateOf(u.hostVerified) }
        var faceVerified by remember(u.userId) { mutableStateOf(u.faceVerified) }
        var agencyId by remember(u.userId) { mutableStateOf(u.agencyId) }

        AlertDialog(
            onDismissRequest = { editingUser = null },
            title = { Text("Full Control: ${u.displayName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("@username") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = starId, onValueChange = { starId = it }, label = { Text("Star ID") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = levelInput,
                            onValueChange = { levelInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Level (1-500)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2)
                    OutlinedTextField(value = agencyId, onValueChange = { agencyId = it }, label = { Text("Agency ID (optional)") }, singleLine = true)

                    Text("Gender", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("" to "Unset", "FEMALE" to "Woman", "MALE" to "Man")) { (code, label) ->
                            FilterChip(selected = gender == code, onClick = { gender = code }, label = { Text(label) })
                        }
                    }

                    Text("Role", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("USER", "HOST", "AGENCY_OWNER", "ADMIN")) { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r) })
                        }
                    }

                    Text("Account Status", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("ACTIVE", "SUSPENDED", "BANNED")) { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }

                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Online Presence")
                        Switch(checked = online, onCheckedChange = { online = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Host Verified Badge")
                        Switch(checked = hostVerified, onCheckedChange = { hostVerified = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Face Verified")
                        Switch(checked = faceVerified, onCheckedChange = { faceVerified = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateFullUser(
                            u.userId,
                            name,
                            username,
                            starId,
                            bio,
                            gender,
                            (levelInput.toLongOrNull() ?: u.userLevel).coerceIn(1L, 500L),
                            role,
                            status,
                            online,
                            hostVerified,
                            faceVerified,
                            agencyId
                        )
                        editingUser = null
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                ) { Text("Save Profile") }
            },
            dismissButton = {
                TextButton(onClick = { editingUser = null }) { Text("Cancel") }
            }
        )
    }

    if (notifyUser != null) {
        val target = notifyUser!!
        var title by remember(target.userId) { mutableStateOf("Admin Notice") }
        var body by remember(target.userId) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { notifyUser = null },
            title = { Text("Send Alert to ${target.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && body.isNotBlank()) {
                            onSendDirectNotification(target.userId, title, body)
                            notifyUser = null
                        }
                    },
                    enabled = title.isNotBlank() && body.isNotBlank()
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { notifyUser = null }) { Text("Cancel") }
            }
        )
    }

    if (confirmDeleteUser != null) {
        val target = confirmDeleteUser!!
        AlertDialog(
            onDismissRequest = { confirmDeleteUser = null },
            title = { Text("Delete User Profile?") },
            text = {
                Surface(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "Permanently remove ${target.displayName} (${target.starId}) from the platform directory?",
                        modifier = Modifier.padding(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target.userId)
                        confirmDeleteUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteUser = null }) { Text("Cancel") }
            }
        )
    }
}
