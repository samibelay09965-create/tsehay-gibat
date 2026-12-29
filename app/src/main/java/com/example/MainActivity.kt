package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appcheck.configureAppCheck
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutUser
import com.example.data.AiTutorRepository
import com.example.data.DataState
import com.example.data.MainTab
import com.example.data.SchoolRepository
import com.example.data.local.LocalBookDatabase
import com.example.ui.TsehayViewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AskAiScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.TsehayGibatTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            TsehayGibatTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    TsehayGibatApp()
                }
            }
        }
    }
}

@Composable
private fun TsehayGibatApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var checkedAutoSignIn by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (!checkedAutoSignIn) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    checkedAutoSignIn = true
                },
                onUnauthenticated = {
                    checkedAutoSignIn = true
                },
                scope = scope
            )
        }
    }

    if (currentUser == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val user = currentUser!!
        key(user.uid) {
            AuthenticatedShell(
                uid = user.uid,
                googleDisplayName = user.displayName.orEmpty(),
                googleEmail = user.email.orEmpty(),
                onSignOut = {
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    uid: String,
    googleDisplayName: String,
    googleEmail: String,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: TsehayViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                TsehayViewModel(
                    appContext = context.applicationContext,
                    repository = SchoolRepository(context.applicationContext),
                    downloadedBookDao = LocalBookDatabase.getInstance(context.applicationContext).downloadedBookDao(),
                    aiTutorRepository = AiTutorRepository(),
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val allTextbooks by viewModel.allTextbooks.collectAsStateWithLifecycle()
    val downloadedBooks by viewModel.downloadedBooks.collectAsStateWithLifecycle()
    val schedulesState by viewModel.schedulesState.collectAsStateWithLifecycle()
    val activitiesState by viewModel.activitiesState.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val myReports by viewModel.myReports.collectAsStateWithLifecycle()
    val peerDirectory by viewModel.peerDirectory.collectAsStateWithLifecycle()
    val chatRooms by viewModel.chatRooms.collectAsStateWithLifecycle()
    val activeChatRoom by viewModel.activeChatRoom.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiBusy by viewModel.aiBusy.collectAsStateWithLifecycle()
    val isSaving by viewModel.saving.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val previewAlarmText by viewModel.previewAlarmText.collectAsStateWithLifecycle()

    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val adminRooms by viewModel.adminRooms.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var showAdminScreen by remember { mutableStateOf(false) }
    var prefilledAiPrompt by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    when (val state = profileState) {
        is DataState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is DataState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = state.message, color = MaterialTheme.colorScheme.error)
            }
        }
        is DataState.Success -> {
            val profile = state.data
            if (profile == null || !profile.onboardingComplete) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    OnboardingScreen(
                        initialName = profile?.fullName?.ifBlank { googleDisplayName } ?: googleDisplayName,
                        initialEmail = googleEmail.ifBlank { profile?.email.orEmpty() },
                        isSaving = isSaving,
                        onComplete = { fullName, phone, level, grade, gender, age, lang ->
                            viewModel.saveProfile(
                                fullName = fullName,
                                phone = phone,
                                educationLevel = level,
                                grade = grade,
                                gender = gender,
                                age = age,
                                twoFactorEnabled = profile?.twoFactorEnabled ?: false,
                                preferredLanguage = lang,
                                onboardingComplete = true,
                                isExisting = profile != null,
                            )
                        }
                    )
                }
            } else {
                val isAmharic = profile.preferredLanguage != "en"
                val isAdmin = viewModel.isBootstrapAdmin || profile.role == "admin"

                if (showAdminScreen && isAdmin) {
                    LaunchedEffect(Unit) { viewModel.startAdminStreams() }
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { innerPadding ->
                        AdminScreen(
                            adminName = profile.fullName,
                            isAmharic = isAmharic,
                            users = adminUsers,
                            textbooks = allTextbooks,
                            reports = adminReports,
                            chatRooms = adminRooms,
                            isSaving = isSaving,
                            onBack = { showAdminScreen = false },
                            onPublishTextbook = { t, s, l, g, d, c, ch, kb, hex ->
                                viewModel.publishTextbookAdmin(t, s, l, g, d, c, ch, kb, hex, isAmharic)
                            },
                            onDeleteTextbook = { viewModel.deleteTextbookAdmin(it) },
                            onPostAnnouncement = { t, b, cat, author ->
                                viewModel.postAnnouncementAdmin(t, b, cat, author, isAmharic)
                            },
                            onResolveReport = { id, status, note ->
                                viewModel.resolveReportAdmin(id, status, note)
                            },
                            onDeleteRoom = { viewModel.deleteChatRoomAdmin(it) },
                            onOpenRoomForModeration = { room ->
                                showAdminScreen = false
                                currentTab = MainTab.NOTIFICATIONS
                                viewModel.openChatRoom(room)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar {
                                        MainTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { currentTab = tab },
                                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.labelEn) },
                                                label = { Text(if (isAmharic) tab.labelAm else tab.labelEn) },
                                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail {
                                        MainTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { currentTab = tab },
                                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.labelEn) },
                                                label = { Text(if (isAmharic) tab.labelAm else tab.labelEn) },
                                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    when (currentTab) {
                                        MainTab.HOME -> HomeScreen(
                                            profile = profile,
                                            allTextbooks = allTextbooks,
                                            downloadedBooks = downloadedBooks,
                                            schedulesState = schedulesState,
                                            previewAlarmText = previewAlarmText,
                                            onDismissAlarmBanner = { viewModel.dismissAlarmBanner() },
                                            onDownloadBook = { viewModel.downloadBookForOffline(it, isAmharic) },
                                            onRemoveOfflineBook = { id, title -> viewModel.removeOfflineBook(id, title, isAmharic) },
                                            onAddSchedule = { subject, sh, sm, eh, em, notes ->
                                                viewModel.addStudySchedule(subject, sh, sm, eh, em, notes, profile.gender, isAmharic)
                                            },
                                            onToggleSchedule = { sched, enabled ->
                                                viewModel.toggleStudySchedule(sched, enabled, profile.gender, isAmharic)
                                            },
                                            onDeleteSchedule = { viewModel.deleteStudySchedule(it) },
                                            onPreviewAlarm = { subject ->
                                                viewModel.triggerStudyAlarmPreview(subject, profile.gender, isAmharic)
                                            },
                                            onAskAiAboutTopic = { prompt ->
                                                prefilledAiPrompt = prompt
                                                currentTab = MainTab.ASK
                                            },
                                            onOpenNotifications = { currentTab = MainTab.NOTIFICATIONS }
                                        )

                                        MainTab.NOTIFICATIONS -> NotificationsScreen(
                                            profile = profile,
                                            announcements = announcements,
                                            chatRooms = chatRooms,
                                            peerDirectory = peerDirectory,
                                            myReports = myReports,
                                            activeRoom = activeChatRoom,
                                            activeMessages = activeMessages,
                                            isSaving = isSaving,
                                            onOpenSecurityProfile = { currentTab = MainTab.PROFILE },
                                            onOpenRoom = { viewModel.openChatRoom(it) },
                                            onCloseRoom = { viewModel.closeChatRoom() },
                                            onCreateRoom = { name, type, desc, otherUid ->
                                                viewModel.createChatRoom(name, type, desc, profile.fullName, otherUid, isAmharic)
                                            },
                                            onSendMessage = { room, text ->
                                                viewModel.sendChatMessage(room, profile.fullName, text)
                                            },
                                            onSubmitReport = { cat, subj, msg ->
                                                viewModel.submitReport(profile.fullName, cat, subj, msg, isAmharic)
                                            }
                                        )

                                        MainTab.ASK -> AskAiScreen(
                                            profile = profile,
                                            messages = aiMessages,
                                            isBusy = aiBusy,
                                            prefilledPrompt = prefilledAiPrompt,
                                            onClearPrefilledPrompt = { prefilledAiPrompt = null },
                                            onAsk = { q, bmp ->
                                                viewModel.askAiTutor(q, bmp, profile.grade, isAmharic)
                                            },
                                            onClearConversation = { viewModel.clearAiConversation() }
                                        )

                                        MainTab.PROFILE -> ProfileScreen(
                                            profile = profile,
                                            isAdmin = isAdmin,
                                            activitiesState = activitiesState,
                                            isSaving = isSaving,
                                            onSaveProfile = { name, phone, level, grade, gender, age, lang ->
                                                viewModel.saveProfile(
                                                    fullName = name,
                                                    phone = phone,
                                                    educationLevel = level,
                                                    grade = grade,
                                                    gender = gender,
                                                    age = age,
                                                    twoFactorEnabled = profile.twoFactorEnabled,
                                                    preferredLanguage = lang,
                                                    onboardingComplete = true,
                                                    isExisting = true,
                                                )
                                            },
                                            onToggleTwoFactor = { viewModel.toggleTwoFactor(it, isAmharic) },
                                            onOpenAdminConsole = { showAdminScreen = true },
                                            onSignOut = onSignOut
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.NOTIFICATIONS -> if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
    MainTab.ASK -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
