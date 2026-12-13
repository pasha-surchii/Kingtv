package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.liatv.player.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object UpdateConfig {
    // ===== لێرە لینکەکان بگۆڕە =====
    const val UPDATE_INFO_URL = "https://raw.githubusercontent.com/pasha-surchii/Kingtv/main/update.json"
    const val TELEGRAM_URL = "https://t.me/+oLtpI7aX2BE2YmIy"

    // GitHub Release: هەمیشە نوێترین APK (فایلەکە دەبێت ناوی KingTV.apk بێت)
    const val DEFAULT_APK_URL = "https://github.com/pasha-surchii/Kingtv/releases/latest/download/KingTV.apk"
}

/** دوگمەی "Update" لە ناو ئەپەکە ئەمە بانگ دەکات بۆ پشکنینی دەستی */
object UpdateController {
    var checkRequest by mutableStateOf(0)
        private set

    fun requestCheck() {
        checkRequest++
    }
}

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val message: String,
    val force: Boolean,
    val url: String,        // لینکی Telegram (وەشانە کۆنەکان ئەمە دەکەنەوە)
    val apkUrl: String,     // لینکی ڕاستەوخۆی APK بۆ دابەزاندن لە ناو ئەپەکە
    val noticeId: Int,
    val noticeTitle: String,
    val noticeMessage: String
)

object UpdateChecker {
    suspend fun fetch(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = URL(UpdateConfig.UPDATE_INFO_URL + "?t=" + System.currentTimeMillis())
                .openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.useCaches = false
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val j = JSONObject(body)
            UpdateInfo(
                versionCode = j.optInt("versionCode", 0),
                versionName = j.optString("versionName", ""),
                message = j.optString("message", ""),
                force = j.optBoolean("force", false),
                url = j.optString("url", "").ifBlank { UpdateConfig.TELEGRAM_URL },
                apkUrl = j.optString("apkUrl", "").ifBlank { UpdateConfig.DEFAULT_APK_URL },
                noticeId = j.optInt("noticeId", 0),
                noticeTitle = j.optString("noticeTitle", "").ifBlank { "ئاگادارکردنەوە" },
                noticeMessage = j.optString("noticeMessage", "")
            )
        } catch (e: Exception) {
            null
        }
    }
}

object ApkInstaller {
    private fun updatesDir(context: Context): File =
        File(context.cacheDir, "updates").apply { mkdirs() }

    fun apkFile(context: Context): File = File(updatesDir(context), "KingTV-update.apk")

    /** فایلە کۆنەکانی دابەزاندن دەسڕێتەوە */
    fun cleanup(context: Context) {
        runCatching { updatesDir(context).listFiles()?.forEach { it.delete() } }
    }

    /** لینک دەکاتەوە و ڕیدایرێکتەکانی GitHub (github.com -> objects.githubusercontent.com) دەبڕێت */
    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var current = startUrl
        var redirects = 0
        while (true) {
            val conn = URL(current).openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 20000
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("User-Agent", "KingTV-Updater")
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank() || ++redirects > 8) throw IOException("Bad redirect")
                current = URL(URL(current), loc).toString()
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                throw IOException("HTTP $code")
            }
            return conn
        }
    }

    suspend fun download(context: Context, url: String, onProgress: (Float) -> Unit): File =
        withContext(Dispatchers.IO) {
            val file = apkFile(context)
            if (file.exists()) file.delete()
            val conn = openFollowingRedirects(url)
            try {
                val total = conn.contentLengthLong
                var read = 0L
                var lastPercent = -1
                conn.inputStream.use { input ->
                    file.outputStream().use { out ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            ensureActive()
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            read += n
                            if (total > 0) {
                                val percent = ((read * 100) / total).toInt()
                                if (percent != lastPercent) {
                                    lastPercent = percent
                                    onProgress(percent / 100f)
                                }
                            }
                        }
                    }
                }
                if (total > 0 && file.length() != total) throw IOException("Incomplete download")
            } catch (e: Exception) {
                file.delete()
                throw e
            } finally {
                conn.disconnect()
            }
            // دڵنیابوونەوە کە فایلەکە APKـی هەمان ئەپە (نەک پەڕەی هەڵە)
            val info = context.packageManager.getPackageArchiveInfo(file.path, 0)
            if (info == null || info.packageName != context.packageName) {
                file.delete()
                throw IOException("Invalid APK")
            }
            onProgress(1f)
            file
        }

    /** true = پەنجەرەی دامەزراندنی ئەندرۆید کرایەوە، false = پێویستە ڕێگەپێدان بدرێت */
    fun install(context: Context, file: File): Boolean {
        if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
            return false
        }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}

