package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class LiaLanguage {
    ENGLISH,
    KURDISH,
    ARABIC
}

// Map for translation lookup
object Translations {
    private val strings = mapOf(
        LiaLanguage.ENGLISH to mapOf(
            "app_name" to "King TV",
            "search_hint" to "Search channels...",
            "about_us" to "About Us",
            "settings" to "Settings",
            "favorites" to "Favorites",
            "language" to "Languages",
            "dark_mode" to "Dark Mode",
            "light_mode" to "Light Mode",
            "kurdish" to "Kurdish (کوردی)",
            "arabic" to "Arabic (العربية)",
            "english" to "English",
            "social_media" to "Social Media",
            "about_text" to "King TV is your premier live streaming gateway to Kurdish and international TV channels. Watch your favorite content in high definition, anytime, anywhere.",
            "no_favorites" to "No favorite channels bookmarked yet!",
            "no_channels" to "No channels found matching search.",
            "live" to "LIVE",
            "tap_to_play" to "Tap any channel to stream live content",
            "exit_player" to "Exit Player",
            "follow_us" to "Follow us on:",
            "channel_list" to "Channel List",
            "categories" to "Categories",
            "all" to "All",
            "news" to "News",
            "sport" to "Sport",
            "movies" to "Movies",
            "drama" to "Drama",
            "kids" to "Kids",
            "documentary" to "Documentary",
            "family" to "Family",
            "religious" to "Religious",
            "account_gate" to "Account Authentication",
            "enter_code" to "Enter 5-digit PIN",
            "pin_invalid" to "PIN must be exactly 5 digits",
            "logout" to "Logout / Switch Account",
            "admin_panel" to "Admin Panel",
            "user_account" to "User Account",
            "enter" to "Enter",
            "cancel" to "Cancel",
            "register_account" to "Create New Account",
            "register_hint" to "Choose a unique 5-digit PIN to register your new account",
            "already_have_account" to "Already have an account? Login",
            "no_account_yet" to "Don't have an account? Create one",
            "code_exists" to "This PIN is already registered!",
            "register_success" to "Account created! Logging you in..."
        ),
        LiaLanguage.KURDISH to mapOf(
            "app_name" to "کینگ تیڤی",
            "search_hint" to "گەڕان بۆ کەناڵەکان...",
            "about_us" to "دەربارەی ئێمە",
            "settings" to "ڕێکخستنەکان",
            "favorites" to "دڵخوازەکان",
            "language" to "زمانەکان",
            "dark_mode" to "دۆخی تاریک",
            "light_mode" to "دۆخی ڕووناک",
            "kurdish" to "Kurdish (کوردی)",
            "arabic" to "Arabic (العربية)",
            "english" to "English (ئینگلیزی)",
            "social_media" to "تۆڕە کۆمەڵایەتییەکان",
            "about_text" to "کینگ تیڤی دەروازەی سەرەکی پەخشی ڕاستەوخۆیە بۆ کەناڵە کوردی و نێودەوڵەتییەکان. سەیری بەرنامە و کەناڵە دڵخوازەکانت بکە بە کوالێتی بەرز لە هەر کات و شوێنێکدا.",
            "no_favorites" to "هیچ کەناڵێک تا ئێستا سەر نەخراوە بۆ دڵخوازەکان!",
            "no_channels" to "هیچ کەناڵێک نەدۆزرایەوە بۆ ئەم گەڕانە.",
            "live" to "ڕاستەوخۆ",
            "tap_to_play" to "یەکێک لە کەناڵەکان هەڵبژێرە بۆ بینینی پەخشی ڕاستەوخۆ",
            "exit_player" to "داخستنی پلەیەر",
            "follow_us" to "فۆڵۆومان بکەن لە:",
            "channel_list" to "لیستی کەناڵەکان",
            "categories" to "هاوپۆلەکان",
            "all" to "هەمووی",
            "news" to "هەواڵ",
            "sport" to "وەرزش",
            "movies" to "فیلم",
            "drama" to "دراما",
            "kids" to "منداڵان",
            "documentary" to "بەڵگەفیلم",
            "family" to "خێزانی",
            "religious" to "ئایینی",
            "account_gate" to "دڵنیاکردنەوەی ئەکاونت",
            "enter_code" to "کۆدی ٥ ژمارەیی بنووسە",
            "pin_invalid" to "کۆدەکە دەبێت ڕێک ٥ ژمارە بێت",
            "logout" to "چوونەدەرەوە / گۆڕینی ئەکاونت",
            "admin_panel" to "پنێڵی ستافی سەرەکی",
            "user_account" to "ئەکاونتی بەکارهێنەر",
            "enter" to "بچۆ ژوورەوە",
            "cancel" to "داخستن",
            "register_account" to "دروستکردنی ئەکاونتی نوێ",
            "register_hint" to "کۆدێکی ٥ ژمارەیی تایبەت (PIN) بنووسە بۆ دروستکردنی ئەکاونتەکەت",
            "already_have_account" to "پێشتر ئەکاونتت دروستکردووە؟ بچۆ ژوورەوە",
            "no_account_yet" to "ئەکاونتت نییە؟ یەکێک دروست بکە",
            "code_exists" to "ئەم کۆدە پێشتر بەکارهێنراوە بۆ ئەکاونتێکی تر!",
            "register_success" to "ئەکاونتەکەت بە سەرکەوتوویی دروستکرا! دەچێتە ژوورەوە..."
        ),
        LiaLanguage.ARABIC to mapOf(
            "app_name" to "كينغ تي في",
            "search_hint" to "البحث عن القنوات...",
            "about_us" to "معلومات عنا",
            "settings" to "الإعدادات",
            "favorites" to "المفضلة",
            "language" to "اللغات",
            "dark_mode" to "الوضع الداكن",
            "light_mode" to "الوضع المضيء",
            "kurdish" to "Kurdish (كوردي)",
            "arabic" to "Arabic (العربية)",
            "english" to "English (إنجليزية)",
            "social_media" to "وسائل التواصل الاجتماعي",
            "about_text" to "كينغ تي في هو بوابتك المتميزة للبث المباشر للقنوات الكردية والعالمية. شاهد قنواتك الكردية المفضلة بدقة عالية في أي وقت ومكان.",
            "no_favorites" to "لم يتم إضافة أي قناة للمفضلة بعد!",
            "no_channels" to "لم يتم العثور على قنوات تطابق عملية البحث.",
            "live" to "مباشر",
            "tap_to_play" to "انقر على أي قناة لتشغيل البث المباشر",
            "exit_player" to "خروج",
            "follow_us" to "تابعنا على:",
            "channel_list" to "قائمة القنوات",
            "categories" to "الفئات",
            "all" to "الكل",
            "news" to "أخبار",
            "sport" to "رياضة",
            "movies" to "أفلام",
            "drama" to "دراما",
            "kids" to "أطفال",
            "documentary" to "وثائقي",
            "family" to "عائلي",
            "religious" to "ديني",
            "account_gate" to "توثيق الحساب",
            "enter_code" to "أدخل الرمز المكون من 5 أرقام",
            "pin_invalid" to "يجب أن يتكون الرمز من 5 أرقام بالضبط",
            "logout" to "تسجيل الخروج / تغيير الحساب",
            "admin_panel" to "لوحة الإدارة",
            "user_account" to "حساب المستخدم",
            "enter" to "دخول",
            "cancel" to "إلغاء",
            "register_account" to "إنشاء حساب جديد",
            "register_hint" to "اختر رمزًا مكونًا من 5 أرقام لتسجيل حسابك الجديد الفريد",
            "already_have_account" to "لديك حساب بالفعل؟ تسجيل الدخول",
            "no_account_yet" to "ليس لديك حساب؟ إنشاء حساب",
            "code_exists" to "هذا الرمز مسجل بالفعل لحساب آخر!",
            "register_success" to "تم إنشاء حسابك بنجاح! جاري الدخول..."
        )
    )

