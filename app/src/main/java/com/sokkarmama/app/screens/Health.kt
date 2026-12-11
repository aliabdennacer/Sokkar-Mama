package com.sokkarmama.app.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.core.content.FileProvider
import com.sokkarmama.app.data.MeterReader
import java.io.File
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.reminders.Reminders
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.Chip
import com.sokkarmama.app.ui.IconBubble
import com.sokkarmama.app.ui.Note
import com.sokkarmama.app.ui.Screen
import com.sokkarmama.app.voice.Speaker
import kotlinx.coroutines.delay

@Composable
fun MedicineScreen(medId: String, time: String, onDone: () -> Unit) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    val med = d.medicines.firstOrNull { it.id == medId }
    if (med == null) {
        Screen(onBack = onDone) { Text("هاد الدوا ما بقاش كاين", fontSize = 20.sp) }
        return
    }
    val spoken = "جا وقت الدوا. ${med.name}. ${med.dose}. ${med.meal.darija}."
    LaunchedEffect(medId, time) { Speaker.speak(spoken) }
    val taken = Store.isTaken(medId, time)

    Screen(background = C.TealTint, bottom = {
        BigButton(if (taken) "شربتيه، الله يعطيك الصحة" else "شربتو", {
            if (!taken) Store.markTaken(medId, time)
            onDone()
        }, icon = Icons.Filled.Check, height = 76.dp, fontSize = 24)
        if (!taken) BigButton("فكّرني من بعد 10 دقايق", {
            Reminders.schedule(context, "snooze", medId, time, System.currentTimeMillis() + 10 * 60_000L)
            onDone()
        }, color = C.White, textColor = C.Ink, icon = Icons.Filled.Snooze, height = 56.dp, fontSize = 18)
        Note("إلا ما ورّكتيش، غادي نعاودو نفكّروك من بعد نص ساعة")
    }) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Chip("جا وقت الدوا", C.Teal, C.White)
            Text(time, fontSize = 60.sp, fontWeight = FontWeight.Bold, color = C.Teal)
            val boxPhoto = remember(medId) { medPhoto(context, medId) }
            if (boxPhoto != null) Image(boxPhoto.asImageBitmap(), contentDescription = "علبة الدوا", contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(22.dp)))
            else IconBubble(Icons.Filled.Medication, C.Teal, C.White, 140.dp)
            Text(med.name, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("${med.dose} · ${med.meal.darija}", fontSize = 20.sp, color = C.Ink, textAlign = TextAlign.Center)
            BigButton("عاودي سمعي", { Speaker.speak(spoken) }, color = C.White, textColor = C.Teal, icon = Icons.AutoMirrored.Filled.VolumeUp, height = 48.dp, fontSize = 16, modifier = Modifier.width(200.dp))
            if (med.pills in 1..7) Chip("بقاو ليك ${med.pills} حبات، خاصك تشري علبة جديدة", C.SaffronText, C.SaffronTint)
        }
    }
}

