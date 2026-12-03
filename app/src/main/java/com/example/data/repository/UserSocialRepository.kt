package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AppNotification
import com.example.data.model.DirectConversation
import com.example.data.model.DirectMessage
import com.example.data.model.FollowRelation
import com.example.data.model.ReportTicket
import com.example.data.model.UserPrivateInfo
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserSocialRepository(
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

    suspend fun ensureUserProfile(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google.")
            val uid = user.uid
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val starCode = "LS-" + uid.take(6).uppercase()
                val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Star Host").take(60)
                val profilePayload = mapOf(
                    "userId" to uid,
                    "starId" to starCode,
                    "displayName" to displayName,
                    "username" to "",
                    "gender" to "",
                    "userLevel" to 1L,
                    "hostVerified" to false,
                    "faceVerified" to false,
                    "hostPhoneVerified" to false,
                    "originalLivePhotoUrl" to "",
                    "hostCityCountry" to "",
                    "bio" to "Live Star creator & community member",
                    "avatarUrl" to (user.photoUrl?.toString()?.take(500) ?: ""),
                    "galleryPhotos" to emptyList<String>(),
                    "online" to true,
                    "accountStatus" to "ACTIVE",
                    "role" to "USER",
                    "coins" to 250L,
                    "diamonds" to 0L,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "totalGiftsSent" to 0L,
                    "totalGiftsReceived" to 0L,
                    "preferredLanguage" to "en",
                    "darkModeEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val privateRef = userRef.collection("private").document("info")
                val privatePayload = mapOf(
                    "userId" to uid,
                    "email" to (user.email?.take(160) ?: ""),
                    "payoutMethod" to "Bank Transfer",
                    "payoutAccount" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                db.runBatch { batch ->
                    batch.set(userRef, profilePayload)
                    batch.set(privateRef, privatePayload)
                }.await()
            } else {
                userRef.update(
                    mapOf(
                        "online" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCurrentUser(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observePrivateInfo(userId: String): Flow<UserPrivateInfo?> =
        db.collection("users").document(userId).collection("private").document("info")
            .snapshots()
            .map { it.toObject(UserPrivateInfo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeActiveUsers(): Flow<List<UserProfile>> =
        db.collection("users")
            .whereEqualTo("accountStatus", "ACTIVE")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.online }
            }

    fun observeFollowing(userId: String): Flow<List<FollowRelation>> =
        db.collection("follows")
            .whereEqualTo("followerId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(FollowRelation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeFollowers(userId: String): Flow<List<FollowRelation>> =
        db.collection("follows")
            .whereEqualTo("targetId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(FollowRelation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> {
        val personalFlow = db.collection("notifications")
            .whereEqualTo("recipientId", userId)
            .snapshots()
            .map { it.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        val globalFlow = db.collection("notifications")
            .whereEqualTo("recipientId", "ALL")
            .snapshots()
            .map { it.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        return combine(personalFlow, globalFlow) { personal, global ->
            (personal + global)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    }

    fun observeMyReports(userId: String): Flow<List<ReportTicket>> =
        db.collection("reports")
            .whereEqualTo("reporterId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        avatarUrl: String
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val payload = mapOf(
                "displayName" to cleanName,
                "bio" to bio.trim().take(300),
                "avatarUrl" to avatarUrl.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGalleryPhotos(photos: List<String>): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleaned = photos
                .map { it.trim().take(500) }
                .filter { it.isNotEmpty() }
                .take(6)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "galleryPhotos" to cleaned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOnlineStatus(online: Boolean): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "online" to online,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(language: String, darkMode: Boolean): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "preferredLanguage" to language.take(10),
                    "darkModeEnabled" to darkMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveVerifiedPayoutAccount(
        payoutMethod: String,
        payoutAccount: String,
        accountTitle: String,
        bankName: String,
        verifiedPhoneNumber: String,
        binanceNetwork: String = "TRC20"
    ): Result<Unit> {
        var path = "users/unknown/private/info"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google.")
            val uid = user.uid
            val cleanMethod = payoutMethod.trim().take(60)
            val cleanAccount = payoutAccount.trim().take(160)
            val cleanTitle = accountTitle.trim().take(80)
            val cleanBank = bankName.trim().take(80)
            val cleanPhone = verifiedPhoneNumber.trim().take(24)
            val cleanNetwork = binanceNetwork.trim().ifBlank { cleanBank }.ifBlank { "TRC20" }.take(40)

            require(cleanMethod.length >= 2) { "Select a payout method (JazzCash, EasyPaisa, Bank Account, or Binance USDT)" }
            require(cleanAccount.length >= 3) { "Enter a valid account, mobile wallet number, or USDT address" }
            require(cleanTitle.length >= 2) { "Enter the account holder title" }
            if (cleanMethod == "Bank Account") {
                require(cleanBank.length >= 2) { "Enter your bank name" }
            }

            val privateRef = db.collection("users").document(uid).collection("private").document("info")
            path = privateRef.path
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "payoutMethod" to cleanMethod,
                "payoutAccount" to cleanAccount,
                "payoutAccountTitle" to cleanTitle,
                "payoutVerified" to true,
                "payoutVerifiedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (cleanMethod) {
                "JazzCash" -> {
                    payload["jazzCashNumber"] = cleanAccount.take(60)
                    payload["jazzCashName"] = cleanTitle
                }
                "EasyPaisa" -> {
                    payload["easyPaisaNumber"] = cleanAccount.take(60)
                    payload["easyPaisaName"] = cleanTitle
                }
                "Bank Account" -> {
                    payload["bankName"] = cleanBank
                    payload["bankAccountNumber"] = cleanAccount
                    payload["bankAccountName"] = cleanTitle
                }
                "Binance USDT" -> {
                    payload["binanceUsdtAddress"] = cleanAccount
                    payload["binanceUsdtName"] = cleanTitle
                    payload["binanceUsdtNetwork"] = cleanNetwork
                }
            }
            if (cleanPhone.isNotBlank()) {
                payload["verifiedPhoneNumber"] = cleanPhone
            }
            user.email?.takeIf { it.isNotBlank() }?.let { email ->
                payload["email"] = email.take(160)
            }
            privateRef.set(payload, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveHostVerification(
        gender: String,
        username: String,
        displayName: String,
        cityCountry: String,
        bio: String,
        originalLivePhotoUrl: String,
        faceSelfieUri: String,
        verifiedPhoneNumber: String,
        currentAvatarUrl: String
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val user = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google.")
            val uid = user.uid
            val cleanGender = gender.trim().uppercase()
            require(cleanGender in listOf("FEMALE", "MALE")) { "Select Woman or Man" }
            val cleanUsername = username.trim().lowercase().removePrefix("@")
                .filter { it.isLetterOrDigit() || it == '_' || it == '.' }
                .take(40)
            require(cleanUsername.length >= 3) { "Username must be at least 3 characters" }
            val cleanDisplay = displayName.trim().take(60)
            require(cleanDisplay.length >= 2) { "Full name is required" }
            val cleanCity = cityCountry.trim().take(100)
            val cleanBio = bio.trim().take(300)
            val cleanOriginalPhoto = originalLivePhotoUrl.trim().take(500)
            require(cleanOriginalPhoto.isNotBlank()) { "Add your Original Live Photo" }
            val cleanFaceUri = faceSelfieUri.trim().take(500)
            require(cleanFaceUri.isNotBlank()) { "Complete live Face Verification selfie first" }
            val effectivePhone = verifiedPhoneNumber.trim().take(24)

            val userRef = db.collection("users").document(uid)
            val privateRef = userRef.collection("private").document("info")
            path = userRef.path

            val userUpdates = mutableMapOf<String, Any>(
                "displayName" to cleanDisplay,
                "username" to cleanUsername,
                "gender" to cleanGender,
                "hostCityCountry" to cleanCity,
                "bio" to cleanBio,
                "originalLivePhotoUrl" to cleanOriginalPhoto,
                "faceVerified" to true,
                "hostVerified" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (currentAvatarUrl.isBlank()) {
                userUpdates["avatarUrl"] = cleanOriginalPhoto
            }

            val privateUpdates = hashMapOf<String, Any>(
                "userId" to uid,
                "verifiedPhoneNumber" to effectivePhone,
                "faceVerificationUri" to cleanFaceUri,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            user.email?.takeIf { it.isNotBlank() }?.let { email ->
                privateUpdates["email"] = email.take(160)
            }

            db.runBatch { batch ->
                batch.update(userRef, userUpdates)
                batch.set(privateRef, privateUpdates, SetOptions.merge())
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun followUser(currentUser: UserProfile, target: UserProfile): Result<Unit> {
        var path = "follows"
        return try {
            val uid = requireUserId()
            require(uid != target.userId) { "Cannot follow yourself" }
            val followId = "${uid}_${target.userId}"
            val followRef = db.collection("follows").document(followId)
            path = followRef.path
            val existing = followRef.get().await()
            if (existing.exists()) return Result.success(Unit)

            val meRef = db.collection("users").document(uid)
            val targetRef = db.collection("users").document(target.userId)
            val notifRef = db.collection("notifications").document()

            db.runBatch { batch ->
                batch.set(
                    followRef,
                    mapOf(
                        "followerId" to uid,
                        "followerName" to currentUser.displayName.ifBlank { "Star User" }.take(60),
                        "targetId" to target.userId,
                        "targetName" to target.displayName.ifBlank { "Star User" }.take(60),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    meRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    targetRef,
                    mapOf(
                        "followersCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientId" to target.userId,
                        "title" to "New Follower",
                        "body" to "${currentUser.displayName.ifBlank { "Someone" }} started following you on Live Star!",
                        "category" to "SOCIAL",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun unfollowUser(targetUserId: String): Result<Unit> {
        var path = "follows"
        return try {
            val uid = requireUserId()
            val followId = "${uid}_${targetUserId}"
            val followRef = db.collection("follows").document(followId)
            path = followRef.path
            val existing = followRef.get().await()
            if (!existing.exists()) return Result.success(Unit)

            val meRef = db.collection("users").document(uid)
            val targetRef = db.collection("users").document(targetUserId)

            db.runBatch { batch ->
                batch.delete(followRef)
                batch.update(
                    meRef,
                    mapOf(
                        "followingCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    targetRef,
                    mapOf(
                        "followersCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val doc = db.collection("notifications").document(notificationId).get().await()
            if (doc.exists() && doc.getString("recipientId") == uid) {
                db.collection("notifications").document(notificationId)
                    .update("read", true)
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun conversationIdFor(uidA: String, uidB: String): String {
        return if (uidA < uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"
    }

    fun observeDirectConversations(userId: String): Flow<List<DirectConversation>> =
        db.collection("direct_conversations")
            .whereArrayContains("participantIds", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DirectConversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }

    fun observeDirectMessages(conversationId: String, currentUserId: String): Flow<List<DirectMessage>> =
        db.collection("direct_conversations").document(conversationId)
            .collection("messages")
            .whereArrayContains("participantIds", currentUserId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }

    suspend fun sendDirectMessage(
        sender: UserProfile,
        recipient: UserProfile,
        text: String,
        messageType: String = "TEXT"
    ): Result<Unit> {
        var path = "direct_conversations"
        return try {
            val uid = requireUserId()
            require(uid != recipient.userId) { "Cannot message yourself" }
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            val safeType = if (messageType == "STICKER") "STICKER" else "TEXT"

            val convId = conversationIdFor(uid, recipient.userId)
            val participants = if (uid < recipient.userId) {
                listOf(uid, recipient.userId)
            } else {
                listOf(recipient.userId, uid)
            }

            val convRef = db.collection("direct_conversations").document(convId)
            val msgRef = convRef.collection("messages").document()
            path = msgRef.path

            val existingConv = convRef.get().await()
            val preview = if (safeType == "STICKER") "[Sticker] $cleanText".take(300) else cleanText.take(300)
            val senderName = sender.displayName.ifBlank { "Live Star" }.take(60)
            val recipientName = recipient.displayName.ifBlank { "Star User" }.take(60)

            db.runBatch { batch ->
                batch.set(
                    msgRef,
                    mapOf(
                        "conversationId" to convId,
                        "participantIds" to participants,
                        "senderId" to uid,
                        "senderName" to senderName,
                        "recipientId" to recipient.userId,
                        "text" to cleanText,
                        "messageType" to safeType,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (!existingConv.exists()) {
                    batch.set(
                        convRef,
                        mapOf(
                            "participantIds" to participants,
                            "participantNames" to mapOf(
                                uid to senderName,
                                recipient.userId to recipientName
                            ),
                            "participantAvatars" to mapOf(
                                uid to sender.avatarUrl.take(500),
                                recipient.userId to recipient.avatarUrl.take(500)
                            ),
                            "lastMessage" to preview,
                            "lastSenderId" to uid,
                            "unreadByUser" to mapOf(
                                uid to 0L,
                                recipient.userId to 1L
                            ),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val existingUnread = (existingConv.get("unreadByUser") as? Map<*, *>)
                    val prevRecipientUnread = (existingUnread?.get(recipient.userId) as? Number)?.toLong() ?: 0L
                    batch.update(
                        convRef,
                        mapOf(
                            "participantNames" to mapOf(
                                uid to senderName,
                                recipient.userId to recipientName
                            ),
                            "participantAvatars" to mapOf(
                                uid to sender.avatarUrl.take(500),
                                recipient.userId to recipient.avatarUrl.take(500)
                            ),
                            "lastMessage" to preview,
                            "lastSenderId" to uid,
                            "unreadByUser" to mapOf(
                                uid to 0L,
                                recipient.userId to (prevRecipientUnread + 1L)
                            ),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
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

    suspend fun markConversationRead(peerUserId: String): Result<Unit> {
        var path = "direct_conversations"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val convId = conversationIdFor(uid, peerUserId)
            val convRef = db.collection("direct_conversations").document(convId)
            path = convRef.path
            val snap = convRef.get().await()
            if (snap.exists()) {
                val existingUnread = (snap.get("unreadByUser") as? Map<*, *>)
                val currentUnread = (existingUnread?.get(uid) as? Number)?.toLong() ?: 0L
                if (currentUnread > 0L) {
                    val peerUnread = (existingUnread?.get(peerUserId) as? Number)?.toLong() ?: 0L
                    convRef.update(
                        mapOf(
                            "unreadByUser" to mapOf(
                                uid to 0L,
                                peerUserId to peerUnread
                            ),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReportOrSupport(
        reporterName: String,
        targetId: String,
        targetType: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val path = "reports"
        return try {
            val uid = requireUserId()
            require(reason.isNotBlank() && details.isNotBlank()) { "Reason and details are required" }
            val ref = db.collection("reports").document()
            ref.set(
                mapOf(
                    "reporterId" to uid,
                    "reporterName" to reporterName.ifBlank { "Live Star User" }.take(60),
                    "targetId" to targetId.ifBlank { "SUPPORT_DESK" }.take(128),
                    "targetType" to targetType,
                    "reason" to reason.trim().take(100),
                    "details" to details.trim().take(500),
                    "status" to "OPEN",
                    "adminReply" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
