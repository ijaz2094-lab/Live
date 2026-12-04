package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AUDIO_ROOM_PRESETS
import com.example.data.model.AdminActivityLog
import com.example.data.model.AdminRecord
import com.example.data.model.Agency
import com.example.data.model.BUILT_IN_GIFT_CATALOG_ITEMS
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
import com.example.data.model.defaultCrownSeatsForTotal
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

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "ijaz2094@gmail.com"
    }

    private fun requireAdminUser(): Pair<String, String> {
        val user = auth.currentUser ?: throw IllegalStateException("Sign in required")
        return user.uid to (user.displayName ?: user.email ?: "Admin")
    }

    suspend fun checkIsAdmin(uid: String): Boolean {
        return try {
            val user = auth.currentUser
            if (user?.email?.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) == true && user.isEmailVerified) {
                return true
            }
            val doc = db.collection("admins").document(uid).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun writeAuditLog(action: String, targetPath: String, details: String) {
        try {
            val (adminId, adminName) = requireAdminUser()
            db.collection("admin_logs").document().set(
                mapOf(
                    "adminId" to adminId,
                    "adminName" to adminName.take(60),
                    "action" to action.take(80),
                    "targetPath" to targetPath.take(160),
                    "details" to details.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-blocking audit log guard
        }
    }

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users").snapshots().map { snap ->
            snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllRooms(): Flow<List<LiveRoom>> =
        db.collection("live_rooms").snapshots().map { snap ->
            snap.toObjects(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.startedAt?.seconds ?: 0L }
        }

    fun observeAllGifts(): Flow<List<VirtualGift>> =
        db.collection("gifts").snapshots().map { snap ->
            snap.toObjects(VirtualGift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.coinPrice }
        }

    fun observeAllPackages(): Flow<List<RechargePackage>> =
        db.collection("recharge_packages").snapshots().map { snap ->
            snap.toObjects(RechargePackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.priceUsd }
        }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals").snapshots().map { snap ->
            snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllDeposits(): Flow<List<DepositRequest>> =
        db.collection("deposits").snapshots().map { snap ->
            snap.toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllAgencies(): Flow<List<Agency>> =
        db.collection("agencies").snapshots().map { snap ->
            snap.toObjects(Agency::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllTransactions(): Flow<List<WalletTransaction>> =
        db.collection("transactions").snapshots().map { snap ->
            snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllBanners(): Flow<List<PromoBanner>> =
        db.collection("banners").snapshots().map { snap ->
            snap.toObjects(PromoBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeAllReports(): Flow<List<ReportTicket>> =
        db.collection("reports").snapshots().map { snap ->
            snap.toObjects(ReportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAdmins(): Flow<List<AdminRecord>> =
        db.collection("admins").snapshots().map { snap ->
            snap.toObjects(AdminRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observeAdminLogs(): Flow<List<AdminActivityLog>> =
        db.collection("admin_logs").snapshots().map { snap ->
            snap.toObjects(AdminActivityLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAllReferrals(): Flow<List<ReferralRecord>> =
        db.collection("referrals").snapshots().map { snap ->
            snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    suspend fun seedDefaultCatalogIfEmpty(): Result<Unit> {
        val path = "platform_settings/config"
        return try {
            requireAdminUser()
            val batch = db.batch()
            var hasWrites = false

            val configRef = db.collection("platform_settings").document("config")
            val configSnap = configRef.get().await()
            if (!configSnap.exists()) {
                hasWrites = true
                batch.set(
                    configRef,
                    mapOf(
                        "defaultAgencyCommissionPercent" to 10L,
                        "platformFeePercent" to 20L,
                        "minWithdrawalDiamonds" to 100_000L,
                        "maxWithdrawalDiamonds" to 100_000L,
                        "usdToInrRate" to 270L,
                        "withdrawalFeeUsd" to 1.0,
                        "paymentGatewayLabel" to "JazzCash • EasyPaisa • Bank • Binance USDT",
                        "paymentGatewayEnabled" to true,
                        "maintenanceMode" to false,
                        "welcomeCoins" to 250L,
                        "depositHolderName" to "Nash",
                        "depositJazzCashNumber" to "",
                        "depositJazzCashMerchantId" to "",
                        "depositEasyPaisaNumber" to "",
                        "depositEasyPaisaMerchantId" to "",
                        "depositBankAccountNumber" to "",
                        "depositBankName" to "",
                        "depositBankMerchantId" to "",
                        "depositBinanceUsdtAddress" to "",
                        "depositBinanceUsdtNetwork" to "TRC20",
                        "liveHourlyRewardCoins" to 2_000L,
                        "partyHourlyRewardCoins" to 1_000L,
                        "pkMissionRewardCoins" to 500L,
                        "rewardRequiredMinutes" to 60L,
                        "rewardsEnabled" to true,
                        "rewardBannerTitle" to "لائیو ٹاسک لیول کی تفصیلات",
                        "rewardBannerSubtitle" to "تفصیلات کے لیے یہاں کلک کریں۔",
                        "referralBonusUsd" to 25.0,
                        "referralRequiredMonths" to 1L,
                        "referralMinLiveHoursPerMonth" to 30L,
                        "gamesEnabled" to true,
                        "gamesMinStakeCoins" to 10L,
                        "gamesMaxStakeCoins" to 1000L,
                        "agenciesEnabled" to true,
                        "referralsEnabled" to true,
                        "luckyPlayEnabled" to true,
                        "luckyGiftTasksTargetCoins" to 1_000L,
                        "luckyGiftTasksRewardCoins" to 5_550L,
                        "luckyMaxMultiplier" to 50L,
                        "luckyBackGiftEnabled" to true,
                        "luckyWinChancePercent" to 85L,
                        "luckyBackGiftChancePercent" to 70L,
                        "disabledGiftCategories" to emptyList<String>(),
                        "maintenanceMessage" to "Live Star is currently under scheduled maintenance. Please check back shortly.",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (
                configSnap.getLong("usdToInrRate") == null ||
                configSnap.getLong("luckyGiftTasksRewardCoins") == null ||
                configSnap.getLong("luckyWinChancePercent") == null
            ) {
                hasWrites = true
                batch.update(
                    configRef,
                    mapOf(
                        "minWithdrawalDiamonds" to (configSnap.getLong("minWithdrawalDiamonds") ?: 100_000L),
                        "maxWithdrawalDiamonds" to (configSnap.getLong("maxWithdrawalDiamonds") ?: 100_000L),
                        "usdToInrRate" to (configSnap.getLong("usdToInrRate") ?: 270L),
                        "withdrawalFeeUsd" to (configSnap.getDouble("withdrawalFeeUsd") ?: 1.0),
                        "luckyPlayEnabled" to (configSnap.getBoolean("luckyPlayEnabled") ?: true),
                        "luckyGiftTasksTargetCoins" to (configSnap.getLong("luckyGiftTasksTargetCoins") ?: 1_000L),
                        "luckyGiftTasksRewardCoins" to (configSnap.getLong("luckyGiftTasksRewardCoins") ?: 5_550L),
                        "luckyMaxMultiplier" to (configSnap.getLong("luckyMaxMultiplier") ?: 50L),
                        "luckyBackGiftEnabled" to (configSnap.getBoolean("luckyBackGiftEnabled") ?: true),
                        "luckyWinChancePercent" to (configSnap.getLong("luckyWinChancePercent") ?: 85L),
                        "luckyBackGiftChancePercent" to (configSnap.getLong("luckyBackGiftChancePercent") ?: 70L),
                        "disabledGiftCategories" to ((configSnap.get("disabledGiftCategories") as? List<*>)?.filterIsInstance<String>() ?: emptyList()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val existingGiftsSnap = db.collection("gifts").get().await()
            val existingGiftIds = existingGiftsSnap.documents.map { it.id }.toSet()
            val missingCatalog = BUILT_IN_GIFT_CATALOG_ITEMS.filter { it.id !in existingGiftIds }
            if (missingCatalog.isNotEmpty()) {
                hasWrites = true
                missingCatalog.forEach { gift ->
                    batch.set(
                        db.collection("gifts").document(gift.id),
                        mapOf(
                            "name" to gift.name,
                            "category" to gift.category,
                            "coinPrice" to gift.coinPrice,
                            "diamondValue" to gift.diamondValue,
                            "iconKey" to gift.iconKey,
                            "luckyReturnEnabled" to gift.luckyReturnEnabled,
                            "unlit" to gift.unlit,
                            "sortOrder" to gift.sortOrder,
                            "active" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val existingPkgsSnap = db.collection("recharge_packages").get().await()
            val legacyLargeCoins = setOf(2_003_000L, 3_500_000L, 6_000_000L, 9_000_000L)
            val needsCoinUpgrade = existingPkgsSnap.isEmpty ||
                existingPkgsSnap.documents.any { (it.getLong("coins") ?: 0L) in legacyLargeCoins } ||
                existingPkgsSnap.documents.all { (it.getLong("coins") ?: 0L) < 10_000L }
            if (needsCoinUpgrade) {
                hasWrites = true
                existingPkgsSnap.documents.forEach { doc ->
                    batch.delete(doc.reference)
                }
                val pkgs = listOf(
                    listOf("Starter Coin Pack", 10_000L, 0L, 0.99, "₹300 • Starter"),
                    listOf("Creator Coin Pack", 50_000L, 2_500L, 4.95, "₹1,500 • Popular"),
                    listOf("VIP Coin Chest", 100_000L, 10_000L, 9.90, "₹3,000 • +10% Bonus"),
                    listOf("Royal Coin Vault", 200_000L, 30_000L, 19.80, "₹6,000 • Best Value"),
                    listOf("Supernova Coin Vault", 400_000L, 80_000L, 39.60, "₹12,000 • VIP")
                )
                pkgs.forEach { p ->
                    batch.set(
                        db.collection("recharge_packages").document(),
                        mapOf(
                            "title" to p[0] as String,
                            "coins" to p[1] as Long,
                            "bonusCoins" to p[2] as Long,
                            "priceUsd" to p[3] as Double,
                            "badge" to p[4] as String,
                            "active" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            val bannersEmpty = db.collection("banners").limit(1).get().await().isEmpty
            if (bannersEmpty) {
                hasWrites = true
                batch.set(
                    db.collection("banners").document(),
                    mapOf(
                        "title" to "Live Star Rising Talent Gala",
                        "subtitle" to "Go live tonight & earn 20% bonus coins on VIP gifts!",
                        "actionRoute" to "discover",
                        "imageKey" to "stage",
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (hasWrites) {
                batch.commit().await()
                writeAuditLog("SEED_CATALOG", "platform_settings/config", "Initialized default gifts, packages, banners & settings")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserAccountStatus(targetUid: String, status: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "accountStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("USER_STATUS_$status", path, "Set user $targetUid status to $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserRole(targetUid: String, role: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "role" to role,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("USER_ROLE_$role", path, "Updated role to $role")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserLevel(targetUid: String, level: Long): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            val safeLevel = level.coerceIn(1L, 500L)
            db.collection("users").document(targetUid).update(
                mapOf(
                    "userLevel" to safeLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("ADMIN_SET_LEVEL", path, "Set user $targetUid level to Lv. $safeLevel")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun approveHostVerification(targetUid: String, verified: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "hostVerified" to verified,
                    "faceVerified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("ADMIN_HOST_VERIFY", path, "Set hostVerified=$verified for $targetUid")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFullUserProfileByAdmin(
        targetUid: String,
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
    ): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            val cleanGender = gender.uppercase().takeIf { it in listOf("", "FEMALE", "MALE") } ?: ""
            val cleanRole = role.uppercase().takeIf { it in listOf("USER", "HOST", "AGENCY_OWNER", "ADMIN") } ?: "USER"
            val cleanStatus = accountStatus.uppercase().takeIf { it in listOf("ACTIVE", "SUSPENDED", "BANNED") } ?: "ACTIVE"
            val cleanLevel = userLevel.coerceIn(1L, 500L)
            val cleanStarId = starId.trim().uppercase().take(32)
            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "username" to username.trim().removePrefix("@").take(40),
                "bio" to bio.trim().take(300),
                "gender" to cleanGender,
                "userLevel" to cleanLevel,
                "role" to cleanRole,
                "accountStatus" to cleanStatus,
                "online" to online,
                "hostVerified" to hostVerified,
                "faceVerified" to faceVerified,
                "agencyId" to agencyId.trim().take(128),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanStarId.length >= 3) {
                updates["starId"] = cleanStarId
            }
            db.collection("users").document(targetUid).update(updates).await()
            writeAuditLog("ADMIN_FULL_USER_EDIT", path, "Edited $cleanName ($cleanRole, Lv.$cleanLevel, $cleanStatus)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserByAdmin(targetUid: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            db.collection("users").document(targetUid).delete().await()
            writeAuditLog("ADMIN_DELETE_USER", path, "Deleted user profile $targetUid")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adjustUserWallet(targetUid: String, coinsDelta: Long, diamondsDelta: Long, reason: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            val userRef = db.collection("users").document(targetUid)
            val txRef = db.collection("transactions").document()
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val currentCoins = snap.getLong("coins") ?: 0L
                val currentDiamonds = snap.getLong("diamonds") ?: 0L
                val nextCoins = (currentCoins + coinsDelta).coerceAtLeast(0L)
                val nextDiamonds = (currentDiamonds + diamondsDelta).coerceAtLeast(0L)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to nextCoins,
                        "diamonds" to nextDiamonds,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to targetUid,
                        "counterpartyId" to "SUPER_ADMIN",
                        "roomId" to "",
                        "type" to "ADMIN_ADJUST",
                        "coinsDelta" to coinsDelta,
                        "diamondsDelta" to diamondsDelta,
                        "amountUsd" to 0.0,
                        "description" to reason.ifBlank { "Admin adjustment" }.take(200),
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAuditLog("ADMIN_WALLET_ADJUST", path, "Coins $coinsDelta, Earned Coins $diamondsDelta: $reason")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forceEndRoom(roomId: String): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireAdminUser()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "status" to "ENDED",
                    "pkActive" to false,
                    "endedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("FORCE_END_ROOM", path, "Admin ended live stream $roomId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun forceEndPk(roomId: String): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireAdminUser()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "pkActive" to false,
                    "pkMode" to "",
                    "pkOpponentId" to "",
                    "pkOpponentName" to "",
                    "pkOpponentAvatarUrl" to "",
                    "pkOpponentRoomId" to "",
                    "pkEndsAtMillis" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("ADMIN_END_PK", path, "Admin ended PK battle in $roomId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomLockByAdmin(
        roomId: String,
        locked: Boolean,
        password: String,
        privateTwoUserOnly: Boolean
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireAdminUser()
            val cleanPassword = if (locked) password.trim().take(32) else ""
            require(!locked || cleanPassword.isNotEmpty()) { "Room password cannot be empty when locked" }
            val updates = mutableMapOf<String, Any>(
                "roomLocked" to locked,
                "roomPassword" to cleanPassword,
                "privateTwoUserOnly" to (locked && privateTwoUserOnly),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!locked) {
                updates["unlockedUserIds"] = emptyList<String>()
            }
            db.collection("live_rooms").document(roomId).update(updates).await()
            writeAuditLog("ADMIN_ROOM_LOCK", path, "Locked=$locked, 2User=${locked && privateTwoUserOnly}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoom(roomId: String): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireAdminUser()
            db.collection("live_rooms").document(roomId).delete().await()
            writeAuditLog("ADMIN_DELETE_ROOM", path, "Deleted live room $roomId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGift(giftId: String): Result<Unit> {
        val path = "gifts/$giftId"
        return try {
            requireAdminUser()
            db.collection("gifts").document(giftId).delete().await()
            writeAuditLog("DELETE_GIFT", path, "Deleted virtual gift $giftId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveGift(
        giftId: String?,
        name: String,
        category: String,
        coinPrice: Long,
        diamondValue: Long,
        iconKey: String,
        active: Boolean,
        luckyReturnEnabled: Boolean = false,
        unlit: Boolean = false,
        sortOrder: Long = 0L
    ): Result<Unit> {
        val path = "gifts"
        return try {
            requireAdminUser()
            val ref = if (giftId.isNullOrBlank()) db.collection("gifts").document() else db.collection("gifts").document(giftId)
            val isLucky = luckyReturnEnabled || category.equals("Lucky", ignoreCase = true) || category.equals("Lucky Play", ignoreCase = true)
            if (giftId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "name" to name.trim().take(40),
                        "category" to category.take(30),
                        "coinPrice" to coinPrice.coerceAtLeast(1L),
                        "diamondValue" to diamondValue.coerceAtLeast(1L),
                        "iconKey" to iconKey.take(40),
                        "luckyReturnEnabled" to isLucky,
                        "unlit" to unlit,
                        "sortOrder" to sortOrder.coerceAtLeast(0L),
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to name.trim().take(40),
                        "category" to category.take(30),
                        "coinPrice" to coinPrice.coerceAtLeast(1L),
                        "diamondValue" to diamondValue.coerceAtLeast(1L),
                        "iconKey" to iconKey.take(40),
                        "luckyReturnEnabled" to isLucky,
                        "unlit" to unlit,
                        "sortOrder" to sortOrder.coerceAtLeast(0L),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeAuditLog("SAVE_GIFT", ref.path, "$name ($coinPrice coins)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveRechargePackage(
        packageId: String?,
        title: String,
        coins: Long,
        bonusCoins: Long,
        priceUsd: Double,
        badge: String,
        active: Boolean
    ): Result<Unit> {
        val path = "recharge_packages"
        return try {
            requireAdminUser()
            val ref = if (packageId.isNullOrBlank()) db.collection("recharge_packages").document() else db.collection("recharge_packages").document(packageId)
            if (packageId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "title" to title.trim().take(60),
                        "coins" to coins.coerceAtLeast(1L),
                        "bonusCoins" to bonusCoins.coerceAtLeast(0L),
                        "priceUsd" to priceUsd.coerceAtLeast(0.49),
                        "badge" to badge.trim().take(30),
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to title.trim().take(60),
                        "coins" to coins.coerceAtLeast(1L),
                        "bonusCoins" to bonusCoins.coerceAtLeast(0L),
                        "priceUsd" to priceUsd.coerceAtLeast(0.49),
                        "badge" to badge.trim().take(30),
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            writeAuditLog("SAVE_RECHARGE_PACKAGE", ref.path, "$title ($coins coins @ $$priceUsd)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRechargePackage(packageId: String): Result<Unit> {
        val path = "recharge_packages/$packageId"
        return try {
            requireAdminUser()
            db.collection("recharge_packages").document(packageId).delete().await()
            writeAuditLog("DELETE_RECHARGE_PACKAGE", path, "Deleted coin package $packageId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveWithdrawal(withdrawal: WithdrawalRequest, approve: Boolean, note: String): Result<Unit> {
        val path = "withdrawals/${withdrawal.id}"
        return try {
            requireAdminUser()
            val newStatus = if (approve) "APPROVED" else "REJECTED"
            val withdrawalRef = db.collection("withdrawals").document(withdrawal.id)
            val userRef = db.collection("users").document(withdrawal.userId)
            val notifRef = db.collection("notifications").document()

            db.runBatch { batch ->
                batch.update(
                    withdrawalRef,
                    mapOf(
                        "status" to newStatus,
                        "adminNote" to note.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (!approve) {
                    // Refund diamonds back to host if rejected
                    batch.update(
                        userRef,
                        mapOf(
                            "diamonds" to FieldValue.increment(withdrawal.diamondsAmount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientId" to withdrawal.userId,
                        "title" to "Withdrawal $newStatus",
                        "body" to "Your payout request of ${withdrawal.diamondsAmount} coins was $newStatus. ${note.take(100)}",
                        "category" to "WALLET",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAuditLog("WITHDRAWAL_$newStatus", path, "Withdrawal ${withdrawal.id} ($newStatus)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveDepositRequest(deposit: DepositRequest, approve: Boolean, note: String): Result<Unit> {
        val path = "deposits/${deposit.id}"
        return try {
            requireAdminUser()
            val newStatus = if (approve) "APPROVED" else "REJECTED"
            val cleanNote = note.trim().take(200)
            val depositRef = db.collection("deposits").document(deposit.id)
            val userRef = db.collection("users").document(deposit.userId)
            val txRef = db.collection("transactions").document()
            val notifRef = db.collection("notifications").document()
            val totalCoins = (deposit.coins + deposit.bonusCoins).coerceAtLeast(1L)

            db.runTransaction { tx ->
                val depSnap = tx.get(depositRef)
                val currentStatus = depSnap.getString("status") ?: "PENDING"
                require(currentStatus == "PENDING") { "Deposit request was already $currentStatus" }

                tx.update(
                    depositRef,
                    mapOf(
                        "status" to newStatus,
                        "adminNote" to cleanNote,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (approve) {
                    tx.update(
                        userRef,
                        mapOf(
                            "coins" to FieldValue.increment(totalCoins),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        txRef,
                        mapOf(
                            "userId" to deposit.userId,
                            "counterpartyId" to "NASH_DEPOSIT",
                            "roomId" to "",
                            "type" to "RECHARGE",
                            "coinsDelta" to totalCoins,
                            "diamondsDelta" to 0L,
                            "amountUsd" to deposit.priceUsd,
                            "description" to "${deposit.packageTitle} via ${deposit.paymentMethod} (CID: ${deposit.cidNumber})".take(200),
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    notifRef,
                    mapOf(
                        "recipientId" to deposit.userId,
                        "title" to if (approve) "Coins Deposit Approved!" else "Deposit $newStatus",
                        "body" to if (approve) {
                            "$totalCoins Coins added to your wallet for ${deposit.paymentMethod} CID ${deposit.cidNumber}."
                        } else {
                            "Your ${deposit.paymentMethod} deposit (CID ${deposit.cidNumber}) was rejected. $cleanNote"
                        }.take(400),
                        "category" to "WALLET",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAuditLog("DEPOSIT_$newStatus", path, "${deposit.userName} ${deposit.paymentMethod} ₹${deposit.amountInr} CID=${deposit.cidNumber}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAgencyStatus(agencyId: String, active: Boolean): Result<Unit> {
        val path = "agencies/$agencyId"
        return try {
            requireAdminUser()
            val status = if (active) "ACTIVE" else "SUSPENDED"
            db.collection("agencies").document(agencyId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("AGENCY_$status", path, "Updated agency status to $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAgencyByAdmin(
        agencyId: String?,
        owner: UserProfile?,
        name: String,
        description: String,
        commissionRatePercent: Long,
        status: String
    ): Result<Unit> {
        val path = if (agencyId.isNullOrBlank()) "agencies" else "agencies/$agencyId"
        return try {
            requireAdminUser()
            val cleanName = name.trim().take(60)
            require(cleanName.length >= 2) { "Agency name must be at least 2 characters" }
            val safeCommission = commissionRatePercent.coerceIn(0L, 50L)
            val safeStatus = status.uppercase().takeIf { it in listOf("ACTIVE", "SUSPENDED") } ?: "ACTIVE"
            if (agencyId.isNullOrBlank()) {
                val chosenOwner = requireNotNull(owner) { "Select an owner for the agency" }
                val ref = db.collection("agencies").document()
                val inviteCode = "AG-${UUID.randomUUID().toString().take(5).uppercase()}"
                db.runBatch { batch ->
                    batch.set(
                        ref,
                        mapOf(
                            "ownerId" to chosenOwner.userId,
                            "ownerName" to chosenOwner.displayName.ifBlank { "Owner" }.take(60),
                            "name" to cleanName,
                            "description" to description.trim().take(300),
                            "inviteCode" to inviteCode,
                            "commissionRatePercent" to safeCommission,
                            "totalEarningsDiamonds" to 0L,
                            "hostCount" to 1L,
                            "status" to safeStatus,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.update(
                        db.collection("users").document(chosenOwner.userId),
                        mapOf(
                            "role" to "AGENCY_OWNER",
                            "agencyId" to ref.id,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }.await()
                writeAuditLog("ADMIN_CREATE_AGENCY", ref.path, "Created $cleanName (${safeCommission}%)")
            } else {
                db.collection("agencies").document(agencyId).update(
                    mapOf(
                        "name" to cleanName,
                        "description" to description.trim().take(300),
                        "commissionRatePercent" to safeCommission,
                        "status" to safeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog("ADMIN_UPDATE_AGENCY", path, "Updated $cleanName (${safeCommission}%, $safeStatus)")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAgencyByAdmin(agencyId: String): Result<Unit> {
        val path = "agencies/$agencyId"
        return try {
            requireAdminUser()
            db.collection("agencies").document(agencyId).delete().await()
            writeAuditLog("ADMIN_DELETE_AGENCY", path, "Deleted agency $agencyId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createBanner(
        title: String,
        subtitle: String,
        imageKey: String,
        active: Boolean,
        actionRoute: String = "discover"
    ): Result<Unit> {
        val path = "banners"
        return try {
            requireAdminUser()
            val cleanTitle = title.trim().take(80)
            val cleanSubtitle = subtitle.trim().take(160)
            require(cleanTitle.isNotEmpty() && cleanSubtitle.isNotEmpty()) {
                "Banner title and message cannot be empty"
            }
            val safeRoute = actionRoute.trim().ifBlank { "discover" }.take(60)
            val safeImage = imageKey.trim().ifBlank { "stage" }.take(40)
            val ref = db.collection("banners").document()
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to cleanSubtitle,
                    "actionRoute" to safeRoute,
                    "imageKey" to safeImage,
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("CREATE_BANNER", ref.path, cleanTitle)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateBanner(
        bannerId: String,
        title: String,
        subtitle: String,
        imageKey: String,
        actionRoute: String,
        active: Boolean
    ): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireAdminUser()
            val cleanTitle = title.trim().take(80)
            val cleanSubtitle = subtitle.trim().take(160)
            require(cleanTitle.isNotEmpty() && cleanSubtitle.isNotEmpty()) {
                "Banner title and message cannot be empty"
            }
            val safeRoute = actionRoute.trim().ifBlank { "discover" }.take(60)
            val safeImage = imageKey.trim().ifBlank { "stage" }.take(40)
            db.collection("banners").document(bannerId).update(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to cleanSubtitle,
                    "imageKey" to safeImage,
                    "actionRoute" to safeRoute,
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("UPDATE_BANNER", path, cleanTitle)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBanner(bannerId: String, active: Boolean): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireAdminUser()
            db.collection("banners").document(bannerId).update(
                mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeAuditLog("TOGGLE_BANNER", path, "Active=$active")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireAdminUser()
            db.collection("banners").document(bannerId).delete().await()
            writeAuditLog("DELETE_BANNER", path, "Deleted banner $bannerId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun broadcastNotification(recipientId: String, title: String, body: String): Result<Unit> {
        val path = "notifications"
        return try {
            requireAdminUser()
            val ref = db.collection("notifications").document()
            ref.set(
                mapOf(
                    "recipientId" to recipientId.ifBlank { "ALL" }.take(128),
                    "title" to title.trim().take(100),
                    "body" to body.trim().take(400),
                    "category" to "ADMIN",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("SEND_NOTIFICATION", ref.path, "To $recipientId: $title")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveReportTicket(ticketId: String, status: String, reply: String): Result<Unit> {
        val path = "reports/$ticketId"
        return try {
            requireAdminUser()
            db.collection("reports").document(ticketId).update(
                mapOf(
                    "status" to status,
                    "adminReply" to reply.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("RESOLVE_TICKET_$status", path, reply)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReportTicket(ticketId: String): Result<Unit> {
        val path = "reports/$ticketId"
        return try {
            requireAdminUser()
            db.collection("reports").document(ticketId).delete().await()
            writeAuditLog("DELETE_REPORT_TICKET", path, "Deleted report ticket $ticketId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlatformSettings(settings: PlatformSettings): Result<Unit> {
        val path = "platform_settings/config"
        return try {
            requireAdminUser()
            val holder = settings.depositHolderName.trim().ifBlank { "Nash" }.take(60)
            db.collection("platform_settings").document("config").set(
                mapOf(
                    "defaultAgencyCommissionPercent" to settings.defaultAgencyCommissionPercent.coerceIn(0L, 50L),
                    "platformFeePercent" to settings.platformFeePercent.coerceIn(0L, 60L),
                    "minWithdrawalDiamonds" to settings.minWithdrawalDiamonds.coerceAtLeast(100L),
                    "maxWithdrawalDiamonds" to settings.maxWithdrawalDiamonds.coerceAtLeast(settings.minWithdrawalDiamonds.coerceAtLeast(100L)),
                    "usdToInrRate" to settings.usdToInrRate.coerceIn(1L, 10000L),
                    "withdrawalFeeUsd" to settings.withdrawalFeeUsd.coerceIn(0.0, 1000.0),
                    "paymentGatewayLabel" to settings.paymentGatewayLabel.trim().ifBlank { "JazzCash • EasyPaisa • Bank • Binance USDT" }.take(80),
                    "paymentGatewayEnabled" to settings.paymentGatewayEnabled,
                    "maintenanceMode" to settings.maintenanceMode,
                    "welcomeCoins" to settings.welcomeCoins.coerceIn(0L, 100000L),
                    "depositHolderName" to holder,
                    "depositJazzCashNumber" to settings.depositJazzCashNumber.trim().take(40),
                    "depositJazzCashMerchantId" to settings.depositJazzCashMerchantId.trim().take(80),
                    "depositEasyPaisaNumber" to settings.depositEasyPaisaNumber.trim().take(40),
                    "depositEasyPaisaMerchantId" to settings.depositEasyPaisaMerchantId.trim().take(80),
                    "depositBankAccountNumber" to settings.depositBankAccountNumber.trim().take(80),
                    "depositBankName" to settings.depositBankName.trim().take(80),
                    "depositBankMerchantId" to settings.depositBankMerchantId.trim().take(80),
                    "depositBinanceUsdtAddress" to settings.depositBinanceUsdtAddress.trim().take(120),
                    "depositBinanceUsdtNetwork" to settings.depositBinanceUsdtNetwork.trim().ifBlank { "TRC20" }.take(30),
                    "liveHourlyRewardCoins" to settings.liveHourlyRewardCoins.coerceIn(0L, 100_000L),
                    "partyHourlyRewardCoins" to settings.partyHourlyRewardCoins.coerceIn(0L, 100_000L),
                    "pkMissionRewardCoins" to settings.pkMissionRewardCoins.coerceIn(0L, 100_000L),
                    "rewardRequiredMinutes" to settings.rewardRequiredMinutes.coerceIn(1L, 600L),
                    "rewardsEnabled" to settings.rewardsEnabled,
                    "rewardBannerTitle" to settings.rewardBannerTitle.trim().ifBlank { "لائیو ٹاسک لیول کی تفصیلات" }.take(100),
                    "rewardBannerSubtitle" to settings.rewardBannerSubtitle.trim().ifBlank { "تفصیلات کے لیے یہاں کلک کریں۔" }.take(160),
                    "referralBonusUsd" to settings.referralBonusUsd.coerceIn(1.0, 500.0),
                    "referralRequiredMonths" to settings.referralRequiredMonths.coerceIn(1L, 12L),
                    "referralMinLiveHoursPerMonth" to settings.referralMinLiveHoursPerMonth.coerceIn(1L, 300L),
                    "gamesEnabled" to settings.gamesEnabled,
                    "gamesMinStakeCoins" to settings.gamesMinStakeCoins.coerceIn(1L, 100_000L),
                    "gamesMaxStakeCoins" to settings.gamesMaxStakeCoins.coerceAtLeast(settings.gamesMinStakeCoins.coerceIn(1L, 100_000L)).coerceAtMost(1_000_000L),
                    "agenciesEnabled" to settings.agenciesEnabled,
                    "referralsEnabled" to settings.referralsEnabled,
                    "luckyPlayEnabled" to settings.luckyPlayEnabled,
                    "luckyGiftTasksTargetCoins" to settings.luckyGiftTasksTargetCoins.coerceIn(100L, 1_000_000L),
                    "luckyGiftTasksRewardCoins" to settings.luckyGiftTasksRewardCoins.coerceIn(10L, 1_000_000L),
                    "luckyMaxMultiplier" to settings.luckyMaxMultiplier.coerceIn(2L, 500L),
                    "luckyBackGiftEnabled" to settings.luckyBackGiftEnabled,
                    "luckyWinChancePercent" to settings.luckyWinChancePercent.coerceIn(1L, 100L),
                    "luckyBackGiftChancePercent" to settings.luckyBackGiftChancePercent.coerceIn(0L, 100L),
                    "shopEnabled" to settings.shopEnabled,
                    "disabledGiftCategories" to settings.disabledGiftCategories.map { it.take(30) }.take(15),
                    "maintenanceMessage" to settings.maintenanceMessage.trim().ifBlank {
                        "Live Star is currently under scheduled maintenance. Please check back shortly."
                    }.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog(
                "UPDATE_PLATFORM_SETTINGS",
                path,
                "Saved settings (Live=${settings.liveHourlyRewardCoins}, Party=${settings.partyHourlyRewardCoins}, Refer=$${settings.referralBonusUsd})"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyReferralMonth(referral: ReferralRecord): Result<Unit> {
        val path = "referrals/${referral.id}"
        return try {
            requireAdminUser()
            val refDoc = db.collection("referrals").document(referral.id)
            val userDoc = db.collection("users").document(referral.referredUserId)
            val nextMonths = (referral.completedMonths + 1L).coerceIn(1L, 12L)
            val nextStatus = if (nextMonths >= referral.requiredMonths && referral.status != "PAID") {
                "ELIGIBLE"
            } else {
                referral.status
            }
            db.runBatch { batch ->
                batch.update(
                    refDoc,
                    mapOf(
                        "completedMonths" to nextMonths,
                        "status" to nextStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    userDoc,
                    mapOf(
                        "activeLiveMonthsCompleted" to nextMonths,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAuditLog(
                "VERIFY_REFERRAL_MONTH",
                path,
                "Verified month $nextMonths/${referral.requiredMonths} for ${referral.referredUserName}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveReferralPayout(referral: ReferralRecord, approve: Boolean, note: String): Result<Unit> {
        val path = "referrals/${referral.id}"
        return try {
            requireAdminUser()
            val newStatus = if (approve) "PAID" else "REJECTED"
            val cleanNote = note.trim().take(200)
            val refDoc = db.collection("referrals").document(referral.id)
            val referrerDoc = db.collection("users").document(referral.referrerId)
            val txDoc = db.collection("transactions").document()
            val notifDoc = db.collection("notifications").document()
            val bonusDiamonds = (referral.rewardUsd.coerceIn(1.0, 500.0) * 10_000.0).toLong()

            db.runBatch { batch ->
                batch.update(
                    refDoc,
                    mapOf(
                        "status" to newStatus,
                        "adminNote" to cleanNote,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (approve) {
                    batch.update(
                        referrerDoc,
                        mapOf(
                            "diamonds" to FieldValue.increment(bonusDiamonds),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.set(
                        txDoc,
                        mapOf(
                            "userId" to referral.referrerId,
                            "counterpartyId" to referral.referredUserId,
                            "roomId" to "",
                            "type" to "REFERRAL_BONUS",
                            "coinsDelta" to 0L,
                            "diamondsDelta" to bonusDiamonds,
                            "amountUsd" to referral.rewardUsd,
                            "description" to "$${referral.rewardUsd.toInt()} Referral Bonus for ${referral.referredUserName} (${referral.completedMonths}/${referral.requiredMonths} mo)",
                            "status" to "COMPLETED",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.set(
                    notifDoc,
                    mapOf(
                        "recipientId" to referral.referrerId,
                        "title" to if (approve) "$${referral.rewardUsd.toInt()} Referral Bonus Credited!" else "Referral Bonus Update",
                        "body" to if (approve) {
                            "Your referral ${referral.referredUserName} completed live target. $$bonusDiamonds Host Earnings ($${referral.rewardUsd.toInt()}) added!"
                        } else {
                            "Referral for ${referral.referredUserName} marked $newStatus. $cleanNote"
                        },
                        "category" to "REFERRAL",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAuditLog("RESOLVE_REFERRAL_$newStatus", path, "Referral ${referral.id} -> $newStatus ($${referral.rewardUsd})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adjustHostRewardMinutes(targetUid: String, liveMins: Long, partyMins: Long): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireAdminUser()
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            db.collection("users").document(targetUid).update(
                mapOf(
                    "dailyLiveMinutes" to liveMins.coerceIn(0L, 1440L),
                    "dailyPartyMinutes" to partyMins.coerceIn(0L, 1440L),
                    "lastRewardDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("ADMIN_SET_REWARD_MINUTES", path, "Live=${liveMins}m, Party=${partyMins}m")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun grantAdminRole(targetUid: String, displayName: String, adminRole: String, permissions: List<String>): Result<Unit> {
        val path = "admins/$targetUid"
        return try {
            requireAdminUser()
            db.collection("admins").document(targetUid).set(
                mapOf(
                    "adminUid" to targetUid,
                    "displayName" to displayName.ifBlank { "Admin" }.take(60),
                    "adminRole" to adminRole,
                    "permissions" to permissions.take(20),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAuditLog("GRANT_ADMIN_ROLE", path, "Role=$adminRole")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeAdminRole(targetUid: String): Result<Unit> {
        val path = "admins/$targetUid"
        return try {
            requireAdminUser()
            db.collection("admins").document(targetUid).delete().await()
            writeAuditLog("REVOKE_ADMIN_ROLE", path, "Removed admin $targetUid")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminHost(
        hostId: String?,
        displayName: String,
        starId: String,
        bio: String,
        avatarUrl: String,
        role: String,
        coins: Long,
        diamonds: Long,
        online: Boolean,
        accountStatus: String = "ACTIVE"
    ): Result<String> {
        val path = "users"
        return try {
            requireAdminUser()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Host name cannot be empty" }
            val cleanRole = role.uppercase().takeIf { it in listOf("USER", "HOST", "AGENCY_OWNER") } ?: "HOST"
            val cleanStatus = accountStatus.uppercase().takeIf { it in listOf("ACTIVE", "SUSPENDED", "BANNED") } ?: "ACTIVE"
            val safeCoins = coins.coerceAtLeast(0L)
            val safeDiamonds = diamonds.coerceAtLeast(0L)

            if (hostId.isNullOrBlank()) {
                val hostRef = db.collection("users").document()
                val newId = hostRef.id
                val cleanStarId = starId.trim().uppercase()
                    .ifBlank { "LS-H${UUID.randomUUID().toString().take(5).uppercase()}" }
                    .take(32)
                    .let { if (it.length < 3) "LS-$it".padEnd(4, '0') else it }

                hostRef.set(
                    mapOf(
                        "userId" to newId,
                        "starId" to cleanStarId,
                        "displayName" to cleanName,
                        "bio" to bio.trim().take(300),
                        "avatarUrl" to avatarUrl.trim().take(500),
                        "galleryPhotos" to emptyList<String>(),
                        "online" to online,
                        "accountStatus" to cleanStatus,
                        "role" to cleanRole,
                        "coins" to safeCoins,
                        "diamonds" to safeDiamonds,
                        "followersCount" to 0L,
                        "followingCount" to 0L,
                        "totalGiftsSent" to 0L,
                        "totalGiftsReceived" to 0L,
                        "preferredLanguage" to "en",
                        "darkModeEnabled" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                writeAuditLog("ADMIN_CREATE_HOST", hostRef.path, "Created host $cleanName ($cleanStarId)")
                Result.success(newId)
            } else {
                val hostRef = db.collection("users").document(hostId)
                val cleanStarId = starId.trim().uppercase().take(32)
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "bio" to bio.trim().take(300),
                    "avatarUrl" to avatarUrl.trim().take(500),
                    "online" to online,
                    "accountStatus" to cleanStatus,
                    "role" to cleanRole,
                    "coins" to safeCoins,
                    "diamonds" to safeDiamonds,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanStarId.length >= 3) {
                    updates["starId"] = cleanStarId
                }
                hostRef.update(updates).await()
                writeAuditLog("ADMIN_EDIT_HOST", hostRef.path, "Updated host $cleanName ($cleanRole)")
                Result.success(hostId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminLiveStreamPost(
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
    ): Result<String> {
        val path = "live_rooms"
        return try {
            requireAdminUser()
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Live stream post title cannot be empty" }
            val cleanCategory = category.trim().ifBlank { "Chatting" }.take(30)
            val cleanCover = coverKey.trim().ifBlank { "stage" }.take(40)
            val cleanRoomType = roomType.uppercase().takeIf { it in listOf("LIVE", "PARTY_VIDEO", "PARTY_VOICE") } ?: "LIVE"
            val cleanSeats = maxGuestSeats.coerceIn(1L, 100L)
            val cleanCrown = (crownSeatCount ?: defaultCrownSeatsForTotal(cleanSeats.toInt()).toLong())
                .coerceIn(0L, cleanSeats.coerceAtMost(12L))
            val cleanViewers = viewerCount.coerceAtLeast(0L)
            val cleanEarned = totalDiamondsEarned.coerceAtLeast(0L)
            val cleanStatus = status.uppercase().takeIf { it in listOf("LIVE", "ENDED") } ?: "LIVE"

            if (roomId.isNullOrBlank()) {
                val roomRef = db.collection("live_rooms").document()
                val newRoomId = roomRef.id
                val batch = db.batch()
                batch.set(
                    roomRef,
                    mapOf(
                        "hostId" to host.userId,
                        "hostName" to host.displayName.ifBlank { "Live Host" }.take(60),
                        "hostStarId" to host.starId.ifBlank { "LS-HOST" }.take(32),
                        "hostAvatarUrl" to host.avatarUrl.take(500),
                        "title" to cleanTitle,
                        "category" to cleanCategory,
                        "coverKey" to cleanCover,
                        "roomType" to cleanRoomType,
                        "status" to "LIVE",
                        "viewerCount" to cleanViewers,
                        "totalDiamondsEarned" to cleanEarned,
                        "maxGuestSeats" to cleanSeats,
                        "crownSeatCount" to cleanCrown,
                        "mutedUserIds" to emptyList<String>(),
                        "blockedUserIds" to emptyList<String>(),
                        "moderatorIds" to emptyList<String>(),
                        "startedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val seatBatchCount = cleanSeats.toInt().coerceIn(1, 100)
                for (idx in 0 until seatBatchCount) {
                    val seatRef = roomRef.collection("seats").document("seat_$idx")
                    batch.set(
                        seatRef,
                        mapOf(
                            "roomId" to newRoomId,
                            "seatIndex" to idx.toLong(),
                            "guestId" to "",
                            "guestName" to "",
                            "guestAvatarUrl" to "",
                            "seatStatus" to "OPEN",
                            "micMuted" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
                writeAuditLog("ADMIN_PUBLISH_LIVE_POST", roomRef.path, "Published '$cleanTitle' by ${host.displayName}")
                Result.success(newRoomId)
            } else {
                val roomRef = db.collection("live_rooms").document(roomId)
                val updates = mutableMapOf<String, Any>(
                    "hostId" to host.userId,
                    "hostName" to host.displayName.ifBlank { "Live Host" }.take(60),
                    "hostStarId" to host.starId.ifBlank { "LS-HOST" }.take(32),
                    "hostAvatarUrl" to host.avatarUrl.take(500),
                    "title" to cleanTitle,
                    "category" to cleanCategory,
                    "coverKey" to cleanCover,
                    "roomType" to cleanRoomType,
                    "viewerCount" to cleanViewers,
                    "totalDiamondsEarned" to cleanEarned,
                    "maxGuestSeats" to cleanSeats,
                    "crownSeatCount" to cleanCrown,
                    "status" to cleanStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanStatus == "ENDED") {
                    updates["endedAt"] = FieldValue.serverTimestamp()
                }
                roomRef.update(updates).await()
                writeAuditLog("ADMIN_EDIT_LIVE_POST", roomRef.path, "Updated live post '$cleanTitle' ($cleanStatus)")
                Result.success(roomId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishPresetAudioRooms(host: UserProfile): Result<Int> {
        val path = "live_rooms"
        return try {
            requireAdminUser()
            val targetPresets = AUDIO_ROOM_PRESETS.filter { it.seats != 15 }
            targetPresets.forEachIndexed { index, preset ->
                saveAdminLiveStreamPost(
                    roomId = null,
                    host = host,
                    title = "${preset.label} Audio Room (${preset.crownLabel})",
                    category = preset.categoryHint,
                    coverKey = listOf("party", "music", "stage")[index % 3],
                    roomType = "PARTY_VOICE",
                    maxGuestSeats = preset.seats.toLong(),
                    viewerCount = (45 + index * 28).toLong(),
                    totalDiamondsEarned = (index * 350).toLong(),
                    status = "LIVE",
                    crownSeatCount = preset.crownSeats.toLong()
                ).getOrThrow()
            }
            Result.success(targetPresets.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
