package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChatRoom
import com.example.data.StudentReport
import com.example.data.Textbook
import com.example.data.UserProfile
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    adminName: String,
    isAmharic: Boolean,
    users: List<UserProfile>,
    textbooks: List<Textbook>,
    reports: List<StudentReport>,
    chatRooms: List<ChatRoom>,
    isSaving: Boolean,
    onBack: () -> Unit,
    onPublishTextbook: (
        title: String,
        subject: String,
        educationLevel: String,
        grade: Int,
        description: String,
        contentSummary: String,
        chapterCount: Int,
        fileSizeKb: Int,
        accentColorHex: String,
    ) -> Unit,
    onDeleteTextbook: (String) -> Unit,
    onPostAnnouncement: (title: String, body: String, category: String, authorName: String) -> Unit,
    onResolveReport: (reportId: String, status: String, note: String) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onOpenRoomForModeration: (ChatRoom) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = if (isAmharic) listOf("ተማሪዎች", "መጽሐፍት", "ማስታወቂያ", "ሪፖርቶች", "ቻቶች")
    else listOf("Students", "Textbooks", "Notices", "Reports", "Chats")

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAmharic) "የአድሚን መቆጣጠሪያ" else "Admin Console",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${users.size} students • ${textbooks.size} books • ${reports.count { it.status == "open" }} open reports",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminStudentsTab(users)
            1 -> AdminTextbooksTab(textbooks, isAmharic, isSaving, onPublishTextbook, onDeleteTextbook)
            2 -> AdminAnnouncementsTab(adminName, isAmharic, isSaving, onPostAnnouncement)
            3 -> AdminReportsTab(reports, onResolveReport)
            4 -> AdminChatsTab(chatRooms, onOpenRoomForModeration, onDeleteRoom)
        }
    }
}

@Composable
private fun AdminStudentsTab(users: List<UserProfile>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (users.isEmpty()) {
            item { Text("No registered student profiles yet.", style = MaterialTheme.typography.bodyMedium) }
        } else {
            items(users, key = { it.id.ifBlank { it.userId } }) { u ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(u.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Grade ${u.grade} (${u.educationLevel}) • ${u.gender} • 2FA: ${if (u.twoFactorEnabled) "ON" else "OFF"} • ${u.role.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTextbooksTab(
    textbooks: List<Textbook>,
    isAmharic: Boolean,
    isSaving: Boolean,
    onPublish: (String, String, String, Int, String, String, Int, Int, String) -> Unit,
    onDelete: (String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("አማርኛ") }
    var grade by remember { mutableIntStateOf(7) }
    var description by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAmharic) "አዲስ መጽሐፍ ጫን (Upload)" else "Publish New Textbook",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g. አማርኛ 7ኛ ክፍል)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 6, 7, 8, 9, 10, 11, 12).forEach { g ->
                            FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text("G$g") })
                        }
                    }
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Short description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Chapters / Content (use '## Chapter 1')") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                val level = if (grade <= 8) "primary" else "secondary"
                                val chapters = content.split("## ").count { it.isNotBlank() }.coerceAtLeast(1)
                                onPublish(title, subject, level, grade, description.ifBlank { title }, content, chapters, (content.length / 2).coerceAtLeast(512), "#1B3E37")
                                title = ""
                                description = ""
                                content = ""
                            }
                        },
                        enabled = !isSaving && title.isNotBlank() && content.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_publish_book_button")
                    ) {
                        Text(if (isAmharic) "ለተማሪዎች ልቀቅ" else "Publish Textbook")
                    }
                }
            }
        }
        items(textbooks.filter { !it.id.startsWith("builtin_") }, key = { it.id }) { book ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Grade ${book.grade} • ${book.subject}", style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { onDelete(book.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminAnnouncementsTab(
    adminName: String,
    isAmharic: Boolean,
    isSaving: Boolean,
    onPost: (title: String, body: String, category: String, authorName: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("admin") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAmharic) "ማስታወቂያ ላክ" else "Broadcast Announcement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("admin", "feature", "security", "event").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.uppercase()) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message to all students") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (title.isNotBlank() && body.isNotBlank()) {
                                onPost(title, body, category, adminName)
                                title = ""
                                body = ""
                            }
                        },
                        enabled = !isSaving && title.isNotBlank() && body.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_post_announcement_button")
                    ) {
                        Text(if (isAmharic) "ለሁሉም ላክ" else "Send Announcement")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminReportsTab(
    reports: List<StudentReport>,
    onResolve: (reportId: String, status: String, note: String) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (reports.isEmpty()) {
            item { Text("No student reports yet.") }
        } else {
            items(reports, key = { it.id }) { rep ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rep.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(
                                color = if (rep.status == "resolved") SuccessGreenContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    rep.status.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rep.status == "resolved") SuccessGreen else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text("${rep.reporterName} • ${rep.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(rep.message, style = MaterialTheme.typography.bodySmall)
                        if (rep.status != "resolved") {
                            Button(
                                onClick = { onResolve(rep.id, "resolved", "Reviewed by Tsehay Gibat Admin.") },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mark Resolved")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminChatsTab(
    rooms: List<ChatRoom>,
    onOpenRoom: (ChatRoom) -> Unit,
    onDeleteRoom: (String) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (rooms.isEmpty()) {
            item { Text("No active chat rooms yet.") }
        } else {
            items(rooms, key = { it.id }) { room ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(room.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${room.roomType} • ${room.memberUids.size} members • by ${room.creatorName}", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(onClick = { onOpenRoom(room) }) { Text("View") }
                        IconButton(onClick = { onDeleteRoom(room.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete room", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
