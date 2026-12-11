package com.sokkarmama.app.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.sokkarmama.app.data.Category
import com.sokkarmama.app.data.Contact
import com.sokkarmama.app.data.Foods
import com.sokkarmama.app.data.Meal
import com.sokkarmama.app.data.Medicine
import com.sokkarmama.app.data.MeterReader
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.data.Verdict
import com.sokkarmama.app.reminders.Reminders
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.Chip
import com.sokkarmama.app.ui.IconBubble
import com.sokkarmama.app.ui.Note
import com.sokkarmama.app.ui.Screen
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// ---------- shared bits ----------

private val CaregiverBadge: @Composable () -> Unit = {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(C.TealTint).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = C.Teal, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text("Caregiver mode", color = C.Teal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Where a medicine's box photo is kept on the phone. */
fun medPhotoFile(context: Context, id: String): File =
    File(File(context.filesDir, "meds").apply { mkdirs() }, "$id.jpg")

fun medPhoto(context: Context, id: String): Bitmap? {
    val f = medPhotoFile(context, id)
    return if (f.exists()) MeterReader.preview(context, Uri.fromFile(f), 600) else null
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.Muted, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun Pill(label: String, selected: Boolean, size: Int = 15, color: androidx.compose.ui.graphics.Color = C.Teal, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(12.dp), color = if (selected) color else C.Soft) {
        Text(label, color = if (selected) C.White else C.Ink, fontSize = size.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
    }
}

@Composable
private fun Stepper(label: String, value: Int, min: Int, max: Int, step: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Pill("−", false) { onChange((value - step).coerceAtLeast(min)) }
        Text("$value", fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(52.dp))
        Pill("+", false) { onChange((value + step).coerceAtMost(max)) }
    }
}

@Composable
private fun LinkRow(label: String, trailing: String? = null, last: Boolean = false, onClick: () -> Unit) {
    Surface(onClick = onClick, color = C.White) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            if (trailing != null) Text(trailing, fontSize = 13.sp, color = C.Teal, fontWeight = FontWeight.SemiBold)
            else Text("›", fontSize = 20.sp, color = C.Muted)
        }
    }
    if (!last) HorizontalDivider(color = CgColors.Divider)
}

private object CgColors { val Divider = androidx.compose.ui.graphics.Color(0xFFF0ECE5) }

// ---------- PIN ----------

@Composable
fun PinScreen(onCancel: () -> Unit, onUnlocked: () -> Unit) {
    val d by Store.data.collectAsState()
    val creating = d.pin.isEmpty()
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    fun digit(k: String) {
        if (entered.length >= 4) return
        entered += k
        error = false
        if (entered.length == 4) {
            if (creating) {
                val pin = entered
                Store.update { it.copy(pin = pin) }
                onUnlocked()
            } else if (entered == d.pin) onUnlocked()
            else { error = true; entered = "" }
        }
    }

    Screen(onBack = onCancel, rtl = false) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            IconBubble(Icons.Filled.Lock, C.Teal, C.TealTint, 64.dp)
            Text("Caregiver access", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(if (creating) "Create a 4-digit PIN to open Settings" else "Enter your 4-digit PIN to open Settings", fontSize = 16.sp, color = C.Muted, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(vertical = 18.dp)) {
                repeat(4) { i -> Box(Modifier.size(18.dp).clip(CircleShape).background(if (i < entered.length) C.Teal else C.Line)) }
            }
            if (error) Text("Wrong PIN, try again", color = C.RedText, fontSize = 15.sp)
        }
        Keypad(onDigit = { digit(it) }, onDelete = { entered = entered.dropLast(1) }, ltr = true)
    }
}

// ---------- Settings (matches the design: display & voice, then health & care rows) ----------

