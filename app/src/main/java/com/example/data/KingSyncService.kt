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
 * (code 66780) get an instant notification when the admin changes something.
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
                KingChangeNotifier.announce(applicationContext, data)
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
 * One shared place that decides "did the admin change something?" and shows the
 * notification. Both the background service and the app's own listener call it;
 * the saved hashes make sure only ONE notification appears per change.
 * Changes that arrive within ~1.5 s (one admin action writes several documents)
 * are merged into a single notification.
 */
object KingChangeNotifier {
    private val keys = listOf(
        "custom_channels", "edited_channels", "deleted_channels",
        "custom_categories", "deleted_categories", "channel_order",
        "category_order", "ads_list"
    )
    private val orderKeys = setOf("channel_order", "category_order")

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val pendingChanged = linkedSetOf<String>()
    private val pendingAdded = mutableListOf<String>()
    private val pendingTrashed = mutableListOf<String>()
    private var flushRunnable: Runnable? = null

    private fun parse(json: String?): List<Pair<String, String>> {
        return try {
            val arr = org.json.JSONArray(json ?: "[]")
            (0 until arr.length()).mapNotNull {
                val o = arr.optJSONObject(it) ?: return@mapNotNull null
                o.optString("id") to o.optString("name")
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Admin and user (66780) keep SEPARATE "what did I already see" state, so the admin's own
    // edits on this phone never swallow the notification for the user account.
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
        val app = ctx.applicationContext
        val cacheOnly = data.metadata.isFromCache && !data.metadata.hasPendingWrites()
        // Empty cache (fresh install): wait for the real server data
        if (cacheOnly && data.isEmpty) return
        try {
            val sp = syncPrefs(app)
            val firstRun = !sp.contains("initialized")
            // Cached data is only used ONCE to remember the starting point (silently).
            if (cacheOnly && !firstRun) return

            val e = sp.edit()
            val changed = mutableListOf<String>()
            var added = emptyList<String>()
            var trashed = emptyList<String>()
            var removed = emptyList<String>()
            val oldIds = sp.getStringSet("ids", emptySet()) ?: emptySet()
            val hadTrash = sp.contains("trash_ids")
            val oldTrash = sp.getStringSet("trash_ids", emptySet()) ?: emptySet()
            var sawTrashDoc = false

            data.documents.filter { it.id in keys || it.id == "trash_channels" }.forEach { d ->
                val h = (d.getString("value") ?: "").hashCode().toString()
                if (d.id != "trash_channels" && sp.getString("h_" + d.id, null) != h) changed.add(d.id)
                e.putString("h_" + d.id, h)
                if (d.id == "custom_channels") {
                    val list = parse(d.getString("value"))
                    added = list.filter { it.first !in oldIds }.map { it.second }
                    val newIds = list.map { it.first }.toSet()
                    val oldNames = sp.getStringSet("id_names", emptySet()) ?: emptySet()
                    if (sp.contains("ids")) {
                        removed = oldNames.mapNotNull {
                            val i = it.indexOf('\u0001')
                            if (i > 0 && it.substring(0, i) !in newIds) it.substring(i + 1) else null
                        }
                    }
                    e.putStringSet("ids", newIds)
                    e.putStringSet("id_names", list.map { it.first + "\u0001" + it.second }.toSet())
                }
                if (d.id == "trash_channels") {
                    sawTrashDoc = true
                    val list = parse(d.getString("value"))
                    if (hadTrash) trashed = list.filter { it.first !in oldTrash }.map { it.second }
                    e.putStringSet("trash_ids", list.map { it.first }.toSet())
                }
            }
            if (!sawTrashDoc && hadTrash) e.putStringSet("trash_ids", emptySet())
            e.putBoolean("initialized", true).commit()

            if (firstRun || (changed.isEmpty() && trashed.isEmpty())) return

            pendingChanged.addAll(changed)
            pendingAdded.addAll(added)
            pendingTrashed.addAll(trashed + removed)
            flushRunnable?.let { handler.removeCallbacks(it) }
            val r = Runnable { flush(app) }
            flushRunnable = r
            handler.postDelayed(r, 1500L)
        } catch (ex: Exception) {
            android.util.Log.e("KingSync", "Sync notify failed", ex)
        }
    }

    @Synchronized
    private fun flush(ctx: Context) {
        try {
            val sp = syncPrefs(ctx)
            val changed = pendingChanged.toList()
            val added = pendingAdded.distinct()
            val trashed = pendingTrashed.distinct()
            pendingChanged.clear(); pendingAdded.clear(); pendingTrashed.clear()
            flushRunnable = null

            val now = System.currentTimeMillis()
            // Order-only writes right after another notification are part of the same change
            if (added.isEmpty() && trashed.isEmpty() && changed.all { it in orderKeys } &&
                now - sp.getLong("last_notify", 0L) < 15000L) return

            val msg = when {
                added.isNotEmpty() ->
                    "کەناڵی نوێ زیادکرا: " + added.take(3).joinToString("، ") +
                        (if (added.size > 3) " +" + (added.size - 3) else "")
                trashed.size == 1 -> "کەناڵی " + trashed[0] + " سڕاوە"
                trashed.size > 1 -> "کەناڵی " + trashed[0] + " و " + (trashed.size - 1) + " کەناڵی تر سڕانەوە"
                changed.all { it == "ads_list" } -> "ڕیکلامی نوێ زیادکرا یان گۆڕدرا"
                else -> "گۆڕانکاری نوێ لە King TV کرا"
            }
            sp.edit().putLong("last_notify", now).commit()
            KingInbox.add(ctx, msg, "")
            KingNotifier.show(ctx, msg, "")
        } catch (ex: Exception) {
            android.util.Log.e("KingSync", "Flush failed", ex)
        }
    }
}
