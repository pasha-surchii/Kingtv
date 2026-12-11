package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AdEntry

private val adPalette = listOf(
    Color(0xFF0EA5E9) to Color(0xFF1E3A8A),
    Color(0xFF8B5CF6) to Color(0xFF312E81),
    Color(0xFFF59E0B) to Color(0xFF7C2D12)
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdsBanner(ads: List<AdEntry>, modifier: Modifier = Modifier) {
    if (ads.isEmpty()) return
    val context = LocalContext.current
    val currentAds by rememberUpdatedState(ads)
    val pagerState = rememberPagerState(pageCount = { currentAds.size })

    Column(modifier = modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val ad = currentAds.getOrNull(page)
            if (ad != null) {
                val (c1, c2) = adPalette[page % adPalette.size]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (ad.imageUrl.isNotBlank()) Modifier.aspectRatio(16f / 9f) else Modifier.height(110.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(c1, c2)))
                        .clickable(enabled = ad.url.isNotBlank()) {
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(ad.url))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (e: Exception) {
                                Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
                            }
                        }
                ) {
                    if (ad.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = ad.imageUrl,
                            contentDescription = ad.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (ad.title.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(ad.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxWidth(0.8f)
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(ad.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            if (ad.subtitle.isNotBlank()) {
                                Text(ad.subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                            }
                        }
                        if (ad.url.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).size(26.dp)
                            )
                        }
                    }
                }
            }
        }

        if (ads.size > 1) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(ads.size) { i ->
                    val active = pagerState.currentPage == i
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF22E5F5) else Color(0xFF4A5568))
                    )
                }
            }
        }
    }
}
