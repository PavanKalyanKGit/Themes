package com.movora.glassos

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class GlassSettings(
    val theme: Int = 3, val ccStyle: Int = 0, val barStyle: Int = 0, val lockStyle: Int = 0,
    val transparency: Float = 0.14f, val blur: Float = 24f, val tint: Float = 0.1f,
    val border: Float = 0.5f, val radius: Float = 26f
)

class GlassTheme(val name: String, val sky: List<Color>, val glow: Color, val accent: Color)

private fun th(n: String, a: Long, b: Long, g: Long, c: Long) =
    GlassTheme(n, listOf(Color(a), Color(b)), Color(g), Color(c))

val Themes = listOf(
    th("Aurora Glass", 0xFF06201D, 0xFF0E3B3A, 0xFF3DDC97, 0xFF2FBF8A),
    th("Crystal Blue", 0xFF0A1B33, 0xFF17406B, 0xFF5CB8FF, 0xFF4AA3E8),
    th("Liquid Purple", 0xFF1E1426, 0xFF3A2447, 0xFFB98AD9, 0xFFA877C9),
    th("Midnight Glass", 0xFF05070D, 0xFF111A2B, 0xFF3A5A8C, 0xFF7FA6D9),
    th("Neon Glass", 0xFF08080F, 0xFF16141F, 0xFF00E5FF, 0xFFFF3D8B),
    th("Ocean Glass", 0xFF06222B, 0xFF0F4552, 0xFF4FC3D9, 0xFF2AA6BF),
    th("Cyber Glass", 0xFF0B0F08, 0xFF1B2410, 0xFFC6FF3D, 0xFFB5E61D),
    th("Rose Glass", 0xFF2A1218, 0xFF4A2230, 0xFFF08CA8, 0xFFE56B8F),
    th("Minimal Frost", 0xFF1B2128, 0xFF39434E, 0xFFDCE6F0, 0xFFC9D6E3),
    th("Emerald Glass", 0xFF04170F, 0xFF0B3322, 0xFF2ECC71, 0xFF27AE60),
    th("Arctic Glass", 0xFF0F1C28, 0xFF2B4A63, 0xFFBFE6FF, 0xFF9AD1F0),
    th("Cosmic Glass", 0xFF0A0A14, 0xFF1C1B33, 0xFF6C7BFF, 0xFF5B6CF0)
)

private val Context.store by preferencesDataStore("glass_settings")
private val kTheme = intPreferencesKey("theme")
private val kCc = intPreferencesKey("cc")
private val kBar = intPreferencesKey("bar")
private val kLock = intPreferencesKey("lock")
private val kTr = floatPreferencesKey("tr")
private val kBlur = floatPreferencesKey("blur")
private val kTint = floatPreferencesKey("tint")
private val kBorder = floatPreferencesKey("border")
private val kRad = floatPreferencesKey("rad")

class SettingsRepo(private val ctx: Context) {
    val flow = ctx.store.data.map { p ->
        val d = GlassSettings()
        GlassSettings(
            p[kTheme] ?: d.theme, p[kCc] ?: d.ccStyle, p[kBar] ?: d.barStyle, p[kLock] ?: d.lockStyle,
            p[kTr] ?: d.transparency, p[kBlur] ?: d.blur, p[kTint] ?: d.tint,
            p[kBorder] ?: d.border, p[kRad] ?: d.radius
        )
    }

    suspend fun save(s: GlassSettings) {
        ctx.store.edit { p ->
            p[kTheme] = s.theme; p[kCc] = s.ccStyle; p[kBar] = s.barStyle; p[kLock] = s.lockStyle
            p[kTr] = s.transparency; p[kBlur] = s.blur; p[kTint] = s.tint
            p[kBorder] = s.border; p[kRad] = s.radius
        }
    }
}

class GlassViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepo(app)
    private val _s = MutableStateFlow(GlassSettings())
    val settings: StateFlow<GlassSettings> = _s

    init { viewModelScope.launch { _s.value = repo.flow.first() } }

    fun update(change: (GlassSettings) -> GlassSettings) {
        val n = change(_s.value)
        _s.value = n
        viewModelScope.launch { repo.save(n) }
    }
}
