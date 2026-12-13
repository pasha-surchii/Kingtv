package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Personal channels and categories of a normal user (code 66780).
 * Stored ONLY on this phone: never synced to the cloud, never visible to other users or the admin.
 */
class UserChannelStore(context: Context) {
    private val prefs = context.getSharedPreferences("king_user_channels", Context.MODE_PRIVATE)

    @Synchronized
    fun all(): List<Channel> {
        val json = prefs.getString("list", null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = o.optString("id")
                val url = o.optString("url")
                if (id.isBlank() || url.isBlank()) {
                    null
                } else {
                    Channel(
                        id = id,
                        name = o.optString("name", "Channel"),
                        logoUrl = o.optString("logo", ""),
                        streamUrl = url,
                        category = o.optString("cat", CATEGORY).ifBlank { CATEGORY },
                        language = "Kurdish",
                        description = o.optString("desc", "My channel")
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    private fun save(list: List<Channel>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("logo", c.logoUrl)
                    .put("url", c.streamUrl)
                    .put("cat", c.category)
                    .put("desc", c.description)
            )
        }
        prefs.edit().putString("list", arr.toString()).apply()
    }

    /** Adds new channels at the end; a channel with the same id is replaced in place. */
    @Synchronized
    fun addAll(items: List<Channel>) {
        val current = all().toMutableList()
        items.forEach { n ->
            val idx = current.indexOfFirst { it.id == n.id }
            if (idx >= 0) current[idx] = n else current.add(n)
        }
        save(current)
    }

    @Synchronized
    fun remove(id: String) {
        save(all().filter { it.id != id })
    }

    /** Edits the name, the logo link and the category of one channel. */
    @Synchronized
    fun update(id: String, name: String, logo: String, category: String) {
        save(
            all().map {
                if (it.id == id) {
                    val newName = name.ifBlank { it.name }
                    it.copy(
                        name = newName,
                        logoUrl = if (logo.isBlank()) newName.take(2).uppercase() else logo.trim(),
                        category = category.ifBlank { CATEGORY }
                    )
                } else it
            }
        )
    }

    /** Moves one channel up (delta = -1) or down (delta = +1). */
    @Synchronized
    fun move(id: String, delta: Int) {
        val list = all().toMutableList()
        val i = list.indexOfFirst { it.id == id }
        if (i < 0) return
        val j = i + delta
        if (j < 0 || j >= list.size) return
        val t = list[i]
        list[i] = list[j]
        list[j] = t
        save(list)
    }

    // ---------- Personal categories ----------
    @Synchronized
    fun categories(): List<String> {
        val json = prefs.getString("cats", null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    private fun saveCategories(list: List<String>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString("cats", arr.toString()).apply()
    }

    @Synchronized
    fun addCategory(name: String): Boolean {
        val n = name.trim()
        if (n.isBlank() || n.equals(CATEGORY, ignoreCase = true)) return false
        val cur = categories()
        if (cur.any { it.equals(n, ignoreCase = true) }) return false
        saveCategories(cur + n)
        return true
    }

    /** Deletes a personal category; its channels move back to "My Channels" (they are NOT deleted). */
    @Synchronized
    fun removeCategory(name: String) {
        saveCategories(categories().filter { it != name })
        save(all().map { if (it.category == name) it.copy(category = CATEGORY) else it })
    }

    companion object {
        const val CATEGORY = "My Channels"
    }
}
