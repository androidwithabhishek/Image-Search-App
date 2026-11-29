package com.example.imageapp.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import com.example.imageapp.domain.model.DomainUnsplashImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull

private const val FADE_MILLIS = 1800
private const val SCRIM_ALPHA = 0.18f       // 0f = no dark layer
private const val TOP_SHADE_ALPHA = 0.30f   // 0f = no top shade

@Composable
fun rememberBackgroundUrl(
    images: LazyPagingItems<DomainUnsplashImage>,
    gridState: LazyStaggeredGridState,
    delayMillis: Long = 1000
): String? {
    var url by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(gridState, images) {
        snapshotFlow {
            val count = images.itemCount
            if (count == 0) null
            else images.peek(gridState.firstVisibleItemIndex.coerceIn(0, count - 1))?.imageUrlSmall
        }
            .filterNotNull()
            .distinctUntilChanged()
            .collectLatest { newUrl ->
                // collectLatest cancels this block if the user keeps scrolling
                if (url != null) delay(delayMillis)
                url = newUrl
            }
    }
    return url
}

@Composable
fun BlurredBackground(imageUrl: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val latestUrl by rememberUpdatedState(imageUrl)

    var bottomImage by remember { mutableStateOf<ImageBitmap?>(null) }
    var topImage by remember { mutableStateOf<ImageBitmap?>(null) }
    val topAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        snapshotFlow { latestUrl }
            .filterNotNull()
            .distinctUntilChanged()
            .conflate()   // while a fade is running, keep only the newest URL
            .collect { url ->
                // load fully before showing anything
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .size(200)   // small is enough for a blurred background
                    .build()
                val result = SingletonImageLoader.get(context).execute(request)
                val newImage = (result as? SuccessResult)
                    ?.image
                    ?.toBitmap()
                    ?.asImageBitmap()
                    ?: return@collect   // failed: keep the old image

                // fade the new image in over the old one
                topAlpha.snapTo(0f)
                topImage = newImage
                topAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(FADE_MILLIS, easing = FastOutSlowInEasing)
                )

                // new image becomes the base
                bottomImage = newImage
                topImage = null
            }
    }

    Box(
        modifier
            .fillMaxSize()
            // soft colors shown only until the first image arrives
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF8E9BB5), Color(0xFFB7A7B8), Color(0xFF9AAFAE))
                )
            )
    ) {
        bottomImage?.let { BlurredLayer(it) }

        topImage?.let { image ->
            BlurredLayer(image, alpha = { topAlpha.value })
        }

        // light layer so the cards stay readable
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM_ALPHA)))

        // soft shade behind the top app bar
        Box(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = TOP_SHADE_ALPHA), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun BlurredLayer(image: ImageBitmap, alpha: () -> Float = { 1f }) {
    Image(
        bitmap = image,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = 1.5f
                scaleY = 1.5f
                this.alpha = alpha()
            }
            .blur(100.dp)
    )
}