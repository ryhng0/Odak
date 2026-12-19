package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.TimerMode
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Wall-clock persisted snapshot of the active study/break timer.
 * Using [endEpochMs] while running ensures the countdown NEVER drifts or pauses
 * when the user switches apps, locks the screen, or when the process is restarted.
 */
data class SavedTimerState(
    val userId: String = "",
    val mode: TimerMode = TimerMode.FOCUS,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val endEpochMs: Long = 0L,
    val completedRoundsToday: Int = 0,
    val selectedSubject: String = "",
    val linkedTaskId: String? = null,
    val linkedTaskTitle: String? = null,
    val alertAlreadySent: Boolean = false
)

object TimerBackgroundManager {
    private const val PREFS_NAME = "odak_timer_state"

    private const val KEY_USER_ID = "user_id"
    private const val KEY_MODE = "mode"
    private const val KEY_TOTAL_SEC = "total_sec"
    private const val KEY_REMAINING_SEC = "remaining_sec"
    private const val KEY_RUNNING = "is_running"
    private const val KEY_END_EPOCH = "end_epoch_ms"
    private const val KEY_ROUNDS = "completed_rounds"
    private const val KEY_SUBJECT = "subject"
    private const val KEY_TASK_ID = "task_id"
    private const val KEY_TASK_TITLE = "task_title"
    private const val KEY_ALERT_SENT = "alert_sent"

    const val CHANNEL_ONGOING = "odak_timer_ongoing"
    const val NOTIF_ID_ONGOING = 3001
    private const val REQ_COMPLETION_ALARM = 3002

    // Live in-process signal so an active ViewModel immediately syncs if user taps
    // Pause / Resume / Reset inside the notification shade.
    private val _externalUpdates = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val externalUpdates: SharedFlow<Unit> = _externalUpdates.asSharedFlow()

    fun notifyExternalUpdate() {
        _externalUpdates.tryEmit(Unit)
    }

    fun ensureOngoingChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val isTr = OdakNotificationManager.loadLanguage(context) == AppLanguage.TR
        val channel = NotificationChannel(
            CHANNEL_ONGOING,
            if (isTr) "Aktif Odak Sayacı" else "Active Focus Timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = if (isTr) "Arka planda çalışan canlı odaklanma sayacı"
            else "Live countdown notification for your active focus session"
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    fun saveState(context: Context, state: SavedTimerState) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_USER_ID, state.userId)
            .putString(KEY_MODE, state.mode.name)
            .putInt(KEY_TOTAL_SEC, state.totalSeconds)
            .putInt(KEY_REMAINING_SEC, state.remainingSeconds)
            .putBoolean(KEY_RUNNING, state.isRunning)
            .putLong(KEY_END_EPOCH, state.endEpochMs)
            .putInt(KEY_ROUNDS, state.completedRoundsToday)
            .putString(KEY_SUBJECT, state.selectedSubject)
            .putString(KEY_TASK_ID, state.linkedTaskId)
            .putString(KEY_TASK_TITLE, state.linkedTaskTitle)
            .putBoolean(KEY_ALERT_SENT, state.alertAlreadySent)
            .apply()
    }

    fun loadState(context: Context, userId: String): SavedTimerState? {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUser = p.getString(KEY_USER_ID, null) ?: return null
        if (savedUser != userId) return null
        return SavedTimerState(
            userId = savedUser,
            mode = TimerMode.fromRaw(p.getString(KEY_MODE, null)),
            totalSeconds = p.getInt(KEY_TOTAL_SEC, 25 * 60).coerceAtLeast(60),
            remainingSeconds = p.getInt(KEY_REMAINING_SEC, 25 * 60).coerceAtLeast(0),
            isRunning = p.getBoolean(KEY_RUNNING, false),
            endEpochMs = p.getLong(KEY_END_EPOCH, 0L),
            completedRoundsToday = p.getInt(KEY_ROUNDS, 0).coerceAtLeast(0),
            selectedSubject = p.getString(KEY_SUBJECT, "") ?: "",
            linkedTaskId = p.getString(KEY_TASK_ID, null),
            linkedTaskTitle = p.getString(KEY_TASK_TITLE, null),
            alertAlreadySent = p.getBoolean(KEY_ALERT_SENT, false)
        )
    }

    fun loadAnyState(context: Context): SavedTimerState? {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUser = p.getString(KEY_USER_ID, null) ?: return null
        return loadState(context, savedUser)
    }

    fun clearState(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
        cancelCompletionAlarm(context)
        stopForegroundTimer(context)
    }

    fun startBackgroundTimer(context: Context, state: SavedTimerState) {
        saveState(context, state)
        scheduleCompletionAlarm(context, state)
        startForegroundTimer(context)
    }

    fun pauseBackgroundTimer(context: Context, state: SavedTimerState) {
        saveState(context, state.copy(isRunning = false, endEpochMs = 0L, alertAlreadySent = false))
        cancelCompletionAlarm(context)
        stopForegroundTimer(context)
    }

    fun markAlertSent(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ALERT_SENT, true)
            .apply()
    }

    fun scheduleCompletionAlarm(context: Context, state: SavedTimerState) {
        if (!state.isRunning || state.endEpochMs <= System.currentTimeMillis()) return
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, TimerCompletionReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_COMPLETION_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            // Inexact wake-up alarm needs NO restricted SCHEDULE_EXACT_ALARM permission
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, state.endEpochMs, pi)
        } catch (_: Exception) {
            am.set(AlarmManager.RTC_WAKEUP, state.endEpochMs, pi)
        }
    }

    fun cancelCompletionAlarm(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, TimerCompletionReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_COMPLETION_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pi)
    }

    fun startForegroundTimer(context: Context) {
        ensureOngoingChannel(context)
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_START_OR_UPDATE
        }
        try {
            ContextCompat.startForegroundService(context, intent)
        } catch (_: Exception) {
            // Gracefully fall back to AlarmManager + wall-clock persistence if OS blocks FGS start
        }
    }

    fun stopForegroundTimer(context: Context) {
        try {
            context.stopService(Intent(context, FocusTimerService::class.java))
        } catch (_: Exception) {
        }
    }
}
