package com.movora.glassos

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.net.Uri
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.movora.glassos.services.NItem
import com.movora.glassos.services.NotificationStore
import kotlinx.coroutines.delay

class AppInfo(val label: String, val pkg: String, val icon: ImageBitmap)

fun loadApps(c: Context): List<AppInfo> {
    val pm = c.packageManager
    val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(i, 0)
        .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm).toBitmap(96, 96).asImageBitmap()) }
        .filter { it.pkg != c.packageName }
        .sortedBy { it.label.lowercase() }
}

@Composable
fun AppIcon(s: GlassSettings, t: GlassTheme, a: AppInfo) {
    val c = LocalContext.current
    Column(Modifier.clickable { c.packageManager.getLaunchIntentForPackage(a.pkg)?.let { Sys.go(c, it) } }, horizontalAlignment = Alignment.CenterHorizontally) {
        Glass(s, t, Modifier.size(60.dp), RoundedCornerShape((s.radius * .7f).dp)) {
            Image(a.icon, a.label, Modifier.align(Alignment.Center).size(38.dp))
        }
        T(a.label, 10, m = Modifier.width(64.dp).padding(top = 4.dp), align = TextAlign.Center, lines = 1)
    }
}

@Composable
fun HomeScreen(s: GlassSettings, t: GlassTheme) {
    val c = LocalContext.current
    val time by clock("h:mm"); val date by clock("EEEE, d MMMM")
    var drawer by remember { mutableStateOf(false) }
    val apps = remember { loadApps(c) }
    BackHandler(drawer) { drawer = false }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        if (!drawer) {
            T(time, 84, FontWeight.Light, ls = -3f)
            T(date, 15, a = .85f)
            Glass(s, t, Modifier.padding(top = 20.dp).fillMaxWidth()) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column { T("Battery", 11, a = .65f); T("${Sys.battery(c)}%", 26, FontWeight.Light) }
                    Column(horizontalAlignment = Alignment.End) { T(Build.MODEL, 13, FontWeight.SemiBold); T("Android ${Build.VERSION.RELEASE}", 12, a = .7f) }
                }
            }
            Glass(s, t, Modifier.padding(top = 14.dp).fillMaxWidth().clickable { drawer = true }, CircleShape) {
                T("Search apps", 13, a = .8f, m = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
            }
            Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                apps.take(8).chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { row.forEach { AppIcon(s, t, it) } }
                }
            }
        } else {
            T("All apps", 22, FontWeight.SemiBold, m = Modifier.padding(vertical = 12.dp))
            LazyVerticalGrid(GridCells.Fixed(4), Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(apps) { AppIcon(s, t, it) }
            }
        }
        Spacer(Modifier.weight(1f, fill = !drawer))
        Glass(s, t, Modifier.fillMaxWidth().padding(bottom = 8.dp), RoundedCornerShape(32.dp)) {
            Row(Modifier.fillMaxWidth().padding(12.dp), Arrangement.SpaceAround) {
                Dock(Icons.Rounded.Call) { Sys.go(c, Intent(Intent.ACTION_DIAL)) }
                Dock(Icons.Rounded.Language) { Sys.go(c, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))) }
                Dock(Icons.Rounded.CameraAlt) { Sys.go(c, Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }
                Dock(Icons.Rounded.GridView) { drawer = !drawer }
            }
        }
    }
}

@Composable
fun Dock(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(52.dp).clip(RoundedCornerShape(17.dp)).background(Color.White.copy(alpha = .16f)).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White)
    }
}
private fun Modifier.background(Color.White.copy(alpha = .16f)) = this.then(Modifier.androidxBg())
private fun Modifier.androidxBg() = androidx.compose.foundation.background(this, Color.White.copy(alpha = .16f))

@Composable
fun LabeledSlider(label: String, t: GlassTheme, value: Float, range: ClosedFloatingPointRange<Float>, text: String, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { T(label, 13); T(text, 13, a = .7f) }
        Slider(value, onChange, valueRange = range, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = t.accent, inactiveTrackColor = Color.White.copy(alpha = .2f)))
    }
}

@Composable
fun NotifCard(s: GlassSettings, t: GlassTheme, n: NItem) {
    Glass(s, t, Modifier.fillMaxWidth(), RoundedCornerShape((s.radius * .8f).dp)) {
        Column(Modifier.padding(14.dp)) { T(n.app, 11, a = .65f); T(n.title, 14, FontWeight.SemiBold); T(n.text, 12, a = .8f, lines = 2) }
    }
}

