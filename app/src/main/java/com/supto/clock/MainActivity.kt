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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val Ink = Color(0xFF171A2B)
private val Violet = Color(0xFF6658D3)
private val Soft = Color(0xFFF2F0FF)

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        setContent { SuptoClockApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuptoClockApp() {
    val context = LocalContext.current
    var dark by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf("Clock", "Alarm", "Timer", "Stopwatch")
    val colors = if (dark) darkColorScheme(primary = Color(0xFFB9AEFF), background = Color(0xFF11121B), surface = Color(0xFF1D1E2B))
        else lightColorScheme(primary = Violet, background = Color(0xFFF8F7FC), surface = Color.White)
    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Column {
                        Text("Supto Clock", fontWeight = FontWeight.Bold)
                        Text("সময়কে রাখুন নিজের ছন্দে", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } },
                    actions = { IconButton(onClick = { dark = !dark }) {
                        Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Theme")
                    } },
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
                    0 -> ClockScreen()
                    1 -> AlarmScreen(context)
                    2 -> TimerScreen()
                    else -> StopwatchScreen()
                }
            }
        }
    }
}

@Composable
private fun ClockScreen() {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val time = remember(now) { SimpleDateFormat("hh:mm:ss", Locale.getDefault()).format(now) }
    val date = remember(now) { SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(now) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(220.dp).background(Soft, CircleShape), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(time, fontSize = 34.sp, fontWeight = FontWeight.Light, color = Ink)
                Text(SimpleDateFormat("a", Locale.getDefault()).format(now), color = Violet, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(date, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text("Welcome to Supto Clock", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoPill("Alarm", "Set reminders")
            InfoPill("Timer", "Stay focused")
            InfoPill("Stopwatch", "Track time")
        }
    }
}

@Composable
private fun InfoPill(title: String, subtitle: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Violet)
            Text(subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AlarmScreen(context: Context) {
    var nextAlarm by remember { mutableStateOf("No alarm set") }
    var status by remember { mutableStateOf("Choose a time for your alarm") }
    Column(Modifier.fillMaxSize().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Alarm", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(nextAlarm, fontSize = 30.sp, color = Violet, fontWeight = FontWeight.Light)
        Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(28.dp))
        Button(onClick = {
            val cal = Calendar.getInstance()
            TimePickerDialog(context, { _, hour, minute ->
                val target = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
                }
                val intent = Intent(context, AlarmReceiver::class.java).putExtra("label", "আপনার অ্যালার্মের সময় হয়েছে!")
                val pending = PendingIntent.getBroadcast(context, 501, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
                    context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pending)
                } else alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pending)
                nextAlarm = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(target.time)
                status = "Alarm scheduled"
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
        }, shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 30.dp, vertical = 16.dp)) {
            Icon(Icons.Default.Alarm, contentDescription = null); Spacer(Modifier.width(10.dp)); Text("Set an alarm")
        }
        Spacer(Modifier.height(18.dp))
        Text("ফোনের Alarm ও Notification permission চালু রাখুন।", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TimerScreen() {
    var minutes by remember { mutableIntStateOf(1) }
    var seconds by remember { mutableIntStateOf(0) }
    var remaining by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && remaining > 0) { delay(1000); remaining--; if (remaining == 0) running = false }
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Timer", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text(String.format(Locale.getDefault(), "%02d:%02d", remaining / 60, remaining % 60), fontSize = 64.sp, fontWeight = FontWeight.Light, color = Violet)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            NumberAdjuster("MIN", minutes, { minutes = it.coerceIn(0, 99); if (!running) remaining = minutes * 60 + seconds })
            NumberAdjuster("SEC", seconds, { seconds = it.coerceIn(0, 59); if (!running) remaining = minutes * 60 + seconds })
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { if (remaining == 0) remaining = minutes * 60 + seconds; running = remaining > 0 }) { Text("Start / Resume") }
            OutlinedButton(onClick = { running = false; remaining = 0 }) { Text("Reset") }
        }
        if (remaining == 0 && !running) Text("Timer finished", color = Violet, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun NumberAdjuster(label: String, value: Int, onChange: (Int) -> Unit) {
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
private fun StopwatchScreen() {
    var elapsed by remember { mutableLongStateOf(0L) }
    var running by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var laps by remember { mutableStateOf(listOf<Long>()) }
    LaunchedEffect(running) {
        while (running) { elapsed = System.currentTimeMillis() - startedAt; delay(40) }
    }
    val display = String.format(Locale.getDefault(), "%02d:%02d.%02d",
        elapsed / 60000, (elapsed / 1000) % 60, (elapsed % 1000) / 10)
    Column(Modifier.fillMaxSize().padding(top = 35.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Stopwatch", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(36.dp))
        Text(display, fontSize = 52.sp, fontWeight = FontWeight.Light, color = Violet)
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { if (running) running = false else { startedAt = System.currentTimeMillis() - elapsed; running = true } }) {
                Text(if (running) "Pause" else "Start")
            }
            OutlinedButton(onClick = { if (running) laps = laps + elapsed }) { Text("Lap") }
            OutlinedButton(onClick = { running = false; elapsed = 0; laps = emptyList() }) { Text("Reset") }
        }
        Spacer(Modifier.height(20.dp))
        LazyColumn {
            items(laps.size) { index ->
                Text("Lap ${index + 1}     " + String.format(Locale.getDefault(), "%02d:%02d.%02d",
                    laps[index] / 60000, (laps[index] / 1000) % 60, (laps[index] % 1000) / 10),
                    modifier = Modifier.fillMaxWidth().padding(10.dp))
            }
        }
    }
}
