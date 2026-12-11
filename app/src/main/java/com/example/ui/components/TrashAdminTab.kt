package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Channel

@Composable
fun TrashAdminTab(
    trash: List<Channel>,
    ku: Boolean,
    onRestore: (Channel) -> Unit,
    onRestoreAll: () -> Unit,
    onDeleteForever: (Channel) -> Unit,
    onEmptyTrash: () -> Unit
) {
    var confirmAll by remember { mutableStateOf(false) }
    var confirmOne by remember { mutableStateOf<Channel?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (ku) "کۆگای سڕاوەکان (${trash.size})" else "Trash (${trash.size})",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        if (trash.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = if (ku) "کۆگای سڕاوەکان بەتاڵە" else "Trash is empty",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRestoreAll, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Restore, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (ku) "گەڕاندنەوەی هەموو" else "Restore All", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { confirmAll = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.DeleteForever, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (ku) "All Delete (سڕینەوەی هەموو)" else "All Delete", fontSize = 12.sp)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(trash, key = { it.id }) { ch ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(ch.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${ch.category} | ${ch.language}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onRestore(ch) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Restore, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (ku) "گەڕاندنەوە" else "Restore", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { confirmOne = ch },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                                ) {
                                    Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Delete Channel", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmAll) {
        AlertDialog(
            onDismissRequest = { confirmAll = false },
            confirmButton = {
                Button(
                    onClick = { confirmAll = false; onEmptyTrash() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(if (ku) "هەمووی بسڕەوە" else "Delete all") }
            },
            dismissButton = { TextButton(onClick = { confirmAll = false }) { Text(if (ku) "پاشگەزبوونەوە" else "Cancel") } },
            title = { Text(if (ku) "کۆگای سڕاوەکان بەتاڵ بکەیتەوە؟" else "Empty the trash?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (ku) "هەموو ${trash.size} کەناڵەکە بۆ هەمیشە دەسڕێنەوە و ناگەڕێنرێنەوە."
                    else "All ${trash.size} channels will be permanently deleted and can't be restored."
                )
            }
        )
    }

    confirmOne?.let { ch ->
        AlertDialog(
            onDismissRequest = { confirmOne = null },
            confirmButton = {
                Button(
                    onClick = { onDeleteForever(ch); confirmOne = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete Channel") }
            },
            dismissButton = { TextButton(onClick = { confirmOne = null }) { Text(if (ku) "پاشگەزبوونەوە" else "Cancel") } },
            title = { Text(if (ku) "سڕینەوەی هەمیشەیی" else "Delete permanently", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (ku) "کەناڵی '${ch.name}' بۆ هەمیشە دەسڕێتەوە و ناگەڕێنرێتەوە."
                    else "Channel '${ch.name}' will be permanently deleted and can't be restored."
                )
            }
        )
    }
}
