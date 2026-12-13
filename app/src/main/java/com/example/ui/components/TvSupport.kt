package com.example.ui.components

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** تیڤی ئەندرۆید (Android TV / Google TV / Fire TV)؟ */
fun isTelevision(context: Context): Boolean {
    return try {
        val ui = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        ui?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    } catch (e: Exception) {
        false
    }
}

/** کاتێک ڕیمۆت (D-pad) ئەو بەشە هەڵدەبژێرێت، چوارچێوەی زەرد و گەورەکردنێکی کەم نیشان دەدات */
fun Modifier.tvFocus(shape: Shape = RoundedCornerShape(12.dp)): Modifier = composed {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val tv = remember { isTelevision(ctx) }
    var focused by remember { mutableStateOf(false) }
    if (!tv) return@composed this
    this
        .onFocusChanged { focused = it.isFocused }
        .graphicsLayer {
            val s = if (focused) 1.06f else 1f
            scaleX = s
            scaleY = s
        }
        .then(if (focused) Modifier.border(3.dp, Color(0xFFFFD54F), shape) else Modifier)
}
