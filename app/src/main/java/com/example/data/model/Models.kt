package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val starId: String = "",
    val displayName: String = "",
    val username: String = "",
    val gender: String = "",
    val userLevel: Long = 1L,
    val hostVerified: Boolean = false,
    val faceVerified: Boolean = false,
    val hostPhoneVerified: Boolean = false,
    val originalLivePhotoUrl: String = "",
    val hostCityCountry: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val galleryPhotos: List<String> = emptyList(),
    val online: Boolean = true,
    val accountStatus: String = "ACTIVE",
    val role: String = "USER",
    val agencyId: String = "",
    val coins: Long = 0L,
    val diamonds: Long = 0L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val totalGiftsSent: Long = 0L,
    val totalGiftsReceived: Long = 0L,
    val preferredLanguage: String = "en",
    val darkModeEnabled: Boolean = true,
    val dailyLiveMinutes: Long = 0L,
    val dailyPartyMinutes: Long = 0L,
    val lastRewardDate: String = "",
    val lastLiveRewardClaimDate: String = "",
    val lastPartyRewardClaimDate: String = "",
    val lastPkRewardClaimDate: String = "",
    val todayTaskCoins: Long = 0L,
    val weeklyTaskCoins: Long = 0L,
    val monthlyLiveMinutes: Long = 0L,
    val activeLiveMonthsCompleted: Long = 0L,
    val referredByUserId: String = "",
    val referredByStarId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveDailyLiveMinutes(todayKey: String): Long =
        if (lastRewardDate == todayKey) dailyLiveMinutes.coerceAtLeast(0L) else 0L

    fun effectiveDailyPartyMinutes(todayKey: String): Long =
        if (lastRewardDate == todayKey) dailyPartyMinutes.coerceAtLeast(0L) else 0L

    fun effectiveTodayTaskCoins(todayKey: String): Long =
        if (lastRewardDate == todayKey) todayTaskCoins.coerceAtLeast(0L) else 0L

    fun isLiveRewardClaimedToday(todayKey: String): Boolean =
        lastLiveRewardClaimDate == todayKey

    fun isPartyRewardClaimedToday(todayKey: String): Boolean =
        lastPartyRewardClaimDate == todayKey

    fun isPkRewardClaimedToday(todayKey: String): Boolean =
        lastPkRewardClaimDate == todayKey
    fun effectiveLevel(): Long {
        val xpFromGifts = (totalGiftsSent + totalGiftsReceived) / 5L
        val xpFromDiamonds = diamonds / 2_500L
        val computed = 1L + xpFromGifts + xpFromDiamonds
        return maxOf(userLevel, computed).coerceAtLeast(1L)
    }

    fun evaluateLiveEligibility(): LiveEligibilityStatus {
        val level = effectiveLevel()
        val isFemale = gender.equals("FEMALE", ignoreCase = true)
        val isMale = gender.equals("MALE", ignoreCase = true)
        val isGenderSelected = isFemale || isMale
        val requiredLevel = if (isFemale) 1L else 5L
        val levelUnlocked = if (isFemale) true else (isMale && level >= 5L)
        val hasProfileDetails = isGenderSelected && username.trim().length >= 3 && displayName.trim().length >= 2
        val hasOriginalPhoto = originalLivePhotoUrl.isNotBlank()
        val hasFace = faceVerified
        val verifiedAll = hasProfileDetails && hasOriginalPhoto && hasFace
        val canGoLive = verifiedAll && levelUnlocked
        return LiveEligibilityStatus(
            isGenderSelected = isGenderSelected,
            isFemale = isFemale,
            effectiveLevel = level,
            requiredLevel = requiredLevel,
            isLevelUnlocked = levelUnlocked,
            hasUsernameAndDetails = hasProfileDetails,
            hasOriginalLivePhoto = hasOriginalPhoto,
            hasFaceVerified = hasFace,
            isFullyVerified = verifiedAll,
            canGoLiveNow = canGoLive
        )
    }
}

