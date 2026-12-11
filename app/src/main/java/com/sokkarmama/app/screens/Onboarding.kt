package com.sokkarmama.app.screens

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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.Chip
import com.sokkarmama.app.ui.Note
import com.sokkarmama.app.ui.Screen
import com.sokkarmama.app.voice.Speaker
import com.sokkarmama.app.voice.rememberRecognizer
import com.sokkarmama.app.voice.wordAccuracy

/** Shared in-memory result of the voice test, shown on the caregiver results screen. */
object VoiceSession {
    data class Line(val expected: String, val heard: String, val score: Int)
    val lines = mutableStateListOf<Line>()
}

val testPhrases = listOf(
    "واش نقدر ناكل الكسكسو",
    "واش نقدر ناكل المسمن بالعسل",
    "شربت أتاي بالسكر",
    "واش البنان مزيان ليا",
    "كنحس براسي عيانة",
    "خديت الدوا ديال الصباح",
    "واش نقدر ناكل الدلاح",
    "بغيت نعيط لولدي"
)

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Screen(bottom = {
        BigButton("يالله نبداو", onStart, height = 64.dp, fontSize = 22)
        Note("أول مرة، شي واحد من ولادك يوجّد ليك التطبيق")
    }) {
        Spacer(Modifier.height(8.dp))
        Box(Modifier.align(Alignment.CenterHorizontally).size(150.dp).clip(CircleShape).background(C.TealTint), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Favorite, contentDescription = null, tint = C.Teal, modifier = Modifier.size(80.dp))
        }
        Text("مرحبا بيك أ ماما", fontSize = 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(
            "أنا معاك نعاونك فالدوا، فالماكلة وفصحتك. غير هضري معايا بالدارجة بحال العادة.",
            fontSize = 19.sp, color = C.Muted, textAlign = TextAlign.Center, lineHeight = 30.sp, modifier = Modifier.fillMaxWidth()
        )
        listOf(
            Icons.Filled.Medication to "نفكّرك بالدوا فوقتو",
            Icons.Filled.Restaurant to "نقولك شنو تاكلي وشنو تبعدي منو",
            Icons.Filled.Mic to "نسمعك ونجاوبك بالدارجة"
        ).forEach { (icon, text) ->
            CardBox(padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = C.Teal, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(14.dp))
                    Text(text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun VoiceTestScreen(onBack: () -> Unit, onDone: () -> Unit) {
    val rec = rememberRecognizer()
    var index by remember { mutableIntStateOf(0) }
    val phrase = testPhrases[index]
    val heard = rec.results.value
    val score = heard?.let { wordAccuracy(phrase, it) }

    LaunchedEffect(Unit) { VoiceSession.lines.clear() }

    fun next() {
        val h = rec.results.value
        VoiceSession.lines.removeAll { it.expected == phrase }
        VoiceSession.lines.add(VoiceSession.Line(phrase, h?.firstOrNull() ?: "", h?.let { wordAccuracy(phrase, it) } ?: 0))
        if (index < testPhrases.lastIndex) {
            index += 1
            rec.results.value = null
            rec.partial.value = ""
        } else onDone()
    }

    Screen(onBack = onBack, trailing = {
        Text("الجملة ${index + 1} من ${testPhrases.size}", fontSize = 16.sp, color = C.Muted)
    }, bottom = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("عاودي مرة أخرى", { rec.start() }, Modifier.weight(1f), color = C.Soft, textColor = C.Ink, fontSize = 17)
            BigButton(if (index < testPhrases.lastIndex) "الجملة الجاية" else "سالينا", { next() }, Modifier.weight(1.6f), fontSize = 18)
        }
    }) {
        LinearProgressIndicator(
            progress = { (index + 1f) / testPhrases.size },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = C.Teal, trackColor = C.Line
        )
        Text("خلّيني نعرف صوتك", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("سمعي الجملة، ومن بعد عاوديها بحال ملي كتهضري عادي.", fontSize = 18.sp, color = C.Muted, lineHeight = 28.sp)
        if (!rec.available) {
            CardBox(color = C.RedTint) {
                Text("This phone has no speech recognition service. Install or enable Google speech services, then try again.", color = C.RedText, fontSize = 15.sp)
            }
        }
        CardBox {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(phrase, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                BigButton("سمعي الجملة", { Speaker.speak(phrase) }, outlined = true, icon = Icons.AutoMirrored.Filled.VolumeUp, height = 52.dp, fontSize = 17)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(onClick = { rec.start() }, shape = CircleShape, color = if (rec.listening.value) C.Saffron else C.Teal, modifier = Modifier.size(104.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Mic, contentDescription = "سجّلي صوتك", tint = C.White, modifier = Modifier.size(44.dp))
                }
            }
            Text(
                when {
                    rec.listening.value -> "راني كنسمعك…"
                    heard != null -> "سمعت: ${heard.firstOrNull() ?: "والو"}"
                    else -> "ورّكي على الميكرو وهضري"
                },
                fontSize = 17.sp, color = C.Teal, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
            )
            if (rec.partial.value.isNotBlank() && heard == null) Text(rec.partial.value, fontSize = 16.sp, color = C.Muted)
            if (score != null) Chip("$score%", if (score >= 70) C.GreenText else C.AmberText, if (score >= 70) C.GreenTint else C.SaffronTint)
        }
    }
}

@Composable
fun VoiceResultsScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    val lines = VoiceSession.lines
    val avg = if (lines.isEmpty()) 0 else lines.sumOf { it.score } / lines.size
    LaunchedEffect(avg) { if (lines.isNotEmpty()) Store.update { it.copy(voiceScore = avg) } }
    Screen(title = "Voice test results", onBack = onBack, rtl = false, trailing = { Chip("Caregiver", C.Teal, C.TealTint) }, bottom = {
        BigButton("Continue", onContinue, fontSize = 18)
        Note("You can re-run this test anytime in Settings")
    }) {
        Text("${lines.size} Darija phrases · word accuracy", color = C.Muted, fontSize = 15.sp)
        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Android speech (ar-MA, on device)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("$avg%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = C.Teal)
            }
            LinearProgressIndicator(progress = { avg / 100f }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)), color = C.Teal, trackColor = C.Line)
            Text(
                "Cloud models (Gemini, Whisper, a Darija-tuned model) plug into the same test once their API keys are added, so you can compare them on her voice.",
                fontSize = 13.sp, color = C.Muted
            )
        }
        Text("Per phrase", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        lines.forEach { l ->
            CardBox(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(l.expected, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("Heard: ${l.heard.ifBlank { "—" }}", fontSize = 13.sp, color = C.Muted)
                    }
                    Chip("${l.score}%", if (l.score >= 70) C.GreenText else C.RedText, if (l.score >= 70) C.GreenTint else C.RedTint)
                }
            }
        }
        Box(Modifier.padding(bottom = 4.dp))
    }
}
