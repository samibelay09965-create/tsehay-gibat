package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.StudyAlarmScheduler
import com.example.data.ActivityLog
import com.example.data.AiChatBubble
import com.example.data.AiTutorRepository
import com.example.data.Announcement
import com.example.data.ChatMessage
import com.example.data.ChatRoom
import com.example.data.CurriculumCatalog
import com.example.data.DataState
import com.example.data.DirectoryEntry
import com.example.data.SchoolRepository
import com.example.data.StudentReport
import com.example.data.StudySchedule
import com.example.data.Textbook
import com.example.data.UserProfile
import com.example.data.buildStudyReminderMessage
import com.example.data.local.DownloadedBookDao
import com.example.data.local.DownloadedBookEntity
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "TsehayViewModel"

class TsehayViewModel(
    private val appContext: Context,
    private val repository: SchoolRepository,
    private val downloadedBookDao: DownloadedBookDao,
    private val aiTutorRepository: AiTutorRepository,
) : ViewModel() {

    val isBootstrapAdmin: Boolean = repository.isCurrentUserBootstrapAdmin()

    private fun unwrapFirestoreError(error: Throwable, fallback: String): String? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return null
        return (firestoreError ?: error).localizedMessage ?: fallback
    }

    // --- User Profile ---
    val profileState: StateFlow<DataState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, DataState<UserProfile?>> { DataState.Success(it) }
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load profile.") ?: throw error
            emit(DataState.Error(msg))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    // --- Offline Downloaded Books (Room) ---
    val downloadedBooks: StateFlow<List<DownloadedBookEntity>> = downloadedBookDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- Remote Textbooks (merged with built-in catalog so offline learning works immediately) ---
    private val remoteTextbooks: StateFlow<List<Textbook>> = repository.observePublishedTextbooks()
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Unable to sync textbooks.") ?: throw error
            Log.w(TAG, "Textbook sync warning: $msg")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allTextbooks: StateFlow<List<Textbook>> = combine(
        remoteTextbooks,
        downloadedBooks
    ) { remote, _ ->
        (remote + CurriculumCatalog.defaultTextbooks).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.defaultTextbooks)

    // --- Study Schedules ---
    val schedulesState: StateFlow<DataState<List<StudySchedule>>> = repository.observeSchedules()
        .map<List<StudySchedule>, DataState<List<StudySchedule>>> { DataState.Success(it) }
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load study schedules.") ?: throw error
            emit(DataState.Error(msg))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    // --- Activities ---
    val activitiesState: StateFlow<DataState<List<ActivityLog>>> = repository.observeActivities()
        .map<List<ActivityLog>, DataState<List<ActivityLog>>> { DataState.Success(it) }
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load activity log.") ?: throw error
            emit(DataState.Error(msg))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    // --- Announcements ---
    private val remoteAnnouncements: StateFlow<List<Announcement>> = repository.observeAnnouncements()
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load notices.") ?: throw error
            Log.w(TAG, "Announcements warning: $msg")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val announcements: StateFlow<List<Announcement>> = remoteAnnouncements
        .map { remote -> (remote + CurriculumCatalog.defaultAnnouncements).distinctBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.defaultAnnouncements)

    // --- Student Reports ---
    val myReports: StateFlow<List<StudentReport>> = repository.observeMyReports()
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load reports.") ?: throw error
            Log.w(TAG, "My reports warning: $msg")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- Directory & Chat ---
    val peerDirectory: StateFlow<List<DirectoryEntry>> = repository.observeDirectory()
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load peers.") ?: throw error
            Log.w(TAG, "Directory warning: $msg")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatRooms: StateFlow<List<ChatRoom>> = repository.observeAccessibleChatRooms()
        .catch { error ->
            val msg = unwrapFirestoreError(error, "Failed to load chat rooms.") ?: throw error
            Log.w(TAG, "Chat rooms warning: $msg")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeChatRoom = MutableStateFlow<ChatRoom?>(null)
    val activeChatRoom: StateFlow<ChatRoom?> = _activeChatRoom.asStateFlow()

    private val _activeMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val activeMessages: StateFlow<List<ChatMessage>> = _activeMessages.asStateFlow()
    private var messageObserverJob: Job? = null

    // --- Admin Streams (only started when opened by admin) ---
    private val _adminUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val adminUsers: StateFlow<List<UserProfile>> = _adminUsers.asStateFlow()

    private val _adminReports = MutableStateFlow<List<StudentReport>>(emptyList())
    val adminReports: StateFlow<List<StudentReport>> = _adminReports.asStateFlow()

    private val _adminRooms = MutableStateFlow<List<ChatRoom>>(emptyList())
    val adminRooms: StateFlow<List<ChatRoom>> = _adminRooms.asStateFlow()

    private var adminJobs: MutableList<Job> = mutableListOf()

    // --- UI Feedback ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    // --- AI Tutor State ---
    private val _aiMessages = MutableStateFlow<List<AiChatBubble>>(emptyList())
    val aiMessages: StateFlow<List<AiChatBubble>> = _aiMessages.asStateFlow()

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    // --- In-App Active Alarm Alert Banner ---
    private val _previewAlarmText = MutableStateFlow<String?>(null)
    val previewAlarmText: StateFlow<String?> = _previewAlarmText.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun dismissAlarmBanner() {
        _previewAlarmText.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // --- Profile Mutations ---
    fun saveProfile(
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
        onSaved: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _saving.value = true
            val result = repository.saveUserProfile(
                fullName = fullName,
                phone = phone,
                educationLevel = educationLevel,
                grade = grade,
                gender = gender,
                age = age,
                twoFactorEnabled = twoFactorEnabled,
                preferredLanguage = preferredLanguage,
                onboardingComplete = onboardingComplete,
                isExisting = isExisting,
            )
            _saving.value = false
            result.onSuccess {
                repository.logActivity(
                    category = "security",
                    title = if (isExisting) "መረጃ ተሻሽሏል / Profile Updated" else "ምዝገባ ተጠናቋል / Registered",
                    detail = "$fullName • Grade $grade ($educationLevel)"
                )
                showToast(if (preferredLanguage == "am") "መረጃዎ በተሳካ ሁኔታ ተቀምጧል!" else "Profile saved successfully!")
                onSaved()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to save profile.")
            }
        }
    }

    fun toggleTwoFactor(enabled: Boolean, isAmharic: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleTwoFactor(enabled)
            result.onSuccess {
                repository.logActivity(
                    category = "security",
                    title = if (enabled) "2FA በርቷል / 2FA Enabled" else "2FA ጠፍቷል / 2FA Disabled",
                    detail = "Two-step verification updated"
                )
                showToast(
                    if (isAmharic) {
                        if (enabled) "ሁለት ደረጃ ማረጋገጫ (2FA) በርቷል!" else "ሁለት ደረጃ ማረጋገጫ (2FA) ጠፍቷል።"
                    } else {
                        if (enabled) "Two-step verification enabled!" else "Two-step verification disabled."
                    }
                )
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to update 2FA setting.")
            }
        }
    }

    // --- Offline Textbook Downloads (Stored in private Room DB inside app!) ---
    fun downloadBookForOffline(book: Textbook, isAmharic: Boolean) {
        viewModelScope.launch {
            downloadedBookDao.upsert(
                DownloadedBookEntity(
                    bookId = book.id,
                    title = book.title,
                    subject = book.subject,
                    educationLevel = book.educationLevel,
                    grade = book.grade,
                    description = book.description,
                    contentBody = book.contentSummary,
                    chapterCount = book.chapterCount,
                    fileSizeKb = book.fileSizeKb,
                    accentColorHex = book.accentColorHex,
                )
            )
            repository.logActivity(
                category = "book",
                title = "መጽሐፍ ወርዷል / Book Downloaded",
                detail = "${book.title} (Offline in-app)"
            )
            showToast(
                if (isAmharic) "«${book.title}» በመተግበሪያው ውስጥ ተቀምጧል — ኦፍላይን ማንበብ ይችላሉ!"
                else "${book.title} saved inside the app for offline reading!"
            )
        }
    }

    fun removeOfflineBook(bookId: String, title: String, isAmharic: Boolean) {
        viewModelScope.launch {
            downloadedBookDao.deleteById(bookId)
            showToast(
                if (isAmharic) "«$title» ከኦፍላይን ማከማቻ ተወግዷል።"
                else "$title removed from offline storage."
            )
        }
    }

    // --- Study Schedule & Gender-Aware Alarm ---
    fun addStudySchedule(
        subject: String,
        hour: Int,
        minute: Int,
        endHour: Int,
        endMinute: Int,
        notes: String,
        gender: String,
        isAmharic: Boolean,
        onDone: () -> Unit = {},
    ) {
        val start = "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        val end = "%02d:%02d".format(endHour.coerceIn(0, 23), endMinute.coerceIn(0, 59))
        viewModelScope.launch {
            val result = repository.addSchedule(subject, start, end, hour, minute, notes)
            result.onSuccess { scheduleId ->
                StudyAlarmScheduler.scheduleStudyAlarm(
                    context = appContext,
                    scheduleId = scheduleId,
                    subject = subject,
                    hour = hour,
                    minute = minute,
                    gender = gender,
                    isAmharic = isAmharic,
                )
                repository.logActivity(
                    category = "study",
                    title = "የጥናት ፕሮግራም / Study Alarm",
                    detail = "$subject • $start - $end"
                )
                val reminder = buildStudyReminderMessage(gender, subject, isAmharic)
                _previewAlarmText.value = reminder
                showToast(
                    if (isAmharic) "ማንቂያ ተቀምጧል ($start)!" else "Study alarm scheduled for $start!"
                )
                onDone()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to save schedule.")
            }
        }
    }

    fun toggleStudySchedule(schedule: StudySchedule, enabled: Boolean, gender: String, isAmharic: Boolean) {
        viewModelScope.launch {
            repository.toggleSchedule(schedule.id, enabled).onSuccess {
                if (enabled) {
                    StudyAlarmScheduler.scheduleStudyAlarm(
                        context = appContext,
                        scheduleId = schedule.id,
                        subject = schedule.subject,
                        hour = schedule.hour,
                        minute = schedule.minute,
                        gender = gender,
                        isAmharic = isAmharic,
                    )
                } else {
                    StudyAlarmScheduler.cancelStudyAlarm(appContext, schedule.id)
                }
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to update alarm.")
            }
        }
    }

    fun deleteStudySchedule(scheduleId: String) {
        viewModelScope.launch {
            StudyAlarmScheduler.cancelStudyAlarm(appContext, scheduleId)
            repository.deleteSchedule(scheduleId).onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to delete schedule.")
            }
        }
    }

    fun triggerStudyAlarmPreview(subject: String, gender: String, isAmharic: Boolean) {
        val message = buildStudyReminderMessage(gender, subject, isAmharic)
        _previewAlarmText.value = message
    }

    // --- Reports ---
    fun submitReport(
        reporterName: String,
        category: String,
        subject: String,
        message: String,
        isAmharic: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _saving.value = true
            val result = repository.submitReport(reporterName, category, subject, message)
            _saving.value = false
            result.onSuccess {
                repository.logActivity(
                    category = "report",
                    title = "ሪፖርት ተልኳል / Report Sent",
                    detail = subject
                )
                showToast(
                    if (isAmharic) "ሪፖርትዎ ለአስተዳደሩ ተልኳል! እናመሰግናለን።"
                    else "Your report has been sent to the school admin!"
                )
                onDone()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to send report.")
            }
        }
    }

    // --- Chat ---
    fun openChatRoom(room: ChatRoom) {
        _activeChatRoom.value = room
        messageObserverJob?.cancel()
        messageObserverJob = viewModelScope.launch {
            repository.joinChatRoom(room)
            repository.observeMessages(room)
                .catch { error ->
                    val msg = unwrapFirestoreError(error, "Unable to load messages.") ?: throw error
                    Log.w(TAG, "Messages error: $msg")
                }
                .collect { msgs -> _activeMessages.value = msgs }
        }
    }

    fun closeChatRoom() {
        messageObserverJob?.cancel()
        messageObserverJob = null
        _activeChatRoom.value = null
        _activeMessages.value = emptyList()
    }

    fun createChatRoom(
        name: String,
        roomType: String,
        description: String,
        creatorName: String,
        otherMemberUid: String? = null,
        isAmharic: Boolean,
        onCreated: (ChatRoom) -> Unit = {},
    ) {
        viewModelScope.launch {
            _saving.value = true
            val result = repository.createChatRoom(name, roomType, description, creatorName, otherMemberUid)
            _saving.value = false
            result.onSuccess { room ->
                repository.logActivity(
                    category = "chat",
                    title = "ቻት ተፈጠረ / Chat Created",
                    detail = "${room.name} (${room.roomType})"
                )
                showToast(if (isAmharic) "«${room.name}» ተፈጥሯል!" else "${room.name} created!")
                openChatRoom(room)
                onCreated(room)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to create chat.")
            }
        }
    }

    fun sendChatMessage(room: ChatRoom, senderName: String, text: String) {
        viewModelScope.launch {
            repository.sendMessage(room, senderName, text).onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to send message.")
            }
        }
    }

    // --- Admin Controls ---
    fun startAdminStreams() {
        if (adminJobs.isNotEmpty()) return
        adminJobs += viewModelScope.launch {
            repository.observeAllUsersAdmin()
                .catch { err -> Log.w(TAG, "Admin users error: ${err.message}") }
                .collect { _adminUsers.value = it }
        }
        adminJobs += viewModelScope.launch {
            repository.observeAllReportsAdmin()
                .catch { err -> Log.w(TAG, "Admin reports error: ${err.message}") }
                .collect { _adminReports.value = it }
        }
        adminJobs += viewModelScope.launch {
            repository.observeAllChatRoomsAdmin()
                .catch { err -> Log.w(TAG, "Admin rooms error: ${err.message}") }
                .collect { _adminRooms.value = it }
        }
    }

    fun publishTextbookAdmin(
        title: String,
        subject: String,
        educationLevel: String,
        grade: Int,
        description: String,
        contentSummary: String,
        chapterCount: Int,
        fileSizeKb: Int,
        accentColorHex: String,
        isAmharic: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _saving.value = true
            val result = repository.publishTextbook(
                title = title,
                subject = subject,
                educationLevel = educationLevel,
                grade = grade,
                description = description,
                contentSummary = contentSummary,
                chapterCount = chapterCount,
                fileSizeKb = fileSizeKb,
                accentColorHex = accentColorHex,
            )
            _saving.value = false
            result.onSuccess {
                showToast(if (isAmharic) "መጽሐፍ ለተማሪዎች ተለቋል!" else "Textbook published for students!")
                onDone()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to publish textbook.")
            }
        }
    }

    fun deleteTextbookAdmin(bookId: String) {
        viewModelScope.launch {
            repository.deleteTextbook(bookId).onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to delete textbook.")
            }
        }
    }

    fun postAnnouncementAdmin(
        title: String,
        body: String,
        category: String,
        authorName: String,
        isAmharic: Boolean,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _saving.value = true
            val result = repository.postAnnouncement(title, body, category, authorName)
            _saving.value = false
            result.onSuccess {
                showToast(if (isAmharic) "ማስታወቂያ ለሁሉም ተማሪዎች ተልኳል!" else "Announcement sent to all students!")
                onDone()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to send announcement.")
            }
        }
    }

    fun resolveReportAdmin(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            repository.updateReportStatusAdmin(reportId, status, note).onSuccess {
                showToast("Report updated ($status).")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to update report.")
            }
        }
    }

    fun deleteChatRoomAdmin(roomId: String) {
        viewModelScope.launch {
            repository.deleteChatRoomAdmin(roomId).onSuccess {
                showToast("Chat room removed.")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to delete room.")
            }
        }
    }

    // --- Ask AI Socratic Tutor ---
    fun askAiTutor(
        question: String,
        imageBitmap: Bitmap?,
        studentGrade: Int,
        isAmharic: Boolean,
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty() && imageBitmap == null) return
        val displayQuestion = cleanQuestion.ifEmpty {
            if (isAmharic) "እባክህ ይህንን ምስል/ጥያቄ አብራራልኝ።" else "Please explain this scanned question."
        }

        val userBubble = AiChatBubble(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = displayQuestion,
            hasImage = imageBitmap != null,
        )
        val assistantId = UUID.randomUUID().toString()
        val historySnapshot = _aiMessages.value
            .filter { !it.isError && !it.isStreaming }
            .map { it.fromUser to it.text }

        _aiMessages.value = _aiMessages.value + userBubble + AiChatBubble(
            id = assistantId,
            fromUser = false,
            text = "",
            isStreaming = true,
        )
        _aiBusy.value = true

        viewModelScope.launch {
            try {
                aiTutorRepository.askStream(
                    question = displayQuestion,
                    imageBitmap = imageBitmap,
                    studentGrade = studentGrade,
                    isAmharic = isAmharic,
                    historyPairs = historySnapshot,
                ).collect { streamed ->
                    _aiMessages.value = _aiMessages.value.map {
                        if (it.id == assistantId) it.copy(text = streamed, isStreaming = true) else it
                    }
                }
                _aiMessages.value = _aiMessages.value.map {
                    if (it.id == assistantId) it.copy(isStreaming = false) else it
                }
                repository.logActivity(
                    category = "ai",
                    title = "AI ጥያቄ / AI Tutor",
                    detail = displayQuestion.take(100)
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tutor timed out", e)
                val msg = if (isAmharic) "ምላሹ ጊዜ ወስዷል፤ እባክዎ ደግመው ይሞክሩ።" else "Generation timed out. Please try again."
                _aiMessages.value = _aiMessages.value.map {
                    if (it.id == assistantId) it.copy(text = msg, isStreaming = false, isError = true) else it
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor failed", e)
                val msg = e.localizedMessage ?: "AI request failed. Please check your connection."
                _aiMessages.value = _aiMessages.value.map {
                    if (it.id == assistantId) it.copy(text = msg, isStreaming = false, isError = true) else it
                }
            } finally {
                _aiBusy.value = false
            }
        }
    }

    fun clearAiConversation() {
        _aiMessages.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        messageObserverJob?.cancel()
        adminJobs.forEach { it.cancel() }
    }
}
