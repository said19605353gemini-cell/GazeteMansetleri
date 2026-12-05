package com.gazetemansetleri.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.gazetemansetleri.app.data.Newspaper
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun HeadlineViewerScreen(
    newspapers: List<Newspaper>,
    initialIndex: Int,
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onResolveDetailFallback: suspend (String) -> String?,
    onBack: () -> Unit
) {
    if (newspapers.isEmpty()) {
        onBack()
        return
    }

    val safeInitial = initialIndex.coerceIn(0, newspapers.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial) { newspapers.size }
    val stripState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showChrome by remember { mutableStateOf(true) }
    var isCurrentPageZoomed by remember { mutableStateOf(false) }
    var resetZoomSignal by remember { mutableIntStateOf(0) }
    var reloadSignal by remember { mutableIntStateOf(0) }

    val currentNewspaper = newspapers[pagerState.currentPage]
    val isFavorite = currentNewspaper.id in favoriteIds

    LaunchedEffect(pagerState.currentPage) {
        isCurrentPageZoomed = false
        stripState.animateScrollToItem(
            index = (pagerState.currentPage - 1).coerceAtLeast(0)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D12))
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !isCurrentPageZoomed,
            key = { index -> newspapers[index].id },
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val paper = newspapers[page]
            val isActivePage = page == pagerState.currentPage
            ZoomableHeadlinePage(
                newspaper = paper,
                resetZoomSignal = if (isActivePage) resetZoomSignal else 0,
                reloadSignal = if (isActivePage) reloadSignal else 0,
                onResolveDetailFallback = onResolveDetailFallback,
                onTap = { showChrome = !showChrome },
                onZoomChanged = { zoomed ->
                    if (isActivePage) {
                        isCurrentPageZoomed = zoomed
                    }
                }
            )
        }

        // Top Bar Overlay
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.82f),
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentNewspaper.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = buildList {
                        if (currentNewspaper.dateLabel.isNotBlank()) add(currentNewspaper.dateLabel)
                        add("${pagerState.currentPage + 1} / ${newspapers.size}")
                    }.joinToString(" • ")
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp
                    )
                }

                if (isCurrentPageZoomed) {
                    IconButton(onClick = { resetZoomSignal++ }) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomOutMap,
                            contentDescription = "Yakınlaştırmayı Sıfırla",
                            tint = Color.White
                        )
                    }
                }

                IconButton(onClick = { onToggleFavorite(currentNewspaper.id) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Favori",
                        tint = if (isFavorite) Color(0xFFFFD54F) else Color.White
                    )
                }

                IconButton(onClick = { reloadSignal++ }) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Yenile",
                        tint = Color.White
                    )
                }
            }
        }

        // Bottom Quick Newspaper Switcher Buttons
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.90f)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(top = 14.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        enabled = pagerState.currentPage > 0,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Önceki Gazete",
                            tint = if (pagerState.currentPage > 0) Color.White else Color.White.copy(alpha = 0.3f)
                        )
                    }

                    LazyRow(
                        state = stripState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(newspapers, key = { _, item -> item.id }) { idx, paper ->
                            val selected = idx == pagerState.currentPage
                            val accent = Color(paper.brandColorHex)
                            Surface(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(idx)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) accent else Color.White.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = paper.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        enabled = pagerState.currentPage < newspapers.lastIndex,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    (pagerState.currentPage + 1).coerceAtMost(newspapers.lastIndex)
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Sonraki Gazete",
                            tint = if (pagerState.currentPage < newspapers.lastIndex) Color.White else Color.White.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomableHeadlinePage(
    newspaper: Newspaper,
    resetZoomSignal: Int,
    reloadSignal: Int,
    onResolveDetailFallback: suspend (String) -> String?,
    onTap: () -> Unit,
    onZoomChanged: (Boolean) -> Unit
) {
    var scale by remember(newspaper.id) { mutableFloatStateOf(1f) }
    var offset by remember(newspaper.id) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    // 3-tier resilient URL state: fullImageUrl -> fallbackImageUrl -> og:image from detail page
    var currentUrl by remember(newspaper.id, reloadSignal) { mutableStateOf(newspaper.fullImageUrl) }
    var triedFallback by remember(newspaper.id, reloadSignal) { mutableStateOf(false) }
    var triedOgDetail by remember(newspaper.id, reloadSignal) { mutableStateOf(false) }
    var retryTick by remember(newspaper.id, reloadSignal) { mutableIntStateOf(0) }

    LaunchedEffect(resetZoomSignal) {
        if (resetZoomSignal > 0) {
            scale = 1f
            offset = Offset.Zero
            onZoomChanged(false)
        }
    }

    fun clampOffset(candidate: Offset, currentScale: Float): Offset {
        if (currentScale <= 1.01f || containerSize.width == 0 || containerSize.height == 0) {
            return Offset.Zero
        }
        val maxX = (containerSize.width * (currentScale - 1f)) / 2f
        val maxY = (containerSize.height * (currentScale - 1f)) / 2f
        return Offset(
            x = candidate.x.coerceIn(-maxX, maxX),
            y = candidate.y.coerceIn(-maxY, maxY)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(newspaper.id) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { tapOffset ->
                        if (scale > 1.15f) {
                            scale = 1f
                            offset = Offset.Zero
                            onZoomChanged(false)
                        } else {
                            val newScale = 2.6f
                            val centerX = containerSize.width / 2f
                            val centerY = containerSize.height / 2f
                            val shift = Offset(
                                x = (centerX - tapOffset.x) * (newScale - 1f) * 0.6f,
                                y = (centerY - tapOffset.y) * (newScale - 1f) * 0.6f
                            )
                            scale = newScale
                            offset = clampOffset(shift, newScale)
                            onZoomChanged(true)
                        }
                    }
                )
            }
            .pointerInput(newspaper.id) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()

                        val isPinching = pressedCount >= 2 || abs(zoomChange - 1f) > 0.005f
                        val isZoomedPan = scale > 1.02f

                        if (isPinching || isZoomedPan) {
                            val nextScale = (scale * zoomChange).coerceIn(1f, 5f)
                            val centroid = event.calculateCentroid(useCurrent = true)
                            val zoomPanAdjust = if (zoomChange != 1f && containerSize.width > 0) {
                                val cx = containerSize.width / 2f
                                val cy = containerSize.height / 2f
                                Offset(
                                    x = (cx - centroid.x) * (nextScale / scale - 1f),
                                    y = (cy - centroid.y) * (nextScale / scale - 1f)
                                )
                            } else {
                                Offset.Zero
                            }

                            scale = nextScale
                            offset = if (nextScale <= 1.02f) {
                                Offset.Zero
                            } else {
                                clampOffset(offset + panChange + zoomPanAdjust, nextScale)
                            }
                            onZoomChanged(nextScale > 1.02f)
                            event.changes.forEach { change ->
                                if (change.pressed) {
                                    change.consume()
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val context = LocalContext.current
        val cachePolicy = if (reloadSignal > 0) CachePolicy.WRITE_ONLY else CachePolicy.ENABLED
        val request = remember(currentUrl, retryTick, reloadSignal) {
            ImageRequest.Builder(context)
                .data(currentUrl)
                .diskCachePolicy(cachePolicy)
                .memoryCachePolicy(cachePolicy)
                .crossfade(true)
                .build()
        }

        SubcomposeAsyncImage(
            model = request,
            contentDescription = "${newspaper.name} birinci sayfa manşeti",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${newspaper.name} manşeti yükleniyor...",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp
                        )
                    }
                }
            },
            error = {
                LaunchedEffect(currentUrl, triedFallback, triedOgDetail) {
                    if (!triedFallback) {
                        triedFallback = true
                        if (newspaper.fallbackImageUrl.isNotBlank() && newspaper.fallbackImageUrl != currentUrl) {
                            currentUrl = newspaper.fallbackImageUrl
                            return@LaunchedEffect
                        }
                    }
                    if (!triedOgDetail) {
                        triedOgDetail = true
                        if (newspaper.detailPageUrl.contains("gazeteoku.com")) {
                            val og = onResolveDetailFallback(newspaper.detailPageUrl)
                            if (!og.isNullOrBlank() && og != currentUrl) {
                                currentUrl = og
                                return@LaunchedEffect
                            }
                        }
                    }
                }

                if (triedFallback && triedOgDetail) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${newspaper.name} manşet görseli yüklenemedi.",
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    triedFallback = false
                                    triedOgDetail = false
                                    currentUrl = newspaper.fullImageUrl
                                    retryTick++
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(newspaper.brandColorHex)
                                )
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tekrar Dene")
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
        )
    }
}
