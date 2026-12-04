package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.app.PictureInPictureModeChangedInfo
import androidx.core.util.Consumer
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.auth.signOutUser
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.preferences.BetaOptionsState
import com.example.data.preferences.BetaOptionsStore
import com.example.data.repository.AdminRepository
import com.example.data.repository.LiveRoomRepository
import com.example.data.repository.UserSocialRepository
import com.example.data.repository.WalletAgencyRepository
import com.example.ui.components.LocalIsInPipMode
import com.example.ui.localization.StringsI18n
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AgencyScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.DirectChatScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeDiscoveryScreen
import com.example.ui.screens.HostVerificationScreen
import com.example.ui.screens.LivePartySetupScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.MessageInboxScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.RewardCenterScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SocialHubScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.LiveStarTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.DiscoverySocialViewModel
import com.example.ui.viewmodel.LiveRoomViewModel
import com.example.ui.viewmodel.WalletAgencyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_DISCOVER = "discover"
const val ROUTE_MESSAGE = "messages"
const val ROUTE_SOCIAL = "social"
const val ROUTE_WALLET = "wallet"
const val ROUTE_AGENCY = "agency"
const val ROUTE_PROFILE = "profile"
const val ROUTE_GAMES = "games"
const val ROUTE_REWARDS = "rewards"
const val ROUTE_SHOP = "shop"
const val ROUTE_DIRECT_CHAT = "direct_chat/{peerId}"
const val ROUTE_LIVE_ROOM = "live_room/{roomId}"
const val ROUTE_GO_LIVE_PARTY = "go_live_party"
const val ROUTE_CAMERA = "camera_stream"
const val ROUTE_HOST_VERIFICATION = "host_verification"
const val ROUTE_ADMIN = "admin_panel"

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    private var isInPipModeState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            isInPipModeState = isInPictureInPictureMode
        }
        val pipListener = Consumer<PictureInPictureModeChangedInfo> { info ->
            isInPipModeState = info.isInPictureInPictureMode
        }
        addOnPictureInPictureModeChangedListener(pipListener)
        setContent {
            CompositionLocalProvider(LocalIsInPipMode provides isInPipModeState) {
                LiveStarAppRoot()
            }
        }
    }
}

