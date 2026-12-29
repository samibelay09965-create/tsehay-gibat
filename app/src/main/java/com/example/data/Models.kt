package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAP_ADMIN_EMAIL = "samibelay09965@gmail.com"

enum class AppLanguage(val code: String, val label: String) {
    AMHARIC("am", "አማርኛ"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(raw: String): AppLanguage =
            entries.firstOrNull { it.code == raw } ?: AMHARIC
    }
}

enum class MainTab(val route: String, val labelAm: String, val labelEn: String) {
    HOME("home", "ቤት", "Home"),
    NOTIFICATIONS("notifications", "ኖቲፊኬሽን", "Alerts"),
    ASK("ask", "ጠይቅ", "Ask AI"),
    PROFILE("profile", "ፕሮፋይል", "Profile"),
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val educationLevel: String = "primary", // "primary" or "secondary"
    val grade: Int = 7,
    val gender: String = "male", // "male" or "female"
    val age: Int? = null,
    val role: String = "student", // "student" or "admin"
    val twoFactorEnabled: Boolean = false,
    val preferredLanguage: String = "am",
    val onboardingComplete: Boolean = false,
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DirectoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val educationLevel: String = "primary",
    val grade: Int = 7,
    val role: String = "student",
    val listed: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudySchedule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val startTime: String = "16:00",
    val endTime: String = "17:00",
    val hour: Int = 16,
    val minute: Int = 0,
    val enabled: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ActivityLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "study", // book, study, ai, report, chat, security
    val title: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Textbook(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val educationLevel: String = "primary",
    val grade: Int = 7,
    val description: String = "",
    val contentSummary: String = "",
    val chapterCount: Int = 6,
    val fileSizeKb: Int = 1200,
    val accentColorHex: String = "#1B3E37",
    val uploadedBy: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "admin", // admin, feature, security, event
    val authorName: String = "",
    val authorId: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudentReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val category: String = "feedback", // bug, feedback, suggestion, textbook
    val subject: String = "",
    val message: String = "",
    val status: String = "open", // open, reviewed, resolved
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val name: String = "",
    val roomType: String = "group", // group, channel, private
    val visibility: String = "public", // public, private
    val description: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val memberUids: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val visibility: String = "public",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class AiChatBubble(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val hasImage: Boolean = false,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
)

fun buildStudyReminderMessage(gender: String, subject: String, isAmharic: Boolean): String {
    return if (isAmharic) {
        if (gender == "female") {
            "ነይ ወደ ጥናት ግቢ! ሰዓት ደርሷል፣ $subject አሁን አጥኝ!"
        } else {
            "ና ወደ ጥናት ግባ! ሰዓት ደርሷል፣ $subject አሁን አጥና!"
        }
    } else {
        "Time to study! Your $subject session has started. Let's focus now!"
    }
}

fun formatTime(hour: Int, minute: Int): String =
    "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}
