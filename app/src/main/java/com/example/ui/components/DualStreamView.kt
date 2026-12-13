package com.example.ui.components

import android.content.res.Configuration
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.Channel
import com.example.ui.LiaLanguage
import com.example.ui.LiaViewModel

/**
 * Dual Stream: two live channels at the same time (top/bottom in portrait, side by side in landscape).
 * Only ONE screen has sound. Long-press a screen to move the sound to it.
 * Available for both the user code (66780) and the admin code, because it lives in the shared dashboard.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private fun buildDualPlayer(context: android.content.Context): ExoPlayer {
    val http = DefaultHttpDataSource.Factory()
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(15_000)
    val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(2500, 6000, 250, 1000)
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()
    return ExoPlayer.Builder(context)
        .setLoadControl(loadControl)
        .setMediaSourceFactory(DefaultMediaSourceFactory(context).setDataSourceFactory(http))
        .build().apply {
            val attrs = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()
            // handleAudioFocus = false: otherwise the 2nd player would pause the 1st one
            setAudioAttributes(attrs, false)
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_ONE
        }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private fun loadStream(player: ExoPlayer, url: String) {
    val path = url.substringBefore("?").lowercase()
    val item = MediaItem.Builder()
        .setUri(url)
        .apply {
            when {
                path.endsWith(".m3u8") -> setMimeType(MimeTypes.APPLICATION_M3U8)
                path.endsWith(".mp4") -> setMimeType(MimeTypes.VIDEO_MP4)
                path.endsWith(".ts") || path.endsWith(".m2ts") -> setMimeType(MimeTypes.VIDEO_MP2T)
            }
        }
        .build()
    if (path.endsWith(".m3u8")) {
        val hlsHttp = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
        player.setMediaSource(
            androidx.media3.exoplayer.hls.HlsMediaSource.Factory(hlsHttp)
                .setAllowChunklessPreparation(true)
                .createMediaSource(item)
        )
    } else {
        player.setMediaItem(item)
    }
    player.prepare()
    player.play()
}

@Composable
fun DualStreamScreen(viewModel: LiaViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    val lang by viewModel.currentLanguage.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val ku = lang == LiaLanguage.KURDISH
    val ar = lang == LiaLanguage.ARABIC
    fun t(k: String, a: String, e: String) = if (ku) k else if (ar) a else e

    // Players live at screen level so rotating the phone does not restart the streams
    val playerA = remember { buildDualPlayer(context) }
    val playerB = remember { buildDualPlayer(context) }
    DisposableEffect(Unit) {
        onDispose {
            playerA.release()
            playerB.release()
        }
    }

    var chA by remember { mutableStateOf<Channel?>(null) }
    var chB by remember { mutableStateOf<Channel?>(null) }
    var audioPane by remember { mutableStateOf(0) }
    var picking by remember { mutableStateOf(-1) }

    LaunchedEffect(chA) {
        val c = chA
        if (c != null) loadStream(playerA, c.streamUrl) else { playerA.stop(); playerA.clearMediaItems() }
    }
    LaunchedEffect(chB) {
        val c = chB
        if (c != null) loadStream(playerB, c.streamUrl) else { playerB.stop(); playerB.clearMediaItems() }
    }
    LaunchedEffect(audioPane) {
        playerA.volume = if (audioPane == 0) 1f else 0f
        playerB.volume = if (audioPane == 1) 1f else 0f
    }

    // Pause in background, resume when the app comes back
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> { playerA.pause(); playerB.pause() }
                Lifecycle.Event.ON_START -> {
                    if (chA != null) playerA.play()
                    if (chB != null) playerB.play()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val addText = t("کەناڵێک زیاد بکە", "أضف قناة", "Add channel")

    @Composable
    fun pane(index: Int, modifier: Modifier) {
        DualPane(
            player = if (index == 0) playerA else playerB,
            channel = if (index == 0) chA else chB,
            hasAudio = audioPane == index,
            addText = addText,
            onLongPress = { audioPane = index },
            onPick = { picking = index },
            onRemove = { if (index == 0) chA = null else chB = null },
            modifier = modifier
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            // keep touches from reaching the home screen below
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("Dual Stream", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    t("هەر شاشەیەک دابگرە بۆ بەگەڕخستنی دەنگ", "اضغط مطولاً على الشاشة لتشغيل الصوت", "Long-press a screen for sound"),
                    color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp
                )
            }
        }

        if (landscape) {
            Row(Modifier.fillMaxSize().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pane(0, Modifier.weight(1f).fillMaxHeight())
                pane(1, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize().padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                pane(0, Modifier.weight(1f).fillMaxWidth())
                pane(1, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }

    if (picking >= 0) {
        ChannelPickerDialog(
            channels = channels,
            title = t("هەڵبژاردنی کەناڵ", "اختيار قناة", "Choose a channel"),
            searchHint = t("گەڕان...", "بحث...", "Search..."),
            closeText = t("داخستن", "إغلاق", "Close"),
            onDismiss = { picking = -1 },
            onSelect = { c ->
                if (picking == 0) {
                    chA = c
                    if (chB == null) audioPane = 0
                } else {
                    chB = c
                    if (chA == null) audioPane = 1
                }
                picking = -1
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DualPane(
    player: ExoPlayer,
    channel: Channel?,
    hasAudio: Boolean,
    addText: String,
    onLongPress: () -> Unit,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier
) {
    val haptic = LocalHapticFeedback.current
    var loading by remember(channel) { mutableStateOf(channel != null) }
    var failed by remember(channel) { mutableStateOf(false) }

    DisposableEffect(player, channel) {
        val l = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                loading = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) failed = false
            }

            override fun onPlayerError(error: PlaybackException) {
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    player.seekToDefaultPosition()
                    player.prepare()
                    return
                }
                loading = false
                failed = true
            }
        }
        player.addListener(l)
        onDispose { player.removeListener(l) }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF101010))
            .border(
                BorderStroke(2.dp, if (hasAudio) MaterialTheme.colorScheme.primary else Color.Transparent),
                RoundedCornerShape(10.dp)
            )
    ) {
        if (channel != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        this.player = player
                    }
                },
                update = { it.player = player },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Long press anywhere on the screen = sound goes to this screen
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onLongPress = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    })
                }
        )

        if (channel == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledIconButton(onClick = onPick, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.Add, contentDescription = addText, modifier = Modifier.size(30.dp))
                }
                Text(addText, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            }
        } else {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center).size(32.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (failed) {
                Text(
                    "Stream inaccessible",
                    color = Color(0xFFFF6B6B), fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    if (hasAudio) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = null,
                    tint = if (hasAudio) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    channel.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onPick, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Change", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ChannelPickerDialog(
    channels: List<Channel>,
    title: String,
    searchHint: String,
    closeText: String,
    onDismiss: () -> Unit,
    onSelect: (Channel) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(channels, query) {
        if (query.isBlank()) channels else channels.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(closeText) } },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(searchHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                    items(filtered, key = { it.id }) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(c) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            coil.compose.AsyncImage(
                                model = c.logoUrl,
                                contentDescription = null,
                                modifier = Modifier.size(34.dp).clip(CircleShape)
                            )
                            Text(
                                c.name, fontWeight = FontWeight.Medium, fontSize = 14.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    )
}
