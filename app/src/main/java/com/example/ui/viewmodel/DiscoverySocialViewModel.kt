package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.AppNotification
import com.example.data.model.DirectConversation
import com.example.data.model.DirectMessage
import com.example.data.model.FollowRelation
import com.example.data.model.LiveRoom
import com.example.data.model.LuckyPlayRecord
import com.example.data.model.LuckyPlayResult
import com.example.data.model.PlatformSettings
import com.example.data.model.PromoBanner
import com.example.data.model.ReportTicket
import com.example.data.model.UiState
import com.example.data.model.UserPrivateInfo
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.defaultCrownSeatsForTotal
import com.example.data.repository.AdminRepository
import com.example.data.repository.LiveRoomRepository
import com.example.data.repository.UserSocialRepository
import com.example.data.repository.WalletAgencyRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DiscoverySocialViewModel(
    private val userRepo: UserSocialRepository,
    private val roomRepo: LiveRoomRepository,
    private val walletRepo: WalletAgencyRepository,
    private val adminRepo: AdminRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _activeCameraRoomId = MutableStateFlow<String?>(null)
    private val _isCameraStreamBusy = MutableStateFlow(false)
    val isCameraStreamBusy: StateFlow<Boolean> = _isCameraStreamBusy.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeCameraRoom: StateFlow<LiveRoom?> = _activeCameraRoomId
        .flatMapLatest { roomId ->
            if (roomId.isNullOrBlank()) flowOf(null) else roomRepo.observeRoom(roomId)
        }
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val currentUser: StateFlow<UiState<UserProfile?>> = userRepo.observeCurrentUser(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing user", root)
            emit(UiState.Error(root.message ?: "Failed to load user profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val privateInfo: StateFlow<UserPrivateInfo?> = userRepo.observePrivateInfo(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _refreshTick = MutableStateFlow(0)
    private val _isRefreshingFeed = MutableStateFlow(false)
    val isRefreshingFeed: StateFlow<Boolean> = _isRefreshingFeed.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val liveRooms: StateFlow<UiState<List<LiveRoom>>> = _refreshTick
        .flatMapLatest { roomRepo.observeLiveRooms() }
        .onEach { _isRefreshingFeed.value = false }
        .map<List<LiveRoom>, UiState<List<LiveRoom>>> { UiState.Success(it) }
        .catch { error ->
            _isRefreshingFeed.value = false
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing live rooms", root)
            emit(UiState.Error(root.message ?: "Failed to observe live rooms"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    fun reloadLiveFeed() {
        _isRefreshingFeed.value = true
        _refreshTick.value += 1
    }

    val activeUsers: StateFlow<List<UserProfile>> = userRepo.observeActiveUsers()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val followingList: StateFlow<List<FollowRelation>> = userRepo.observeFollowing(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val followersList: StateFlow<List<FollowRelation>> = userRepo.observeFollowers(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<AppNotification>> = userRepo.observeNotifications(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val banners: StateFlow<List<PromoBanner>> = walletRepo.observeActiveBanners()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myReports: StateFlow<List<ReportTicket>> = userRepo.observeMyReports(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val conversations: StateFlow<List<DirectConversation>> = userRepo.observeDirectConversations(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun observeDirectMessages(peerUserId: String): Flow<List<DirectMessage>> {
        val convId = userRepo.conversationIdFor(currentUserId, peerUserId)
        return userRepo.observeDirectMessages(convId, currentUserId)
            .catch { unwrapFirestoreError(it) }
    }

    fun observeLuckyPlays(userId: String): Flow<List<LuckyPlayRecord>> =
        roomRepo.observeUserLuckyPlays(userId)
            .catch { emit(emptyList()) }

    val gifts: StateFlow<List<VirtualGift>> = walletRepo.observeActiveGifts()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            userRepo.ensureUserProfile()
            val admin = adminRepo.checkIsAdmin(currentUserId)
            _isAdmin.value = admin
            if (admin) {
                adminRepo.seedDefaultCatalogIfEmpty()
            }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun startLiveStream(
        host: UserProfile,
        title: String,
        category: String,
        coverKey: String,
        maxSeats: Int,
        roomType: String = "LIVE",
        crownSeatCount: Int = defaultCrownSeatsForTotal(maxSeats),
        roomLocked: Boolean = false,
        roomPassword: String = "",
        privateTwoUserOnly: Boolean = false,
        onRoomCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            roomRepo.startLiveRoom(
                host = host,
                title = title,
                category = category,
                coverKey = coverKey,
                maxSeats = maxSeats,
                roomType = roomType,
                crownSeatCount = crownSeatCount,
                roomLocked = roomLocked,
                roomPassword = roomPassword,
                privateTwoUserOnly = privateTwoUserOnly
            )
                .onSuccess { roomId -> onRoomCreated(roomId) }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to start live room" }
        }
    }

    fun startCameraStream(host: UserProfile, title: String) {
        if (_isCameraStreamBusy.value) return
        viewModelScope.launch {
            _isCameraStreamBusy.value = true
            roomRepo.startLiveRoom(
                host = host,
                title = title,
                category = "Talent",
                coverKey = "stage",
                maxSeats = 6
            ).onSuccess { roomId ->
                _activeCameraRoomId.value = roomId
                _actionMessage.value = "You are now LIVE!"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to start camera stream"
            }
            _isCameraStreamBusy.value = false
        }
    }

    fun stopCameraStream() {
        val roomId = _activeCameraRoomId.value ?: return
        if (_isCameraStreamBusy.value) return
        viewModelScope.launch {
            _isCameraStreamBusy.value = true
            roomRepo.endLiveRoom(roomId)
                .onSuccess {
                    _activeCameraRoomId.value = null
                    _actionMessage.value = "Stream stopped"
                }
                .onFailure {
                    _actionMessage.value = it.localizedMessage ?: "Failed to stop stream"
                }
            _isCameraStreamBusy.value = false
        }
    }

    fun toggleFollow(currentUser: UserProfile, target: UserProfile, isCurrentlyFollowing: Boolean) {
        viewModelScope.launch {
            val res = if (isCurrentlyFollowing) {
                userRepo.unfollowUser(target.userId)
            } else {
                userRepo.followUser(currentUser, target)
            }
            res.onFailure { _actionMessage.value = it.localizedMessage ?: "Follow action failed" }
        }
    }

    fun updateProfile(displayName: String, bio: String, avatarUrl: String) {
        viewModelScope.launch {
            userRepo.updateProfile(displayName, bio, avatarUrl)
                .onSuccess { _actionMessage.value = "Profile updated" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    fun updateGalleryPhotos(photos: List<String>) {
        viewModelScope.launch {
            userRepo.updateGalleryPhotos(photos)
                .onSuccess { _actionMessage.value = "Host gallery updated (${photos.size}/6)" }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update gallery" }
        }
    }

    fun updatePreferences(language: String, darkMode: Boolean) {
        viewModelScope.launch {
            userRepo.updatePreferences(language, darkMode)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update settings" }
        }
    }

    fun setOnlineStatus(online: Boolean) {
        viewModelScope.launch {
            userRepo.updateOnlineStatus(online)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            userRepo.markNotificationRead(id)
        }
    }

    fun sendDirectMessage(
        sender: UserProfile,
        recipient: UserProfile,
        text: String,
        messageType: String = "TEXT"
    ) {
        viewModelScope.launch {
            userRepo.sendDirectMessage(sender, recipient, text, messageType)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to send message" }
        }
    }

    fun sendDirectChatGift(
        sender: UserProfile,
        recipient: UserProfile,
        gift: VirtualGift,
        quantity: Long = 1L,
        settings: PlatformSettings = PlatformSettings(),
        useFromBag: Boolean = false,
        onResult: (LuckyPlayResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            roomRepo.sendDirectChatGift(
                sender = sender,
                recipient = recipient,
                gift = gift,
                quantity = quantity,
                settings = settings,
                useFromBag = useFromBag
            )
                .onSuccess { result ->
                    onResult(result)
                    _actionMessage.value = when {
                        result.fromBag -> "Sent ${result.quantity}x ${result.giftName} from your Bag to ${recipient.displayName}!"
                        result.returnCoins > 0L && result.backGiftName.isNotBlank() ->
                            "Lucky Win! +${result.returnCoins} Coins & +1 Back Gift (${result.backGiftName})!"
                        result.returnCoins > 0L ->
                            "Lucky Win! +${result.returnCoins} Coins returned (${result.multiplierLabel})"
                        result.backGiftName.isNotBlank() ->
                            "Back Gift Won! +1 ${result.backGiftName} added to your Bag!"
                        else -> "Sent ${result.quantity}x ${result.giftName} to ${recipient.displayName}!"
                    }
                }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to send chat gift" }
        }
    }

    fun markConversationRead(peerUserId: String) {
        viewModelScope.launch {
            userRepo.markConversationRead(peerUserId)
        }
    }

    fun submitSupportOrReport(
        reporterName: String,
        targetId: String,
        targetType: String,
        reason: String,
        details: String
    ) {
        viewModelScope.launch {
            userRepo.submitReportOrSupport(reporterName, targetId, targetType, reason, details)
                .onSuccess { _actionMessage.value = "Submitted successfully. Our team will review it." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Submission failed" }
        }
    }

    fun savePayoutAccount(
        payoutMethod: String,
        payoutAccount: String,
        accountTitle: String,
        bankName: String,
        contactPhone: String,
        onSaved: () -> Unit = {}
    ) {
        val cleanMethod = payoutMethod.trim()
        val cleanAccount = payoutAccount.trim()
        val cleanTitle = accountTitle.trim()
        val cleanBank = bankName.trim()
        val cleanPhone = contactPhone.trim().take(24)

        if (cleanTitle.length < 2) {
            _actionMessage.value = "Enter account holder name / title."
            return
        }
        var resolvedBank = ""
        var resolvedNetwork = "TRC20"
        if (cleanMethod == "Bank Account") {
            if (cleanBank.length < 2) {
                _actionMessage.value = "Enter or select your Bank name."
                return
            }
            if (cleanAccount.replace("-", "").replace(" ", "").length < 8) {
                _actionMessage.value = "Enter a valid Bank Account number or IBAN."
                return
            }
            resolvedBank = cleanBank
        } else if (cleanMethod == "Binance USDT") {
            if (cleanAccount.length < 6) {
                _actionMessage.value = "Enter a valid Binance USDT address (TRC20/BEP20) or Binance Pay ID."
                return
            }
            resolvedNetwork = cleanBank.ifBlank { "TRC20" }.take(30)
        } else if (cleanAccount.filter { it.isDigit() }.length < 10) {
            _actionMessage.value = "Enter a valid $cleanMethod account number."
            return
        }

        viewModelScope.launch {
            userRepo.saveVerifiedPayoutAccount(
                payoutMethod = cleanMethod,
                payoutAccount = cleanAccount,
                accountTitle = cleanTitle,
                bankName = resolvedBank,
                verifiedPhoneNumber = cleanPhone,
                binanceNetwork = resolvedNetwork
            ).onSuccess {
                _actionMessage.value = "$cleanMethod account saved separately in your Profile!"
                onSaved()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save payout account"
            }
        }
    }

    fun submitHostVerification(
        profile: UserProfile,
        gender: String,
        username: String,
        displayName: String,
        cityCountry: String,
        bio: String,
        originalLivePhotoUrl: String,
        faceSelfieUri: String,
        verifiedPhoneNumber: String,
        onComplete: (canGoLiveNow: Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            userRepo.saveHostVerification(
                gender = gender,
                username = username,
                displayName = displayName,
                cityCountry = cityCountry,
                bio = bio,
                originalLivePhotoUrl = originalLivePhotoUrl,
                faceSelfieUri = faceSelfieUri,
                verifiedPhoneNumber = verifiedPhoneNumber,
                currentAvatarUrl = profile.avatarUrl
            ).onSuccess {
                val isFemale = gender.equals("FEMALE", ignoreCase = true)
                val level = profile.effectiveLevel()
                val canLiveNow = isFemale || level >= 5L
                _actionMessage.value = if (isFemale) {
                    "Host Verified! Women can go LIVE immediately."
                } else if (level >= 5L) {
                    "Host Verified & Level $level unlocked! Ready to go LIVE."
                } else {
                    "Verification saved! Reach Level 5 to unlock Live Streaming (Current: Lv. $level / 5)."
                }
                onComplete(canLiveNow)
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save host verification"
            }
        }
    }

    private companion object {
        const val TAG = "DiscoverySocialVM"
    }
}