    fun getString(key: String, language: LiaLanguage): String {
        return strings[language]?.get(key) ?: strings[LiaLanguage.ENGLISH]?.get(key) ?: key
    }

    fun getCategoryName(category: String, language: LiaLanguage): String {
        if (category == UserChannelStore.CATEGORY) {
            return when (language) {
                LiaLanguage.KURDISH -> "کەناڵەکانم"
                LiaLanguage.ARABIC -> "قنواتي"
                else -> "My Channels"
            }
        }
        val key = category.lowercase()
        return strings[language]?.get(key) ?: strings[LiaLanguage.ENGLISH]?.get(key) ?: category.replaceFirstChar { it.uppercase() }
    }
}

class LiaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FavoriteRepository
    private val customChannelManager = CustomChannelManager(application)

    // Personal channels of the user account (66780): stored on this phone only, never synced
    private val userStore = UserChannelStore(application)
    private val _userChannels = MutableStateFlow(userStore.all())
    val userChannels: StateFlow<List<Channel>> = _userChannels.asStateFlow()
    private val _userCategories = MutableStateFlow(userStore.categories())
    val userCategories: StateFlow<List<String>> = _userCategories.asStateFlow()

    /** True for "My Channels" and for any category created by the user. */
    fun isUserCategory(name: String): Boolean =
        name == UserChannelStore.CATEGORY || name in _userCategories.value

    // Trash: deleted channels kept here so they can be restored
    private val _trash = MutableStateFlow(customChannelManager.getTrashChannels())
    val trash: StateFlow<List<Channel>> = _trash.asStateFlow()

    private fun addToTrash(channels: List<Channel>) {
        if (channels.isEmpty()) return
        val ids = channels.map { it.id }.toSet()
        val updated = _trash.value.filter { it.id !in ids } + channels
        _trash.value = updated
        customChannelManager.saveTrashChannels(updated)
    }

    private fun setTrash(list: List<Channel>) {
        _trash.value = list
        customChannelManager.saveTrashChannels(list)
    }

    fun restoreChannel(channel: Channel) {
        val staticMap = ChannelProvider.channelsList.associateBy { it.id }
        val deletedIds = customChannelManager.getDeletedChannelIds().toMutableSet()
        deletedIds.remove(channel.id)
        customChannelManager.saveDeletedChannelIds(deletedIds)
        val original = staticMap[channel.id]
        if (original == null) {
            val custom = customChannelManager.getCustomChannels().toMutableList()
            custom.removeAll { it.id == channel.id }
            custom.add(channel)
            customChannelManager.saveCustomChannels(custom)
        } else if (original != channel) {
            val edited = customChannelManager.getEditedChannels().toMutableList()
            edited.removeAll { it.id == channel.id }
            edited.add(channel)
            customChannelManager.saveEditedChannels(edited)
        }
        setTrash(_trash.value.filter { it.id != channel.id })
        refreshChannelsAndCategories()
    }

    fun restoreAllChannels(): Int {
        val items = _trash.value
        items.forEach { restoreChannel(it) }
        return items.size
    }

    // Permanently removes one channel from the trash
    fun deleteChannelForever(channel: Channel) {
        purgeIds(setOf(channel.id))
        setTrash(_trash.value.filter { it.id != channel.id })
        refreshChannelsAndCategories()
    }

    // Marks channels as permanently deleted: they stay hidden for good
    private fun purgeIds(ids: Set<String>) {
        customChannelManager.savePurgedChannelIds(customChannelManager.getPurgedChannelIds() + ids)
        customChannelManager.saveDeletedChannelIds(customChannelManager.getDeletedChannelIds() + ids)
        customChannelManager.saveCustomChannels(customChannelManager.getCustomChannels().filter { it.id !in ids })
        customChannelManager.saveEditedChannels(customChannelManager.getEditedChannels().filter { it.id !in ids })
    }

    // Permanently empties the trash
    fun emptyTrash(): Int {
        val n = _trash.value.size
        purgeIds(_trash.value.map { it.id }.toSet())
        setTrash(emptyList())
        refreshChannelsAndCategories()
        return n
    }

    private val _ads = MutableStateFlow(
        customChannelManager.getAds()?.let { resolveCloudAds(it, null) }
            ?: com.example.ui.components.AdsConfig.ads.mapIndexed { i, a ->
                com.example.data.AdEntry("default" + i, a.title, a.subtitle, a.url, "")
            }
    )
    val ads: StateFlow<List<com.example.data.AdEntry>> = _ads.asStateFlow()

    private val prefs = application.getSharedPreferences("lia_tv_prefs", android.content.Context.MODE_PRIVATE)

    // Firebase-backed account gate. Local PIN preferences never grant admin access.
    private val firebaseAuth = com.google.firebase.auth.FirebaseAuth.getInstance()
    private val adminUid = "5T1nuxLQIsRnxF8sDqqsI5JBKAe2"

    private val cloudPrefs = application.getSharedPreferences(
        "custom_channels_prefs", android.content.Context.MODE_PRIVATE
    )
    private val cloudCollection = com.google.firebase.firestore.FirebaseFirestore
        .getInstance().collection("groups").document("66780").collection("config")

    @Volatile private var cloudApplying = false
    @Volatile private var cloudReady = false
    private var cloudListener: com.google.firebase.firestore.ListenerRegistration? = null

    private val cloudKeys = listOf(
        "custom_channels", "edited_channels", "deleted_channels",
        "custom_categories", "deleted_categories", "channel_order",
        "category_order", "ads_list", "trash_channels", "purged_channels_set"
    )

    // Ads with a gallery image are shared as "cloud://<adId>/<timestamp>"; the image itself
    // is stored in the document "adimg_<adId>" and rebuilt on every phone.
    private fun cloudSafeValue(key: String, value: String): String {
        if (key != "ads_list") return value
        return try {
            val re = Regex("cloud_(.+)_(\\d+)\\.img")
            val arr = org.json.JSONArray(value)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val img = o.optString("imageUrl", "")
                if (img.startsWith("file://")) {
                    val m = re.matchEntire(img.substringAfterLast('/'))
                    o.put("imageUrl", if (m != null) "cloud://" + m.groupValues[1] + "/" + m.groupValues[2] else "")
                }
            }
            arr.toString()
        } catch (e: Exception) {
            value
        }
    }

    private fun adImageDir(): java.io.File =
        java.io.File(getApplication<Application>().filesDir, "ads").apply { mkdirs() }

    private fun resolveCloudAds(
        list: List<com.example.data.AdEntry>,
        snap: com.google.firebase.firestore.QuerySnapshot?
    ): List<com.example.data.AdEntry> {
        return list.map { ad ->
            if (!ad.imageUrl.startsWith("cloud://")) return@map ad
            try {
                val parts = ad.imageUrl.removePrefix("cloud://").split("/")
                if (parts.size != 2) return@map ad.copy(imageUrl = "")
                val id = parts[0]
                val ts = parts[1]
                val dir = adImageDir()
                val f = java.io.File(dir, "cloud_" + id + "_" + ts + ".img")
                if (!f.exists() || f.length() == 0L) {
                    val doc = snap?.documents?.firstOrNull { it.id == "adimg_" + id }
                    val b64 = doc?.getString("data")
                    if (b64 != null && doc.getLong("ts")?.toString() == ts) {
                        f.writeBytes(android.util.Base64.decode(b64, android.util.Base64.DEFAULT))
                        dir.listFiles()
                            ?.filter { it.name.startsWith("cloud_" + id + "_") && it != f }
                            ?.forEach { it.delete() }
                    }
                }
                if (f.exists() && f.length() > 0L) ad.copy(imageUrl = android.net.Uri.fromFile(f).toString())
                else ad.copy(imageUrl = "")
            } catch (e: Exception) {
                ad.copy(imageUrl = "")
            }
        }
    }

    private fun compressAdImage(path: String): ByteArray? {
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > 1600) sample *= 2
        val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = android.graphics.BitmapFactory.decodeFile(path, opts) ?: return null
        val scaled = if (bmp.width > 1280) {
            android.graphics.Bitmap.createScaledBitmap(
                bmp, 1280, (bmp.height * 1280f / bmp.width).toInt().coerceAtLeast(1), true
            )
        } else bmp
        var quality = 82
        var bytes: ByteArray
        do {
            val out = java.io.ByteArrayOutputStream()
            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, out)
            bytes = out.toByteArray()
            quality -= 10
        } while (bytes.size > 650_000 && quality >= 30)
        return bytes
    }

    // Uploads a gallery image to the cloud (admin only) and returns the local cached copy's uri
    private fun uploadAdImage(adId: String, fileUri: String): String? {
        return try {
            val path = android.net.Uri.parse(fileUri).path ?: return null
            val bytes = compressAdImage(path) ?: return null
            val ts = System.currentTimeMillis()
            val f = java.io.File(adImageDir(), "cloud_" + adId + "_" + ts + ".img")
            f.writeBytes(bytes)
            cloudCollection.document("adimg_" + adId).set(
                mapOf(
                    "data" to android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP),
                    "ts" to ts
                )
            ).addOnFailureListener {
                android.util.Log.e("KingCloud", "Ad image upload failed", it)
            }
            java.io.File(path).delete()
            android.net.Uri.fromFile(f).toString()
        } catch (e: Exception) {
            android.util.Log.e("KingCloud", "Ad image prepare failed", e)
            null
        }
    }

    // ---------- Notification inbox (bell icon) ----------
    private val _inbox = MutableStateFlow(KingInbox.all(application))
    val inbox: StateFlow<List<InboxItem>> = _inbox.asStateFlow()
    private val _inboxLastRead = MutableStateFlow(KingInbox.lastRead(application))
    val inboxLastRead: StateFlow<Long> = _inboxLastRead.asStateFlow()

    private fun pushNotification(text: String, link: String = "") {
        _inbox.value = KingInbox.add(getApplication(), text, link)
        KingNotifier.show(getApplication(), text, link)
    }

    fun markInboxRead() {
        _inboxLastRead.value = KingInbox.markRead(getApplication())
    }

    fun clearInbox() {
        KingInbox.clear(getApplication())
        _inbox.value = emptyList()
    }

    private val cloudPreferenceListener =
        android.content.SharedPreferences.OnSharedPreferenceChangeListener { shared, key ->
            if (key != null && key in cloudKeys && cloudReady && !cloudApplying &&
                firebaseAuth.currentUser?.uid == adminUid) {
                val ref = cloudCollection.document(key)
                val value = shared.getString(key, null)
                if (value == null) {
                    ref.delete().addOnFailureListener {
                        android.util.Log.e("KingCloud", "Cloud delete failed: $key", it)
                    }
                } else {
                    ref.set(mapOf("value" to cloudSafeValue(key, value)))
                        .addOnFailureListener {
                            android.util.Log.e("KingCloud", "Cloud save failed: $key", it)
                            android.os.Handler(android.os.Looper.getMainLooper()).post { android.widget.Toast.makeText(getApplication(), "Cloud save failed: " + it.message, android.widget.Toast.LENGTH_LONG).show() }
                        }
                }
            }
        }

    private fun syncService(on: Boolean) {
        val app = getApplication<Application>()
        val i = android.content.Intent(app, com.example.data.KingSyncService::class.java)
        try {
            // Channel-change notifications are disabled, so the background service is never started
            app.stopService(i)
        } catch (e: Exception) {
            android.util.Log.e("KingSync", "Service toggle failed", e)
        }
    }

    private val inboxListener =
        android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "items") _inbox.value = KingInbox.all(getApplication())
        }

    // Admin and user keep separate inboxes: reload when the account changes
    private fun reloadInbox() {
        _inbox.value = KingInbox.all(getApplication())
        _inboxLastRead.value = KingInbox.lastRead(getApplication())
    }

    // ---------- Manage Devices (phones logged in with code 66780) ----------
    private val devicesCollection = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        .collection("groups").document("66780").collection("devices")
    private val _devices = MutableStateFlow<List<DeviceInfo>>(emptyList())
    val devices: StateFlow<List<DeviceInfo>> = _devices.asStateFlow()
    private var devicesListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var ownDeviceListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var heartbeatJob: kotlinx.coroutines.Job? = null
    private val _devicesError = MutableStateFlow<String?>(null)
    val devicesError: StateFlow<String?> = _devicesError.asStateFlow()

    private fun deviceId(): String {
        val id = android.provider.Settings.Secure.getString(
            getApplication<Application>().contentResolver, android.provider.Settings.Secure.ANDROID_ID
        )
        if (!id.isNullOrBlank()) return id
        return prefs.getString("device_uuid", null)
            ?: java.util.UUID.randomUUID().toString().also { prefs.edit().putString("device_uuid", it).apply() }
    }

    private fun deviceName(): String {
        val maker = android.os.Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = android.os.Build.MODEL
        return if (model.startsWith(maker, ignoreCase = true)) model else "$maker $model"
    }

    // A normal user phone registers itself and listens for being blocked by the admin
    private fun registerThisDevice() {
        val ref = devicesCollection.document(deviceId())
        val now = System.currentTimeMillis()
        ref.get().addOnSuccessListener { doc ->
            val data = hashMapOf<String, Any>(
                "name" to deviceName(),
                "androidVersion" to android.os.Build.VERSION.RELEASE,
                "appVersion" to com.liatv.player.BuildConfig.VERSION_NAME,
                "lastSeen" to now
            )
            if (!doc.exists()) {
                data["firstSeen"] = now
                data["blocked"] = false
            }
            ref.set(data, com.google.firebase.firestore.SetOptions.merge())
                .addOnFailureListener { android.util.Log.e("KingDevices", "Register failed", it) }
        }.addOnFailureListener { android.util.Log.e("KingDevices", "Device read failed", it) }

        ownDeviceListener?.remove()
        ownDeviceListener = ref.addSnapshotListener { snap, _ ->
            if (snap != null && snap.getBoolean("blocked") == true) onDeviceBlocked()
        }

        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(5 * 60 * 1000L)
                ref.update("lastSeen", System.currentTimeMillis())
            }
        }
    }

    private fun onDeviceBlocked() {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            android.widget.Toast.makeText(
                getApplication(), "ئەم ئامێرە لەلایەن ئەدمینەوە بلۆک کراوە", android.widget.Toast.LENGTH_LONG
            ).show()
            logoutAccount()
        }
    }

    private fun startDevicesListener() {
        devicesListener?.remove()
        devicesListener = devicesCollection.addSnapshotListener { snap, error ->
            if (error != null) {
                android.util.Log.e("KingDevices", "Devices listener failed", error)
                _devicesError.value = error.message ?: "Unknown error"
                return@addSnapshotListener
            }
            _devicesError.value = null
            _devices.value = snap?.documents?.map { d ->
                DeviceInfo(
                    id = d.id,
                    name = d.getString("name") ?: "Unknown device",
                    androidVersion = d.getString("androidVersion") ?: "",
                    appVersion = d.getString("appVersion") ?: "",
                    firstSeen = d.getLong("firstSeen") ?: 0L,
                    lastSeen = d.getLong("lastSeen") ?: 0L,
                    blocked = d.getBoolean("blocked") ?: false
                )
            }?.sortedByDescending { it.lastSeen } ?: emptyList()
        }
    }

    fun setDeviceBlocked(id: String, blocked: Boolean) {
        if (firebaseAuth.currentUser?.uid != adminUid) return
        devicesCollection.document(id).update("blocked", blocked)
            .addOnFailureListener {
                android.util.Log.e("KingDevices", "Block failed", it)
                _devicesError.value = it.message ?: "Block failed"
            }
    }

    fun deleteDevice(id: String) {
        if (firebaseAuth.currentUser?.uid != adminUid) return
        devicesCollection.document(id).delete()
            .addOnFailureListener {
                android.util.Log.e("KingDevices", "Delete failed", it)
                _devicesError.value = it.message ?: "Delete failed"
            }
    }

    private fun stopCloudSync() {
        devicesListener?.remove(); devicesListener = null
        ownDeviceListener?.remove(); ownDeviceListener = null
        heartbeatJob?.cancel(); heartbeatJob = null
        cloudReady = false
        cloudListener?.remove()
        cloudListener = null
        cloudPrefs.unregisterOnSharedPreferenceChangeListener(cloudPreferenceListener)
    }

    private fun startCloudSync() {
        stopCloudSync()
        cloudPrefs.registerOnSharedPreferenceChangeListener(cloudPreferenceListener)
        if (firebaseAuth.currentUser?.uid == adminUid) startDevicesListener() else registerThisDevice()

        cloudCollection.get()
            .addOnSuccessListener { snapshot ->
                val isAdminUser = firebaseAuth.currentUser?.uid == adminUid

                fun listenForCloud() {
                    cloudListener?.remove()
                    var firstSnapshot = true
                    cloudListener = cloudCollection.addSnapshotListener { data, error ->
                        if (error != null) {
                            android.util.Log.e("KingCloud", "Cloud listener failed", error)
                            return@addSnapshotListener
                        }
                        if (data == null) return@addSnapshotListener

                        // Notification (user 66780 + admin); shared de-duplication with KingSyncService
                        com.example.data.KingChangeNotifier.process(getApplication(), data)

                        // Detect what the admin changed (before applying) so we can notify this phone
                        val isAdminNow = firebaseAuth.currentUser?.uid == adminUid
                        val hadLocalData = cloudKeys.any { cloudPrefs.getString(it, null) != null }
                        val changedKeys = data.documents
                            .filter { d ->
                                val v = d.getString("value")
                                d.id in cloudKeys && d.id != "trash_channels" && d.id != "purged_channels_set" &&
                                    v != null && v != cloudPrefs.getString(d.id, null)
                            }
                            .map { it.id }
                        val knownChannelIds = customChannelManager.getCustomChannels().map { it.id }.toSet()

                        cloudApplying = true
                        try {
                            val editor = cloudPrefs.edit()
                            data.documents.forEach { doc ->
                                if (doc.id in cloudKeys) {
                                    val value = doc.getString("value")
                                    if (value != null) editor.putString(doc.id, value)
                                }
                            }
                            editor.commit()
                            customChannelManager.getAds()?.let { _ads.value = resolveCloudAds(it, data) }
                            if (changedKeys.isNotEmpty()) refreshChannelsAndCategories()

                            if (!isAdminNow && !data.metadata.hasPendingWrites() &&
                                changedKeys.isNotEmpty() && (!firstSnapshot || hadLocalData)) {
                                val added = customChannelManager.getCustomChannels()
                                    .filter { it.id !in knownChannelIds }
                                    .map { it.name }
                                val msg = when {
                                    added.isNotEmpty() ->
                                        "کەناڵی نوێ زیادکرا: " + added.take(3).joinToString("، ") +
                                            (if (added.size > 3) " +" + (added.size - 3) else "")
                                    changedKeys.all { it == "ads_list" } ->
                                        "ڕیکلامی نوێ زیادکرا یان گۆڕدرا"
                                    else -> "گۆڕانکاری نوێ لە King TV کرا"
                                }
                                // Notification + inbox entry are handled by KingSyncService
                            }

                            // New app version: admin publishes it, other phones get a notification
                            val remoteVersion = data.documents
                                .firstOrNull { it.id == "app_version" }?.getLong("versionCode")?.toInt() ?: 0
                            val myVersion = com.liatv.player.BuildConfig.VERSION_CODE
                            if (isAdminNow) {
                                if (remoteVersion < myVersion) {
                                    cloudCollection.document("app_version").set(
                                        mapOf(
                                            "versionCode" to myVersion,
                                            "versionName" to com.liatv.player.BuildConfig.VERSION_NAME
                                        )
                                    )
                                }
                            } else if (remoteVersion > myVersion) {
                                val noticePrefs = getApplication<Application>()
                                    .getSharedPreferences("lia_notice", android.content.Context.MODE_PRIVATE)
                                if (noticePrefs.getInt("notified_version", 0) < remoteVersion) {
                                    noticePrefs.edit().putInt("notified_version", remoteVersion).apply()
                                    pushNotification(
                                        "ئەپڵیکەیشنی King TV نوێ کراوە بە وەشانی نوێ ئەپڵیکەیشنەکە نوێ بکەوە سەردانی چەناڵی Telegram بکە بۆ نوێ کردنەوەی ئەپڵیکەیشنی King TV",
                                        com.example.ui.components.UpdateConfig.TELEGRAM_URL
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("KingCloud", "Cloud apply failed", e)
                        } finally {
                            cloudApplying = false
                            cloudReady = true
                            firstSnapshot = false
                        }
                    }
                }

                if (snapshot.isEmpty && isAdminUser) {
                    val batch = com.google.firebase.firestore.FirebaseFirestore
                        .getInstance().batch()
                    cloudKeys.forEach { key ->
                        val value = cloudPrefs.getString(key, null) ?: return@forEach
                        batch.set(
                            cloudCollection.document(key),
                            mapOf("value" to cloudSafeValue(key, value))
                        )
                    }
                    batch.commit()
                        .addOnSuccessListener { listenForCloud() }
                        .addOnFailureListener {
                            android.util.Log.e("KingCloud", "Initial migration failed", it)
                            listenForCloud()
                        }
                } else {
                    listenForCloud()
                }
            }
            .addOnFailureListener {
                android.util.Log.e("KingCloud", "Cloud read failed", it)
            }
    }

    private fun accountCodeFor(user: com.google.firebase.auth.FirebaseUser?): String? {
        return when {
            user == null -> null
            user.uid == adminUid -> "19970"
            user.isAnonymous -> "66780"
            else -> null
        }
    }

    private val _currentUserCode = MutableStateFlow(accountCodeFor(firebaseAuth.currentUser))
    val currentUserCode: StateFlow<String?> = _currentUserCode.asStateFlow()

    val isAdmin: StateFlow<Boolean> = _currentUserCode
        .map { it == "19970" && firebaseAuth.currentUser?.uid == adminUid }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun loginAccount(code: String, onResult: (Boolean) -> Unit) {
        if (code != "66780") {
            onResult(false)
            return
        }
        firebaseAuth.signInAnonymously()
            .addOnCompleteListener { task ->
                if (task.isSuccessful && firebaseAuth.currentUser?.isAnonymous == true) {
                    _currentUserCode.value = "66780"
                    refreshChannelsAndCategories()
                    reloadInbox()
                    prefs.edit().remove("logged_in_user_code").apply()
                    startCloudSync()
                    syncService(true)
                    onResult(true)
                } else {
                    _currentUserCode.value = null
                    onResult(false)
                }
            }
    }

    fun loginAdmin(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            onResult(false, "Enter admin email and password.")
            return
        }
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                val user = firebaseAuth.currentUser
                if (task.isSuccessful && user != null && user.uid == adminUid) {
                    _currentUserCode.value = "19970"
                    refreshChannelsAndCategories()
                    reloadInbox()
                    prefs.edit().remove("logged_in_user_code").apply()
                    startCloudSync()
                    syncService(true)
                    onResult(true, null)
                } else {
                    firebaseAuth.signOut()
                    _currentUserCode.value = null
                    onResult(false, "Admin authentication failed. Check your credentials.")
                }
            }
    }

    // Admin only: leave the admin session and enter the user account (66780) directly
    fun switchToUserAccount(onResult: (Boolean) -> Unit) {
        if (firebaseAuth.currentUser?.uid != adminUid) {
            onResult(false)
            return
        }
        stopCloudSync()
        firebaseAuth.signOut()
        loginAccount("66780", onResult)
    }

    fun logoutAccount() {
        syncService(false)
        stopCloudSync()
        firebaseAuth.signOut()
        _currentUserCode.value = null
        refreshChannelsAndCategories()
        prefs.edit().remove("logged_in_user_code").apply()
    }

    // Base UI States
    private val _currentLanguage = MutableStateFlow(LiaLanguage.ENGLISH)
    val currentLanguage: StateFlow<LiaLanguage> = _currentLanguage.asStateFlow()

    private val _themeColor = MutableStateFlow(
        0xFF3B82F6.toInt()
    )
    val themeColor: StateFlow<Int> = _themeColor.asStateFlow()

    fun setThemeColor(colorHex: Int) {
        _themeColor.value = colorHex
        prefs.edit().putInt("theme_color", colorHex).apply()
    }

    private val _isDarkMode = MutableStateFlow(true) // Forced dark mode
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _currentPlayingChannel = MutableStateFlow<Channel?>(null)
    val currentPlayingChannel: StateFlow<Channel?> = _currentPlayingChannel.asStateFlow()

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    // Dynamic Lists using MutableStateFlow
    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels: StateFlow<List<Channel>> = _channels.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(listOf("All"))
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    private fun refreshChannelsAndCategories() {
        val customChannels = customChannelManager.getCustomChannels()
        val editedChannels = customChannelManager.getEditedChannels()
        val deletedChannelIds = customChannelManager.getDeletedChannelIds() + customChannelManager.getPurgedChannelIds()

        // Map static channels, overrides with edited channels and filters out deleted
        val editedMap = editedChannels.associateBy { it.id }
        val mappedStatic = ChannelProvider.channelsList.map { staticCh ->
            editedMap[staticCh.id] ?: staticCh
        }.filter { staticCh ->
            staticCh.id !in deletedChannelIds
        }

        // Add custom channels (not in deleted list) and check for edits
        val customFiltered = customChannels.filter { it.id !in deletedChannelIds }
        val customMapped = customFiltered.map { customCh ->
            editedMap[customCh.id] ?: customCh
        }

        // Personal channels (code 66780 only, only on this phone)
        val userChannelsNow = if (_currentUserCode.value == "66780") userStore.all() else emptyList()
        val allChannels = mappedStatic + customMapped + userChannelsNow
        val orderRank = HashMap<String, Int>()
        customChannelManager.getChannelOrder().forEachIndexed { i, id -> if (id !in orderRank) orderRank[id] = i }
        val orderedChannels = if (orderRank.isEmpty()) allChannels else allChannels.sortedBy { orderRank[it.id] ?: Int.MAX_VALUE }
        // Process categories
        val customCategories = customChannelManager.getCustomCategories()
        val deletedCategories = customChannelManager.getDeletedCategories()

        val originalNoAll = ChannelProvider.categories.filter { !it.equals("All", ignoreCase = true) }
        val mergedCategories = (originalNoAll + customCategories).distinct().filter { 
            it !in deletedCategories 
        }
        
        val catOrder = customChannelManager.getCategoryOrder()
        val orderedCatsBase = if (catOrder.isEmpty()) mergedCategories else mergedCategories.sortedBy { c -> catOrder.indexOf(c).let { if (it < 0) Int.MAX_VALUE else it } }
        val userCatsUsed = userChannelsNow.map { it.category }.distinct().filter { it !in orderedCatsBase }
        val orderedCats = orderedCatsBase + userCatsUsed
        // Publish the final order ONCE (no intermediate order = no flicker)
        _channels.value = if (catOrder.isNotEmpty()) orderedChannels.sortedBy { ch -> orderedCats.indexOf(ch.category).let { if (it < 0) Int.MAX_VALUE else it } } else orderedChannels
        _categories.value = listOf("All") + orderedCats
    }

    init {
        val database = AppDatabase.getDatabase(application)
        val favoriteDao = database.favoriteDao()
        
        repository = FavoriteRepository(favoriteDao)

        // Observe favorites from database
        viewModelScope.launch {
            repository.allFavorites.collectLatest { favoriteList ->
                _favorites.value = favoriteList.map { it.channelId }.toSet()
            }
        }

        // Initialize state
        refreshChannelsAndCategories()
        listOf("king_inbox_admin", "king_inbox_user").forEach {
            application.getSharedPreferences(it, android.content.Context.MODE_PRIVATE)
                .registerOnSharedPreferenceChangeListener(inboxListener)
        }
        if (firebaseAuth.currentUser != null) {
            startCloudSync()
            syncService(true)
        }
    }

    // Dynamic combined filtered channels flow
    val filteredChannels: StateFlow<List<Channel>> = combine(
        channels,
        _searchQuery,
        _selectedCategory,
        _showFavoritesOnly,
        _favorites
    ) { channelsList, query, category, favOnly, favs ->
        channelsList.filter { channel ->
            val matchesSearch = if (query.trim().isEmpty()) {
                true
            } else {
                channel.name.contains(query, ignoreCase = true) ||
                        channel.description.contains(query, ignoreCase = true) ||
                        channel.category.contains(query, ignoreCase = true)
            }

            val matchesCategory = if (category == "All") {
                true
            } else {
                channel.category.equals(category, ignoreCase = true)
            }

            val matchesFavorites = if (favOnly) {
                favs.contains(channel.id)
            } else {
                true
            }

            matchesSearch && matchesCategory && matchesFavorites
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @Suppress("UNUSED_PARAMETER")
    fun setLanguage(language: LiaLanguage) {
        _currentLanguage.value = LiaLanguage.ENGLISH
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setShowFavoritesOnly(show: Boolean) {
        _showFavoritesOnly.value = show
    }

    fun playChannel(channel: Channel?) {
        _currentPlayingChannel.value = channel
    }

    fun toggleFavorite(channelId: String) {
        viewModelScope.launch {
            if (_favorites.value.contains(channelId)) {
                repository.removeFavorite(channelId)
            } else {
                repository.addFavorite(channelId)
            }
        }
    }

    // HELPER / MANAGEMENT ACTIONS FOR CREATOR PANEL
    fun addChannel(channel: Channel) {
        val currentArr = customChannelManager.getCustomChannels().toMutableList()
        currentArr.removeAll { it.id == channel.id }
        currentArr.add(channel)
        customChannelManager.saveCustomChannels(currentArr)
        
        // Remove from deleted list just in case it was deleted earlier
        val deletedIds = customChannelManager.getDeletedChannelIds().toMutableSet()
        if (deletedIds.remove(channel.id)) {
            customChannelManager.saveDeletedChannelIds(deletedIds)
        }
        
        refreshChannelsAndCategories()
    }

    // Kotlin source for one channel, ready to paste into ChannelData.kt
    fun channelToKotlin(ch: Channel): String {
        fun esc(v: String) = v.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")
        return "        Channel(\n" +
            "            id = \"${esc(ch.id)}\",\n" +
            "            name = \"${esc(ch.name)}\",\n" +
            "            logoUrl = \"${esc(ch.logoUrl)}\",\n" +
            "            streamUrl = \"${esc(ch.streamUrl)}\",\n" +
            "            category = \"${esc(ch.category)}\",\n" +
            "            language = \"${esc(ch.language)}\",\n" +
            "            description = \"${esc(ch.description)}\"\n" +
            "        ),"
    }

    fun updateChannel(channel: Channel) {
        val editedArr = customChannelManager.getEditedChannels().toMutableList()
        editedArr.removeAll { it.id == channel.id }
        editedArr.add(channel)
        customChannelManager.saveEditedChannels(editedArr)
        
        refreshChannelsAndCategories()
    }

    fun deleteChannel(channel: Channel) {
        addToTrash(listOf(channel))
        val deletedIds = customChannelManager.getDeletedChannelIds().toMutableSet()
        deletedIds.add(channel.id)
        customChannelManager.saveDeletedChannelIds(deletedIds)

        // Remove from custom additions list too
        val customArr = customChannelManager.getCustomChannels().toMutableList()
        customArr.removeAll { it.id == channel.id }
        customChannelManager.saveCustomChannels(customArr)

        // Remove from user edited list too
        val editedArr = customChannelManager.getEditedChannels().toMutableList()
        editedArr.removeAll { it.id == channel.id }
        customChannelManager.saveEditedChannels(editedArr)

        if (_currentPlayingChannel.value?.id == channel.id) {
            _currentPlayingChannel.value = null
        }
        
        refreshChannelsAndCategories()
    }


    fun addCategory(categoryName: String) {
        if (categoryName.isNotBlank() && !categoryName.equals("All", ignoreCase = true)) {
            val currentArr = customChannelManager.getCustomCategories().toMutableList()
            if (!currentArr.contains(categoryName)) {
                currentArr.add(categoryName)
                customChannelManager.saveCustomCategories(currentArr)
            }
            // Ensure not in deleted categories
            val deletedCats = customChannelManager.getDeletedCategories().toMutableSet()
            if (deletedCats.remove(categoryName)) {
                customChannelManager.saveDeletedCategories(deletedCats)
            }
            refreshChannelsAndCategories()
        }
    }

    fun deleteCategory(categoryName: String) {
        if (!categoryName.equals("All", ignoreCase = true)) {
            val deletedCats = customChannelManager.getDeletedCategories().toMutableSet()
            deletedCats.add(categoryName)
            customChannelManager.saveDeletedCategories(deletedCats)

            val customArr = customChannelManager.getCustomCategories().toMutableList()
            customArr.remove(categoryName)
            customChannelManager.saveCustomCategories(customArr)

            refreshChannelsAndCategories()
        }
    }

    // Saves parsed channels, replacing any with the same id (prevents duplicates),
    // and registers any new categories. Runs off the main thread.
    private fun saveImportedChannels(parsed: List<Channel>) {
        val importedIds = parsed.map { it.id }.toSet()
        customChannelManager.savePurgedChannelIds(customChannelManager.getPurgedChannelIds() - importedIds)
        customChannelManager.saveDeletedChannelIds(customChannelManager.getDeletedChannelIds() - importedIds)
        val existing = customChannelManager.getCustomChannels()
        val merged = (existing.associateBy { it.id } + parsed.associateBy { it.id }).values.toList()
        customChannelManager.saveCustomChannels(merged)

        val currentCats = customChannelManager.getCustomCategories().toMutableList()
        var catChanged = false
        parsed.map { it.category }.distinct().forEach { cat ->
            if (cat.isNotBlank() && !cat.equals("All", ignoreCase = true) && !currentCats.contains(cat)) {
                currentCats.add(cat)
                catChanged = true
            }
        }
        if (catChanged) customChannelManager.saveCustomCategories(currentCats)
    }

    fun importChannelsFromM3u(m3uText: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val count = try {
                val parsed = parseM3uText(m3uText)
                if (parsed.isNotEmpty()) saveImportedChannels(parsed)
                parsed.size
            } catch (e: Exception) {
                0
            }
            withContext(Dispatchers.Main) {
                if (count > 0) refreshChannelsAndCategories()
                onComplete(count)
            }
        }
    }

    fun importChannelsFromM3uUrl(m3uUrl: String, onComplete: (Int) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = m3uUrl.trim()

                // Direct media link (.mp4 / .ts / ...): add it as one channel, no download needed
                if (isDirectMedia(url)) {
                    saveImportedChannels(listOf(channelFromUrl(url, 0)))
                    withContext(Dispatchers.Main) {
                        refreshChannelsAndCategories()
                        onComplete(1)
                    }
                    return@launch
                }

                val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.instanceFollowRedirects = true
                connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                var singleStream = false
                var content = ""
                try {
                    val ct = (connection.contentType ?: "").lowercase()
                    if (ct.startsWith("video/") || ct.startsWith("audio/") || ct.contains("mp2t")) {
                        singleStream = true
                    } else {
                        val buf = StringBuilder()
                        connection.inputStream.bufferedReader().use { r ->
                            val chunk = CharArray(8192)
                            while (buf.length < 3_000_000) {
                                val n = r.read(chunk)
                                if (n < 0) break
                                buf.append(chunk, 0, n)
                            }
                        }
                        content = buf.toString()
                    }
                } finally {
                    connection.disconnect()
                }

                // A single HLS stream (.m3u8 master / media playlist) = one channel
                if (!singleStream && isHlsStreamPlaylist(content)) singleStream = true

                val parsed = if (singleStream) listOf(channelFromUrl(url, 0)) else parseM3uText(content)
                if (parsed.isNotEmpty()) saveImportedChannels(parsed)
                withContext(Dispatchers.Main) {
                    if (parsed.isNotEmpty()) refreshChannelsAndCategories()
                    onComplete(parsed.size)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e.localizedMessage ?: "Failed to load URL")
                }
            }
        }
    }

    private val directMediaExtensions =
        listOf("mp4", "m4v", "mkv", "webm", "mov", "avi", "ts", "m2ts", "mp3", "aac")
    private val videoFileExtensions = listOf("mp4", "m4v", "mkv", "webm", "mov", "avi")

    private fun urlPath(url: String) = url.substringBefore('?').substringBefore('#').lowercase()

    private fun isDirectMedia(url: String): Boolean {
        val path = urlPath(url)
        return directMediaExtensions.any { path.endsWith(".$it") }
    }

    // True for a single HLS stream (not a channel list): has HLS tags, no #EXTINF channel names
    private fun isHlsStreamPlaylist(text: String): Boolean {
        if (text.contains("#EXT-X-STREAM-INF") || text.contains("#EXT-X-TARGETDURATION") ||
            text.contains("#EXT-X-MEDIA-SEQUENCE")) return true
        return false
    }

    private fun channelFromUrl(rawUrl: String, index: Int, name: String = "", logo: String = "", category: String = ""): Channel {
        val url = rawUrl.trim()
        val path = url.substringBefore('?').substringBefore('#').trimEnd('/')
        val segments = path.substringAfter("://").split('/').filter { it.isNotBlank() }
        val host = segments.firstOrNull() ?: "Stream"
        val fileSegment = if (segments.size > 1) segments.last() else ""
        val generic = setOf("index", "master", "playlist", "chunklist", "stream", "mono", "live", "hls", "manifest")
        var base = fileSegment.substringBeforeLast('.', fileSegment)
        if (base.isBlank() || base.lowercase() in generic || base.all { it.isDigit() }) {
            base = if (segments.size > 2) segments[segments.size - 2] else host
        }
        val decoded = try {
            java.net.URLDecoder.decode(base.replace('_', ' ').replace('-', ' '), "UTF-8")
        } catch (e: Exception) { base }
        val finalName = name.ifBlank { decoded.trim().ifBlank { "Stream ${index + 1}" } }
        val isVideoFile = videoFileExtensions.any { urlPath(url).endsWith(".$it") }
        return Channel(
            id = "m3u_" + java.util.UUID.nameUUIDFromBytes(url.toByteArray()).toString().take(12),
            name = finalName,
            logoUrl = logo.ifBlank { finalName.take(2).uppercase() },
            streamUrl = url,
            category = category.ifBlank { if (isVideoFile) "Movies" else "News" },
            language = "Kurdish",
            description = "Imported stream"
        )
    }

    // ---------- Dual Stream (split screen) ----------
    private val _dualSlots = MutableStateFlow<List<Channel?>>(listOf(null, null))
    val dualSlots: StateFlow<List<Channel?>> = _dualSlots.asStateFlow()
    private val _dualOpen = MutableStateFlow(false)
    val dualOpen: StateFlow<Boolean> = _dualOpen.asStateFlow()

    /** "+" on a channel card: fills the first free screen; the split view opens when both are filled. */
    fun dualAdd(channel: Channel): Int {
        val cur = _dualSlots.value
        if (cur.any { it?.id == channel.id }) return cur.count { it != null }
        val idx = if (cur[0] == null) 0 else 1
        val next = cur.toMutableList()
        next[idx] = channel
        _dualSlots.value = next
        val filled = next.count { it != null }
        if (filled >= 2) {
            playChannel(null)
            _dualOpen.value = true
        }
        return filled
    }

    fun dualOpenView() {
        playChannel(null)
        _dualOpen.value = true
    }

    fun dualSetSlot(index: Int, channel: Channel?) {
        if (index !in 0..1) return
        val next = _dualSlots.value.toMutableList()
        next[index] = channel
        _dualSlots.value = next
        if (next.all { it == null }) _dualOpen.value = false
    }

    fun dualClose() {
        _dualOpen.value = false
        _dualSlots.value = listOf(null, null)
    }

    // ---------- Personal channels (user code 66780): this phone only ----------
    private fun refreshUserChannels() {
        _userChannels.value = userStore.all()
        _userCategories.value = userStore.categories()
        refreshChannelsAndCategories()
    }

    fun removeUserChannel(id: String) {
        userStore.remove(id)
        refreshUserChannels()
    }

    fun moveUserChannel(id: String, delta: Int) {
        userStore.move(id, delta)
        refreshUserChannels()
    }

    fun updateUserChannel(id: String, name: String, logo: String, category: String) {
        userStore.update(id, name, logo, category)
        refreshUserChannels()
    }

    /** Returns false when the name is empty or already exists. */
    fun addUserCategory(name: String): Boolean {
        val ok = userStore.addCategory(name)
        if (ok) refreshUserChannels()
        return ok
    }

    fun removeUserCategory(name: String) {
        userStore.removeCategory(name)
        if (_selectedCategory.value == name) _selectedCategory.value = "All"
        refreshUserChannels()
    }

    /**
     * Adds one or more channels from a link (m3u8 / m3u / ts / mp4) or pasted text.
     * [name] and [logo] are used only when exactly one channel is added.
     */
    fun addUserChannels(
        input: String,
        name: String,
        logo: String,
        category: String,
        onComplete: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val ku = _currentLanguage.value == LiaLanguage.KURDISH
            try {
                val parsed = loadChannelsFromInput(input.trim())
                if (parsed.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        onError(if (ku) "هیچ کەناڵێک نەدۆزرایەوە" else "No channels found")
                    }
                    return@launch
                }
                val single = parsed.size == 1
                val cat = category.ifBlank { UserChannelStore.CATEGORY }
                val mine = parsed.map {
                    it.copy(
                        id = "user_" + it.id.removePrefix("m3u_"),
                        name = if (single && name.isNotBlank()) name.trim() else it.name,
                        logoUrl = if (single && logo.isNotBlank()) logo.trim() else it.logoUrl,
                        category = cat,
                        description = "My channel"
                    )
                }
                userStore.addAll(mine)
                withContext(Dispatchers.Main) {
                    refreshUserChannels()
                    onComplete(mine.size)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(if (ku) "لینکەکە نادروستە یان نەکرایەوە" else "Invalid link or it could not be opened")
                }
            }
        }
    }

    private fun loadChannelsFromInput(text: String): List<Channel> {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()
        // Pasted M3U text, or several links (one per line)
        if (text.contains("#EXTM3U") || text.contains("#EXTINF") || lines.size > 1) {
            return parseM3uText(text)
        }
        val url = lines.first()
        if (!(url.startsWith("http://") || url.startsWith("https://"))) {
            throw IllegalArgumentException("Invalid link")
        }
        if (isDirectMedia(url)) return listOf(channelFromUrl(url, 0))

        val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        var singleStream = false
        var content = ""
        try {
            val ct = (connection.contentType ?: "").lowercase()
            if (ct.startsWith("video/") || ct.startsWith("audio/") || ct.contains("mp2t")) {
                singleStream = true
            } else {
                val buf = StringBuilder()
                connection.inputStream.bufferedReader().use { r ->
                    val chunk = CharArray(8192)
                    while (buf.length < 3_000_000) {
                        val n = r.read(chunk)
                        if (n < 0) break
                        buf.append(chunk, 0, n)
                    }
                }
                content = buf.toString()
            }
        } finally {
            connection.disconnect()
        }
        if (!singleStream && isHlsStreamPlaylist(content)) singleStream = true
        return if (singleStream) listOf(channelFromUrl(url, 0)) else parseM3uText(content)
    }

    private fun parseM3uText(text: String): List<Channel> {
        val channels = mutableListOf<Channel>()
        val lines = text.lineSequence().map { it.trim() }.toList()

        var currentName = ""
        var currentLogo = ""
        var currentCategory = ""

        for (line in lines) {
            if (line.startsWith("#EXTINF:")) {
                currentLogo = extractAttribute(line, "tvg-logo") ?: extractAttribute(line, "logo") ?: ""
                currentCategory = extractAttribute(line, "group-title") ?: extractAttribute(line, "category") ?: ""
                val commaIndex = line.lastIndexOf(',')
                currentName = if (commaIndex != -1 && commaIndex < line.length - 1) {
                    line.substring(commaIndex + 1).trim()
                } else ""
            } else if (line.startsWith("#EXTGRP:") && currentCategory.isBlank()) {
                currentCategory = line.removePrefix("#EXTGRP:").trim()
            } else if (line.startsWith("http://") || line.startsWith("https://")) {
                // Works for .m3u8, .ts, .mp4 and any other direct link
                channels.add(channelFromUrl(line, channels.size, currentName, currentLogo, currentCategory))
                currentName = ""
                currentLogo = ""
                currentCategory = ""
            }
        }
        return channels.distinctBy { it.id }
    }

    private fun extractAttribute(line: String, attribute: String): String? {
        val pattern = "$attribute=\"([^\"]*)\"".toRegex(RegexOption.IGNORE_CASE)
        val match = pattern.find(line)
        return match?.groups?.get(1)?.value
    }

    // Helper functions for easy UI-facing text lookup
    fun text(key: String): String {
        return Translations.getString(key, _currentLanguage.value)
    }

    fun getCategoryText(categoryName: String): String {
        return Translations.getCategoryName(categoryName, _currentLanguage.value)
    }

    // Filters and gets the active channels based on category, search, and bookmarks
    fun getFilteredChannels(): List<Channel> {
        return filteredChannels.value
    }

    fun deleteAllChannels(): Int {
        val staticIds = ChannelProvider.channelsList.map { it.id }.toSet()
        val staticCats = ChannelProvider.categories.filter { !it.equals("All", ignoreCase = true) }.toSet()
        val removedChannels = _channels.value.filter { it.id !in staticIds }
        addToTrash(removedChannels)
        val removed = removedChannels.size
        val purgedIds = customChannelManager.getPurgedChannelIds()
        val restored = customChannelManager.getDeletedChannelIds().count { it in staticIds && it !in purgedIds }
        customChannelManager.saveCustomChannels(emptyList())
        customChannelManager.saveEditedChannels(customChannelManager.getEditedChannels().filter { it.id in staticIds && it.category in staticCats })
        customChannelManager.saveDeletedChannelIds(purgedIds)
        customChannelManager.saveCustomCategories(emptyList())
        customChannelManager.saveDeletedCategories(emptySet())
        customChannelManager.saveChannelOrder(customChannelManager.getChannelOrder().filter { it in staticIds })
        if (_currentPlayingChannel.value?.let { it.id !in staticIds } == true) _currentPlayingChannel.value = null
        _selectedCategory.value = "All"
        refreshChannelsAndCategories()
        return removed + restored
    }

    fun moveChannel(channelId: String, up: Boolean) {
        val list = _channels.value
        val idx = list.indexOfFirst { it.id == channelId }
        if (idx < 0) return
        val step = if (up) -1 else 1
        var j = idx + step
        while (j in list.indices && list[j].category != list[idx].category) j += step
        if (j !in list.indices) return
        val ids = list.map { it.id }.toMutableList()
        java.util.Collections.swap(ids, idx, j)
        customChannelManager.saveChannelOrder(ids)
        refreshChannelsAndCategories()
    }

    fun deleteAllCategories(): Int {
        val cats = _categories.value.filter { !it.equals("All", ignoreCase = true) }
        customChannelManager.saveDeletedCategories(customChannelManager.getDeletedCategories() + cats)
        customChannelManager.saveCustomCategories(emptyList())
        _selectedCategory.value = "All"
        refreshChannelsAndCategories()
        return cats.size
    }

    fun moveCategory(name: String, up: Boolean) {
        val list = _categories.value.filter { !it.equals("All", ignoreCase = true) }
        val idx = list.indexOf(name)
        if (idx < 0) return
        val j = idx + (if (up) -1 else 1)
        if (j !in list.indices) return
        val order = list.toMutableList()
        java.util.Collections.swap(order, idx, j)
        customChannelManager.saveCategoryOrder(order)
        refreshChannelsAndCategories()
    }

    private fun updateAds(list: List<com.example.data.AdEntry>) {
        _ads.value = list
        customChannelManager.saveAds(list)
    }

    private fun deleteLocalAdImage(url: String) {
        if (url.startsWith("file://")) {
            try {
                val path = android.net.Uri.parse(url).path
                if (path != null) java.io.File(path).delete()
            } catch (e: Exception) {
            }
        }
    }

    fun saveAd(ad: com.example.data.AdEntry) {
        val isAdminUser = firebaseAuth.currentUser?.uid == adminUid
        val alreadyCloud = Regex("cloud_(.+)_(\\d+)\\.img").matches(ad.imageUrl.substringAfterLast('/'))
        if (isAdminUser && ad.imageUrl.startsWith("file://") && !alreadyCloud) {
            viewModelScope.launch(Dispatchers.IO) {
                val uploaded = uploadAdImage(ad.id, ad.imageUrl)
                withContext(Dispatchers.Main) {
                    saveAdLocal(if (uploaded != null) ad.copy(imageUrl = uploaded) else ad)
                }
            }
        } else {
            saveAdLocal(ad)
        }
    }

    private fun saveAdLocal(ad: com.example.data.AdEntry) {
        val list = _ads.value.toMutableList()
        val i = list.indexOfFirst { it.id == ad.id }
        if (i >= 0) {
            if (list[i].imageUrl != ad.imageUrl) deleteLocalAdImage(list[i].imageUrl)
            list[i] = ad
        } else {
            list.add(ad)
        }
        updateAds(list)
    }

    fun deleteAd(id: String) {
        if (firebaseAuth.currentUser?.uid == adminUid) cloudCollection.document("adimg_" + id).delete()
        _ads.value.firstOrNull { it.id == id }?.let { deleteLocalAdImage(it.imageUrl) }
        updateAds(_ads.value.filter { it.id != id })
    }

    fun deleteChannelsByCategory(categoryName: String): Int {
        val toTrash = _channels.value.filter { it.category == categoryName }
        val ids = toTrash.map { it.id }.toSet()
        if (ids.isEmpty()) return 0
        addToTrash(toTrash)
        customChannelManager.saveDeletedChannelIds(customChannelManager.getDeletedChannelIds() + ids)
        customChannelManager.saveCustomChannels(customChannelManager.getCustomChannels().filter { it.id !in ids })
        customChannelManager.saveEditedChannels(customChannelManager.getEditedChannels().filter { it.id !in ids })
        if (_currentPlayingChannel.value?.let { it.id in ids } == true) _currentPlayingChannel.value = null
        refreshChannelsAndCategories()
        return ids.size
    }
}
