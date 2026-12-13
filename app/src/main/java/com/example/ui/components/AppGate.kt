package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay

object NetworkGuard {
    /** VPN چالاکە؟ */
    @Suppress("DEPRECATION")
    fun isVpnActive(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        return try {
            cm.allNetworks.any { net ->
                cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            } || cm.getNetworkCapabilities(cm.activeNetwork)
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN) == false
        } catch (e: Exception) {
            false
        }
    }

    /** Proxy چالاکە؟ */
    fun isProxyActive(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val host = cm?.defaultProxy?.host
            !host.isNullOrBlank() || !System.getProperty("http.proxyHost").isNullOrBlank() ||
                !System.getProperty("https.proxyHost").isNullOrBlank()
        } catch (e: Exception) {
            false
        }
    }
}

private enum class GateState { VPN, PERMISSION, LOCATION_OFF, OK }

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

private fun isLocationEnabled(context: Context): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
    return LocationManagerCompat.isLocationEnabled(lm)
}

@Composable
fun AppGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var tick by remember { mutableStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) tick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            tick++
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { tick++ }

    // Android TV (and any device without location hardware) cannot satisfy the location gate
    val locationRequired = remember {
        !isTelevision(context) && context.packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION)
    }

    val state by remember { androidx.compose.runtime.derivedStateOf {
        tick.hashCode() // tick دەخوێنینەوە بۆ ئەوەی دۆخەکە دووبارە بپشکنرێت
        when {
            NetworkGuard.isVpnActive(context) || NetworkGuard.isProxyActive(context) -> GateState.VPN
            locationRequired && !hasLocationPermission(context) -> GateState.PERMISSION
            locationRequired && !isLocationEnabled(context) -> GateState.LOCATION_OFF
            else -> GateState.OK
        }
    } }

    when (state) {
        GateState.OK -> content()
        GateState.VPN -> GateScreen(
            icon = Icons.Default.VpnKey,
            title = "VPN / Proxy چالاکە",
            message = "تکایە VPN یان Proxy ناچالاک بکە بۆ ئەوەی ئەپەکە بەکاربهێنیت.\n\nPlease turn off your VPN or proxy to use the app.",
            buttonText = "ڕێکخستنەکانی VPN",
            onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } },
            secondaryText = "ڕێکخستنەکانی Proxy (Wi-Fi)",
            onSecondary = { runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
        )
        GateState.PERMISSION -> GateScreen(
            icon = Icons.Default.LocationOff,
            title = "Location پێویستە",
            message = "ئەپەکە پێویستی بە Location هەیە. تکایە ڕێگەپێدان بدە.\n\nThis app needs location permission.",
            buttonText = "ڕێگەپێدان",
            onClick = {
                permissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            },
            secondaryText = "ڕێکخستنەکانی ئەپ",
            onSecondary = {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        )
        GateState.LOCATION_OFF -> GateScreen(
            icon = Icons.Default.LocationOff,
            title = "Location کوژاوەتەوە",
            message = "تکایە Location (GPS) چالاک بکە بۆ کردنەوەی ئەپەکە.\n\nPlease turn on location to open the app.",
            buttonText = "چالاککردنی Location",
            onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
        )
    }
}

@Composable
private fun GateScreen(
    icon: ImageVector,
    title: String,
    message: String,
    buttonText: String,
    onClick: () -> Unit,
    secondaryText: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center)
            Text(message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f), textAlign = TextAlign.Center)
            Button(onClick = onClick) { Text(buttonText, fontWeight = FontWeight.Bold) }
            if (secondaryText != null && onSecondary != null) {
                TextButton(onClick = onSecondary) { Text(secondaryText) }
            }
        }
    }
}
