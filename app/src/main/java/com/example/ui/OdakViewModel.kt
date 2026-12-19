package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.data.OdakRepository
import com.example.model.DailyJournalEntry
import com.example.model.GoalCategory
import com.example.model.GoalPeriod
import com.example.model.JournalMood
import com.example.model.MusicPreset
import com.example.model.StudyDateUtils
import com.example.model.StudyGoal
import com.example.model.StudySession
import com.example.model.StudyTask
import com.example.model.TaskPriority
import com.example.model.TimerMode
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.notifications.SavedTimerState
import com.example.notifications.TimerBackgroundManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class TimerUiState(
    val mode: TimerMode = TimerMode.FOCUS,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedRoundsToday: Int = 0,
    val selectedSubject: String = "",
    val linkedTaskId: String? = null,
    val linkedTaskTitle: String? = null
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f
        else (totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()

    val formattedTime: String
        get() {
            val mins = (remainingSeconds / 60).coerceAtLeast(0)
            val secs = (remainingSeconds % 60).coerceAtLeast(0)
            return "%02d:%02d".format(mins, secs)
        }
}

data class AudioUiState(
    val trackLevels: Map<String, Float> = emptyMap(),
    val isPaused: Boolean = false,
    val masterVolume: Float = 0.85f,
    val sleepTimerMinutes: Int? = null,
    val sleepRemainingSeconds: Int? = null,
    val activePresetId: String? = null
) {
    val activeTrackCount: Int get() = trackLevels.count { it.value > 0.01f }
    val isPlaying: Boolean get() = activeTrackCount > 0 && !isPaused
}

class OdakViewModel(
    private val repository: OdakRepository,
    val currentUserId: String,
    private val appContext: Context? = null
) : ViewModel() {

    private val audioEngine = AmbientAudioEngine()
    private var timerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var activeEndEpochMs: Long = 0L
    private var restoredFromStorage: Boolean = false

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val settingsState: StateFlow<UserSettings> = repository.observeSettings(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing settings", firestoreError ?: error)
            emit(UserSettings(userId = currentUserId))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserSettings(userId = currentUserId)
        )

    val tasksState: StateFlow<UiState<List<StudyTask>>> = repository.observeTasks(currentUserId)
        .map<List<StudyTask>, UiState<List<StudyTask>>> { list ->
            val sorted = list.sortedWith(
                compareBy<StudyTask> { it.completed }
                    .thenByDescending { it.priorityEnum.ordinal }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing tasks", root)
            emit(UiState.Error(root.message ?: "Görevler yüklenemedi."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val sessionsState: StateFlow<UiState<List<StudySession>>> = repository.observeSessions(currentUserId)
        .map<List<StudySession>, UiState<List<StudySession>>> { list ->
            val sorted = list.sortedByDescending { it.createdAt?.seconds ?: 0L }
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing sessions", root)
            emit(UiState.Error(root.message ?: "Çalışma geçmişi yüklenemedi."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val goalsState: StateFlow<UiState<List<StudyGoal>>> = repository.observeGoals(currentUserId)
        .map<List<StudyGoal>, UiState<List<StudyGoal>>> { list ->
            val sorted = list.sortedWith(
                compareBy<StudyGoal> { it.completed }
                    .thenBy { it.periodEnum.ordinal }
                    .thenByDescending { it.createdAt?.seconds ?: 0L }
            )
            UiState.Success(sorted)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing goals", root)
            emit(UiState.Error(root.message ?: "Hedefler yüklenemedi."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val journalState: StateFlow<UiState<List<DailyJournalEntry>>> = repository.observeJournalEntries(currentUserId)
        .map<List<DailyJournalEntry>, UiState<List<DailyJournalEntry>>> { list ->
            UiState.Success(list.sortedByDescending { it.dateKey })
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing journal entries", root)
            emit(UiState.Error(root.message ?: "Günlük kayıtları yüklenemedi."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _audioState = MutableStateFlow(AudioUiState())
    val audioState: StateFlow<AudioUiState> = _audioState.asStateFlow()

    private val _vibrationEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
    val vibrationEvents: SharedFlow<Unit> = _vibrationEvents.asSharedFlow()

    data class TimerCompletedEvent(val isFocusComplete: Boolean, val elapsedMinutes: Int)

    private val _timerCompletedEvents = MutableSharedFlow<TimerCompletedEvent>(extraBufferCapacity = 2)
    val timerCompletedEvents: SharedFlow<TimerCompletedEvent> = _timerCompletedEvents.asSharedFlow()

    init {
        syncTimerFromClock()
        viewModelScope.launch {
            TimerBackgroundManager.externalUpdates.collect {
                syncTimerFromClock()
            }
        }
        viewModelScope.launch {
            settingsState.collect { s ->
                val cur = _timerState.value
                if (!cur.isRunning && !restoredFromStorage && cur.remainingSeconds == cur.totalSeconds) {
                    val secs = durationSecondsForMode(cur.mode, s)
                    _timerState.update { it.copy(totalSeconds = secs, remainingSeconds = secs) }
                }
            }
        }
    }

    private fun snapshotOf(
        state: TimerUiState,
        endEpochMs: Long = activeEndEpochMs,
        alertSent: Boolean = false
    ): SavedTimerState = SavedTimerState(
        userId = currentUserId,
        mode = state.mode,
        totalSeconds = state.totalSeconds,
        remainingSeconds = state.remainingSeconds,
        isRunning = state.isRunning,
        endEpochMs = endEpochMs,
        completedRoundsToday = state.completedRoundsToday,
        selectedSubject = state.selectedSubject,
        linkedTaskId = state.linkedTaskId,
        linkedTaskTitle = state.linkedTaskTitle,
        alertAlreadySent = alertSent
    )

    /**
     * Authoritatively reconciles in-memory timer state with the persisted wall-clock
     * snapshot so minimizing, locking, notification Pause/Reset, or process restart
     * never loses a single second.
     */
    fun syncTimerFromClock() {
        val ctx = appContext ?: return
        val saved = TimerBackgroundManager.loadState(ctx, currentUserId) ?: return
        restoredFromStorage = true

        if (saved.isRunning && saved.endEpochMs > 0L) {
            val remaining = ((saved.endEpochMs - System.currentTimeMillis()) / 1000L).toInt()
            val restored = TimerUiState(
                mode = saved.mode,
                totalSeconds = saved.totalSeconds,
                remainingSeconds = remaining.coerceAtLeast(0),
                isRunning = true,
                completedRoundsToday = saved.completedRoundsToday,
                selectedSubject = saved.selectedSubject,
                linkedTaskId = saved.linkedTaskId,
                linkedTaskTitle = saved.linkedTaskTitle
            )
            _timerState.value = restored
            if (remaining <= 0) {
                activeEndEpochMs = 0L
                timerJob?.cancel()
                onTimerCompleted(alreadyAlerted = saved.alertAlreadySent)
            } else {
                activeEndEpochMs = saved.endEpochMs
                ensureTickerLoopRunning()
            }
        } else {
            activeEndEpochMs = 0L
            timerJob?.cancel()
            _timerState.value = TimerUiState(
                mode = saved.mode,
                totalSeconds = saved.totalSeconds,
                remainingSeconds = saved.remainingSeconds.coerceIn(0, saved.totalSeconds),
                isRunning = false,
                completedRoundsToday = saved.completedRoundsToday,
                selectedSubject = saved.selectedSubject,
                linkedTaskId = saved.linkedTaskId,
                linkedTaskTitle = saved.linkedTaskTitle
            )
        }
    }

    private fun durationSecondsForMode(mode: TimerMode, settings: UserSettings): Int = when (mode) {
        TimerMode.FOCUS -> settings.focusMinutes.toInt().coerceIn(5, 120) * 60
        TimerMode.SHORT_BREAK -> settings.shortBreakMinutes.toInt().coerceIn(1, 30) * 60
        TimerMode.LONG_BREAK -> settings.longBreakMinutes.toInt().coerceIn(5, 60) * 60
    }

    fun selectTimerMode(mode: TimerMode) {
        timerJob?.cancel()
        activeEndEpochMs = 0L
        restoredFromStorage = false
        val secs = durationSecondsForMode(mode, settingsState.value)
        val next = _timerState.value.copy(
            mode = mode,
            totalSeconds = secs,
            remainingSeconds = secs,
            isRunning = false
        )
        _timerState.value = next
        appContext?.let { TimerBackgroundManager.pauseBackgroundTimer(it, snapshotOf(next, 0L)) }
    }

    fun toggleTimer() {
        if (_timerState.value.isRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    private fun startTimer() {
        val current = _timerState.value
        val remaining = current.remainingSeconds.coerceAtLeast(1)
        val endEpoch = System.currentTimeMillis() + remaining * 1000L
        activeEndEpochMs = endEpoch
        restoredFromStorage = true

        val next = current.copy(remainingSeconds = remaining, isRunning = true)
        _timerState.value = next
        appContext?.let {
            TimerBackgroundManager.startBackgroundTimer(it, snapshotOf(next, endEpoch))
        }
        ensureTickerLoopRunning()
    }

    private fun ensureTickerLoopRunning() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (_timerState.value.isRunning && activeEndEpochMs > 0L) {
                val left = ((activeEndEpochMs - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
                if (_timerState.value.remainingSeconds != left) {
                    _timerState.update { it.copy(remainingSeconds = left) }
                }
                if (left <= 0) {
                    onTimerCompleted(alreadyAlerted = false)
                    break
                }
                delay(500L)
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        val remaining = if (activeEndEpochMs > 0L) {
            ((activeEndEpochMs - System.currentTimeMillis()) / 1000L)
                .toInt()
                .coerceIn(0, _timerState.value.totalSeconds)
        } else {
            _timerState.value.remainingSeconds
        }
        activeEndEpochMs = 0L
        val next = _timerState.value.copy(remainingSeconds = remaining, isRunning = false)
        _timerState.value = next
        appContext?.let { TimerBackgroundManager.pauseBackgroundTimer(it, snapshotOf(next, 0L)) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        activeEndEpochMs = 0L
        restoredFromStorage = false
        val secs = durationSecondsForMode(_timerState.value.mode, settingsState.value)
        val next = _timerState.value.copy(totalSeconds = secs, remainingSeconds = secs, isRunning = false)
        _timerState.value = next
        appContext?.let { TimerBackgroundManager.pauseBackgroundTimer(it, snapshotOf(next, 0L)) }
    }

    fun skipToNextMode() {
        timerJob?.cancel()
        val cur = _timerState.value
        val next = when (cur.mode) {
            TimerMode.FOCUS -> if ((cur.completedRoundsToday + 1) % 4 == 0) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK
            TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK -> TimerMode.FOCUS
        }
        selectTimerMode(next)
    }

    private fun onTimerCompleted(alreadyAlerted: Boolean = false) {
        val state = _timerState.value
        val settings = settingsState.value
        val elapsedMinutes = (state.totalSeconds / 60).coerceAtLeast(1)

        timerJob?.cancel()
        activeEndEpochMs = 0L
        appContext?.let {
            TimerBackgroundManager.cancelCompletionAlarm(it)
            TimerBackgroundManager.stopForegroundTimer(it)
        }

        if (!alreadyAlerted) {
            audioEngine.playCompletionChime()
            _vibrationEvents.tryEmit(Unit)
            _timerCompletedEvents.tryEmit(
                TimerCompletedEvent(
                    isFocusComplete = state.mode == TimerMode.FOCUS,
                    elapsedMinutes = elapsedMinutes
                )
            )
        }

        if (state.mode == TimerMode.FOCUS) {
            val nowCal = StudyDateUtils.todayCalendar()
            viewModelScope.launch {
                val res = repository.addSession(
                    userId = currentUserId,
                    subject = state.selectedSubject,
                    taskId = state.linkedTaskId,
                    taskTitle = state.linkedTaskTitle,
                    durationMinutes = elapsedMinutes,
                    mode = TimerMode.FOCUS,
                    dateKey = StudyDateUtils.dateKey(nowCal),
                    weekKey = StudyDateUtils.weekKey(nowCal),
                    monthKey = StudyDateUtils.monthKey(nowCal),
                    hourOfDay = nowCal.get(Calendar.HOUR_OF_DAY),
                    note = null
                )
                if (res.isSuccess) {
                    _messages.tryEmit("Harika! $elapsedMinutes dk odak seansı kaydedildi.")
                } else {
                    _messages.tryEmit("Seans kaydedilirken hata oluştu.")
                }

                // Increment linked task pomodoro counter if linked
                val linkedId = state.linkedTaskId
                if (linkedId != null) {
                    val currentTasks = (tasksState.value as? UiState.Success)?.data ?: emptyList()
                    val task = currentTasks.firstOrNull { it.id == linkedId }
                    if (task != null) {
                        repository.incrementTaskPomodoro(
                            userId = currentUserId,
                            taskId = linkedId,
                            currentCompletedPomodoros = task.completedPomodoros
                        )
                    }
                }
            }

            val nextRound = state.completedRoundsToday + 1
            val nextMode = if (nextRound % 4 == 0) TimerMode.LONG_BREAK else TimerMode.SHORT_BREAK
            val nextSecs = durationSecondsForMode(nextMode, settings)
            val nextState = state.copy(
                mode = nextMode,
                totalSeconds = nextSecs,
                remainingSeconds = nextSecs,
                isRunning = false,
                completedRoundsToday = nextRound
            )
            _timerState.value = nextState
            appContext?.let { TimerBackgroundManager.saveState(it, snapshotOf(nextState, 0L)) }
        } else {
            _messages.tryEmit("Mola tamamlandı! Yeni odak turuna hazırsın.")
            val nextSecs = durationSecondsForMode(TimerMode.FOCUS, settings)
            val nextState = state.copy(
                mode = TimerMode.FOCUS,
                totalSeconds = nextSecs,
                remainingSeconds = nextSecs,
                isRunning = false
            )
            _timerState.value = nextState
            appContext?.let { TimerBackgroundManager.saveState(it, snapshotOf(nextState, 0L)) }
        }
    }

    fun selectSubject(subject: String) {
        _timerState.update { it.copy(selectedSubject = subject) }
        val cur = _timerState.value
        appContext?.let {
            TimerBackgroundManager.saveState(it, snapshotOf(cur, activeEndEpochMs))
            if (cur.isRunning) TimerBackgroundManager.startForegroundTimer(it)
        }
    }

    fun linkTaskToTimer(task: StudyTask?) {
        _timerState.update {
            it.copy(
                linkedTaskId = task?.id,
                linkedTaskTitle = task?.title,
                selectedSubject = task?.subject?.ifBlank { it.selectedSubject } ?: it.selectedSubject
            )
        }
    }

    // --- Tasks CRUD ---
    fun addTask(
        title: String,
        subject: String,
        targetPomodoros: Int,
        priority: TaskPriority,
        dueDateKey: String?
    ) {
        viewModelScope.launch {
            val res = repository.addTask(currentUserId, title, subject, targetPomodoros, priority, dueDateKey)
            if (res.isSuccess) _messages.tryEmit("Görev eklendi.")
            else _messages.tryEmit("Görev eklenemedi.")
        }
    }

    fun updateTask(
        taskId: String,
        title: String,
        subject: String,
        targetPomodoros: Int,
        priority: TaskPriority,
        dueDateKey: String?
    ) {
        viewModelScope.launch {
            val res = repository.updateTask(currentUserId, taskId, title, subject, targetPomodoros, priority, dueDateKey)
            if (res.isSuccess) _messages.tryEmit("Görev güncellendi.")
            else _messages.tryEmit("Görev güncellenemedi.")
        }
    }

    fun toggleTaskCompleted(task: StudyTask) {
        viewModelScope.launch {
            val res = repository.toggleTaskCompleted(currentUserId, task.id, !task.completed)
            if (res.isFailure) _messages.tryEmit("Görev durumu güncellenemedi.")
        }
    }

    fun deleteTask(task: StudyTask) {
        viewModelScope.launch {
            val res = repository.deleteTask(currentUserId, task.id)
            if (res.isSuccess) {
                if (_timerState.value.linkedTaskId == task.id) {
                    linkTaskToTimer(null)
                }
                _messages.tryEmit("Görev silindi.")
            } else {
                _messages.tryEmit("Görev silinemedi.")
            }
        }
    }

    // --- Sessions CRUD (Manual log / edit / delete) ---
    fun logManualSession(
        subject: String,
        durationMinutes: Int,
        dateKey: String,
        hourOfDay: Int,
        note: String?
    ) {
        viewModelScope.launch {
            val cal = StudyDateUtils.parseDateKey(dateKey)
            val res = repository.addSession(
                userId = currentUserId,
                subject = subject,
                taskId = null,
                taskTitle = null,
                durationMinutes = durationMinutes,
                mode = TimerMode.FOCUS,
                dateKey = dateKey,
                weekKey = StudyDateUtils.weekKey(cal),
                monthKey = StudyDateUtils.monthKey(cal),
                hourOfDay = hourOfDay,
                note = note
            )
            if (res.isSuccess) _messages.tryEmit("Çalışma kaydı eklendi ($durationMinutes dk).")
            else _messages.tryEmit("Kayıt eklenemedi.")
        }
    }

    fun updateSession(sessionId: String, subject: String, durationMinutes: Int, note: String?) {
        viewModelScope.launch {
            val res = repository.updateSession(currentUserId, sessionId, subject, durationMinutes, note)
            if (res.isSuccess) _messages.tryEmit("Çalışma kaydı güncellendi.")
            else _messages.tryEmit("Kayıt güncellenemedi.")
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            val res = repository.deleteSession(currentUserId, sessionId)
            if (res.isSuccess) _messages.tryEmit("Çalışma kaydı silindi.")
            else _messages.tryEmit("Kayıt silinemedi.")
        }
    }

    // --- Goals CRUD ---
    fun addGoal(
        title: String,
        category: GoalCategory,
        period: GoalPeriod,
        targetValue: Int,
        unit: String,
        dueDateKey: String?
    ) {
        viewModelScope.launch {
            val res = repository.addGoal(currentUserId, title, category, period, targetValue, unit, dueDateKey)
            if (res.isSuccess) _messages.tryEmit("Hedef eklendi.")
            else _messages.tryEmit("Hedef eklenemedi.")
        }
    }

    fun updateGoal(
        goalId: String,
        title: String,
        category: GoalCategory,
        period: GoalPeriod,
        targetValue: Int,
        currentValue: Int,
        unit: String,
        dueDateKey: String?
    ) {
        viewModelScope.launch {
            val res = repository.updateGoal(
                currentUserId, goalId, title, category, period, targetValue, currentValue, unit, dueDateKey
            )
            if (res.isSuccess) _messages.tryEmit("Hedef güncellendi.")
            else _messages.tryEmit("Hedef güncellenemedi.")
        }
    }

    fun stepGoalProgress(goal: StudyGoal, delta: Long) {
        viewModelScope.launch {
            val next = (goal.currentValue + delta).coerceIn(0L, 10000L)
            val res = repository.updateGoalProgress(currentUserId, goal.id, next, goal.targetValue)
            if (res.isSuccess && !goal.completed && next >= goal.targetValue) {
                _messages.tryEmit("Tebrikler! \"${goal.title}\" hedefini tamamladın!")
            } else if (res.isFailure) {
                _messages.tryEmit("İlerleme kaydedilemedi.")
            }
        }
    }

    fun toggleGoalCompleted(goal: StudyGoal) {
        viewModelScope.launch {
            val next = if (goal.completed) (goal.targetValue - 1L).coerceAtLeast(0L) else goal.targetValue
            val res = repository.updateGoalProgress(currentUserId, goal.id, next, goal.targetValue)
            if (res.isSuccess && !goal.completed) {
                _messages.tryEmit("Harika! Hedef tamamlandı!")
            }
        }
    }

    fun deleteGoal(goal: StudyGoal) {
        viewModelScope.launch {
            val res = repository.deleteGoal(currentUserId, goal.id)
            if (res.isSuccess) _messages.tryEmit("Hedef silindi.")
            else _messages.tryEmit("Hedef silinemedi.")
        }
    }

    // --- Daily Emoji Journal ---
    fun saveJournalEntry(
        dateKey: String,
        mood: JournalMood,
        tags: List<String>,
        note: String
    ) {
        viewModelScope.launch {
            val res = repository.saveJournalEntry(currentUserId, dateKey, mood, tags, note)
            if (res.isSuccess) _messages.tryEmit("Günlük kaydın saklandı ${mood.emoji}")
            else _messages.tryEmit("Günlük kaydedilemedi.")
        }
    }

    fun deleteJournalEntry(dateKey: String) {
        viewModelScope.launch {
            val res = repository.deleteJournalEntry(currentUserId, dateKey)
            if (res.isSuccess) _messages.tryEmit("Günlük kaydı silindi.")
            else _messages.tryEmit("Günlük silinemedi.")
        }
    }

    // --- Settings ---
    fun saveSettings(
        focusMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int,
        dailyGoalMinutes: Int,
        darkMode: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.saveSettings(
                userId = currentUserId,
                focusMinutes = focusMinutes,
                shortBreakMinutes = shortBreakMinutes,
                longBreakMinutes = longBreakMinutes,
                dailyGoalMinutes = dailyGoalMinutes,
                darkMode = darkMode
            )
            if (res.isSuccess) {
                val cur = _timerState.value
                if (!cur.isRunning) {
                    val secs = when (cur.mode) {
                        TimerMode.FOCUS -> focusMinutes.coerceIn(5, 120) * 60
                        TimerMode.SHORT_BREAK -> shortBreakMinutes.coerceIn(1, 30) * 60
                        TimerMode.LONG_BREAK -> longBreakMinutes.coerceIn(5, 60) * 60
                    }
                    _timerState.update { it.copy(totalSeconds = secs, remainingSeconds = secs) }
                }
                _messages.tryEmit("Ayarlar kaydedildi.")
            } else {
                _messages.tryEmit("Ayarlar kaydedilemedi.")
            }
        }
    }

    // --- Ambient Audio Mixer ---
    fun toggleTrack(trackId: String) {
        val current = _audioState.value.trackLevels.toMutableMap()
        if ((current[trackId] ?: 0f) > 0.01f) {
            current.remove(trackId)
        } else {
            current[trackId] = 0.6f
        }
        applyAudioUpdate(current, paused = false, presetId = null)
    }

    fun setTrackVolume(trackId: String, volume: Float) {
        val current = _audioState.value.trackLevels.toMutableMap()
        if (volume <= 0.01f) {
            current.remove(trackId)
        } else {
            current[trackId] = volume.coerceIn(0f, 1f)
        }
        applyAudioUpdate(current, paused = false, presetId = null)
    }

    fun applyMusicPreset(preset: MusicPreset) {
        applyAudioUpdate(preset.levels, paused = false, presetId = preset.id)
        _messages.tryEmit("\"${preset.title}\" karışımı çalıyor.")
    }

    fun toggleAudioPause() {
        val cur = _audioState.value
        if (cur.activeTrackCount == 0) return
        applyAudioUpdate(cur.trackLevels, paused = !cur.isPaused, presetId = cur.activePresetId)
    }

    fun stopAllAudio() {
        sleepTimerJob?.cancel()
        _audioState.update {
            AudioUiState(masterVolume = it.masterVolume)
        }
        audioEngine.updateMix(emptyMap(), paused = true)
    }

    fun setMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _audioState.update { it.copy(masterVolume = clamped) }
        audioEngine.updateMix(
            levels = _audioState.value.trackLevels,
            paused = _audioState.value.isPaused,
            master = clamped
        )
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null) {
            _audioState.update { it.copy(sleepTimerMinutes = null, sleepRemainingSeconds = null) }
            return
        }
        val total = minutes * 60
        _audioState.update { it.copy(sleepTimerMinutes = minutes, sleepRemainingSeconds = total) }
        sleepTimerJob = viewModelScope.launch {
            var left = total
            while (left > 0) {
                delay(1000L)
                left--
                _audioState.update { it.copy(sleepRemainingSeconds = left) }
            }
            stopAllAudio()
            _messages.tryEmit("Uyku zamanlayıcısı tamamlandı, sesler durduruldu.")
        }
    }

    private fun applyAudioUpdate(
        levels: Map<String, Float>,
        paused: Boolean,
        presetId: String?
    ) {
        _audioState.update {
            it.copy(
                trackLevels = levels,
                isPaused = paused,
                activePresetId = presetId
            )
        }
        audioEngine.updateMix(levels, paused, _audioState.value.masterVolume)
    }

    fun prepareSignOut() {
        timerJob?.cancel()
        activeEndEpochMs = 0L
        sleepTimerJob?.cancel()
        audioEngine.updateMix(emptyMap(), paused = true)
        appContext?.let { TimerBackgroundManager.clearState(it) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        sleepTimerJob?.cancel()
        audioEngine.release()
    }

    private companion object {
        const val TAG = "OdakVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
