package com.example.ui.components

import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.delay

/**
 * Dual Stream (split screen): two channels at the same time.
 * Press and HOLD a screen to hear its sound (the other screen is muted).
 * Works for both the user code and the admin code.
 */
@Composable
fun DualStreamView(viewModel: LiaViewModel) {
    val slots by viewModel.dualSlots.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val ku = currentLanguage == LiaLanguage.KURDISH
    val landscape = LocalConfiguration.current.orientation ==
        android.content.res.Configuration.ORIENTATION_LANDSCAPE

    var audioSlot by remember { mutableStateOf(0) }
    var pickerFor by remember { mutableStateOf<Int?>(null) }
    var showHint by remember { mutableStateOf(true) }

    BackHandler(enabled = true) { viewModel.dualClose() }

    LaunchedEffect(Unit) {
        delay(5000)
        showHint = false
    }
    // Sound always stays on a screen that really has a channel
    LaunchedEffect(slots) {
        if (slots.getOrNull(audioSlot) == null) {
            audioSlot = if (slots.getOrNull(0) != null) 0 else 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .systemBarsPadding()
    ) {
        if (landscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                DualScreen(
                    index = 0, channel = slots.getOrNull(0), audioOn = audioSlot == 0, ku = ku,
                    onActivateAudio = { audioSlot = 0 },
                    onClear = { viewModel.dualSetSlot(0, null) },
                    onPick = { pickerFor = 0 },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                DualScreen(
                    index = 1, channel = slots.getOrNull(1), audioOn = audioSlot == 1, ku = ku,
                    onActivateAudio = { audioSlot = 1 },
                    onClear = { viewModel.dualSetSlot(1, null) },
                    onPick = { pickerFor = 1 },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                DualScreen(
                    index = 0, channel = slots.getOrNull(0), audioOn = audioSlot == 0, ku = ku,
                    onActivateAudio = { audioSlot = 0 },
                    onClear = { viewModel.dualSetSlot(0, null) },
                    onPick = { pickerFor = 0 },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                DualScreen(
                    index = 1, channel = slots.getOrNull(1), audioOn = audioSlot == 1, ku = ku,
                    onActivateAudio = { audioSlot = 1 },
                    onClear = { viewModel.dualSetSlot(1, null) },
                    onPick = { pickerFor = 1 },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }

        if (showHint) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (ku) "یەک کلیک لەسەر هەر شاشەیەک = دەنگ بۆ ئەو شاشەیە"
                    else "Tap a screen to hear its sound",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }

    pickerFor?.let { idx ->
        DualChannelPicker(
            viewModel = viewModel,
            ku = ku,
            onPick = { ch ->
                viewModel.dualSetSlot(idx, ch)
                pickerFor = null
            },
            onDismiss = { pickerFor = null }
        )
    }
}

@kotlin.OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DualScreen(
    index: Int,
    channel: Channel?,
    audioOn: Boolean,
    ku: Boolean,
    onActivateAudio: () -> Unit,
    onClear: () -> Unit,
    onPick: () -> Unit,
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .padding(1.dp)
            .background(Color(0xFF101010))
            .then(if (channel != null && audioOn) Modifier.border(2.dp, Color(0xFF4CAF50)) else Modifier)
    ) {
        if (channel == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onPick() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (ku) "کەناڵ زیاد بکە" else "Add channel",
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        } else {
            DualPlayer(channel = channel, audioOn = audioOn, modifier = Modifier.fillMaxSize())

            // One tap (or press and hold) = the sound moves to this screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .tvFocus(RoundedCornerShape(2.dp))
                    .combinedClickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = { onActivateAudio() },
                        onLongClick = { onActivateAudio() }
                    )
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (audioOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = null,
                    tint = if (audioOn) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = channel.name,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 150.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { onPick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Change", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { onClear() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
private fun DualPlayer(channel: Channel, audioOn: Boolean, modifier: Modifier) {
    val context = LocalContext.current
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }

    val exo = remember {
        val http = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(2500, 6000, 250, 1000)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(DefaultMediaSourceFactory(context).setDataSourceFactory(http))
            .build()
            .apply {
                // Audio focus is NOT handled here: two screens must never pause each other
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                        .build(),
                    false
                )
                volume = if (audioOn) 1f else 0f
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_ONE
            }
    }

    LaunchedEffect(channel.streamUrl) {
        loading = true
        failed = false
        val path = channel.streamUrl.substringBefore("?").lowercase()
        val item = MediaItem.Builder()
            .setUri(channel.streamUrl)
            .apply {
                if (path.endsWith(".m3u8")) {
                    setMimeType(MimeTypes.APPLICATION_M3U8)
                } else if (path.endsWith(".mp4")) {
                    setMimeType(MimeTypes.VIDEO_MP4)
                } else if (path.endsWith(".ts") || path.endsWith(".m2ts")) {
                    setMimeType(MimeTypes.VIDEO_MP2T)
                }
            }
            .build()
        exo.setMediaItem(item)
        exo.prepare()
        exo.play()
    }

    LaunchedEffect(audioOn) {
        exo.volume = if (audioOn) 1f else 0f
    }

    DisposableEffect(exo) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                loading = (state == Player.STATE_BUFFERING)
                if (state == Player.STATE_READY) failed = false
            }

            override fun onPlayerError(error: PlaybackException) {
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    exo.seekToDefaultPosition()
                    exo.prepare()
                    return
                }
                loading = false
                failed = true
            }
        }
        exo.addListener(listener)
        onDispose {
            exo.removeListener(listener)
            exo.release()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, exo) {
        var resumeOnStart = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    resumeOnStart = exo.playWhenReady
                    exo.pause()
                }
                Lifecycle.Event.ON_START -> {
                    if (resumeOnStart) exo.play()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exo
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        }
        if (failed) {
            Text(
                text = "Stream unavailable",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun DualChannelPicker(
    viewModel: LiaViewModel,
    ku: Boolean,
    onPick: (Channel) -> Unit,
    onDismiss: () -> Unit
) {
    val channels by viewModel.channels.collectAsState()
    var query by remember { mutableStateOf("") }
    val filtered = remember(channels, query) {
        if (query.isBlank()) channels
        else channels.filter {
            it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (ku) "داخستن" else "Close") }
        },
        title = { Text(if (ku) "کەناڵێک هەڵبژێرە" else "Choose a channel", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(if (ku) "گەڕان..." else "Search...") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 340.dp)) {
                    items(filtered) { ch ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(ch) }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Text(ch.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                ch.category,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    )
}
