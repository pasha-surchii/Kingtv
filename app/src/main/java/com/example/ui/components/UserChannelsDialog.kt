package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Channel
import com.example.data.UserChannelStore
import com.example.ui.LiaViewModel

/**
 * Settings > My channels (user code 66780 only).
 * Add m3u8 / m3u / ts / mp4 links with an optional name and logo link, put them in your own
 * categories, edit / delete / reorder them. Everything stays on THIS phone only.
 */
@Composable
fun UserChannelsDialog(viewModel: LiaViewModel, ku: Boolean, onDismiss: () -> Unit) {
    val mine by viewModel.userChannels.collectAsState()
    val userCats by viewModel.userCategories.collectAsState()
    var input by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var logoInput by remember { mutableStateOf("") }
    var chosenCategory by remember { mutableStateOf(UserChannelStore.CATEGORY) }
    var newCategory by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Channel?>(null) }

    val allCats = listOf(UserChannelStore.CATEGORY) + userCats
    // A deleted category can no longer be selected
    if (chosenCategory !in allCats) chosenCategory = UserChannelStore.CATEGORY

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (ku) "داخستن" else "Close") }
        },
        title = {
            Text(if (ku) "کەناڵەکانم" else "My channels", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (ku) "لینکی m3u8 / m3u / ts / mp4 دابنێ. ئەم کەناڵانە تەنها لەسەر ئەم مۆبایلەی تۆ دەردەکەون."
                    else "Paste an m3u8 / m3u / ts / mp4 link. These channels are visible only on this phone.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text(if (ku) "لینکی کەناڵ" else "Channel link") },
                    placeholder = { Text("https://example.com/live.m3u8") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text(if (ku) "ناوی کەناڵ (دڵخوازە)" else "Channel name (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = logoInput,
                    onValueChange = { logoInput = it },
                    singleLine = true,
                    label = { Text(if (ku) "لینکی لۆگۆ (دڵخوازە)" else "Logo link (optional)") },
                    placeholder = { Text("https://example.com/logo.png") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (ku) "کەتەگۆری" else "Category",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                CategoryChips(
                    cats = allCats,
                    selected = chosenCategory,
                    onSelect = { chosenCategory = it }
                )
                Button(
                    enabled = !busy && input.isNotBlank(),
                    onClick = {
                        busy = true
                        message = null
                        viewModel.addUserChannels(
                            input = input,
                            name = nameInput,
                            logo = logoInput,
                            category = chosenCategory,
                            onComplete = { n ->
                                busy = false
                                input = ""
                                nameInput = ""
                                logoInput = ""
                                message = if (ku) "$n کەناڵ زیادکرا" else "$n channel(s) added"
                            },
                            onError = { e ->
                                busy = false
                                message = e
                            }
                        )
                    }
                ) {
                    Text(
                        if (busy) (if (ku) "تکایە چاوەڕێبە..." else "Please wait...")
                        else (if (ku) "زیادکردنی کەناڵ" else "Add channel")
                    )
                }
                message?.let {
                    Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }

                Divider()

                // ---------- Categories ----------
                Text(
                    text = if (ku) "کەتەگۆرییەکانم" else "My categories",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCategory,
                        onValueChange = { newCategory = it },
                        singleLine = true,
                        placeholder = { Text(if (ku) "ناوی کەتەگۆری نوێ" else "New category name") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        enabled = newCategory.isNotBlank(),
                        onClick = {
                            val ok = viewModel.addUserCategory(newCategory)
                            message = if (ok) {
                                if (ku) "کەتەگۆری زیادکرا" else "Category added"
                            } else {
                                if (ku) "ناوەکە بەتاڵە یان پێشتر هەیە" else "Name is empty or already exists"
                            }
                            if (ok) newCategory = ""
                        }
                    ) { Text(if (ku) "زیادکردن" else "Add") }
                }
                if (userCats.isEmpty()) {
                    Text(
                        text = if (ku) "هێشتا کەتەگۆرییەکی خۆتت دروست نەکردووە" else "You have not created any category yet",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    userCats.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cat, modifier = Modifier.weight(1f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            IconButton(onClick = { viewModel.removeUserCategory(cat) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete category",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = if (ku) "سڕینەوەی کەتەگۆری، کەناڵەکانی ناسڕێتەوە (دەچنە My Channels)"
                        else "Deleting a category does not delete its channels (they move to My Channels)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Divider()

                // ---------- Channels ----------
                Text(
                    text = (if (ku) "کەناڵەکانم" else "My channels") + " (" + mine.size + ")",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                if (mine.isEmpty()) {
                    Text(
                        text = if (ku) "هێشتا هیچ کەناڵێکی خۆتت زیاد نەکردووە" else "You have not added any channel yet",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp)) {
                        itemsIndexed(mine) { index, ch ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        ch.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        ch.category,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                                IconButton(onClick = { editing = ch }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.moveUserChannel(ch.id, -1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.moveUserChannel(ch.id, 1) },
                                    enabled = index < mine.size - 1,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { viewModel.removeUserChannel(ch.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    )

    editing?.let { ch ->
        EditUserChannelDialog(
            channel = ch,
            cats = allCats,
            ku = ku,
            onSave = { n, l, c ->
                viewModel.updateUserChannel(ch.id, n, l, c)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun CategoryChips(cats: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(cats) { cat ->
            val isSel = cat == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = cat,
                    fontSize = 12.sp,
                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EditUserChannelDialog(
    channel: Channel,
    cats: List<String>,
    ku: Boolean,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(channel.name) }
    var logo by remember { mutableStateOf(if (channel.logoUrl.startsWith("http")) channel.logoUrl else "") }
    var cat by remember { mutableStateOf(channel.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { onSave(name, logo, cat) }) { Text(if (ku) "پاشەکەوتکردن" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (ku) "پاشگەزبوونەوە" else "Cancel") }
        },
        title = { Text(if (ku) "دەستکاریکردنی کەناڵ" else "Edit channel", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(if (ku) "ناو" else "Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = logo,
                    onValueChange = { logo = it },
                    singleLine = true,
                    label = { Text(if (ku) "لینکی لۆگۆ" else "Logo link") },
                    placeholder = { Text("https://example.com/logo.png") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(if (ku) "کەتەگۆری" else "Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                CategoryChips(cats = cats, selected = cat, onSelect = { cat = it })
            }
        }
    )
}
