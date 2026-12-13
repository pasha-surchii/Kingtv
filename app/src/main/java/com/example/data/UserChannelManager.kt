package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Channels added by the normal user (code 66780) from Settings -> My Channels.
 * They are stored ONLY on this phone (separate from the admin's cloud-synced
 * "custom_channels_prefs"), so no other phone and not the admin ever sees them.
 */
class UserChannelManager(context: Context) {
    private val prefs = context.getSharedPreferences("king_user_channels", Context.MODE_PRIVATE)

    @Synchronized
    fun getAll(): List<Channel> {
        val json = prefs.getString("items", null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull {
                val o = arr.optJSONObject(it) ?: return@mapNotNull null
                val id = o.optString("id")
                val url = o.optString("url")
                if (id.isBlank() || url.isBlank()) return@mapNotNull null
                Channel(
                    id = id,
                    name = o.optString("name"),
                    logoUrl = o.optString("logo"),
                    streamUrl = url,
                    category = o.optString("category", DEFAULT_CATEGORY),
                    language = o.optString("language", "Kurdish"),
                    description = o.optString("description", "My channel")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun save(list: List<Channel>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id).put("name", it.name).put("logo", it.logoUrl)
                    .put("url", it.streamUrl).put("category", it.category)
                    .put("language", it.language).put("description", it.description)
            )
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    companion object {
        const val DEFAULT_CATEGORY = "My Channels"
    }
}
