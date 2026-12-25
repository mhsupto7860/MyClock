package com.supto.clock

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Violet = Color(0xFF7565E8)
private val Deep = Color(0xFF252044)
private val prefsName = "supto_clock_settings"

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        setContent { SuptoClockApp() }
    }
}

private fun tr(bn: String, en: String, bengali: Boolean) = if (bengali) bn else en

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuptoClockApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(prefsName, Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var bengali by remember { mutableStateOf(prefs.getBoolean("bengali", true)) }
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf(tr("ঘড়ি", "Clock", bengali), tr("অ্যালার্ম", "Alarm", bengali), tr("টাইমার", "Timer", bengali), tr("স্টপওয়াচ", "Stopwatch", bengali))
    val colors = if (dark) darkColorScheme(primary = Color(0xFFB9AEFF), background = Color(0xFF11121B), surface = Color(0xFF1D1E2B))
        else lightColorScheme(primary = Violet, background = Color(0xFFF6F5FC), surface = Color.White)
    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Column {
                        Text("Supto Clock", fontWeight = FontWeight.Bold)
                        Text(tr("সময়কে রাখুন নিজের ছন্দে", "Time, in your rhythm", bengali), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } },
                    actions = {
                        TextButton(onClick = { bengali = !bengali; prefs.edit().putBoolean("bengali", bengali).apply() }) {
                            Text(if (bengali) "EN" else "বাং", fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { dark = !dark; prefs.edit().putBoolean("dark", dark).apply() }) {
                            Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = tr("থিম বদলান", "Change theme", bengali))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                NavigationBar {
                    val icons = listOf(Icons.Default.Schedule, Icons.Default.Alarm, Icons.Default.Timer, Icons.Default.AvTimer)
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(selected = selected == index, onClick = { selected = index },
                            icon = { Icon(icons[index], contentDescription = label) }, label = { Text(label, fontSize = 10.sp) })
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                when (selected) {
                    0 -> ClockScreen(bengali)
                    1 -> AlarmScreen(context, bengali)
                    2 -> TimerScreen(context, bengali)
                    else -> StopwatchScreen(bengali)
                }
            }
        }
    }
}

@Composable
private fun PremiumPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp), content = content)
    }
}

