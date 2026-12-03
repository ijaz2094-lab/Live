package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import com.example.data.model.Agency
import com.example.data.model.AgencyInvitation
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricChip
import com.example.ui.components.UserAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyScreen(
    strings: AppStrings,
    currentUser: UserProfile,
    agencies: List<Agency>,
    activeUsers: List<UserProfile>,
    incomingInvitations: List<AgencyInvitation>,
    sentInvitations: List<AgencyInvitation>,
    agenciesEnabled: Boolean = true,
    onCreateAgency: (name: String, desc: String, commissionPercent: Long) -> Unit,
    onInviteHost: (Agency, UserProfile) -> Unit,
    onRespondInvitation: (AgencyInvitation, Boolean) -> Unit,
    onJoinByCode: (String) -> Unit
) {
    val myAgency = agencies.firstOrNull { it.id == currentUser.agencyId || it.ownerId == currentUser.userId }
    val isOwner = myAgency?.ownerId == currentUser.userId

    var showCreateDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var inviteCodeInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(strings.agency, fontWeight = FontWeight.Bold) })
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (myAgency != null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Business, contentDescription = null, tint = StarGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(myAgency.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                }
                                Surface(color = EmeraldLive.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = if (isOwner) "OWNER" else "HOST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldLive,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(myAgency.description.ifBlank { "Official Live Star Talent Agency" }, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricChip(Icons.Filled.MonetizationOn, "${myAgency.totalEarningsDiamonds} Coins", StarGold)
                                MetricChip(Icons.Filled.Business, "${myAgency.commissionRatePercent}% Comm.", StarGold)
                            }
                            Text("Invite Code: ${myAgency.inviteCode} • Total Hosts: ${myAgency.hostCount}", style = MaterialTheme.typography.labelMedium, color = CyanGlow)

                            if (isOwner) {
                                Button(
                                    onClick = { showInviteDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("invite_host_button")
                                ) {
                                    Icon(Icons.Filled.GroupAdd, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Invite Host to Agency")
                                }
                            }
                        }
                    }
                }

                // Host Performance Reports
                item {
                    Text("Host Performance Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                val agencyHosts = activeUsers.filter { it.agencyId == myAgency.id }
                if (agencyHosts.isEmpty()) {
                    item { EmptyStateCard("No hosts in agency yet", "Share code ${myAgency.inviteCode} or invite creators!") }
                } else {
                    items(agencyHosts, key = { it.userId }) { host ->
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
                                        Text("${host.starId} • Followers: ${host.followersCount}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${host.diamonds} Coins", color = StarGold, fontWeight = FontWeight.Bold)
                                    Text("${host.totalGiftsReceived} Gifts", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                                }
                            }
                        }
                    }
                }

                if (isOwner && sentInvitations.isNotEmpty()) {
                    item {
                        Text("Sent Host Invitations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(sentInvitations, key = { it.id }) { inv ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text("Invited ${inv.targetUserName}", fontWeight = FontWeight.SemiBold)
                                Text(inv.status, color = StarGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // No agency yet: Create or Join
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Launch Your Talent Agency", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (agenciesEnabled) {
                                    "Recruit Live Star hosts, track host performance, and earn automatic commission coins on every gift."
                                } else {
                                    "New agency registrations are temporarily paused by the Super Admin."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = { showCreateDialog = true },
                                enabled = agenciesEnabled,
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("create_agency_button")
                            ) {
                                Text(if (agenciesEnabled) "Create Agency" else "Agency Registration Paused")
                            }
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Join an Agency via Invite Code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = inviteCodeInput,
                                onValueChange = { inviteCodeInput = it },
                                label = { Text("Agency Invite Code (e.g. LS8A3F)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onJoinByCode(inviteCodeInput)
                                    inviteCodeInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Join Agency")
                            }
                        }
                    }
                }

                val pendingInvites = incomingInvitations.filter { it.status == "PENDING" }
                if (pendingInvites.isNotEmpty()) {
                    item {
                        Text("Pending Invitations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(pendingInvites, key = { it.id }) { inv ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(inv.agencyName, fontWeight = FontWeight.Bold)
                                    Text("Invited you as a Host", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onRespondInvitation(inv, false) }) { Text("Decline") }
                                    Button(
                                        onClick = { onRespondInvitation(inv, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive)
                                    ) { Text("Accept") }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Top Active Agencies", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (agencies.isEmpty()) {
                item { EmptyStateCard("No agencies registered yet", "Be the first to establish a Live Star agency!") }
            } else {
                items(agencies, key = { it.id }) { agency ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(agency.name, fontWeight = FontWeight.Bold)
                                Text("Owner: ${agency.ownerName} • Hosts: ${agency.hostCount}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text("${agency.totalEarningsDiamonds} Coins", color = StarGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var rate by remember { mutableStateOf("10") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Talent Agency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Agency Name") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    OutlinedTextField(
                        value = rate,
                        onValueChange = { rate = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Commission Rate % (0-50)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val r = (rate.toLongOrNull() ?: 10L).coerceIn(0L, 50L)
                    onCreateAgency(name, desc, r)
                    showCreateDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showInviteDialog && myAgency != null) {
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("Invite Creator as Host") },
            text = {
                val candidates = activeUsers.filter { it.userId != currentUser.userId && it.agencyId != myAgency.id }
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    items(candidates, key = { it.userId }) { candidate ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onInviteHost(myAgency, candidate)
                                    showInviteDialog = false
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            UserAvatar(candidate.avatarUrl, candidate.displayName, size = 36.dp, online = candidate.online)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(candidate.displayName, fontWeight = FontWeight.SemiBold)
                                Text(candidate.starId, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInviteDialog = false }) { Text("Close") }
            }
        )
    }
}
