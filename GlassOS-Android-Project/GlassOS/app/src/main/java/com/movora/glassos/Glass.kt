package com.movora.glassos

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun T(
    text: String, size: Int = 14, w: FontWeight = FontWeight.Normal, a: Float = 1f, m: Modifier = Modifier,
    color: Color = Color.White, align: TextAlign? = null, lines: Int = Int.MAX_VALUE, ls: Float = 0f
) = Text(
    text, m, color = color.copy(alpha = a), fontSize = size.sp, fontWeight = w, textAlign = align,
    maxLines = lines, overflow = TextOverflow.Ellipsis, letterSpacing = ls.sp
)

@Composable
fun clock(fmt: String): State<String> = produceState(initialValue = "") {
    while (true) {
        value = SimpleDateFormat(fmt, Locale.getDefault()).format(Date())
        delay(10_000)
    }
}

@Composable
fun Wallpaper(t: GlassTheme, blurDp: Dp = 0.dp) {
    Canvas(Modifier.fillMaxSize().blur(blurDp)) {
        drawRect(Brush.verticalGradient(t.sky))
        val c1 = Offset(size.width * .8f, size.height * .22f)
        drawCircle(Brush.radialGradient(listOf(t.glow.copy(alpha = .5f), Color.Transparent), center = c1, radius = size.width * .8f), radius = size.width * .8f, center = c1)
        val c2 = Offset(size.width * .1f, size.height * .88f)
        drawCircle(Brush.radialGradient(listOf(t.glow.copy(alpha = .28f), Color.Transparent), center = c2, radius = size.width * .7f), radius = size.width * .7f, center = c2)
    }
}

@Composable
fun Glass(
    s: GlassSettings, t: GlassTheme, modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(s.radius.dp), active: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val base = lerp(Color.White, t.accent, s.tint)
    val fill = if (active) t.accent.copy(alpha = .9f) else base.copy(alpha = s.transparency)
    Box(
        modifier.clip(shape).background(fill)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = .10f), Color.Transparent)))
            .border(1.dp, Color.White.copy(alpha = s.border * .5f), shape),
        content = content
    )
}

@Composable
fun StatusBar(s: GlassSettings, t: GlassTheme) {
    val time by clock("h:mm")
    val c = LocalContext.current
    val pct = remember(time) { Sys.battery(c) }
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 18.dp, vertical = 6.dp)) {
        when (s.barStyle) {
            0 -> Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                T(time, 14, FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Wifi, null, Modifier.size(16.dp), tint = Color.White)
                    T("$pct%", 12); Icon(Icons.Rounded.BatteryFull, null, Modifier.size(16.dp), tint = Color.White)
                }
            }
            1 -> Glass(s, t, Modifier.align(Alignment.Center), CircleShape) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    T(time, 13, FontWeight.SemiBold); T("$pct%", 12, a = .8f)
                }
            }
            2 -> Box(Modifier.align(Alignment.Center).clip(CircleShape).background(Color.Black).padding(horizontal = 18.dp, vertical = 5.dp)) { T(time, 12, FontWeight.Medium) }
            else -> T(time, 11, a = .7f, m = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
fun NavBar(s: GlassSettings, t: GlassTheme, tab: Int, onTab: (Int) -> Unit) {
    val items = listOf(
        "Home" to Icons.Rounded.Home, "Panel" to Icons.Rounded.Notifications,
        "Studio" to Icons.Rounded.Tune, "Themes" to Icons.Rounded.Palette,
        "Lock" to Icons.Rounded.Lock, "Widgets" to Icons.Rounded.Widgets
    )
    Glass(s, t, Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp), RoundedCornerShape(28.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceAround) {
            items.forEachIndexed { i, (n, ic) ->
                val col = if (i == tab) t.accent else Color.White.copy(alpha = .7f)
                Column(Modifier.clip(RoundedCornerShape(16.dp)).clickable { onTab(i) }.padding(horizontal = 8.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(ic, n, tint = col); T(n, 10, color = col)
                }
            }
        }
    }
}

@Composable
fun ControlCenter(s: GlassSettings, t: GlassTheme, ctls: List<Ctl>) {
    val cols = when (s.ccStyle) { 0, 2 -> 2; 3 -> 3; else -> 4 }
    val gap = if (s.ccStyle == 4) 8.dp else 10.dp
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        ctls.chunked(cols).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { CtlTile(s, t, it, Modifier.weight(1f)) }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun CtlTile(s: GlassSettings, t: GlassTheme, c: Ctl, m: Modifier) {
    val fg = if (c.on && t.accent.luminance() > .5f) Color(0xFF10151B) else Color.White
    val click = m.clickable { c.tap() }
    when (s.ccStyle) {
        0 -> Glass(s, t, click.height(92.dp), active = c.on) {
            Column(Modifier.padding(14.dp).fillMaxSize(), Arrangement.SpaceBetween) {
                Icon(c.icon, null, tint = fg); T(c.name, 13, FontWeight.Medium, color = fg)
            }
        }
        1 -> Glass(s, t, click.aspectRatio(1f), CircleShape, c.on) { Icon(c.icon, c.name, Modifier.align(Alignment.Center), tint = fg) }
        2 -> Glass(s, t, click.height(52.dp), CircleShape, c.on) {
            Row(Modifier.padding(horizontal = 16.dp).fillMaxSize(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Icon(c.icon, null, Modifier.size(20.dp), tint = fg); T(c.name, 12, color = fg, lines = 1)
            }
        }
        3 -> Glass(s, t, click.height(84.dp)) {
            Glass(s.copy(transparency = s.transparency / 2), t, Modifier.padding(6.dp).fillMaxSize(), RoundedCornerShape((s.radius * .7f).dp), c.on) {
                Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                    Icon(c.icon, null, tint = fg); T(c.name, 11, color = fg)
                }
            }
        }
        else -> Glass(s.copy(transparency = .06f, border = 0f), t, click.aspectRatio(1f), RoundedCornerShape(18.dp), c.on) {
            Icon(c.icon, c.name, Modifier.align(Alignment.Center), tint = fg)
        }
    }
}
