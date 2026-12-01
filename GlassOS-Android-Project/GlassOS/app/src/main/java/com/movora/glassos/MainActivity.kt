package com.movora.glassos

import android.graphics.Color as AColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT)
        )
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { GlassApp() } }
    }
}

@Composable
fun GlassApp(vm: GlassViewModel = viewModel()) {
    val s by vm.settings.collectAsState()
    val t = Themes[s.theme.coerceIn(0, Themes.lastIndex)]
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        Wallpaper(t, if (tab == 1) s.blur.dp else 0.dp)
        Column(Modifier.fillMaxSize()) {
            StatusBar(s, t)
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> HomeScreen(s, t)
                    1 -> PanelScreen(s, t)
                    2 -> StudioScreen(s, t, vm::update)
                    3 -> ThemesScreen(s, vm::update)
                    4 -> LockScreen(s, t)
                    else -> WidgetsScreen(s, t)
                }
            }
            NavBar(s, t, tab) { tab = it }
        }
    }
}
