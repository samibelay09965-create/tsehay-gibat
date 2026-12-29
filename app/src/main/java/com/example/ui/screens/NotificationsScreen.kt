package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.ChatMessage
import com.example.data.ChatRoom
import com.example.data.DirectoryEntry
import com.example.data.StudentReport
import com.example.data.UserProfile
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.SunsetAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsScreen(
    profile: UserProfile,
    announcements: List<Announcement>,
    chatRooms: List<ChatRoom>,
    peerDirectory: List<DirectoryEntry>,
    myReports: List<StudentReport>,
    activeRoom: ChatRoom?,
    activeMessages: List<ChatMessage>,
    isSaving: Boolean,
    onOpenSecurityProfile: () -> Unit,
    onOpenRoom: (ChatRoom) -> Unit,
    onCloseRoom: () -> Unit,
    onCreateRoom: (name: String, roomType: String, description: String, otherMemberUid: String?) -> Unit,
    onSendMessage: (ChatRoom, String) -> Unit,
    onSubmitReport: (category: String, subject: String, message: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAmharic = profile.preferredLanguage != "en"
    var selectedSegment by remember { mutableIntStateOf(0) } // 0=Alerts, 1=Chat, 2=Reports
    var showCreateRoomDialog by remember { mutableStateOf(false) }
    var showPeersDialog by remember { mutableStateOf(false) }

    // Active Chat Room detail screen
    activeRoom?.let { room ->
        ChatRoomDetailScreen(
            room = room,
            currentUserId = profile.userId,
            messages = activeMessages,
            isAmharic = isAmharic,
            onBack = onCloseRoom,
            onSend = { text -> onSendMessage(room, text) },
            modifier = modifier
        )
        return
    }

    val segments = if (isAmharic) listOf("ማስታወቂያ", "ቻት", "ሪፖርት")
    else listOf("Notices", "Chat", "Reports")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isAmharic) "ኖቲፊኬሽን እና ግንኙነት" else "Notifications & School Hub",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            segments.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedSegment == index,
                    onClick = { selectedSegment = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = segments.size),
                    modifier = Modifier.testTag("notif_segment_$index")
                ) {
                    Text(label)
                }
            }
        }

        when (selectedSegment) {
            0 -> AlertsSection(
                profile = profile,
                announcements = announcements,
                isAmharic = isAmharic,
                onOpenSecurityProfile = onOpenSecurityProfile,
            )
            1 -> ChatListSection(
                currentUserId = profile.userId,
                rooms = chatRooms,
                isAmharic = isAmharic,
                onOpenRoom = onOpenRoom,
                onShowCreateRoom = { showCreateRoomDialog = true },
                onShowPeers = { showPeersDialog = true },
            )
            2 -> ReportsSection(
                myReports = myReports,
                isSaving = isSaving,
                isAmharic = isAmharic,
                onSubmitReport = onSubmitReport,
            )
        }
    }

    if (showCreateRoomDialog) {
        CreateChatRoomDialog(
            isAmharic = isAmharic,
            onDismiss = { showCreateRoomDialog = false },
            onCreate = { name, type, desc ->
                onCreateRoom(name, type, desc, null)
                showCreateRoomDialog = false
            }
        )
    }

    if (showPeersDialog) {
        PeerDirectoryDialog(
            peers = peerDirectory.filter { it.userId != profile.userId },
            isAmharic = isAmharic,
            onDismiss = { showPeersDialog = false },
            onStartPrivateChat = { peer ->
                onCreateRoom(
                    "${profile.fullName.substringBefore(' ')} & ${peer.displayName.substringBefore(' ')}",
                    "private",
                    if (isAmharic) "የግል ውይይት" else "Private conversation",
                    peer.userId
                )
                showPeersDialog = false
            }
        )
    }
}

