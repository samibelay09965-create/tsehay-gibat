package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DataState
import com.example.data.StudySchedule
import com.example.data.Textbook
import com.example.data.UserProfile
import com.example.data.buildStudyReminderMessage
import com.example.data.formatTime
import com.example.data.local.DownloadedBookEntity
import com.example.ui.theme.ForestTealDark
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.SunsetGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    allTextbooks: List<Textbook>,
    downloadedBooks: List<DownloadedBookEntity>,
    schedulesState: DataState<List<StudySchedule>>,
    previewAlarmText: String?,
    onDismissAlarmBanner: () -> Unit,
    onDownloadBook: (Textbook) -> Unit,
    onRemoveOfflineBook: (String, String) -> Unit,
    onAddSchedule: (subject: String, hour: Int, minute: Int, endHour: Int, endMinute: Int, notes: String) -> Unit,
    onToggleSchedule: (StudySchedule, Boolean) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onPreviewAlarm: (String) -> Unit,
    onAskAiAboutTopic: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAmharic = profile.preferredLanguage != "en"
    var showOnlyMyGrade by remember { mutableStateOf(true) }
    var activeBookForReader by remember { mutableStateOf<Textbook?>(null) }
    var showAddScheduleDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        showAddScheduleDialog = true
    }

    val downloadedIds = remember(downloadedBooks) { downloadedBooks.map { it.bookId }.toSet() }
    val filteredBooks = remember(allTextbooks, profile.grade, showOnlyMyGrade) {
        if (showOnlyMyGrade) {
            val gradeMatches = allTextbooks.filter { it.grade == profile.grade }
            if (gradeMatches.isNotEmpty()) gradeMatches else allTextbooks
        } else {
            allTextbooks
        }
    }

    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_school_hero) else null

    // Built-in offline textbook reader overlay
    activeBookForReader?.let { book ->
        val localCopy = downloadedBooks.firstOrNull { it.bookId == book.id }
        val textToRead = localCopy?.contentBody?.ifBlank { book.contentSummary } ?: book.contentSummary
        BookReaderScreen(
            book = book,
            contentBody = textToRead,
            isOfflineSaved = localCopy != null,
            isAmharic = isAmharic,
            onBack = { activeBookForReader = null },
            onAskAi = { topic ->
                activeBookForReader = null
                onAskAiAboutTopic(topic)
            },
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Study Alarm Banner
        item {
            AnimatedVisibility(visible = previewAlarmText != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.5.dp, SunsetAmber),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SunsetAmber,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAmharic) "የጥናት ማንቂያ ደርሷል!" else "Study Alarm Active!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Text(
                                text = previewAlarmText.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        IconButton(onClick = onDismissAlarmBanner) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss")
                        }
                    }
                }
            }
        }

        // School Introduction Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_school_hero,
                    contentDescription = "ፀሐይ ግባት አንደኛ ደረጃ ትምህርት ቤት",
                    placeholder = previewHero,
                    error = previewHero,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ForestTealDark.copy(alpha = 0.15f),
                                    ForestTealDark.copy(alpha = 0.85f),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Surface(
                        color = SunsetGold.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.School,
                                contentDescription = null,
                                tint = ForestTealDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAmharic) "${profile.grade}ኛ ክፍል • ፀሐይ ግባት" else "Grade ${profile.grade} • Tsehay Gibat",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestTealDark,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAmharic) "ሰላም፣ ${profile.fullName.substringBefore(' ')}!"
                        else "Welcome, ${profile.fullName.substringBefore(' ')}!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isAmharic) "ፀሐይ ግባት አንደኛ ደረጃ ትምህርት ቤት — የእውቀት እና የስነ-ምግባር ማዕከል"
                        else "Tsehay Gibat Primary School — Excellence, Curiosity & Values",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }

        // Security nudge if 2FA is off
        if (!profile.twoFactorEnabled) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenNotifications)
                        .testTag("security_nudge_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isAmharic) "2FA አልበራም — መለያዎን ለመጠበቅ ማስታወቂያ ወይም ፕሮፋይል ይመልከቱ።"
                            else "2FA is off — check Notifications or Profile to secure your account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Section: Free Offline Textbooks
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isAmharic) "ነፃ መጽሐፍት (ኦፍላይን)" else "Free Textbooks (Offline)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isAmharic) "በመተግበሪያው ውስጥ ብቻ ይቀመጣሉ — ወደ ስልክዎ አይወጡም"
                            else "Saved privately inside the app for offline reading",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SuccessGreenContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${downloadedBooks.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = showOnlyMyGrade,
                        onClick = { showOnlyMyGrade = true },
                        label = { Text(if (isAmharic) "${profile.grade}ኛ ክፍል" else "Grade ${profile.grade}") },
                        modifier = Modifier.testTag("filter_my_grade_chip")
                    )
                    FilterChip(
                        selected = !showOnlyMyGrade,
                        onClick = { showOnlyMyGrade = false },
                        label = { Text(if (isAmharic) "ሁሉም መጽሐፍት (${allTextbooks.size})" else "All Books (${allTextbooks.size})") },
                        modifier = Modifier.testTag("filter_all_grades_chip")
                    )
                }
            }
        }

        items(filteredBooks, key = { it.id }) { book ->
            val isDownloaded = downloadedIds.contains(book.id)
            TextbookCard(
                book = book,
                isDownloaded = isDownloaded,
                isAmharic = isAmharic,
                onDownload = { onDownloadBook(book) },
                onRead = { activeBookForReader = book },
                onRemove = { onRemoveOfflineBook(book.id, book.title) },
            )
        }

        // Section: Study Schedule & Gender-Aware Alarm
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAmharic) "የጥናት ፕሮግራም እና ማንቂያ" else "Study Schedule & Alarms",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isAmharic) "ሰዓቱ ሲደርስ በራስ-ሰር ይጠራዎታል"
                        else "Automatic reminders tailored for you",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            showAddScheduleDialog = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("add_study_schedule_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isAmharic) "ጨምር" else "Add")
                }
            }
        }

        when (schedulesState) {
            is DataState.Loading -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAmharic) "የጥናት ፕሮግራሞችን በመጫን ላይ..." else "Loading study schedules...",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }
            is DataState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = schedulesState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is DataState.Success -> {
                if (schedulesState.data.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Filled.Alarm,
                                    contentDescription = null,
                                    tint = SunsetAmber,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isAmharic) "እስካሁን የጥናት ፕሮግራም አልጨመሩም"
                                    else "No study schedules yet",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = buildStudyReminderMessage(profile.gender, if (isAmharic) "አማርኛ" else "Amharic", isAmharic),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(schedulesState.data, key = { it.id }) { schedule ->
                        StudyScheduleCard(
                            schedule = schedule,
                            isAmharic = isAmharic,
                            onToggle = { enabled -> onToggleSchedule(schedule, enabled) },
                            onDelete = { onDeleteSchedule(schedule.id) },
                            onPreview = { onPreviewAlarm(schedule.subject) },
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showAddScheduleDialog) {
        AddStudyScheduleDialog(
            gender = profile.gender,
            isAmharic = isAmharic,
            onDismiss = { showAddScheduleDialog = false },
            onSave = { subject, startH, startM, endH, endM, notes ->
                onAddSchedule(subject, startH, startM, endH, endM, notes)
                showAddScheduleDialog = false
            }
        )
    }
}

@Composable
private fun TextbookCard(
    book: Textbook,
    isDownloaded: Boolean,
    isAmharic: Boolean,
    onDownload: () -> Unit,
    onRead: () -> Unit,
    onRemove: () -> Unit,
) {
    val spineColor = remember(book.accentColorHex) {
        try {
            Color(android.graphics.Color.parseColor(book.accentColorHex))
        } catch (_: Exception) {
            Color(0xFF1B3E37)
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRead)
            .testTag("textbook_card_${book.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book spine accent bar
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(110.dp)
                    .background(spineColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isDownloaded) {
                        Surface(
                            color = SuccessGreenContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.OfflinePin,
                                    contentDescription = "Offline ready",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (isAmharic) "ኦፍላይን" else "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = book.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${book.chapterCount} ${if (isAmharic) "ምዕራፎች" else "ch"} • ${"%.1f".format(book.fileSizeKb / 1024.0)} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    if (isDownloaded) {
                        IconButton(onClick = onRemove) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Remove offline copy",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        FilledTonalButton(
                            onClick = onRead,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("read_book_${book.id}")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAmharic) "አንብብ" else "Read")
                        }
                    } else {
                        Button(
                            onClick = onDownload,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = spineColor),
                            modifier = Modifier.testTag("download_book_${book.id}")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAmharic) "አውርድ" else "Save")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyScheduleCard(
    schedule: StudySchedule,
    isAmharic: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onPreview: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (schedule.enabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = if (schedule.enabled) SunsetAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = schedule.subject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${schedule.startTime} – ${schedule.endTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                if (schedule.notes.isNotBlank()) {
                    Text(
                        text = schedule.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onPreview) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = if (isAmharic) "ማንቂያ ሞክር" else "Test alarm",
                    tint = SunsetAmber
                )
            }
            Switch(
                checked = schedule.enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("toggle_schedule_${schedule.id}")
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Delete schedule",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddStudyScheduleDialog(
    gender: String,
    isAmharic: Boolean,
    onDismiss: () -> Unit,
    onSave: (subject: String, startH: Int, startM: Int, endH: Int, endM: Int, notes: String) -> Unit,
) {
    val quickSubjects = if (isAmharic) listOf("አማርኛ", "English", "ሒሳብ", "ሳይንስ", "ማህበራዊ ጥናት", "ዜግነት")
    else listOf("Amharic", "English", "Mathematics", "Science", "Social Studies", "Civics")

    var subject by remember { mutableStateOf(quickSubjects.first()) }
    var startHour by remember { mutableIntStateOf(16) }
    var startMinute by remember { mutableIntStateOf(0) }
    var durationHours by remember { mutableIntStateOf(1) }
    var notes by remember { mutableStateOf("") }

    val endHour = (startHour + durationHours) % 24
    val preview = buildStudyReminderMessage(gender, subject.ifBlank { quickSubjects.first() }, isAmharic)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isAmharic) "አዲስ የጥናት ፕሮግራም" else "New Study Schedule")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickSubjects.forEach { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(s) },
                        )
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(if (isAmharic) "የትምህርት ዓይነት" else "Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("schedule_subject_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isAmharic) "መጀመሪያ ሰዓት" else "Start Time", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { startHour = (startHour + 23) % 24 }) { Text("−") }
                        Text(formatTime(startHour, startMinute), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { startHour = (startHour + 1) % 24 }) { Text("+") }
                        TextButton(onClick = { startMinute = (startMinute + 15) % 60 }) { Text("+15m") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isAmharic) "ቆይታ" else "Duration", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 3).forEach { hrs ->
                            FilterChip(
                                selected = durationHours == hrs,
                                onClick = { durationHours = hrs },
                                label = { Text("${hrs}h") }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isAmharic) "ማስታወሻ (አማራጭ)" else "Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isAmharic) "የማንቂያ መልዕክት ናሙና፡" else "Alarm Message Preview:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subject.isNotBlank()) {
                        onSave(subject.trim(), startHour, startMinute, endHour, startMinute, notes.trim())
                    }
                },
                modifier = Modifier.testTag("save_schedule_button")
            ) {
                Text(if (isAmharic) "ማንቂያ አስቀምጥ" else "Set Alarm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAmharic) "ተወው" else "Cancel")
            }
        }
    )
}