@Composable
private fun ClockScreen(bengali: Boolean) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val time = remember(now) { SimpleDateFormat("hh:mm:ss", Locale.getDefault()).format(now) }
    val date = remember(now, bengali) { SimpleDateFormat("EEEE, d MMMM yyyy", if (bengali) Locale("bn", "BD") else Locale.US).format(now) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(260.dp).background(Brush.linearGradient(listOf(Violet, Deep)), CircleShape), contentAlignment = Alignment.Center) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.12f), modifier = Modifier.size(236.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(time, fontSize = 37.sp, fontWeight = FontWeight.Light, color = Color.White)
                    Text(SimpleDateFormat("a", Locale.getDefault()).format(now), color = Color.White.copy(alpha = .8f), fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(date, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(tr("আপনার সময়, আপনার নিয়মে", "Your time, your way", bengali), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoPill(tr("অ্যালার্ম", "Alarm", bengali), tr("জাগুন সময়মতো", "Wake on time", bengali))
            InfoPill(tr("টাইমার", "Timer", bengali), tr("সময় মাপুন", "Stay on track", bengali))
            InfoPill(tr("স্টপওয়াচ", "Stopwatch", bengali), tr("সময় ধরুন", "Track laps", bengali))
        }
    }
}

@Composable
private fun InfoPill(title: String, subtitle: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Violet)
            Text(subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun scheduleExact(context: Context, target: Long, request: Int, label: String) {
    val intent = Intent(context, AlarmReceiver::class.java).putExtra("label", label).putExtra("kind", request)
    val pending = PendingIntent.getBroadcast(context, request, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
    } else manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pending)
}

@Composable
private fun AlarmScreen(context: Context, bengali: Boolean) {
    val prefs = remember { context.getSharedPreferences(prefsName, Context.MODE_PRIVATE) }
    var target by remember { mutableLongStateOf(prefs.getLong("alarm_target", 0L)) }
    val label = tr("আপনার অ্যালার্মের সময় হয়েছে!", "Your alarm is ringing!", bengali)
    Column(Modifier.fillMaxSize().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(tr("অ্যালার্ম", "Alarm", bengali), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        PremiumPanel {
            Text(if (target > System.currentTimeMillis()) SimpleDateFormat("hh:mm a", Locale.getDefault()).format(target) else tr("কোনো অ্যালার্ম সেট নেই", "No alarm scheduled", bengali),
                fontSize = 30.sp, color = Violet, fontWeight = FontWeight.Light)
            Text(if (target > System.currentTimeMillis()) tr("পরবর্তী অ্যালার্ম", "Next alarm", bengali) else tr("নতুন অ্যালার্ম সেট করুন", "Set a new alarm", bengali),
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(18.dp))
            Button(onClick = {
                val cal = Calendar.getInstance()
                TimePickerDialog(context, { _, hour, minute ->
                    val targetCal = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
                    }
                    target = targetCal.timeInMillis
                    prefs.edit().putLong("alarm_target", target).apply()
                    scheduleExact(context, target, 501, label)
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.AddAlarm, contentDescription = null); Spacer(Modifier.width(8.dp)); Text(tr("অ্যালার্ম সেট করুন", "Set alarm", bengali))
            }
            OutlinedButton(onClick = {
                val intent = Intent(context, AlarmReceiver::class.java)
                val pending = PendingIntent.getBroadcast(context, 501, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
                target = 0L; prefs.edit().remove("alarm_target").apply()
            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(tr("অ্যালার্ম বাতিল", "Cancel alarm", bengali)) }
        }
        Spacer(Modifier.height(16.dp))
        Text(tr("সঠিক সময়ে অ্যালার্মের জন্য Exact Alarm অনুমতি দিন।", "Allow Exact Alarm access for punctual alerts.", bengali),
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TimerScreen(context: Context, bengali: Boolean) {
    val prefs = remember { context.getSharedPreferences(prefsName, Context.MODE_PRIVATE) }
    var minutes by remember { mutableIntStateOf(1) }
    var seconds by remember { mutableIntStateOf(0) }
    var endAt by remember { mutableLongStateOf(prefs.getLong("timer_end", 0L)) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val running = endAt > now
    val remaining = if (running) ((endAt - now + 999) / 1000).toInt() else 0
    LaunchedEffect(endAt) { while (endAt > 0) { now = System.currentTimeMillis(); if (now >= endAt) { endAt = 0L; prefs.edit().remove("timer_end").apply() }; delay(250) } }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(tr("টাইমার", "Timer", bengali), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        PremiumPanel {
            Text(String.format(Locale.getDefault(), "%02d:%02d", remaining / 60, remaining % 60), fontSize = 62.sp, fontWeight = FontWeight.Light, color = Violet, modifier = Modifier.align(Alignment.CenterHorizontally))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                NumberAdjuster(tr("মিনিট", "MIN", bengali), minutes, { minutes = it.coerceIn(0, 99) }, bengali)
                NumberAdjuster(tr("সেকেন্ড", "SEC", bengali), seconds, { seconds = it.coerceIn(0, 59) }, bengali)
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                val duration = (minutes * 60 + seconds) * 1000L
                if (duration > 0) {
                    endAt = System.currentTimeMillis() + duration
                    prefs.edit().putLong("timer_end", endAt).apply()
                    scheduleExact(context, endAt, 502, tr("টাইমার শেষ হয়েছে!", "Timer finished!", bengali))
                }
            }, enabled = !running && minutes * 60 + seconds > 0, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text(tr("শুরু করুন", "Start timer", bengali))
            }
            OutlinedButton(onClick = {
                val intent = Intent(context, AlarmReceiver::class.java)
                val pending = PendingIntent.getBroadcast(context, 502, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
                endAt = 0L; prefs.edit().remove("timer_end").apply()
            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(tr("রিসেট", "Reset", bengali)) }
        }
    }
}

@Composable
private fun NumberAdjuster(label: String, value: Int, onChange: (Int) -> Unit, bengali: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { onChange(value - 1) }) { Text("−", fontSize = 24.sp) }
            Text(value.toString().padStart(2, '0'), fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = { onChange(value + 1) }) { Text("+", fontSize = 24.sp) }
        }
    }
}

@Composable
private fun StopwatchScreen(bengali: Boolean) {
    var elapsed by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var laps by remember { mutableStateOf(listOf<Long>()) }
    LaunchedEffect(running) { while (running) { elapsed = System.currentTimeMillis() - startedAt; delay(40) } }
    val display = String.format(Locale.getDefault(), "%02d:%02d.%02d", elapsed / 60000, (elapsed / 1000) % 60, (elapsed % 1000) / 10)
    Column(Modifier.fillMaxSize().padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(tr("স্টপওয়াচ", "Stopwatch", bengali), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(28.dp))
        PremiumPanel {
            Text(display, fontSize = 48.sp, fontWeight = FontWeight.Light, color = Violet, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { if (running) running = false else { startedAt = System.currentTimeMillis() - elapsed; running = true } }, modifier = Modifier.weight(1f)) {
                    Text(if (running) tr("থামান", "Pause", bengali) else tr("শুরু", "Start", bengali))
                }
                OutlinedButton(onClick = { if (running) laps = laps + elapsed }, modifier = Modifier.weight(1f)) { Text(tr("ল্যাপ", "Lap", bengali)) }
                OutlinedButton(onClick = { running = false; elapsed = 0; laps = emptyList() }, modifier = Modifier.weight(1f)) { Text(tr("রিসেট", "Reset", bengali)) }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn {
            items(laps.size) { index ->
                Text("${tr("ল্যাপ", "Lap", bengali)} ${index + 1}     " + String.format(Locale.getDefault(), "%02d:%02d.%02d",
                    laps[index] / 60000, (laps[index] / 1000) % 60, (laps[index] % 1000) / 10),
                    modifier = Modifier.fillMaxWidth().padding(10.dp))
            }
        }
    }
}
