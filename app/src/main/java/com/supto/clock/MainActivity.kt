package com.supto.clock

import android.app.*
import android.content.*
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private val Violet = Color(0xFF7565E8)
private val Deep = Color(0xFF252044)
private const val PREFS = "supto_clock_settings"

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private val ringtonePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
                else result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString("ringtone", uri?.toString()).apply()
            if (Build.VERSION.SDK_INT >= 26) (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).deleteNotificationChannel("supto_alerts")
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        setContent { SuptoClockApp(onChooseRingtone = {
            val current = getSharedPreferences(PREFS, MODE_PRIVATE).getString("ringtone", null)
            ringtonePicker.launch(Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose alarm sound")
                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, current?.let(Uri::parse) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            })
        }) }
    }
    override fun onResume() { super.onResume(); restoreSchedules(this) }
}

private fun tr(bn: String, en: String, bnMode: Boolean) = if (bnMode) bn else en

private fun alarms(prefs: android.content.SharedPreferences): MutableList<JSONObject> {
    val result = mutableListOf<JSONObject>()
    try { val a = JSONArray(prefs.getString("alarms", "[]")); for (i in 0 until a.length()) result.add(a.getJSONObject(i)) } catch (_: Exception) { }
    return result
}
private fun saveAlarms(prefs: android.content.SharedPreferences, list: List<JSONObject>) {
    val a = JSONArray(); list.forEach { a.put(it) }; prefs.edit().putString("alarms", a.toString()).apply()
}
private fun pending(context: Context, id: Int, label: String): PendingIntent {
    val i = Intent(context, AlarmReceiver::class.java).putExtra("kind", id).putExtra("label", label)
    return PendingIntent.getBroadcast(context, id, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
private fun scheduleExact(context: Context, target: Long, id: Int, label: String): Boolean {
    val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pi = pending(context, id, label)
    if (Build.VERSION.SDK_INT >= 31 && !manager.canScheduleExactAlarms()) {
        // Keep the alarm functional with an inexact fallback until exact-alarm access is granted.
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pi)
        return false
    }
    manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target, pi)
    return true
}
private fun restoreSchedules(context: Context) {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    alarms(prefs).forEach { a ->
        val at = a.optLong("at"); val id = a.optInt("id")
        if (at > System.currentTimeMillis()) scheduleExact(context, at, id, "Supto Clock alarm")
    }
    val end = prefs.getLong("timer_end", 0L)
    if (end > System.currentTimeMillis()) scheduleExact(context, end, 502, "Supto Clock timer finished")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuptoClockApp(onChooseRingtone: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var bn by remember { mutableStateOf(prefs.getBoolean("bengali", true)) }
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf(tr("ঘড়ি","Clock",bn), tr("অ্যালার্ম","Alarm",bn), tr("টাইমার","Timer",bn), tr("স্টপওয়াচ","Stopwatch",bn))
    val colors = if (dark) darkColorScheme(primary=Color(0xFFB9AEFF), background=Color(0xFF11121B), surface=Color(0xFF1D1E2B))
        else lightColorScheme(primary=Violet, background=Color(0xFFF6F5FC), surface=Color.White)
    MaterialTheme(colorScheme=colors) {
        Scaffold(containerColor=MaterialTheme.colorScheme.background, topBar={
            TopAppBar(title={ Column { Text("Supto Clock",fontWeight=FontWeight.Bold); Text(tr("সময়কে রাখুন নিজের ছন্দে","Time, in your rhythm",bn),fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant) } },
                actions={
                    TextButton(onClick={bn=!bn;prefs.edit().putBoolean("bengali",bn).apply()}){Text(if(bn)"EN" else "বাং")}
                    IconButton(onClick={dark=!dark;prefs.edit().putBoolean("dark",dark).apply()}){Icon(if(dark)Icons.Default.LightMode else Icons.Default.DarkMode,contentDescription="Theme")}
                }, colors=TopAppBarDefaults.topAppBarColors(containerColor=MaterialTheme.colorScheme.background))
        }, bottomBar={
            NavigationBar { val icons=listOf(Icons.Default.Schedule,Icons.Default.Alarm,Icons.Default.Timer,Icons.Default.AvTimer)
                tabs.forEachIndexed { i,s -> NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(icons[i],null)},label={Text(s,fontSize=10.sp)}) }
            }
        }) { p -> Box(Modifier.fillMaxSize().padding(p).padding(horizontal=18.dp)) {
            when(tab) { 0 -> ClockScreen(bn); 1 -> AlarmScreen(context,prefs,bn,onChooseRingtone); 2 -> TimerScreen(context,prefs,bn); else -> StopwatchScreen(bn) }
        } }
    }
}