@Composable
fun PanelScreen(s: GlassSettings, t: GlassTheme) {
    val c = LocalContext.current
    val ctls = rememberCtls()
    val items by NotificationStore.items.collectAsState()
    var br by remember { mutableFloatStateOf(Sys.brightness(c)) }
    var vol by remember { mutableFloatStateOf(Sys.volume(c)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Glass(s, t, Modifier.fillMaxWidth(), RoundedCornerShape((s.radius + 8).dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ControlCenter(s, t, ctls)
                LabeledSlider("Brightness", t, br, 0f..1f, "${(br * 100).toInt()}%") { br = it; Sys.setBrightness(c, it) }
                LabeledSlider("Volume", t, vol, 0f..1f, "${(vol * 100).toInt()}%") { vol = it; Sys.setVolume(c, it) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), Arrangement.SpaceBetween) { T("Notifications", 12, a = .75f); T("${items.size}", 12, a = .75f) }
        if (items.isEmpty()) {
            Glass(s, t, Modifier.fillMaxWidth().clickable { Sys.go(c, Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")) }) {
                T("No notifications. Tap to grant Notification Access.", 13, a = .85f, m = Modifier.padding(16.dp))
            }
        }
        items.forEach { NotifCard(s, t, it) }
    }
}

@Composable
fun Chips(title: String, opts: List<String>, sel: Int, s: GlassSettings, t: GlassTheme, pick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        T(title, 13, a = .8f)
        Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            opts.forEachIndexed { i, n ->
                val on = i == sel
                Glass(s, t, Modifier.clickable { pick(i) }, CircleShape, on) {
                    T(n, 12, color = if (on && t.accent.luminance() > .5f) Color(0xFF10151B) else Color.White, m = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
                }
            }
        }
    }
}

@Composable
fun StudioScreen(s: GlassSettings, t: GlassTheme, update: ((GlassSettings) -> GlassSettings) -> Unit) {
    val tabs = listOf("Controls", "Glass", "Shape", "Bar", "Lock")
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val ctls = rememberCtls()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        T("Customization Studio", 22, FontWeight.SemiBold)
        Glass(s, t, Modifier.fillMaxWidth()) { Box(Modifier.padding(12.dp)) { ControlCenter(s, t, ctls.take(4)) } }
        ScrollableTabRow(tab, containerColor = Color.Transparent, contentColor = Color.White, edgePadding = 0.dp, divider = {}) {
            tabs.forEachIndexed { i, n -> Tab(tab == i, { tab = i }, text = { T(n, 13) }) }
        }
        when (tab) {
            0 -> Chips("Control center style", listOf("Large tiles", "Circles", "Pills", "Layered", "Minimal"), s.ccStyle, s, t) { v -> update { it.copy(ccStyle = v) } }
            1 -> {
                LabeledSlider("Transparency", t, s.transparency, .04f..0.5f, "${(s.transparency * 100).toInt()}%") { v -> update { it.copy(transparency = v) } }
                LabeledSlider("Blur intensity", t, s.blur, 0f..40f, "${s.blur.toInt()}") { v -> update { it.copy(blur = v) } }
                LabeledSlider("Glass tint", t, s.tint, 0f..1f, "${(s.tint * 100).toInt()}%") { v -> update { it.copy(tint = v) } }
                LabeledSlider("Border brightness", t, s.border, 0f..1f, "${(s.border * 100).toInt()}%") { v -> update { it.copy(border = v) } }
            }
            2 -> LabeledSlider("Corner radius", t, s.radius, 8f..40f, "${s.radius.toInt()}dp") { v -> update { it.copy(radius = v) } }
            3 -> Chips("Status bar style", listOf("Classic", "Glass pill", "Island", "Minimal"), s.barStyle, s, t) { v -> update { it.copy(barStyle = v) } }
            else -> Chips("Lock screen layout", listOf("Centered", "Left", "Compact"), s.lockStyle, s, t) { v -> update { it.copy(lockStyle = v) } }
        }
    }
}

@Composable
fun ThemesScreen(s: GlassSettings, update: ((GlassSettings) -> GlassSettings) -> Unit) {
    LazyVerticalGrid(GridCells.Fixed(2), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) { T("Theme Gallery", 22, FontWeight.SemiBold) }
        itemsIndexed(Themes) { i, th ->
            val shape = RoundedCornerShape(24.dp)
            Box(Modifier.fillMaxWidth().aspectRatio(.7f).clip(shape).border(if (i == s.theme) 2.dp else 1.dp, if (i == s.theme) th.accent else Color.White.copy(alpha = .2f), shape).clickable { update { it.copy(theme = i) } }) {
                Wallpaper(th)
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    T("9:41", 34, FontWeight.Light)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Glass(s, th, Modifier.size(40.dp), active = true) { Icon(Icons.Rounded.Wifi, null, Modifier.align(Alignment.Center).size(18.dp), tint = Color.White) }
                        Glass(s, th, Modifier.size(40.dp)) { Icon(Icons.Rounded.Bluetooth, null, Modifier.align(Alignment.Center).size(18.dp), tint = Color.White) }
                    }
                }
                T(th.name, 12, FontWeight.Medium, m = Modifier.align(Alignment.BottomStart).padding(12.dp))
            }
        }
    }
}

