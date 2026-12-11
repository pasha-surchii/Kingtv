package com.example

import android.app.AlertDialog
import android.content.Context
import org.json.JSONObject

object KingFix {
    private val keys = listOf("custom_channels", "edited_channels", "deleted_channels",
        "custom_categories", "deleted_categories", "channel_order", "category_order", "ads_list")

    fun isAdmin(c: Context): Boolean {
        return try {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ==
                "5T1nuxLQIsRnxF8sDqqsI5JBKAe2"
        } catch (_: Exception) {
            false
        }
    }

    fun export(c: Context): String {
        val p = c.getSharedPreferences("custom_channels_prefs", Context.MODE_PRIVATE)
        val j = JSONObject()
        keys.forEach { k -> p.getString(k, null)?.let { j.put(k, it) } }
        return j.toString()
    }

    fun seed(c: Context) {
        if (isAdmin(c)) return
        try {
            val text = c.assets.open("king_channels.json").bufferedReader().use { it.readText() }
            val p = c.getSharedPreferences("custom_channels_prefs", Context.MODE_PRIVATE)
            if (p.getInt("seed_hash", 0) == text.hashCode()) return
            val j = JSONObject(text)
            val e = p.edit()
            keys.forEach { k -> if (j.has(k)) e.putString(k, j.getString(k)) else e.remove(k) }
            e.putInt("seed_hash", text.hashCode()).commit()
        } catch (_: Exception) { }
    }

    fun installCrashLogger(c: Context) {
        val old = Thread.getDefaultUncaughtExceptionHandler()
        if (old is Logger) return
        Thread.setDefaultUncaughtExceptionHandler(Logger(c.applicationContext, old))
    }

    private class Logger(val c: Context, val old: Thread.UncaughtExceptionHandler?) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(t: Thread, e: Throwable) {
            val info = "Android " + android.os.Build.VERSION.RELEASE + " " + android.os.Build.MODEL + "\n" +
                android.util.Log.getStackTraceString(e)
            c.getSharedPreferences("king_crash", Context.MODE_PRIVATE).edit().putString("log", info.take(6000)).commit()
            old?.uncaughtException(t, e)
        }
    }

    fun showLastCrash(c: Context, next: () -> Unit) {
        val p = c.getSharedPreferences("king_crash", Context.MODE_PRIVATE)
        val log = p.getString("log", null) ?: return next()
        AlertDialog.Builder(c).setTitle("Crash log").setMessage(log).setCancelable(false)
            .setPositiveButton("Copy") { _, _ ->
                val cb = c.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cb.setPrimaryClip(android.content.ClipData.newPlainText("crash", log))
                p.edit().clear().apply(); next()
            }
            .setNegativeButton("OK") { _, _ -> p.edit().clear().apply(); next() }
            .show()
    }
}
