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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class AdItem(
    val title: String,
    val subtitle: String,
    val url: String,
    val colorStart: Color,
    val colorEnd: Color
)

object AdsConfig {
    // true = خۆکار دەگۆڕێت، false = تەنها بە دەست (سواپ)
    const val AUTO_SCROLL = false
    const val AUTO_SCROLL_MS = 4000L

    // ===== لێرەدا لینکی ڕیکلامەکان بگۆڕە (پەیج، ویب، تێلێگرام، هتد) =====
    val ads = listOf(
        AdItem("ڕیکلامی یەکەم", "کلیک بکە بۆ کردنەوە", "https://t.me/+oLtpI7aX2BE2YmIy", Color(0xFF0EA5E9), Color(0xFF1E3A8A)),
        AdItem("ڕیکلامی دووەم", "پەیجی فەیسبووک", "https://www.facebook.com/YOUR_PAGE", Color(0xFF8B5CF6), Color(0xFF312E81)),
        AdItem("ڕیکلامی سێیەم", "ماڵپەڕەکەمان", "https://example.com", Color(0xFFF59E0B), Color(0xFF7C2D12))
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdsCarousel(modifier: Modifier = Modifier) {
    val ads = AdsConfig.ads
    if (ads.isEmpty()) return
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { ads.size })

    if (AdsConfig.AUTO_SCROLL) {
        LaunchedEffect(pagerState.currentPage) {
            delay(AdsConfig.AUTO_SCROLL_MS)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % ads.size)
        }
    }

    Column(modifier = modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val ad = ads[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(ad.colorStart, ad.colorEnd)))
                    .clickable {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(ad.url))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.8f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(ad.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(ad.subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.CenterEnd).size(26.dp)
                )
            }
        }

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