@Composable
fun LiveStarAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        LiveStarTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedLiveStarShell(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedLiveStarShell(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val discoveryVm: DiscoverySocialViewModel = viewModel(
        key = "discovery_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                DiscoverySocialViewModel(
                    userRepo = UserSocialRepository(db),
                    roomRepo = LiveRoomRepository(db),
                    walletRepo = WalletAgencyRepository(db),
                    adminRepo = AdminRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val walletAgencyVm: WalletAgencyViewModel = viewModel(
        key = "wallet_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                WalletAgencyViewModel(WalletAgencyRepository(db), currentUserId)
            }
        }
    )

    val userState by discoveryVm.currentUser.collectAsStateWithLifecycle()
    val privateInfo by discoveryVm.privateInfo.collectAsStateWithLifecycle()
    val liveRoomsState by discoveryVm.liveRooms.collectAsStateWithLifecycle()
    val activeUsers by discoveryVm.activeUsers.collectAsStateWithLifecycle()
    val followingList by discoveryVm.followingList.collectAsStateWithLifecycle()
    val followersList by discoveryVm.followersList.collectAsStateWithLifecycle()
    val notifications by discoveryVm.notifications.collectAsStateWithLifecycle()
    val banners by discoveryVm.banners.collectAsStateWithLifecycle()
    val myReports by discoveryVm.myReports.collectAsStateWithLifecycle()
    val conversations by discoveryVm.conversations.collectAsStateWithLifecycle()
    val isAdmin by discoveryVm.isAdmin.collectAsStateWithLifecycle()
    val activeCameraRoom by discoveryVm.activeCameraRoom.collectAsStateWithLifecycle()
    val isCameraStreamBusy by discoveryVm.isCameraStreamBusy.collectAsStateWithLifecycle()
    val isRefreshingFeed by discoveryVm.isRefreshingFeed.collectAsStateWithLifecycle()
    val catalogGifts by discoveryVm.gifts.collectAsStateWithLifecycle()
    val myLuckyPlays by remember(currentUserId) {
        discoveryVm.observeLuckyPlays(currentUserId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val discoveryMsg by discoveryVm.actionMessage.collectAsStateWithLifecycle()

    val packages by walletAgencyVm.packages.collectAsStateWithLifecycle()
    val deposits by walletAgencyVm.deposits.collectAsStateWithLifecycle()
    val transactions by walletAgencyVm.transactions.collectAsStateWithLifecycle()
    val withdrawals by walletAgencyVm.withdrawals.collectAsStateWithLifecycle()
    val agencies by walletAgencyVm.agencies.collectAsStateWithLifecycle()
    val incomingInvitations by walletAgencyVm.incomingInvitations.collectAsStateWithLifecycle()
    val sentInvitations by walletAgencyVm.sentInvitations.collectAsStateWithLifecycle()
    val platformSettings by walletAgencyVm.platformSettings.collectAsStateWithLifecycle()
    val myReferrals by walletAgencyVm.myReferrals.collectAsStateWithLifecycle()
    val myReferredStatus by walletAgencyVm.myReferredStatus.collectAsStateWithLifecycle()
    val walletMsg by walletAgencyVm.statusMessage.collectAsStateWithLifecycle()

    val profile = (userState as? UiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        starId = "LS-${currentUserId.take(6).uppercase()}",
        displayName = Firebase.auth.currentUser?.displayName ?: "Live Star",
        darkModeEnabled = true,
        preferredLanguage = "en"
    )
    val strings = remember(profile.preferredLanguage) { StringsI18n.forLang(profile.preferredLanguage) }
    val todayKey = remember(profile.lastRewardDate) { walletAgencyVm.currentDayKey() }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DISCOVER
    var socialInitialTab by remember { mutableIntStateOf(0) }
    var walletInitialTab by remember { mutableIntStateOf(0) }
    var rewardsInitialSection by remember { mutableStateOf("Regular") }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(discoveryMsg) {
        if (discoveryMsg != null) {
            snackbarHostState.showSnackbar(discoveryMsg!!)
            discoveryVm.clearMessage()
        }
    }
    LaunchedEffect(walletMsg) {
        if (walletMsg != null) {
            snackbarHostState.showSnackbar(walletMsg!!)
            walletAgencyVm.clearMessage()
        }
    }

    val totalInboxUnread = remember(conversations, notifications, currentUserId) {
        val unreadDm = conversations.sumOf { (it.unreadByUser[currentUserId] ?: 0L).toInt() }
        val unreadNotif = notifications.count { !it.read }
        unreadDm + unreadNotif
    }

    val betaStore = remember(context) { BetaOptionsStore(context) }
    val betaOptions by betaStore.state.collectAsStateWithLifecycle(initialValue = BetaOptionsState())
    val isInPip = LocalIsInPipMode.current

    val navTabs = listOf(
        BottomNavTab(ROUTE_DISCOVER, strings.discover, Icons.Filled.LiveTv),
        BottomNavTab(ROUTE_MESSAGE, strings.message, Icons.AutoMirrored.Filled.Chat),
        BottomNavTab(ROUTE_WALLET, strings.wallet, Icons.Filled.AccountBalanceWallet),
        BottomNavTab(ROUTE_AGENCY, strings.agency, Icons.Filled.Business),
        BottomNavTab(ROUTE_PROFILE, strings.profile, Icons.Filled.Person)
    )
    val maintenanceLocked = platformSettings.maintenanceMode && !isAdmin
    val showMainNav = !maintenanceLocked && !isInPip && currentRoute in navTabs.map { it.route }

    LiveStarTheme(darkTheme = profile.darkModeEnabled) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp && showMainNav

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showMainNav && !useRail) {
                        NavigationBar {
                            navTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentRoute == tab.route,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        if (tab.route == ROUTE_MESSAGE && totalInboxUnread > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = CoralPulse) {
                                                        Text(
                                                            text = if (totalInboxUnread > 99) "99+" else "$totalInboxUnread",
                                                            color = androidx.compose.ui.graphics.Color.White
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(tab.icon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail {
                            navTabs.forEach { tab ->
                                NavigationRailItem(
                                    selected = currentRoute == tab.route,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        if (tab.route == ROUTE_MESSAGE && totalInboxUnread > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = CoralPulse) {
                                                        Text(
                                                            text = if (totalInboxUnread > 99) "99+" else "$totalInboxUnread",
                                                            color = androidx.compose.ui.graphics.Color.White
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(tab.icon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    if (maintenanceLocked) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .testTag("maintenance_lock_screen")
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 460.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Build,
                                        contentDescription = "Maintenance Mode",
                                        tint = CoralPulse,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = "Scheduled Maintenance",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = platformSettings.maintenanceMessage.ifBlank {
                                            "Live Star is currently under scheduled maintenance. Please check back shortly."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            signOutUser(
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                beforeSignOut = {
                                                    UserSocialRepository(context).updateOnlineStatus(false)
                                                }
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPulse),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Sign Out", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (userState is UiState.Loading) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            CircularProgressIndicator(color = CoralPulse)
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f)) {
                            if (platformSettings.maintenanceMode && isAdmin) {
                                Surface(
                                    color = CoralPulse,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "ADMIN NOTICE: Maintenance Mode is ON (non-admin users locked)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = androidx.compose.ui.graphics.Color.White,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp, horizontal = 10.dp)
                                    )
                                }
                            }
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_DISCOVER,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_DISCOVER) {
                                HomeDiscoveryScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    roomsState = liveRoomsState,
                                    banners = banners,
                                    notifications = notifications,
                                    activeUsers = activeUsers,
                                    followingIds = followingList.map { it.targetId }.toSet(),
                                    isRefreshing = isRefreshingFeed,
                                    onReloadFeed = discoveryVm::reloadLiveFeed,
                                    onOpenRoom = { roomId -> navController.navigate("live_room/$roomId") },
                                    onLaunchAudioPreset = { preset ->
                                        discoveryVm.startLiveStream(
                                            host = profile,
                                            title = "${preset.label} Audio Room (${preset.crownLabel})",
                                            category = preset.categoryHint,
                                            coverKey = "party",
                                            maxSeats = preset.seats,
                                            roomType = "PARTY_VOICE",
                                            crownSeatCount = preset.crownSeats
                                        ) { newRoomId ->
                                            navController.navigate("live_room/$newRoomId")
                                        }
                                    },
                                    onOpenLivePartySetup = {
                                        navController.navigate(ROUTE_GO_LIVE_PARTY)
                                    },
                                    onOpenCameraScreen = {
                                        navController.navigate(ROUTE_CAMERA)
                                    },
                                    onOpenHostVerification = {
                                        navController.navigate(ROUTE_HOST_VERIFICATION)
                                    },
                                    onOpenWallet = {
                                        walletInitialTab = 0
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenGames = {
                                        navController.navigate(ROUTE_GAMES)
                                    },
                                    onOpenRewards = { section ->
                                        rewardsInitialSection = section
                                        navController.navigate(ROUTE_REWARDS)
                                    },
                                    onOpenShop = {
                                        navController.navigate(ROUTE_SHOP)
                                    },
                                    onOpenNotifications = {
                                        navController.navigate(ROUTE_MESSAGE) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenSearch = {
                                        socialInitialTab = 0
                                        navController.navigate(ROUTE_SOCIAL)
                                    },
                                    onToggleFollow = { target, isFollowing ->
                                        discoveryVm.toggleFollow(profile, target, isFollowing)
                                    },
                                    onOpenDirectChat = { peerId -> navController.navigate("direct_chat/$peerId") },
                                    onReportUser = { targetId, reason, details ->
                                        discoveryVm.submitSupportOrReport(profile.displayName, targetId, "USER", reason, details)
                                    }
                                )
                            }

                            composable(ROUTE_MESSAGE) {
                                MessageInboxScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    activeUsers = activeUsers,
                                    liveRooms = (liveRoomsState as? UiState.Success)?.data.orEmpty(),
                                    banners = banners,
                                    notifications = notifications,
                                    followersList = followersList,
                                    conversations = conversations,
                                    onToggleOnline = discoveryVm::setOnlineStatus,
                                    onOpenChat = { peerId -> navController.navigate("direct_chat/$peerId") },
                                    onOpenRoom = { roomId -> navController.navigate("live_room/$roomId") },
                                    onMarkNotificationRead = discoveryVm::markNotificationRead,
                                    onOpenWallet = {
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenSocialTab = { tabIdx ->
                                        socialInitialTab = tabIdx
                                        navController.navigate(ROUTE_SOCIAL)
                                    }
                                )
                            }

                            composable(
                                route = ROUTE_DIRECT_CHAT,
                                arguments = listOf(navArgument("peerId") { type = NavType.StringType })
                            ) { entry ->
                                val peerId = entry.arguments?.getString("peerId") ?: return@composable
                                val convMatch = conversations.firstOrNull { peerId in it.participantIds }
                                val peerUser = activeUsers.firstOrNull { it.userId == peerId } ?: UserProfile(
                                    userId = peerId,
                                    starId = "LS-${peerId.take(6).uppercase()}",
                                    displayName = convMatch?.participantNames?.get(peerId) ?: "Live Star Host",
                                    avatarUrl = convMatch?.participantAvatars?.get(peerId) ?: "",
                                    online = false
                                )
                                val peerLiveRoom = (liveRoomsState as? UiState.Success)?.data
                                    ?.firstOrNull { it.hostId == peerId }
                                val directMessages by remember(peerId) {
                                    discoveryVm.observeDirectMessages(peerId)
                                }.collectAsStateWithLifecycle(initialValue = emptyList())

                                DirectChatScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    peer = peerUser,
                                    peerLiveRoom = peerLiveRoom,
                                    messages = directMessages,
                                    gifts = catalogGifts,
                                    luckyPlays = myLuckyPlays,
                                    platformSettings = platformSettings,
                                    onSendMessage = { text, type ->
                                        discoveryVm.sendDirectMessage(profile, peerUser, text, type)
                                    },
                                    onSendDirectGift = { gift, qty, useFromBag ->
                                        discoveryVm.sendDirectChatGift(
                                            sender = profile,
                                            recipient = peerUser,
                                            gift = gift,
                                            quantity = qty,
                                            settings = platformSettings,
                                            useFromBag = useFromBag
                                        )
                                    },
                                    onMarkRead = { discoveryVm.markConversationRead(peerId) },
                                    onWatchLive = { roomId -> navController.navigate("live_room/$roomId") },
                                    onOpenWallet = {
                                        walletInitialTab = 0
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenShop = { navController.navigate(ROUTE_SHOP) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_SOCIAL) {
                                SocialHubScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    activeUsers = activeUsers,
                                    liveRooms = (liveRoomsState as? UiState.Success)?.data.orEmpty(),
                                    followingList = followingList,
                                    followersList = followersList,
                                    notifications = notifications,
                                    myReports = myReports,
                                    initialTab = socialInitialTab,
                                    onToggleFollow = { target, isFollowing ->
                                        discoveryVm.toggleFollow(profile, target, isFollowing)
                                    },
                                    onMarkNotificationRead = discoveryVm::markNotificationRead,
                                    onSubmitReportOrSupport = { targetId, targetType, reason, details ->
                                        discoveryVm.submitSupportOrReport(profile.displayName, targetId, targetType, reason, details)
                                    },
                                    onOpenDirectChat = { peerId -> navController.navigate("direct_chat/$peerId") },
                                    onOpenRoom = { roomId -> navController.navigate("live_room/$roomId") }
                                )
                            }

                            composable(ROUTE_WALLET) {
                                WalletScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    privateInfo = privateInfo,
                                    packages = packages,
                                    deposits = deposits,
                                    transactions = transactions,
                                    withdrawals = withdrawals,
                                    platformSettings = platformSettings,
                                    initialTab = walletInitialTab,
                                    onOpenProfilePayoutSetup = {
                                        navController.navigate(ROUTE_PROFILE) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onSubmitDeposit = { pkg, method, cidNumber, senderPhone, screenshotUrl ->
                                        walletAgencyVm.submitDepositRequest(
                                            user = profile,
                                            pkg = pkg,
                                            paymentMethod = method,
                                            cidNumber = cidNumber,
                                            senderPhone = senderPhone,
                                            screenshotUrl = screenshotUrl,
                                            settings = platformSettings
                                        )
                                    },
                                    onRequestWithdrawal = { amount, method, account ->
                                        walletAgencyVm.requestWithdrawal(
                                            user = profile,
                                            diamondsAmount = amount,
                                            payoutMethod = method,
                                            payoutAccount = account,
                                            minDiamonds = platformSettings.minWithdrawalDiamonds,
                                            maxDiamonds = platformSettings.maxWithdrawalDiamonds,
                                            usdToInrRate = platformSettings.usdToInrRate,
                                            withdrawalFeeUsd = platformSettings.withdrawalFeeUsd
                                        )
                                    }
                                )
                            }

                            composable(ROUTE_AGENCY) {
                                AgencyScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    agencies = agencies,
                                    activeUsers = activeUsers,
                                    incomingInvitations = incomingInvitations,
                                    sentInvitations = sentInvitations,
                                    agenciesEnabled = platformSettings.agenciesEnabled,
                                    onCreateAgency = { name, desc, rate ->
                                        walletAgencyVm.createAgency(profile, name, desc, rate)
                                    },
                                    onInviteHost = walletAgencyVm::inviteHost,
                                    onRespondInvitation = walletAgencyVm::respondInvitation,
                                    onJoinByCode = walletAgencyVm::joinByCode
                                )
                            }

                            composable(ROUTE_PROFILE) {
                                ProfileSettingsScreen(
                                    strings = strings,
                                    currentUser = profile,
                                    privateInfo = privateInfo,
                                    isAdmin = isAdmin,
                                    liveRooms = (liveRoomsState as? UiState.Success)?.data.orEmpty(),
                                    platformSettings = platformSettings,
                                    todayKey = todayKey,
                                    betaOptions = betaOptions,
                                    onSavePayoutAccount = discoveryVm::savePayoutAccount,
                                    onGoToWithdraw = {
                                        walletInitialTab = 1
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onToggleBetaPip = { enabled ->
                                        scope.launch { betaStore.setPipEnabled(enabled) }
                                    },
                                    onToggleBetaAutoPip = { enabled ->
                                        scope.launch { betaStore.setAutoPipEnabled(enabled) }
                                    },
                                    onUpdateProfile = discoveryVm::updateProfile,
                                    onUpdateGalleryPhotos = discoveryVm::updateGalleryPhotos,
                                    onUpdatePreferences = discoveryVm::updatePreferences,
                                    onToggleOnline = discoveryVm::setOnlineStatus,
                                    onOpenHostVerification = { navController.navigate(ROUTE_HOST_VERIFICATION) },
                                    onOpenRewards = { section ->
                                        rewardsInitialSection = section
                                        navController.navigate(ROUTE_REWARDS)
                                    },
                                    onOpenGames = { navController.navigate(ROUTE_GAMES) },
                                    onOpenShop = { navController.navigate(ROUTE_SHOP) },
                                    onOpenRoom = { roomId -> navController.navigate("live_room/$roomId") },
                                    onOpenAdminPanel = { navController.navigate(ROUTE_ADMIN) },
                                    onSignOut = {
                                        signOutUser(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            beforeSignOut = {
                                                UserSocialRepository(context).updateOnlineStatus(false)
                                            }
                                        )
                                    }
                                )
                            }

                            composable(
                                route = ROUTE_LIVE_ROOM,
                                arguments = listOf(navArgument("roomId") { type = NavType.StringType })
                            ) { entry ->
                                val roomId = entry.arguments?.getString("roomId") ?: return@composable
                                val roomVm: LiveRoomViewModel = viewModel(
                                    key = "room_${currentUserId}_$roomId",
                                    factory = viewModelFactory {
                                        initializer {
                                            val app = checkNotNull(this[APPLICATION_KEY])
                                            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                            LiveRoomViewModel(
                                                roomRepo = LiveRoomRepository(db),
                                                walletRepo = WalletAgencyRepository(db),
                                                roomId = roomId
                                            )
                                        }
                                    }
                                )
                                val roomState by roomVm.roomState.collectAsStateWithLifecycle()
                                val messages by roomVm.messages.collectAsStateWithLifecycle()
                                val seats by roomVm.seats.collectAsStateWithLifecycle()
                                val audioCalls by roomVm.audioCalls.collectAsStateWithLifecycle()
                                val gifts by roomVm.gifts.collectAsStateWithLifecycle()
                                val activeGiftBurst by roomVm.activeGiftBurst.collectAsStateWithLifecycle()
                                val activeEntryBanner by roomVm.activeEntryBanner.collectAsStateWithLifecycle()
                                val latestLuckyResult by roomVm.latestLuckyResult.collectAsStateWithLifecycle()
                                val luckyPlays by remember(currentUserId) {
                                    roomVm.observeLuckyPlays(currentUserId)
                                }.collectAsStateWithLifecycle(initialValue = emptyList())
                                val pkHistory by roomVm.pkHistory.collectAsStateWithLifecycle()
                                val roomMsg by roomVm.actionMessage.collectAsStateWithLifecycle()
                                val currentRoomObj = (roomState as? UiState.Success)?.data
                                val isFollowingHost = currentRoomObj != null &&
                                    followingList.any { it.targetId == currentRoomObj.hostId }

                                LiveRoomScreen(
                                    roomState = roomState,
                                    messages = messages,
                                    seats = seats,
                                    audioCalls = audioCalls,
                                    gifts = gifts,
                                    activeGiftBurst = activeGiftBurst,
                                    activeEntryBanner = activeEntryBanner,
                                    luckyPlays = luckyPlays,
                                    latestLuckyResult = latestLuckyResult,
                                    platformSettings = platformSettings,
                                    currentUser = profile,
                                    activeUsers = activeUsers,
                                    liveRooms = (liveRoomsState as? UiState.Success)?.data.orEmpty(),
                                    pkHistory = pkHistory,
                                    isFollowingHost = isFollowingHost,
                                    betaOptions = betaOptions,
                                    onToggleFollowHost = {
                                        val hostRoom = currentRoomObj ?: return@LiveRoomScreen
                                        val targetProfile = activeUsers.firstOrNull { it.userId == hostRoom.hostId }
                                            ?: UserProfile(
                                                userId = hostRoom.hostId,
                                                starId = hostRoom.hostStarId,
                                                displayName = hostRoom.hostName,
                                                avatarUrl = hostRoom.hostAvatarUrl
                                            )
                                        discoveryVm.toggleFollow(profile, targetProfile, isFollowingHost)
                                    },
                                    actionMessage = roomMsg,
                                    onClearMessage = roomVm::clearMessage,
                                    onClearGiftBurst = roomVm::clearGiftBurst,
                                    onClearEntryBanner = roomVm::clearEntryBanner,
                                    onClearLuckyResult = roomVm::clearLuckyResult,
                                    onEnterRoom = roomVm::onEnterRoom,
                                    onAnnounceEquippedRide = roomVm::maybeAnnounceEquippedRide,
                                    onLeaveRoom = roomVm::onLeaveRoom,
                                    onRecordHostStreamMinute = roomVm::recordHostStreamMinute,
                                    onEndRoom = {
                                        roomVm.endLiveRoom {}
                                    },
                                    onSendMessage = { text -> roomVm.sendMessage(profile, text) },
                                    onSendGift = { r, g, pkSide, qty, recipientId, recipientName, useFromBag ->
                                        roomVm.sendGift(
                                            room = r,
                                            gift = g,
                                            sender = profile,
                                            pkSide = pkSide,
                                            quantity = qty,
                                            settings = platformSettings,
                                            recipientId = recipientId,
                                            recipientName = recipientName,
                                            useFromBag = useFromBag
                                        )
                                    },
                                    onClaimDailyLuckyTask = {
                                        roomVm.claimDailyLuckyTaskReward(platformSettings)
                                    },
                                    onStartPk = roomVm::startPkBattle,
                                    onEndPk = roomVm::endPkBattle,
                                    onReactPkSide = roomVm::reactToPkSide,
                                    onJoinSeat = { seatId -> roomVm.joinSeat(seatId, profile) },
                                    onInviteGuest = roomVm::inviteGuestToSeat,
                                    onVacateSeat = roomVm::vacateSeat,
                                    onToggleSeatLock = roomVm::toggleSeatLock,
                                    onToggleSeatMic = roomVm::toggleSeatMic,
                                    onSyncHostMicMuted = roomVm::updateHostMicMuted,
                                    onRequestAudioCall = { roomVm.requestAudioCall(profile) },
                                    onAttendAudioCall = roomVm::attendAudioCall,
                                    onAttendAllAudioCalls = roomVm::attendAllRingingCalls,
                                    onSetAudioCallOnAir = roomVm::setAudioCallActiveState,
                                    onToggleAudioCallMic = roomVm::toggleAudioCallMic,
                                    onCutAudioCall = roomVm::cutAudioCall,
                                    onCutAllAudioCalls = roomVm::cutAllAudioCalls,
                                    onToggleMuteUser = roomVm::toggleMuteUser,
                                    onBlockUser = roomVm::blockUser,
                                    onToggleModerator = roomVm::toggleModerator,
                                    onUpdateRoomLock = roomVm::updateRoomLock,
                                    onUnlockRoomWithPassword = roomVm::unlockRoomWithPassword,
                                    onReportRoom = { rId, reason, details ->
                                        discoveryVm.submitSupportOrReport(profile.displayName, rId, "ROOM", reason, details)
                                    },
                                    onToggleFollowUser = { target, isF ->
                                        discoveryVm.toggleFollow(profile, target, isF)
                                    },
                                    followingIds = followingList.map { it.targetId }.toSet(),
                                    onOpenDirectChat = { peerId -> navController.navigate("direct_chat/$peerId") },
                                    onOpenRoom = { targetRoomId -> navController.navigate("live_room/$targetRoomId") },
                                    onOpenShop = { navController.navigate(ROUTE_SHOP) },
                                    onGoToWallet = { navController.navigate(ROUTE_WALLET) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_GO_LIVE_PARTY) {
                                LivePartySetupScreen(
                                    currentUser = profile,
                                    onOpenHostVerification = {
                                        navController.navigate(ROUTE_HOST_VERIFICATION)
                                    },
                                    onLaunchRoom = { title, category, coverKey, maxSeats, roomType, crownSeats, roomLocked, roomPassword, privateTwoUserOnly ->
                                        discoveryVm.startLiveStream(
                                            host = profile,
                                            title = title,
                                            category = category,
                                            coverKey = coverKey,
                                            maxSeats = maxSeats,
                                            roomType = roomType,
                                            crownSeatCount = crownSeats,
                                            roomLocked = roomLocked,
                                            roomPassword = roomPassword,
                                            privateTwoUserOnly = privateTwoUserOnly
                                        ) { newRoomId ->
                                            navController.navigate("live_room/$newRoomId") {
                                                popUpTo(ROUTE_GO_LIVE_PARTY) { inclusive = true }
                                            }
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_HOST_VERIFICATION) {
                                HostVerificationScreen(
                                    currentUser = profile,
                                    privateInfo = privateInfo,
                                    onSubmitVerification = { gender, username, displayName, cityCountry, bio, originalLivePhotoUrl, faceSelfieUri, verifiedPhoneNumber, onComplete ->
                                        discoveryVm.submitHostVerification(
                                            profile = profile,
                                            gender = gender,
                                            username = username,
                                            displayName = displayName,
                                            cityCountry = cityCountry,
                                            bio = bio,
                                            originalLivePhotoUrl = originalLivePhotoUrl,
                                            faceSelfieUri = faceSelfieUri,
                                            verifiedPhoneNumber = verifiedPhoneNumber,
                                            onComplete = onComplete
                                        )
                                    },
                                    onGoLiveNow = {
                                        navController.navigate(ROUTE_GO_LIVE_PARTY) {
                                            popUpTo(ROUTE_HOST_VERIFICATION) { inclusive = true }
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_CAMERA) {
                                val cameraRoom = activeCameraRoom
                                val isStreaming = cameraRoom != null && cameraRoom.status == "LIVE"
                                CameraScreen(
                                    currentUser = profile,
                                    streamTitle = cameraRoom?.title ?: "${profile.displayName}'s Live Stream",
                                    viewerCount = cameraRoom?.viewerCount ?: 0L,
                                    coinsEarned = cameraRoom?.totalDiamondsEarned ?: 0L,
                                    isStreaming = isStreaming,
                                    isBusy = isCameraStreamBusy,
                                    pipEnabled = betaOptions.pipEnabled,
                                    autoPipEnabled = betaOptions.autoPipEnabled,
                                    onOpenHostVerification = {
                                        navController.navigate(ROUTE_HOST_VERIFICATION)
                                    },
                                    onStartStreaming = { title ->
                                        discoveryVm.startCameraStream(profile, title)
                                    },
                                    onStopStreaming = {
                                        discoveryVm.stopCameraStream()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_ADMIN) {
                                val adminVm: AdminViewModel = viewModel(
                                    key = "admin_$currentUserId",
                                    factory = viewModelFactory {
                                        initializer {
                                            val app = checkNotNull(this[APPLICATION_KEY])
                                            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                            AdminViewModel(AdminRepository(db), WalletAgencyRepository(db))
                                        }
                                    }
                                )
                                AdminPanelScreen(
                                    adminViewModel = adminVm,
                                    onOpenLiveRoom = { roomId -> navController.navigate("live_room/$roomId") },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_GAMES) {
                                GamesScreen(
                                    currentUser = profile,
                                    gamesEnabled = platformSettings.gamesEnabled,
                                    minStakeCoins = platformSettings.gamesMinStakeCoins,
                                    maxStakeCoins = platformSettings.gamesMaxStakeCoins,
                                    onPlayGame = { gameTitle, betCoins, payoutCoins, summaryText, onFinished ->
                                        walletAgencyVm.playCoinGame(
                                            gameTitle = gameTitle,
                                            betCoins = betCoins,
                                            payoutCoins = payoutCoins,
                                            summaryText = summaryText,
                                            onFinished = onFinished
                                        )
                                    },
                                    onOpenWallet = {
                                        walletInitialTab = 0
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_REWARDS) {
                                val hasPkActivityToday = (liveRoomsState as? UiState.Success)?.data
                                    ?.any { it.hostId == profile.userId && it.pkActive } == true
                                RewardCenterScreen(
                                    currentUser = profile,
                                    settings = platformSettings,
                                    myReferrals = myReferrals,
                                    myReferredStatus = myReferredStatus,
                                    todayKey = todayKey,
                                    initialSection = rewardsInitialSection,
                                    onClaimReward = { missionType ->
                                        walletAgencyVm.claimHourlyReward(
                                            missionType = missionType,
                                            settings = platformSettings,
                                            hasActivePkToday = hasPkActivityToday
                                        )
                                    },
                                    onApplyReferralCode = { rawCode ->
                                        walletAgencyVm.applyReferralCode(
                                            currentUser = profile,
                                            rawCodeOrLink = rawCode,
                                            settings = platformSettings
                                        )
                                    },
                                    onGoToLiveSetup = {
                                        val isAllowed = profile.evaluateLiveEligibility().canGoLiveNow
                                        navController.navigate(
                                            if (isAllowed) ROUTE_GO_LIVE_PARTY else ROUTE_HOST_VERIFICATION
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ROUTE_SHOP) {
                                ShopScreen(
                                    currentUser = profile,
                                    activeUsers = activeUsers,
                                    liveRooms = (liveRoomsState as? UiState.Success)?.data.orEmpty(),
                                    platformSettings = platformSettings,
                                    onBuyOrGiftItem = { item, targetRecipient, equipImmediately ->
                                        walletAgencyVm.purchaseShopItem(
                                            currentUser = profile,
                                            item = item,
                                            targetRecipient = targetRecipient,
                                            equipImmediately = equipImmediately,
                                            settings = platformSettings
                                        )
                                    },
                                    onEquipItem = { item, unequip ->
                                        walletAgencyVm.equipShopItem(
                                            currentUser = profile,
                                            item = item,
                                            unequip = unequip
                                        )
                                    },
                                    onOpenWallet = {
                                        walletInitialTab = 0
                                        navController.navigate(ROUTE_WALLET) {
                                            popUpTo(ROUTE_DISCOVER) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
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
