package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.model.TimerMode

/**
 * Fires via AlarmManager.setAndAllowWhileIdle when a study/break timer finishes
 * while the app is minimized or terminated, ensuring users always get notified on time.
 */
class TimerCompletionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val state = TimerBackgroundManager.loadAnyState(context) ?: return
        if (!state.isRunning || state.alertAlreadySent) return

        // Guard against slightly early wake-ups
        if (System.currentTimeMillis() + 3_000L < state.endEpochMs) {
            TimerBackgroundManager.scheduleCompletionAlarm(context, state)
            return
        }

        val elapsedMinutes = (state.totalSeconds / 60).coerceAtLeast(1)
        TimerBackgroundManager.markAlertSent(context)
        TimerBackgroundManager.stopForegroundTimer(context)

        OdakNotificationManager.sendTimerNotification(
            context = context,
            isFocusComplete = state.mode == TimerMode.FOCUS,
            elapsedMinutes = elapsedMinutes
        )
        TimerBackgroundManager.notifyExternalUpdate()
    }
}