@Composable
fun LockScreen(s: GlassSettings, t: GlassTheme) {
    val c = LocalContext.current
    val time by clock("h:mm"); val date by clock("EEEE, d MMMM")
    val items by NotificationStore.items.collectAsState()
    val left = s.lockStyle == 1
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = if (left) Alignment.Start else Alignment.CenterHorizontally) {
            Spacer(Modifier.height(if (s.lockStyle == 2) 16.dp else 48.dp))
            T(time, if (s.lockStyle == 2) 64 else 104, FontWeight.Light, ls = -3f)
            T(date, 15, a = .85f)
            Spacer(Modifier.height(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.take(2).forEach { NotifCard(s, t, it) }
                if (items.isEmpty()) T("Grant Notification Access in the Panel tab to see notifications here.", 12, a = .6f)
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 36.dp, vertical = 24.dp), Arrangement.SpaceBetween, Alignment.Bottom) {
            Glass(s, t, Modifier.size(52.dp).clickable { Sys.torch(c, true) }, CircleShape) { Icon(Icons.Rounded.FlashlightOn, null, Modifier.align(Alignment.Center), tint = Color.White) }
            Glass(s, t, Modifier.size(72.dp), CircleShape) { Icon(Icons.Rounded.Fingerprint, null, Modifier.align(Alignment.Center).size(36.dp), tint = Color.White) }
            Glass(s, t, Modifier.size(52.dp).clickable { Sys.go(c, Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }, CircleShape) { Icon(Icons.Rounded.CameraAlt, null, Modifier.align(Alignment.Center), tint = Color.White) }
        }
    }
}

@Composable
fun WidgetsScreen(s: GlassSettings, t: GlassTheme) {
    val c = LocalContext.current
    val time by clock("h:mm"); val day by clock("d"); val wk by clock("EEEE")
    val pct by produceState(0) { while (true) { value = Sys.battery(c); delay(10_000) } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        T("Widgets", 22, FontWeight.SemiBold)
        Glass(s, t, Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) { T(time, 56, FontWeight.Light, ls = -2f); T("Glass clock", 12, a = .6f) } }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Glass(s, t, Modifier.weight(1f).clickable { Sys.go(c, Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)) }) {
                Column(Modifier.padding(16.dp)) { T(wk, 12, a = .7f); T(day, 44, FontWeight.Light); T("Open calendar", 11, a = .6f) }
            }
            Glass(s, t, Modifier.weight(1f)) {
                Column(Modifier.padding(16.dp)) {
                    T("Battery", 12, a = .7f); T("$pct%", 44, FontWeight.Light)
                    LinearProgressIndicator(progress = { pct / 100f }, color = t.accent, trackColor = Color.White.copy(alpha = .2f))
                }
            }
        }
        Glass(s, t, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                T("Media", 12, a = .7f); T("Controls the active player", 14, FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.SpaceEvenly) {
                    IconButton({ Sys.mediaKey(c, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }) { Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White) }
                    IconButton({ Sys.mediaKey(c, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }) { Icon(Icons.Rounded.PlayArrow, null, tint = Color.White) }
                    IconButton({ Sys.mediaKey(c, KeyEvent.KEYCODE_MEDIA_NEXT) }) { Icon(Icons.Rounded.SkipNext, null, tint = Color.White) }
                }
            }
        }
        Glass(s, t, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                T("System", 12, a = .7f)
                T("${Build.MANUFACTURER} ${Build.MODEL}", 14, FontWeight.SemiBold)
                T("Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}", 12, a = .8f)
            }
        }
        Glass(s, t, Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(14.dp), Arrangement.SpaceAround) {
                IconButton({ Sys.go(c, Intent(Settings.ACTION_SETTINGS)) }) { Icon(Icons.Rounded.Settings, null, tint = Color.White) }
                IconButton({ Sys.go(c, Intent(Intent.ACTION_DIAL)) }) { Icon(Icons.Rounded.Call, null, tint = Color.White) }
                IconButton({ Sys.go(c, Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }) { Icon(Icons.Rounded.CameraAlt, null, tint = Color.White) }
                IconButton({ Sys.go(c, Intent(Settings.ACTION_DISPLAY_SETTINGS)) }) { Icon(Icons.Rounded.Brightness6, null, tint = Color.White) }
            }
        }
    }
}
