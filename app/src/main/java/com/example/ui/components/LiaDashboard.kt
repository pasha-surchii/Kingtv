package com.example.ui.components
import com.liatv.player.R
import com.liatv.player.BuildConfig
import com.example.ui.components.LiaPlayerView
import androidx.compose.material.icons.outlined.*
import androidx.compose.foundation.shape.RoundedCornerShape

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Channel
import com.example.data.ChannelProvider
import com.example.ui.LiaLanguage
import com.example.ui.LiaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiaDashboard(
    viewModel: LiaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val isAppLoading = false // no startup loading screen; channels show immediately

    // Observe state variables
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val themeColorHex by viewModel.themeColor.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val favoriteChannelIds by viewModel.favorites.collectAsState()
    val showFavoritesOnly by viewModel.showFavoritesOnly.collectAsState()
    val currentPlayingChannel by viewModel.currentPlayingChannel.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val channelsList by viewModel.channels.collectAsState()
    val adsList by viewModel.ads.collectAsState()
    val trashList by viewModel.trash.collectAsState()
    val devicesList by viewModel.devices.collectAsState()
    val inboxItems by viewModel.inbox.collectAsState()
    val inboxLastRead by viewModel.inboxLastRead.collectAsState()
    var showInbox by remember { mutableStateOf(false) }
    val channelsState by viewModel.filteredChannels.collectAsState()
    val currentUserCode by viewModel.currentUserCode.collectAsState()
    val isAdmin by viewModel.isAdmin.collectAsState()

    // Determine layout direction dynamically
    val layoutDirection = if (currentLanguage == LiaLanguage.KURDISH || currentLanguage == LiaLanguage.ARABIC) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    // Toggle for expandable search bar in the toolbar
    var isSearchExpanded by remember { mutableStateOf(false) }

    // Dual Stream (two live channels on one screen) - for both user and admin
    var showDualStream by remember { mutableStateOf(false) }
    var showMyChannels by remember { mutableStateOf(false) }
    val myChannels by viewModel.userChannels.collectAsState()
    val devicesError by viewModel.devicesError.collectAsState()

    // Toggle for showing the About Us dialog info
    var showAboutDialog by remember { mutableStateOf(false) }

    // Admin Panel access states
    var showAdminPasscodeDialog by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }

    // Back button: player -> main page; main page needs 3 presses to leave the app
    var backPressCount by remember { mutableStateOf(0) }
    var lastBackPressTime by remember { mutableStateOf(0L) }
    androidx.activity.compose.BackHandler(enabled = true) {
        when {
            showMyChannels -> showMyChannels = false
            showDualStream -> showDualStream = false
            currentPlayingChannel != null -> viewModel.playChannel(null)
            drawerState.isOpen -> scope.launch { drawerState.close() }
            isSearchExpanded -> isSearchExpanded = false
            else -> {
                val now = System.currentTimeMillis()
                backPressCount = if (now - lastBackPressTime > 2000L) 1 else backPressCount + 1
                lastBackPressTime = now
                if (backPressCount >= 3) {
                    (context as? android.app.Activity)?.finish()
                } else {
                    Toast.makeText(
                        context,
                        if (currentLanguage == LiaLanguage.KURDISH) "بۆ دەرچوون ${3 - backPressCount} جار تر Back دابگرە"
                        else "Press back ${3 - backPressCount} more time(s) to exit",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // Pulsing live badge animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val livePulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MyApplicationTheme(themeColor = Color(themeColorHex)) {
            if (isAppLoading) {
                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (currentUserCode == null) {
                AccountGate(viewModel = viewModel, modifier = modifier)
            } else {
                // NOTIFICATIONS INBOX DIALOG
            if (showInbox) {
                val kuInbox = currentLanguage == LiaLanguage.KURDISH
                AlertDialog(
                    onDismissRequest = { showInbox = false },
                    confirmButton = {
                        TextButton(onClick = { showInbox = false }) {
                            Text(if (kuInbox) "داخستن" else "Close", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        Row {
                            TextButton(onClick = {
                                val report = com.example.data.KingNotifier.test(context)
                                android.app.AlertDialog.Builder(context)
                                    .setTitle("Notification check")
                                    .setMessage(report)
                                    .setPositiveButton("OK", null)
                                    .setNeutralButton("Settings") { _, _ ->
                                        try {
                                            context.startActivity(
                                                android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            )
                                        } catch (_: Exception) { }
                                    }
                                    .show()
                            }) {
                                Text(if (kuInbox) "تاقیکردنەوە" else "Test", fontWeight = FontWeight.Bold)
                            }
                            if (inboxItems.isNotEmpty()) {
                                TextButton(onClick = { viewModel.clearInbox() }) {
                                    Text(if (kuInbox) "پاککردنەوە" else "Clear all", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(if (kuInbox) "ئاگادارکردنەوەکان" else "Notifications", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                    },
                    text = {
                        if (inboxItems.isEmpty()) {
                            Text(
                                if (kuInbox) "هیچ ئاگادارکردنەوەیەک نییە" else "No notifications yet",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 380.dp)) {
                                items(inboxItems) { item ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = item.link.isNotBlank()) {
                                                try {
                                                    context.startActivity(
                                                        android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(item.link))
                                                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    )
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(item.text, fontSize = 13.sp, lineHeight = 19.sp)
                                            Text(
                                                java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.US).format(java.util.Date(item.time)),
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }

            // ABOUT US DIALOG WINDOW
            if (showAboutDialog) {
                AlertDialog(
                    onDismissRequest = { showAboutDialog = false },
                    confirmButton = {
                        TextButton(onClick = { showAboutDialog = false }) {
                            Text(if (currentLanguage == LiaLanguage.KURDISH) "باشە" else if (currentLanguage == LiaLanguage.ARABIC) "حسناً" else "OK", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = viewModel.text("about_us"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = viewModel.text("about_text"),
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                            Text(
                                text = when (currentLanguage) { LiaLanguage.KURDISH -> "دروستکراوە بە Kotlin & Jetpack Compose\nوەشان: ${BuildConfig.VERSION_NAME}"; LiaLanguage.ARABIC -> "مبني باستخدام Kotlin & Jetpack Compose\nالإصدار: ${BuildConfig.VERSION_NAME}"; else -> "Powered by Kotlin & Jetpack Compose\nVersion: ${BuildConfig.VERSION_NAME}" },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.width(280.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Header of Drawer: Large logo + centered app titles (SHRUNK)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .padding(vertical = 16.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_logo_header),
                                        contentDescription = "King TV Logo",
                                        modifier = Modifier
                                            .size(96.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = viewModel.text("app_name"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Kurdish & International",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.AccountCircle,
                                                contentDescription = "User Account Indicator",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isAdmin) (if (currentLanguage == LiaLanguage.KURDISH) "ئەدمین" else if (currentLanguage == LiaLanguage.ARABIC) "المسؤول" else "Admin")
                                                       else "${if (currentLanguage == LiaLanguage.KURDISH) "بەکارهێنەر" else if (currentLanguage == LiaLanguage.ARABIC) "حساب بكود" else "User"}: •••••",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            // Menu items section (SHRUNK SPACING)
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                // 1. Favorites toggle item
                                NavigationDrawerItem(
                                    label = { Text(viewModel.text("favorites"), fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                                    selected = showFavoritesOnly,
                                    onClick = {
                                        viewModel.setShowFavoritesOnly(!showFavoritesOnly)
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (showFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorites",
                                            tint = if (showFavoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        selectedTextColor = MaterialTheme.colorScheme.primary
                                    )
                                )

                                // 2. About Us item
                                NavigationDrawerItem(
                                    label = { Text(viewModel.text("about_us"), fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                                    selected = false,
                                    onClick = {
                                        showAboutDialog = true
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "About Us",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                )

                                // 2b. Check for updates (in-app download + install)
                                NavigationDrawerItem(
                                    label = {
                                        Text(
                                            when (currentLanguage) {
                                                LiaLanguage.KURDISH -> "نوێکردنەوەی ئەپ (Update)"
                                                LiaLanguage.ARABIC -> "تحديث التطبيق (Update)"
                                                else -> "Update App"
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    selected = false,
                                    onClick = {
                                        UpdateController.requestCheck()
                                        scope.launch { drawerState.close() }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.SystemUpdate,
                                            contentDescription = "Update",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                )

                                // 3. Admin Creator Admin panel entry (Only visible in the Admin account)
                                if (isAdmin) {
                                    NavigationDrawerItem(
                                        label = { 
                                            Text(
                                                if (currentLanguage == LiaLanguage.KURDISH) "بەڕێوەبردنی کەناڵەکان" 
                                                else if (currentLanguage == LiaLanguage.ARABIC) "إدارة القنوات والفئات" 
                                                else "Creator Panel (Admin)", 
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ) 
                                        },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            showAdminDashboard = true
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Default.SettingsSuggest,
                                                contentDescription = "Creator Panel",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    )
                                }

                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))

                                // Settings header
                                Text(
                                    text = viewModel.text("settings"),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                                )

                                // Theme Color Card (Compact)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Palette,
                                                contentDescription = "Theme Color",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (currentLanguage == LiaLanguage.KURDISH) "ڕەنگی بابەت" 
                                                       else if (currentLanguage == LiaLanguage.ARABIC) "لون السمة" 
                                                       else "Theme Color",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val colorOptions = listOf(
                                                0xFF3B82F6.toInt() // Sapphire Blue
                                            )
                                            
                                            colorOptions.forEach { colorHex ->
                                                val isSelected = themeColorHex == colorHex
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(colorHex))
                                                        .clickable { viewModel.setThemeColor(colorHex) }
                                                        .border(
                                                            width = if (isSelected) 2.dp else 0.dp,
                                                            color = Color.White,
                                                            shape = CircleShape
                                                        )
                                                        .padding(2.dp)
                                                ) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Selected",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(12.dp).align(Alignment.Center)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // My Channels (user code 66780 only): add / delete / move own links
                                if (currentUserCode == "66780") {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                scope.launch { drawerState.close() }
                                                showMyChannels = true
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.PlaylistAdd, contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column {
                                                Text(
                                                    "My Channels (${myChannels.size})",
                                                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    "m3u8 / m3u / ts / mp4",
                                                    fontSize = 10.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                // Language Selection Block (Highly Compact Horizontal Switcher)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = viewModel.text("language"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf(
                                                LiaLanguage.ENGLISH to "English"
                                            ).forEach { (lang, label) ->
                                                val isSelected = currentLanguage == lang
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                        .border(
                                                            if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) 
                                                            else BorderStroke(0.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)), 
                                                            RoundedCornerShape(6.dp)
                                                        )
                                                        .clickable { viewModel.setLanguage(lang) }
                                                        .padding(vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))

                                // Social Media Header
                                Text(
                                    text = viewModel.text("social_media"),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                                )

                                // Social Media Icons List (Compact)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    listOf(
                                        "TikTok" to "https://www.tiktok.com",
                                        "Telegram" to "https://telegram.org",
                                        "Facebook" to "https://www.facebook.com"
                                    ).forEach { (platform, url) ->
                                        IconButton(
                                            onClick = {
                                                Toast.makeText(context, "Opening King TV on ...", Toast.LENGTH_SHORT).show()
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "No app available to open this link", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .size(44.dp)
                                                .padding(4.dp)
                                        ) {
                                            val iconRes = when (platform) {
                                                "Telegram" -> R.drawable.ic_telegram
                                                "Facebook" -> R.drawable.ic_facebook
                                                else -> R.drawable.ic_tiktok
                                            }
                                            Image(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = platform,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }

                                // Switch Account (Admin only): go straight into the user account (66780) without logging out manually
                                if (isAdmin) {
                                    NavigationDrawerItem(
                                        label = {
                                            Text(
                                                if (currentLanguage == LiaLanguage.KURDISH) "گۆڕینی هەژمار"
                                                else if (currentLanguage == LiaLanguage.ARABIC) "تبديل الحساب"
                                                else "Switch Account",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        selected = false,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            viewModel.switchToUserAccount { ok ->
                                                if (!ok) Toast.makeText(
                                                    context,
                                                    if (currentLanguage == LiaLanguage.KURDISH) "گۆڕینی هەژمار سەرکەوتوو نەبوو"
                                                    else "Switch account failed",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = Icons.Default.SwitchAccount,
                                                contentDescription = "Switch Account",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                // Sign Out option (Compact)
                                NavigationDrawerItem(
                                     label = { Text(viewModel.text("logout"), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                                     selected = false,
                                     onClick = {
                                         scope.launch { drawerState.close() }
                                         viewModel.logoutAccount()
                                     },
                                     icon = {
                                         Icon(
                                             imageVector = Icons.Default.Logout,
                                             contentDescription = "Logout",
                                             tint = MaterialTheme.colorScheme.error,
                                             modifier = Modifier.size(18.dp)
                                         )
                                     },
                                     colors = NavigationDrawerItemDefaults.colors(
                                         unselectedTextColor = MaterialTheme.colorScheme.error,
                                         unselectedIconColor = MaterialTheme.colorScheme.error
                                     ),
                                     modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }
                    }
                }
            ) {
                // SCAFFOLD CONTAINS THE COHESIVE DASHBOARD SCREEN
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Column {
                            CenterAlignedTopAppBar(
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                title = {
                                    // Application logo only (no text in center appBar)
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable {
                                                // Quick reset dashboard filters on logo click!
                                                viewModel.selectCategory("All")
                                                viewModel.setSearchQuery("")
                                                viewModel.setShowFavoritesOnly(false)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_app_icon),
                                            contentDescription = "King TV Logo Banner",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                },
                                // Drawer Hamburger icon at Start (respects RTL flip)
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Open Drawer menu",
                                            tint = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                },
                                // Search trigger at End (respects RTL flip)
                                actions = {
                                    IconButton(
                                        onClick = { showInbox = true; viewModel.markInboxRead() },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        val unread = inboxItems.count { it.time > inboxLastRead }
                                        Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Notifications,
                                                contentDescription = "Notifications",
                                                tint = MaterialTheme.colorScheme.onBackground
                                            )
                                            if (unread > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = 6.dp, y = (-4).dp)
                                                        .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                                                        .clip(RoundedCornerShape(11.dp))
                                                        .background(Color(0xFFE53935))
                                                        .padding(horizontal = 5.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (unread > 99) "99+" else unread.toString(),
                                                        fontSize = 11.sp,
                                                        lineHeight = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = { isSearchExpanded = !isSearchExpanded },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                            contentDescription = "Search channels",
                                            tint = if (isSearchExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            )

                            // Search query expander textfield
                            AnimatedVisibility(
                                visible = isSearchExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    TextField(
                                        value = searchQuery,
                                        onValueChange = { viewModel.setSearchQuery(it) },
                                        placeholder = { Text(viewModel.text("search_hint"), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                        trailingIcon = {
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Clear text", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                            disabledContainerColor = Color.Transparent,
                                            focusedIndicatorColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // CATEGORY SECTION (Chips/cards below hero banner)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.clickable { showDualStream = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Add, contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Dual Stream",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                            items(categories) { categoryName ->
                                val isSelected = selectedCategory == categoryName
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                                         else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)) else null,
                                    modifier = Modifier
                                        .clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null
        ) { viewModel.selectCategory(categoryName) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Dynamic Category Icon
                                        val categoryIcon = when (categoryName) {
                                            "All" -> Icons.Default.GridOn
                                            "News" -> Icons.Default.Newspaper
                                            "Sport" -> Icons.Default.SportsSoccer
                                            "Movies" -> Icons.Default.Movie
                                            "Drama" -> Icons.Default.TheaterComedy
                                            "Kids" -> Icons.Default.ChildCare
                                            "Documentary" -> Icons.Default.Public
                                            "Religious" -> Icons.Default.Mosque
else -> {
    val n = categoryName.lowercase()
    when {
        "sport" in n || "desporto" in n -> Icons.Default.SportsSoccer
        "family" in n || "família" in n || "familia" in n -> Icons.Default.FamilyRestroom
        "music" in n || "música" in n || "musica" in n -> Icons.Default.MusicNote
        else -> Icons.Default.Tv
    }
}
                                        }
                                        Icon(
                                            imageVector = categoryIcon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (isSelected) Color.Black else MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = viewModel.getCategoryText(categoryName),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        AdsBanner(ads = adsList)

                        // FILTER CHANNELS
                        // Already collected as Compose state: channelsState


                        // EMPTY STATES
                        if (channelsState.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showFavoritesOnly) Icons.Default.FavoriteBorder else Icons.Default.TvOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(72.dp),
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    )
                                    Text(
                                        text = if (showFavoritesOnly) viewModel.text("no_favorites") else viewModel.text("no_channels"),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(horizontal = 32.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    if (showFavoritesOnly) {
                                        Button(
                                            onClick = { viewModel.setShowFavoritesOnly(false) },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.padding(top = 12.dp)
                                        ) {
                                            Text("Show All Channels", color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            // GROUPED CHANNELS LIST VERTICAL LAYOUT
                            // If a specific category except "All" is chosen, group is just that category.
                            // If "All" is chosen, group all list channels by category!
                            val groupedCategories = if (selectedCategory == "All") {
                                channelsState.groupBy { it.category }
                            } else {
                                mapOf(selectedCategory to channelsState)
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f) // <--- گۆڕانکاری لێرەیە: لە جیاتی weight(1f) ئەمە دانرا بۆ ئەوەی لیستەکە 80% ی شاشەکە بگرێت و لە خوارەوە کورت بێتەوە
                            ) {
                                groupedCategories.forEach { (catName, catChannels) ->
                                    item {
                                        // SECTION HEADER (Beautiful category name with gold line)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Vertical colored line
                                            Box(
                                                modifier = Modifier
                                                    .width(3.5.dp)
                                                    .height(16.dp)
                                                    .clip(RoundedCornerShape(1.5.dp))
                                                    .background(MaterialTheme.colorScheme.primary)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = viewModel.getCategoryText(catName),
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(${catChannels.size})",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    item {
                                        // INNER ROW (Horizontal cards under this header category)
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp)
                                        ) {
                                            items(catChannels) { channelItem ->
                                                val isFavorite = favoriteChannelIds.contains(channelItem.id)
                                                
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                                                    modifier = Modifier
                                                        .width(136.dp)
                                                        .shadow(1.dp, RoundedCornerShape(12.dp))
                                                        .clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null
        ) { viewModel.playChannel(channelItem) }
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(8.dp)
                                                    ) {
                                                        // Thumbnail / Large Logo Badge
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(74.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(
                                                                    Brush.linearGradient(
                                                                        colors = listOf(
                                                                            MaterialTheme.colorScheme.surfaceVariant,
                                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                                                        )
                                                                    )
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            // Center Initials or Image Logo
                                                            if (channelItem.logoUrl.startsWith("http")) {
                                                                coil.compose.AsyncImage(
                                                                    model = channelItem.logoUrl,
                                                                    contentDescription = channelItem.name,
                                                                    modifier = Modifier
                                                                        .fillMaxSize()
                                                                        .padding(8.dp),
                                                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                                                )
                                                            } else {
                                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                    Text(
                                                                        text = channelItem.logoUrl,
                                                                        fontSize = 20.sp,
                                                                        fontWeight = FontWeight.ExtraBold,
                                                                        color = MaterialTheme.colorScheme.primary,
                                                                        letterSpacing = 1.sp
                                                                    )
                                                                    Text(
                                                                        text = channelItem.language.uppercase(),
                                                                        fontSize = 8.sp,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                                        fontWeight = FontWeight.Bold,
                                                                        modifier = Modifier.padding(top = 2.dp)
                                                                    )
                                                                }
                                                            }

                                                            // "LIVE" Badge overlay (Pulsing)
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopStart)
                                                                    .padding(6.dp)
                                                                    .clip(RoundedCornerShape(3.dp))
                                                                    .background(Color.Red.copy(alpha = livePulseAlpha))
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                            ) {
                                                                Text(
                                                                    text = viewModel.text("live"),
                                                                    color = Color.White,
                                                                    fontSize = 7.sp,
                                                                    fontWeight = FontWeight.ExtraBold
                                                                )
                                                            }

                                                            // Favorite toggle heart icon overlay
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopEnd)
                                                                    .padding(2.dp)
                                                            ) {
                                                                IconButton(
                                                                    onClick = { viewModel.toggleFavorite(channelItem.id) },
                                                                    modifier = Modifier.size(28.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                                        contentDescription = "Pin Favorite",
                                                                        tint = if (isFavorite) Color.Red else Color.White,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(6.dp))

                                                        // Channel info titles
                                                        Text(
                                                            text = channelItem.name,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = channelItem.description,
                                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                                            fontSize = 10.sp,
                                                            maxLines = 1,
                                                            lineHeight = 12.sp,
                                                            modifier = Modifier.padding(top = 2.dp),
                                                            overflow = TextOverflow.Ellipsis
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
                }
            }

            // DYNAMIC DETACHED VIDEO PLAYER OVERLAY PANEL
            currentPlayingChannel?.let { playingChannel ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    LiaPlayerView(
                        channel = playingChannel,
                        viewModel = viewModel,
                        onClose = { viewModel.playChannel(null) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // MY CHANNELS (Settings)
            if (showMyChannels) {
                UserChannelsScreen(viewModel = viewModel, onClose = { showMyChannels = false })
            }

            // DUAL STREAM OVERLAY
            if (showDualStream && currentPlayingChannel == null) {
                DualStreamScreen(viewModel = viewModel, onClose = { showDualStream = false })
            }

            // ADMIN PASSCODE DIALOG
            if (showAdminPasscodeDialog) {
                var pinAttempt by remember { mutableStateOf("") }
                var pinError by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showAdminPasscodeDialog = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (pinAttempt == "1234") {
                                    showAdminPasscodeDialog = false
                                    showAdminDashboard = true
                                    pinAttempt = ""
                                    pinError = false
                                } else {
                                    pinError = true
                                }
                            }
                        ) {
                            Text(
                                if (currentLanguage == LiaLanguage.KURDISH) "بچۆ ژوورەوە"
                                else if (currentLanguage == LiaLanguage.ARABIC) "دخول"
                                else "Enter"
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAdminPasscodeDialog = false }) {
                            Text(
                                if (currentLanguage == LiaLanguage.KURDISH) "داخستن"
                                else if (currentLanguage == LiaLanguage.ARABIC) "إلغاء"
                                else "Cancel"
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                if (currentLanguage == LiaLanguage.KURDISH) "دەروازەی کارگێڕی"
                                else if (currentLanguage == LiaLanguage.ARABIC) "لوحة الإدارة"
                                else "Admin Authorization"
                            )
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (currentLanguage == LiaLanguage.KURDISH) "تکایە کۆدی چوونەژوورەوەی سەرپەرشتیار بنووسە بۆ دەستکاریکردنی کەناڵەکان."
                                else if (currentLanguage == LiaLanguage.ARABIC) "يرجى إدخال رمز المرور للوصول إلى خيارات الإدارة."
                                else "Please enter the administrative passcode to manage channels and categories."
                            )
                            
                            OutlinedTextField(
                                value = pinAttempt,
                                onValueChange = { 
                                    pinAttempt = it
                                    pinError = false
                                },
                                label = { Text("Passcode") },
                                isError = pinError,
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            if (pinError) {
                                Text(
                                    text = if (currentLanguage == LiaLanguage.KURDISH) "کۆدەکە هەڵەیە! دووبارە تاقیبکەرەوە."
                                           else if (currentLanguage == LiaLanguage.ARABIC) "رمز المرور غير صحيح!"
                                           else "Incorrect passcode! Try again.",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                )
            }

            // ADMIN DASHBOARD FULLSCREEN DIALOG
            if (showAdminDashboard) {
                var activeAdminTab by remember { mutableIntStateOf(0) }
                var adminSearchQuery by remember { mutableStateOf("") }
                
                // Dialog States
                var showAddChannelDialog by remember { mutableStateOf(false) }
                var channelToEdit by remember { mutableStateOf<Channel?>(null) }
                var channelToDelete by remember { mutableStateOf<Channel?>(null) }
var showDelCat by remember { mutableStateOf(false) }
var delCat by remember { mutableStateOf<String?>(null) }
val ku = currentLanguage == LiaLanguage.KURDISH
                
                // Category state
                var newCategoryInput by remember { mutableStateOf("") }
                
                // M3U States
                var m3uUrlInput by remember { mutableStateOf("") }
                var m3uTextInput by remember { mutableStateOf("") }
                var m3uIsLoading by remember { mutableStateOf(false) }
                var m3uLoadingError by remember { mutableStateOf<String?>(null) }

                AlertDialog(
                    onDismissRequest = { showAdminDashboard = false },
                    properties = androidx.compose.ui.window.DialogProperties(
                        usePlatformDefaultWidth = false,
                        securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn
                    ),
                    modifier = Modifier.fillMaxSize(),
                    confirmButton = {},
                    dismissButton = {},
                    text = {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Admin Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (currentLanguage == LiaLanguage.KURDISH) "پنێڵی بەڕێوەبردن"
                                                   else if (currentLanguage == LiaLanguage.ARABIC) "لوحة التحكم للإدارة"
                                                   else "Creator Management Studio",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (currentLanguage == LiaLanguage.KURDISH) "کەناڵەکان، هاوپۆلەکان، و هاوردەکردنی M3U بەپێی ویست ڕێکبخە."
                                                   else if (currentLanguage == LiaLanguage.ARABIC) "إضافة وتحرير القنوات، الفئات وقوائم التشغيل M3U"
                                                   else "Add, edit, or import streams, group categories, and modify logos.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    
                                    IconButton(
                                        onClick = { showAdminDashboard = false },
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                                            .size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface)
                                    }
                                }

                                // Tabs Block
                                ScrollableTabRow(
                                    selectedTabIndex = activeAdminTab,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                    edgePadding = 0.dp
                                ) {
                                    val tabs = listOf(
                                        if (currentLanguage == LiaLanguage.KURDISH) "کەناڵەکان" else if (currentLanguage == LiaLanguage.ARABIC) "القنوات" else "Channels",
                                        if (currentLanguage == LiaLanguage.KURDISH) "هاوپۆلەکان" else if (currentLanguage == LiaLanguage.ARABIC) "الفئات" else "Categories",
                                        if (currentLanguage == LiaLanguage.KURDISH) "هاوردەکردنی M3U" else if (currentLanguage == LiaLanguage.ARABIC) "استيراد M3U" else "Import M3U",
"Ads",
                                        if (currentLanguage == LiaLanguage.KURDISH) "کۆگای سڕاوەکان (${trashList.size})" else if (currentLanguage == LiaLanguage.ARABIC) "المحذوفات (${trashList.size})" else "Trash (${trashList.size})",
                                        if (currentLanguage == LiaLanguage.KURDISH) "بەڕێوەبردنی ئامێرەکان (${devicesList.size})" else if (currentLanguage == LiaLanguage.ARABIC) "إدارة الأجهزة (${devicesList.size})" else "Manage Devices (${devicesList.size})"
                                    )
                                    tabs.forEachIndexed { index, title ->
                                        Tab(
                                            selected = activeAdminTab == index,
                                            onClick = { activeAdminTab = index },
                                            text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                            icon = {
                                                when(index) {
                                                    0 -> Icon(Icons.Default.Tv, contentDescription = null, modifier = Modifier.size(20.dp))
                                                    1 -> Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(20.dp))
                                                    2 -> Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
3 -> Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                                                    4 -> Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(20.dp))
                                                    5 -> Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                        )
                                    }
                                }

                                // Active Content Panel
                                Box(modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(16.dp)) {
                                    when (activeAdminTab) {
5 -> {
    DevicesAdminTab(
        devices = devicesList,
        ku = ku,
        error = devicesError,
        onBlock = { d, block -> viewModel.setDeviceBlocked(d.id, block) },
        onDelete = { d -> viewModel.deleteDevice(d.id) }
    )
}
4 -> {
    TrashAdminTab(
        trash = trashList,
        ku = ku,
        onRestore = { viewModel.restoreChannel(it); Toast.makeText(context, if (ku) "گەڕێنرایەوە ✓" else "Restored ✓", Toast.LENGTH_SHORT).show() },
        onRestoreAll = { Toast.makeText(context, "${viewModel.restoreAllChannels()} ✓", Toast.LENGTH_SHORT).show() },
        onDeleteForever = { viewModel.deleteChannelForever(it); Toast.makeText(context, if (ku) "بۆ هەمیشە سڕایەوە" else "Deleted permanently", Toast.LENGTH_SHORT).show() },
        onEmptyTrash = { Toast.makeText(context, "${viewModel.emptyTrash()} ✓", Toast.LENGTH_SHORT).show() }
    )
}
3 -> {
    AdsAdminTab(
        ads = adsList,
        onSave = { viewModel.saveAd(it) },
        onDelete = { viewModel.deleteAd(it) }
    )
}
                                        0 -> {
                                            // CHANNELS TAB
                                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
OutlinedButton(onClick = { showDelCat = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) {
Icon(Icons.Default.DeleteSweep, null, Modifier.size(18.dp))
Spacer(Modifier.width(6.dp))
Text(if (ku) "سڕینەوەی هەموو کەناڵەکانی کەتەگۆری" else "Delete all channels of a category")
}
                                                // Search + Add row
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = adminSearchQuery,
                                                        onValueChange = { adminSearchQuery = it },
                                                        placeholder = { Text("Search channel list...") },
                                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    
                                                    Button(
                                                        onClick = { showAddChannelDialog = true },
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                                    ) {
                                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Add")
                                                    }
                                                }

                                                // List
                                                val filteredAdminChannels = channelsList.filter {
                                                    it.name.contains(adminSearchQuery, ignoreCase = true) ||
                                                    it.category.contains(adminSearchQuery, ignoreCase = true)
                                                }

                                                // Stable rows + keys: the list no longer jumps/flickers when data refreshes
                                                val adminRows = remember(filteredAdminChannels) {
                                                    filteredAdminChannels.distinctBy { it.id }
                                                        .groupBy { it.category }
                                                        .flatMap { (c, l) -> listOf<Any>(c) + l }
                                                }
                                                LazyColumn(
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                                ) {

items(adminRows, key = { row -> if (row is String) "cat_" + row else "ch_" + (row as Channel).id }) { row ->
if (row is String) {
Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
Text("$row (${filteredAdminChannels.count { it.category == row }})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
IconButton(onClick = { delCat = row }) { Icon(Icons.Default.DeleteSweep, null, tint = Color.Red) }
}
return@items
}
val ch = row as Channel
                                                        Card(
                                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                // Info
                                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(40.dp)
                                                                            .clip(RoundedCornerShape(8.dp))
                                                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                                                        contentAlignment = Alignment.Center
                                                                    ) {
                                                                        if (ch.logoUrl.startsWith("http")) {
                                                                            coil.compose.AsyncImage(
                                                                                model = ch.logoUrl,
                                                                                contentDescription = null,
                                                                                modifier = Modifier.fillMaxSize().padding(4.dp),
                                                                                contentScale = ContentScale.Fit
                                                                            )
                                                                        } else {
                                                                            Text(ch.logoUrl, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                                                        }
                                                                    }
                                                                    
                                                                    Spacer(modifier = Modifier.width(10.dp))
                                                                    
                                                                    Column(modifier = Modifier.weight(1f)) {
                                                                        Text(ch.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                                        Text("Category: ${ch.category} | ${ch.language}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                                        Text(ch.streamUrl, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                                    }
                                                                }

                                                                // Action Row
                                                                Row {
Column {
IconButton(onClick = { viewModel.moveChannel(ch.id, true) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(24.dp)) }
IconButton(onClick = { viewModel.moveChannel(ch.id, false) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(24.dp)) }
}
                                                                    IconButton(onClick = { channelToEdit = ch }) {
                                                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                                    }
                                                                    IconButton(onClick = { channelToDelete = ch }) {
                                                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        1 -> {
                                            // CATEGORIES TAB
                                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                                Text("All Categories List", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = newCategoryInput,
                                                        onValueChange = { newCategoryInput = it },
                                                        label = { Text("New Category Name") },
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    
                                                    Button(
                                                        onClick = {
                                                            if (newCategoryInput.isNotBlank()) {
                                                                viewModel.addCategory(newCategoryInput.trim())
                                                                newCategoryInput = ""
                                                                Toast.makeText(context, "Category Added!", Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    ) {
                                                        Text("Create")
                                                    }
                                                }

                                                // Category listing
                                                // Exclude virtual categories
                                                val manageableCategories = categories.filter { it != "All" }
                                                
                                                LazyColumn(
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                                ) {
                                                    items(manageableCategories) { catName ->
                                                        Card(
                                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                                            modifier = Modifier.fillMaxWidth()
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                Text(catName, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
Row {
IconButton(onClick = { viewModel.moveCategory(catName, true) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(24.dp)) }
IconButton(onClick = { viewModel.moveCategory(catName, false) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(24.dp)) }
}
                                                                
                                                                IconButton(
                                                                    onClick = {
                                                                        viewModel.deleteCategory(catName)
                                                                        Toast.makeText(context, "Category $catName Deleted", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                ) {
                                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
var showDelAllCats by remember { mutableStateOf(false) }
Button(
    onClick = { showDelAllCats = true },
    enabled = manageableCategories.isNotEmpty(),
    modifier = Modifier.fillMaxWidth(),
    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
) {
    Icon(Icons.Default.DeleteSweep, null, Modifier.size(18.dp))
    Spacer(Modifier.width(6.dp))
    Text((if (ku) "سڕینەوەی هەموو کەتەگۆرییەکان" else "Delete All Category") + " (${manageableCategories.size})", fontWeight = FontWeight.Bold)
}
if (showDelAllCats) AlertDialog(
    onDismissRequest = { showDelAllCats = false },
    confirmButton = { Button(onClick = { showDelAllCats = false; Toast.makeText(context, "${viewModel.deleteAllCategories()} ✓", Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (ku) "هەمووی بسڕەوە" else "Delete all") } },
    dismissButton = { TextButton(onClick = { showDelAllCats = false }) { Text(if (ku) "پاشگەزبوونەوە" else "Cancel") } },
    title = { Text(if (ku) "دڵنیایت؟" else "Are you sure?") },
    text = { Text(if (ku) "هەموو ${manageableCategories.size} کەتەگۆری دەسڕدرێنەوە. کەناڵەکان ناسڕدرێنەوە." else "All ${manageableCategories.size} categories will be deleted. Channels are not deleted.") }
)
                                            }
                                        }
                                        2 -> {
                                            // IMPORT M3U TAB
                                            Column(
                                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text("M3U / M3U8 / TS / MP4 Loader", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                                        Text("Import whole channel libraries from remote URL links or raw file texts. This parser parses stream URLs, channel names, classifications, and logo attributes dynamically.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }

                                                // Option 1: URL
                                                Text("Option A: Import from URL Link (M3U / M3U8 / TS / MP4)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                OutlinedTextField(
                                                    value = m3uUrlInput,
                                                    onValueChange = { m3uUrlInput = it },
                                                    label = { Text("M3U / M3U8 / TS / MP4 URL") },
                                                    placeholder = { Text("https://example.com/live.m3u8  (.m3u / .ts / .mp4)") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                
                                                if (m3uIsLoading) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                                        Text("Downloading & parsing playlist...", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            if (m3uUrlInput.isNotBlank()) {
                                                                m3uIsLoading = true
                                                                m3uLoadingError = null
                                                                viewModel.importChannelsFromM3uUrl(
                                                                    m3uUrl = m3uUrlInput,
                                                                    onComplete = { count ->
                                                                        m3uIsLoading = false
                                                                        m3uUrlInput = ""
                                                                        scope.launch {
                                                                            Toast.makeText(context, "$count Channels Loaded Successfully!", Toast.LENGTH_LONG).show()
                                                                        }
                                                                    },
                                                                    onError = { err ->
                                                                        m3uIsLoading = false
                                                                        m3uLoadingError = err
                                                                    }
                                                                )
                                                            }
                                                        },
                                                        modifier = Modifier.align(Alignment.End)
                                                    ) {
                                                        Text("Import from URL")
                                                    }
                                                }

                                                if (m3uLoadingError != null) {
                                                    Text("Error: $m3uLoadingError", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }

                                                Divider()

                                                // Option 2: RAW TEXT
                                                Text("Option B: Paste M3U text or direct links (one per line)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                OutlinedTextField(
                                                    value = m3uTextInput,
                                                    onValueChange = { m3uTextInput = it },
                                                    label = { Text("M3U text or .m3u8 / .ts / .mp4 links") },
                                                    placeholder = { Text("#EXTM3U\n#EXTINF:-1 tvg-logo=\"https://...\" group-title=\"News\",My Channel\nhttps://example.com/live.m3u8") },
                                                    minLines = 4,
                                                    maxLines = 8,
                                                    modifier = Modifier.fillMaxWidth()
                                                )

                                                Button(
                                                    onClick = {
                                                        if (m3uTextInput.isNotBlank()) {
                                                            viewModel.importChannelsFromM3u(m3uTextInput) { count ->
                                                                m3uTextInput = ""
                                                                scope.launch {
                                                                    Toast.makeText(context, "Successfully Imported $count Channels from Pasted Text!", Toast.LENGTH_LONG).show()
                                                                }
                                                            }
                                                        }
                                                    },
                                                    modifier = Modifier.align(Alignment.End)
                                                ) {
                                                    Text("Import Pasted M3U")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                )

                // ADD CHANNEL DIALOG
                if (showAddChannelDialog) {
                    var chName by remember { mutableStateOf("") }
                    var chStream by remember { mutableStateOf("") }
                    var chLogo by remember { mutableStateOf("") }
                    var chCategory by remember { mutableStateOf("News") }
                    var chLanguage by remember { mutableStateOf("Kurdish") }
                    var chDescription by remember { mutableStateOf("Live streaming stream") }

                    AlertDialog(
                        onDismissRequest = { showAddChannelDialog = false },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (chName.isNotBlank() && chStream.isNotBlank()) {
                                        val id = "user_" + System.currentTimeMillis().toString()
                                        val newCh = Channel(
                                            id = id,
                                            name = chName.trim(),
                                            logoUrl = chLogo.trim().ifBlank { chName.take(3).uppercase() },
                                            streamUrl = chStream.trim(),
                                            category = chCategory.trim(),
                                            language = chLanguage.trim(),
                                            description = chDescription.trim()
                                        )
                                        viewModel.addChannel(newCh)
                                        // Copy the ChannelData.kt snippet so it can be pasted into the source file
                                        try {
                                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("ChannelData.kt", viewModel.channelToKotlin(newCh)))
                                        } catch (e: Exception) {
                                        }
                                        showAddChannelDialog = false
                                        Toast.makeText(context, if (currentLanguage == LiaLanguage.KURDISH) "کەناڵ زیادکرا — کۆدی ChannelData.kt کۆپی کرا" else "Channel $chName Added! (ChannelData.kt code copied)", Toast.LENGTH_LONG).show()
                                    }
                                }
                            ) {
                                Text("Create")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddChannelDialog = false }) {
                                Text("Cancel")
                            }
                        },
                        title = { Text("Add Manual Channel", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(value = chName, onValueChange = { chName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chStream, onValueChange = { chStream = it }, label = { Text("Stream URL") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chLogo, onValueChange = { chLogo = it }, label = { Text("Logo Image Link (or Short Initials)") }, modifier = Modifier.fillMaxWidth())
                                
                                // Category chip list to select category instantly
                                Text("Select Category:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(categories.filter { it != "All" }) { catState ->
                                        val mSel = chCategory == catState
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = if (mSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                            modifier = Modifier.clickable { chCategory = catState }
                                        ) {
                                            Text(catState, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (mSel) Color.White else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                                OutlinedTextField(value = chCategory, onValueChange = { chCategory = it }, label = { Text("Or Type Custom Category...") }, modifier = Modifier.fillMaxWidth())
                                
                                OutlinedTextField(value = chLanguage, onValueChange = { chLanguage = it }, label = { Text("Language (English / Kurdish / Arabic)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chDescription, onValueChange = { chDescription = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    )
                }

                // EDIT CHANNEL DIALOG
                channelToEdit?.let { editing ->
                    var chName by remember(editing.id) { mutableStateOf(editing.name) }
                    var chStream by remember(editing.id) { mutableStateOf(editing.streamUrl) }
                    var chLogo by remember(editing.id) { mutableStateOf(editing.logoUrl) }
                    var chCategory by remember(editing.id) { mutableStateOf(editing.category) }
                    var chLanguage by remember(editing.id) { mutableStateOf(editing.language) }
                    var chDescription by remember(editing.id) { mutableStateOf(editing.description) }

                    AlertDialog(
                        onDismissRequest = { channelToEdit = null },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (chName.isNotBlank() && chStream.isNotBlank()) {
                                        val updated = editing.copy(
                                            name = chName.trim(),
                                            logoUrl = chLogo.trim(),
                                            streamUrl = chStream.trim(),
                                            category = chCategory.trim(),
                                            language = chLanguage.trim(),
                                            description = chDescription.trim()
                                        )
                                        viewModel.updateChannel(updated)
                                        channelToEdit = null
                                        Toast.makeText(context, "Channel Updated!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Text("Save Changes")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { channelToEdit = null }) {
                                Text("Cancel")
                            }
                        },
                        title = { Text("Edit Channel Details", fontWeight = FontWeight.Bold) },
                        text = {
                            Column(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(value = chName, onValueChange = { chName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chStream, onValueChange = { chStream = it }, label = { Text("Stream URL") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chLogo, onValueChange = { chLogo = it }, label = { Text("Logo Image Link") }, modifier = Modifier.fillMaxWidth())
                                
                                Text("Quick Category Selector:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(categories.filter { it != "All" }) { catState ->
                                        val mSel = chCategory == catState
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = if (mSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                            modifier = Modifier.clickable { chCategory = catState }
                                        ) {
                                            Text(catState, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (mSel) Color.White else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                                OutlinedTextField(value = chCategory, onValueChange = { chCategory = it }, label = { Text("Or Type Custom Category...") }, modifier = Modifier.fillMaxWidth())
                                
                                OutlinedTextField(value = chLanguage, onValueChange = { chLanguage = it }, label = { Text("Language") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = chDescription, onValueChange = { chDescription = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    )
                }


DeleteCategoryDialogs(channelsList, ku, showDelCat, delCat, { showDelCat = false; delCat = it }, { showDelCat = false }, { delCat = null }, { c -> Toast.makeText(context, "${viewModel.deleteChannelsByCategory(c)} ✓", Toast.LENGTH_SHORT).show(); delCat = null }, { showDelCat = false; Toast.makeText(context, "${viewModel.deleteAllChannels()} ✓", Toast.LENGTH_SHORT).show() })
// DELETE CONFIRMATION DIALOG
                channelToDelete?.let { deleting ->
                    AlertDialog(
                        onDismissRequest = { channelToDelete = null },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.deleteChannel(deleting)
                                    Toast.makeText(context, if (ku) "کەناڵ خرایە کۆگای سڕاوەکان" else "Channel moved to Trash", Toast.LENGTH_SHORT).show()
                                    channelToDelete = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(if (ku) "بیخەرە کۆگا" else "Move to Trash")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { channelToDelete = null }) {
                                Text("Cancel")
                            }
                        },
                        title = { Text("Confirm Unregister", fontWeight = FontWeight.Bold) },
                        text = { Text(if (ku) "کەناڵی '${deleting.name}' دەخرێتە کۆگای سڕاوەکان و دەتوانیت بیگەڕێنیتەوە." else "Channel '${deleting.name}' will be moved to the Trash. You can restore it later.") }
                    )
                }
            }
        }
    }
}
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountGate(
    viewModel: LiaViewModel,
    modifier: Modifier = Modifier
) {
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    var pinValue by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var adminLoginMode by remember { mutableStateOf(false) }
    var adminEmail by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var loginLoading by remember { mutableStateOf(false) }
    val themeColorHex by viewModel.themeColor.collectAsState()
    val themeColor = Color(themeColorHex)

    val layoutDirection = if (currentLanguage == LiaLanguage.KURDISH || currentLanguage == LiaLanguage.ARABIC) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.65f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                themeColor.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            radius = 1200f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.5.dp, themeColor.copy(alpha = 0.4f), RoundedCornerShape(28.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_logo_login),
                        contentDescription = "King TV Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = viewModel.text("app_name"),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Kurdish & International LIVE Stream",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = themeColor,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = viewModel.text("account_gate"),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = viewModel.text("enter_code"),
                            fontSize = 13.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = pinValue,
                            onValueChange = { input ->
                                if (input.length <= 5 && input.all { it.isDigit() }) {
                                    pinValue = input
                                    pinError = null
                                }
                            },
                            label = { Text("Code") },
                            modifier = Modifier.fillMaxWidth().testTag("pin_code_input"),
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
                            ),
                            singleLine = true,
                            isError = pinError != null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = themeColor,
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.4f),
                                errorBorderColor = MaterialTheme.colorScheme.error,
                                errorLabelColor = MaterialTheme.colorScheme.error
                            )
                        )

                        if (adminLoginMode) {
                            OutlinedTextField(
                                value = adminEmail,
                                onValueChange = { adminEmail = it; pinError = null },
                                label = { Text("Admin Email") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.LightGray,
                                    focusedBorderColor = themeColor,
                                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.4f)
                                )
                            )
                            OutlinedTextField(
                                value = adminPassword,
                                onValueChange = { adminPassword = it; pinError = null },
                                label = { Text("Admin Password") },
                                modifier = Modifier.fillMaxWidth(),
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.LightGray,
                                    focusedBorderColor = themeColor,
                                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.4f)
                                )
                            )
                        }

                        if (pinError != null) {
                            Text(
                                text = pinError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.align(Alignment.Start)
                            )
                        }

                        TextButton(
                            onClick = {
                                adminLoginMode = !adminLoginMode
                                pinError = null
                            },
                            enabled = !loginLoading
                        ) {
                            Text(
                                text = if (adminLoginMode) "Use Shared Access Code" else "Admin Login",
                                color = themeColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (loginLoading) return@Button
                                loginLoading = true
                                pinError = null

                                if (adminLoginMode) {
                                    viewModel.loginAdmin(adminEmail, adminPassword) { success, error ->
                                        loginLoading = false
                                        if (!success) {
                                            pinError = error ?: "Admin login failed."
                                        }
                                    }
                                } else {
                                    if (pinValue.length == 5) {
                                        viewModel.loginAccount(pinValue) { success ->
                                            loginLoading = false
                                            if (!success) {
                                                pinError = "Login failed. Check the code or internet connection."
                                            }
                                        }
                                    } else {
                                        loginLoading = false
                                        pinError = viewModel.text("pin_invalid")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (loginLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else Text(
                                text = if (adminLoginMode) "Sign In as Admin" else viewModel.text("enter"),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(LiaLanguage.ENGLISH).forEach { lang ->
                        val isSelected = currentLanguage == lang
                        Text(
                            text = when (lang) {
                                LiaLanguage.ENGLISH -> "English"
                                LiaLanguage.KURDISH -> "کوردی"
                                LiaLanguage.ARABIC -> "العربية"
                            },
                            color = if (isSelected) themeColor else Color.Gray,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clickable {
                                    viewModel.setLanguage(lang)
                                }
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}