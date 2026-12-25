package com.supto.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        update(context, manager, ids)
        val intent = Intent(context, ClockWidgetProvider::class.java).setAction(ACTION_REFRESH)
        val pi = PendingIntent.getBroadcast(context, 8801, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.setRepeating(AlarmManager.RTC, System.currentTimeMillis() + 60_000L, 60_000L, pi)
    }
    override fun onReceive(context: Context, intent: Intent?) {
        super.onReceive(context, intent)
        if (intent?.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            update(context, manager, manager.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java)))
        }
    }
    private fun update(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val prefs = context.getSharedPreferences("supto_clock_settings", Context.MODE_PRIVATE)
        val bn = prefs.getBoolean("bengali", true)
        val locale = if (bn) Locale("bn", "BD") else Locale.getDefault()
        val time = SimpleDateFormat("hh:mm", locale).format(Date())
        val date = SimpleDateFormat("EEE, d MMM", locale).format(Date())
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.clock_widget)
            views.setTextViewText(R.id.widget_time, time)
            views.setTextViewText(R.id.widget_date, date)
            views.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, 8802,
                Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(id, views)
        }
    }
    companion object { private const val ACTION_REFRESH = "com.supto.clock.WIDGET_REFRESH" }
}
