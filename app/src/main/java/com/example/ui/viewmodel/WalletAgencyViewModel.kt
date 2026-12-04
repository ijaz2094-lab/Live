package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.Agency
import com.example.data.model.AgencyInvitation
import com.example.data.model.DepositRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.RechargePackage
import com.example.data.model.ReferralRecord
import com.example.data.model.ShopItem
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import com.example.data.repository.WalletAgencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class WalletAgencyViewModel(
    private val repo: WalletAgencyRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val gifts: StateFlow<List<VirtualGift>> = repo.observeActiveGifts()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val packages: StateFlow<List<RechargePackage>> = repo.observeActivePackages()
        .map { list ->
            val legacyLargeCoins = setOf(2_003_000L, 3_500_000L, 6_000_000L, 9_000_000L)
            val upgraded = list.map { pkg ->
                val isLegacy = pkg.coins < 10_000L || pkg.coins in legacyLargeCoins
                when {
                    isLegacy && pkg.priceUsd <= 1.5 -> pkg.copy(
                        title = "Starter Coin Pack",
                        coins = 10_000L,
                        bonusCoins = 0L,
                        priceUsd = 0.99,
                        badge = "₹300 • Starter"
                    )
                    isLegacy && pkg.priceUsd <= 6.0 -> pkg.copy(
                        title = "Creator Coin Pack",
                        coins = 50_000L,
                        bonusCoins = 2_500L,
                        priceUsd = 4.95,
                        badge = "₹1,500 • Popular"
                    )
                    isLegacy && pkg.priceUsd <= 15.0 -> pkg.copy(
                        title = "VIP Coin Chest",
                        coins = 100_000L,
                        bonusCoins = 10_000L,
                        priceUsd = 9.90,
                        badge = "₹3,000 • +10% Bonus"
                    )
                    isLegacy && pkg.priceUsd <= 25.0 -> pkg.copy(
                        title = "Royal Coin Vault",
                        coins = 200_000L,
                        bonusCoins = 30_000L,
                        priceUsd = 19.80,
                        badge = "₹6,000 • Best Value"
                    )
                    isLegacy -> pkg.copy(
                        title = "Supernova Coin Vault",
                        coins = 400_000L,
                        bonusCoins = 80_000L,
                        priceUsd = 39.60,
                        badge = "₹12,000 • VIP"
                    )
                    else -> pkg
                }
            }
            upgraded.ifEmpty {
                listOf(
                    RechargePackage(
                        id = "coin_300_starter",
                        title = "Starter Coin Pack",
                        coins = 10_000L,
                        bonusCoins = 0L,
                        priceUsd = 0.99,
                        badge = "₹300 • Starter",
                        active = true
                    ),
                    RechargePackage(
                        id = "coin_creator_pack",
                        title = "Creator Coin Pack",
                        coins = 50_000L,
                        bonusCoins = 2_500L,
                        priceUsd = 4.95,
                        badge = "₹1,500 • Popular",
                        active = true
                    ),
                    RechargePackage(
                        id = "coin_vip_chest",
                        title = "VIP Coin Chest",
                        coins = 100_000L,
                        bonusCoins = 10_000L,
                        priceUsd = 9.90,
                        badge = "₹3,000 • +10% Bonus",
                        active = true
                    ),
                    RechargePackage(
                        id = "coin_royal_vault",
                        title = "Royal Coin Vault",
                        coins = 200_000L,
                        bonusCoins = 30_000L,
                        priceUsd = 19.80,
                        badge = "₹6,000 • Best Value",
                        active = true
                    ),
                    RechargePackage(
                        id = "coin_supernova_vault",
                        title = "Supernova Coin Vault",
                        coins = 400_000L,
                        bonusCoins = 80_000L,
                        priceUsd = 39.60,
                        badge = "₹12,000 • VIP",
                        active = true
                    )
                )
            }
        }
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<WalletTransaction>> = repo.observeUserTransactions(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequest>> = repo.observeUserWithdrawals(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val deposits: StateFlow<List<DepositRequest>> = repo.observeUserDeposits(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencies: StateFlow<List<Agency>> = repo.observeActiveAgencies()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val incomingInvitations: StateFlow<List<AgencyInvitation>> = repo.observeIncomingInvitations(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val sentInvitations: StateFlow<List<AgencyInvitation>> = repo.observeSentInvitations(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val platformSettings: StateFlow<PlatformSettings> = repo.observePlatformSettings()
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlatformSettings())

    val myReferrals: StateFlow<List<ReferralRecord>> = repo.observeMyReferrals(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myReferredStatus: StateFlow<ReferralRecord?> = repo.observeMyReferredStatus(currentUserId)
        .catch { unwrapFirestoreError(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    fun currentDayKey(): String = repo.currentDayKey()

    fun clearMessage() {
        _statusMessage.value = null
    }

    fun submitDepositRequest(
        user: UserProfile,
        pkg: RechargePackage,
        paymentMethod: String,
        cidNumber: String,
        senderPhone: String,
        screenshotUrl: String,
        settings: PlatformSettings
    ) {
        viewModelScope.launch {
            repo.submitDepositRequest(
                currentUser = user,
                pkg = pkg,
                paymentMethod = paymentMethod,
                cidNumber = cidNumber,
                senderPhone = senderPhone,
                screenshotUrl = screenshotUrl,
                settings = settings
            )
                .onSuccess {
                    val formatted = NumberFormat.getNumberInstance(Locale.US).format(pkg.coins + pkg.bonusCoins)
                    _statusMessage.value = "Deposit submitted for $formatted Coins! Admin will verify CID & screenshot."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Deposit submission failed"
                }
        }
    }

    fun requestWithdrawal(
        user: UserProfile,
        diamondsAmount: Long,
        payoutMethod: String,
        payoutAccount: String,
        minDiamonds: Long,
        maxDiamonds: Long = 100_000L,
        usdToInrRate: Long = 270L,
        withdrawalFeeUsd: Double = 1.0
    ) {
        viewModelScope.launch {
            repo.requestWithdrawal(
                currentUser = user,
                diamondsAmount = diamondsAmount,
                payoutMethod = payoutMethod,
                payoutAccount = payoutAccount,
                minDiamonds = minDiamonds,
                maxDiamonds = maxDiamonds,
                usdToInrRate = usdToInrRate,
                withdrawalFeeUsd = withdrawalFeeUsd
            )
                .onSuccess {
                    _statusMessage.value = "Withdrawal request submitted for admin review."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Withdrawal request failed"
                }
        }
    }

    fun createAgency(user: UserProfile, name: String, description: String, commissionPercent: Long) {
        viewModelScope.launch {
            repo.createAgency(user, name, description, commissionPercent)
                .onSuccess {
                    _statusMessage.value = "Agency '$name' created!"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to create agency"
                }
        }
    }

    fun inviteHost(agency: Agency, targetUser: UserProfile) {
        viewModelScope.launch {
            repo.inviteHostToAgency(agency, targetUser)
                .onSuccess {
                    _statusMessage.value = "Invitation sent to ${targetUser.displayName}"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to send invitation"
                }
        }
    }

    fun respondInvitation(invitation: AgencyInvitation, accept: Boolean) {
        viewModelScope.launch {
            repo.respondToInvitation(invitation, accept)
                .onSuccess {
                    _statusMessage.value = if (accept) "Joined ${invitation.agencyName}!" else "Invitation declined"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Failed to respond"
                }
        }
    }

    fun joinByCode(code: String) {
        viewModelScope.launch {
            repo.joinAgencyByInviteCode(code)
                .onSuccess { agencyName ->
                    _statusMessage.value = "Joined $agencyName as an official host!"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Invalid invite code"
                }
        }
    }

    fun playCoinGame(
        gameTitle: String,
        betCoins: Long,
        payoutCoins: Long,
        summaryText: String,
        onFinished: (Boolean, Long) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            repo.playCoinGame(gameTitle, betCoins, payoutCoins, summaryText)
                .onSuccess { newBalance ->
                    val net = payoutCoins - betCoins
                    _statusMessage.value = if (net > 0L) {
                        "$gameTitle: Won +$payoutCoins Coins! ($summaryText)"
                    } else if (net == 0L) {
                        "$gameTitle: Stake returned ($summaryText)"
                    } else {
                        "$gameTitle: -$betCoins Coins ($summaryText)"
                    }
                    onFinished(true, newBalance)
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Game transaction failed"
                    onFinished(false, 0L)
                }
        }
    }

    fun claimHourlyReward(missionType: String, settings: PlatformSettings, hasActivePkToday: Boolean = false) {
        viewModelScope.launch {
            repo.claimHourlyReward(missionType, settings, hasActivePkToday)
                .onSuccess { reward ->
                    _statusMessage.value = "Claimed +$reward Coins from $missionType Reward!"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Unable to claim reward yet"
                }
        }
    }

    fun applyReferralCode(currentUser: UserProfile, rawCodeOrLink: String, settings: PlatformSettings) {
        viewModelScope.launch {
            repo.applyReferralCode(currentUser, rawCodeOrLink, settings)
                .onSuccess { referrerName ->
                    _statusMessage.value = "Linked with $referrerName! Stream live ${settings.referralRequiredMonths} month(s) to unlock $${settings.referralBonusUsd.toInt()}."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Invalid referral code"
                }
        }
    }

    fun purchaseShopItem(
        currentUser: UserProfile,
        item: ShopItem,
        targetRecipient: UserProfile? = null,
        equipImmediately: Boolean = true,
        settings: PlatformSettings = PlatformSettings()
    ) {
        viewModelScope.launch {
            repo.purchaseShopItem(
                currentUser = currentUser,
                item = item,
                targetRecipient = targetRecipient,
                equipImmediately = equipImmediately,
                settings = settings
            )
                .onSuccess { msg -> _statusMessage.value = msg }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Shop purchase failed" }
        }
    }

    fun equipShopItem(
        currentUser: UserProfile,
        item: ShopItem,
        unequip: Boolean = false
    ) {
        viewModelScope.launch {
            repo.equipShopItem(currentUser, item, unequip)
                .onSuccess { msg -> _statusMessage.value = msg }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update equipment" }
        }
    }
}
