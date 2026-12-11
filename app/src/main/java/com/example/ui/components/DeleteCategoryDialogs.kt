package com.example.ui.components
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Channel
import com.example.data.ChannelProvider

@Composable
fun DeleteCategoryDialogs(channels: List<Channel>, ku: Boolean, showPicker: Boolean, pending: String?, onPick: (String) -> Unit, onClosePicker: () -> Unit, onCancel: () -> Unit, onConfirm: (String) -> Unit, onDeleteAll: () -> Unit) {
    var confirmAll by remember { mutableStateOf(false) }
    val addedCount = channels.count { c -> ChannelProvider.channelsList.none { s -> s.id == c.id } }
    val cancel = if (ku) "پاشگەزبوونەوە" else "Cancel"
    if (showPicker) AlertDialog(
        onDismissRequest = onClosePicker,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onClosePicker) { Text(cancel) } },
        title = { Text(if (ku) "کەناڵەکانی کام کەتەگۆری بسڕدرێنەوە؟" else "Delete channels of which category?", fontSize = 16.sp) },
        text = {
            Column {
                LazyColumn(Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(channels.groupBy { it.category }.entries.toList()) { e ->
                        Card(Modifier.fillMaxWidth().clickable { onPick(e.key) }) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(e.key, fontWeight = FontWeight.Bold)
                                Text("${e.value.size}", color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { confirmAll = true },
                    enabled = channels.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.DeleteSweep, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text((if (ku) "سڕینەوەی هەمووی" else "All Delete") + " (${addedCount})", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
    if (confirmAll) AlertDialog(
        onDismissRequest = { confirmAll = false },
        confirmButton = { Button(onClick = { confirmAll = false; onDeleteAll() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (ku) "هەمووی بسڕەوە" else "Delete all") } },
        dismissButton = { TextButton(onClick = { confirmAll = false }) { Text(cancel) } },
        title = { Text(if (ku) "دڵنیایت؟" else "Are you sure?") },
        text = { Text(if (ku) "هەموو ${channels.size} کەناڵ لە هەموو کەتەگۆرییەکان بە یەکجاری دەسڕدرێنەوە." else "All ${channels.size} channels in every category will be permanently deleted.") }
    )
    if (pending != null) AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = { Button(onClick = { onConfirm(pending) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (ku) "هەمووی بسڕەوە" else "Delete all") } },
        dismissButton = { TextButton(onClick = onCancel) { Text(cancel) } },
        title = { Text(if (ku) "دڵنیایت؟" else "Are you sure?") },
        text = { Text(if (ku) "هەموو کەناڵەکانی «$pending» بە یەکجاری دەسڕدرێنەوە." else "All channels in «$pending» will be permanently deleted.") }
    )
}
