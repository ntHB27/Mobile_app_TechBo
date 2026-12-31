package com.techbo.sportsbooking.ui.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.techbo.sportsbooking.MainActivity
import com.techbo.sportsbooking.R
import com.techbo.sportsbooking.data.AppNotification
import com.techbo.sportsbooking.data.Network
import com.techbo.sportsbooking.data.NotificationApi
import com.techbo.sportsbooking.data.Unread
import kotlinx.coroutines.delay

private const val CHANNEL = "bookings"

/** Android 13+ asks the user before an app may post notifications. */
fun canPostNotifications(context: Context) = Build.VERSION.SDK_INT < 33 ||
    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

/** Shows each new unread notification once in the system tray. Does nothing if the user denied the permission. */
@SuppressLint("MissingPermission") // checked by canPostNotifications()
private fun postNew(context: Context, unread: List<AppNotification>) {
    if (!canPostNotifications(context)) return
    val prefs = context.getSharedPreferences("notified", Context.MODE_PRIVATE)
    val shown = prefs.getStringSet("ids", emptySet()).orEmpty()
    val fresh = unread.filter { it.id !in shown }
    if (fresh.isEmpty()) return

    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(NotificationChannel(CHANNEL, "Đặt sân", NotificationManager.IMPORTANCE_DEFAULT))
    val open = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
    )
    fresh.forEach { n ->
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(n.title)
            .setContentText(n.body)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(n.id.hashCode(), notification)
    }
    prefs.edit().putStringSet("ids", shown + fresh.map { it.id }).apply()
}

/** While the app is open, checks for new notifications every minute: updates the tab badge and the system tray. */
@Composable
fun UnreadWatcher() {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val api = Network.create<NotificationApi>()
        while (true) {
            runCatching { api.mine() }.onSuccess { list ->
                val unread = list.filter { !it.read }
                Unread.count = unread.size
                postNew(context, unread)
            }
            delay(60_000)
        }
    }
}
