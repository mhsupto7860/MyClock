package com.supto.clock

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import org.json.JSONArray
import org.json.JSONObject

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val i = intent ?: return
        val prefs = context.getSharedPreferences("supto_clock_settings", Context.MODE_PRIVATE)
        val id = i.getIntExtra("kind", 501)
        if (i.action == ACTION_SNOOZE) {
            val target = System.currentTimeMillis() + 5 * 60 * 1000L
            val pi = PendingIntent.getBroadcast(context, id, Intent(context, AlarmReceiver::class.java)
                .putExtra("kind", id).putExtra("label", "Supto Clock snoozed alarm"),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pi)
            }
            try { NotificationManagerCompat.from(context).cancel(id) } catch (_: Exception) { }
            return
        }
        if (i.action == ACTION_DISMISS) {
            try { NotificationManagerCompat.from(context).cancel(id) } catch (_: Exception) { }
            removeAlarm(prefs, id)
            return
        }
        if (id == 502) prefs.edit().remove("timer_end").remove("timer_remaining").apply()
        else if (id != 501) removeAlarm(prefs, id)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "supto_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val sound = prefs.getString("ringtone", null)?.let { Uri.parse(it) } ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            val channel = NotificationChannel(channelId, "Supto Clock alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Alarm and timer alerts"; setSound(sound, null); enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
        val open = PendingIntent.getActivity(context, id, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val snooze = PendingIntent.getBroadcast(context, id + 100000, Intent(context, AlarmReceiver::class.java)
            .setAction(ACTION_SNOOZE).putExtra("kind", id), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val dismiss = PendingIntent.getBroadcast(context, id + 200000, Intent(context, AlarmReceiver::class.java)
            .setAction(ACTION_DISMISS).putExtra("kind", id), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Supto Clock")
            .setContentText(i.getStringExtra("label") ?: "সময় হয়েছে!")
            .setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true).setOngoing(true).setContentIntent(open)
            .addAction(android.R.drawable.ic_media_pause, "Snooze 5 min", snooze)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", dismiss).build()
        try { NotificationManagerCompat.from(context).notify(id, notification) } catch (_: SecurityException) { }
    }

    private fun removeAlarm(prefs: android.content.SharedPreferences, id: Int) {
        val old = JSONArray(prefs.getString("alarms", "[]")); val next = JSONArray()
        for (n in 0 until old.length()) { val a: JSONObject = old.getJSONObject(n); if (a.optInt("id") != id) next.put(a) }
        prefs.edit().putString("alarms", next.toString()).apply()
    }
    companion object { const val ACTION_SNOOZE = "com.supto.clock.SNOOZE"; const val ACTION_DISMISS = "com.supto.clock.DISMISS" }
}
