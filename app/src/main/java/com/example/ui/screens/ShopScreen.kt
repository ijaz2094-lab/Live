package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BUILT_IN_SHOP_ITEMS
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.ShopItem
import com.example.data.model.UserProfile
import com.example.data.model.findShopItemById
import com.example.ui.components.ShopItemBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.VIP_ENTRANCE_DURATION_MS
import com.example.ui.components.VipRideEntranceOverlay
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    currentUser: UserProfile,
    activeUsers: List<UserProfile>,
    liveRooms: List<LiveRoom> = emptyList(),
    platformSettings: PlatformSettings = PlatformSettings(),
    onBuyOrGiftItem: (item: ShopItem, targetRecipient: UserProfile?, equipImmediately: Boolean) -> Unit,
    onEquipItem: (item: ShopItem, unequip: Boolean) -> Unit,
    onOpenWallet: () -> Unit,
    onBack: () -> Unit
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var giftTargetItem by remember { mutableStateOf<ShopItem?>(null) }
    var previewRideItem by remember { mutableStateOf<ShopItem?>(null) }
    var recipientSearch by remember { mutableStateOf("") }

    LaunchedEffect(previewRideItem?.id) {
        if (previewRideItem != null) {
            delay(VIP_ENTRANCE_DURATION_MS.toLong() + 150L)
            previewRideItem = null
        }
    }

    BackHandler {
        if (previewRideItem != null) previewRideItem = null else onBack()
    }

    val liveHostIds = remember(liveRooms) {
        liveRooms.filter { it.status == "LIVE" }.map { it.hostId }.toSet()
    }

    val filteredItems = remember(selectedFilter) {
        when (selectedFilter) {
            "RIDE" -> BUILT_IN_SHOP_ITEMS.filter { it.category == "RIDE" }
            "FRAME" -> BUILT_IN_SHOP_ITEMS.filter { it.category == "FRAME" }
            else -> BUILT_IN_SHOP_ITEMS
        }
    }

    val equippedRide = remember(currentUser.equippedRideId) { findShopItemById(currentUser.equippedRideId) }
    val equippedFrame = remember(currentUser.equippedFrameId) { findShopItemById(currentUser.equippedFrameId) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("shop_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("VIP Shop Now", fontWeight = FontWeight.ExtraBold)
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFF281F3D),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .border(1.dp, StarGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenWallet)
                            .testTag("shop_coin_balance_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = "Coins",
                                tint = StarGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatter.format(currentUser.coins),
                                style = MaterialTheme.typography.labelLarge,
                                color = StarGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("shop_screen")
        ) {
            if (!platformSettings.shopEnabled) {
                item {
                    Surface(
                        color = CoralPulse.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CoralPulse, RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = "Shop purchases are temporarily paused by Admin Control.",
                            color = CoralPulse,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Live Equipped Preview Card (Frame + Entry Ride)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF281447), Color(0xFF43186E), Color(0xFF1A102E))
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UserAvatar(
                                avatarUrl = currentUser.avatarUrl,
                                displayName = currentUser.displayName,
                                size = 64.dp,
                                online = true,
                                frameId = currentUser.equippedFrameId
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Live Room Entrance & Look",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanGlow,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ride: ${equippedRide?.name ?: "None equipped"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (equippedRide != null) StarGold else Color(0xFFD5CEE8),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Frame: ${equippedFrame?.name ?: "Default Ring"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE6DFF5)
                                )
                            }
                            if (equippedRide != null) {
                                Surface(
                                    color = StarGold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { previewRideItem = equippedRide }
                                        .testTag("shop_preview_equipped_ride")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(8.dp)
                                    ) {
                                        ShopItemBadge(
                                            iconKey = equippedRide.iconKey,
                                            category = "RIDE",
                                            size = 44.dp
                                        )
                                        Text(
                                            text = "Play 5s",
                                            fontSize = 10.sp,
                                            color = StarGold,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        "ALL" to "All (${BUILT_IN_SHOP_ITEMS.size})",
                        "RIDE" to "Entrance Rides (4)",
                        "FRAME" to "Avatar Frames (4)"
                    ).forEach { (key, label) ->
                        val selected = selectedFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = key },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralPulse,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("shop_filter_${key.lowercase()}")
                        )
                    }
                }
            }

            items(filteredItems, key = { it.id }) { item ->
                val isOwned = item.id in currentUser.ownedShopItemIds
                val isEquipped = (item.category == "RIDE" && currentUser.equippedRideId == item.id) ||
                    (item.category == "FRAME" && currentUser.equippedFrameId == item.id)
                val accentTint = when (item.category) {
                    "FRAME" -> CyanGlow
                    else -> StarGold
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isEquipped) 1.5.dp else 1.dp,
                            color = if (isEquipped) EmeraldLive else accentTint.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .testTag("shop_item_card_${item.id}")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ShopItemBadge(
                                iconKey = item.iconKey,
                                category = item.category,
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        color = accentTint.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = item.badgeText,
                                            color = accentTint,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.MonetizationOn,
                                        contentDescription = null,
                                        tint = StarGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${formatter.format(item.coinPrice)} Coins",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StarGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (isOwned) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = EmeraldLive.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Owned",
                                                    tint = EmeraldLive,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = if (isEquipped) "Equipped" else "Owned",
                                                    color = EmeraldLive,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    when {
                                        isOwned && isEquipped -> onEquipItem(item, true)
                                        isOwned -> onEquipItem(item, false)
                                        else -> onBuyOrGiftItem(item, null, true)
                                    }
                                },
                                enabled = isOwned || platformSettings.shopEnabled,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isEquipped -> Color(0xFF2D4D42)
                                        isOwned -> ElectricViolet
                                        else -> CoralPulse
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("shop_buy_button_${item.id}")
                            ) {
                                Icon(
                                    imageVector = if (isOwned) Icons.Filled.AutoAwesome else Icons.Filled.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = when {
                                        isEquipped -> "Unequip"
                                        isOwned -> "Equip Now"
                                        else -> "Buy & Equip"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    recipientSearch = ""
                                    giftTargetItem = item
                                },
                                enabled = platformSettings.shopEnabled,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("shop_gift_button_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Gift Host/User",
                                    color = StarGold,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        if (item.category == "RIDE") {
                            OutlinedButton(
                                onClick = { previewRideItem = item },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .testTag("shop_preview_button_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = CyanGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Watch 5-Second Entrance Animation",
                                    color = CyanGlow,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    previewRideItem?.let { ride ->
        VipRideEntranceOverlay(
            rideId = ride.id,
            rideName = ride.name,
            senderName = currentUser.displayName.ifBlank { "VIP Star" },
            senderAvatarUrl = currentUser.avatarUrl,
            senderFrameId = currentUser.equippedFrameId,
            onDismiss = { previewRideItem = null }
        )
    }

    giftTargetItem?.let { itemToGift ->
        val candidateUsers = remember(activeUsers, currentUser.userId, recipientSearch, liveHostIds) {
            val q = recipientSearch.trim().lowercase()
            activeUsers
                .filter { it.userId != currentUser.userId }
                .filter {
                    q.isEmpty() ||
                        it.displayName.lowercase().contains(q) ||
                        it.starId.lowercase().contains(q) ||
                        it.username.lowercase().contains(q)
                }
                .sortedWith(
                    compareByDescending<UserProfile> { it.userId in liveHostIds }
                        .thenByDescending { it.online }
                        .thenBy { it.displayName }
                )
        }

        AlertDialog(
            onDismissRequest = { giftTargetItem = null },
            title = {
                Text(
                    text = "Gift ${itemToGift.name} (${formatter.format(itemToGift.coinPrice)} Coins)",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select a Host or User to gift this VIP ${if (itemToGift.category == "RIDE") "Entrance Ride" else "Avatar Frame"}:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = recipientSearch,
                        onValueChange = { recipientSearch = it },
                        placeholder = { Text("Search Host or User...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (candidateUsers.isEmpty()) {
                        Text(
                            text = "No matching users found.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                        ) {
                            items(candidateUsers, key = { it.userId }) { user ->
                                val isLiveHost = user.userId in liveHostIds
                                val alreadyHasItem = itemToGift.id in user.ownedShopItemIds
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            onBuyOrGiftItem(itemToGift, user, false)
                                            giftTargetItem = null
                                        }
                                        .testTag("shop_gift_recipient_${user.userId}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        UserAvatar(
                                            avatarUrl = user.avatarUrl,
                                            displayName = user.displayName,
                                            size = 38.dp,
                                            online = user.online,
                                            frameId = user.equippedFrameId
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = user.displayName.ifBlank { "Live Star User" },
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when {
                                                    alreadyHasItem -> "${user.starId} • Already owns"
                                                    isLiveHost -> "${user.starId} • LIVE HOST"
                                                    else -> user.starId
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isLiveHost) StarGold else CyanGlow
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.CardGiftcard,
                                            contentDescription = "Send Gift",
                                            tint = StarGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { giftTargetItem = null }) {
                    Text("Close")
                }
            }
        )
    }
}
