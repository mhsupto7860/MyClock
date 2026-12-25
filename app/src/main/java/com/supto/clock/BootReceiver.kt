package com.supto.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.net.Uri

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED && intent?.action != "android.intent.action.MY_PACKAGE_REPLACED") return
        val prefs = context.getSharedPreferences("supto_clock_settings", Context.MODE_PRIVATE)
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        fun restore(key: String, request: Int, message: String) {
            val target = prefs.getLong(key, 0L)
            if (target <= System.currentTimeMillis()) return
            val alarmIntent = Intent(context, AlarmReceiver::class.java).putExtra("kind", request).putExtra("label", message)
            val pending = PendingIntent.getBroadcast(context, request, alarmIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            if (Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms()) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pending)
            else if (Build.VERSION.SDK_INT >= 31) context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        restore("alarm_target", 501, "আপনার অ্যালার্মের সময় হয়েছে!")
        restore("timer_end", 502, "টাইমার শেষ হয়েছে!")
    }
}
