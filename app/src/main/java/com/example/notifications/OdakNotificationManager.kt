package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.StudyDateUtils
import com.example.model.StudyGoal
import com.example.ui.i18n.AppLanguage
import java.util.Calendar

data class NotificationPrefs(
    val masterEnabled: Boolean = true,
    val agendaEnabled: Boolean = true,
    val agendaHour: Int = 9,
    val agendaMinute: Int = 0,
    val agendaDayBeforeEnabled: Boolean = true,
    val journalEnabled: Boolean = true,
    val journalHour: Int = 21,
    val journalMinute: Int = 0,
    val streakEnabled: Boolean = true,
    val streakHour: Int = 19,
    val streakMinute: Int = 30,
    val timerAlertsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
) {
    fun formattedAgendaTime(): String = "%02d:%02d".format(agendaHour, agendaMinute)
    fun formattedJournalTime(): String = "%02d:%02d".format(journalHour, journalMinute)
    fun formattedStreakTime(): String = "%02d:%02d".format(streakHour, streakMinute)
}

object OdakNotificationManager {
    private const val PREFS_NAME = "odak_prefs"

    private const val KEY_MASTER = "notif_master_enabled"
    private const val KEY_AGENDA = "notif_agenda_enabled"
    private const val KEY_AGENDA_H = "notif_agenda_hour"
    private const val KEY_AGENDA_M = "notif_agenda_min"
    private const val KEY_AGENDA_EVE = "notif_agenda_eve_enabled"
    private const val KEY_JOURNAL = "notif_journal_enabled"
    private const val KEY_JOURNAL_H = "notif_journal_hour"
    private const val KEY_JOURNAL_M = "notif_journal_min"
    private const val KEY_STREAK = "notif_streak_enabled"
    private const val KEY_STREAK_H = "notif_streak_hour"
    private const val KEY_STREAK_M = "notif_streak_min"
    private const val KEY_TIMER = "notif_timer_enabled"
    private const val KEY_VIBRATION = "notif_vibration_enabled"

    // Cached summary text so ReminderReceiver can include real planned agenda titles offline
    private const val KEY_TODAY_AGENDA_SUMMARY = "notif_today_agenda_summary"
    private const val KEY_TOMORROW_AGENDA_SUMMARY = "notif_tomorrow_agenda_summary"
    private const val KEY_TODAY_AGENDA_COUNT = "notif_today_agenda_count"
    private const val KEY_TOMORROW_AGENDA_COUNT = "notif_tomorrow_agenda_count"

    const val CHANNEL_AGENDA = "odak_agenda_reminders"
    const val CHANNEL_JOURNAL = "odak_journal_reminders"
    const val CHANNEL_TIMER = "odak_timer_alerts"

    const val EXTRA_TYPE = "reminder_type"
    const val TYPE_AGENDA = "agenda"
    const val TYPE_AGENDA_EVE = "agenda_eve"
    const val TYPE_JOURNAL = "journal"
    const val TYPE_STREAK = "streak"

    private const val REQ_AGENDA = 1001
    private const val REQ_AGENDA_EVE = 1002
    private const val REQ_JOURNAL = 1003
    private const val REQ_STREAK = 1004

    const val NOTIF_ID_AGENDA = 2001
    const val NOTIF_ID_AGENDA_EVE = 2002
    const val NOTIF_ID_JOURNAL = 2003
    const val NOTIF_ID_STREAK = 2004
    const val NOTIF_ID_TIMER = 2005
    const val NOTIF_ID_TEST = 2006

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun loadPrefs(context: Context): NotificationPrefs {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return NotificationPrefs(
            masterEnabled = p.getBoolean(KEY_MASTER, true),
            agendaEnabled = p.getBoolean(KEY_AGENDA, true),
            agendaHour = p.getInt(KEY_AGENDA_H, 9).coerceIn(0, 23),
            agendaMinute = p.getInt(KEY_AGENDA_M, 0).coerceIn(0, 59),
            agendaDayBeforeEnabled = p.getBoolean(KEY_AGENDA_EVE, true),
            journalEnabled = p.getBoolean(KEY_JOURNAL, true),
            journalHour = p.getInt(KEY_JOURNAL_H, 21).coerceIn(0, 23),
            journalMinute = p.getInt(KEY_JOURNAL_M, 0).coerceIn(0, 59),
            streakEnabled = p.getBoolean(KEY_STREAK, true),
            streakHour = p.getInt(KEY_STREAK_H, 19).coerceIn(0, 23),
            streakMinute = p.getInt(KEY_STREAK_M, 30).coerceIn(0, 59),
            timerAlertsEnabled = p.getBoolean(KEY_TIMER, true),
            vibrationEnabled = p.getBoolean(KEY_VIBRATION, true)
        )
    }

