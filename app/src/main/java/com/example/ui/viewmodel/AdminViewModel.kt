package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.AdminActivityLog
import com.example.data.model.AdminRecord
import com.example.data.model.Agency
import com.example.data.model.DepositRequest
import com.example.data.model.LiveRoom
import com.example.data.model.PlatformSettings
import com.example.data.model.PromoBanner
import com.example.data.model.RechargePackage
import com.example.data.model.ReferralRecord
import com.example.data.model.ReportTicket
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.AdminRepository
import com.example.data.repository.WalletAgencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepo: AdminRepository,
    private val walletRepo: WalletAgencyRepository
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val users: StateFlow<List<UserProfile>> = adminRepo.observeAllUsers()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val rooms: StateFlow<List<LiveRoom>> = adminRepo.observeAllRooms()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val gifts: StateFlow<List<VirtualGift>> = adminRepo.observeAllGifts()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val packages: StateFlow<List<RechargePackage>> = adminRepo.observeAllPackages()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequest>> = adminRepo.observeAllWithdrawals()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val deposits: StateFlow<List<DepositRequest>> = adminRepo.observeAllDeposits()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencies: StateFlow<List<Agency>> = adminRepo.observeAllAgencies()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<WalletTransaction>> = adminRepo.observeAllTransactions()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val banners: StateFlow<List<PromoBanner>> = adminRepo.observeAllBanners()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reports: StateFlow<List<ReportTicket>> = adminRepo.observeAllReports()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val admins: StateFlow<List<AdminRecord>> = adminRepo.observeAdmins()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminLogs: StateFlow<List<AdminActivityLog>> = adminRepo.observeAdminLogs()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val referrals: StateFlow<List<ReferralRecord>> = adminRepo.observeAllReferrals()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val settings: StateFlow<PlatformSettings> = walletRepo.observePlatformSettings()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlatformSettings())

    fun clearMessage() {
        _statusMessage.value = null
    }

    private fun handleResult(res: Result<Unit>, okMsg: String) {
        res.onSuccess { _statusMessage.value = okMsg }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Admin operation failed" }
    }

    fun setUserStatus(uid: String, status: String) = viewModelScope.launch {
        handleResult(adminRepo.updateUserAccountStatus(uid, status), "User marked $status")
    }

    fun setUserRole(uid: String, role: String) = viewModelScope.launch {
        handleResult(adminRepo.updateUserRole(uid, role), "User role set to $role")
    }

    fun setUserLevel(uid: String, level: Long) = viewModelScope.launch {
        handleResult(adminRepo.updateUserLevel(uid, level), "User level set to Lv. $level")
    }

    fun setHostVerified(uid: String, verified: Boolean) = viewModelScope.launch {
        handleResult(
            adminRepo.approveHostVerification(uid, verified),
            if (verified) "Host verification approved" else "Host verification revoked"
        )
    }

    fun adjustWallet(uid: String, coinsDelta: Long, diamondsDelta: Long, reason: String) = viewModelScope.launch {
        handleResult(adminRepo.adjustUserWallet(uid, coinsDelta, diamondsDelta, reason), "Wallet adjusted")
    }

    fun forceEndRoom(roomId: String) = viewModelScope.launch {
        handleResult(adminRepo.forceEndRoom(roomId), "Live room ended by Admin")
    }

    fun forceEndPk(roomId: String) = viewModelScope.launch {
        handleResult(adminRepo.forceEndPk(roomId), "PK battle ended by Admin")
    }

    fun updateRoomLock(roomId: String, locked: Boolean, password: String, twoUserOnly: Boolean) = viewModelScope.launch {
        handleResult(
            adminRepo.updateRoomLockByAdmin(roomId, locked, password, twoUserOnly),
            if (locked) "Room locked with password" else "Room unlocked"
        )
    }

    fun deleteRoom(roomId: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteRoom(roomId), "Room deleted")
    }

    fun updateFullUserProfile(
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
    ) = viewModelScope.launch {
        handleResult(
            adminRepo.updateFullUserProfileByAdmin(
                targetUid = uid,
                displayName = displayName,
                username = username,
                starId = starId,
                bio = bio,
                gender = gender,
                userLevel = userLevel,
                role = role,
                accountStatus = accountStatus,
                online = online,
                hostVerified = hostVerified,
                faceVerified = faceVerified,
                agencyId = agencyId
            ),
            "Updated profile for $displayName"
        )
    }

    fun deleteUser(uid: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteUserByAdmin(uid), "User removed")
    }

    fun saveGift(
        giftId: String?,
        name: String,
        category: String,
        coinPrice: Long,
        diamondValue: Long,
        iconKey: String,
        active: Boolean,
        luckyReturnEnabled: Boolean = false,
        unlit: Boolean = false
    ) = viewModelScope.launch {
        handleResult(
            adminRepo.saveGift(
                giftId = giftId,
                name = name,
                category = category,
                coinPrice = coinPrice,
                diamondValue = diamondValue,
                iconKey = iconKey,
                active = active,
                luckyReturnEnabled = luckyReturnEnabled,
                unlit = unlit
            ),
            "Gift '$name' saved"
        )
    }

    fun deleteGift(giftId: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteGift(giftId), "Gift deleted")
    }

    fun savePackage(
        packageId: String?,
        title: String,
        coins: Long,
        bonusCoins: Long,
        priceUsd: Double,
        badge: String,
        active: Boolean
    ) = viewModelScope.launch {
        handleResult(
            adminRepo.saveRechargePackage(packageId, title, coins, bonusCoins, priceUsd, badge, active),
            "Package '$title' saved"
        )
    }

    fun deletePackage(packageId: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteRechargePackage(packageId), "Package deleted")
    }

    fun resolveWithdrawal(withdrawal: WithdrawalRequest, approve: Boolean, note: String) = viewModelScope.launch {
        handleResult(
            adminRepo.resolveWithdrawal(withdrawal, approve, note),
            if (approve) "Withdrawal approved" else "Withdrawal rejected & coins refunded"
        )
    }

    fun resolveDepositRequest(deposit: DepositRequest, approve: Boolean, note: String) = viewModelScope.launch {
        handleResult(
            adminRepo.resolveDepositRequest(deposit, approve, note),
            if (approve) "Deposit approved & coins added to ${deposit.userName}!" else "Deposit rejected"
        )
    }

    fun toggleAgencyStatus(agencyId: String, active: Boolean) = viewModelScope.launch {
        handleResult(adminRepo.toggleAgencyStatus(agencyId, active), "Agency status updated")
    }

    fun saveAgency(
        agencyId: String?,
        owner: UserProfile?,
        name: String,
        description: String,
        commissionRatePercent: Long,
        status: String
    ) = viewModelScope.launch {
        handleResult(
            adminRepo.saveAgencyByAdmin(agencyId, owner, name, description, commissionRatePercent, status),
            if (agencyId == null) "Agency '$name' created" else "Agency '$name' updated"
        )
    }

    fun deleteAgency(agencyId: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteAgencyByAdmin(agencyId), "Agency deleted")
    }

    fun createBanner(
        title: String,
        subtitle: String,
        imageKey: String,
        actionRoute: String = "discover",
        active: Boolean = true
    ) = viewModelScope.launch {
        handleResult(adminRepo.createBanner(title, subtitle, imageKey, active, actionRoute), "Banner published")
    }

    fun updateBanner(
        bannerId: String,
        title: String,
        subtitle: String,
        imageKey: String,
        actionRoute: String,
        active: Boolean
    ) = viewModelScope.launch {
        handleResult(adminRepo.updateBanner(bannerId, title, subtitle, imageKey, actionRoute, active), "Banner updated")
    }

    fun toggleBanner(bannerId: String, active: Boolean) = viewModelScope.launch {
        handleResult(adminRepo.toggleBanner(bannerId, active), "Banner status updated")
    }

    fun deleteBanner(bannerId: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteBanner(bannerId), "Banner deleted")
    }

    fun broadcastNotification(recipientId: String, title: String, body: String) = viewModelScope.launch {
        handleResult(adminRepo.broadcastNotification(recipientId, title, body), "Notification sent")
    }

    fun resolveTicket(ticketId: String, status: String, reply: String) = viewModelScope.launch {
        handleResult(adminRepo.resolveReportTicket(ticketId, status, reply), "Ticket marked $status")
    }

    fun deleteTicket(ticketId: String) = viewModelScope.launch {
        handleResult(adminRepo.deleteReportTicket(ticketId), "Ticket deleted")
    }

    fun updatePlatformSettings(settings: PlatformSettings) = viewModelScope.launch {
        handleResult(adminRepo.updatePlatformSettings(settings), "Platform settings saved")
    }

    fun refreshDefaultCatalog() = viewModelScope.launch {
        handleResult(adminRepo.seedDefaultCatalogIfEmpty(), "Default gifts, packages & config synced")
    }

    fun grantAdminRole(uid: String, displayName: String, role: String, permissions: List<String>) = viewModelScope.launch {
        handleResult(adminRepo.grantAdminRole(uid, displayName, role, permissions), "Admin role granted")
    }

    fun revokeAdminRole(uid: String) = viewModelScope.launch {
        handleResult(adminRepo.revokeAdminRole(uid), "Admin role revoked")
    }

    fun saveAdminHost(
        hostId: String?,
        displayName: String,
        starId: String,
        bio: String,
        avatarUrl: String,
        role: String,
        coins: Long,
        diamonds: Long,
        online: Boolean,
        accountStatus: String = "ACTIVE",
        onSaved: (String) -> Unit = {}
    ) = viewModelScope.launch {
        adminRepo.saveAdminHost(
            hostId = hostId,
            displayName = displayName,
            starId = starId,
            bio = bio,
            avatarUrl = avatarUrl,
            role = role,
            coins = coins,
            diamonds = diamonds,
            online = online,
            accountStatus = accountStatus
        ).onSuccess { savedId ->
            _statusMessage.value = if (hostId == null) "New host '$displayName' generated!" else "Host '$displayName' updated!"
            onSaved(savedId)
        }.onFailure {
            _statusMessage.value = it.localizedMessage ?: "Failed to save host"
        }
    }

    fun saveAdminLiveStreamPost(
        roomId: String?,
        host: UserProfile,
        title: String,
        category: String,
        coverKey: String,
        roomType: String,
        maxGuestSeats: Long,
        viewerCount: Long,
        totalDiamondsEarned: Long,
        status: String = "LIVE",
        crownSeatCount: Long? = null
    ) = viewModelScope.launch {
        adminRepo.saveAdminLiveStreamPost(
            roomId = roomId,
            host = host,
            title = title,
            category = category,
            coverKey = coverKey,
            roomType = roomType,
            maxGuestSeats = maxGuestSeats,
            viewerCount = viewerCount,
            totalDiamondsEarned = totalDiamondsEarned,
            status = status,
            crownSeatCount = crownSeatCount
        ).onSuccess {
            _statusMessage.value = if (roomId == null) "Live stream post '$title' published!" else "Live stream post '$title' updated!"
        }.onFailure {
            _statusMessage.value = it.localizedMessage ?: "Failed to save live stream post"
        }
    }

    fun publishPresetAudioRooms(host: UserProfile) = viewModelScope.launch {
        adminRepo.publishPresetAudioRooms(host)
            .onSuccess { count ->
                _statusMessage.value = "Created $count ready Audio Rooms (4, 6, 8, 10, 20, 30, 50 & 100 seats)!"
            }
            .onFailure {
                _statusMessage.value = it.localizedMessage ?: "Failed to create preset audio rooms"
            }
    }

    fun verifyReferralMonth(referral: ReferralRecord) = viewModelScope.launch {
        handleResult(
            adminRepo.verifyReferralMonth(referral),
            "Verified +1 active live month for ${referral.referredUserName}"
        )
    }

    fun resolveReferralPayout(referral: ReferralRecord, approve: Boolean, note: String) = viewModelScope.launch {
        handleResult(
            adminRepo.resolveReferralPayout(referral, approve, note),
            if (approve) "$${referral.rewardUsd.toInt()} Referral bonus credited to ${referral.referrerName}!" else "Referral marked rejected"
        )
    }

    fun adjustHostRewardMinutes(targetUid: String, liveMins: Long, partyMins: Long) = viewModelScope.launch {
        handleResult(
            adminRepo.adjustHostRewardMinutes(targetUid, liveMins, partyMins),
            "Host reward minutes updated (Live ${liveMins}m / Party ${partyMins}m)"
        )
    }
}
