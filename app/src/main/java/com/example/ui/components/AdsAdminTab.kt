package com.example.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AdEntry
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun deleteLocalAdFile(url: String) {
    if (url.startsWith("file://")) {
        try {
            val path = Uri.parse(url).path
            if (path != null) File(path).delete()
        } catch (e: Exception) {
        }
    }
}

private fun fixAdUrl(raw: String): String {
    val u = raw.trim()
    return if (u.isEmpty() || u.contains("://")) u else "https://$u"
}

@Composable
fun AdsAdminTab(
    ads: List<AdEntry>,
    onSave: (AdEntry) -> Unit,
    onDelete: (String) -> Unit
) {
    var editing by remember { mutableStateOf<AdEntry?>(null) }
    var editingIsNew by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<AdEntry?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Ad Cards (${ads.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(onClick = {
                editingIsNew = true
                editing = AdEntry(id = java.util.UUID.randomUUID().toString())
            }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Ad Card")
            }
        }

        if (ads.isEmpty()) {
            Text(
                "No ad cards yet. Tap \"Add Ad Card\" to create one.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ads, key = { it.id }) { ad ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(100.dp)
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF1E3A8A))))
                        ) {
                            if (ad.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = ad.imageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (ad.title.isBlank()) "(no title)" else ad.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (ad.url.isBlank()) "(no link)" else ad.url,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { editingIsNew = false; editing = ad },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = { deleting = ad },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    val toEdit = editing
    if (toEdit != null) {
        AdEditDialog(
            initial = toEdit,
            isNew = editingIsNew,
            onDismiss = { editing = null },
            onConfirm = { onSave(it); editing = null }
        )
    }

    val toDelete = deleting
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete this ad card?") },
            text = { Text(if (toDelete.title.isBlank()) toDelete.url else toDelete.title) },
            confirmButton = {
                Button(
                    onClick = { onDelete(toDelete.id); deleting = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdEditDialog(
    initial: AdEntry,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (AdEntry) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initial.title) }
    var subtitle by remember { mutableStateOf(initial.subtitle) }
    var url by remember { mutableStateOf(initial.url) }
    var image by remember { mutableStateOf(initial.imageUrl) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val path = withContext(Dispatchers.IO) {
                    try {
                        val dir = File(context.filesDir, "ads").apply { mkdirs() }
                        val f = File(dir, "ad_" + System.currentTimeMillis() + ".img")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            f.outputStream().use { out -> input.copyTo(out) }
                        }
                        if (f.exists() && f.length() > 0L) Uri.fromFile(f).toString() else null
                    } catch (e: Exception) {
                        null
                    }
                }
                if (path != null) {
                    if (image != initial.imageUrl) deleteLocalAdFile(image)
                    image = path
                } else {
                    Toast.makeText(context, "Could not load the image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun cancel() {
        if (image != initial.imageUrl) deleteLocalAdFile(image)
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = { cancel() },
        title = { Text(if (isNew) "Add Ad Card" else "Edit Ad Card") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF1E3A8A))))
                ) {
                    if (image.isNotBlank()) {
                        AsyncImage(
                            model = image,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            "No image",
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { picker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery")
                    }
                    if (image.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (image != initial.imageUrl) deleteLocalAdFile(image)
                                image = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Remove image") }
                    }
                }
                if (!image.startsWith("file://")) {
                    OutlinedTextField(
                        value = image,
                        onValueChange = { image = it },
                        label = { Text("Image link (or use Gallery)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        "Image picked from gallery",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Ad link (URL)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(AdEntry(initial.id, title.trim(), subtitle.trim(), fixAdUrl(url), image.trim()))
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = { cancel() }) { Text("Cancel") } }
    )
}
