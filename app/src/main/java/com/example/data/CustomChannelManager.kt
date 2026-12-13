package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class CustomChannelManager(context: Context) {
    private val prefs = context.getSharedPreferences("custom_channels_prefs", Context.MODE_PRIVATE)
    
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
        
    private val channelListType = Types.newParameterizedType(List::class.java, Channel::class.java)
    private val channelAdapter = moshi.adapter<List<Channel>>(channelListType)
    
    private val stringSetType = Types.newParameterizedType(Set::class.java, String::class.java)
    private val stringSetAdapter = moshi.adapter<Set<String>>(stringSetType)
    
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    // Save/Get custom channels (user added)
    @Synchronized
    fun getCustomChannels(): List<Channel> {
        val json = prefs.getString("custom_channels", null) ?: return emptyList()
        return try {
            channelAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveCustomChannels(channels: List<Channel>) {
        val json = channelAdapter.toJson(channels)
        prefs.edit().putString("custom_channels", json).apply()
    }

    // Save/Get edited channels (user edited static channels)
    @Synchronized
    fun getEditedChannels(): List<Channel> {
        val json = prefs.getString("edited_channels", null) ?: return emptyList()
        return try {
            channelAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveEditedChannels(channels: List<Channel>) {
        val json = channelAdapter.toJson(channels)
        prefs.edit().putString("edited_channels", json).apply()
    }

    // Trash (deleted channels that can be restored)
    @Synchronized
    fun getTrashChannels(): List<Channel> {
        val json = prefs.getString("trash_channels", null) ?: return emptyList()
        return try {
            channelAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveTrashChannels(channels: List<Channel>) {
        prefs.edit().putString("trash_channels", channelAdapter.toJson(channels)).apply()
    }

    // Channels deleted for good from the Trash (never come back, even after "reset")
    // Stored as a JSON string so it can be synced like the other keys.
    @Synchronized
    fun getPurgedChannelIds(): Set<String> {
        val json = prefs.getString("purged_channels_set", null) ?: return emptySet()
        return try {
            val arr = org.json.JSONArray(json)
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    @Synchronized
    fun savePurgedChannelIds(ids: Set<String>) {
        val arr = org.json.JSONArray()
        ids.forEach { arr.put(it) }
        prefs.edit().putString("purged_channels_set", arr.toString()).apply()
    }

    // Save/Get deleted channel IDs
    @Synchronized
    fun getDeletedChannelIds(): Set<String> {
        val json = prefs.getString("deleted_channels", null) ?: return emptySet()
        return try {
            stringSetAdapter.fromJson(json) ?: emptySet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    @Synchronized
    fun saveDeletedChannelIds(ids: Set<String>) {
        val json = stringSetAdapter.toJson(ids)
        prefs.edit().putString("deleted_channels", json).apply()
    }

    // Save/Get custom categories (user added)
    @Synchronized
    fun getCustomCategories(): List<String> {
        val json = prefs.getString("custom_categories", null) ?: return emptyList()
        return try {
            stringListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveCustomCategories(categories: List<String>) {
        val json = stringListAdapter.toJson(categories)
        prefs.edit().putString("custom_categories", json).apply()
    }

    // Save/Get deleted categories
    @Synchronized
    fun getDeletedCategories(): Set<String> {
        val json = prefs.getString("deleted_categories", null) ?: return emptySet()
        return try {
            stringSetAdapter.fromJson(json) ?: emptySet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    @Synchronized
    fun saveDeletedCategories(categories: Set<String>) {
        val json = stringSetAdapter.toJson(categories)
        prefs.edit().putString("deleted_categories", json).apply()
    }

    // Save/Get channel display order (list of channel ids)
    @Synchronized
    fun getChannelOrder(): List<String> {
        val json = prefs.getString("channel_order", null) ?: return emptyList()
        return try {
            stringListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveChannelOrder(ids: List<String>) {
        val json = stringListAdapter.toJson(ids)
        prefs.edit().putString("channel_order", json).apply()
    }

    // Save/Get category display order (list of category names)
    @Synchronized
    fun getCategoryOrder(): List<String> {
        val json = prefs.getString("category_order", null) ?: return emptyList()
        return try {
            stringListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveCategoryOrder(names: List<String>) {
        val json = stringListAdapter.toJson(names)
        prefs.edit().putString("category_order", json).apply()
    }

    // Ad cards shown in the home carousel
    private val adListType = Types.newParameterizedType(List::class.java, AdEntry::class.java)
    private val adAdapter = moshi.adapter<List<AdEntry>>(adListType)

    // null = never edited, caller should use the built-in default ads
    @Synchronized
    fun getAds(): List<AdEntry>? {
        val json = prefs.getString("ads_list", null) ?: return null
        return try {
            adAdapter.fromJson(json)
        } catch (e: Exception) {
            null
        }
    }

    @Synchronized
    fun saveAds(ads: List<AdEntry>) {
        prefs.edit().putString("ads_list", adAdapter.toJson(ads)).apply()
    }
}
