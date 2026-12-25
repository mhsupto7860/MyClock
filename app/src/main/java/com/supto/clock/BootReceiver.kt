package com.supto.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED && intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val prefs = context.getSharedPreferences("supto_clock_settings", Context.MODE_PRIVATE)
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        fun schedule(id: Int, at: Long, label: String) {
            if (at <= System.currentTimeMillis()) return
            val alarm = Intent(context, AlarmReceiver::class.java).putExtra("kind", id).putExtra("label", label)
            val pi = PendingIntent.getBroadcast(context, id, alarm, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        }
        try {
            val all = JSONArray(prefs.getString("alarms", "[]"))
            for (n in 0 until all.length()) { val a = all.getJSONObject(n); schedule(a.optInt("id"), a.optLong("at"), "Supto Clock alarm") }
        } catch (_: Exception) { }
        schedule(502, prefs.getLong("timer_end", 0L), "Supto Clock timer finished")
    }
}
