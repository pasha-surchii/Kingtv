package com.example.ui.components

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.ui.PlayerView
import com.example.data.Channel
import com.example.data.ChannelProvider
import com.example.ui.LiaLanguage
import com.example.ui.LiaViewModel
import com.example.ui.theme.DarkSurfaceVariant
import kotlinx.coroutines.delay

@OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun LiaPlayerView(
    channel: Channel,
    viewModel: LiaViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isRtl = currentLanguage == LiaLanguage.KURDISH || currentLanguage == LiaLanguage.ARABIC
    val categories by viewModel.categories.collectAsState()
    val channelsList by viewModel.channels.collectAsState()

    // State for media playback
    var isPlaying by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Side swipe channel drawer panel state
    var showSidePanel by remember { mutableStateOf(false) }
    var activePanelCategory by remember { mutableStateOf("All") }

    // Transparent overlay auto-hide state
    var showControls by remember { mutableStateOf(true) }

    // Initialize ExoPlayer
    val exoPlayer = remember {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                2500, // minBufferMs: کەمترین بەفەر
                6000, // maxBufferMs: زۆرترین بەفەر
                250,  // bufferForPlaybackMs
                1000  // bufferForPlaybackAfterRebufferMs: 1 چرکە دوای ڕاگرتن
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        
        ExoPlayer.Builder(context).setLoadControl(loadControl)
            .setMediaSourceFactory(DefaultMediaSourceFactory(context).setDataSourceFactory(httpFactory))
            .build().apply {
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()
            setAudioAttributes(audioAttrs, true)
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    // Dynamic stream update on channel change
    LaunchedEffect(channel) {
        isLoading = true
        playbackError = null
        val mediaItem = MediaItem.Builder()
            .setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setTargetOffsetMs(1500) // نزیکبوونەوە لە 1.5 چرکە لە کاتی ڕاستەقینە
                    .setMinOffsetMs(500)
                    .setMaxOffsetMs(3000)
                    .build()
            )
            .setUri(channel.streamUrl)
            .apply {
                val path = channel.streamUrl.substringBefore("?").lowercase()
                if (path.endsWith(".m3u8")) {
                    setMimeType(MimeTypes.APPLICATION_M3U8)
                } else if (path.endsWith(".mp4")) {
                    setMimeType(MimeTypes.VIDEO_MP4)
                } else if (path.endsWith(".ts") || path.endsWith(".m2ts")) {
                    setMimeType(MimeTypes.VIDEO_MP2T)
                }
            }
            .build()

        if (channel.streamUrl.substringBefore("?").lowercase().endsWith(".m3u8")) {
            val hlsHttp = DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15_000)
                .setReadTimeoutMs(15_000)
            exoPlayer.setMediaSource(
                androidx.media3.exoplayer.hls.HlsMediaSource.Factory(hlsHttp)
                    .setAllowChunklessPreparation(true)
                    .createMediaSource(mediaItem)
            )
        } else {
            exoPlayer.setMediaItem(mediaItem)
        }
        exoPlayer.prepare()
        exoPlayer.play()
    }

    // Set up listeners for loading/error indicators
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                isLoading = (state == Player.STATE_BUFFERING)
                if (state == Player.STATE_READY) {
                    playbackError = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    return
                }
                isLoading = false
                playbackError = "Stream inaccessible or slow connection."
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Pause in background / resume in foreground so the player never runs while the app is stopped
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, exoPlayer) {
        var resumeOnStart = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    resumeOnStart = exoPlayer.playWhenReady
                    exoPlayer.pause()
                }
                Lifecycle.Event.ON_START -> { if (resumeOnStart) exoPlayer.play() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Remote control (TV only)
    val isTv = remember { isTelevision(context) }
    val keyFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { if (isTv) runCatching { keyFocus.requestFocus() } }
    androidx.activity.compose.BackHandler(enabled = isTv && showSidePanel) { showSidePanel = false }

    fun zap(step: Int) {
        val i = channelsList.indexOfFirst { it.id == channel.id }
        if (i >= 0 && channelsList.size > 1) {
            viewModel.playChannel(channelsList[(i + step + channelsList.size) % channelsList.size])
        }
    }

    // Auto-hide player controls after 4 seconds of inactivity
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(4000)
            showControls = false
        }
    }

    // Side drawer layout metrics based on language direction
    val sidePanelWidth = 300.dp
    val slideOffset by animateDpAsState(
        targetValue = if (showSidePanel) 0.dp else if (isRtl) sidePanelWidth else -sidePanelWidth,
        label = "panelSlide"
    )

    // Gesture input detector to swipe-open side panel
    val dragModifier = Modifier.pointerInput(isRtl) {
        detectHorizontalDragGestures { _, dragAmount ->
            if (isRtl) {
                if (dragAmount < -15) showSidePanel = true
                if (dragAmount > 15) showSidePanel = false
            } else {
                if (dragAmount > 15) showSidePanel = true
                if (dragAmount < -15) showSidePanel = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .then(dragModifier)
            .onKeyEvent { ev ->
                val ne = ev.nativeKeyEvent
                if (!isTv || ne.action != android.view.KeyEvent.ACTION_DOWN || showSidePanel) {
                    false
                } else when (ne.keyCode) {
                    android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        true
                    }
                    android.view.KeyEvent.KEYCODE_CHANNEL_UP,
                    android.view.KeyEvent.KEYCODE_PAGE_UP -> { zap(1); true }
                    android.view.KeyEvent.KEYCODE_CHANNEL_DOWN,
                    android.view.KeyEvent.KEYCODE_PAGE_DOWN -> { zap(-1); true }
                    else -> if (!showControls) {
                        when (ne.keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                            android.view.KeyEvent.KEYCODE_ENTER,
                            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER -> { showControls = true; true }
                            android.view.KeyEvent.KEYCODE_DPAD_UP -> { zap(-1); true }
                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> { zap(1); true }
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                                if (!isRtl) showSidePanel = true else showControls = true
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                if (isRtl) showSidePanel = true else showControls = true
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
            }
            .focusRequester(keyFocus)
            .clickable { showControls = !showControls }
    ) {
        // ACTUAL EXOPLAYER VIDEO VIEW
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    keepScreenOn = isTelevision(ctx)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // LOADING AND ERROR OVERLAYS
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        if (playbackError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(24.dp).widthIn(max = 450.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Playback Error",
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = when (currentLanguage) {
                                LiaLanguage.KURDISH -> "پەیوەندی هێڵ خاوە یان کەناڵەکە بەردەست نییە."
                                LiaLanguage.ARABIC -> "البث غير متاح أو الاتصال بطيء."
                                else -> "Stream inaccessible or slow connection."
                            },
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    playbackError = null
                                    isLoading = true
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text(
                                    text = when (currentLanguage) {
                                        LiaLanguage.KURDISH -> "دووبارە هەوڵبدەرەوە"
                                        LiaLanguage.ARABIC -> "إعادة المحاولة"
                                        else -> "Retry Stream"
                                    },
                                    color = Color.Black,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    playbackError = null
                                    isLoading = false
                                    exoPlayer.setMediaItem(MediaItem.fromUri("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"))
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text(
                                    text = when (currentLanguage) {
                                        LiaLanguage.KURDISH -> "تاقیکردنەوەی پەخش"
                                        LiaLanguage.ARABIC -> "محاكاة البث"
                                        else -> "Simulate TV"
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // CUSTOM BEAUTIFUL TRANSLUCENT OVERLAYS (Top and Bottom bars)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it }
        ) {
            // TOP PANEL (Channel Name and Back navigation)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.9f), Color.Transparent)
                        )
                    )
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = viewModel.text("exit_player"),
                            tint = Color.White
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = channel.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                            )
                            Text(
                                text = viewModel.text("live") + " • " + channel.language,
                                color = Color(0xFFFFD700),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { showSidePanel = !showSidePanel },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = "Switch Channel",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // BOTTOM OVERLAYS
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            onClick = {
                                if (isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    exoPlayer.play()
                                }
                            },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .size(56.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isRtl) "← " + viewModel.text("channel_list") + " (بۆ گۆڕین ڕایبکێشە)"
                               else "(Swipe from left to switch channels) " + viewModel.text("channel_list") + " →",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.4f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clickable { showSidePanel = !showSidePanel }
                    )
                }
            }
        }

        // SIDE DRAWER SWITCHER PANEL
        Box(
            modifier = Modifier
                .width(sidePanelWidth)
                .offset(x = slideOffset)
                .align(if (isRtl) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(vertical = 16.dp)
                .heightIn(max = 600.dp)
                .wrapContentHeight()
                // 👇 ئەم دێڕە زیادکرا بۆ ئەوەی گۆشەکانی کارتەکە خڕ ببنەوە
                .clip(RoundedCornerShape(16.dp)) 
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.98f))
                .clickable(enabled = false) { }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                // Header of Drawer Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.text("channel_list"),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { showSidePanel = false },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close switcher",
                            tint = Color.White
                        )
                    }
                }

                // Sub-category Filter inside drawer
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = cat == activePanelCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { activePanelCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.getCategoryText(cat),
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Divider(color = Color.White.copy(alpha = 0.1f))

                // List of channels within sub-category inside drawer
                val filteredDrawerChannels = channelsList.filter {
                    activePanelCategory == "All" || it.category.equals(activePanelCategory, ignoreCase = true)
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight() 
                        .heightIn(max = 500.dp) 
                        .padding(top = 12.dp, bottom = 16.dp) // بۆشایی لە خوارەوە زیادکرا بۆ جوانی
                ) {
                    items(filteredDrawerChannels) { subChannel ->
                        val isCurrentlyPlaying = subChannel.id == channel.id
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                 else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isCurrentlyPlaying) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.playChannel(subChannel)
                                    showSidePanel = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini Initials Logo or Image
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (subChannel.logoUrl.startsWith("http")) {
                                        coil.compose.AsyncImage(
                                            model = subChannel.logoUrl,
                                            contentDescription = subChannel.name,
                                            modifier = Modifier
                                                .fillMaxSize() 
                                                .padding(4.dp),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                        )
                                    } else {
                                        Text(
                                            text = subChannel.logoUrl,
                                            color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = subChannel.name,
                                        color = if (isCurrentlyPlaying) MaterialTheme.colorScheme.primary else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = viewModel.getCategoryText(subChannel.category),
                                        color = Color.Gray,
                                        fontSize = 11.sp
                                    )
                                }

                                if (isCurrentlyPlaying) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "Playing",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}