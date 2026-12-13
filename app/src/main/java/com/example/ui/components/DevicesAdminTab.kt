package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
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
import com.example.data.DeviceInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DevicesAdminTab(
    devices: List<DeviceInfo>,
    ku: Boolean,
    error: String? = null,
    onBlock: (DeviceInfo, Boolean) -> Unit,
    onDelete: (DeviceInfo) -> Unit
) {
    var confirmDelete by remember { mutableStateOf<DeviceInfo?>(null) }
    // refresh every 30 s so "Active / Offline" stays correct while the tab is open
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            kotlinx.coroutines.delay(30_000L)
            value = System.currentTimeMillis()
        }
    }
    val active = devices.count { !it.blocked && now - it.lastSeen < 20 * 60 * 1000L }
    val blocked = devices.count { it.blocked }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (ku) "ئامێرەکانی کۆدی 66780" else "Devices using code 66780",
            fontWeight = FontWeight.Bold, fontSize = 16.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatBox(devices.size.toString(), if (ku) "کۆی گشتی" else "Total", Modifier.weight(1f))
            StatBox(active.toString(), if (ku) "چالاک" else "Active", Modifier.weight(1f))
            StatBox(blocked.toString(), if (ku) "بلۆککراو" else "Blocked", Modifier.weight(1f))
        }

        if (error != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0x33FF0000))) {
                Text(
                    (if (ku) "کێشە لە خوێندنەوەی ئامێرەکان (Firestore rules?): " else "Could not read devices (check Firestore rules): ") + error,
                    modifier = Modifier.padding(10.dp), fontSize = 11.sp, color = Color(0xFFFF6B6B)
                )
            }
        }

        if (devices.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    if (ku) "هێشتا هیچ ئامێرێک تۆمار نەکراوە" else "No devices registered yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(devices, key = { it.id }) { d ->
                    val isActive = !d.blocked && now - d.lastSeen < 20 * 60 * 1000L
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.PhoneAndroid, null, Modifier.size(22.dp))
                                Text(d.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text(
                                    when {
                                        d.blocked -> if (ku) "بلۆککراو" else "Blocked"
                                        isActive -> if (ku) "چالاک" else "Active"
                                        else -> if (ku) "ناچالاک" else "Offline"
                                    },
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold,
                                    color = when {
                                        d.blocked -> Color.Red
                                        isActive -> Color(0xFF2E7D32)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Text(
                                "Android ${d.androidVersion}  |  v${d.appVersion}  |  ID ${d.id.takeLast(6)}",
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                (if (ku) "دوایین چالاکی: " else "Last seen: ") + formatTime(d.lastSeen) +
                                    (if (d.firstSeen > 0) "   |   " + (if (ku) "یەکەم جار: " else "First: ") + formatTime(d.firstSeen) else ""),
                                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onBlock(d, !d.blocked) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(if (d.blocked) Icons.Default.LockOpen else Icons.Default.Block, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (d.blocked) (if (ku) "لابردنی بلۆک" else "Unblock") else (if (ku) "بلۆک" else "Block"),
                                        fontSize = 12.sp
                                    )
                                }
                                OutlinedButton(
                                    onClick = { confirmDelete = d },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                                ) {
                                    Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (ku) "سڕینەوە" else "Remove", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    confirmDelete?.let { d ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            confirmButton = {
                Button(
                    onClick = { onDelete(d); confirmDelete = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(if (ku) "بسڕەوە" else "Remove") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(if (ku) "پاشگەزبوونەوە" else "Cancel") } },
            title = { Text(if (ku) "سڕینەوەی ئامێر" else "Remove device", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (ku) "تۆماری '${d.name}' دەسڕێتەوە. ئەگەر دووبارە بچێتە ژوورەوە، نوێ تۆمار دەکرێتەوە."
                    else "The record of '${d.name}' will be removed. If it logs in again it will be registered again."
                )
            }
        )
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatTime(t: Long): String =
    if (t <= 0L) "-" else SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(t))