@Composable
fun GlucoseScreen(onBack: () -> Unit, onLow: () -> Unit) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    var value by remember { mutableStateOf("") }
    var after by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf<Int?>(null) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var reading by remember { mutableStateOf(false) }
    var detected by remember { mutableStateOf<Int?>(null) }
    var notFound by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    val photoUri = remember {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        FileProvider.getUriForFile(context, context.packageName + ".files", File(dir, "meter.jpg"))
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) {
            photo = MeterReader.preview(context, photoUri)
            reading = true; detected = null; notFound = false; editing = false
            Speaker.speak("دقيقة، كنقرا الرقم")
            MeterReader.read(context, photoUri) { v ->
                reading = false
                if (v != null) {
                    detected = v; value = v.toString()
                    Speaker.speak("قريت $v. واش هادا هو الرقم اللي فالماكينة؟")
                } else {
                    notFound = true
                    Speaker.speak("ما قدرتش نقرا الرقم. عاودي صوّري، ولا كتبيه.")
                }
            }
        }
    }
    fun takePhoto() {
        try { camera.launch(photoUri) } catch (e: Exception) { notFound = true }
    }
    fun save() {
        val v = value.toIntOrNull() ?: return
        if (v < 20 || v > 600) return
        Store.addReading(v, after)
        if (v < d.lowLimit) onLow() else saved = v
    }

    val s = saved
    if (s != null) {
        val ok = s in d.lowLimit..d.highLimit
        val msg = if (ok) "مزيان، السكر فالحدود اللي عطاك الطبيب" else "السكر طالع شوية. شربي الما، تسارّي، وإلا بقى طالع عيّطي لولادك ولا للطبيب."
        LaunchedEffect(s) { Speaker.speak(msg) }
        Screen(title = "قياس السكر", onBack = onBack, bottom = { BigButton("رجعي للصفحة الأولى", onBack) }) {
            CardBox(color = if (ok) C.GreenTint else C.SaffronTint) {
                Text("$s", fontSize = 56.sp, fontWeight = FontWeight.Bold, color = if (ok) C.GreenText else C.AmberText)
                Text(msg, fontSize = 19.sp, lineHeight = 30.sp)
            }
        }
        return
    }

    val confirming = detected != null && !editing && !reading
    Screen(title = "قياس السكر", onBack = onBack, bottom = {
        if (confirming) {
            BigButton("إيه، صحيح", { save() }, icon = Icons.Filled.Check, height = 64.dp, fontSize = 21)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("لا، نبدّلو", { editing = true }, Modifier.weight(1f), color = C.Soft, textColor = C.Ink, height = 54.dp, fontSize = 17)
                BigButton("عاودي صوّري", { takePhoto() }, Modifier.weight(1f), color = C.Soft, textColor = C.Ink, icon = Icons.Filled.PhotoCamera, height = 54.dp, fontSize = 17)
            }
        } else if (!reading) {
            BigButton("سجّلي", { save() }, icon = Icons.Filled.Check, height = 62.dp)
        }
    }) {
        photo?.let {
            Image(it.asImageBitmap(), contentDescription = "تصويرة الماكينة", contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(22.dp)))
        }
        when {
            reading -> CardBox {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = C.Teal, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(14.dp))
                    Text("دقيقة، كنقرا الرقم…", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            confirming -> CardBox {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("قريت فالماكينة:", fontSize = 17.sp, color = C.Muted)
                    Text("$detected", fontSize = 60.sp, fontWeight = FontWeight.Bold, color = C.Teal)
                    Text("واش هادا هو الرقم اللي كاين؟", fontSize = 19.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                }
            }
            else -> {
                if (photo == null || notFound) {
                    BigButton("صوّري الماكينة ديال السكر", { takePhoto() }, color = C.SaffronTint, textColor = C.SaffronText, icon = Icons.Filled.PhotoCamera, height = 80.dp, fontSize = 19)
                }
                if (notFound) Chip("ما قدرتش نقرا الرقم. عاودي صوّري قريب، ولا كتبيه هنا", C.RedText, C.RedTint)
                Text(if (editing) "كتبي الرقم الصحيح:" else "ولا كتبي الرقم:", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                CardBox(padding = 10.dp) {
                    Text(value.ifEmpty { "—" }, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = C.Teal, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Keypad(onDigit = { if (value.length < 3) value += it }, onDelete = { value = value.dropLast(1) })
            }
        }
        if (!reading) {
            Text("قستيه:", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Toggle("قبل الماكلة", !after, Modifier.weight(1f)) { after = false }
                Toggle("من بعد الماكلة", after, Modifier.weight(1f)) { after = true }
            }
        }
    }
}

@Composable
fun Toggle(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    BigButton(label, onClick, modifier, color = if (selected) C.Teal else C.White, textColor = if (selected) C.White else C.Ink, height = 54.dp, fontSize = 17)
}

@Composable
fun Keypad(onDigit: (String) -> Unit, onDelete: () -> Unit, ltr: Boolean = false) {
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
    com.sokkarmama.app.ui.Direction(rtl = false) { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { k ->
                    when (k) {
                        "" -> Spacer(Modifier.weight(1f))
                        "⌫" -> Surface(onClick = onDelete, shape = RoundedCornerShape(18.dp), color = Color.Transparent, modifier = Modifier.weight(1f).height(64.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = if (ltr) "Delete" else "مسحي", tint = C.Ink) }
                        }
                        else -> Surface(onClick = { onDigit(k) }, shape = RoundedCornerShape(18.dp), color = C.White, modifier = Modifier.weight(1f).height(64.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text(k, fontSize = 28.sp, fontWeight = FontWeight.Medium) }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
fun LowSugarScreen(onDone: () -> Unit) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    var seconds by remember { mutableIntStateOf(15 * 60) }
    val steps = listOf(
        "كولي 3 ديال القطع ديال السكر المقرّط، ولا شربي نص كاس ديال العصير",
        "گلسي وتسنّاي ربع ساعة",
        "عاودي قيسي السكر. إلا باقي طايح، رجعي للخطوة 1"
    )
    LaunchedEffect(Unit) {
        Speaker.speak("ما تخافيش. " + steps.joinToString(". "))
        while (seconds > 0) { delay(1000); seconds -= 1 }
        Speaker.speak("دازت ربع ساعة. عاودي قيسي السكر.")
    }
    val last = d.readings.lastOrNull()
    Screen(background = C.RedTint, bottom = {
        BigButton("عيّطي لولادك دابا", { callFamily(context, d.family.firstOrNull()?.phone) }, color = C.Red, icon = Icons.Filled.Phone, height = 66.dp, fontSize = 21)
        BigButton("ولّيت مزيانة، الحمد لله", onDone, color = C.White, textColor = C.Ink, height = 56.dp, fontSize = 18)
        Note("هاد الأرقام والخطوات كيحددهم الطبيب ديالك")
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("السكر طايح", color = C.RedText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                if (last != null && last.value < d.lowLimit) Text("${last.value}", color = C.Red, fontSize = 44.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(96.dp).clip(CircleShape).background(C.White), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("%02d:%02d".format(seconds / 60, seconds % 60), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("دقايق", fontSize = 12.sp, color = C.Muted)
                }
            }
        }
        Text("ما تخافيش، ديري هادشي دابا:", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        steps.forEachIndexed { i, step ->
            CardBox(padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(C.Red), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", color = C.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(step, fontSize = 18.sp, lineHeight = 28.sp)
                }
            }
        }
    }
}

@Composable
fun WeekScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    val days = (6 downTo 0).map { Store.daysAgo(it) }
    val shortNames = listOf("حد", "تنين", "تلات", "لربع", "خميس", "جمعة", "سبت")
    val statuses = days.map { day ->
        val rs = d.readings.filter { Store.day(it.time) == day }
        when {
            rs.isEmpty() -> C.Line
            rs.any { it.value < d.lowLimit } -> C.Red
            rs.any { it.value > d.highLimit } -> C.Amber
            else -> C.Green
        }
    }
    val goodDays = statuses.count { it == C.Green }
    val expected = d.medicines.sumOf { it.times.size } * 7
    val taken = d.taken.count { t -> days.any { t.contains("|$it|") } }
    val walks = days.count { Store.counter("walk", it) > 0 }
    val lows = statuses.count { it == C.Red }
    val summary = "السكر كان مزيان $goodDays أيام من 7. شربتي الدوا $taken مرة من $expected. تساريتي $walks أيام."

    Screen(title = "السيمانة ديالك", onBack = onBack, bottom = {
        BigButton("سمعي ملخص السيمانة", { Speaker.speak(summary) }, icon = Icons.AutoMirrored.Filled.VolumeUp)
    }) {
        CardBox(color = C.GreenTint) {
            Text(if (goodDays >= 4) "برافو عليك أ ماما! السكر كان مزيان $goodDays أيام من 7" else "السكر كان مزيان $goodDays أيام من 7. يالله نزيدو شوية",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = C.GreenText, lineHeight = 30.sp)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                days.forEachIndexed { i, day ->
                    val c = java.util.Calendar.getInstance()
                    c.add(java.util.Calendar.DAY_OF_YEAR, -(6 - i))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(statuses[i]))
                        Spacer(Modifier.size(6.dp))
                        Text(shortNames[c.get(java.util.Calendar.DAY_OF_WEEK) - 1], fontSize = 12.sp, color = C.Muted)
                    }
                }
            }
        }
        StatRow(Icons.Filled.Medication, C.Teal, C.TealTint, "شربتي الدوا $taken مرة من $expected", if (expected - taken > 0) "نسيتي ${expected - taken} مرات" else "ولا مرة نسيتي")
        StatRow(Icons.AutoMirrored.Filled.DirectionsWalk, C.SaffronText, C.SaffronTint, "تساريتي $walks أيام", "زيدي نهار ولا جوج هاد السيمانة")
        if (lows > 0) StatRow(Icons.Filled.Warning, C.Red, C.RedTint, "طاح ليك السكر $lows مرة", "قولي للطبيب فالزيارة الجاية")
    }
}

@Composable
fun StatRow(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, bg: Color, title: String, sub: String) {
    CardBox(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, tint, bg)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(sub, fontSize = 14.sp, color = C.Muted)
            }
        }
    }
}