@Composable
fun SettingsScreen(
    onLock: () -> Unit,
    onHealth: () -> Unit,
    onMedicines: () -> Unit,
    onFoodRules: () -> Unit,
    onFamily: () -> Unit,
    onVoiceTest: () -> Unit,
    onHomeScreen: () -> Unit,
    onReport: () -> Unit
) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    Screen(title = "Settings", rtl = false, trailing = CaregiverBadge, bottom = {
        BigButton("Lock & return to Mom's app", {
            Store.update { it.copy(onboarded = true) }
            Reminders.scheduleAll(context)
            onLock()
        }, height = 54.dp, fontSize = 17)
        Note("Open with a long press on the greeting + PIN")
    }) {
        Section("MOM'S DISPLAY & VOICE")
        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Text size", fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                listOf(Triple(1.0f, 14, "Small"), Triple(1.15f, 18, "Medium"), Triple(1.3f, 22, "Large")).forEach { (v, size, _) ->
                    Spacer(Modifier.width(6.dp))
                    Pill("A", d.textScale == v, size) { Store.update { it.copy(textScale = v) } }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Voice speed", fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Pill("Slow", d.speechRate < 0.9f) { Store.update { it.copy(speechRate = 0.8f) } }
                Spacer(Modifier.width(6.dp))
                Pill("Normal", d.speechRate >= 0.9f) { Store.update { it.copy(speechRate = 1.0f) } }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(44.dp)) {
                Text("App language", fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Text("Darija", fontSize = 15.sp, color = C.Teal, fontWeight = FontWeight.SemiBold)
            }
        }

        Section("HEALTH & CARE")
        Surface(shape = RoundedCornerShape(18.dp), color = C.White, modifier = Modifier.fillMaxWidth()) {
            Column {
                LinkRow("Health profile & sugar targets", onClick = onHealth)
                LinkRow("Medicines & times", onClick = onMedicines)
                LinkRow("Food rules (green / amber / red)", onClick = onFoodRules)
                LinkRow("Alerts & family numbers", onClick = onFamily)
                LinkRow("Voice model · re-run test", trailing = if (d.voiceScore >= 0) "${d.voiceScore}%" else null, onClick = onVoiceTest)
                LinkRow("Home screen & simple mode", onClick = onHomeScreen)
                LinkRow("Doctor report (PDF)", last = true, onClick = onReport)
            }
        }
    }
}

// ---------- Health profile & sugar targets ----------

@Composable
fun HealthSettingsScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    Screen(title = "Sugar targets", onBack = onBack, rtl = false, trailing = CaregiverBadge) {
        CardBox {
            Stepper("Low sugar below (mg/dL)", d.lowLimit, 50, 100, 5) { v -> Store.update { it.copy(lowLimit = v) } }
            Stepper("High sugar above (mg/dL)", d.highLimit, 120, 300, 10) { v -> Store.update { it.copy(highLimit = v) } }
            Stepper("Tea sugar target (pieces/day)", d.teaTarget, 0, 20, 1) { v -> Store.update { it.copy(teaTarget = v) } }
        }
        CardBox(color = C.SaffronTint) {
            Text("Set these numbers with her doctor. A reading below the low limit opens the low-sugar help screen.", fontSize = 14.sp, color = C.SaffronText)
        }
    }
}

// ---------- Medicines ----------

@Composable
fun MedicinesScreen(onBack: () -> Unit, onEdit: (String) -> Unit) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    Screen(title = "Medicines & times", onBack = onBack, rtl = false, trailing = CaregiverBadge, bottom = {
        BigButton("+ Add a medicine", { onEdit("new") }, height = 54.dp, fontSize = 17)
        BigButton("Test a reminder in 10 seconds", { testReminder(context) }, outlined = true, height = 48.dp, fontSize = 15)
    }) {
        if (d.medicines.isEmpty()) Text("No medicines yet. Add each one with a photo of its box.", color = C.Muted, fontSize = 15.sp)
        d.medicines.forEach { m ->
            val photo = remember(m.id, d.medicines) { medPhoto(context, m.id) }
            CardBox(padding = 12.dp, onClick = { onEdit(m.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (photo != null) Image(photo.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)))
                    else IconBubble(Icons.Filled.Medication, C.Teal, C.TealTint, 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(m.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("${m.dose} · ${m.times.joinToString(", ")}", fontSize = 13.sp, color = C.Muted)
                        Text("${m.meal.english} · ${m.pills} tablets left", fontSize = 13.sp, color = if (m.pills <= 7) C.AmberText else C.Muted)
                    }
                    Text("›", fontSize = 20.sp, color = C.Muted)
                }
            }
        }
    }
}

private fun testReminder(context: Context) {
    val med = Store.data.value.medicines.firstOrNull() ?: return
    val time = med.times.firstOrNull() ?: return
    Reminders.schedule(context, "snooze", med.id, time, System.currentTimeMillis() + 10_000L)
}