@Composable private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape=RoundedCornerShape(26.dp),color=MaterialTheme.colorScheme.surface,tonalElevation=3.dp,modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp),content=content)
    }
}
@Composable private fun ClockScreen(bn:Boolean) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var analog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { while(true){now=System.currentTimeMillis();delay(1000)} }
    val displayLocale=if(bn) Locale("bn","BD") else Locale.US
    val date=remember(now,bn){SimpleDateFormat("EEEE, d MMMM yyyy",displayLocale).format(now)}
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
        if(analog) AnalogClock(now) else Box(Modifier.size(260.dp).background(Brush.linearGradient(listOf(Violet,Deep)),CircleShape),contentAlignment=Alignment.Center) {
            Surface(shape=CircleShape,color=Color.White.copy(alpha=.12f),modifier=Modifier.size(236.dp)) {
                Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                    Text(SimpleDateFormat("hh:mm:ss",displayLocale).format(now),fontSize=38.sp,fontWeight=FontWeight.Light,color=Color.White)
                    Text(SimpleDateFormat("a",displayLocale).format(now),color=Color.White)
                }
            }
        }
        Spacer(Modifier.height(22.dp)); Text(date,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
        Text(tr("আপনার সময়, আপনার নিয়মে","Your time, your way",bn),color=MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick={analog=!analog}){Icon(Icons.Default.AccessTime,null);Spacer(Modifier.width(8.dp));Text(if(analog)tr("ডিজিটাল ঘড়ি","Digital clock",bn) else tr("অ্যানালগ ঘড়ি","Analog clock",bn))}
    }
}
@Composable private fun AnalogClock(now:Long) {
    val c=MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(270.dp).background(Brush.linearGradient(listOf(Violet,Deep)),CircleShape).padding(14.dp)) {
        val center=Offset(size.width/2,size.height/2); val r=size.minDimension*.43f
        drawCircle(Color.White.copy(alpha=.14f),r,center)
        for(i in 0..59){val a=Math.PI*i/30;val outer=Offset(center.x+(r*.94f*cos(a)).toFloat(),center.y+(r*.94f*sin(a)).toFloat());val innerR=if(i%5==0).84f else .91f;val inner=Offset(center.x+(r*innerR*cos(a)).toFloat(),center.y+(r*innerR*sin(a)).toFloat());drawLine(Color.White,inner,outer,if(i%5==0)3.dp.toPx() else 1.dp.toPx())}
        val cal=Calendar.getInstance().apply{timeInMillis=now};val sec=cal.get(Calendar.SECOND);val min=cal.get(Calendar.MINUTE)+sec/60f;val hour=cal.get(Calendar.HOUR)+min/60f
        fun hand(v:Float,div:Float,len:Float,w:Float){val a=Math.PI*(v/div)-Math.PI/2;drawLine(Color.White,center,Offset(center.x+(r*len*cos(a)).toFloat(),center.y+(r*len*sin(a)).toFloat()),w,StrokeCap.Round)}
        hand(hour,6f,.48f,6.dp.toPx());hand(min,30f,.7f,4.dp.toPx());hand(sec.toFloat(),30f,.78f,2.dp.toPx());drawCircle(Color.White,5.dp.toPx(),center)
    }
}