@Composable
private fun AlertsSection(
    profile: UserProfile,
    announcements: List<Announcement>,
    isAmharic: Boolean,
    onOpenSecurityProfile: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        if (!profile.twoFactorEnabled) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, SunsetAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = SunsetAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAmharic) "2FA ያብሩ (ደህንነት ማሳሰቢያ)" else "Enable 2FA Security",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAmharic) "መለያዎን ለመጠበቅ ሁለት ደረጃ ማረጋገጫ (2FA) ገና አልበራም። አሁኑኑ በፕሮፋይል ገፅ ያብሩት።"
                            else "Two-step verification is currently disabled. Turn it on in your Profile for extra account protection.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onOpenSecurityProfile,
                            modifier = Modifier.testTag("enable_2fa_cta")
                        ) {
                            Text(if (isAmharic) "ወደ ፕሮፋይል ሂድ" else "Go to Profile")
                        }
                    }
                }
            }
        }

        items(announcements, key = { it.id }) { ann ->
            val icon = when (ann.category) {
                "security" -> Icons.Filled.Security
                "feature" -> Icons.Filled.NewReleases
                else -> Icons.Filled.Campaign
            }
            val iconTint = when (ann.category) {
                "security" -> SunsetAmber
                "feature" -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.tertiary
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ann.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ann.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ann.authorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatListSection(
    currentUserId: String,
    rooms: List<ChatRoom>,
    isAmharic: Boolean,
    onOpenRoom: (ChatRoom) -> Unit,
    onShowCreateRoom: () -> Unit,
    onShowPeers: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onShowCreateRoom,
                modifier = Modifier.weight(1f).testTag("create_chat_room_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAmharic) "ግሩፕ / ቻናል" else "New Group")
            }
            OutlinedButton(
                onClick = onShowPeers,
                modifier = Modifier.weight(1f).testTag("new_private_chat_button")
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAmharic) "የግል ቻት" else "Private Chat")
            }
        }

        if (rooms.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isAmharic) "የመጀመሪያውን የተማሪዎች ግሩፕ ወይም ቻናል ይፍጠሩ!"
                        else "Start your first student study group or channel!",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(rooms, key = { it.id }) { room ->
                    val joined = room.memberUids.contains(currentUserId)
                    val icon = when (room.roomType) {
                        "channel" -> Icons.Filled.Campaign
                        "private" -> Icons.Filled.Lock
                        else -> Icons.Filled.Group
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenRoom(room) }
                            .testTag("chat_room_${room.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = room.lastMessage.ifBlank { room.description.ifBlank { room.roomType } },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                color = if (joined) SuccessGreenContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (joined) (if (isAmharic) "ተቀላቅለዋል" else "Joined") else (if (isAmharic) "ተቀላቀል" else "Join"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (joined) SuccessGreen else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportsSection(
    myReports: List<StudentReport>,
    isSaving: Boolean,
    isAmharic: Boolean,
    onSubmitReport: (category: String, subject: String, message: String) -> Unit,
) {
    var category by remember { mutableStateOf("feedback") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val categories = listOf(
        "feedback" to if (isAmharic) "አስተያየት" else "Feedback",
        "bug" to if (isAmharic) "ችግር / ባግ" else "Issue / Bug",
        "suggestion" to if (isAmharic) "ሀሳብ" else "Suggestion",
        "textbook" to if (isAmharic) "መጽሐፍ ጥያቄ" else "Textbook",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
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
                        Icon(Icons.Filled.Report, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAmharic) "ለአስተዳደሩ ሪፖርት / አስተያየት ይላኩ" else "Send Report or Feedback",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { (key, label) ->
                            FilterChip(
                                selected = category == key,
                                onClick = { category = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(if (isAmharic) "ርዕስ" else "Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("report_subject_input")
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(if (isAmharic) "ዝርዝር መልዕክት" else "Describe the issue or idea") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("report_message_input")
                    )
                    Button(
                        onClick = {
                            if (subject.isNotBlank() && message.isNotBlank()) {
                                onSubmitReport(category, subject.trim(), message.trim())
                                subject = ""
                                message = ""
                            }
                        },
                        enabled = !isSaving && subject.isNotBlank() && message.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("submit_report_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAmharic) "ሪፖርት ላክ" else "Submit Report")
                    }
                }
            }
        }

        if (myReports.isNotEmpty()) {
            item {
                Text(
                    text = if (isAmharic) "የላኳቸው ሪፖርቶች" else "My Submitted Reports",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(myReports, key = { it.id }) { report ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(report.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(
                                color = if (report.status == "resolved") SuccessGreenContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = report.status.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (report.status == "resolved") SuccessGreen else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(report.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (report.adminNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Admin: ${report.adminNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatRoomDetailScreen(
    room: ChatRoom,
    currentUserId: String,
    messages: List<ChatMessage>,
    isAmharic: Boolean,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(room.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${room.memberUids.size} ${if (isAmharic) "አባላት" else "members"} • ${room.roomType}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        text = if (isAmharic) "ውይይቱን ይጀምሩ — መልዕክት ይጻፉ!" else "Say hello and start the discussion!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isMine = msg.senderId == currentUserId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                                if (!isMine) {
                                    Text(
                                        text = msg.senderName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isAmharic) "መልዕክት ይጻፉ..." else "Write a message...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).testTag("chat_message_input")
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft.trim())
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun CreateChatRoomDialog(
    isAmharic: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, roomType: String, description: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var roomType by remember { mutableStateOf("group") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAmharic) "አዲስ ግሩፕ / ቻናል ፍጠር" else "Create Group or Channel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = roomType == "group",
                        onClick = { roomType = "group" },
                        label = { Text(if (isAmharic) "ቡድን (Group)" else "Group") }
                    )
                    FilterChip(
                        selected = roomType == "channel",
                        onClick = { roomType = "channel" },
                        label = { Text(if (isAmharic) "ቻናል (Channel)" else "Channel") }
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isAmharic) "ስም" else "Room Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("room_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isAmharic) "ገለጻ" else "Description") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), roomType, description.trim()) },
                modifier = Modifier.testTag("confirm_create_room_button")
            ) {
                Text(if (isAmharic) "ፍጠር" else "Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isAmharic) "ተወው" else "Cancel") }
        }
    )
}

@Composable
private fun PeerDirectoryDialog(
    peers: List<DirectoryEntry>,
    isAmharic: Boolean,
    onDismiss: () -> Unit,
    onStartPrivateChat: (DirectoryEntry) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAmharic) "ተማሪ ይምረጡ (የግል ቻት)" else "Select Classmate") },
        text = {
            if (peers.isEmpty()) {
                Text(if (isAmharic) "ሌሎች የተመዘገቡ ተማሪዎች ገና አልታዩም።" else "No other students listed yet.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    peers.take(10).forEach { peer ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartPrivateChat(peer) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(peer.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (isAmharic) "${peer.grade}ኛ ክፍል" else "Grade ${peer.grade}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isAmharic) "ዝጋ" else "Close") }
        }
    )
}
