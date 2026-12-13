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

    // At app start: if the phone silenced/blocked our channel, tell the user and open its settings
    fun warnIfSilenced(activity: android.app.Activity) {
        try {
            if (Build.VERSION.SDK_INT < 26) return
            val nm = activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                try { nm.deleteNotificationChannel(OLD_CHANNEL_ID) } catch (_: Exception) { }
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "King TV Updates", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val imp = nm.getNotificationChannel(CHANNEL_ID)?.importance ?: return
            if (imp in 0..2) {
                android.app.AlertDialog.Builder(activity)
                    .setTitle("ئاگادارکردنەوە بێدەنگە")
                    .setMessage("مۆبایلەکەت ئاگادارکردنەوەکانی King TV بێدەنگ یان بلۆک کردووە. دەبێت Importance بکەیت بە High / Pop-up.")
                    .setPositiveButton("ڕێکخستن") { _, _ ->
                        try {
                            activity.startActivity(
                                Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, activity.packageName)
                                    .putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, CHANNEL_ID)
                            )
                        } catch (_: Exception) { }
                    }
                    .setNegativeButton("دواتر", null)
                    .show()
            }
        } catch (_: Exception) { }
    }

    // Sends a test notification and explains in plain words why it may not appear on screen
    fun test(context: Context): String {
        val sb = StringBuilder()
        try {
            val permOk = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            val enabled = androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
            show(context, "تاقیکردنەوەی ئاگادارکردنەوە ✓ Test notification")
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val imp = if (Build.VERSION.SDK_INT >= 26) nm.getNotificationChannel(CHANNEL_ID)?.importance ?: -1 else 3
            val pm = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            val battery = pm.isIgnoringBatteryOptimizations(context.packageName)
            sb.append("Android ").append(Build.VERSION.RELEASE).append(" | ").append(Build.MANUFACTURER).append("\n\n")
            sb.append(if (permOk) "✅ Permission: OK\n" else "❌ Permission نییە — لە Settings > Apps > King TV > Notifications چالاکی بکە\n")
            sb.append(if (enabled) "✅ Notifications: ON\n" else "❌ Notifications کوژاونەتەوە بۆ ئەم ئەپە\n")
            sb.append(
                when {
                    imp == 0 -> "❌ کەناڵی ئاگادارکردنەوە بلۆککراوە\n"
                    imp in 1..2 -> "⚠️ کەناڵەکە بێدەنگە (importance=$imp) — لە Settings بیکە High / Pop-up\n"
                    else -> "✅ Channel: OK (importance=$imp)\n"
                }
            )
            sb.append(if (battery) "✅ Battery: بێ سنوور\n" else "⚠️ Battery سنووردارە — Battery > No restrictions + Autostart بکە، ئەگینا کاتێک ئەپەکە داخراوە ئاگاداری نایەت\n")
            sb.append("\nئەگەر هەموو ✅ بوو و ئاگاداری نەهات، Settings > Notifications > King TV > Floating/Pop-up و Lock screen چالاک بکە.")
        } catch (e: Exception) {
            sb.append("Error: ").append(e.message)
        }
        return sb.toString()
    }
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
