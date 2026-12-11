package com.sokkarmama.app.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.Contact
import com.sokkarmama.app.data.Meal
import com.sokkarmama.app.data.Medicine
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.reminders.Reminders
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.Chip
import com.sokkarmama.app.ui.IconBubble
import com.sokkarmama.app.ui.Note
import com.sokkarmama.app.ui.Screen
import java.util.UUID

private val CaregiverChip: @Composable () -> Unit = { Chip("Caregiver", C.Teal, C.TealTint) }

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
            Text(if (creating) "Create a 4-digit PIN for Settings" else "Enter your 4-digit PIN", fontSize = 16.sp, color = C.Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(vertical = 18.dp)) {
                repeat(4) { i ->
                    Box(Modifier.size(18.dp).clip(CircleShape).background(if (i < entered.length) C.Teal else C.Line))
                }
            }
            if (error) Text("Wrong PIN, try again", color = C.RedText, fontSize = 15.sp)
        }
        Keypad(onDigit = { digit(it) }, onDelete = { entered = entered.dropLast(1) }, ltr = true)
    }
}

@Composable
fun SettingsScreen(
    onLock: () -> Unit,
    onEditMedicine: (String) -> Unit,
    onFamily: () -> Unit,
    onVoiceTest: () -> Unit
) {
    val d by Store.data.collectAsState()
    val context = LocalContext.current
    Screen(title = "Settings", rtl = false, trailing = CaregiverChip, bottom = {
        BigButton("Lock & return to Mom's app", {
            Store.update { it.copy(onboarded = true) }
            Reminders.scheduleAll(context)
            onLock()
        }, height = 56.dp, fontSize = 17)
        Note("Open again with a long press on the greeting + PIN")
    }) {
        Section("MOM'S DISPLAY & VOICE")
        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Text size", fontSize = 16.sp, modifier = Modifier.weight(1f))
                listOf(1.0f to "A", 1.15f to "A+", 1.3f to "A++").forEach { (v, l) ->
                    Spacer(Modifier.width(6.dp))
                    Pill(l, d.textScale == v) { Store.update { it.copy(textScale = v) } }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Voice speed", fontSize = 16.sp, modifier = Modifier.weight(1f))
                Pill("Slow", d.speechRate < 0.9f) { Store.update { it.copy(speechRate = 0.8f) } }
                Spacer(Modifier.width(6.dp))
                Pill("Normal", d.speechRate >= 0.9f) { Store.update { it.copy(speechRate = 1.0f) } }
            }
        }

        Section("HEALTH & CARE")
        CardBox {
            Stepper("Low sugar alert below (mg/dL)", d.lowLimit, 50, 100, 5) { v -> Store.update { it.copy(lowLimit = v) } }
            Stepper("High sugar above (mg/dL)", d.highLimit, 120, 300, 10) { v -> Store.update { it.copy(highLimit = v) } }
            Stepper("Tea sugar target (pieces/day)", d.teaTarget, 0, 20, 1) { v -> Store.update { it.copy(teaTarget = v) } }
            Text("Set these numbers with her doctor.", fontSize = 13.sp, color = C.Muted)
        }

        Section("MEDICINES")
        CardBox {
            if (d.medicines.isEmpty()) Text("No medicines yet.", color = C.Muted)
            d.medicines.forEach { m ->
                Surface(onClick = { onEditMedicine(m.id) }, color = C.White) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("${m.dose} · ${m.times.joinToString(", ")} · ${m.meal.english} · ${m.pills} left", fontSize = 13.sp, color = C.Muted)
                        }
                        Text("›", fontSize = 20.sp, color = C.Muted)
                    }
                }
                HorizontalDivider(color = C.Line)
            }
            BigButton("+ Add a medicine", { onEditMedicine("new") }, outlined = true, height = 48.dp, fontSize = 15)
        }

        Section("FAMILY, VOICE & TESTING")
        CardBox {
            LinkRow("Family numbers (${d.family.size})", onFamily)
            HorizontalDivider(color = C.Line)
            LinkRow("Re-run voice test" + if (d.voiceScore >= 0) " · last ${d.voiceScore}%" else "", onVoiceTest)
            HorizontalDivider(color = C.Line)
            LinkRow("Test a reminder in 10 seconds") { testReminder(context) }
        }
    }
}

private fun testReminder(context: Context) {
    val med = Store.data.value.medicines.firstOrNull() ?: return
    val time = med.times.firstOrNull() ?: return
    Reminders.schedule(context, "snooze", med.id, time, System.currentTimeMillis() + 10_000L)
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.Muted, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun Pill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp), color = if (selected) C.Teal else C.Soft) {
        Text(label, color = if (selected) C.White else C.Ink, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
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
private fun LinkRow(label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = C.White) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Text("›", fontSize = 20.sp, color = C.Muted)
        }
    }
}

@Composable
fun MedicineEditScreen(medId: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val existing = Store.data.value.medicines.firstOrNull { it.id == medId }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var dose by remember { mutableStateOf(existing?.dose ?: "") }
    var times by remember { mutableStateOf(existing?.times?.joinToString(", ") ?: "08:00") }
    var meal by remember { mutableStateOf(existing?.meal ?: Meal.WITH) }
    var pills by remember { mutableStateOf(existing?.pills?.toString() ?: "30") }
    var error by remember { mutableStateOf<String?>(null) }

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
                val med = Medicine(existing?.id ?: UUID.randomUUID().toString(), name.trim(), dose.trim(), parsed.filterNotNull().distinct().sorted(), meal, pills.toIntOrNull() ?: 0)
                Store.update { d -> d.copy(medicines = d.medicines.filter { it.id != med.id } + med) }
                Reminders.scheduleAll(context)
                onDone()
            }
        }
    }

    Screen(title = if (existing == null) "Add a medicine" else "Edit medicine", onBack = onDone, rtl = false, trailing = CaregiverChip, bottom = {
        error?.let { Text(it, color = C.RedText, fontSize = 14.sp) }
        BigButton("Save", { save() }, height = 56.dp, fontSize = 17)
        if (existing != null) BigButton("Delete", {
            Store.update { d -> d.copy(medicines = d.medicines.filter { it.id != existing.id }) }
            Reminders.scheduleAll(context)
            onDone()
        }, color = C.Red, outlined = true, height = 48.dp, fontSize = 15)
    }) {
        OutlinedTextField(name, { name = it }, label = { Text("Medicine name (as on the box)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(dose, { dose = it }, label = { Text("Dose, exactly as prescribed — e.g. حبة وحدة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(times, { times = it }, label = { Text("Times (24h clock), e.g. 08:00, 14:00") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("Take it", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = C.Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Meal.entries.forEach { m -> Pill(m.english, meal == m) { meal = m } }
        }
        OutlinedTextField(pills, { pills = it.filter { c -> c.isDigit() } }, label = { Text("Tablets in the box (for refill alerts)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text("The dose is shown and spoken to Mom as you type it, so write it in Darija if you can.", fontSize = 13.sp, color = C.Muted)
    }
}

@Composable
fun FamilyScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    Screen(title = "Family numbers", onBack = onBack, rtl = false, trailing = CaregiverChip) {
        Text("The first number is called by \"عيّطي لولادك\" and the low-sugar help screen.", fontSize = 14.sp, color = C.Muted)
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
    }
}
