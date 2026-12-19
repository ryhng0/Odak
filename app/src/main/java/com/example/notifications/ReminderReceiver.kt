package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ui.i18n.AppLanguage

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = OdakNotificationManager.loadPrefs(context)
        if (!prefs.masterEnabled || !OdakNotificationManager.hasPermission(context)) return

        OdakNotificationManager.ensureChannels(context)
        val isTr = OdakNotificationManager.loadLanguage(context) == AppLanguage.TR
        val cache = OdakNotificationManager.readAgendaCache(context)

        when (intent.getStringExtra(OdakNotificationManager.EXTRA_TYPE)) {
            OdakNotificationManager.TYPE_AGENDA -> {
                if (!prefs.agendaEnabled) return
                val title = if (isTr) "Bugünkü Ajandan Hazır" else "Today's Agenda Is Ready"
                val body = when {
                    cache.todayCount > 0 && isTr ->
                        "Bugün ${cache.todayCount} planın var: ${cache.todaySummary}."
                    cache.todayCount > 0 ->
                        "You have ${cache.todayCount} plan(s) today: ${cache.todaySummary}."
                    isTr ->
                        "Bugün için yeni bir hedef veya ders planı eklemek ister misin?"
                    else ->
                        "Want to add a goal or study plan for today?"
                }
                OdakNotificationManager.postNotification(
                    context = context,
                    channelId = OdakNotificationManager.CHANNEL_AGENDA,
                    notificationId = OdakNotificationManager.NOTIF_ID_AGENDA,
                    title = title,
                    body = body
                )
            }

            OdakNotificationManager.TYPE_AGENDA_EVE -> {
                if (!prefs.agendaEnabled || !prefs.agendaDayBeforeEnabled) return
                // Only send day-before preview when tomorrow actually has scheduled plans
                if (cache.tomorrowCount <= 0) return
                val title = if (isTr) "Yarınki Planların" else "Tomorrow's Plans"
                val body = if (isTr) {
                    "Yarın ${cache.tomorrowCount} ajanda planın var: ${cache.tomorrowSummary}."
                } else {
                    "You have ${cache.tomorrowCount} agenda plan(s) tomorrow: ${cache.tomorrowSummary}."
                }
                OdakNotificationManager.postNotification(
                    context = context,
                    channelId = OdakNotificationManager.CHANNEL_AGENDA,
                    notificationId = OdakNotificationManager.NOTIF_ID_AGENDA_EVE,
                    title = title,
                    body = body
                )
            }

            OdakNotificationManager.TYPE_JOURNAL -> {
                if (!prefs.journalEnabled) return
                val title = if (isTr) "Günün Nasıl Geçti?" else "How Was Your Day?"
                val body = if (isTr) {
                    "Emojini seçip bugünü birkaç satırla günlüğüne kaydedebilirsin."
                } else {
                    "Pick an emoji and jot down a few lines in your daily journal."
                }
                OdakNotificationManager.postNotification(
                    context = context,
                    channelId = OdakNotificationManager.CHANNEL_JOURNAL,
                    notificationId = OdakNotificationManager.NOTIF_ID_JOURNAL,
                    title = title,
                    body = body
                )
            }

            OdakNotificationManager.TYPE_STREAK -> {
                if (!prefs.streakEnabled) return
                val title = if (isTr) "Çalışma Serini Koru" else "Keep Your Study Streak"
                val body = if (isTr) {
                    "Kısa bir odak turuyla bugünkü hedefine yaklaşabilirsin."
                } else {
                    "A quick focus session brings you closer to today's goal."
                }
                OdakNotificationManager.postNotification(
                    context = context,
                    channelId = OdakNotificationManager.CHANNEL_JOURNAL,
                    notificationId = OdakNotificationManager.NOTIF_ID_STREAK,
                    title = title,
                    body = body
                )
            }
        }
    }
}
