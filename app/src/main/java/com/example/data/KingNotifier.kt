package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

// One saved notification (shown in the bell inbox)
data class InboxItem(val id: Long, val text: String, val link: String, val time: Long)

// Inbox of received notifications, kept on the phone
object KingInbox {
    private const val ADMIN_UID = "5T1nuxLQIsRnxF8sDqqsI5JBKAe2"

    // Admin and user (66780) each keep their OWN inbox, even on the same phone
    fun scope(): String = try {
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid == ADMIN_UID) "admin" else "user"
    } catch (e: Exception) {
        "user"
    }

    private fun prefs(c: Context) = c.getSharedPreferences("king_inbox_" + scope(), Context.MODE_PRIVATE)

    fun all(c: Context): List<InboxItem> {
        return try {
            val arr = JSONArray(prefs(c).getString("items", "[]"))
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                InboxItem(o.getLong("id"), o.getString("text"), o.optString("link", ""), o.getLong("time"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun add(c: Context, text: String, link: String): List<InboxItem> {
        val now = System.currentTimeMillis()
        val list = (listOf(InboxItem(now, text, link, now)) + all(c)).take(50)
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("text", it.text).put("link", it.link).put("time", it.time))
        }
        prefs(c).edit().putString("items", arr.toString()).apply()
        return list
    }

    fun clear(c: Context) {
        prefs(c).edit().putString("items", "[]").apply()
    }

    fun lastRead(c: Context): Long = prefs(c).getLong("last_read", 0L)

    fun markRead(c: Context): Long {
        val now = System.currentTimeMillis()
        prefs(c).edit().putLong("last_read", now).apply()
        return now
    }
}

// System notification (with the app logo) shown on phones
object KingNotifier {
    private const val CHANNEL_ID = "king_updates_v3"
    private const val OLD_CHANNEL_ID = "king_updates_v2"

    fun show(context: Context, text: String, link: String = "") {
        try {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) return

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                // The old channel may have been silenced/blocked by the phone: replace it with a fresh one
                try { nm.deleteNotificationChannel(OLD_CHANNEL_ID) } catch (_: Exception) { }
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "King TV Updates", NotificationManager.IMPORTANCE_HIGH).apply {
                        enableVibration(true)
                        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    }
                )
            }

            val intent = if (link.isNotBlank()) {
                Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } else {
                context.packageManager.getLaunchIntentForPackage(context.packageName)
            }
            val pending = intent?.let {
                PendingIntent.getActivity(
                    context, System.currentTimeMillis().toInt(), it,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }

            // Big, real King TV logo inside the notification (custom layout)
            val logo: Bitmap? = try {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                val raw = BitmapFactory.decodeResource(context.resources, com.liatv.player.R.drawable.img_app_icon, opts)
                if (raw != null) Bitmap.createScaledBitmap(raw, 192, 192, true) else null
            } catch (e: Exception) {
                null
            }

            val views = android.widget.RemoteViews(context.packageName, com.liatv.player.R.layout.notification_king)
            views.setTextViewText(com.liatv.player.R.id.king_title, "King TV")
            views.setTextViewText(com.liatv.player.R.id.king_text, text)
            if (logo != null) views.setImageViewBitmap(com.liatv.player.R.id.king_logo, logo)

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(com.liatv.player.R.drawable.ic_stat_king)
                .setColor(0xFF3B82F6.toInt())
                .setContentTitle("King TV")
                .setContentText(text)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(views)
                .setCustomBigContentView(views)
                .setAutoCancel(true)
                .setContentIntent(pending)

            val id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
            try {
                nm.notify(id, builder.build())
            } catch (e: Exception) {
                // Custom layout refused by this phone: show a plain notification instead
                android.util.Log.e("KingNotifier", "Custom notification failed, using plain", e)
                nm.notify(
                    id,
                    NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(com.liatv.player.R.drawable.ic_stat_king)
                        .setContentTitle("King TV")
                        .setContentText(text)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pending)
                        .build()
                )
            }
        } catch (e: Exception) {
            android.util.Log.e("KingNotifier", "Notification failed", e)
        }
    }
}
