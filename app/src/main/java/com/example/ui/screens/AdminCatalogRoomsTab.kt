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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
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
import com.example.data.model.LiveRoom
import com.example.data.model.PromoBanner
import com.example.data.model.RechargePackage
import com.example.data.model.VirtualGift
import com.example.ui.components.GiftBadge
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminRoomsAndBannersTab(
    rooms: List<LiveRoom>,
    banners: List<PromoBanner>,
    onOpenRoom: (String) -> Unit,
    onForceEndRoom: (String) -> Unit,
    onForceEndPk: (String) -> Unit,
    onUpdateRoomLock: (String, Boolean, String, Boolean) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onCreateBanner: (String, String, String, String, Boolean) -> Unit,
    onUpdateBanner: (String, String, String, String, String, Boolean) -> Unit,
    onToggleBanner: (String, Boolean) -> Unit,
    onDeleteBanner: (String) -> Unit
) {
    var roomQuery by remember { mutableStateOf("") }
    var roomFilter by remember { mutableStateOf("ALL") }
    var lockEditingRoom by remember { mutableStateOf<LiveRoom?>(null) }
    var confirmDeleteRoom by remember { mutableStateOf<LiveRoom?>(null) }

    var bannerTitle by remember { mutableStateOf("") }
    var bannerSubtitle by remember { mutableStateOf("") }
    var bannerImageKey by remember { mutableStateOf("stage") }
    var bannerActionRoute by remember { mutableStateOf("discover") }
    var editingBanner by remember { mutableStateOf<PromoBanner?>(null) }

    val imageThemes = listOf("stage", "music", "party", "singer", "hostess")
    val actionRoutes = listOf(
        "discover" to "Home Feed",
        "wallet" to "Coin Wallet",
        "host_verification" to "Host Verify",
        "rewards" to "Reward Center",
        "games" to "5 Coin Games"
    )
    val roomFilters = listOf("ALL", "LIVE", "PK ACTIVE", "LOCKED", "AUDIO", "ENDED")

    val filteredRooms = remember(rooms, roomQuery, roomFilter) {
        rooms.filter { r ->
            val matchesQuery = roomQuery.isBlank() ||
                r.title.contains(roomQuery, true) ||
                r.hostName.contains(roomQuery, true) ||
                r.hostStarId.contains(roomQuery, true)
            val matchesFilter = when (roomFilter) {
                "LIVE" -> r.status == "LIVE"
                "PK ACTIVE" -> r.pkActive
                "LOCKED" -> r.roomLocked
                "AUDIO" -> r.roomType == "PARTY_VOICE"
                "ENDED" -> r.status == "ENDED"
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Live, Audio & PK Room Control (${filteredRooms.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            OutlinedTextField(
                value = roomQuery,
                onValueChange = { roomQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search rooms by title or host...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(roomFilters) { rf ->
                    FilterChip(
                        selected = roomFilter == rf,
                        onClick = { roomFilter = rf },
                        label = { Text(rf) }
                    )
                }
            }
        }
        items(filteredRooms, key = { it.id }) { room ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.title, fontWeight = FontWeight.Bold)
                            Text(
                                "${room.hostName} • ${room.roomType} • ${room.status} • ${room.viewerCount} viewers",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow
                            )
                            Text(
                                "Earned: ${room.totalDiamondsEarned} Coins • Seats: ${room.maxGuestSeats}" +
                                    if (room.pkActive) " • PK vs ${room.pkOpponentName}" else "" +
                                    if (room.roomLocked) " • 🔒 Password: ${room.roomPassword}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (room.pkActive || room.roomLocked) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (room.status == "LIVE") {
                            OutlinedButton(onClick = { onOpenRoom(room.id) }) { Text("Join") }
                        }
                        if (room.pkActive) {
                            Button(
                                onClick = { onForceEndPk(room.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                modifier = Modifier.testTag("admin_end_pk_${room.id}")
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("End PK")
                            }
                        }
                        OutlinedButton(
                            onClick = { lockEditingRoom = room },
                            modifier = Modifier.testTag("admin_lock_room_${room.id}")
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (room.roomLocked) "Lock Settings" else "Lock Room")
                        }
                        if (room.status == "LIVE") {
                            Button(
                                onClick = { onForceEndRoom(room.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                            ) { Text("End Stream") }
                        }
                        OutlinedButton(
                            onClick = { confirmDeleteRoom = room },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                            modifier = Modifier.testTag("admin_delete_room_${room.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete room", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Banner Writer & Promo Manager", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = bannerTitle,
                        onValueChange = { bannerTitle = it },
                        label = { Text("Banner Headline") },
                        placeholder = { Text("e.g. Mega Coin Offer: 10,000 Coins ₹300!") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_banner_title_input")
                    )
                    OutlinedTextField(
                        value = bannerSubtitle,
                        onValueChange = { bannerSubtitle = it },
                        label = { Text("Write Banner Text / Announcement") },
                        placeholder = { Text("Write any message to display on Home & Inbox banner...") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_banner_subtitle_input")
                    )
                    Text("Banner Theme", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        imageThemes.forEach { key ->
                            FilterChip(
                                selected = bannerImageKey == key,
                                onClick = { bannerImageKey = key },
                                label = { Text(key.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Text("Tap Destination", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        actionRoutes.forEach { (route, label) ->
                            FilterChip(
                                selected = bannerActionRoute == route,
                                onClick = { bannerActionRoute = route },
                                label = { Text(label) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (bannerTitle.isNotBlank() && bannerSubtitle.isNotBlank()) {
                                onCreateBanner(bannerTitle.trim(), bannerSubtitle.trim(), bannerImageKey, bannerActionRoute, true)
                                bannerTitle = ""
                                bannerSubtitle = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_publish_banner_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Write & Run Banner", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(banners, key = { it.id }) { banner ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(banner.title, fontWeight = FontWeight.Bold)
                            Text(banner.subtitle, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Theme: ${banner.imageKey} • Action: ${banner.actionRoute} • ${if (banner.active) "RUNNING" else "PAUSED"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (banner.active) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = banner.active,
                            onCheckedChange = { onToggleBanner(banner.id, it) },
                            modifier = Modifier.testTag("admin_banner_switch_${banner.id}")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { editingBanner = banner },
                            modifier = Modifier.testTag("admin_edit_banner_${banner.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit banner", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onDeleteBanner(banner.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                            modifier = Modifier.testTag("admin_delete_banner_${banner.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete banner", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    lockEditingRoom?.let { target ->
        var locked by remember(target.id) { mutableStateOf(target.roomLocked) }
        var password by remember(target.id) { mutableStateOf(target.roomPassword) }
        var twoUser by remember(target.id) { mutableStateOf(target.privateTwoUserOnly) }
        AlertDialog(
            onDismissRequest = { lockEditingRoom = null },
            title = { Text("Room Privacy & Lock: ${target.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Password Lock Active", fontWeight = FontWeight.SemiBold)
                        Switch(checked = locked, onCheckedChange = { locked = it })
                    }
                    if (locked) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it.take(32) },
                            label = { Text("Room Password") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("2-User Private Limit (Host + 1)")
                            Switch(checked = twoUser, onCheckedChange = { twoUser = it })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateRoomLock(target.id, locked, password, twoUser)
                        lockEditingRoom = null
                    },
                    enabled = !locked || password.isNotBlank()
                ) { Text("Save Lock") }
            },
            dismissButton = {
                TextButton(onClick = { lockEditingRoom = null }) { Text("Cancel") }
            }
        )
    }

    confirmDeleteRoom?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteRoom = null },
            title = { Text("Delete Room?") },
            text = { Text("Remove '${target.title}' (${target.hostName}) permanently?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRoom(target.id)
                        confirmDeleteRoom = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteRoom = null }) { Text("Cancel") }
            }
        )
    }

    editingBanner?.let { target ->
        var editTitle by remember(target.id) { mutableStateOf(target.title) }
        var editSubtitle by remember(target.id) { mutableStateOf(target.subtitle) }
        var editImageKey by remember(target.id) { mutableStateOf(target.imageKey.ifBlank { "stage" }) }
        var editRoute by remember(target.id) { mutableStateOf(target.actionRoute.ifBlank { "discover" }) }
        var editActive by remember(target.id) { mutableStateOf(target.active) }
        AlertDialog(
            onDismissRequest = { editingBanner = null },
            title = { Text("Edit Banner", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Banner Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editSubtitle, onValueChange = { editSubtitle = it }, label = { Text("Banner Text / Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Text("Theme", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(imageThemes) { key ->
                            FilterChip(selected = editImageKey == key, onClick = { editImageKey = key }, label = { Text(key) })
                        }
                    }
                    Text("Destination", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(actionRoutes) { (route, label) ->
                            FilterChip(selected = editRoute == route, onClick = { editRoute = route }, label = { Text(label) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Run Banner Live", fontWeight = FontWeight.SemiBold)
                        Switch(checked = editActive, onCheckedChange = { editActive = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitle.isNotBlank() && editSubtitle.isNotBlank()) {
                            onUpdateBanner(target.id, editTitle.trim(), editSubtitle.trim(), editImageKey, editRoute, editActive)
                            editingBanner = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                ) { Text("Save Banner") }
            },
            dismissButton = {
                TextButton(onClick = { editingBanner = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminGiftsAndPackagesTab(
    gifts: List<VirtualGift>,
    packages: List<RechargePackage>,
    onSaveGift: (String?, String, String, Long, Long, String, Boolean, Boolean, Boolean) -> Unit,
    onDeleteGift: (String) -> Unit,
    onSavePackage: (String?, String, Long, Long, Double, String, Boolean) -> Unit,
    onDeletePackage: (String) -> Unit
) {
    var giftName by remember { mutableStateOf("") }
    var giftCategory by remember { mutableStateOf("Lucky") }
    var giftPrice by remember { mutableStateOf("100") }
    var giftEarnedValue by remember { mutableStateOf("80") }
    var giftIcon by remember { mutableStateOf("crown") }
    var giftLuckyReturn by remember { mutableStateOf(true) }
    var giftUnlit by remember { mutableStateOf(false) }
    var editingGift by remember { mutableStateOf<VirtualGift?>(null) }

    var pkgTitle by remember { mutableStateOf("") }
    var pkgCoins by remember { mutableStateOf("10000") }
    var pkgBonusCoins by remember { mutableStateOf("0") }
    var pkgPriceRupees by remember { mutableStateOf("300") }
    var pkgBadge by remember { mutableStateOf("Custom") }
    var editingPkg by remember { mutableStateOf<RechargePackage?>(null) }

    val giftIcons = listOf(
        "pop_pass", "crown", "hippo", "bear", "diamond", "swan",
        "grapes", "cherry", "kiss", "rose", "clap", "lollipop",
        "heart", "rocket", "castle", "coin"
    )
    val giftCategories = listOf("New", "Gift", "Lucky", "Lucky Play", "Engagement", "Fan Club", "Privilege")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Gift Catalog Management (Create / Edit / Delete)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(value = giftName, onValueChange = { giftName = it }, label = { Text("New Gift Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = giftPrice,
                            onValueChange = { giftPrice = it.filter { c -> c.isDigit() } },
                            label = { Text("Coin Price") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = giftEarnedValue,
                            onValueChange = { giftEarnedValue = it.filter { c -> c.isDigit() } },
                            label = { Text("Host Earned Value") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(giftCategories) { cat ->
                            FilterChip(selected = giftCategory == cat, onClick = { giftCategory = cat }, label = { Text(cat) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(giftIcons) { key ->
                            FilterChip(selected = giftIcon == key, onClick = { giftIcon = key }, label = { Text(key) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Lucky Return Award", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = giftLuckyReturn,
                            onCheckedChange = { giftLuckyReturn = it },
                            modifier = Modifier.testTag("admin_create_gift_lucky_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Mark as Unlit (Gallery Lock)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = giftUnlit,
                            onCheckedChange = { giftUnlit = it },
                            modifier = Modifier.testTag("admin_create_gift_unlit_switch")
                        )
                    }
                    Button(
                        onClick = {
                            val price = (giftPrice.toLongOrNull() ?: 50L).coerceAtLeast(1L)
                            val earned = (giftEarnedValue.toLongOrNull() ?: (price * 8L / 10L)).coerceAtLeast(1L)
                            if (giftName.isNotBlank()) {
                                onSaveGift(null, giftName, giftCategory, price, earned, giftIcon, true, giftLuckyReturn, giftUnlit)
                                giftName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_create_gift_button")
                    ) { Text("Create Virtual Gift") }
                }
            }
        }
        items(gifts, key = { it.id }) { gift ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            GiftBadge(iconKey = gift.iconKey, size = 40.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${gift.name} (${gift.category})", fontWeight = FontWeight.Bold)
                                    if (gift.luckyReturnEnabled) {
                                        Surface(color = StarGold.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = "Lucky",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StarGold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (gift.unlit) {
                                        Surface(color = ElectricViolet.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = "Unlit",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanGlow,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text("${gift.coinPrice} Coins → ${gift.diamondValue} Earned", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                            }
                        }
                        Switch(
                            checked = gift.active,
                            onCheckedChange = {
                                onSaveGift(
                                    gift.id,
                                    gift.name,
                                    gift.category,
                                    gift.coinPrice,
                                    gift.diamondValue,
                                    gift.iconKey,
                                    it,
                                    gift.luckyReturnEnabled,
                                    gift.unlit
                                )
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { editingGift = gift },
                            modifier = Modifier.testTag("admin_edit_gift_${gift.id}")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit gift", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onDeleteGift(gift.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                            modifier = Modifier.testTag("admin_delete_gift_${gift.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete gift", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Coin Package Creator & Editor (₹ Rate)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        item {
            val previewRupees = (pkgPriceRupees.toDoubleOrNull() ?: 300.0).coerceAtLeast(1.0)
            val previewUsd = ((previewRupees / 300.0) * 0.99).coerceAtLeast(0.49)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = pkgTitle,
                        onValueChange = { pkgTitle = it },
                        label = { Text("Package Title") },
                        placeholder = { Text("e.g. Starter 10K Pack") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_pkg_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = pkgCoins,
                            onValueChange = { pkgCoins = it.filter { c -> c.isDigit() } },
                            label = { Text("Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_pkg_coins_input")
                        )
                        OutlinedTextField(
                            value = pkgBonusCoins,
                            onValueChange = { pkgBonusCoins = it.filter { c -> c.isDigit() } },
                            label = { Text("Bonus Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = pkgPriceRupees,
                            onValueChange = { pkgPriceRupees = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Price (₹ Rupees)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_pkg_rupees_input")
                        )
                        OutlinedTextField(
                            value = pkgBadge,
                            onValueChange = { pkgBadge = it },
                            label = { Text("Badge") },
                            placeholder = { Text("Hot / Best Value") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Rate Preview: ₹${previewRupees.roundToInt()} (≈ $${"%.2f".format(previewUsd)} USD)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow
                    )
                    Button(
                        onClick = {
                            val c = (pkgCoins.toLongOrNull() ?: 10000L).coerceAtLeast(1L)
                            val b = (pkgBonusCoins.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                            val rupees = (pkgPriceRupees.toDoubleOrNull() ?: 300.0).coerceAtLeast(1.0)
                            val usd = ((rupees / 300.0) * 0.99).coerceAtLeast(0.49)
                            val title = pkgTitle.trim().ifBlank { "$c Coins Pack" }
                            onSavePackage(null, title, c, b, usd, pkgBadge.trim().ifBlank { "Custom" }, true)
                            pkgTitle = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_create_package_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Coin Package", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(packages, key = { it.id }) { pkg ->
            val priceRs = ((pkg.priceUsd / 0.99) * 300.0).roundToInt()
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(pkg.title, fontWeight = FontWeight.Bold)
                                if (pkg.badge.isNotBlank()) {
                                    Surface(color = StarGold.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                        Text(pkg.badge, style = MaterialTheme.typography.labelSmall, color = StarGold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text(
                                text = "${pkg.coins} + ${pkg.bonusCoins} bonus • ₹$priceRs ($${"%.2f".format(pkg.priceUsd)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanGlow
                            )
                        }
                        Switch(
                            checked = pkg.active,
                            onCheckedChange = {
                                onSavePackage(pkg.id, pkg.title, pkg.coins, pkg.bonusCoins, pkg.priceUsd, pkg.badge, it)
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { editingPkg = pkg }, modifier = Modifier.testTag("admin_edit_pkg_${pkg.id}")) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit package", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onDeletePackage(pkg.id) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPulse),
                            modifier = Modifier.testTag("admin_delete_pkg_${pkg.id}")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete package", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    editingGift?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.name) }
        var editCat by remember(target.id) { mutableStateOf(target.category.ifBlank { "Lucky" }) }
        var editPrice by remember(target.id) { mutableStateOf(target.coinPrice.toString()) }
        var editEarned by remember(target.id) { mutableStateOf(target.diamondValue.toString()) }
        var editIcon by remember(target.id) { mutableStateOf(target.iconKey.ifBlank { "rose" }) }
        var editActive by remember(target.id) { mutableStateOf(target.active) }
        var editLuckyReturn by remember(target.id) { mutableStateOf(target.luckyReturnEnabled) }
        var editUnlit by remember(target.id) { mutableStateOf(target.unlit) }
        AlertDialog(
            onDismissRequest = { editingGift = null },
            title = { Text("Edit Virtual Gift", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Gift Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editPrice, onValueChange = { editPrice = it.filter { c -> c.isDigit() } }, label = { Text("Coin Price") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editEarned, onValueChange = { editEarned = it.filter { c -> c.isDigit() } }, label = { Text("Host Earned Coins") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(giftCategories) { cat ->
                            FilterChip(selected = editCat == cat, onClick = { editCat = cat }, label = { Text(cat) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(giftIcons) { icon ->
                            FilterChip(selected = editIcon == icon, onClick = { editIcon = icon }, label = { Text(icon) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Lucky Return Award")
                        Switch(checked = editLuckyReturn, onCheckedChange = { editLuckyReturn = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Unlit Tag (Gallery Unlock)")
                        Switch(checked = editUnlit, onCheckedChange = { editUnlit = it })
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Active in Live Room")
                        Switch(checked = editActive, onCheckedChange = { editActive = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank()) {
                            onSaveGift(
                                target.id,
                                editName,
                                editCat,
                                (editPrice.toLongOrNull() ?: target.coinPrice).coerceAtLeast(1L),
                                (editEarned.toLongOrNull() ?: target.diamondValue).coerceAtLeast(1L),
                                editIcon,
                                editActive,
                                editLuckyReturn,
                                editUnlit
                            )
                            editingGift = null
                        }
                    }
                ) { Text("Save Gift") }
            },
            dismissButton = {
                TextButton(onClick = { editingGift = null }) { Text("Cancel") }
            }
        )
    }

    editingPkg?.let { pkg ->
        val initialRupees = ((pkg.priceUsd / 0.99) * 300.0).roundToInt().toString()
        var editTitle by remember(pkg.id) { mutableStateOf(pkg.title) }
        var editCoins by remember(pkg.id) { mutableStateOf(pkg.coins.toString()) }
        var editBonus by remember(pkg.id) { mutableStateOf(pkg.bonusCoins.toString()) }
        var editRupees by remember(pkg.id) { mutableStateOf(initialRupees) }
        var editBadge by remember(pkg.id) { mutableStateOf(pkg.badge) }
        var editActive by remember(pkg.id) { mutableStateOf(pkg.active) }
        val previewRs = (editRupees.toDoubleOrNull() ?: 300.0).coerceAtLeast(1.0)
        val previewUsd = ((previewRs / 300.0) * 0.99).coerceAtLeast(0.49)

        AlertDialog(
            onDismissRequest = { editingPkg = null },
            title = { Text("Edit Coin Package", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Package Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editCoins, onValueChange = { editCoins = it.filter { c -> c.isDigit() } }, label = { Text("Coins") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editBonus, onValueChange = { editBonus = it.filter { c -> c.isDigit() } }, label = { Text("Bonus Coins") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editRupees, onValueChange = { editRupees = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Price (₹ Rupees)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editBadge, onValueChange = { editBadge = it }, label = { Text("Badge") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text(
                        text = "Synced Price: ₹${previewRs.roundToInt()} ($${"%.2f".format(previewUsd)} USD)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Active in Wallet", fontWeight = FontWeight.SemiBold)
                        Switch(checked = editActive, onCheckedChange = { editActive = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val c = (editCoins.toLongOrNull() ?: pkg.coins).coerceAtLeast(1L)
                        val b = (editBonus.toLongOrNull() ?: 0L).coerceAtLeast(0L)
                        val rs = (editRupees.toDoubleOrNull() ?: 300.0).coerceAtLeast(1.0)
                        val usd = ((rs / 300.0) * 0.99).coerceAtLeast(0.49)
                        onSavePackage(pkg.id, editTitle.trim().ifBlank { "$c Coins Pack" }, c, b, usd, editBadge.trim(), editActive)
                        editingPkg = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse)
                ) { Text("Save Changes") }
            },
            dismissButton = {
                TextButton(onClick = { editingPkg = null }) { Text("Cancel") }
            }
        )
    }
}
