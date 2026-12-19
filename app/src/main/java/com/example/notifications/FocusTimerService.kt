package com.example.notifications

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.model.TimerMode
import com.example.ui.i18n.AppLanguage

/**
 * Lightweight foreground service keeping an active focus/break session alive in the
 * background with a zero-CPU SystemUI chronometer countdown notification and quick controls.
 */
class FocusTimerService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                val cur = TimerBackgroundManager.loadAnyState(this)
                if (cur != null && cur.isRunning) {
                    val remaining = ((cur.endEpochMs - System.currentTimeMillis()) / 1000L)
                        .toInt()
                        .coerceAtLeast(1)
                    val paused = cur.copy(
                        isRunning = false,
                        remainingSeconds = remaining,
                        endEpochMs = 0L,
                        alertAlreadySent = false
                    )
                    TimerBackgroundManager.pauseBackgroundTimer(this, paused)
                    TimerBackgroundManager.notifyExternalUpdate()
                }
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_RESET -> {
                val cur = TimerBackgroundManager.loadAnyState(this)
                if (cur != null) {
                    val reset = cur.copy(
                        isRunning = false,
                        remainingSeconds = cur.totalSeconds,
                        endEpochMs = 0L,
                        alertAlreadySent = false
                    )
                    TimerBackgroundManager.pauseBackgroundTimer(this, reset)
                    TimerBackgroundManager.notifyExternalUpdate()
                }
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }

            else -> {
                val state = TimerBackgroundManager.loadAnyState(this)
                if (state == null || !state.isRunning || state.endEpochMs <= System.currentTimeMillis()) {
                    stopForegroundCompat()
                    stopSelf()
                    return START_NOT_STICKY
                }
                TimerBackgroundManager.ensureOngoingChannel(this)
                val notification = buildOngoingNotification(state)
                try {
                    val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    } else {
                        0
                    }
                    ServiceCompat.startForeground(
                        this,
                        TimerBackgroundManager.NOTIF_ID_ONGOING,
                        notification,
                        type
                    )
                } catch (_: Exception) {
                    stopSelf()
                    return START_NOT_STICKY
                }
            }
        }
        return START_STICKY
    }

    private fun buildOngoingNotification(state: SavedTimerState) = run {
        val isTr = OdakNotificationManager.loadLanguage(this) == AppLanguage.TR
        val modeTitle = when (state.mode) {
            TimerMode.FOCUS -> if (isTr) "Odaklanma sürüyor" else "Focus session running"
            TimerMode.SHORT_BREAK -> if (isTr) "Kısa mola" else "Short break"
            TimerMode.LONG_BREAK -> if (isTr) "Uzun mola" else "Long break"
        }
        val title = if (state.selectedSubject.isNotBlank() && state.mode == TimerMode.FOCUS) {
            "$modeTitle • ${state.selectedSubject}"
        } else {
            modeTitle
        }
        val body = if (isTr) "Arka planda devam ediyor • Açmak için dokun"
        else "Running in background • Tap to open"

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            3100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseIntent = Intent(this, FocusTimerService::class.java).apply {
            action = ACTION_PAUSE
        }
        val pausePi = PendingIntent.getService(
            this,
            3101,
            pauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val resetIntent = Intent(this, FocusTimerService::class.java).apply {
            action = ACTION_RESET
        }
        val resetPi = PendingIntent.getService(
            this,
            3102,
            resetIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        NotificationCompat.Builder(this, TimerBackgroundManager.CHANNEL_ONGOING)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setWhen(state.endEpochMs)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setContentIntent(openPi)
            .addAction(
                0,
                if (isTr) "Duraklat" else "Pause",
                pausePi
            )
            .addAction(
                0,
                if (isTr) "Sıfırla" else "Reset",
                resetPi
            )
            .build()
    }

    private fun stopForegroundCompat() {
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopForegroundCompat()
    }

    companion object {
        const val ACTION_START_OR_UPDATE = "com.example.timer.ACTION_START_OR_UPDATE"
        const val ACTION_PAUSE = "com.example.timer.ACTION_PAUSE"
        const val ACTION_RESET = "com.example.timer.ACTION_RESET"
    }
}
