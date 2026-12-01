package com.movora.glassos

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.location.LocationManager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.roundToInt

class Ctl(val name: String, val icon: ImageVector, val on: Boolean, val tap: () -> Unit)

object Sys {
    fun go(c: Context, i: Intent) {
        try { c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e: Exception) { }
    }
    fun wifiOn(c: Context) = try {
        (c.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager).isWifiEnabled
    } catch (e: Exception) { false }
    fun btOn(c: Context) = try { c.getSystemService(BluetoothManager::class.java)?.adapter?.isEnabled == true } catch (e: Exception) { false }
    fun dataOn(c: Context): Boolean {
        val cm = c.getSystemService(ConnectivityManager::class.java)
        return cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    }
    fun locOn(c: Context) = LocationManagerCompat.isLocationEnabled(c.getSystemService(LocationManager::class.java))
    fun saverOn(c: Context) = c.getSystemService(PowerManager::class.java).isPowerSaveMode
    fun darkOn(c: Context) = (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    fun rotOn(c: Context) = Settings.System.getInt(c.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
    fun askWrite(c: Context) = go(c, Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + c.packageName)))
    fun setRot(c: Context, on: Boolean) {
        if (Settings.System.canWrite(c)) Settings.System.putInt(c.contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (on) 1 else 0) else askWrite(c)
    }
    fun torch(c: Context, on: Boolean) {
        try {
            val cm = c.getSystemService(CameraManager::class.java)
            val id = cm.cameraIdList.first { cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
            cm.setTorchMode(id, on)
        } catch (e: Exception) { }
    }
    fun brightness(c: Context) = Settings.System.getInt(c.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128) / 255f
    fun setBrightness(c: Context, f: Float) {
        if (Settings.System.canWrite(c)) {
            Settings.System.putInt(c.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0)
            Settings.System.putInt(c.contentResolver, Settings.System.SCREEN_BRIGHTNESS, (f * 255).roundToInt().coerceIn(1, 255))
        } else askWrite(c)
    }
    fun volume(c: Context): Float {
        val a = c.getSystemService(AudioManager::class.java)
        return a.getStreamVolume(AudioManager.STREAM_MUSIC) / a.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
    }
    fun setVolume(c: Context, f: Float) {
        val a = c.getSystemService(AudioManager::class.java)
        a.setStreamVolume(AudioManager.STREAM_MUSIC, (f * a.getStreamMaxVolume(AudioManager.STREAM_MUSIC)).roundToInt(), 0)
    }
    fun battery(c: Context) = c.getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    fun mediaKey(c: Context, code: Int) {
        val a = c.getSystemService(AudioManager::class.java)
        a.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, code))
        a.dispatchMediaKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, code))
    }
    fun wifiPanel(c: Context) = go(c, Intent(if (Build.VERSION.SDK_INT >= 29) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_WIFI_SETTINGS))
}

@Composable
fun rememberCtls(): List<Ctl> {
    val c = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    var torch by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose { } }
    val refresh = tick
    return listOf(
        Ctl("Wi-Fi", Icons.Rounded.Wifi, Sys.wifiOn(c)) { Sys.wifiPanel(c) },
        Ctl("Bluetooth", Icons.Rounded.Bluetooth, Sys.btOn(c)) { Sys.go(c, Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
        Ctl("Data", Icons.Rounded.SignalCellularAlt, Sys.dataOn(c)) { Sys.go(c, Intent(Settings.ACTION_WIRELESS_SETTINGS)) },
        Ctl("Torch", Icons.Rounded.FlashlightOn, torch) { torch = !torch; Sys.torch(c, torch) },
        Ctl("Location", Icons.Rounded.LocationOn, Sys.locOn(c)) { Sys.go(c, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
        Ctl("Rotate", Icons.Rounded.ScreenRotation, Sys.rotOn(c)) { Sys.setRot(c, !Sys.rotOn(c)); tick++ },
        Ctl("Dark mode", Icons.Rounded.DarkMode, Sys.darkOn(c)) { Sys.go(c, Intent(Settings.ACTION_DISPLAY_SETTINGS)) },
        Ctl("Saver", Icons.Rounded.BatterySaver, Sys.saverOn(c)) { Sys.go(c, Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)) }
    ).also { if (refresh < 0) return emptyList() }
}