@Composable private fun AlarmScreen(context:Context,prefs:android.content.SharedPreferences,bn:Boolean,onChooseRingtone:()->Unit) {
    var list by remember { mutableStateOf(alarms(prefs).toList()) }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(refresh){list=alarms(prefs).toList()}
    Column(Modifier.fillMaxSize().padding(top=18.dp)) {
        Text(tr("অ্যালার্ম","Alarms",bn),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Button(onClick={
            val cal=Calendar.getInstance()
            TimePickerDialog(context,{_,h,m->
                val target=Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY,h);set(Calendar.MINUTE,m);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0);if(timeInMillis<=System.currentTimeMillis())add(Calendar.DAY_OF_YEAR,1)}.timeInMillis
                val id=(System.currentTimeMillis()%1000000).toInt()+1000
                val a=alarms(prefs);a.add(JSONObject().put("id",id).put("at",target));saveAlarms(prefs,a)
                if (!scheduleExact(context,target,id,"Supto Clock alarm") && Build.VERSION.SDK_INT >= 31) context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));refresh++
            },cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),false).show()
        },modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(16.dp)){Icon(Icons.Default.AddAlarm,null);Spacer(Modifier.width(8.dp));Text(tr("নতুন অ্যালার্ম","Add alarm",bn))}
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick=onChooseRingtone,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.MusicNote,null);Spacer(Modifier.width(8.dp));Text(tr("রিংটোন বাছাই করুন","Choose alarm ringtone",bn))}
        Spacer(Modifier.height(12.dp))
        if(list.isEmpty()) Text(tr("এখনো কোনো অ্যালার্ম নেই","No alarms yet",bn),color=MaterialTheme.colorScheme.onSurfaceVariant,modifier=Modifier.padding(12.dp))
        LazyColumn { items(list,key={it.optInt("id")}) { a ->
            val id=a.optInt("id");val at=a.optLong("at")
            Panel {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)){Text(SimpleDateFormat("hh:mm a",Locale.getDefault()).format(at),fontSize=28.sp,color=Violet,fontWeight=FontWeight.Light);Text(SimpleDateFormat("EEE, d MMM",Locale.getDefault()).format(at),color=MaterialTheme.colorScheme.onSurfaceVariant)}
                    IconButton(onClick={val pi=pending(context,id,"Supto Clock alarm");(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi);val x=alarms(prefs).filterNot{it.optInt("id")==id};saveAlarms(prefs,x);refresh++}){Icon(Icons.Default.Delete,contentDescription=tr("মুছুন","Delete",bn))}
                }
            };Spacer(Modifier.height(8.dp))
        } }
    }
}

