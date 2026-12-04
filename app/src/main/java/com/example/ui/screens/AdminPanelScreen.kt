package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AdminActivityLog
import com.example.data.model.Agency
import com.example.data.model.DepositRequest
import com.example.data.model.GIFT_MENU_CATEGORIES
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.ReferralRecord
import com.example.data.model.ReportTicket
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import com.example.ui.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    adminViewModel: AdminViewModel,
    onOpenLiveRoom: (String) -> Unit,
    onBack: () -> Unit
) {
    val users by adminViewModel.users.collectAsStateWithLifecycle()
    val rooms by adminViewModel.rooms.collectAsStateWithLifecycle()
    val gifts by adminViewModel.gifts.collectAsStateWithLifecycle()
    val packages by adminViewModel.packages.collectAsStateWithLifecycle()
    val deposits by adminViewModel.deposits.collectAsStateWithLifecycle()
    val withdrawals by adminViewModel.withdrawals.collectAsStateWithLifecycle()
    val agencies by adminViewModel.agencies.collectAsStateWithLifecycle()
    val transactions by adminViewModel.transactions.collectAsStateWithLifecycle()
    val banners by adminViewModel.banners.collectAsStateWithLifecycle()
    val reports by adminViewModel.reports.collectAsStateWithLifecycle()
    val admins by adminViewModel.admins.collectAsStateWithLifecycle()
    val logs by adminViewModel.adminLogs.collectAsStateWithLifecycle()
    val referrals by adminViewModel.referrals.collectAsStateWithLifecycle()
    val settings by adminViewModel.settings.collectAsStateWithLifecycle()
    val statusMsg by adminViewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMsg) {
        if (statusMsg != null) {
            snackbarHostState.showSnackbar(statusMsg!!)
            adminViewModel.clearMessage()
        }
    }

    BackHandler { onBack() }

    val tabs = listOf(
        "Control Room",
        "Live Posts & Hosts",
        "Users & Coins",
        "Rooms & Banners",
        "Gifts & Packs",
        "Finance & Settings",
        "Support & Roles",
        "Rewards & Refer"
    )
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text("Super Admin Control Center", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SecondaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminOverviewTab(
                    users = users,
                    rooms = rooms,
                    agencies = agencies,
                    transactions = transactions,
                    deposits = deposits,
                    withdrawals = withdrawals,
                    reports = reports,
                    referrals = referrals,
                    logs = logs,
                    settings = settings,
                    onSaveSettings = adminViewModel::updatePlatformSettings,
                    onRefreshCatalog = adminViewModel::refreshDefaultCatalog,
                    onSelectTab = { selectedTab = it }
                )
                1 -> AdminLivePostsHostsTab(
                    users = users,
                    rooms = rooms,
                    onSaveHost = adminViewModel::saveAdminHost,
                    onSaveLivePost = adminViewModel::saveAdminLiveStreamPost,
                    onPublishPresetAudioRooms = adminViewModel::publishPresetAudioRooms,
                    onOpenRoom = onOpenLiveRoom,
                    onForceEndRoom = adminViewModel::forceEndRoom
                )
                2 -> AdminUsersTab(
                    users = users,
                    onSetStatus = adminViewModel::setUserStatus,
                    onSetRole = adminViewModel::setUserRole,
                    onSetLevel = adminViewModel::setUserLevel,
                    onSetHostVerified = adminViewModel::setHostVerified,
                    onAdjustWallet = adminViewModel::adjustWallet,
                    onUpdateFullUser = adminViewModel::updateFullUserProfile,
                    onSendDirectNotification = adminViewModel::broadcastNotification,
                    onDeleteUser = adminViewModel::deleteUser
                )
                3 -> AdminRoomsAndBannersTab(
                    rooms = rooms,
                    banners = banners,
                    onOpenRoom = onOpenLiveRoom,
                    onForceEndRoom = adminViewModel::forceEndRoom,
                    onForceEndPk = adminViewModel::forceEndPk,
                    onUpdateRoomLock = adminViewModel::updateRoomLock,
                    onDeleteRoom = adminViewModel::deleteRoom,
                    onCreateBanner = adminViewModel::createBanner,
                    onUpdateBanner = adminViewModel::updateBanner,
                    onToggleBanner = adminViewModel::toggleBanner,
                    onDeleteBanner = adminViewModel::deleteBanner
                )
                4 -> AdminGiftsAndPackagesTab(
                    gifts = gifts,
                    packages = packages,
                    onSaveGift = { id, name, cat, price, earned, iconKey, active, luckyReturn, unlit ->
                        adminViewModel.saveGift(id, name, cat, price, earned, iconKey, active, luckyReturn, unlit)
                    },
                    onDeleteGift = adminViewModel::deleteGift,
                    onSavePackage = adminViewModel::savePackage,
                    onDeletePackage = adminViewModel::deletePackage
                )
                5 -> AdminFinanceAndSettingsTab(
                    deposits = deposits,
                    withdrawals = withdrawals,
                    transactions = transactions,
                    settings = settings,
                    onResolveDeposit = adminViewModel::resolveDepositRequest,
                    onResolveWithdrawal = adminViewModel::resolveWithdrawal,
                    onSaveSettings = adminViewModel::updatePlatformSettings
                )
                6 -> AdminSupportAgenciesRolesTab(
                    agencies = agencies,
                    reports = reports,
                    users = users,
                    admins = admins,
                    logs = logs,
                    onToggleAgency = adminViewModel::toggleAgencyStatus,
                    onSaveAgency = adminViewModel::saveAgency,
                    onDeleteAgency = adminViewModel::deleteAgency,
                    onResolveTicket = adminViewModel::resolveTicket,
                    onDeleteTicket = adminViewModel::deleteTicket,
                    onBroadcastNotification = adminViewModel::broadcastNotification,
                    onGrantAdminRole = adminViewModel::grantAdminRole,
                    onRevokeAdminRole = adminViewModel::revokeAdminRole
                )
                7 -> AdminRewardsAndReferralsTab(
                    settings = settings,
                    users = users,
                    referrals = referrals,
                    onSaveSettings = adminViewModel::updatePlatformSettings,
                    onAdjustHostMinutes = adminViewModel::adjustHostRewardMinutes,
                    onVerifyReferralMonth = adminViewModel::verifyReferralMonth,
                    onResolveReferralPayout = adminViewModel::resolveReferralPayout
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOverviewTab(
    users: List<UserProfile>,
    rooms: List<LiveRoom>,
    agencies: List<Agency>,
    transactions: List<WalletTransaction>,
    deposits: List<DepositRequest>,
    withdrawals: List<WithdrawalRequest>,
    reports: List<ReportTicket>,
    referrals: List<ReferralRecord>,
    logs: List<AdminActivityLog>,
    settings: PlatformSettings,
    onSaveSettings: (PlatformSettings) -> Unit,
    onRefreshCatalog: () -> Unit,
    onSelectTab: (Int) -> Unit
) {
    val activeOnline = users.count { it.online && it.accountStatus == "ACTIVE" }
    val liveRoomsCount = rooms.count { it.status == "LIVE" }
    val activePkCount = rooms.count { it.status == "LIVE" && it.pkActive }
    val totalRevenueUsd = transactions.filter { it.type == "RECHARGE" }.sumOf { it.amountUsd }
    val pendingDeposits = deposits.count { it.status == "PENDING" }
    val pendingWithdrawals = withdrawals.count { it.status == "PENDING" }
    val openReports = reports.count { it.status == "OPEN" }
    val pendingReferrals = referrals.count { it.status != "PAID" && it.status != "REJECTED" }

    val giftLedger = remember(transactions) {
        transactions.filter {
            it.type in listOf("GIFT_SENT", "BAG_GIFT_SENT", "LUCKY_GIFT_REWARD", "LUCKY_TASK_REWARD")
        }
    }
    val bagCountTotal = remember(users) { users.sumOf { it.totalBagGiftsCount() } }

    var winChanceInput by remember(settings.luckyWinChancePercent) {
        mutableStateOf(settings.luckyWinChancePercent.toString())
    }
    var backGiftChanceInput by remember(settings.luckyBackGiftChancePercent) {
        mutableStateOf(settings.luckyBackGiftChancePercent.toString())
    }
    var maxMultInput by remember(settings.luckyMaxMultiplier) {
        mutableStateOf(settings.luckyMaxMultiplier.toString())
    }
    var dailyTargetInput by remember(settings.luckyGiftTasksTargetCoins) {
        mutableStateOf(settings.luckyGiftTasksTargetCoins.toString())
    }
    var dailyRewardInput by remember(settings.luckyGiftTasksRewardCoins) {
        mutableStateOf(settings.luckyGiftTasksRewardCoins.toString())
    }
    var liveWageInput by remember(settings.liveHourlyRewardCoins) {
        mutableStateOf(settings.liveHourlyRewardCoins.toString())
    }
    var partyWageInput by remember(settings.partyHourlyRewardCoins) {
        mutableStateOf(settings.partyHourlyRewardCoins.toString())
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Platform Telemetry & Control Room", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard("Total Users", "${users.size}", Icons.Filled.People, CyanGlow, Modifier.weight(1f))
                AdminKpiCard("Online Now", "$activeOnline", Icons.Filled.People, EmeraldLive, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard("Live Rooms", "$liveRoomsCount", Icons.Filled.LiveTv, CoralPulse, Modifier.weight(1f))
                AdminKpiCard("Active PKs", "$activePkCount", Icons.Filled.Bolt, StarGold, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard("Agencies", "${agencies.size}", Icons.Filled.Business, ElectricViolet, Modifier.weight(1f))
                AdminKpiCard("Revenue USD", "$${"%.2f".format(totalRevenueUsd)}", Icons.Filled.MonetizationOn, EmeraldLive, Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Pending Deposits: $pendingDeposits", fontWeight = FontWeight.SemiBold, color = CyanGlow)
                        Text("Pending Withdrawals: $pendingWithdrawals", fontWeight = FontWeight.SemiBold, color = StarGold)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Open Reports: $openReports", fontWeight = FontWeight.SemiBold, color = CoralPulse)
                        Text("Active Referrals: $pendingReferrals", fontWeight = FontWeight.SemiBold, color = EmeraldLive)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Bag Back-Gifts Held: $bagCountTotal", fontWeight = FontWeight.SemiBold, color = EmeraldLive)
                        Text("Gift/Lucky Ledger: ${giftLedger.size}", fontWeight = FontWeight.SemiBold, color = StarGold)
                    }
                }
            }
        }

        // Dedicated Gift Menus, Lucky Play & Back-Gift Control Room
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth().testTag("admin_gift_lucky_control_room_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = StarGold)
                        Text("Gift Menus & Lucky Play Control Room", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Toggle visible Gift Menu buttons in live & party rooms:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanGlow
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GIFT_MENU_CATEGORIES.forEach { cat ->
                            val isEnabled = settings.disabledGiftCategories.none { it.equals(cat, ignoreCase = true) }
                            FilterChip(
                                selected = isEnabled,
                                onClick = {
                                    val nextDisabled = if (isEnabled) {
                                        (settings.disabledGiftCategories + cat).distinct()
                                    } else {
                                        settings.disabledGiftCategories.filterNot { it.equals(cat, ignoreCase = true) }
                                    }
                                    onSaveSettings(settings.copy(disabledGiftCategories = nextDisabled))
                                },
                                leadingIcon = if (isEnabled) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                label = { Text(if (isEnabled) "$cat (On)" else "$cat (Off)") },
                                modifier = Modifier.testTag("control_room_menu_${cat.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Lucky Play & Coin Returns Enabled")
                        Switch(
                            checked = settings.luckyPlayEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(luckyPlayEnabled = it)) },
                            modifier = Modifier.testTag("control_room_lucky_play_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Back-Gift Awards to User Bag Enabled")
                        Switch(
                            checked = settings.luckyBackGiftEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(luckyBackGiftEnabled = it)) },
                            modifier = Modifier.testTag("control_room_back_gift_switch")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = winChanceInput,
                            onValueChange = { winChanceInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Win Rate %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("control_room_win_rate_input")
                        )
                        OutlinedTextField(
                            value = backGiftChanceInput,
                            onValueChange = { backGiftChanceInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Back-Gift %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("control_room_back_gift_rate_input")
                        )
                        OutlinedTextField(
                            value = maxMultInput,
                            onValueChange = { maxMultInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Max x") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("control_room_max_mult_input")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = dailyTargetInput,
                            onValueChange = { dailyTargetInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Daily Task Target") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dailyRewardInput,
                            onValueChange = { dailyRewardInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Daily Reward Coins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = liveWageInput,
                            onValueChange = { liveWageInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Live 1h Wage") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = partyWageInput,
                            onValueChange = { partyWageInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Party 1h Wage") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onSaveSettings(
                                    settings.copy(
                                        luckyWinChancePercent = (winChanceInput.toLongOrNull() ?: settings.luckyWinChancePercent).coerceIn(1L, 100L),
                                        luckyBackGiftChancePercent = (backGiftChanceInput.toLongOrNull() ?: settings.luckyBackGiftChancePercent).coerceIn(0L, 100L),
                                        luckyMaxMultiplier = (maxMultInput.toLongOrNull() ?: settings.luckyMaxMultiplier).coerceIn(2L, 500L),
                                        luckyGiftTasksTargetCoins = (dailyTargetInput.toLongOrNull() ?: settings.luckyGiftTasksTargetCoins).coerceIn(100L, 10_000_000L),
                                        luckyGiftTasksRewardCoins = (dailyRewardInput.toLongOrNull() ?: settings.luckyGiftTasksRewardCoins).coerceIn(0L, 1_000_000L),
                                        liveHourlyRewardCoins = (liveWageInput.toLongOrNull() ?: settings.liveHourlyRewardCoins).coerceIn(0L, 1_000_000L),
                                        partyHourlyRewardCoins = (partyWageInput.toLongOrNull() ?: settings.partyHourlyRewardCoins).coerceIn(0L, 1_000_000L)
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StarGold, contentColor = Color(0xFF211200)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("admin_save_control_room_button")
                        ) {
                            Text("Save Control Config", fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = { onSelectTab(4) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Gifts")
                        }
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = StarGold)
                        Text("Master Site Control Switches", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Maintenance Mode (Lock Users)", color = if (settings.maintenanceMode) CoralPulse else MaterialTheme.colorScheme.onSurface)
                        Switch(
                            checked = settings.maintenanceMode,
                            onCheckedChange = { onSaveSettings(settings.copy(maintenanceMode = it)) },
                            modifier = Modifier.testTag("overview_maintenance_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Deposits & Coin Store")
                        Switch(
                            checked = settings.paymentGatewayEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(paymentGatewayEnabled = it)) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("5 Coins Game Arena")
                        Switch(
                            checked = settings.gamesEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(gamesEnabled = it)) },
                            modifier = Modifier.testTag("overview_games_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Host Hourly Rewards")
                        Switch(
                            checked = settings.rewardsEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(rewardsEnabled = it)) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Talent Agencies")
                        Switch(
                            checked = settings.agenciesEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(agenciesEnabled = it)) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("$25 Referral Bonus Program")
                        Switch(
                            checked = settings.referralsEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(referralsEnabled = it)) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Lucky Play & Return Awards")
                        Switch(
                            checked = settings.luckyPlayEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(luckyPlayEnabled = it)) },
                            modifier = Modifier.testTag("overview_lucky_play_switch")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("VIP Shop (Rides & Frames)")
                        Switch(
                            checked = settings.shopEnabled,
                            onCheckedChange = { onSaveSettings(settings.copy(shopEnabled = it)) },
                            modifier = Modifier.testTag("overview_shop_switch")
                        )
                    }
                    Button(
                        onClick = onRefreshCatalog,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_sync_catalog_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Default Gifts, Packs & Config")
                    }
                }
            }
        }

        item {
            Text("Quick Jump Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onSelectTab(1) }) { Text("Live Posts & Hosts") }
                OutlinedButton(onClick = { onSelectTab(2) }) { Text("Users (${users.size})") }
                OutlinedButton(onClick = { onSelectTab(3) }) { Text("PK / Locks / Banners") }
                OutlinedButton(onClick = { onSelectTab(4) }) { Text("Gifts & Packs") }
                OutlinedButton(onClick = { onSelectTab(5) }) { Text("Deposits ($pendingDeposits)") }
                OutlinedButton(onClick = { onSelectTab(6) }) { Text("Agencies & Support") }
                OutlinedButton(onClick = { onSelectTab(7) }) { Text("Rewards & $25 Refer") }
            }
        }

        item {
            Text("Recent Gift, Lucky Play & Back-Gift Ledger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(giftLedger.take(12), key = { "gift_ledger_${it.id}" }) { tx ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.description, fontWeight = FontWeight.SemiBold)
                        Text("${tx.type} • User ${tx.userId.take(8)}", style = MaterialTheme.typography.labelSmall, color = CyanGlow)
                    }
                    val delta = tx.coinsDelta + tx.diamondsDelta
                    Text(
                        text = if (delta >= 0) "+$delta" else "$delta",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (delta >= 0) EmeraldLive else StarGold
                    )
                }
            }
        }

        item {
            Text("Recent Admin Activity Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(logs.take(15), key = { it.id }) { log ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${log.action} • ${log.adminName}", fontWeight = FontWeight.Bold, color = CyanGlow)
                    Text(log.details, style = MaterialTheme.typography.bodyMedium)
                    Text(log.targetPath, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = tint)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
