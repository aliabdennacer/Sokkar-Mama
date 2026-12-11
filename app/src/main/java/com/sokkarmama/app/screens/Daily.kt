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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.Category
import com.sokkarmama.app.data.Food
import com.sokkarmama.app.data.Foods
import com.sokkarmama.app.data.verdictNow
import com.sokkarmama.app.data.Store
import com.sokkarmama.app.ui.BigButton
import com.sokkarmama.app.ui.C
import com.sokkarmama.app.ui.CardBox
import com.sokkarmama.app.ui.Chip
import com.sokkarmama.app.ui.Direction
import com.sokkarmama.app.ui.IconBubble
import com.sokkarmama.app.ui.Note
import com.sokkarmama.app.ui.Screen
import com.sokkarmama.app.ui.styleOf
import com.sokkarmama.app.voice.Speaker

@Composable
fun HabitsScreen(onBack: () -> Unit, onTea: () -> Unit, onRecipes: () -> Unit) {
    val d by Store.data.collectAsState()
    val today = Store.today()
    val walk = d.counters["$today|walk"] ?: 0
    val water = d.counters["$today|water"] ?: 0
    val feet = d.counters["$today|feet"] ?: 0
    val done = listOf(walk > 0, water >= 6, feet > 0).count { it }

    Screen(title = "عادات اليوم", onBack = onBack) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(progress = { done / 3f }, modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)), color = C.Teal, trackColor = C.Line)
            Spacer(Modifier.width(12.dp))
            Text("درتي $done من 3", color = C.Teal, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
        CardBox(color = if (walk > 0) C.GreenTint else C.White) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(Icons.AutoMirrored.Filled.DirectionsWalk, C.GreenText, C.White)
                Spacer(Modifier.width(14.dp))
                Text("تسارّي 10 دقايق من بعد الماكلة", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
            if (walk > 0) Text("درتيها، برافو!", color = C.GreenText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            else BigButton("تساريت", { Store.setCounter("walk", 1) }, icon = Icons.Filled.Check, height = 52.dp, fontSize = 17)
        }
        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(Icons.Filled.WaterDrop, C.Teal, C.TealTint)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("شربي الما", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("شربتي $water كيسان من 6", fontSize = 14.sp, color = C.Muted)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(6) { i ->
                    Box(Modifier.size(width = 26.dp, height = 36.dp).clip(RoundedCornerShape(6.dp, 6.dp, 10.dp, 10.dp)).background(if (i < water) Color(0xFF4C9A92) else C.Line))
                }
                Spacer(Modifier.weight(1f))
                BigButton("+ كاس", { Store.setCounter("water", water + 1) }, Modifier.width(96.dp), height = 48.dp, fontSize = 16)
            }
        }
        CardBox {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(Icons.Filled.Visibility, C.SaffronText, C.SaffronTint)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("شوفي رجليك", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("شي جرح، ولا حمورية، ولا نفخة؟", fontSize = 14.sp, color = C.Muted)
                }
            }
            when (feet) {
                0 -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BigButton("كلشي مزيان", { Store.setCounter("feet", 1) }, Modifier.weight(1f), height = 52.dp, fontSize = 16)
                    BigButton("كاين شي حاجة", { Store.setCounter("feet", 2) }, Modifier.weight(1f), color = C.Red, outlined = true, height = 52.dp, fontSize = 16)
                }
                1 -> Text("مزيان، الله يحفظك", color = C.GreenText, fontWeight = FontWeight.SemiBold)
                else -> Text("قولي لولادك ولا للطبيب باش يشوفوها", color = C.RedText, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("أتاي ديالك", onTea, Modifier.weight(1f), color = C.SaffronTint, textColor = C.SaffronText, icon = Icons.Filled.Coffee, height = 56.dp, fontSize = 16)
            BigButton("بدّلي الماكلة", onRecipes, Modifier.weight(1f), color = C.TealTint, textColor = C.TealDark, icon = Icons.Filled.Restaurant, height = 56.dp, fontSize = 16)
        }
    }
}

