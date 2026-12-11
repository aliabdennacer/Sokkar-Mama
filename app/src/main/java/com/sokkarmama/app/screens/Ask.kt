package com.sokkarmama.app.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.Food
import com.sokkarmama.app.data.Foods
import com.sokkarmama.app.data.verdictNow
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.IconBubble
import com.sokkarmama.app.ui.Legend
import com.sokkarmama.app.ui.Note
import com.sokkarmama.app.ui.Screen
import com.sokkarmama.app.ui.styleOf
import com.sokkarmama.app.voice.Speaker
import com.sokkarmama.app.voice.rememberRecognizer

/**
 * Listening screen. Starts the microphone straight away; when speech ends it looks for a food
 * in what was heard and calls [onFound] or [onNotFound].
 */
@Composable
fun ListenScreen(onCancel: () -> Unit, onFound: (Food, String) -> Unit, onNotFound: (String) -> Unit) {
    val rec = rememberRecognizer()
    LaunchedEffect(Unit) { Speaker.stop(); rec.start() }
    val results = rec.results.value
    val error = rec.error.value
    LaunchedEffect(results, error) {
        if (results != null) {
            val all = results + rec.partial.value
            val food = Foods.match(all)
            val heard = results.firstOrNull() ?: rec.partial.value
            if (food != null) onFound(food, heard) else onNotFound(heard)
        } else if (error != null) {
            onNotFound(rec.partial.value)
        }
    }
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.9f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "scale"
    )

    Screen(background = C.Teal, bottom = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("بلاش", onCancel, Modifier.weight(1f), color = Color2.TealMid, fontSize = 19)
            BigButton("ساليت", { rec.stop() }, Modifier.weight(2f), color = C.White, textColor = C.Teal, icon = Icons.Filled.Check, fontSize = 21)
        }
    }) {
        Spacer(Modifier.size(12.dp))
        Text("راني كنسمعك…", color = C.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("هضري بشوية، ومنين تسالي ورّكي على «ساليت»", color = C.TealTint, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(230.dp).scale(if (rec.listening.value) pulse + rec.level.value * 0.1f else 1f).clip(CircleShape).background(Color2.TealMid),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(130.dp).clip(CircleShape).background(C.White), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = C.Teal, modifier = Modifier.size(56.dp))
                }
            }
        }
        if (rec.partial.value.isNotBlank()) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color2.TealMid).padding(18.dp)) {
                Text(rec.partial.value, color = C.White, fontSize = 21.sp)
            }
        }
        if (!rec.available) Text("التيليفون ما فيهش خدمة الصوت", color = C.White, fontSize = 16.sp)
    }
}

private object Color2 {
    val TealMid = androidx.compose.ui.graphics.Color(0xFF1C6B63)
}

@Composable
fun VerdictScreen(food: Food, heard: String, onBack: () -> Unit, onAgain: () -> Unit) {
    val s = styleOf(food.verdictNow())
    val spoken = "${s.label}. ${food.reason} ${food.tip}"
    LaunchedEffect(food.id) { Speaker.speak(spoken) }
    Screen(title = "واش هادا مزيان ليا؟", onBack = onBack, bottom = {
        BigButton("سوّليني على شي حاجة أخرى", onAgain, icon = Icons.Filled.Mic)
        Note("هادي غير نصيحة، الكلمة الأخيرة للطبيب ديالك")
    }) {
        if (heard.isNotBlank()) {
            Column(
                Modifier.clip(RoundedCornerShape(20.dp)).background(C.TealTint).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("قلتي:", fontSize = 13.sp, color = C.Muted)
                Text(heard, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onAgain, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Text("ماشي هادشي اللي قلتي؟ عاودي", color = C.Teal, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        CardBox {
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(s.color))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(60.dp).clip(CircleShape).background(s.tint), contentAlignment = Alignment.Center) {
                    Icon(s.icon, contentDescription = null, tint = s.color, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(food.name, fontSize = 15.sp, color = C.Muted)
                    Text(s.label, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = s.text)
                }
            }
            Text(food.reason, fontSize = 18.sp, lineHeight = 30.sp)
            if (food.gi != null) Text("المؤشر الجلايسيمي: ${food.gi}", fontSize = 14.sp, color = C.Muted)
            BigButton("سمعي الجواب", { Speaker.speak(spoken) }, outlined = true, icon = Icons.AutoMirrored.Filled.VolumeUp, height = 52.dp, fontSize = 17)
        }
        CardBox(color = C.GreenTint) {
            Text(if (food.verdictNow().name == "RED") "بلاصتو، تقدري:" else "نصيحة صغيرة:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.GreenText)
            Text(food.tip, fontSize = 17.sp, lineHeight = 28.sp)
        }
        Legend()
    }
}

@Composable
fun NotUnderstoodScreen(heard: String, onBack: () -> Unit, onRetry: () -> Unit, onPick: (String) -> Unit, onFruits: () -> Unit) {
    LaunchedEffect(Unit) { Speaker.speak("سمحي ليا، ما فهمتكش مزيان. عاودي قوليها بشوية.") }
    Screen(onBack = onBack, bottom = {
        BigButton("عاودي قوليها بشوية", onRetry, icon = Icons.Filled.Mic)
    }) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            IconBubble(Icons.Filled.Help, C.SaffronText, C.SaffronTint, 72.dp)
            Text("سمحي ليا، ما فهمتكش مزيان", fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (heard.isNotBlank()) Text("سمعت: «$heard»", fontSize = 16.sp, color = C.Muted, textAlign = TextAlign.Center)
        }
        Text("ولا ختاري من هنا:", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PickTile("الخبز", Icons.Filled.BakeryDining, Modifier.weight(1f)) { onPick("bread") }
            PickTile("الفاكهة", Icons.Filled.Spa, Modifier.weight(1f)) { onFruits() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PickTile("الحلويات", Icons.Filled.Cake, Modifier.weight(1f)) { onPick("sweets") }
            PickTile("أتاي", Icons.Filled.Coffee, Modifier.weight(1f)) { onPick("tea") }
        }
    }
}

@Composable
private fun PickTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(20.dp), color = C.White, modifier = modifier) {
        Column(Modifier.padding(vertical = 18.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = C.Teal, modifier = Modifier.size(34.dp))
            Text(label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