@Composable
private fun BookReaderScreen(
    book: Textbook,
    contentBody: String,
    isOfflineSaved: Boolean,
    isAmharic: Boolean,
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val sections = remember(contentBody) {
        contentBody.split("## ")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isOfflineSaved) {
                            if (isAmharic) "ኦፍላይን ከመተግበሪያው ውስጥ እየተነበበ ነው" else "Reading offline inside app"
                        } else {
                            if (isAmharic) "ቅድመ-ዕይታ — ለኦፍላይን አውርድ" else "Preview — Save for offline"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOfflineSaved) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = {
                        onAskAi(
                            if (isAmharic) "ከ«${book.title}» መጽሐፍ ውስጥ ዋናውን ሀሳብ በቀላሉ አብራራልኝ።"
                            else "Please explain the main concepts from ${book.title}."
                        )
                    },
                    modifier = Modifier.testTag("reader_ask_ai_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI")
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (sections.isEmpty()) {
                Text(text = contentBody, style = MaterialTheme.typography.bodyLarge)
            } else {
                sections.forEach { section ->
                    val lines = section.lines()
                    val heading = lines.firstOrNull().orEmpty()
                    val body = lines.drop(1).joinToString("\n").trim()
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = heading,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (body.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(
                                onClick = {
                                    onAskAi(
                                        if (isAmharic) "«${book.title}» ውስጥ ያለውን «$heading» በቀላሉ አስረዳኝ።"
                                        else "Explain '$heading' from ${book.title} step-by-step."
                                    )
                                }
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isAmharic) "ስለዚህ ምዕራፍ AI ጠይቅ" else "Ask AI about this chapter")
                            }
                        }
                    }
                }
            }
        }
    }
}