private fun openLink(context: Context, url: String) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun UpdatePrompt() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("lia_notice", Context.MODE_PRIVATE) }
    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var noticeDismissed by remember { mutableStateOf(false) }

    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var readyFile by remember { mutableStateOf<File?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }

    val checkRequest = UpdateController.checkRequest

    LaunchedEffect(checkRequest) {
        if (checkRequest == 0) {
            ApkInstaller.cleanup(context) // فایلی دابەزێنراوی کۆن
        }
        val result = UpdateChecker.fetch()
        info = result
        // The ONLY notification of the app: a new version is available (bell + system notification, once per version)
        if (result != null && result.versionCode > BuildConfig.VERSION_CODE) {
            val np = context.getSharedPreferences("lia_notice", Context.MODE_PRIVATE)
            if (np.getInt("notified_version", 0) < result.versionCode) {
                np.edit().putInt("notified_version", result.versionCode).apply()
                val text = "وەشانی نوێی King TV (" + result.versionName + ") بەردەستە. ئەپەکە نوێ بکەرەوە."
                com.example.data.KingInbox.add(context, text, UpdateConfig.TELEGRAM_URL)
                com.example.data.KingNotifier.show(context, text, "")
            }
        }
        if (checkRequest > 0) {
            dismissed = false
            when {
                result == null -> Toast.makeText(context, "کێشەی ئینتەرنێت / No connection", Toast.LENGTH_SHORT).show()
                result.versionCode <= BuildConfig.VERSION_CODE ->
                    Toast.makeText(context, "ئەپەکەت نوێترینە ✅ / Up to date", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val i = info ?: return
    val updateAvailable = i.versionCode > BuildConfig.VERSION_CODE

    fun startDownload() {
        errorText = null
        downloading = true
        progress = 0f
        job = scope.launch {
            try {
                val f = ApkInstaller.download(context, i.apkUrl) { p -> progress = p }
                readyFile = f
                downloading = false
                if (!ApkInstaller.install(context, f)) {
                    errorText = "ڕێگە بە King TV بدە دامەزراندنی ئەپ بکات، دواتر بگەڕێوە و دوگمەی «دامەزراندن» دابگرە."
                }
            } catch (e: CancellationException) {
                downloading = false
                throw e
            } catch (e: Exception) {
                downloading = false
                readyFile = null
                errorText = "دابەزاندن سەرکەوتوو نەبوو. دووبارە هەوڵبدەرەوە یان لە تێلێگرام دایبەزێنە."
            }
        }
    }

    // 1) وەشانی نوێ (پێشەنگی هەیە)
    if (updateAvailable && !dismissed) {
        AlertDialog(
            onDismissRequest = { if (!i.force && !downloading) dismissed = true },
            properties = DialogProperties(
                dismissOnBackPress = !i.force && !downloading,
                dismissOnClickOutside = !i.force && !downloading
            ),
            title = { Text("وەشانی نوێ هەیە " + i.versionName) },
            text = {
                Column {
                    Text(
                        if (i.message.isNotBlank()) i.message
                        else "تکایە ئەپەکە نوێ بکەرەوە بۆ ئەوەی بەردەوام بیت.\nA new version is available."
                    )
                    if (downloading || readyFile != null) {
                        Spacer(Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = (progress * 100).toInt().toString() + "%",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    errorText?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { openLink(context, i.url) }) {
                        Text("یان لە چەناڵی تێلێگرام دایبەزێنە")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !downloading,
                    onClick = {
                        val f = readyFile
                        if (f != null && f.exists()) {
                            errorText = null
                            if (!ApkInstaller.install(context, f)) {
                                errorText = "ڕێگە بە King TV بدە دامەزراندنی ئەپ بکات، دواتر بگەڕێوە و دوگمەی «دامەزراندن» دابگرە."
                            }
                        } else {
                            startDownload()
                        }
                    }
                ) {
                    Text(
                        when {
                            downloading -> "دابەزاندن..."
                            readyFile != null -> "دامەزراندن"
                            else -> "نوێکردنەوە"
                        }
                    )
                }
            },
            dismissButton = when {
                downloading -> ({
                    TextButton(onClick = {
                        job?.cancel()
                        downloading = false
                        progress = 0f
                    }) { Text("هەڵوەشاندنەوە") }
                })
                i.force -> null
                else -> ({
                    TextButton(onClick = { dismissed = true }) { Text("دواتر") }
                })
            }
        )
        return
    }

    // 2) ئاگادارکردنەوەی گشتی (تەنها یەکجار بۆ هەر noticeId)
    val seenId = prefs.getInt("seen_notice_id", 0)
    if (!updateAvailable && i.noticeId > 0 && i.noticeMessage.isNotBlank() &&
        i.noticeId > seenId && !noticeDismissed
    ) {
        val markSeen = {
            prefs.edit().putInt("seen_notice_id", i.noticeId).apply()
            noticeDismissed = true
        }
        AlertDialog(
            onDismissRequest = { markSeen() },
            title = { Text(i.noticeTitle) },
            text = { Text(i.noticeMessage) },
            confirmButton = {
                Button(onClick = {
                    markSeen()
                    openLink(context, UpdateConfig.TELEGRAM_URL)
                }) { Text("چوونە چەناڵی تێلێگرام") }
            },
            dismissButton = {
                TextButton(onClick = { markSeen() }) { Text("باشە") }
            }
        )
    }
}
