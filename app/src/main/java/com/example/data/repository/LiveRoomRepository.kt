package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.GuestSeat
import com.example.data.model.LiveAudioCall
import com.example.data.model.LiveMessage
import com.example.data.model.LiveRoom
import com.example.data.model.PkBattleRecord
import com.example.data.model.UserProfile
import com.example.data.model.VirtualGift
import com.example.data.model.defaultCrownSeatsForTotal
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LiveRoomRepository(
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

    fun observeLiveRooms(): Flow<List<LiveRoom>> =
        db.collection("live_rooms")
            .whereEqualTo("status", "LIVE")
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareByDescending<LiveRoom> { it.viewerCount }
                            .thenByDescending { it.startedAt?.seconds ?: 0L }
                    )
            }

    fun observeRoom(roomId: String): Flow<LiveRoom?> =
        db.collection("live_rooms").document(roomId)
            .snapshots()
            .map { it.toObject(LiveRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

    fun observeMessages(roomId: String): Flow<List<LiveMessage>> =
        db.collection("live_rooms").document(roomId).collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeSeats(roomId: String): Flow<List<GuestSeat>> =
        db.collection("live_rooms").document(roomId).collection("seats")
            .orderBy("seatIndex", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(GuestSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    fun observeAudioCalls(roomId: String): Flow<List<LiveAudioCall>> =
        db.collection("live_rooms").document(roomId).collection("audio_calls")
            .orderBy("requestedAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(LiveAudioCall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun startLiveRoom(
        host: UserProfile,
        title: String,
        category: String,
        coverKey: String,
        maxSeats: Int,
        roomType: String = "LIVE",
        crownSeatCount: Int = defaultCrownSeatsForTotal(maxSeats),
        roomLocked: Boolean = false,
        roomPassword: String = "",
        privateTwoUserOnly: Boolean = false
    ): Result<String> {
        var path = "live_rooms"
        return try {
            val uid = requireUserId()
            val eligibility = host.evaluateLiveEligibility()
            if (host.role != "ADMIN") {
                require(eligibility.canGoLiveNow) { eligibility.blockReason() }
            }
            val cleanTitle = title.trim().take(100)
            require(cleanTitle.isNotEmpty()) { "Room title cannot be empty" }
            val cleanPassword = roomPassword.trim().take(32)
            if (roomLocked) {
                require(cleanPassword.isNotEmpty()) { "Please enter a room password to lock this room" }
            }
            val seatCount = maxSeats.coerceIn(2, 100)
            val cleanCrownSeats = crownSeatCount.coerceIn(0, seatCount.coerceAtMost(12))
            val validRoomType = if (roomType in listOf("LIVE", "PARTY_VIDEO", "PARTY_VOICE")) roomType else "LIVE"
            val roomRef = db.collection("live_rooms").document()
            path = roomRef.path

            val effectiveCoverPhoto = host.originalLivePhotoUrl.ifBlank { host.avatarUrl }.take(500)
            val roomPayload = mapOf(
                "hostId" to uid,
                "hostName" to host.displayName.ifBlank { "Star Host" }.take(60),
                "hostStarId" to host.starId.ifBlank { "LS-HOST" }.take(32),
                "hostAvatarUrl" to host.avatarUrl.take(500),
                "hostCoverPhotoUrl" to effectiveCoverPhoto,
                "title" to cleanTitle,
                "category" to category.take(30),
                "coverKey" to coverKey.take(40),
                "roomType" to validRoomType,
                "status" to "LIVE",
                "viewerCount" to 1L,
                "totalDiamondsEarned" to 0L,
                "maxGuestSeats" to seatCount.toLong(),
                "crownSeatCount" to cleanCrownSeats.toLong(),
                "mutedUserIds" to emptyList<String>(),
                "blockedUserIds" to emptyList<String>(),
                "moderatorIds" to emptyList<String>(),
                "roomLocked" to roomLocked,
                "roomPassword" to if (roomLocked) cleanPassword else "",
                "privateTwoUserOnly" to (roomLocked && privateTwoUserOnly),
                "unlockedUserIds" to emptyList<String>(),
                "startedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            roomRef.set(roomPayload).await()

            db.runBatch { batch ->
                for (i in 0 until seatCount) {
                    val seatRef = roomRef.collection("seats").document("seat_$i")
                    batch.set(
                        seatRef,
                        mapOf(
                            "roomId" to roomRef.id,
                            "seatIndex" to i.toLong(),
                            "guestId" to "",
                            "guestName" to "",
                            "guestAvatarUrl" to "",
                            "seatStatus" to "OPEN",
                            "micMuted" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val welcomeMsgRef = roomRef.collection("messages").document()
                batch.set(
                    welcomeMsgRef,
                    mapOf(
                        "roomId" to roomRef.id,
                        "senderId" to uid,
                        "senderName" to host.displayName.ifBlank { "Star Host" }.take(60),
                        "senderStarId" to host.starId,
                        "text" to "Welcome to ${cleanTitle}! Tap a seat to join or send a gift.",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(roomRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun endLiveRoom(roomId: String): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "status" to "ENDED",
                    "endedAt" to FieldValue.serverTimestamp(),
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

    suspend fun adjustViewerCount(roomId: String, delta: Long): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            db.runTransaction { tx ->
                val snap = tx.get(roomRef)
                if (snap.exists() && snap.getString("status") == "LIVE") {
                    val current = snap.getLong("viewerCount") ?: 0L
                    val next = (current + delta).coerceAtLeast(0L)
                    tx.update(
                        roomRef,
                        mapOf(
                            "viewerCount" to next,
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

    suspend fun sendChatMessage(
        roomId: String,
        sender: UserProfile,
        text: String,
        messageType: String = "CHAT"
    ): Result<Unit> {
        val path = "live_rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(300)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            db.collection("live_rooms").document(roomId).collection("messages").document()
                .set(
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to sender.displayName.ifBlank { "Star User" }.take(60),
                        "senderStarId" to sender.starId.take(32),
                        "text" to cleanText,
                        "messageType" to messageType,
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun joinSeat(roomId: String, seatId: String, user: UserProfile): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            val uid = requireUserId()
            db.document(path).update(
                mapOf(
                    "guestId" to uid,
                    "guestName" to user.displayName.ifBlank { "Guest" }.take(60),
                    "guestAvatarUrl" to user.avatarUrl.take(500),
                    "seatStatus" to "OCCUPIED",
                    "micMuted" to false,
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

    suspend fun inviteGuestToSeat(roomId: String, seatId: String, guest: UserProfile): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            requireUserId()
            db.runBatch { batch ->
                batch.update(
                    db.document(path),
                    mapOf(
                        "guestId" to guest.userId,
                        "guestName" to guest.displayName.ifBlank { "Guest" }.take(60),
                        "guestAvatarUrl" to guest.avatarUrl.take(500),
                        "seatStatus" to "INVITED",
                        "micMuted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("notifications").document(),
                    mapOf(
                        "recipientId" to guest.userId,
                        "title" to "Guest Seat Invitation",
                        "body" to "You were invited to join a guest seat in a Live Star stream!",
                        "category" to "LIVE",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun vacateSeat(roomId: String, seatId: String): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "guestId" to "",
                    "guestName" to "",
                    "guestAvatarUrl" to "",
                    "seatStatus" to "OPEN",
                    "micMuted" to false,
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

    suspend fun toggleSeatLock(roomId: String, seatId: String, lock: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "guestId" to "",
                    "guestName" to "",
                    "guestAvatarUrl" to "",
                    "seatStatus" to if (lock) "LOCKED" else "OPEN",
                    "micMuted" to false,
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

    suspend fun toggleSeatMic(roomId: String, seatId: String, mute: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/seats/$seatId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "micMuted" to mute,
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

    suspend fun updateHostMicMuted(roomId: String, muted: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    "hostMicMuted" to muted,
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

    suspend fun requestAudioCall(roomId: String, caller: UserProfile): Result<Unit> {
        val uid = caller.userId.ifBlank { auth.currentUser?.uid.orEmpty() }
        val path = "live_rooms/$roomId/audio_calls/$uid"
        return try {
            val authUid = requireUserId()
            val callRef = db.collection("live_rooms").document(roomId)
                .collection("audio_calls").document(authUid)
            callRef.set(
                mapOf(
                    "roomId" to roomId,
                    "callerId" to authUid,
                    "callerName" to caller.displayName.ifBlank { "Live Caller" }.take(60),
                    "callerStarId" to caller.starId.take(32),
                    "callerAvatarUrl" to caller.avatarUrl.take(500),
                    "callStatus" to "RINGING",
                    "micMuted" to false,
                    "hostEnabled" to false,
                    "requestedAt" to FieldValue.serverTimestamp(),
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

    suspend fun attendAudioCall(roomId: String, call: LiveAudioCall): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/${call.callerId}"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val callRef = roomRef.collection("audio_calls").document(call.callerId)
            val msgRef = roomRef.collection("messages").document()
            db.runBatch { batch ->
                batch.update(
                    callRef,
                    mapOf(
                        "callStatus" to "ON_AIR",
                        "hostEnabled" to true,
                        "micMuted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "Live Call",
                        "senderStarId" to "CALL",
                        "text" to "${call.callerName} joined the live audio call!",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun attendAllRingingCalls(roomId: String, calls: List<LiveAudioCall>): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls"
        return try {
            val uid = requireUserId()
            val ringing = calls.filter { it.callStatus == "RINGING" }
            if (ringing.isEmpty()) return Result.success(Unit)
            val roomRef = db.collection("live_rooms").document(roomId)
            db.runBatch { batch ->
                ringing.forEach { call ->
                    batch.update(
                        roomRef.collection("audio_calls").document(call.callerId),
                        mapOf(
                            "callStatus" to "ON_AIR",
                            "hostEnabled" to true,
                            "micMuted" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.set(
                    roomRef.collection("messages").document(),
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "Live Call",
                        "senderStarId" to "CALL",
                        "text" to "${ringing.size} caller(s) attended to the live audio conference!",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setAudioCallActiveState(roomId: String, callerId: String, turnOn: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "callStatus" to if (turnOn) "ON_AIR" else "HOLD",
                    "hostEnabled" to turnOn,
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

    suspend fun toggleAudioCallMic(roomId: String, callerId: String, mute: Boolean): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "micMuted" to mute,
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

    suspend fun cutAudioCall(roomId: String, callerId: String): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls/$callerId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "callStatus" to "ENDED",
                    "hostEnabled" to false,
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

    suspend fun cutAllAudioCalls(roomId: String, calls: List<LiveAudioCall>): Result<Unit> {
        val path = "live_rooms/$roomId/audio_calls"
        return try {
            requireUserId()
            val active = calls.filter { it.callStatus != "ENDED" }
            if (active.isEmpty()) return Result.success(Unit)
            val roomRef = db.collection("live_rooms").document(roomId)
            db.runBatch { batch ->
                active.forEach { call ->
                    batch.update(
                        roomRef.collection("audio_calls").document(call.callerId),
                        mapOf(
                            "callStatus" to "ENDED",
                            "hostEnabled" to false,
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

    suspend fun updateModerationList(
        roomId: String,
        field: String,
        targetUid: String,
        add: Boolean
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            require(field in listOf("mutedUserIds", "blockedUserIds", "moderatorIds"))
            val op = if (add) FieldValue.arrayUnion(targetUid) else FieldValue.arrayRemove(targetUid)
            db.collection("live_rooms").document(roomId).update(
                mapOf(
                    field to op,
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

    suspend fun updateRoomLock(
        roomId: String,
        locked: Boolean,
        password: String,
        privateTwoUserOnly: Boolean,
        resetUnlockedUsers: Boolean = false
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            requireUserId()
            val cleanPassword = password.trim().take(32)
            if (locked) {
                require(cleanPassword.isNotEmpty()) { "Enter a password to lock this room" }
            }
            val updates = mutableMapOf<String, Any>(
                "roomLocked" to locked,
                "roomPassword" to if (locked) cleanPassword else "",
                "privateTwoUserOnly" to (locked && privateTwoUserOnly),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!locked || resetUnlockedUsers) {
                updates["unlockedUserIds"] = emptyList<String>()
            }
            db.collection("live_rooms").document(roomId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun unlockRoomWithPassword(
        roomId: String,
        enteredPassword: String
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanInput = enteredPassword.trim()
            require(cleanInput.isNotEmpty()) { "Please enter room password" }
            val roomRef = db.collection("live_rooms").document(roomId)
            db.runTransaction { tx ->
                val snap = tx.get(roomRef)
                require(snap.exists()) { "Room not found" }
                require(snap.getString("status") == "LIVE") { "Room has ended" }
                val isLocked = snap.getBoolean("roomLocked") ?: false
                val hostId = snap.getString("hostId") ?: ""
                if (!isLocked || hostId == uid) return@runTransaction
                val expectedPassword = snap.getString("roomPassword") ?: ""
                require(cleanInput == expectedPassword) { "Incorrect password" }
                val twoUserLimit = snap.getBoolean("privateTwoUserOnly") ?: false
                val currentUnlocked = (snap.get("unlockedUserIds") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                if (twoUserLimit && uid !in currentUnlocked && currentUnlocked.isNotEmpty()) {
                    throw IllegalStateException("Room is full (2-User Private Lock: Host + 1 user only)")
                }
                if (uid !in currentUnlocked) {
                    tx.update(
                        roomRef,
                        mapOf(
                            "unlockedUserIds" to (currentUnlocked + uid),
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

    suspend fun startPkBattle(
        roomId: String,
        pkMode: String,
        opponentId: String,
        opponentName: String,
        opponentAvatarUrl: String,
        opponentRoomId: String,
        pkLabel: String,
        durationMinutes: Int
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanMode = if (pkMode == "VIDEO") "VIDEO" else "AUDIO"
            val cleanName = opponentName.trim().ifBlank { "Challenger" }.take(60)
            val cleanLabel = pkLabel.trim().ifBlank { if (cleanMode == "VIDEO") "Video PK" else "Audio PK" }.take(60)
            val endsAt = System.currentTimeMillis() + durationMinutes.coerceIn(1, 15) * 60_000L
            val roomRef = db.collection("live_rooms").document(roomId)
            val msgRef = roomRef.collection("messages").document()

            db.runBatch { batch ->
                batch.update(
                    roomRef,
                    mapOf(
                        "pkActive" to true,
                        "pkMode" to cleanMode,
                        "pkOpponentId" to opponentId.take(128),
                        "pkOpponentName" to cleanName,
                        "pkOpponentAvatarUrl" to opponentAvatarUrl.take(500),
                        "pkOpponentRoomId" to opponentRoomId.take(128),
                        "pkLabel" to cleanLabel,
                        "pkLeftScore" to 0L,
                        "pkRightScore" to 0L,
                        "pkLeftLikes" to 0L,
                        "pkLeftDislikes" to 0L,
                        "pkRightLikes" to 0L,
                        "pkRightDislikes" to 0L,
                        "pkUserReactions" to emptyMap<String, String>(),
                        "pkEndsAtMillis" to endsAt,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "PK Arena",
                        "senderStarId" to "PK",
                        "text" to "$cleanLabel started against $cleanName (${durationMinutes}m)!",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun getPkHistory(roomId: String): Flow<List<PkBattleRecord>> =
        db.collection("live_rooms").document(roomId)
            .collection("pk_history")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(10)
            .snapshots()
            .map { snap ->
                snap.toObjects(PkBattleRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }

    suspend fun endPkBattle(roomId: String, summaryText: String = "PK Battle finished!"): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("live_rooms").document(roomId)
            val snap = roomRef.get().await()
            val hostName = snap.getString("hostName") ?: "Host"
            val hostAvatar = snap.getString("hostAvatarUrl") ?: ""
            val roomTitle = snap.getString("title") ?: ""
            val oppName = snap.getString("pkOpponentName") ?: "Challenger"
            val oppAvatar = snap.getString("pkOpponentAvatarUrl") ?: ""
            val pkLabel = snap.getString("pkLabel") ?: "PK Battle"
            val leftScore = snap.getLong("pkLeftScore") ?: 0L
            val rightScore = snap.getLong("pkRightScore") ?: 0L
            val winner = if (leftScore > rightScore) hostName else if (rightScore > leftScore) oppName else "Draw"
            val finalSummary = if (leftScore > rightScore) "$hostName won ($leftScore vs $rightScore)" else if (rightScore > leftScore) "$oppName won ($rightScore vs $leftScore)" else "Draw ($leftScore vs $rightScore)"

            val historyRef = roomRef.collection("pk_history").document()
            val msgRef = roomRef.collection("messages").document()

            db.runBatch { batch ->
                batch.set(
                    historyRef,
                    mapOf(
                        "roomId" to roomId,
                        "roomTitle" to roomTitle,
                        "hostName" to hostName,
                        "hostAvatarUrl" to hostAvatar,
                        "opponentName" to oppName,
                        "opponentAvatarUrl" to oppAvatar,
                        "pkLabel" to pkLabel,
                        "leftScore" to leftScore,
                        "rightScore" to rightScore,
                        "winnerName" to winner,
                        "summaryText" to finalSummary,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    roomRef,
                    mapOf(
                        "pkActive" to false,
                        "pkMode" to "",
                        "pkEndsAtMillis" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to roomId,
                        "senderId" to uid,
                        "senderName" to "PK Arena",
                        "senderStarId" to "PK",
                        "text" to "PK Ended: $finalSummary",
                        "messageType" to "SYSTEM",
                        "giftCoins" to 0L,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendVirtualGift(
        room: LiveRoom,
        gift: VirtualGift,
        sender: UserProfile,
        pkSide: String = "LEFT"
    ): Result<Unit> {
        val path = "live_rooms/${room.id}"
        return try {
            val uid = requireUserId()
            require(sender.coins >= gift.coinPrice) { "Insufficient coins. Please recharge your wallet." }
            val senderRef = db.collection("users").document(uid)
            val hostRef = db.collection("users").document(room.hostId)
            val hostSnap = hostRef.get().await()
            val hostAgencyId = hostSnap.getString("agencyId").orEmpty()
            val agencyRef = if (hostAgencyId.isNotBlank()) db.collection("agencies").document(hostAgencyId) else null
            val agencyActive = if (agencyRef != null) {
                val agencySnap = agencyRef.get().await()
                agencySnap.exists() && agencySnap.getString("status") == "ACTIVE"
            } else {
                false
            }
            val roomRef = db.collection("live_rooms").document(room.id)
            val msgRef = roomRef.collection("messages").document()
            val txSenderRef = db.collection("transactions").document()
            val txHostRef = db.collection("transactions").document()

            val cleanSide = if (pkSide == "RIGHT") "RIGHT" else "LEFT"
            db.runBatch { batch ->
                batch.update(
                    senderRef,
                    mapOf(
                        "coins" to FieldValue.increment(-gift.coinPrice),
                        "totalGiftsSent" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (room.hostId != uid) {
                    batch.update(
                        hostRef,
                        mapOf(
                            "diamonds" to FieldValue.increment(gift.diamondValue),
                            "totalGiftsReceived" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val roomUpdate = mutableMapOf<String, Any>(
                    "totalDiamondsEarned" to FieldValue.increment(gift.diamondValue),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (room.pkActive) {
                    val scoreField = if (cleanSide == "RIGHT") "pkRightScore" else "pkLeftScore"
                    roomUpdate[scoreField] = FieldValue.increment(gift.coinPrice)
                }
                batch.update(roomRef, roomUpdate)
                batch.set(
                    msgRef,
                    mapOf(
                        "roomId" to room.id,
                        "senderId" to uid,
                        "senderName" to sender.displayName.ifBlank { "Fan" }.take(60),
                        "senderStarId" to sender.starId.take(32),
                        "senderAvatarUrl" to sender.avatarUrl.take(500),
                        "text" to "Sent ${gift.name} (${gift.coinPrice} coins)!",
                        "messageType" to "GIFT",
                        "giftId" to gift.id,
                        "giftName" to gift.name,
                        "giftCoins" to gift.coinPrice,
                        "pkSide" to if (room.pkActive) cleanSide else "",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    txSenderRef,
                    mapOf(
                        "userId" to uid,
                        "counterpartyId" to room.hostId,
                        "roomId" to room.id,
                        "type" to "GIFT_SENT",
                        "coinsDelta" to -gift.coinPrice,
                        "diamondsDelta" to 0L,
                        "amountUsd" to 0.0,
                        "description" to "Sent ${gift.name} to ${room.hostName}",
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    txHostRef,
                    mapOf(
                        "userId" to room.hostId,
                        "counterpartyId" to uid,
                        "roomId" to room.id,
                        "type" to "GIFT_RECEIVED",
                        "coinsDelta" to 0L,
                        "diamondsDelta" to gift.diamondValue,
                        "amountUsd" to 0.0,
                        "description" to "Received ${gift.name} from ${sender.displayName}",
                        "status" to "COMPLETED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (agencyActive && agencyRef != null) {
                    val agencyBonus = (gift.diamondValue / 10L).coerceAtLeast(1L)
                    batch.update(
                        agencyRef,
                        mapOf(
                            "totalEarningsDiamonds" to FieldValue.increment(agencyBonus),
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

    suspend fun reactToPkSide(
        roomId: String,
        pkSide: String,
        isLike: Boolean
    ): Result<Unit> {
        val path = "live_rooms/$roomId"
        return try {
            val uid = requireUserId()
            val cleanSide = if (pkSide == "RIGHT") "RIGHT" else "LEFT"
            val targetVote = if (isLike) "LIKE" else "DISLIKE"
            val key = "${uid}_$cleanSide"
            val roomRef = db.collection("live_rooms").document(roomId)

            db.runTransaction { tx ->
                val snap = tx.get(roomRef)
                require(snap.exists()) { "Room not found" }
                require(snap.getString("status") == "LIVE") { "Room has ended" }
                require(snap.getBoolean("pkActive") == true) { "PK battle is not active" }

                val likesField = if (cleanSide == "RIGHT") "pkRightLikes" else "pkLeftLikes"
                val dislikesField = if (cleanSide == "RIGHT") "pkRightDislikes" else "pkLeftDislikes"
                var likes = (snap.getLong(likesField) ?: 0L).coerceAtLeast(0L)
                var dislikes = (snap.getLong(dislikesField) ?: 0L).coerceAtLeast(0L)

                val existingMap = mutableMapOf<String, String>()
                val rawReactions = snap.get("pkUserReactions") as? Map<*, *>
                rawReactions?.forEach { (k, v) ->
                    val kStr = k as? String
                    val vStr = v as? String
                    if (!kStr.isNullOrBlank() && (vStr == "LIKE" || vStr == "DISLIKE")) {
                        existingMap[kStr] = vStr
                    }
                }

                val currentVote = existingMap[key]
                when {
                    currentVote == targetVote -> {
                        existingMap.remove(key)
                        if (isLike) likes = (likes - 1L).coerceAtLeast(0L)
                        else dislikes = (dislikes - 1L).coerceAtLeast(0L)
                    }
                    currentVote == "LIKE" && !isLike -> {
                        likes = (likes - 1L).coerceAtLeast(0L)
                        dislikes += 1L
                        existingMap[key] = "DISLIKE"
                    }
                    currentVote == "DISLIKE" && isLike -> {
                        dislikes = (dislikes - 1L).coerceAtLeast(0L)
                        likes += 1L
                        existingMap[key] = "LIKE"
                    }
                    else -> {
                        if (isLike) likes += 1L else dislikes += 1L
                        if (existingMap.size < 500 || key in existingMap) {
                            existingMap[key] = targetVote
                        }
                    }
                }

                tx.update(
                    roomRef,
                    mapOf(
                        likesField to likes,
                        dislikesField to dislikes,
                        "pkUserReactions" to existingMap,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
