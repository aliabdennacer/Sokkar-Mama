package com.sokkarmama.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sokkarmama.app.data.Verdict

object C {
    val Teal = Color(0xFF0F5C55)
    val TealDark = Color(0xFF0A403B)
    val TealTint = Color(0xFFE3EFEC)
    val Saffron = Color(0xFFE8A33D)
    val SaffronTint = Color(0xFFFCEFD9)
    val SaffronText = Color(0xFF6A3E00)
    val Ground = Color(0xFFFBF7F1)
    val Ink = Color(0xFF1F2A28)
    val Muted = Color(0xFF56635F)
    val Line = Color(0xFFE3E0DA)
    val Soft = Color(0xFFECE8E1)
    val Green = Color(0xFF1E7B45)
    val GreenText = Color(0xFF1E6B3C)
    val GreenTint = Color(0xFFE6F4EA)
    val Amber = Color(0xFFD68A12)
    val AmberText = Color(0xFF8A5300)
    val Red = Color(0xFFB3261E)
    val RedText = Color(0xFF8E1F17)
    val RedTint = Color(0xFFFDECEA)
    val White = Color.White
}

@Composable
fun SokkarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = C.Teal, onPrimary = C.White, background = C.Ground, onBackground = C.Ink,
            surface = C.White, onSurface = C.Ink, secondary = C.Saffron
        ),
        content = content
    )
}

/** Mom's screens are right-to-left Darija; caregiver screens are left-to-right English. */
@Composable
fun Direction(rtl: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        content = content
    )
}

@Composable
fun Screen(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    rtl: Boolean = true,
    background: Color = C.Ground,
    trailing: (@Composable () -> Unit)? = null,
    bottom: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Direction(rtl) {
        Surface(color = background, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)) {
                if (title != null || onBack != null || trailing != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(C.White)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (rtl) "رجوع" else "Back", tint = C.Ink)
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        if (title != null) {
                            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = C.Ink, modifier = Modifier.weight(1f))
                        } else Spacer(Modifier.weight(1f))
                        trailing?.invoke()
                    }
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content
                )
                if (bottom != null) {
                    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = bottom)
                }
            }
        }
    }
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = C.Teal,
    textColor: Color = C.White,
    icon: ImageVector? = null,
    height: Dp = 62.dp,
    outlined: Boolean = false,
    fontSize: Int = 19
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (outlined) C.White else color,
        modifier = modifier.fillMaxWidth().height(height).let { if (outlined) it.border(2.dp, color, shape) else it }
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = if (outlined) color else textColor, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(text, color = if (outlined) color else textColor, fontSize = fontSize.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun CardBox(
    modifier: Modifier = Modifier,
    color: Color = C.White,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = color, modifier = modifier.fillMaxWidth()) {
            Column(Modifier.padding(padding), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    } else {
        Surface(shape = shape, color = color, modifier = modifier.fillMaxWidth()) {
            Column(Modifier.padding(padding), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    }
}

@Composable
fun IconBubble(icon: ImageVector, tint: Color, background: Color, size: Dp = 52.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(16.dp)).background(background), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun Chip(text: String, color: Color, background: Color) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(background).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

data class VerdictStyle(val color: Color, val text: Color, val tint: Color, val label: String, val sub: String, val icon: ImageVector, val chip: String)

fun styleOf(v: Verdict): VerdictStyle = when (v) {
    Verdict.GREEN -> VerdictStyle(C.Green, C.GreenText, C.GreenTint, "كولي", "مزيان ليك", Icons.Filled.Check, "كيطلع بشوية")
    Verdict.AMBER -> VerdictStyle(C.Amber, C.AmberText, C.SaffronTint, "غير شوية", "قللي منو", Icons.Filled.Remove, "متوسط")
    Verdict.RED -> VerdictStyle(C.Red, C.RedText, C.RedTint, "بلاش", "كيطلّع ليك السكر بالزربة", Icons.Filled.Close, "كيطلع بالزربة")
}

@Composable
fun Dot(color: Color, size: Dp = 12.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}

@Composable
fun Legend() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        listOf(C.Green to "كولي", C.Amber to "غير شوية", C.Red to "بلاش").forEach { (c, t) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Dot(c); Spacer(Modifier.width(6.dp)); Text(t, fontSize = 14.sp, color = C.Muted)
            }
        }
    }
}

@Composable
fun Note(text: String) {
    Text(text, fontSize = 13.sp, color = C.Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}
