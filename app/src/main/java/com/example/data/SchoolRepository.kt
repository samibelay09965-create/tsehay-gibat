package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SchoolRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google first.")
        }
        return uid
    }

    private fun logStreamError(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
        }
    }

    fun isCurrentUserBootstrapAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    // --- User Profile ---
    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(
        fullName: String,
        phone: String,
        educationLevel: String,
        grade: Int,
        gender: String,
        age: Int?,
        twoFactorEnabled: Boolean,
        preferredLanguage: String,
        onboardingComplete: Boolean,
        isExisting: Boolean,
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val email = user?.email.orEmpty().ifBlank { "$uid@tsehaygibat.local" }
            val safeName = fullName.trim().take(100).ifBlank { user?.displayName ?: "Student" }
            val safePhone = phone.trim().take(30)
            val safeLevel = if (educationLevel == "secondary") "secondary" else "primary"
            val safeGrade = grade.coerceIn(1, 12)
            val safeGender = if (gender == "female") "female" else "male"
            val safeAge = age?.coerceIn(5, 99)
            val safeLang = if (preferredLanguage == "en") "en" else "am"
            val photoUrl = user?.photoUrl?.toString().orEmpty().take(500)
            val role = if (isCurrentUserBootstrapAdmin()) "admin" else "student"

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            if (!isExisting) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to email,
                    "phone" to safePhone,
                    "educationLevel" to safeLevel,
                    "grade" to safeGrade,
                    "gender" to safeGender,
                    "age" to safeAge,
                    "role" to role,
                    "twoFactorEnabled" to twoFactorEnabled,
                    "preferredLanguage" to safeLang,
                    "onboardingComplete" to onboardingComplete,
                    "photoUrl" to photoUrl,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf<String, Any?>(
                    "fullName" to safeName,
                    "phone" to safePhone,
                    "educationLevel" to safeLevel,
                    "grade" to safeGrade,
                    "gender" to safeGender,
                    "age" to safeAge,
                    "twoFactorEnabled" to twoFactorEnabled,
                    "preferredLanguage" to safeLang,
                    "onboardingComplete" to onboardingComplete,
                    "photoUrl" to photoUrl,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.update(updates).await()
            }

            // Keep non-PII directory entry in sync for peer chat discovery
            val dirRef = db.collection("directory").document(uid)
            val dirExisting = try { dirRef.get().await().exists() } catch (_: Exception) { false }
            if (!dirExisting) {
                dirRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "educationLevel" to safeLevel,
                        "grade" to safeGrade,
                        "role" to role,
                        "listed" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                dirRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "educationLevel" to safeLevel,
                        "grade" to safeGrade,
                        "listed" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTwoFactor(enabled: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "twoFactorEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Study Schedules ---
    fun observeSchedules(): Flow<List<StudySchedule>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/schedules"
        emitAll(
            db.collection("users").document(uid).collection("schedules")
                .orderBy("hour", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(StudySchedule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun addSchedule(
        subject: String,
        startTime: String,
        endTime: String,
        hour: Int,
        minute: Int,
        notes: String,
    ): Result<String> {
        var docPath = "users/unauthenticated/schedules"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("schedules").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject.trim().take(80),
                "startTime" to startTime.take(16),
                "endTime" to endTime.take(16),
                "hour" to hour.coerceIn(0, 23),
                "minute" to minute.coerceIn(0, 59),
                "enabled" to true,
                "notes" to notes.trim().take(200),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSchedule(scheduleId: String, enabled: Boolean): Result<Unit> {
        var docPath = "users/unauthenticated/schedules/$scheduleId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("schedules").document(scheduleId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSchedule(scheduleId: String): Result<Unit> {
        var docPath = "users/unauthenticated/schedules/$scheduleId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("schedules").document(scheduleId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Activity Log ---
    fun observeActivities(): Flow<List<ActivityLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/activities"
        emitAll(
            db.collection("users").document(uid).collection("activities")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap -> snap.toObjects(ActivityLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun logActivity(category: String, title: String, detail: String): Result<Unit> {
        var docPath = "users/unauthenticated/activities"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("activities").document()
            docPath = docRef.path
            val safeCategory = if (category in setOf("book", "study", "ai", "report", "chat", "security")) category else "study"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "category" to safeCategory,
                    "title" to title.trim().take(120).ifBlank { "Activity" },
                    "detail" to detail.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Textbooks ---
    fun observePublishedTextbooks(): Flow<List<Textbook>> = flow {
        val uid = requireUserId()
        val path = "textbooks"
        emitAll(
            db.collection("textbooks")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(Textbook::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun publishTextbook(
        title: String,
        subject: String,
        educationLevel: String,
        grade: Int,
        description: String,
        contentSummary: String,
        chapterCount: Int,
        fileSizeKb: Int,
        accentColorHex: String,
    ): Result<Unit> {
        var docPath = "textbooks"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("textbooks").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "subject" to subject.trim().take(80),
                    "educationLevel" to if (educationLevel == "secondary") "secondary" else "primary",
                    "grade" to grade.coerceIn(1, 12),
                    "description" to description.trim().take(500),
                    "contentSummary" to contentSummary.trim().take(20000),
                    "chapterCount" to chapterCount.coerceIn(1, 40),
                    "fileSizeKb" to fileSizeKb.coerceIn(1, 500000),
                    "accentColorHex" to accentColorHex.take(12).ifBlank { "#1B3E37" },
                    "uploadedBy" to uid,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTextbook(bookId: String): Result<Unit> {
        var docPath = "textbooks/$bookId"
        return try {
            requireUserId()
            val docRef = db.collection("textbooks").document(bookId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Announcements ---
    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun postAnnouncement(
        title: String,
        body: String,
        category: String,
        authorName: String,
    ): Result<Unit> {
        var docPath = "announcements"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("announcements").document()
            docPath = docRef.path
            val safeCategory = if (category in setOf("admin", "feature", "security", "event")) category else "admin"
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(1500),
                    "category" to safeCategory,
                    "authorName" to authorName.trim().take(100).ifBlank { "Admin" },
                    "authorId" to uid,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- Student Reports ---
    fun observeMyReports(): Flow<List<StudentReport>> = flow {
        val uid = requireUserId()
        val path = "reports"
        emitAll(
            db.collection("reports")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    fun observeAllReportsAdmin(): Flow<List<StudentReport>> = flow {
        val uid = requireUserId()
        val path = "reports"
        emitAll(
            db.collection("reports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun submitReport(
        reporterName: String,
        category: String,
        subject: String,
        message: String,
    ): Result<Unit> {
        var docPath = "reports"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("reports").document()
            docPath = docRef.path
            val safeCategory = if (category in setOf("bug", "feedback", "suggestion", "textbook")) category else "feedback"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "reporterName" to reporterName.trim().take(100).ifBlank { "Student" },
                    "category" to safeCategory,
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(2000),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateReportStatusAdmin(reportId: String, status: String, adminNote: String): Result<Unit> {
        var docPath = "reports/$reportId"
        return try {
            requireUserId()
            val docRef = db.collection("reports").document(reportId)
            docPath = docRef.path
            val safeStatus = if (status in setOf("open", "reviewed", "resolved")) status else "reviewed"
            docRef.update(
                mapOf(
                    "status" to safeStatus,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Peer Directory & Admin User Management ---
    fun observeDirectory(): Flow<List<DirectoryEntry>> = flow {
        val uid = requireUserId()
        val path = "directory"
        emitAll(
            db.collection("directory")
                .whereEqualTo("listed", true)
                .snapshots()
                .map { snap -> snap.toObjects(DirectoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    // --- Chat Rooms & Messages ---
    fun observeAccessibleChatRooms(): Flow<List<ChatRoom>> = flow {
        val uid = requireUserId()
        val publicFlow = db.collection("chatRooms")
            .whereEqualTo("visibility", "public")
            .snapshots()
            .map { snap -> snap.toObjects(ChatRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                logStreamError(error, uid, "chatRooms(public)")
                throw error
            }

        val memberFlow = db.collection("chatRooms")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snap -> snap.toObjects(ChatRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                logStreamError(error, uid, "chatRooms(member)")
                throw error
            }

        emitAll(
            combine(publicFlow, memberFlow) { pub, mem ->
                (pub + mem).distinctBy { it.id }
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
        )
    }

    fun observeAllChatRoomsAdmin(): Flow<List<ChatRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("chatRooms")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, uid, "chatRooms(admin)")
                    throw error
                }
        )
    }

    suspend fun createChatRoom(
        name: String,
        roomType: String,
        description: String,
        creatorName: String,
        otherMemberUid: String? = null,
    ): Result<ChatRoom> {
        var docPath = "chatRooms"
        return try {
            val uid = requireUserId()
            val safeType = if (roomType in setOf("group", "channel", "private")) roomType else "group"
            val visibility = if (safeType == "private") "private" else "public"
            val members = buildList {
                add(uid)
                if (!otherMemberUid.isNullOrBlank() && otherMemberUid != uid) add(otherMemberUid)
            }
            val docRef = db.collection("chatRooms").document()
            docPath = docRef.path
            val safeName = name.trim().take(100).ifBlank { "Study Group" }
            val safeDesc = description.trim().take(300)
            docRef.set(
                mapOf(
                    "name" to safeName,
                    "roomType" to safeType,
                    "visibility" to visibility,
                    "description" to safeDesc,
                    "creatorId" to uid,
                    "creatorName" to creatorName.trim().take(100).ifBlank { "Student" },
                    "memberUids" to members,
                    "lastMessage" to "",
                    "lastSenderName" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(
                ChatRoom(
                    id = docRef.id,
                    name = safeName,
                    roomType = safeType,
                    visibility = visibility,
                    description = safeDesc,
                    creatorId = uid,
                    creatorName = creatorName,
                    memberUids = members,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinChatRoom(room: ChatRoom): Result<Unit> {
        var docPath = "chatRooms/${room.id}"
        return try {
            val uid = requireUserId()
            if (room.memberUids.contains(uid)) return Result.success(Unit)
            val updatedMembers = (room.memberUids + uid).distinct().take(50)
            val docRef = db.collection("chatRooms").document(room.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMessages(room: ChatRoom): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "chatRooms/${room.id}/messages"
        val base = db.collection("chatRooms").document(room.id).collection("messages")
        val query = when {
            isCurrentUserBootstrapAdmin() -> base
            room.visibility == "public" -> base.whereEqualTo("visibility", "public")
            else -> base.whereArrayContains("memberUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamError(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun sendMessage(room: ChatRoom, senderName: String, text: String): Result<Unit> {
        var docPath = "chatRooms/${room.id}/messages"
        return try {
            val uid = requireUserId()
            val trimmed = text.trim().take(1500)
            if (trimmed.isEmpty()) return Result.success(Unit)
            val safeMembers = (room.memberUids + uid).distinct().take(50)
            val msgRef = db.collection("chatRooms").document(room.id).collection("messages").document()
            docPath = msgRef.path
            msgRef.set(
                mapOf(
                    "roomId" to room.id,
                    "senderId" to uid,
                    "senderName" to senderName.trim().take(100).ifBlank { "Student" },
                    "text" to trimmed,
                    "visibility" to room.visibility,
                    "memberUids" to safeMembers,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val roomRef = db.collection("chatRooms").document(room.id)
            roomRef.update(
                mapOf(
                    "lastMessage" to trimmed.take(120),
                    "lastSenderName" to senderName.trim().take(100).ifBlank { "Student" },
                    "memberUids" to safeMembers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChatRoomAdmin(roomId: String): Result<Unit> {
        var docPath = "chatRooms/$roomId"
        return try {
            requireUserId()
            val docRef = db.collection("chatRooms").document(roomId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
