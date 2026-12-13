package com.example.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/**
 * Keeps the Firestore listener alive while the app is closed, so normal users
 * (code 66780) get a notification when a NEW APP VERSION is released.
 */
class KingSyncService : Service() {

    private var reg: ListenerRegistration? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(SERVICE_NOTIF_ID, buildOngoing())
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        reg?.remove()
        listen()
        return START_STICKY
    }

    private fun buildOngoing(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("king_service", "King TV Sync", NotificationManager.IMPORTANCE_MIN)
            )
        }
        return NotificationCompat.Builder(this, "king_service")
            .setSmallIcon(com.liatv.player.R.drawable.ic_stat_king)
            .setContentTitle("King TV")
            .setContentText("Waiting for updates")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .build()
    }

    private fun listen() {
        reg = FirebaseFirestore.getInstance()
            .collection("groups").document("66780").collection("config")
            .addSnapshotListener { data, error ->
                if (error != null || data == null) return@addSnapshotListener
                KingVersionNotifier.process(applicationContext, data)
            }
    }

    override fun onDestroy() {
        reg?.remove()
        reg = null
        super.onDestroy()
    }

    companion object {
        private const val SERVICE_NOTIF_ID = 7001
    }
}

/**
 * Notifications are ONLY sent when a new app version is released.
 * Adding / deleting / editing channels, categories, ads or their order in the Creator Panel
 * does NOT notify anybody anymore - those changes are still synced silently.
 *
 * Both the background service and the app's own listener call this; the saved
 * "notified_version" makes sure only ONE notification appears per version.
 */
object KingVersionNotifier {
    private const val TELEGRAM_FALLBACK = "https://t.me/+oLtpI7aX2BE2YmIy"

    private fun syncPrefs(ctx: Context) =
        ctx.getSharedPreferences("king_sync_" + KingInbox.scope(), Context.MODE_PRIVATE)

    // Every phone (user 66780 AND admin) watches the "announce" document the admin writes after each change
    @Synchronized
    fun announce(ctx: Context, data: com.google.firebase.firestore.QuerySnapshot) {
        val app = ctx.applicationContext
        try {
            // Empty cache on a fresh install: wait for the real server data
            if (data.metadata.isFromCache && !data.metadata.hasPendingWrites() && data.isEmpty) return
            val sp = syncPrefs(app)
            var ts = 0L
            var msg = ""
            data.documents.firstOrNull { it.id == "announce" }?.let { d ->
                try {
                    val o = org.json.JSONObject(d.getString("value") ?: "{}")
                    ts = o.optLong("ts", 0L)
                    msg = o.optString("msg", "")
                } catch (_: Exception) { }
            }
            if (!sp.contains("announce_init")) {
                // First time on this phone: remember the starting point silently
                sp.edit().putBoolean("announce_init", true).putLong("announce_ts", ts).commit()
                return
            }
            if (ts > sp.getLong("announce_ts", 0L) && msg.isNotBlank()) {
                sp.edit().putLong("announce_ts", ts).commit()
                KingInbox.add(app, msg, "")
                KingNotifier.show(app, msg, "")
            }
        } catch (ex: Exception) {
            android.util.Log.e("KingSync", "Announce failed", ex)
        }
    }

    @Synchronized
    fun process(ctx: Context, data: com.google.firebase.firestore.QuerySnapshot) {
        try {
            // Admin publishes the version, so the admin never gets this notification
            if (KingInbox.scope() == "admin") return
            val doc = data.documents.firstOrNull { it.id == "app_version" } ?: return
            val remote = doc.getLong("versionCode")?.toInt() ?: return
            val mine = com.liatv.player.BuildConfig.VERSION_CODE
            if (remote <= mine) return

            val app = ctx.applicationContext
            val prefs = app.getSharedPreferences("lia_notice", Context.MODE_PRIVATE)
            if (prefs.getInt("notified_version", 0) >= remote) return
            prefs.edit().putInt("notified_version", remote).commit()

            val msg = "ئەپڵیکەیشنی King TV نوێ کراوە بە وەشانی نوێ ئەپڵیکەیشنەکە نوێ بکەوە " +
                "سەردانی چەناڵی Telegram بکە بۆ نوێ کردنەوەی ئەپڵیکەیشنی King TV"
            val link = try {
                com.example.ui.components.UpdateConfig.TELEGRAM_URL
            } catch (e: Throwable) {
                TELEGRAM_FALLBACK
            }
            KingInbox.add(app, msg, link)
            KingNotifier.show(app, msg, link)
        } catch (ex: Exception) {
            android.util.Log.e("KingSync", "Version notify failed", ex)
        }
    }
}
