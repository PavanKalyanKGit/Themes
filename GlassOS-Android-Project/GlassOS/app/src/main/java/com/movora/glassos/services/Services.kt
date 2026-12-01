package com.movora.glassos.services

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.movora.glassos.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow

data class NItem(val app: String, val title: String, val text: String)

object NotificationStore {
    val items = MutableStateFlow<List<NItem>>(emptyList())
}

class GlassNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() = refresh()
    override fun onNotificationPosted(sbn: StatusBarNotification?) = refresh()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refresh()

    private fun refresh() {
        val list: List<StatusBarNotification> =
            try { activeNotifications?.toList().orEmpty() } catch (e: Exception) { emptyList() }
        NotificationStore.items.value = list.map { n ->
            val ex = n.notification.extras
            NItem(
                label(n.packageName),
                ex.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "",
                ex.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
            )
        }.filter { it.title.isNotBlank() || it.text.isNotBlank() }
    }

    private fun label(p: String): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(p, 0)).toString()
    } catch (e: Exception) { p }
}

class GlassTileService : TileService() {
    override fun onStartListening() {
        qsTile?.let { it.state = Tile.STATE_ACTIVE; it.label = "Glass OS"; it.updateTile() }
    }

    override fun onClick() {
        val i = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(i)
        }
    }
}
