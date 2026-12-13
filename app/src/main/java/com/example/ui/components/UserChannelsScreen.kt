package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.data.Channel
import com.example.data.UserChannelManager
import com.example.ui.LiaLanguage
import com.example.ui.LiaViewModel

/**
 * Settings -> My Channels (user code 66780).
 * The user adds an m3u8 / m3u / ts / mp4 link, deletes channels and moves them up/down.
 * These channels are saved only on this phone and only shown for this user.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserChannelsScreen(viewModel: LiaViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    val lang by viewModel.currentLanguage.collectAsState()
    val mine by viewModel.userChannels.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val ku = lang == LiaLanguage.KURDISH
    fun t(k: String, e: String) = if (ku) k else e

    var url by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(UserChannelManager.DEFAULT_CATEGORY) }
    var busy by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Channel?>(null) }

    val categoryChoices = remember(categories) {
        listOf(UserChannelManager.DEFAULT_CATEGORY) + categories.filter {
            it != "All" && it != UserChannelManager.DEFAULT_CATEGORY
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            // keep touches from reaching the home screen below
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, contentDescription = "Close") }
            Text(
                t("کەناڵەکانم", "My Channels") + " (${mine.size})",
                fontWeight = FontWeight.Bold, fontSize = 18.sp
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text(t("لینکی m3u8 / m3u / ts / mp4", "Link: m3u8 / m3u / ts / mp4")) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(t("ناوی کەناڵ (ئارەزوومەندانە)", "Channel name (optional)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categoryChoices) { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(viewModel.getCategoryText(c), fontSize = 12.sp) }
                    )
                }
            }
            Button(
                onClick = {
                    busy = true
                    viewModel.addUserChannel(
                        url, name, category,
                        onDone = { n ->
                            busy = false
                            if (n > 0) {
                                url = ""; name = ""
                                Toast.makeText(context, t("زیادکرا ✓ ($n)", "Added ✓ ($n)"), Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, t("هیچ کەناڵێکی نوێ نەدۆزرایەوە", "No new channel found"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onError = { msg ->
                            busy = false
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    )
                },
                enabled = !busy && url.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(t("زیادکردنی کەناڵ", "Add channel"), fontWeight = FontWeight.Bold)
                }
            }
            Text(
                t("ئەم کەناڵانە تەنها لەسەر ئەم مۆبایلە و بۆ ئەم کۆدە دیارن.", "These channels are visible only to you, on this phone."),
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

        if (mine.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(t("هێشتا هیچ کەناڵێکت زیاد نەکردووە", "You have not added any channel yet"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(mine, key = { it.id }) { ch ->
                    val index = mine.indexOf(ch)
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).clickable { onClose(); viewModel.playChannel(ch) }) {
                                Text(ch.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    viewModel.getCategoryText(ch.category) + "  |  " + ch.streamUrl,
                                    fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.moveUserChannel(ch.id, true) }, enabled = index > 0, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up")
                            }
                            IconButton(onClick = { viewModel.moveUserChannel(ch.id, false) }, enabled = index < mine.lastIndex, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down")
                            }
                            IconButton(onClick = { confirmDelete = ch }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    confirmDelete?.let { ch ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteUserChannel(ch.id); confirmDelete = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(t("بسڕەوە", "Delete")) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(t("پاشگەزبوونەوە", "Cancel")) } },
            title = { Text(t("سڕینەوەی کەناڵ", "Delete channel"), fontWeight = FontWeight.Bold) },
            text = { Text("'${ch.name}'") }
        )
    }
}