@Composable
fun TeaScreen(onBack: () -> Unit) {
    val d by Store.data.collectAsState()
    val pieces = d.counters["${Store.today()}|tea"] ?: 0
    val tip = "زيدي النعناع والشيبة، كيعطيو لأتاي بنة وما كتحسيش بقلة السكر"
    Screen(title = "أتاي ديالك", onBack = onBack) {
        CardBox {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("شحال من قطعة سكر درتي فالبراد اليوم؟", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Direction(rtl = false) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        RoundButton("−") { Store.setCounter("tea", pieces - 1) }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$pieces", fontSize = 60.sp, fontWeight = FontWeight.Bold, color = if (pieces <= d.teaTarget) C.Teal else C.AmberText)
                            Text("قطع", fontSize = 15.sp, color = C.Muted)
                        }
                        RoundButton("+") { Store.setCounter("tea", pieces + 1) }
                    }
                }
                Chip("الهدف ديال هاد السيمانة: ${d.teaTarget} قطع فالنهار", C.SaffronText, C.SaffronTint)
            }
        }
        CardBox {
            Text("بشوية بشوية، سيمانة بسيمانة", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("كل سيمانة كنقّصو قطعة وحدة، حتى يولّي أتاي خفيف على السكر. ولادك كيبدّلو الهدف من الإعدادات.", fontSize = 15.sp, color = C.Muted, lineHeight = 24.sp)
        }
        CardBox(color = C.TealTint, onClick = { Speaker.speak(tip) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(C.Teal), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "سمعي", tint = C.White)
                }
                Spacer(Modifier.width(12.dp))
                Text(tip, fontSize = 16.sp, lineHeight = 26.sp)
            }
        }
    }
}

@Composable
private fun RoundButton(label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = C.TealTint, modifier = Modifier.size(64.dp)) {
        Box(contentAlignment = Alignment.Center) { Text(label, fontSize = 34.sp, color = C.Teal, fontWeight = FontWeight.SemiBold) }
    }
}

private val recipes = listOf(
    Triple("الحريرة الخفيفة", "قللي الفارينة والشعرية، وزيدي العدس والحمص", "دير الحريرة بالعدس والحمص بزاف، وقللي الفارينة والشعرية. زلافة وحدة، بلا شباكية."),
    Triple("كسكسو بلبولة", "بلبولة ديال الشعير بلاصة الكسكسو البيض، مع الخضرة بزاف", "دير الكسكسو ببلبولة ديال الشعير، وزيد الخضرة بزاف. قد الكف من الكسكسو برك."),
    Triple("طاجين الخضرة", "خضرة بزاف وبطاطا قليلة، بالدجاج ولا الحوت", "طاجين بالخضرة بزاف، بطاطا قليلة، مع الدجاج ولا الحوت. نص خبزة ديال الشعير."),
    Triple("المسمّن الصغير", "بالفارينة الكاملة، صغير، بلا عسل، مع بيضة", "مسمّن صغير بالفارينة الكاملة، بلا عسل، مع بيضة وكاس ديال أتاي بلا سكر.")
)

@Composable
fun RecipesScreen(onBack: () -> Unit) {
    Screen(title = "بدّلي الماكلة", onBack = onBack) {
        Text("نفس الماكلة اللي كتبغي، غير بطريقة خفيفة على السكر.", fontSize = 17.sp, color = C.Muted, lineHeight = 27.sp)
        recipes.forEach { (title, sub, spoken) ->
            CardBox(padding = 14.dp, onClick = { Speaker.speak(spoken) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(Icons.Filled.Restaurant, C.Teal, C.TealTint)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text(sub, fontSize = 14.sp, color = C.Muted, lineHeight = 22.sp)
                    }
                    Box(Modifier.size(44.dp).clip(CircleShape).background(C.Teal), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "سمعي الطريقة", tint = C.White)
                    }
                }
            }
        }
        CardBox(color = C.SaffronTint) {
            Text("الوصفات خاصهم يراجعهم الطبيب ولا أخصائي التغذية قبل ما تبداي بيهم.", fontSize = 14.sp, color = C.SaffronText)
        }
    }
}

