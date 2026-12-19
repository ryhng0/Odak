package com.example

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Mood
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.OdakRepository
import com.example.model.StudyDateUtils
import com.example.model.StudyGoal
import com.example.model.StudySession
import com.example.model.TimerMode
import com.example.model.UiState
import com.example.notifications.NotificationPrefs
import com.example.notifications.OdakNotificationManager
import com.example.ui.OdakViewModel
import com.example.ui.components.GoalEditorSheet
import com.example.ui.components.ManualSessionSheet
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.SettingsSheet
import com.example.ui.components.SkiingStudyOverlay
import com.example.ui.components.ThemePickerSheet
import com.example.ui.components.TimerDurationSheet
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.OdakStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.ColoringStudioSheet
import com.example.ui.screens.DailyQuoteSplashScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.OdakTheme
import com.example.ui.theme.OdakThemePreset
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

enum class OdakDestination(
    val route: String,
    val labelTr: String,
    val titleTr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FOCUS("focus", "Odak", "Odak", Icons.Rounded.Timer, Icons.Outlined.Timer),
    GOALS("goals", "Hedefler", "Hedefler", Icons.Rounded.Flag, Icons.Outlined.Flag),
    JOURNAL("journal", "Günlük", "Günlük", Icons.Rounded.Mood, Icons.Outlined.Mood),
    PROGRESS("progress", "Gelişim", "Takvim & Grafikler", Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph),
    MUSIC("music", "Müzik", "Çalışma Sesleri", Icons.Rounded.MusicNote, Icons.Outlined.MusicNote);

    fun label(s: OdakStrings): String = when (this) {
        FOCUS -> s.navFocus
        GOALS -> s.navGoals
        JOURNAL -> s.navJournal
        PROGRESS -> s.navProgress
        MUSIC -> s.navMusic
    }

    fun title(s: OdakStrings): String = when (this) {
        FOCUS -> s.titleFocus
        GOALS -> s.titleGoals
        JOURNAL -> s.titleJournal
        PROGRESS -> s.titleProgress
        MUSIC -> s.titleMusic
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OdakRoot()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun OdakRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("odak_prefs", Context.MODE_PRIVATE) }
    var selectedTheme by remember {
        mutableStateOf(OdakThemePreset.fromRaw(prefs.getString("theme_preset", null)))
    }
    fun updateTheme(preset: OdakThemePreset) {
        selectedTheme = preset
        prefs.edit().putString("theme_preset", preset.name).apply()
    }
    var selectedLanguage by remember {
        mutableStateOf(AppLanguage.fromRaw(prefs.getString("app_language", null)))
    }
    fun updateLanguage(language: AppLanguage) {
        selectedLanguage = language
        prefs.edit().putString("app_language", language.name).apply()
    }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    var showQuoteSplash by rememberSaveable { mutableStateOf(true) }

    CompositionLocalProvider(LocalAppStrings provides stringsFor(selectedLanguage)) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (user == null) {
                OdakTheme(darkTheme = false, preset = selectedTheme) {
                    AuthScreen(onAuthSuccess = {})
                }
            } else {
                key(user.uid) {
                    OdakAuthenticatedShell(
                        currentUserId = user.uid,
                        userEmail = user.email,
                        userName = user.displayName,
                        selectedTheme = selectedTheme,
                        selectedLanguage = selectedLanguage,
                        onSelectTheme = ::updateTheme,
                        onSelectLanguage = ::updateLanguage
                    )
                }
            }

            AnimatedVisibility(
                visible = showQuoteSplash,
                enter = fadeIn(animationSpec = tween(250)),
                exit = fadeOut(animationSpec = tween(350))
            ) {
                OdakTheme(darkTheme = false, preset = selectedTheme) {
                    DailyQuoteSplashScreen(
                        onSkip = { showQuoteSplash = false }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OdakAuthenticatedShell(
    currentUserId: String,
    userEmail: String?,
    userName: String?,
    selectedTheme: OdakThemePreset,
    selectedLanguage: AppLanguage,
    onSelectTheme: (OdakThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: OdakViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                OdakViewModel(OdakRepository(db), currentUserId, app.applicationContext)
            }
        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncTimerFromClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
    val journalState by viewModel.journalState.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: OdakDestination.FOCUS.route
    val activeDest = OdakDestination.entries.firstOrNull { it.route == currentRoute } ?: OdakDestination.FOCUS

    val snackbarHostState = remember { SnackbarHostState() }

    var showSettings by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showColoring by remember { mutableStateOf(false) }
    var showDurationSheet by remember { mutableStateOf(false) }
    var showSkiingOverlay by remember { mutableStateOf(false) }
    var wasFocusRunning by remember { mutableStateOf(false) }
    val s = LocalAppStrings.current

    val isFocusRunningNow = timerState.isRunning && timerState.mode == TimerMode.FOCUS
    LaunchedEffect(isFocusRunningNow) {
        if (isFocusRunningNow && !wasFocusRunning) {
            showSkiingOverlay = true
        } else if (!isFocusRunningNow) {
            showSkiingOverlay = false
        }
        wasFocusRunning = isFocusRunningNow
    }

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<StudyGoal?>(null) }
    var goalInitialDueDate by remember { mutableStateOf<String?>(null) }

    var showManualSessionSheet by remember { mutableStateOf(false) }
    var manualSessionDateKey by remember { mutableStateOf(StudyDateUtils.todayKey()) }
    var editingSession by remember { mutableStateOf<StudySession?>(null) }

    var notificationPrefs by remember(context) {
        mutableStateOf(OdakNotificationManager.loadPrefs(context))
    }

    // Keep cached agenda summary and daily alarms synced with goals & language changes
    LaunchedEffect(goalsState, selectedLanguage, notificationPrefs) {
        val goals = (goalsState as? UiState.Success)?.data
        if (goals != null) {
            OdakNotificationManager.cacheAgendaSummary(context, goals)
        }
        OdakNotificationManager.rescheduleAll(context, notificationPrefs)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.vibrationEvents.collect {
            if (OdakNotificationManager.loadPrefs(context).vibrationEnabled) {
                triggerGentleVibration(context)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.timerCompletedEvents.collect { event ->
            OdakNotificationManager.sendTimerNotification(
                context = context,
                isFocusComplete = event.isFocusComplete,
                elapsedMinutes = event.elapsedMinutes
            )
        }
    }

    fun navigateTo(dest: OdakDestination) {
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    OdakTheme(darkTheme = settings.darkMode, preset = selectedTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = activeDest.title(s),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { showColoring = true },
                                modifier = Modifier.testTag("top_coloring_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Brush,
                                    contentDescription = s.titleColoring
                                )
                            }
                            IconButton(
                                onClick = { showThemePicker = true },
                                modifier = Modifier.testTag("theme_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = s.themePickerTitle
                                )
                            }
                            IconButton(
                                onClick = { showSettings = true },
                                modifier = Modifier.testTag("settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = s.settingsTitle
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (activeDest != OdakDestination.MUSIC) {
                                MiniAudioPlayerBar(
                                    audioState = audioState,
                                    onTogglePause = { viewModel.toggleAudioPause() },
                                    onStop = { viewModel.stopAllAudio() },
                                    onOpenMusic = { navigateTo(OdakDestination.MUSIC) }
                                )
                            }
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                OdakDestination.entries.forEach { dest ->
                                    val selected = activeDest == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label(s)
                                            )
                                        },
                                        label = { Text(dest.label(s), maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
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
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Spacer(Modifier.weight(1f))
                            OdakDestination.entries.forEach { dest ->
                                val selected = activeDest == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label(s)
                                        )
                                    },
                                    label = { Text(dest.label(s)) },
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = OdakDestination.FOCUS.route,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(OdakDestination.FOCUS.route) {
                                val sessions = (sessionsState as? UiState.Success)?.data ?: emptyList()
                                val goals = (goalsState as? UiState.Success)?.data ?: emptyList()
                                FocusScreen(
                                    timerState = timerState,
                                    settings = settings,
                                    sessions = sessions,
                                    goals = goals,
                                    audioState = audioState,
                                    onSelectMode = viewModel::selectTimerMode,
                                    onToggleTimer = viewModel::toggleTimer,
                                    onResetTimer = viewModel::resetTimer,
                                    onSkipMode = viewModel::skipToNextMode,
                                    onSelectSubject = viewModel::selectSubject,
                                    onOpenGoals = { navigateTo(OdakDestination.GOALS) },
                                    onOpenMusic = { navigateTo(OdakDestination.MUSIC) },
                                    onOpenManualLog = {
                                        editingSession = null
                                        manualSessionDateKey = StudyDateUtils.todayKey()
                                        showManualSessionSheet = true
                                    },
                                    onOpenColoring = { showColoring = true },
                                    onEditDurations = { showDurationSheet = true },
                                    onShowSkiers = { showSkiingOverlay = true }
                                )
                            }

                            composable(OdakDestination.GOALS.route) {
                                GoalsScreen(
                                    goalsState = goalsState,
                                    onAddGoalClick = {
                                        editingGoal = null
                                        goalInitialDueDate = null
                                        showGoalSheet = true
                                    },
                                    onAddGoalWithDate = { dateKey ->
                                        editingGoal = null
                                        goalInitialDueDate = dateKey
                                        showGoalSheet = true
                                    },
                                    onEditGoal = { goal ->
                                        editingGoal = goal
                                        goalInitialDueDate = null
                                        showGoalSheet = true
                                    },
                                    onStepGoalProgress = viewModel::stepGoalProgress,
                                    onToggleGoalCompleted = viewModel::toggleGoalCompleted,
                                    onDeleteGoal = viewModel::deleteGoal
                                )
                            }

                            composable(OdakDestination.JOURNAL.route) {
                                JournalScreen(
                                    journalState = journalState,
                                    onSaveJournal = viewModel::saveJournalEntry,
                                    onDeleteJournal = viewModel::deleteJournalEntry
                                )
                            }

                            composable(OdakDestination.PROGRESS.route) {
                                ProgressScreen(
                                    sessionsState = sessionsState,
                                    settings = settings,
                                    onAddManualSession = { dateKey ->
                                        editingSession = null
                                        manualSessionDateKey = dateKey
                                        showManualSessionSheet = true
                                    },
                                    onEditSession = { session ->
                                        editingSession = session
                                        manualSessionDateKey = session.dateKey
                                        showManualSessionSheet = true
                                    },
                                    onDeleteSession = { session ->
                                        viewModel.deleteSession(session.id)
                                    },
                                    onOpenFocus = { navigateTo(OdakDestination.FOCUS) },
                                    onAddTodaySession = {
                                        editingSession = null
                                        manualSessionDateKey = StudyDateUtils.todayKey()
                                        showManualSessionSheet = true
                                    }
                                )
                            }

                            composable(OdakDestination.MUSIC.route) {
                                MusicScreen(
                                    audioState = audioState,
                                    onToggleTrack = viewModel::toggleTrack,
                                    onTrackVolumeChange = viewModel::setTrackVolume,
                                    onApplyPreset = viewModel::applyMusicPreset,
                                    onTogglePause = viewModel::toggleAudioPause,
                                    onStopAll = viewModel::stopAllAudio,
                                    onMasterVolumeChange = viewModel::setMasterVolume,
                                    onSetSleepTimer = viewModel::setSleepTimer
                                )
                            }
                        }

                        if (useRail && activeDest != OdakDestination.MUSIC) {
                            MiniAudioPlayerBar(
                                audioState = audioState,
                                onTogglePause = { viewModel.toggleAudioPause() },
                                onStop = { viewModel.stopAllAudio() },
                                onOpenMusic = { navigateTo(OdakDestination.MUSIC) }
                            )
                        }
                    }
                }
            }

            if (showColoring) {
                ColoringStudioSheet(
                    onDismiss = { showColoring = false }
                )
            }

            if (showThemePicker) {
                ThemePickerSheet(
                    selectedTheme = selectedTheme,
                    selectedLanguage = selectedLanguage,
                    darkMode = settings.darkMode,
                    onSelectTheme = onSelectTheme,
                    onSelectLanguage = onSelectLanguage,
                    onToggleDarkMode = { dark ->
                        viewModel.saveSettings(
                            focusMinutes = settings.focusMinutes.toInt(),
                            shortBreakMinutes = settings.shortBreakMinutes.toInt(),
                            longBreakMinutes = settings.longBreakMinutes.toInt(),
                            dailyGoalMinutes = settings.dailyGoalMinutes.toInt(),
                            darkMode = dark
                        )
                    },
                    onDismiss = { showThemePicker = false }
                )
            }

            if (showDurationSheet) {
                TimerDurationSheet(
                    settings = settings,
                    onDismiss = { showDurationSheet = false },
                    onSave = { focus, shortB, longB, goal ->
                        viewModel.saveSettings(focus, shortB, longB, goal, settings.darkMode)
                        showDurationSheet = false
                    }
                )
            }

            if (showGoalSheet) {
                GoalEditorSheet(
                    editingGoal = editingGoal,
                    initialDueDateKey = goalInitialDueDate,
                    onDismiss = {
                        showGoalSheet = false
                        editingGoal = null
                        goalInitialDueDate = null
                    },
                    onSave = { title, category, period, target, current, unit, dueDate ->
                        val existing = editingGoal
                        if (existing == null) {
                            viewModel.addGoal(title, category, period, target, unit, dueDate)
                        } else {
                            viewModel.updateGoal(existing.id, title, category, period, target, current, unit, dueDate)
                        }
                        showGoalSheet = false
                        editingGoal = null
                        goalInitialDueDate = null
                    }
                )
            }

            if (showManualSessionSheet) {
                ManualSessionSheet(
                    dateKey = manualSessionDateKey,
                    editingSession = editingSession,
                    onDismiss = {
                        showManualSessionSheet = false
                        editingSession = null
                    },
                    onSave = { subject, duration, hour, note ->
                        val current = editingSession
                        if (current == null) {
                            viewModel.logManualSession(subject, duration, manualSessionDateKey, hour, note)
                        } else {
                            viewModel.updateSession(current.id, subject, duration, note)
                        }
                        showManualSessionSheet = false
                        editingSession = null
                    }
                )
            }

            if (showSettings) {
                SettingsSheet(
                    userEmail = userEmail,
                    userName = userName,
                    settings = settings,
                    notificationPrefs = notificationPrefs,
                    selectedTheme = selectedTheme,
                    selectedLanguage = selectedLanguage,
                    onSelectTheme = onSelectTheme,
                    onSelectLanguage = onSelectLanguage,
                    onNotificationPrefsChange = { updated ->
                        notificationPrefs = updated
                        OdakNotificationManager.savePrefs(context, updated)
                        OdakNotificationManager.rescheduleAll(context, updated)
                    },
                    onTestNotification = {
                        val sent = OdakNotificationManager.sendTestNotification(context)
                        val msg = if (sent) {
                            if (selectedLanguage == AppLanguage.TR) "Test bildirimi gönderildi."
                            else "Test notification sent."
                        } else {
                            if (selectedLanguage == AppLanguage.TR) "Bildirim izni verilmedi."
                            else "Notification permission denied."
                        }
                        snackbarHostState.currentSnackbarData?.dismiss()
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    onDismiss = { showSettings = false },
                    onSave = { focus, shortB, longB, goal, dark ->
                        OdakNotificationManager.savePrefs(context, notificationPrefs)
                        OdakNotificationManager.rescheduleAll(context, notificationPrefs)
                        viewModel.saveSettings(focus, shortB, longB, goal, dark)
                        showSettings = false
                    },
                    onSignOut = {
                        showSettings = false
                        viewModel.prepareSignOut()
                        signOutUser(credentialManager, scope)
                    }
                )
            }

            SkiingStudyOverlay(
                visible = showSkiingOverlay && !showSettings && !showColoring && !showThemePicker && !showDurationSheet && !showGoalSheet && !showManualSessionSheet,
                formattedTime = timerState.formattedTime,
                subject = timerState.selectedSubject,
                onDismiss = { showSkiingOverlay = false }
            )
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerGentleVibration(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(220L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(220L)
        }
    } catch (_: Exception) {
    }
}
