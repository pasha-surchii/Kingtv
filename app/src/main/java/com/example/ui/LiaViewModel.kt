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
        val key = category.lowercase()
        return strings[language]?.get(key) ?: strings[LiaLanguage.ENGLISH]?.get(key) ?: category.replaceFirstChar { it.uppercase() }
    }
}

class LiaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FavoriteRepository
    private val customChannelManager = CustomChannelManager(application)
    private val userChannelManager = UserChannelManager(application)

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

    // ---- Change announcements: the admin writes ONE small document that every phone watches ----
    private val announceHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val announceKeys = linkedSetOf<String>()
    private var announcePrevCustom: Map<String, String>? = null
    private var announcePrevTrash: Set<String>? = null
    private var announceRunnable: Runnable? = null

    private fun announceBaseline() {
        announcePrevCustom = customChannelManager.getCustomChannels().associate { it.id to it.name }
        announcePrevTrash = customChannelManager.getTrashChannels().map { it.id }.toSet()
    }

    private fun scheduleAnnounce(key: String) {
        announceKeys.add(key)
        announceRunnable?.let { announceHandler.removeCallbacks(it) }
        val r = Runnable { flushAnnounce() }
        announceRunnable = r
        announceHandler.postDelayed(r, 1500L)
    }

    private fun flushAnnounce() {
        try {
            val keysNow = announceKeys.toList()
            announceKeys.clear()
            announceRunnable = null
            if (announcePrevCustom == null) announceBaseline()
            val prevC = announcePrevCustom ?: emptyMap()
            val prevT = announcePrevTrash ?: emptySet()
            val curC = customChannelManager.getCustomChannels().associate { it.id to it.name }
            val trash = customChannelManager.getTrashChannels()
            val added = curC.filterKeys { it !in prevC }.values.toList()
            val trashed = trash.filter { it.id !in prevT }.map { it.name }
            val gone = prevC.filterKeys { it !in curC }.values.toList()
            val sent = (trashed + gone).distinct()
            val msg = when {
                added.isNotEmpty() ->
                    "کەناڵی نوێ زیادکرا: " + added.take(3).joinToString("، ") +
                        (if (added.size > 3) " +" + (added.size - 3) else "")
                sent.size == 1 -> "کەناڵی " + sent[0] + " سڕاوە"
                sent.size > 1 -> "کەناڵی " + sent[0] + " و " + (sent.size - 1) + " کەناڵی تر سڕانەوە"
                keysNow.all { it == "ads_list" } -> "ڕیکلامی نوێ زیادکرا یان گۆڕدرا"
                keysNow.all { it == "channel_order" || it == "category_order" || it == "purged_channels_set" } -> null
                else -> "گۆڕانکاری نوێ لە King TV کرا"
            }
            announcePrevCustom = curC
            announcePrevTrash = trash.map { it.id }.toSet()
            if (msg == null) return
            val json = org.json.JSONObject().put("ts", System.currentTimeMillis()).put("msg", msg).toString()
            cloudCollection.document("announce").set(mapOf("value" to json))
                .addOnFailureListener { android.util.Log.e("KingCloud", "Announce failed", it) }
        } catch (e: Exception) {
            android.util.Log.e("KingCloud", "Announce error", e)
        }
    }

    private val cloudPreferenceListener =
        android.content.SharedPreferences.OnSharedPreferenceChangeListener { shared, key ->
            if (key != null && key in cloudKeys && cloudReady && !cloudApplying &&
                firebaseAuth.currentUser?.uid == adminUid) {
                scheduleAnnounce(key)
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
            if (on) androidx.core.content.ContextCompat.startForegroundService(app, i) else app.stopService(i)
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
    private val _devicesError = MutableStateFlow<String?>(null)
    val devicesError: StateFlow<String?> = _devicesError.asStateFlow()
    private var devicesListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var ownDeviceListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var heartbeatJob: kotlinx.coroutines.Job? = null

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
                kotlinx.coroutines.delay(2 * 60 * 1000L)
                ref.update("lastSeen", System.currentTimeMillis())
                    .addOnFailureListener { android.util.Log.w("KingDevices", "Heartbeat failed", it) }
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
                _devicesError.value = error.message ?: error.code.name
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
            .addOnFailureListener { android.util.Log.e("KingDevices", "Block failed", it) }
    }

    fun deleteDevice(id: String) {
        if (firebaseAuth.currentUser?.uid != adminUid) return
        devicesCollection.document(id).delete()
            .addOnFailureListener { android.util.Log.e("KingDevices", "Delete failed", it) }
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
        announceBaseline()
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

                        // Notification ONLY for a new app version (channel/category/ads changes are silent)
                        com.example.data.KingVersionNotifier.process(getApplication(), data)

                        // Detect what changed (before applying) so the lists refresh silently
                        val isAdminNow = firebaseAuth.currentUser?.uid == adminUid
                        val changedKeys = data.documents
                            .filter { d ->
                                val v = d.getString("value")
                                d.id in cloudKeys && d.id != "trash_channels" && d.id != "purged_channels_set" &&
                                    v != null && v != cloudPrefs.getString(d.id, null)
                            }
                            .map { it.id }

                        cloudApplying = true
                        try {
                            // Channels deleted for good must never come back: keep the union of local + cloud
                            val localPurged = customChannelManager.getPurgedChannelIds()
                            val editor = cloudPrefs.edit()
                            data.documents.forEach { doc ->
                                if (doc.id in cloudKeys) {
                                    val value = doc.getString("value")
                                    if (value != null) editor.putString(doc.id, value)
                                }
                            }
                            editor.commit()
                            if (localPurged.isNotEmpty()) {
                                val merged = customChannelManager.getPurgedChannelIds() + localPurged
                                customChannelManager.savePurgedChannelIds(merged)
                                customChannelManager.saveDeletedChannelIds(customChannelManager.getDeletedChannelIds() + localPurged)
                                customChannelManager.saveCustomChannels(customChannelManager.getCustomChannels().filter { it.id !in merged })
                                customChannelManager.saveEditedChannels(customChannelManager.getEditedChannels().filter { it.id !in merged })
                                customChannelManager.saveTrashChannels(customChannelManager.getTrashChannels().filter { it.id !in merged })
                            }
                            _trash.value = customChannelManager.getTrashChannels()
                            customChannelManager.getAds()?.let { _ads.value = resolveCloudAds(it, data) }
                            if (changedKeys.isNotEmpty()) refreshChannelsAndCategories()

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
                            }
                            // (user notification for a new version is sent by KingVersionNotifier)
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
                    reloadInbox()
                    refreshChannelsAndCategories()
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
                    reloadInbox()
                    refreshChannelsAndCategories()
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
        prefs.edit().remove("logged_in_user_code").apply()
        refreshChannelsAndCategories()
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

    // ---------- My Channels (Settings, user code 66780 only) ----------
    private val _userChannels = MutableStateFlow<List<Channel>>(emptyList())
    val userChannels: StateFlow<List<Channel>> = _userChannels.asStateFlow()

    // True for a normal user session (anonymous 66780 login); false for the admin
    private fun isUserSession(): Boolean {
        val u = firebaseAuth.currentUser
        return u != null && u.uid != adminUid
    }

    private fun userChannelFrom(c: Channel, category: String) =
        c.copy(id = "user_" + c.id.removePrefix("m3u_"), category = category, description = "My channel")

    /** Adds a link (.m3u8 / .ts / .mp4 = one channel, .m3u = every channel inside the list). */
    fun addUserChannel(
        rawUrl: String, name: String, category: String,
        onDone: (Int) -> Unit, onError: (String) -> Unit
    ) {
        if (!isUserSession()) { onError("Only for the user account"); return }
        val url = rawUrl.trim()
        if (!(url.startsWith("http://", true) || url.startsWith("https://", true))) {
            onError("The link must start with http:// or https://")
            return
        }
        val cat = category.trim().ifBlank { UserChannelManager.DEFAULT_CATEGORY }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val found: List<Channel> = if (isDirectMedia(url)) {
                    listOf(channelFromUrl(url, 0, name.trim()))
                } else {
                    val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                    connection.connectTimeout = 10000
                    connection.readTimeout = 10000
                    connection.instanceFollowRedirects = true
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                    var single = false
                    var content = ""
                    try {
                        val ct = (connection.contentType ?: "").lowercase()
                        if (ct.startsWith("video/") || ct.startsWith("audio/") || ct.contains("mp2t")) {
                            single = true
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
                    if (!single && isHlsStreamPlaylist(content)) single = true
                    if (single) listOf(channelFromUrl(url, 0, name.trim()))
                    else parseM3uText(content).take(500)
                }
                val existing = userChannelManager.getAll()
                val have = existing.map { it.id }.toSet()
                val fresh = found.map { userChannelFrom(it, cat) }.filter { it.id !in have }.distinctBy { it.id }
                if (fresh.isNotEmpty()) userChannelManager.save(existing + fresh)
                withContext(Dispatchers.Main) {
                    refreshChannelsAndCategories()
                    onDone(fresh.size)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { onError(e.localizedMessage ?: "Failed to load link") }
            }
        }
    }

    fun deleteUserChannel(id: String) {
        if (!isUserSession()) return
        userChannelManager.save(userChannelManager.getAll().filter { it.id != id })
        if (_currentPlayingChannel.value?.id == id) _currentPlayingChannel.value = null
        refreshChannelsAndCategories()
    }

    fun moveUserChannel(id: String, up: Boolean) {
        if (!isUserSession()) return
        val list = userChannelManager.getAll().toMutableList()
        val i = list.indexOfFirst { it.id == id }
        val j = if (up) i - 1 else i + 1
        if (i < 0 || j !in list.indices) return
        java.util.Collections.swap(list, i, j)
        userChannelManager.save(list)
        refreshChannelsAndCategories()
    }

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

        val allChannels = mappedStatic + customMapped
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
        val orderedCats = if (catOrder.isEmpty()) mergedCategories else mergedCategories.sortedBy { c -> catOrder.indexOf(c).let { if (it < 0) Int.MAX_VALUE else it } }
        // The user's own channels (code 66780 only, stored on this phone only) go after the shared ones
        val mine = if (isUserSession()) userChannelManager.getAll() else emptyList()
        _userChannels.value = mine
        val mineCats = mine.map { it.category }.filter { it.isNotBlank() && it !in orderedCats }.distinct()
        // Publish the final order ONCE (no intermediate order = no flicker)
        val sharedList = if (catOrder.isNotEmpty()) orderedChannels.sortedBy { ch -> orderedCats.indexOf(ch.category).let { if (it < 0) Int.MAX_VALUE else it } } else orderedChannels
        _channels.value = sharedList + mine
        _categories.value = listOf("All") + orderedCats + mineCats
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