@Composable
fun GiSearchScreen(start: Category, onBack: () -> Unit, onVoice: () -> Unit, onOpen: (Food) -> Unit) {
    var tab by remember { mutableStateOf(start) }
    Screen(title = "شحال كيطلّع السكر؟", onBack = onBack) {
        Surface(onClick = onVoice, shape = RoundedCornerShape(22.dp), color = C.Teal, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(C.White), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = C.Teal)
                }
                Spacer(Modifier.width(14.dp))
                Text("قولي سمية الفاكهة ولا الخضرة", color = C.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(Category.FRUIT, Category.VEG, Category.LEGUME).forEach { c ->
                BigButton(c.darija, { tab = c }, Modifier.weight(1f), color = if (tab == c) C.Ink else C.White, textColor = if (tab == c) C.White else C.Ink, height = 46.dp, fontSize = 16)
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = C.White, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(Modifier.fillMaxWidth().background(Color(0xFFF7F5F1)).padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(tab.darija, Modifier.weight(1f), fontSize = 13.sp, color = C.Muted, fontWeight = FontWeight.SemiBold)
                    Text("المؤشر", Modifier.width(64.dp), fontSize = 13.sp, color = C.Muted, fontWeight = FontWeight.SemiBold)
                    Text("السكر", Modifier.width(110.dp), fontSize = 13.sp, color = C.Muted, fontWeight = FontWeight.SemiBold)
                }
                Foods.inCategory(tab).forEach { f ->
                    val s = styleOf(f.verdictNow())
                    Surface(onClick = { onOpen(f) }, color = C.White) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(f.name, Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.Medium)
                            Text(f.gi?.toString() ?: "—", Modifier.width(64.dp), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Box(Modifier.width(110.dp)) { Chip(s.chip, s.text, s.tint) }
                        }
                    }
                }
            }
        }
        Note("المؤشر الجلايسيمي: تحت 55 مزيان، 56 حتى 69 متوسط، 70 وفوق كيطلّع السكر بالزربة. شحال كتاكلي حتى هو مهم.")
    }
}

@Composable
fun GiResultScreen(food: Food, onBack: () -> Unit, onAnother: () -> Unit) {
    val s = styleOf(food.verdictNow())
    val spoken = "${food.name}. ${food.reason} ${food.tip}"
    androidx.compose.runtime.LaunchedEffect(food.id) { Speaker.speak(spoken) }
    Screen(onBack = onBack, bottom = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("سمعي", { Speaker.speak(spoken) }, Modifier.weight(1f), outlined = true, height = 58.dp, fontSize = 17)
            BigButton("وحدة أخرى", onAnother, Modifier.weight(1f), icon = Icons.Filled.Mic, height = 58.dp, fontSize = 17)
        }
    }) {
        // Photo placeholder: add one picture per food in res/drawable (e.g. food_watermelon.webp) and show it here.
        Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(24.dp)).background(s.tint), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Restaurant, contentDescription = null, tint = s.color, modifier = Modifier.size(72.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(food.name, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(food.french, fontSize = 14.sp, color = C.Muted)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(food.gi?.toString() ?: "—", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = s.color)
                Chip(s.label, s.text, s.tint)
            }
        }
        if (food.gi != null) GiGauge(food.gi)
        CardBox { Text(food.reason, fontSize = 17.sp, lineHeight = 28.sp) }
        CardBox(color = C.SaffronTint) {
            Text("شحال تاكلي:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C.SaffronText)
            Text(food.tip, fontSize = 17.sp, lineHeight = 27.sp)
        }
    }
}

@Composable
private fun GiGauge(gi: Int) {
    Direction(rtl = false) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.fillMaxWidth().height(24.dp)) {
                Row(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp))) {
                    Box(Modifier.weight(55f).height(14.dp).background(C.Green))
                    Box(Modifier.weight(15f).height(14.dp).background(C.Amber))
                    Box(Modifier.weight(30f).height(14.dp).background(C.Red))
                }
                val f = gi.coerceIn(1, 99) / 100f
                Row(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.weight(f))
                    Box(Modifier.width(4.dp).height(24.dp).clip(RoundedCornerShape(2.dp)).background(C.Ink))
                    Spacer(Modifier.weight(1f - f))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("0", "55", "70", "100").forEach { Text(it, fontSize = 12.sp, color = C.Muted) }
            }
        }
    }
}
