package com.sokkarmama.app.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.AppData
import com.sokkarmama.app.data.Medicine
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.Screen
import com.sokkarmama.app.voice.Speaker
import java.util.Calendar

private val months = listOf("يناير", "فبراير", "مارس", "أبريل", "ماي", "يونيو", "يوليوز", "غشت", "شتنبر", "أكتوبر", "نونبر", "دجنبر")
private val weekdays = listOf("الحد", "الثنين", "الثلاث", "الربع", "الخميس", "الجمعة", "السبت")

val dailyTips = listOf(
    "تسارّي 10 دقايق من بعد الماكلة",
    "شربي الما بزاف، ماشي العصير",
    "بداي الماكلة بالشلاضة ولا الخضرة",
    "شوفي رجليك كل نهار",
    "نقّصي السكر فأتاي بشوية بشوية",
    "خبز الشعير أحسن من الخبز البيض",
    "ما تنسايش الدوا فوقتو"
)

fun darijaDate(): String {
    val c = Calendar.getInstance()
    return "${weekdays[c.get(Calendar.DAY_OF_WEEK) - 1]} ${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]}"
}

/** Next medicine time today that hasn't been taken yet. */
fun nextDose(d: AppData): Pair<Medicine, String>? {
    val now = Calendar.getInstance()
    val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val all = d.medicines.flatMap { m -> m.times.map { m to it } }
        .filter { (m, t) -> !Store.isTaken(m.id, t) }
        .sortedBy { (_, t) -> t }
    // A dose up to 3 hours late still shows; otherwise the next upcoming one.
    return all.firstOrNull { (_, t) -> minutes(t) >= nowMin - 180 }
}

fun minutes(t: String): Int {
    val p = t.split(":")
    return (p.getOrNull(0)?.toIntOrNull() ?: 0) * 60 + (p.getOrNull(1)?.toIntOrNull() ?: 0)
}

fun callFamily(context: Context, phone: String?) {
    val uri = if (phone.isNullOrBlank()) Uri.parse("tel:") else Uri.parse("tel:$phone")
    context.startActivity(Intent(Intent.ACTION_DIAL, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

@Composable
fun HomeScreen(
    onAsk: () -> Unit,
    onMedicine: (String, String) -> Unit,
    onGlucose: () -> Unit,
    onWeek: () -> Unit,
    onHabits: () -> Unit,
    onFoods: () -> Unit,
    onHelp: () -> Unit,
    onCaregiver: () -> Unit
) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = if (hour < 13) "صباح الخير أ ماما" else "مساء الخير أ ماما"
    val next = nextDose(d)
    val last = d.readings.lastOrNull()
    val tip = dailyTips[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % dailyTips.size]

    Screen(bottom = {
        Surface(
            onClick = onHelp, shape = RoundedCornerShape(18.dp), color = C.RedTint,
            modifier = Modifier.fillMaxWidth().height(60.dp).border(2.dp, C.Red, RoundedCornerShape(18.dp))
        ) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = C.Red)
                Spacer(Modifier.width(10.dp))
                Text("ما حاسّاش براسي مزيانة", color = C.RedText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
        }
    }) {
        // Long-press the greeting to open caregiver mode (PIN protected).
        Column(Modifier.pointerInput(Unit) { detectTapGestures(onLongPress = { onCaregiver() }) }) {
            Text(greeting, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(darijaDate(), fontSize = 15.sp, color = C.Muted)
        }

        Surface(onClick = onAsk, shape = RoundedCornerShape(26.dp), color = C.Teal, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(88.dp).clip(CircleShape).background(C.White), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = C.Teal, modifier = Modifier.size(42.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("سوّليني على الماكلة", color = C.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("ورّكي هنا وقولي ليا شنو بغيتي تاكلي", color = C.TealTint, fontSize = 16.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CardBox(Modifier.weight(1f), onClick = next?.let { { onMedicine(it.first.id, it.second) } }) {
                Text("الدوا الجاي", fontSize = 14.sp, color = C.Muted)
                if (next != null) {
                    Text(next.second, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = C.Teal)
                    Text(next.first.name, fontSize = 15.sp)
                } else {
                    Text("ما كاين والو دابا", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            CardBox(Modifier.weight(1f), onClick = onGlucose) {
                Text("آخر مرة قستي", fontSize = 14.sp, color = C.Muted)
                if (last != null) {
                    val ok = last.value in d.lowLimit..d.highLimit
                    Text("${last.value}", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (ok) Icon(Icons.Filled.Check, contentDescription = null, tint = C.GreenText, modifier = Modifier.size(18.dp))
                        Text(if (ok) "مزيان" else if (last.value < d.lowLimit) "طايح" else "طالع", color = if (ok) C.GreenText else C.RedText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else Text("ما قستيش باقي", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("صوّري ماكينة السكر", onGlucose, Modifier.weight(1f), color = C.SaffronTint, textColor = C.SaffronText, icon = Icons.Filled.PhotoCamera, height = 84.dp, fontSize = 17)
            BigButton("عيّطي لولادك", { callFamily(context, d.family.firstOrNull()?.phone) }, Modifier.weight(1f), color = C.TealTint, textColor = C.TealDark, icon = Icons.Filled.Phone, height = 84.dp, fontSize = 17)
        }

        if (!d.simpleMode) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("سيمانتي", onWeek, Modifier.weight(1f), color = C.White, textColor = C.Teal, height = 52.dp, fontSize = 15)
            BigButton("عادات اليوم", onHabits, Modifier.weight(1f), color = C.White, textColor = C.Teal, height = 52.dp, fontSize = 15)
            BigButton("جدول الماكلة", onFoods, Modifier.weight(1f), color = C.White, textColor = C.Teal, height = 52.dp, fontSize = 15)
        }

        if (!d.simpleMode) CardBox(padding = 14.dp, onClick = { Speaker.speak(tip) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(C.Teal), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "سمعي نصيحة اليوم", tint = C.White)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("نصيحة ديال اليوم", fontSize = 14.sp, color = C.Muted)
                    Text(tip, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