@Composable private fun TimerScreen(context:Context,prefs:android.content.SharedPreferences,bn:Boolean) {
    var minutes by remember { mutableIntStateOf(1) };var seconds by remember { mutableIntStateOf(0) }
    var endAt by remember { mutableLongStateOf(prefs.getLong("timer_end",0L)) }
    var paused by remember { mutableLongStateOf(prefs.getLong("timer_remaining",0L)) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val running=endAt>now;val isPaused=paused>0L && !running
    LaunchedEffect(endAt,isPaused){while(endAt>0){now=System.currentTimeMillis();if(now>=endAt){endAt=0;prefs.edit().remove("timer_end").remove("timer_remaining").apply()};delay(250)}}
    val remain=if(running)((endAt-now+999)/1000).toInt() else (paused/1000).toInt()
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
        Text(tr("টাইমার","Timer",bn),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Spacer(Modifier.height(18.dp))
        Panel {
            Text(String.format(Locale.getDefault(),"%02d:%02d",remain/60,remain%60),fontSize=62.sp,fontWeight=FontWeight.Light,color=Violet,modifier=Modifier.align(Alignment.CenterHorizontally))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){Adjust(tr("মিনিট","MIN",bn),minutes,{minutes=it.coerceIn(0,99)});Adjust(tr("সেকেন্ড","SEC",bn),seconds,{seconds=it.coerceIn(0,59)})}
            Spacer(Modifier.height(14.dp))
            Button(onClick={
                if(isPaused){endAt=System.currentTimeMillis()+paused;paused=0;prefs.edit().putLong("timer_end",endAt).remove("timer_remaining").apply();if (!scheduleExact(context,endAt,502,"Supto Clock timer finished") && Build.VERSION.SDK_INT >= 31) context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}
                else {val duration=(minutes*60L+seconds)*1000L;if(duration>0){endAt=System.currentTimeMillis()+duration;prefs.edit().putLong("timer_end",endAt).apply();if (!scheduleExact(context,endAt,502,"Supto Clock timer finished") && Build.VERSION.SDK_INT >= 31) context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}}
            },enabled=isPaused || (!running && minutes*60+seconds>0),modifier=Modifier.fillMaxWidth()){Text(if(isPaused)tr("আবার শুরু","Resume",bn) else tr("শুরু করুন","Start timer",bn))}
            OutlinedButton(onClick={
                if(running){paused=(endAt-System.currentTimeMillis()).coerceAtLeast(0);(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending(context,502,"Supto Clock timer finished"));prefs.edit().remove("timer_end").putLong("timer_remaining",paused).apply();endAt=0}
                else {(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending(context,502,"Supto Clock timer finished"));endAt=0;paused=0;prefs.edit().remove("timer_end").remove("timer_remaining").apply()}
            },modifier=Modifier.fillMaxWidth()){Text(if(running)tr("বিরতি","Pause",bn) else tr("রিসেট","Reset",bn))}
        }
    }
}
@Composable private fun Adjust(label:String,v:Int,change:(Int)->Unit){Column(horizontalAlignment=Alignment.CenterHorizontally){Text(label,fontSize=11.sp);Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick={change(v-1)}){Text("−",fontSize=24.sp)};Text(v.toString().padStart(2,'0'),fontSize=24.sp,fontWeight=FontWeight.SemiBold);TextButton(onClick={change(v+1)}){Text("+",fontSize=24.sp)}}}}
@Composable private fun StopwatchScreen(bn:Boolean) {
    var elapsed by remember{mutableLongStateOf(0L)};var running by remember{mutableStateOf(false)};var started by remember{mutableLongStateOf(0L)};var laps by remember{mutableStateOf(listOf<Long>())}
    LaunchedEffect(running){while(running){elapsed=SystemClock.elapsedRealtime()-started;delay(40)}}
    Column(Modifier.fillMaxSize().padding(top=28.dp),horizontalAlignment=Alignment.CenterHorizontally){Text(tr("স্টপওয়াচ","Stopwatch",bn),style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold);Spacer(Modifier.height(28.dp))
        Panel {Text(String.format(Locale.getDefault(),"%02d:%02d.%02d",elapsed/60000,(elapsed/1000)%60,(elapsed%1000)/10),fontSize=46.sp,fontWeight=FontWeight.Light,color=Violet,modifier=Modifier.align(Alignment.CenterHorizontally));Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Button(onClick={if(running)running=false else{started=SystemClock.elapsedRealtime()-elapsed;running=true}},modifier=Modifier.weight(1f)){Text(if(running)tr("থামান","Pause",bn) else tr("শুরু","Start",bn))};OutlinedButton(onClick={if(running)laps=laps+elapsed},modifier=Modifier.weight(1f)){Text(tr("ল্যাপ","Lap",bn))};OutlinedButton(onClick={running=false;elapsed=0;laps=emptyList()},modifier=Modifier.weight(1f)){Text(tr("রিসেট","Reset",bn))}}
        };LazyColumn{items(laps.size){i->Text("${tr("ল্যাপ","Lap",bn)} ${i+1}     "+String.format(Locale.getDefault(),"%02d:%02d.%02d",laps[i]/60000,(laps[i]/1000)%60,(laps[i]%1000)/10),modifier=Modifier.fillMaxWidth().padding(10.dp))}}
    }
}