    fun savePrefs(context: Context, prefs: NotificationPrefs) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_MASTER, prefs.masterEnabled)
            .putBoolean(KEY_AGENDA, prefs.agendaEnabled)
            .putInt(KEY_AGENDA_H, prefs.agendaHour.coerceIn(0, 23))
            .putInt(KEY_AGENDA_M, prefs.agendaMinute.coerceIn(0, 59))
            .putBoolean(KEY_AGENDA_EVE, prefs.agendaDayBeforeEnabled)
            .putBoolean(KEY_JOURNAL, prefs.journalEnabled)
            .putInt(KEY_JOURNAL_H, prefs.journalHour.coerceIn(0, 23))
            .putInt(KEY_JOURNAL_M, prefs.journalMinute.coerceIn(0, 59))
            .putBoolean(KEY_STREAK, prefs.streakEnabled)
            .putInt(KEY_STREAK_H, prefs.streakHour.coerceIn(0, 23))
            .putInt(KEY_STREAK_M, prefs.streakMinute.coerceIn(0, 59))
            .putBoolean(KEY_TIMER, prefs.timerAlertsEnabled)
            .putBoolean(KEY_VIBRATION, prefs.vibrationEnabled)
            .apply()
    }

    fun cacheAgendaSummary(context: Context, goals: List<StudyGoal>) {
        val today = StudyDateUtils.todayKey()
        val tomorrow = StudyDateUtils.shiftDays(today, 1)
        val todayGoals = goals.filter { !it.completed && it.dueDateKey == today }
        val tomorrowGoals = goals.filter { !it.completed && it.dueDateKey == tomorrow }

        val todaySummary = todayGoals.take(3).joinToString(", ") { it.title }
        val tomorrowSummary = tomorrowGoals.take(3).joinToString(", ") { it.title }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt(KEY_TODAY_AGENDA_COUNT, todayGoals.size)
            .putString(KEY_TODAY_AGENDA_SUMMARY, todaySummary)
            .putInt(KEY_TOMORROW_AGENDA_COUNT, tomorrowGoals.size)
            .putString(KEY_TOMORROW_AGENDA_SUMMARY, tomorrowSummary)
            .apply()
    }

    fun readAgendaCache(context: Context): QuadAgendaCache {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return QuadAgendaCache(
            todayCount = p.getInt(KEY_TODAY_AGENDA_COUNT, 0),
            todaySummary = p.getString(KEY_TODAY_AGENDA_SUMMARY, "") ?: "",
            tomorrowCount = p.getInt(KEY_TOMORROW_AGENDA_COUNT, 0),
            tomorrowSummary = p.getString(KEY_TOMORROW_AGENDA_SUMMARY, "") ?: ""
        )
    }

    data class QuadAgendaCache(
        val todayCount: Int,
        val todaySummary: String,
        val tomorrowCount: Int,
        val tomorrowSummary: String
    )

    fun loadLanguage(context: Context): AppLanguage {
        val p = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromRaw(p.getString("app_language", null))
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val lang = loadLanguage(context)
        val isTr = lang == AppLanguage.TR

        val agendaChannel = NotificationChannel(
            CHANNEL_AGENDA,
            if (isTr) "Ajanda ve Hedefler" else "Agenda & Goals",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = if (isTr) "Ajanda planların ve hedef hatırlatmaların"
            else "Your daily agenda plans and goal reminders"
        }

        val journalChannel = NotificationChannel(
            CHANNEL_JOURNAL,
            if (isTr) "Günlük ve Çalışma Serisi" else "Journal & Study Streak",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = if (isTr) "Günlük yazma ve seri koruma hatırlatıcıları"
            else "Evening journal prompts and streak nudges"
        }

        val timerChannel = NotificationChannel(
            CHANNEL_TIMER,
            if (isTr) "Odak ve Mola Zamanlayıcısı" else "Focus & Break Timer",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isTr) "Odaklanma veya mola süresi tamamlandığında bildirim"
            else "Alerts when a focus or break session finishes"
        }

        manager.createNotificationChannels(listOf(agendaChannel, journalChannel, timerChannel))
    }

    fun rescheduleAll(context: Context, prefs: NotificationPrefs = loadPrefs(context)) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        if (!prefs.masterEnabled) {
            cancelAlarm(context, alarmManager, REQ_AGENDA, TYPE_AGENDA)
            cancelAlarm(context, alarmManager, REQ_AGENDA_EVE, TYPE_AGENDA_EVE)
            cancelAlarm(context, alarmManager, REQ_JOURNAL, TYPE_JOURNAL)
            cancelAlarm(context, alarmManager, REQ_STREAK, TYPE_STREAK)
            return
        }

        if (prefs.agendaEnabled) {
            scheduleDailyAlarm(context, alarmManager, REQ_AGENDA, TYPE_AGENDA, prefs.agendaHour, prefs.agendaMinute)
        } else {
            cancelAlarm(context, alarmManager, REQ_AGENDA, TYPE_AGENDA)
        }

        if (prefs.agendaEnabled && prefs.agendaDayBeforeEnabled) {
            scheduleDailyAlarm(context, alarmManager, REQ_AGENDA_EVE, TYPE_AGENDA_EVE, 20, 0)
        } else {
            cancelAlarm(context, alarmManager, REQ_AGENDA_EVE, TYPE_AGENDA_EVE)
        }

        if (prefs.journalEnabled) {
            scheduleDailyAlarm(context, alarmManager, REQ_JOURNAL, TYPE_JOURNAL, prefs.journalHour, prefs.journalMinute)
        } else {
            cancelAlarm(context, alarmManager, REQ_JOURNAL, TYPE_JOURNAL)
        }

        if (prefs.streakEnabled) {
            scheduleDailyAlarm(context, alarmManager, REQ_STREAK, TYPE_STREAK, prefs.streakHour, prefs.streakMinute)
        } else {
            cancelAlarm(context, alarmManager, REQ_STREAK, TYPE_STREAK)
        }
    }

    private fun scheduleDailyAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        type: String,
        hour: Int,
        minute: Int
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 30_000L) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    private fun cancelAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        type: String
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun sendTimerNotification(
        context: Context,
        isFocusComplete: Boolean,
        elapsedMinutes: Int
    ) {
        val prefs = loadPrefs(context)
        if (!prefs.masterEnabled || !prefs.timerAlertsEnabled || !hasPermission(context)) return
        ensureChannels(context)
        val isTr = loadLanguage(context) == AppLanguage.TR

        val title = if (isFocusComplete) {
            if (isTr) "Odak seansı tamamlandı!" else "Focus session complete!"
        } else {
            if (isTr) "Mola bitti!" else "Break is over!"
        }
        val body = if (isFocusComplete) {
            if (isTr) "$elapsedMinutes dk odaklandın. Şimdi kısa bir mola verebilirsin."
            else "You focused for $elapsedMinutes min. Enjoy a short break."
        } else {
            if (isTr) "Hazırsan yeni bir odak turu başlatabilirsin."
            else "Ready for another focus round whenever you are."
        }

        postNotification(
            context = context,
            channelId = CHANNEL_TIMER,
            notificationId = NOTIF_ID_TIMER,
            title = title,
            body = body,
            priority = NotificationCompat.PRIORITY_HIGH
        )
    }

    fun sendTestNotification(context: Context): Boolean {
        if (!hasPermission(context)) return false
        ensureChannels(context)
        val isTr = loadLanguage(context) == AppLanguage.TR
        val prefs = loadPrefs(context)
        val title = if (isTr) "Odak Hatırlatıcıları Aktif" else "Odak Reminders Active"
        val body = if (isTr) {
            "Ajanda (${prefs.formattedAgendaTime()}), günlük (${prefs.formattedJournalTime()}) ve seri bildirimlerin hazır."
        } else {
            "Agenda (${prefs.formattedAgendaTime()}), journal (${prefs.formattedJournalTime()}), and streak alerts are ready."
        }
        postNotification(
            context = context,
            channelId = CHANNEL_AGENDA,
            notificationId = NOTIF_ID_TEST,
            title = title,
            body = body,
            priority = NotificationCompat.PRIORITY_DEFAULT
        )
        return true
    }

    fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        priority: Int = NotificationCompat.PRIORITY_DEFAULT
    ) {
        if (!hasPermission(context)) return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(priority)
            .setContentIntent(contentPendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission may have been revoked between check and notify
        }
    }
}