@Composable
fun MedicineEditScreen(medId: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val existing = remember { Store.data.value.medicines.firstOrNull { it.id == medId } }
    val id = remember { existing?.id ?: UUID.randomUUID().toString() }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var dose by remember { mutableStateOf(existing?.dose ?: "") }
    var times by remember { mutableStateOf(existing?.times?.joinToString(", ") ?: "08:00") }
    var meal by remember { mutableStateOf(existing?.meal ?: Meal.WITH) }
    var pills by remember { mutableStateOf(existing?.pills?.toString() ?: "30") }
    var error by remember { mutableStateOf<String?>(null) }
    var photoVersion by remember { mutableIntStateOf(0) }
    var reading by remember { mutableStateOf(false) }
    val photo = remember(photoVersion) { medPhoto(context, id) }
    val photoUri = remember { FileProvider.getUriForFile(context, context.packageName + ".files", medPhotoFile(context, id)) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) {
            photoVersion += 1
            // Suggest the medicine name from the biggest text on the box.
            reading = true
            suggestName(context, photoUri) { suggestion ->
                reading = false
                if (name.isBlank() && suggestion != null) name = suggestion
            }
        }
    }

    fun save() {
        val parsed = times.split(",").map { it.trim() }.filter { it.isNotEmpty() }.map { t ->
            val p = t.split(":")
            val h = p.getOrNull(0)?.toIntOrNull()
            val m = p.getOrNull(1)?.toIntOrNull() ?: 0
            if (h == null || h !in 0..23 || m !in 0..59) null else "%02d:%02d".format(h, m)
        }
        when {
            name.isBlank() -> error = "Add the medicine name"
            dose.isBlank() -> error = "Add the dose exactly as prescribed"
            parsed.isEmpty() || parsed.any { it == null } -> error = "Times must look like 08:00, 14:00"
            else -> {
                val med = Medicine(id, name.trim(), dose.trim(), parsed.filterNotNull().distinct().sorted(), meal, pills.toIntOrNull() ?: 0)
                Store.update { d -> d.copy(medicines = d.medicines.filter { it.id != med.id } + med) }
                Reminders.scheduleAll(context)
                onDone()
            }
        }
    }

    Screen(title = if (existing == null) "Add a medicine" else "Edit medicine", onBack = onDone, rtl = false, trailing = CaregiverBadge, bottom = {
        error?.let { Text(it, color = C.RedText, fontSize = 14.sp) }
        BigButton("Save", { save() }, height = 54.dp, fontSize = 17)
        if (existing != null) BigButton("Delete", {
            Store.update { d -> d.copy(medicines = d.medicines.filter { it.id != existing.id }) }
            medPhotoFile(context, existing.id).delete()
            Reminders.scheduleAll(context)
            onDone()
        }, color = C.Red, outlined = true, height = 48.dp, fontSize = 15)
    }) {
        Surface(onClick = { camera.launch(photoUri) }, shape = RoundedCornerShape(18.dp), color = Color3.Photo, modifier = Modifier.fillMaxWidth().height(170.dp)) {
            if (photo != null) {
                Image(photo.asImageBitmap(), contentDescription = "Medicine box photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(170.dp))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = C.Muted, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Photograph the medicine box", color = C.Muted, fontSize = 15.sp)
                    Text("Mom sees this photo at every reminder", color = C.Muted, fontSize = 12.sp)
                }
            }
        }
        if (photo != null) BigButton(if (reading) "Reading the box…" else "Retake photo", { camera.launch(photoUri) }, outlined = true, icon = Icons.Filled.PhotoCamera, height = 44.dp, fontSize = 14)
        OutlinedTextField(name, { name = it }, label = { Text("Medicine name (as on the box)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(dose, { dose = it }, label = { Text("Dose, exactly as prescribed — e.g. حبة وحدة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(times, { times = it }, label = { Text("Times (24h clock), e.g. 08:00, 14:00") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("Take it", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Meal.entries.forEach { m -> Pill(m.english, meal == m, 14) { meal = m } }
        }
        OutlinedTextField(pills, { pills = it.filter { c -> c.isDigit() } }, label = { Text("Tablets in the box (for refill alerts)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text("The name and dose are shown and spoken to Mom as you type them, so write the dose in Darija if you can.", fontSize = 13.sp, color = C.Muted)
    }
}

private object Color3 { val Photo = androidx.compose.ui.graphics.Color(0xFFE9E5DE) }

/** Reads the box photo and returns the tallest line of text, usually the brand name. */
private fun suggestName(context: Context, uri: Uri, onResult: (String?) -> Unit) {
    val image = try { InputImage.fromFilePath(context, uri) } catch (e: Exception) { onResult(null); return }
    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    recognizer.process(image)
        .addOnSuccessListener { text ->
            val best = text.textBlocks.flatMap { it.lines }
                .filter { it.text.count { c -> c.isLetter() } >= 3 }
                .maxByOrNull { it.boundingBox?.height() ?: 0 }
            onResult(best?.text?.trim())
        }
        .addOnFailureListener { onResult(null) }
        .addOnCompleteListener { recognizer.close() }
}

// ---------- Food rules ----------

@Composable
fun FoodRulesScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    Screen(title = "Food rules", onBack = onBack, rtl = false, trailing = CaregiverBadge) {
        Text("Change any answer Mom hears. Review the list with her doctor or dietitian.", fontSize = 14.sp, color = C.Muted)
        Category.entries.forEach { cat ->
            Section(when (cat) { Category.FRUIT -> "FRUITS"; Category.VEG -> "VEGETABLES"; Category.LEGUME -> "LEGUMES"; Category.DISH -> "DISHES, BREAD & SWEETS"; Category.DRINK -> "DRINKS" })
            Surface(shape = RoundedCornerShape(18.dp), color = C.White, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Foods.all.filter { it.category == cat }.forEach { f ->
                        val current = d.foodOverrides[f.id]?.let { runCatching { Verdict.valueOf(it) }.getOrNull() } ?: f.verdict
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(f.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(f.french + (if (f.id in d.foodOverrides) " · changed" else ""), fontSize = 12.sp, color = C.Muted)
                            }
                            listOf(Verdict.GREEN to C.Green, Verdict.AMBER to C.Amber, Verdict.RED to C.Red).forEach { (v, col) ->
                                Spacer(Modifier.width(4.dp))
                                Pill(if (v == Verdict.GREEN) "G" else if (v == Verdict.AMBER) "A" else "R", current == v, 13, col) {
                                    Store.update { s ->
                                        s.copy(foodOverrides = if (v == f.verdict) s.foodOverrides - f.id else s.foodOverrides + (f.id to v.name))
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = CgColors.Divider)
                    }
                }
            }
        }
        Text("G = كولي · A = غير شوية · R = بلاش", fontSize = 13.sp, color = C.Muted)
    }
}

// ---------- Home screen & simple mode ----------

@Composable
fun HomeScreenSettingsScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    Screen(title = "Home screen", onBack = onBack, rtl = false, trailing = CaregiverBadge) {
        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Simple mode", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Home shows only: ask about food, next medicine, sugar photo, call family and help.", fontSize = 13.sp, color = C.Muted)
                }
                Spacer(Modifier.width(10.dp))
                Switch(checked = d.simpleMode, onCheckedChange = { v -> Store.update { it.copy(simpleMode = v) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = C.Teal))
            }
        }
        CardBox(color = C.TealTint) {
            Text("Start with simple mode while she learns the app, then turn it off to show her week, habits and the food table.", fontSize = 14.sp, color = C.TealDark)
        }
    }
}

// ---------- Family ----------

@Composable
fun FamilyScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    Screen(title = "Alerts & family", onBack = onBack, rtl = false, trailing = CaregiverBadge) {
        Text("The first number is called by \"عيّطي لولادك\" and from the low-sugar help screen.", fontSize = 14.sp, color = C.Muted)
        CardBox {
            if (d.family.isEmpty()) Text("No numbers yet.", color = C.Muted)
            d.family.forEachIndexed { i, c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", fontWeight = FontWeight.Bold, color = C.Red, modifier = Modifier.width(24.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(c.phone, fontSize = 13.sp, color = C.Muted)
                    }
                    IconButton(onClick = { Store.update { s -> s.copy(family = s.family.filterIndexed { j, _ -> j != i }) } }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove ${c.name}", tint = C.Muted)
                    }
                }
            }
        }
        OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone number with country code") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        BigButton("+ Add", {
            if (name.isNotBlank() && phone.isNotBlank()) {
                val c = Contact(name.trim(), phone.trim())
                Store.update { it.copy(family = it.family + c) }
                name = ""; phone = ""
            }
        }, height = 52.dp, fontSize = 16)
        CardBox(color = C.SaffronTint) {
            Text("Alerts to your phone (missed medicine, low sugar) need an online service and come in a later version. For now Mom gets a second reminder after 30 minutes.", fontSize = 13.sp, color = C.SaffronText)
        }
    }
}