@Keep
data class LiveEligibilityStatus(
    val isGenderSelected: Boolean,
    val isFemale: Boolean,
    val effectiveLevel: Long,
    val requiredLevel: Long,
    val isLevelUnlocked: Boolean,
    val hasUsernameAndDetails: Boolean,
    val hasOriginalLivePhoto: Boolean,
    val hasFaceVerified: Boolean,
    val isFullyVerified: Boolean,
    val canGoLiveNow: Boolean
) {
    fun blockReason(): String = when {
        !isGenderSelected -> "Select Woman or Man and complete Host Verification first."
        !isFemale && !isLevelUnlocked -> "Live streaming is locked for Men until Level 5 (Current: Lv. $effectiveLevel / 5)."
        !hasUsernameAndDetails -> "Add your @username and creator profile details first."
        !hasOriginalLivePhoto -> "Add your Original / Clear Photo for live streaming."
        !hasFaceVerified -> "Complete Face Verification using the live camera check."
        else -> "Complete Host Verification to go LIVE."
    }
}

@Keep
@IgnoreExtraProperties
data class UserPrivateInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val payoutMethod: String = "",
    val payoutAccount: String = "",
    val payoutAccountTitle: String = "",
    val bankName: String = "",
    val verifiedPhoneNumber: String = "",
    val payoutVerified: Boolean = false,
    val jazzCashNumber: String = "",
    val jazzCashName: String = "",
    val easyPaisaNumber: String = "",
    val easyPaisaName: String = "",
    val bankAccountNumber: String = "",
    val bankAccountName: String = "",
    val binanceUsdtAddress: String = "",
    val binanceUsdtName: String = "",
    val binanceUsdtNetwork: String = "",
    val faceVerificationUri: String = "",
    @ServerTimestamp val payoutVerifiedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedJazzCashNumber(): String =
        jazzCashNumber.ifBlank { if (payoutMethod.equals("JazzCash", ignoreCase = true)) payoutAccount else "" }

    fun resolvedJazzCashName(): String =
        jazzCashName.ifBlank { if (payoutMethod.equals("JazzCash", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedEasyPaisaNumber(): String =
        easyPaisaNumber.ifBlank { if (payoutMethod.equals("EasyPaisa", ignoreCase = true)) payoutAccount else "" }

    fun resolvedEasyPaisaName(): String =
        easyPaisaName.ifBlank { if (payoutMethod.equals("EasyPaisa", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedBankName(): String =
        bankName.takeIf { it.isNotBlank() && it !in listOf("TRC20", "BEP20", "ERC20", "Binance Pay ID") } ?: ""

    fun resolvedBankAccountNumber(): String =
        bankAccountNumber.ifBlank { if (payoutMethod.equals("Bank Account", ignoreCase = true)) payoutAccount else "" }

    fun resolvedBankAccountName(): String =
        bankAccountName.ifBlank { if (payoutMethod.equals("Bank Account", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedBinanceUsdtAddress(): String =
        binanceUsdtAddress.ifBlank { if (payoutMethod.equals("Binance USDT", ignoreCase = true)) payoutAccount else "" }

    fun resolvedBinanceUsdtName(): String =
        binanceUsdtName.ifBlank { if (payoutMethod.equals("Binance USDT", ignoreCase = true)) payoutAccountTitle else "" }

    fun resolvedBinanceUsdtNetwork(): String =
        binanceUsdtNetwork.ifBlank {
            if (payoutMethod.equals("Binance USDT", ignoreCase = true) && bankName.isNotBlank()) bankName else "TRC20"
        }

    fun hasSavedMethod(method: String): Boolean = when (method) {
        "JazzCash" -> resolvedJazzCashNumber().isNotBlank()
        "EasyPaisa" -> resolvedEasyPaisaNumber().isNotBlank()
        "Bank Account" -> resolvedBankAccountNumber().isNotBlank() && resolvedBankName().isNotBlank()
        "Binance USDT" -> resolvedBinanceUsdtAddress().isNotBlank()
        else -> false
    }

    fun hasAnySavedPayout(): Boolean =
        hasSavedMethod("JazzCash") ||
            hasSavedMethod("EasyPaisa") ||
            hasSavedMethod("Bank Account") ||
            hasSavedMethod("Binance USDT") ||
            (payoutVerified && payoutAccount.isNotBlank())

    fun titleForMethod(method: String): String = when (method) {
        "JazzCash" -> resolvedJazzCashName()
        "EasyPaisa" -> resolvedEasyPaisaName()
        "Bank Account" -> resolvedBankAccountName()
        "Binance USDT" -> resolvedBinanceUsdtName()
        else -> payoutAccountTitle
    }

    fun withdrawalAccountStringFor(method: String): String = when (method) {
        "JazzCash" -> listOf(resolvedJazzCashNumber(), resolvedJazzCashName())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        "EasyPaisa" -> listOf(resolvedEasyPaisaNumber(), resolvedEasyPaisaName())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        "Bank Account" -> listOf(resolvedBankName(), resolvedBankAccountNumber(), resolvedBankAccountName())
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        "Binance USDT" -> listOf(
            resolvedBinanceUsdtAddress().takeIf { it.isNotBlank() }?.let { "${resolvedBinanceUsdtNetwork()}: $it" }.orEmpty(),
            resolvedBinanceUsdtName()
        ).filter { it.isNotBlank() }.joinToString(" • ")
        else -> ""
    }
}

@Keep
@IgnoreExtraProperties
data class LiveRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostStarId: String = "",
    val hostAvatarUrl: String = "",
    val hostCoverPhotoUrl: String = "",
    val title: String = "",
    val category: String = "Music",
    val coverKey: String = "stage",
    val roomType: String = "LIVE",
    val status: String = "LIVE",
    val viewerCount: Long = 1L,
    val totalDiamondsEarned: Long = 0L,
    val maxGuestSeats: Long = 4L,
    val crownSeatCount: Long = 0L,
    val mutedUserIds: List<String> = emptyList(),
    val blockedUserIds: List<String> = emptyList(),
    val moderatorIds: List<String> = emptyList(),
    val pkActive: Boolean = false,
    val pkMode: String = "",
    val pkOpponentId: String = "",
    val pkOpponentName: String = "",
    val pkOpponentAvatarUrl: String = "",
    val pkOpponentRoomId: String = "",
    val pkLabel: String = "",
    val pkLeftScore: Long = 0L,
    val pkRightScore: Long = 0L,
    val pkLeftLikes: Long = 0L,
    val pkLeftDislikes: Long = 0L,
    val pkRightLikes: Long = 0L,
    val pkRightDislikes: Long = 0L,
    val pkUserReactions: Map<String, String> = emptyMap(),
    val pkEndsAtMillis: Long = 0L,
    val hostMicMuted: Boolean = false,
    val roomLocked: Boolean = false,
    val roomPassword: String = "",
    val privateTwoUserOnly: Boolean = false,
    val unlockedUserIds: List<String> = emptyList(),
    @ServerTimestamp val startedAt: Timestamp? = null,
    @ServerTimestamp val endedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderStarId: String = "",
    val senderAvatarUrl: String = "",
    val text: String = "",
    val messageType: String = "CHAT",
    val giftId: String = "",
    val giftName: String = "",
    val giftCoins: Long = 0L,
    val pkSide: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GuestSeat(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val seatIndex: Long = 0L,
    val guestId: String = "",
    val guestName: String = "",
    val guestAvatarUrl: String = "",
    val seatStatus: String = "OPEN",
    val micMuted: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveAudioCall(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val callerStarId: String = "",
    val callerAvatarUrl: String = "",
    val callStatus: String = "RINGING",
    val micMuted: Boolean = false,
    val hostEnabled: Boolean = false,
    @ServerTimestamp val requestedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VirtualGift(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "Classic",
    val coinPrice: Long = 10L,
    val diamondValue: Long = 8L,
    val iconKey: String = "rose",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RechargePackage(
    @DocumentId val id: String = "",
    val title: String = "",
    val coins: Long = 100L,
    val bonusCoins: Long = 0L,
    val priceUsd: Double = 0.99,
    val badge: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val counterpartyId: String = "",
    val roomId: String = "",
    val type: String = "RECHARGE",
    val coinsDelta: Long = 0L,
    val diamondsDelta: Long = 0L,
    val amountUsd: Double = 0.0,
    val description: String = "",
    val status: String = "COMPLETED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val diamondsAmount: Long = 0L,
    val grossUsd: Double = 0.0,
    val feeUsd: Double = 1.0,
    val payoutUsd: Double = 0.0,
    val payoutInr: Double = 0.0,
    val payoutMethod: String = "Bank Transfer",
    val payoutAccount: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepositRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userStarId: String = "",
    val packageId: String = "",
    val packageTitle: String = "",
    val coins: Long = 0L,
    val bonusCoins: Long = 0L,
    val priceUsd: Double = 0.0,
    val amountInr: Long = 0L,
    val paymentMethod: String = "JazzCash",
    val receiverName: String = "Nash",
    val receiverAccount: String = "",
    val cidNumber: String = "",
    val senderPhone: String = "",
    val screenshotUrl: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Agency(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val description: String = "",
    val inviteCode: String = "",
    val commissionRatePercent: Long = 10L,
    val totalEarningsDiamonds: Long = 0L,
    val hostCount: Long = 1L,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AgencyInvitation(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val ownerId: String = "",
    val targetUserId: String = "",
    val targetUserName: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowRelation(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val followerName: String = "",
    val targetId: String = "",
    val targetName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectConversation(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val unreadByUser: Map<String, Long> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val participantIds: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val recipientId: String = "",
    val text: String = "",
    val messageType: String = "TEXT",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val actionRoute: String = "discover",
    val imageKey: String = "stage",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReportTicket(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetId: String = "",
    val targetType: String = "SUPPORT",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformSettings(
    @DocumentId val id: String = "",
    val defaultAgencyCommissionPercent: Long = 10L,
    val platformFeePercent: Long = 20L,
    val minWithdrawalDiamonds: Long = 100_000L,
    val maxWithdrawalDiamonds: Long = 100_000L,
    val usdToInrRate: Long = 270L,
    val withdrawalFeeUsd: Double = 1.0,
    val paymentGatewayLabel: String = "JazzCash • EasyPaisa • Bank • Binance USDT",
    val paymentGatewayEnabled: Boolean = true,
    val maintenanceMode: Boolean = false,
    val welcomeCoins: Long = 250L,
    val depositHolderName: String = "Nash",
    val depositJazzCashNumber: String = "",
    val depositEasyPaisaNumber: String = "",
    val depositBankAccountNumber: String = "",
    val depositBankName: String = "",
    val depositBinanceUsdtAddress: String = "",
    val depositBinanceUsdtNetwork: String = "TRC20",
    val liveHourlyRewardCoins: Long = 2_000L,
    val partyHourlyRewardCoins: Long = 1_000L,
    val pkMissionRewardCoins: Long = 500L,
    val rewardRequiredMinutes: Long = 60L,
    val rewardsEnabled: Boolean = true,
    val rewardBannerTitle: String = "لائیو ٹاسک لیول کی تفصیلات",
    val rewardBannerSubtitle: String = "تفصیلات کے لیے یہاں کلک کریں۔",
    val referralBonusUsd: Double = 25.0,
    val referralRequiredMonths: Long = 1L,
    val referralMinLiveHoursPerMonth: Long = 30L,
    val gamesEnabled: Boolean = true,
    val gamesMinStakeCoins: Long = 10L,
    val gamesMaxStakeCoins: Long = 1000L,
    val agenciesEnabled: Boolean = true,
    val referralsEnabled: Boolean = true,
    val maintenanceMessage: String = "Live Star is currently under scheduled maintenance. Please check back shortly.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val displayName: String = "",
    val adminRole: String = "MODERATOR",
    val permissions: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminActivityLog(
    @DocumentId val id: String = "",
    val adminId: String = "",
    val adminName: String = "",
    val action: String = "",
    val targetPath: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PkBattleRecord(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val hostName: String = "",
    val hostAvatarUrl: String = "",
    val opponentName: String = "",
    val opponentAvatarUrl: String = "",
    val pkLabel: String = "",
    val leftScore: Long = 0L,
    val rightScore: Long = 0L,
    val winnerName: String = "",
    val summaryText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class AudioRoomPreset(
    val seats: Int,
    val crownSeats: Int,
    val gridCols: Int,
    val gridRows: Int,
    val label: String,
    val crownLabel: String,
    val categoryHint: String
)

val AUDIO_ROOM_PRESETS = listOf(
    AudioRoomPreset(4, 4, 2, 2, "4 Seats", "4 Crown", "VIP Lounge"),
    AudioRoomPreset(6, 2, 3, 2, "6 Seats", "2 Crown", "Music"),
    AudioRoomPreset(8, 4, 4, 2, "8 Seats", "4 Crown", "Chatting"),
    AudioRoomPreset(10, 4, 5, 2, "10 Seats", "4 Crown", "Make Friends"),
    AudioRoomPreset(15, 5, 5, 3, "15 Seats", "5 Crown", "Singing"),
    AudioRoomPreset(20, 6, 5, 4, "20 Seats", "6 Crown", "Party"),
    AudioRoomPreset(30, 6, 5, 6, "30 Seats", "6 Crown", "Talent"),
    AudioRoomPreset(50, 6, 5, 10, "50 Seats", "6 Crown", "Mega Stage"),
    AudioRoomPreset(100, 6, 5, 20, "100 Seats", "6 Crown", "Grand Arena")
)

fun defaultCrownSeatsForTotal(totalSeats: Int): Int = when {
    totalSeats <= 4 -> totalSeats.coerceAtLeast(1)
    totalSeats <= 6 -> 2
    totalSeats <= 10 -> 4
    totalSeats <= 16 -> 5
    else -> 6
}

fun LiveRoom.resolvedCrownSeats(): Int {
    val total = maxGuestSeats.toInt().coerceAtLeast(1)
    return if (crownSeatCount > 0L) {
        crownSeatCount.toInt().coerceIn(0, total.coerceAtMost(12))
    } else {
        defaultCrownSeatsForTotal(total).coerceIn(0, total)
    }
}

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referrerId: String = "",
    val referrerName: String = "",
    val referrerStarId: String = "",
    val referredUserId: String = "",
    val referredUserName: String = "",
    val referredUserStarId: String = "",
    val rewardUsd: Double = 25.0,
    val requiredMonths: Long = 1L,
    val minMonthlyLiveHours: Long = 30L,
    val completedMonths: Long = 0L,
    val currentMonthLiveMinutes: Long = 0L,
    val status: String = "TRACKING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CoinGameDefinition(
    val id: String,
    val title: String,
    val subtitle: String,
    val maxMultiplierLabel: String,
    val badgeText: String
)

val COIN_GAME_DEFINITIONS = listOf(
    CoinGameDefinition(
        id = "lucky_wheel",
        title = "Lucky Star Wheel",
        subtitle = "Spin the neon wheel for up to 5x coin multipliers",
        maxMultiplierLabel = "Up to 5x",
        badgeText = "HOT"
    ),
    CoinGameDefinition(
        id = "card_duel",
        title = "High-Low Card Duel",
        subtitle = "Beat the dealer's hidden card for double coins",
        maxMultiplierLabel = "2x / 3x",
        badgeText = "FAST"
    ),
    CoinGameDefinition(
        id = "fruit_slots",
        title = "Mega Fruit 777 Slots",
        subtitle = "Match 3 crowns or sevens to hit the 8x jackpot",
        maxMultiplierLabel = "Up to 8x",
        badgeText = "JACKPOT"
    ),
    CoinGameDefinition(
        id = "dice_arena",
        title = "Dice 7-Up / 7-Down",
        subtitle = "Predict sum Under 7, Lucky 7, or Over 7",
        maxMultiplierLabel = "Up to 4x",
        badgeText = "CLASSIC"
    ),
    CoinGameDefinition(
        id = "treasure_chest",
        title = "Mystery Treasure Chests",
        subtitle = "Pick 1 of 3 Royal Chests for hidden coin multipliers",
        maxMultiplierLabel = "Up to 3x",
        badgeText = "LUCKY"
    )
)
