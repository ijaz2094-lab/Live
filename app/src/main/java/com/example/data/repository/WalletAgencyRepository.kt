package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Agency
import com.example.data.model.AgencyInvitation
import com.example.data.model.DepositRequest
import com.example.data.model.PlatformSettings
import com.example.data.model.PromoBanner
import com.example.data.model.RechargePackage
import com.example.data.model.ReferralRecord
import com.example.data.model.ShopItem
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.WalletTransaction
import com.example.data.model.WithdrawalRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.roundToInt

class WalletAgencyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeActiveGifts(): Flow<List<VirtualGift>> =
        db.collection("gifts")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(VirtualGift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.coinPrice }
            }

    fun observeActivePackages(): Flow<List<RechargePackage>> =
        db.collection("recharge_packages")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(RechargePackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.priceUsd }
            }

    fun observeUserTransactions(userId: String): Flow<List<WalletTransaction>> =
        db.collection("transactions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeUserWithdrawals(userId: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeUserDeposits(userId: String): Flow<List<DepositRequest>> =
        db.collection("deposits")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeActiveAgencies(): Flow<List<Agency>> =
        db.collection("agencies")
            .whereEqualTo("status", "ACTIVE")
            .snapshots()
            .map { snap ->
                snap.toObjects(Agency::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.totalEarningsDiamonds }
            }

    fun observeIncomingInvitations(userId: String): Flow<List<AgencyInvitation>> =
        db.collection("agency_invitations")
            .whereEqualTo("targetUserId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(AgencyInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeSentInvitations(ownerId: String): Flow<List<AgencyInvitation>> =
        db.collection("agency_invitations")
            .whereEqualTo("ownerId", ownerId)
            .snapshots()
            .map { snap ->
                snap.toObjects(AgencyInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeActiveBanners(): Flow<List<PromoBanner>> =
        db.collection("banners")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(PromoBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeMyReferrals(referrerUid: String): Flow<List<ReferralRecord>> =
        db.collection("referrals")
            .whereEqualTo("referrerId", referrerUid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    fun observeMyReferredStatus(userId: String): Flow<ReferralRecord?> =
        db.collection("referrals").document(userId)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }

    fun observePlatformSettings(): Flow<PlatformSettings> =
        db.collection("platform_settings").document("config")
            .snapshots()
            .map { snap ->
                val raw = snap.toObject(PlatformSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: return@map PlatformSettings()
                if (snap.exists() && snap.getLong("usdToInrRate") == null) {
                    raw.copy(
                        minWithdrawalDiamonds = 100_000L,
                        maxWithdrawalDiamonds = 100_000L,
                        usdToInrRate = 270L,
                        withdrawalFeeUsd = 1.0
                    )
                } else {
                    raw
                }
            }

    fun currentDayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun submitDepositRequest(
        currentUser: UserProfile,
        pkg: RechargePackage,
        paymentMethod: String,
        cidNumber: String,
        senderPhone: String,
        screenshotUrl: String,
        settings: PlatformSettings
    ): Result<Unit> {
        val path = "deposits"
        return try {
            val uid = requireUserId()
            val cleanMethod = paymentMethod.trim()
            require(cleanMethod in listOf("JazzCash", "EasyPaisa", "Bank Account", "Binance USDT")) {
                "Select JazzCash, EasyPaisa, Bank Account, or Binance USDT"
            }
            val cleanCid = cidNumber.trim().take(80)
            require(cleanCid.length >= 3) {
                if (cleanMethod == "Binance USDT") "Enter a valid Binance TxID / Order ID" else "Enter a valid CID / TID number"
            }
            val cleanPhone = senderPhone.trim().take(40)
            if (cleanMethod == "Binance USDT") {
                require(cleanPhone.length >= 4) { "Enter your Binance Pay ID, UID, or contact number" }
            } else {
                require(cleanPhone.filter { it.isDigit() }.length >= 7) { "Enter a valid phone number" }
            }
            val cleanScreenshot = screenshotUrl.trim().take(500)
            require(cleanScreenshot.isNotBlank()) { "Please attach your payment screenshot" }

            val holderName = settings.depositHolderName.trim().ifBlank { "Nash" }.take(60)
            val receiverMerchantId = when (cleanMethod) {
                "JazzCash" -> settings.depositJazzCashMerchantId.trim()
                "EasyPaisa" -> settings.depositEasyPaisaMerchantId.trim()
                "Bank Account" -> settings.depositBankMerchantId.trim()
                else -> ""
            }.take(80)
            val rawAccount = when (cleanMethod) {
                "JazzCash" -> settings.depositJazzCashNumber.trim()
                "EasyPaisa" -> settings.depositEasyPaisaNumber.trim()
                "Binance USDT" -> if (settings.depositBinanceUsdtNetwork.isNotBlank() && settings.depositBinanceUsdtAddress.isNotBlank()) {
                    "${settings.depositBinanceUsdtNetwork.trim()}: ${settings.depositBinanceUsdtAddress.trim()}"
                } else {
                    settings.depositBinanceUsdtAddress.trim()
                }
                else -> if (settings.depositBankName.isNotBlank() && settings.depositBankAccountNumber.isNotBlank()) {
                    "${settings.depositBankName.trim()}: ${settings.depositBankAccountNumber.trim()}"
                } else {
                    settings.depositBankAccountNumber.trim()
                }
            }.take(120)
            val receiverAccount = when {
                rawAccount.isNotBlank() -> rawAccount
                receiverMerchantId.isNotBlank() -> "Merchant ID: $receiverMerchantId"
                else -> ""
            }.take(120)
            require(receiverAccount.length >= 3) {
                "Deposit wallet or Merchant ID for $cleanMethod ($holderName) is not configured yet by Admin."
            }

            val amountInr = ((pkg.priceUsd / 0.99) * 300.0).roundToInt().toLong().coerceAtLeast(1L)
            val depRef = db.collection("deposits").document()
            depRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to currentUser.displayName.ifBlank { "Live Star User" }.take(60),
                    "userStarId" to currentUser.starId.take(32),
                    "packageId" to pkg.id.ifBlank { "pack_${pkg.coins}" }.take(128),
                    "packageTitle" to pkg.title.ifBlank { "${pkg.coins} Coins" }.take(60),
                    "coins" to pkg.coins.coerceIn(1L, 10_000_000L),
                    "bonusCoins" to pkg.bonusCoins.coerceIn(0L, 10_000_000L),
                    "priceUsd" to pkg.priceUsd.coerceIn(0.01, 10000.0),
                    "amountInr" to amountInr,
                    "paymentMethod" to cleanMethod,
                    "receiverName" to holderName,
                    "receiverAccount" to receiverAccount,
                    "receiverMerchantId" to receiverMerchantId,
                    "cidNumber" to cleanCid,
                    "senderPhone" to cleanPhone,
                    "screenshotUrl" to cleanScreenshot,
                    "status" to "PENDING",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun requestWithdrawal(
        currentUser: UserProfile,
        diamondsAmount: Long,
        payoutMethod: String,
        payoutAccount: String,
        minDiamonds: Long,
        maxDiamonds: Long = 100_000L,
        usdToInrRate: Long = 270L,
        withdrawalFeeUsd: Double = 1.0
    ): Result<Unit> {
        val path = "withdrawals"
        return try {
            val uid = requireUserId()
            val safeRate = usdToInrRate.coerceAtLeast(1L)
            val safeMax = maxDiamonds.coerceAtLeast(minDiamonds)
            val maxInr = ((safeMax / 10_000.0) * safeRate).toLong()
            require(diamondsAmount >= minDiamonds) { "Minimum withdrawal is $minDiamonds coins" }
            require(diamondsAmount <= safeMax) { "Maximum withdrawal is $safeMax coins (₹$maxInr) per request" }
            require(diamondsAmount <= currentUser.diamonds) { "Insufficient earned coin balance" }
            require(payoutAccount.trim().length >= 3) { "Enter a valid payout account" }

            val grossUsd = diamondsAmount / 10_000.0
            val feeUsd = withdrawalFeeUsd.coerceAtLeast(0.0)
            val payoutUsd = grossUsd - feeUsd
            require(payoutUsd > 0.0) { "Withdrawal value must exceed the $${"%.2f".format(feeUsd)} fee" }
            val payoutInr = payoutUsd * safeRate

            val userRef = db.collection("users").document(uid)
            val withdrawalRef = db.collection("withdrawals").document()
            val privateRef = userRef.collection("private").document("info")

            val cleanMethod = payoutMethod.trim().take(60)
            val cleanAccount = payoutAccount.trim().take(160)
            val privateSnap = privateRef.get().await()
            val isVerifiedMatch = privateSnap.getBoolean("payoutVerified") == true &&
                privateSnap.getString("payoutAccount")?.trim() == cleanAccount
            val holderTitle = privateSnap.getString("payoutAccountTitle")?.trim().orEmpty()
            val savedBank = privateSnap.getString("bankName")?.trim().orEmpty()
            val verifiedPhone = privateSnap.getString("verifiedPhoneNumber")?.trim().orEmpty()
            val displayMethod = when {
                isVerifiedMatch && cleanMethod == "Bank Account" && savedBank.isNotBlank() ->
                    "Bank Account ($savedBank)".take(60)
                isVerifiedMatch && cleanMethod == "Binance USDT" && savedBank.isNotBlank() ->
                    "Binance USDT ($savedBank)".take(60)
                else -> cleanMethod
            }
            val withdrawalAccountSummary = if (isVerifiedMatch) {
                buildString {
                    append(cleanAccount)
                    if (holderTitle.isNotBlank()) append(" • $holderTitle")
                    if (verifiedPhone.isNotBlank()) append(" [Verified $verifiedPhone]")
                }.take(160)
            } else {
                cleanAccount
            }

            db.runBatch { batch ->
                batch.update(
                    userRef,
                    mapOf(
                        "diamonds" to FieldValue.increment(-diamondsAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    withdrawalRef,
                    mapOf(
                        "userId" to uid,
                        "userName" to currentUser.displayName.ifBlank { "Host" }.take(60),
                        "diamondsAmount" to diamondsAmount,
                        "grossUsd" to grossUsd,
                        "feeUsd" to feeUsd,
                        "payoutUsd" to payoutUsd,
                        "payoutInr" to payoutInr,
                        "payoutMethod" to displayMethod,
                        "payoutAccount" to withdrawalAccountSummary,
                        "status" to "PENDING",
                        "adminNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (!isVerifiedMatch) {
                    batch.set(
                        privateRef,
                        mapOf(
                            "userId" to uid,
                            "payoutMethod" to cleanMethod,
                            "payoutAccount" to cleanAccount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        com.google.firebase.firestore.SetOptions.merge()
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createAgency(
        currentUser: UserProfile,
        name: String,
        description: String,
        commissionRatePercent: Long
    ): Result<String> {
        val path = "agencies"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.length >= 2) { "Agency name must be at least 2 characters" }
            val rate = commissionRatePercent.coerceIn(0L, 50L)
            val agencyRef = db.collection("agencies").document()
            val inviteCode = "LS" + UUID.randomUUID().toString().take(6).uppercase()
            val userRef = db.collection("users").document(uid)

            db.runBatch { batch ->
                batch.set(
                    agencyRef,
                    mapOf(
                        "ownerId" to uid,
                        "ownerName" to currentUser.displayName.ifBlank { "Agency Owner" }.take(60),
                        "name" to cleanName,
                        "description" to description.trim().take(300),
                        "inviteCode" to inviteCode,
                        "commissionRatePercent" to rate,
                        "totalEarningsDiamonds" to 0L,
                        "hostCount" to 1L,
                        "status" to "ACTIVE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    userRef,
                    mapOf(
                        "role" to "AGENCY_OWNER",
                        "agencyId" to agencyRef.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(agencyRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun inviteHostToAgency(agency: Agency, targetUser: UserProfile): Result<Unit> {
        val path = "agency_invitations"
        return try {
            val uid = requireUserId()
            require(agency.ownerId == uid) { "Only the agency owner can send invitations" }
            val invRef = db.collection("agency_invitations").document()
            val notifRef = db.collection("notifications").document()
            db.runBatch { batch ->
                batch.set(
                    invRef,
                    mapOf(
                        "agencyId" to agency.id,
                        "agencyName" to agency.name,
                        "ownerId" to uid,
                        "targetUserId" to targetUser.userId,
                        "targetUserName" to targetUser.displayName.ifBlank { "Host" }.take(60),
                        "status" to "PENDING",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientId" to targetUser.userId,
                        "title" to "Agency Invitation",
                        "body" to "${agency.name} invited you to join as an official host.",
                        "category" to "AGENCY",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToInvitation(invitation: AgencyInvitation, accept: Boolean): Result<Unit> {
        val path = "agency_invitations/${invitation.id}"
        return try {
            val uid = requireUserId()
            val invRef = db.collection("agency_invitations").document(invitation.id)
            val userRef = db.collection("users").document(uid)
            val agencyRef = db.collection("agencies").document(invitation.agencyId)
            db.runBatch { batch ->
                batch.update(
                    invRef,
                    mapOf(
                        "status" to if (accept) "ACCEPTED" else "DECLINED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (accept) {
                    batch.update(
                        userRef,
                        mapOf(
                            "role" to "HOST",
                            "agencyId" to invitation.agencyId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.update(
                        agencyRef,
                        mapOf(
                            "hostCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinAgencyByInviteCode(inviteCode: String): Result<String> {
        val path = "agencies"
        return try {
            val uid = requireUserId()
            val code = inviteCode.trim().uppercase()
            require(code.isNotEmpty()) { "Enter an invite code" }
            val query = db.collection("agencies")
                .whereEqualTo("status", "ACTIVE")
                .whereEqualTo("inviteCode", code)
                .get()
                .await()
            val doc = query.documents.firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No active agency found for code $code"))
            val agencyName = doc.getString("name") ?: "Agency"
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (userSnap.getString("agencyId") == doc.id) {
                return Result.success(agencyName)
            }
            db.runBatch { batch ->
                batch.update(
                    userRef,
                    mapOf(
                        "role" to "HOST",
                        "agencyId" to doc.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    doc.reference,
                    mapOf(
                        "hostCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(agencyName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun playCoinGame(
        gameTitle: String,
        betCoins: Long,
        payoutCoins: Long,
        summaryText: String
    ): Result<Long> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            val safeBet = betCoins.coerceIn(10L, 50_000L)
            val safePayout = payoutCoins.coerceIn(0L, 500_000L)
            val netDelta = safePayout - safeBet
            val userRef = db.collection("users").document(uid)
            val txRef = db.collection("transactions").document()
            val newBalance = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                require(currentCoins >= safeBet) { "Insufficient coin balance (need $safeBet Coins)" }
                val updatedCoins = (currentCoins + netDelta).coerceAtLeast(0L)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to updatedCoins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to "GAME_ARENA",
                        "roomId" to "",
                        "type" to "GAME_PLAY",
                        "coinsDelta" to netDelta,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to "$gameTitle: $summaryText".take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                updatedCoins
            }.await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordHostStreamMinute(isPartyRoom: Boolean, minutesToAdd: Long = 1L): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val today = currentDayKey()
            val safeAdd = minutesToAdd.coerceIn(1L, 60L)
            val userRef = db.collection("users").document(uid)
            val referralRef = db.collection("referrals").document(uid)

            val updatedMonthly = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) return@runTransaction 0L
                val lastDate = snap.getString("lastRewardDate") ?: ""
                val currentDailyLive = if (lastDate == today) (snap.getLong("dailyLiveMinutes") ?: 0L) else 0L
                val currentDailyParty = if (lastDate == today) (snap.getLong("dailyPartyMinutes") ?: 0L) else 0L
                val nextDailyLive = if (isPartyRoom) currentDailyLive else (currentDailyLive + safeAdd).coerceAtMost(1440L)
                val nextDailyParty = if (isPartyRoom) (currentDailyParty + safeAdd).coerceAtMost(1440L) else currentDailyParty
                val nextMonthly = (snap.getLong("monthlyLiveMinutes") ?: 0L) + safeAdd

                tx.update(
                    userRef,
                    mapOf(
                        "dailyLiveMinutes" to nextDailyLive,
                        "dailyPartyMinutes" to nextDailyParty,
                        "lastRewardDate" to today,
                        "monthlyLiveMinutes" to nextMonthly,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nextMonthly
            }.await()

            // Sync progress into any active referral record where this host was referred
            val refSnap = referralRef.get().await()
            if (refSnap.exists() && refSnap.getString("status") == "TRACKING") {
                val minHours = (refSnap.getLong("minMonthlyLiveHours") ?: 30L).coerceAtLeast(1L)
                val reqMonths = (refSnap.getLong("requiredMonths") ?: 1L).coerceAtLeast(1L)
                val minMonthlyMins = minHours * 60L
                val completedMonths = (updatedMonthly / minMonthlyMins).coerceIn(0L, 12L)
                val nextStatus = if (completedMonths >= reqMonths) "ELIGIBLE" else "TRACKING"
                referralRef.update(
                    mapOf(
                        "currentMonthLiveMinutes" to (updatedMonthly % minMonthlyMins).coerceAtMost(44640L),
                        "completedMonths" to completedMonths,
                        "status" to nextStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimHourlyReward(
        missionType: String,
        settings: PlatformSettings,
        hasActivePkToday: Boolean = false
    ): Result<Long> {
        val path = "users"
        return try {
            val uid = requireUserId()
            require(settings.rewardsEnabled) { "Rewards are currently paused by Admin." }
            val today = currentDayKey()
            val reqMins = settings.rewardRequiredMinutes.coerceAtLeast(1L)
            val rewardCoins = when (missionType) {
                "LIVE" -> settings.liveHourlyRewardCoins
                "PARTY" -> settings.partyHourlyRewardCoins
                "PK" -> settings.pkMissionRewardCoins
                else -> return Result.failure(IllegalArgumentException("Unknown reward mission"))
            }.coerceAtLeast(1L)

            val userRef = db.collection("users").document(uid)
            val txRef = db.collection("transactions").document()
            val claimed = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val lastDate = snap.getString("lastRewardDate") ?: ""
                val dailyLive = if (lastDate == today) (snap.getLong("dailyLiveMinutes") ?: 0L) else 0L
                val dailyParty = if (lastDate == today) (snap.getLong("dailyPartyMinutes") ?: 0L) else 0L
                val prevTodayCoins = if (lastDate == today) (snap.getLong("todayTaskCoins") ?: 0L) else 0L
                val prevWeeklyCoins = snap.getLong("weeklyTaskCoins") ?: 0L
                val currentCoins = snap.getLong("coins") ?: 0L

                when (missionType) {
                    "LIVE" -> {
                        require(snap.getString("lastLiveRewardClaimDate") != today) {
                            "Live Room hourly reward already claimed today!"
                        }
                        require(dailyLive >= reqMins) {
                            "Stream Live Room for $reqMins mins first ($dailyLive/$reqMins min)."
                        }
                    }
                    "PARTY" -> {
                        require(snap.getString("lastPartyRewardClaimDate") != today) {
                            "Party Room hourly reward already claimed today!"
                        }
                        require(dailyParty >= reqMins) {
                            "Host Party Room for $reqMins mins first ($dailyParty/$reqMins min)."
                        }
                    }
                    "PK" -> {
                        require(snap.getString("lastPkRewardClaimDate") != today) {
                            "PK Mission reward already claimed today!"
                        }
                        require(hasActivePkToday || dailyLive >= 15L) {
                            "Join/win a PK battle or stream 15 mins live today to unlock PK Mission."
                        }
                    }
                }

                val claimField = when (missionType) {
                    "LIVE" -> "lastLiveRewardClaimDate"
                    "PARTY" -> "lastPartyRewardClaimDate"
                    else -> "lastPkRewardClaimDate"
                }

                tx.update(
                    userRef,
                    mapOf(
                        "coins" to (currentCoins + rewardCoins),
                        "todayTaskCoins" to (prevTodayCoins + rewardCoins),
                        "weeklyTaskCoins" to (prevWeeklyCoins + rewardCoins),
                        "lastRewardDate" to today,
                        claimField to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to "HOST_REWARD",
                        "roomId" to "",
                        "type" to "REWARD_CLAIM",
                        "coinsDelta" to rewardCoins,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to "$missionType Reward ($reqMins min milestone): +$rewardCoins Coins",
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                rewardCoins
            }.await()
            Result.success(claimed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun applyReferralCode(
        currentUser: UserProfile,
        rawCodeOrLink: String,
        settings: PlatformSettings
    ): Result<String> {
        val path = "referrals"
        return try {
            val uid = requireUserId()
            require(currentUser.referredByUserId.isBlank()) {
                "Referral link already applied (${currentUser.referredByStarId})."
            }
            val cleaned = rawCodeOrLink.trim()
                .substringAfterLast("/", rawCodeOrLink.trim())
                .substringAfterLast("ref=", rawCodeOrLink.trim().substringAfterLast("/", rawCodeOrLink.trim()))
                .trim()
                .uppercase()
            require(cleaned.length >= 3) { "Enter a valid invite code or Star ID (e.g. LS-XXXXXX)" }
            require(!cleaned.equals(currentUser.starId.trim(), ignoreCase = true)) {
                "You cannot use your own referral link."
            }

            val refMatch = db.collection("users")
                .whereEqualTo("accountStatus", "ACTIVE")
                .whereEqualTo("starId", cleaned)
                .limit(1)
                .get()
                .await()
                .documents
                .firstOrNull()
                ?: return Result.failure(IllegalArgumentException("No active host/user found for code $cleaned"))

            val referrerUid = refMatch.getString("userId") ?: refMatch.id
            require(referrerUid != uid) { "You cannot refer yourself." }
            val referrerName = refMatch.getString("displayName") ?: "Live Star Friend"
            val referrerStarId = refMatch.getString("starId") ?: cleaned

            val existingReferral = db.collection("referrals").document(uid).get().await()
            require(!existingReferral.exists()) { "Referral already linked for your account." }

            val userRef = db.collection("users").document(uid)
            val referralRef = db.collection("referrals").document(uid)
            val notifRef = db.collection("notifications").document()
            val reqMonths = settings.referralRequiredMonths.coerceIn(1L, 2L)
            val minHours = settings.referralMinLiveHoursPerMonth.coerceIn(1L, 300L)
            val bonusUsd = settings.referralBonusUsd.coerceIn(1.0, 500.0)

            db.runBatch { batch ->
                batch.update(
                    userRef,
                    mapOf(
                        "referredByUserId" to referrerUid,
                        "referredByStarId" to referrerStarId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    referralRef,
                    mapOf(
                        "referrerId" to referrerUid,
                        "referrerName" to referrerName.take(60),
                        "referrerStarId" to referrerStarId.take(32),
                        "referredUserId" to uid,
                        "referredUserName" to currentUser.displayName.ifBlank { "New Host" }.take(60),
                        "referredUserStarId" to currentUser.starId.take(32),
                        "rewardUsd" to bonusUsd,
                        "requiredMonths" to reqMonths,
                        "minMonthlyLiveHours" to minHours,
                        "completedMonths" to 0L,
                        "currentMonthLiveMinutes" to 0L,
                        "status" to "TRACKING",
                        "adminNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientId" to referrerUid,
                        "title" to "New $${bonusUsd.toInt()} Referral Joined!",
                        "body" to "${currentUser.displayName} joined with your link. Stay live $reqMonths month(s) to unlock $$bonusUsd!",
                        "category" to "REFERRAL",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(referrerName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseShopItem(
        currentUser: UserProfile,
        item: ShopItem,
        targetRecipient: UserProfile? = null,
        equipImmediately: Boolean = true,
        settings: PlatformSettings = PlatformSettings()
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            require(settings.shopEnabled) { "VIP Shop is currently paused by Admin." }
            val recipientUid = targetRecipient?.userId?.takeIf { it.isNotBlank() } ?: uid
            val isGift = recipientUid != uid
            val recipientName = (targetRecipient?.displayName?.ifBlank { "Host" } ?: currentUser.displayName.ifBlank { "Host" }).take(60)
            val buyerRef = db.collection("users").document(uid)
            val recipientRef = db.collection("users").document(recipientUid)
            val txRef = db.collection("transactions").document()
            val notifRef = db.collection("notifications").document()

            val resultLabel = db.runTransaction { tx ->
                val buyerSnap = tx.get(buyerRef)
                require(buyerSnap.exists()) { "User profile not found" }
                val recipientSnap = if (isGift) tx.get(recipientRef) else buyerSnap
                require(recipientSnap.exists()) { "Recipient profile not found" }

                val buyerCoins = buyerSnap.getLong("coins") ?: 0L
                val existingOwned = (recipientSnap.get("ownedShopItemIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()

                if (!isGift && item.id in existingOwned) {
                    val equipField = if (item.category == "RIDE") "equippedRideId" else "equippedFrameId"
                    tx.update(
                        buyerRef,
                        mapOf(
                            equipField to item.id,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    return@runTransaction "Equipped ${item.name}!"
                }

                if (isGift) {
                    require(item.id !in existingOwned) { "$recipientName already owns ${item.name}!" }
                }
                require(buyerCoins >= item.coinPrice) {
                    "Need ${item.coinPrice} coins for ${item.name}. Please recharge!"
                }

                val nextCoins = (buyerCoins - item.coinPrice).coerceAtLeast(0L)
                val buyerUpdate = mutableMapOf<String, Any>(
                    "coins" to nextCoins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val equipField = if (item.category == "RIDE") "equippedRideId" else "equippedFrameId"

                if (!isGift) {
                    val updatedOwned = (existingOwned + item.id).distinct().take(50)
                    buyerUpdate["ownedShopItemIds"] = updatedOwned
                    if (equipImmediately) {
                        buyerUpdate[equipField] = item.id
                    }
                    tx.update(buyerRef, buyerUpdate)
                } else {
                    tx.update(buyerRef, buyerUpdate)
                    val updatedRecipientOwned = (existingOwned + item.id).distinct().take(50)
                    tx.update(
                        recipientRef,
                        mapOf(
                            "ownedShopItemIds" to updatedRecipientOwned,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to recipientUid,
                        "roomId" to "",
                        "type" to if (isGift) "SHOP_GIFT" else "SHOP_PURCHASE",
                        "coinsDelta" to -item.coinPrice,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to if (isGift) {
                            "Gifted ${item.name} (${item.category}) to $recipientName"
                        } else {
                            "Bought ${item.name} (${item.category})"
                        }.take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (isGift) {
                    tx.set(
                        notifRef,
                        mapOf(
                            "recipientId" to recipientUid,
                            "title" to "VIP Shop Gift Received!",
                            "body" to "${currentUser.displayName.ifBlank { "A Fan" }} gifted you ${item.name}! Open Shop to equip it.",
                            "category" to "SHOP",
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (isGift) {
                    "Gifted ${item.name} to $recipientName!"
                } else {
                    "Purchased & equipped ${item.name}!"
                }
            }.await()

            Result.success(resultLabel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun equipShopItem(
        currentUser: UserProfile,
        item: ShopItem,
        unequip: Boolean = false
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            if (!unequip) {
                require(item.id in currentUser.ownedShopItemIds) { "Buy ${item.name} first to equip it." }
            }
            val field = if (item.category == "RIDE") "equippedRideId" else "equippedFrameId"
            val value = if (unequip) "" else item.id
            db.collection("users").document(uid).update(
                mapOf(
                    field to value,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(if (unequip) "Unequipped ${item.name}" else "Equipped ${item.name}!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