// ---------- Doctor report ----------

private data class ReportData(
    val from: String, val to: String, val count: Int, val avg: Int?, val inRange: Int?, val lows: Int,
    val taken: Int, val expected: Int
)

private fun reportData(): ReportData {
    val d = Store.data.value
    val days = (29 downTo 0).map { Store.daysAgo(it) }
    val rs = d.readings.filter { Store.day(it.time) in days }
    val expected = d.medicines.sumOf { it.times.size } * 30
    val taken = d.taken.count { t -> days.any { t.contains("|$it|") } }
    return ReportData(
        from = days.first(), to = days.last(), count = rs.size,
        avg = if (rs.isEmpty()) null else rs.sumOf { it.value } / rs.size,
        inRange = if (rs.isEmpty()) null else rs.count { it.value in d.lowLimit..d.highLimit } * 100 / rs.size,
        lows = rs.count { it.value < d.lowLimit }, taken = taken, expected = expected
    )
}

@Composable
fun ReportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val r = remember { reportData() }
    Screen(title = "Doctor report", onBack = onBack, rtl = false, trailing = CaregiverBadge, bottom = {
        BigButton("Create PDF & share", { sharePdf(context, buildPdf(context)) }, height = 56.dp, fontSize = 17)
        Note("In French, for her doctor in Morocco · last 30 days")
    }) {
        CardBox {
            ReportLine("Period", "${r.from} → ${r.to}")
            ReportLine("Average sugar", r.avg?.let { "$it mg/dL" } ?: "—")
            ReportLine("In target", r.inRange?.let { "$it %" } ?: "—")
            ReportLine("Low-sugar readings", "${r.lows}")
            ReportLine("Readings", "${r.count}")
            ReportLine("Medicines taken", if (r.expected > 0) "${r.taken} / ${r.expected}" else "—")
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String) {
    Row {
        Text(label, fontSize = 15.sp, color = C.Muted, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun buildPdf(context: Context): File {
    val d = Store.data.value
    val r = reportData()
    val doc = PdfDocument()
    val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
    val c = page.canvas
    val title = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF0F5C55.toInt(); isAntiAlias = true }
    val h2 = Paint().apply { textSize = 13f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF1F2A28.toInt(); isAntiAlias = true }
    val body = Paint().apply { textSize = 11f; color = 0xFF1F2A28.toInt(); isAntiAlias = true }
    val muted = Paint().apply { textSize = 9f; color = 0xFF56635F.toInt(); isAntiAlias = true }
    var y = 56f
    val x = 48f
    fun line(text: String, p: Paint = body, gap: Float = 18f) { c.drawText(text, x, y, p); y += gap }

    line("Rapport de suivi – Diabète", title, 26f)
    line("Période : ${r.from} au ${r.to} · généré le ${SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())}", muted, 28f)
    line("Glycémie", h2, 20f)
    line("Glycémie moyenne : ${r.avg?.let { "$it mg/dL" } ?: "—"}")
    line("Dans la cible (${d.lowLimit}–${d.highLimit} mg/dL) : ${r.inRange?.let { "$it %" } ?: "—"}")
    line("Hypoglycémies (< ${d.lowLimit} mg/dL) : ${r.lows}")
    line("Nombre de mesures : ${r.count}", gap = 28f)
    line("Traitement et observance", h2, 20f)
    if (d.medicines.isEmpty()) line("Aucun médicament enregistré.")
    d.medicines.forEach { m ->
        val meal = when (m.meal) { Meal.BEFORE -> "avant le repas"; Meal.WITH -> "pendant le repas"; Meal.AFTER -> "après le repas" }
        line("• ${m.name} — ${m.dose} — ${m.times.joinToString(", ")} — $meal")
    }
    line("Prises enregistrées : ${r.taken} / ${r.expected}", gap = 28f)
    line("Dernières mesures", h2, 20f)
    val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE)
    d.readings.takeLast(25).reversed().forEach { rd ->
        if (y < 790f) line("${fmt.format(Date(rd.time))}   ${rd.value} mg/dL   ${if (rd.afterMeal) "après repas" else "avant repas"}", gap = 15f)
    }
    y = 816f
    line("Rapport généré par Sokkar Mama à partir des mesures saisies par la patiente. À vérifier par le médecin traitant.", muted)
    doc.finishPage(page)
    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val file = File(dir, "rapport-diabete.pdf")
    file.outputStream().use { doc.writeTo(it) }
    doc.close()
    return file
}

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Rapport").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
