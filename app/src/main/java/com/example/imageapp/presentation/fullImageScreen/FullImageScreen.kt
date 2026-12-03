package com.example.imageapp.presentation.fullImageScreen

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.animateZoomBy
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.flowWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.imageapp.domain.model.DomainUnsplashImage
import com.example.imageapp.presentation.components.DownloadBottomSheet
import com.example.imageapp.presentation.components.HideStatusBar
import com.example.imageapp.presentation.components.ImageDownloadOption
import com.example.imageapp.utils.SnackBarEvent
import com.example.imageapp.utils.rememberWindowInsetsController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.max

private const val AUTO_HIDE_MILLIS = 3000L

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FullImageScreen(
    snackBarHostState: SnackbarHostState,
    snackBarEvent: Flow<SnackBarEvent>,
    imageClass: DomainUnsplashImage?,
    onBackClick: () -> Unit,
    onPhotographerNameClick: (String) -> Unit,
    onImageDownloadClick: (String, String?) -> Unit,
    imageUrl: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showBars by rememberSaveable { mutableStateOf(true) }
    val windowInsetsController = rememberWindowInsetsController()
    var isDownloadBottomSheetOpen by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val rawUrl = imageClass?.imageUrlRaw?:imageUrl
    val thumbnailUrl = imageClass?.imageUrlSmall?:imageUrl

    val imageRequest = remember(rawUrl) {
        ImageRequest.Builder(context)
            .data(rawUrl)
            .crossfade(false)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()
    }

    val thumbnailRequest = remember(thumbnailUrl) {
        ImageRequest.Builder(context)
            .data(thumbnailUrl)
            .crossfade(false)
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .build()
    }

    val painter = rememberAsyncImagePainter(model = imageRequest)
    val thumbnailPainter = rememberAsyncImagePainter(model = thumbnailRequest)
    val state by painter.state.collectAsState()
    val thumbnailState by thumbnailPainter.state.collectAsState()

    val isFullImageReady = state is AsyncImagePainter.State.Success
    val displayPainter = if (isFullImageReady) painter else thumbnailPainter

    HideStatusBar()

    // Auto hide after a few seconds
    LaunchedEffect(showBars, isDownloadBottomSheetOpen) {
        if (showBars && !isDownloadBottomSheetOpen) {
            delay(AUTO_HIDE_MILLIS)
            showBars = false
        }
    }

    // System bars follow the top bar (status bar stays hidden)
    LaunchedEffect(showBars) {
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        if (showBars) {
            windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
            windowInsetsController.show(WindowInsetsCompat.Type.navigationBars())
        } else {
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Restore the bars when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    val localLifecycleObserver = LocalLifecycleOwner.current


    LaunchedEffect(snackBarEvent) {
        snackBarEvent.flowWithLifecycle(localLifecycleObserver.lifecycle).collect() { event ->
            snackBarHostState.showSnackbar(
                message = event.message,
                duration = event.duration
            )
        }
    }

    BackHandler {
        onBackClick()
    }

    DownloadBottomSheet(
        backgroundImageUrl = thumbnailUrl,
        onDismissRequest = { isDownloadBottomSheetOpen = false },
        sheetState = sheetState,
        isOpen = isDownloadBottomSheetOpen,
        onLabelClick = { option ->
            scope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                if (!sheetState.isVisible) {
                    isDownloadBottomSheetOpen = false
                }
            }
            val url = when (option) {
                ImageDownloadOption.SMALL -> imageClass?.imageUrlSmall?:imageUrl
                ImageDownloadOption.MEDIUM -> imageClass?.imageUrlRegular?:imageUrl
                ImageDownloadOption.ORIGINAL -> imageClass?.imageUrlRaw?:imageUrl
            }
            url?.let {
                val fileName = imageClass?.description
                    ?.replace(Regex("[^A-Za-z0-9 _-]"), "")
                    ?.trim()
                    ?.take(30)
                    ?.ifBlank { null }
                    ?: "ImageApp_${System.currentTimeMillis()}"

                onImageDownloadClick(it.toString(), fileName)
                Toast.makeText(context, "Downloading Started", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            var scale by remember { mutableFloatStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            val isImageZoomed by remember { derivedStateOf { scale != 1f } }
            val transformState = rememberTransformableState { zoomChange, offsetChange, _ ->
                scale = max(scale * zoomChange, 1f)
                val maxX = (constraints.maxWidth * (scale - 1)) / 2
                val maxY = (constraints.maxHeight * (scale - 1)) / 2
                offset = Offset(
                    x = (offset.x + offsetChange.x).coerceIn(-maxX, maxX),
                    y = (offset.y + offsetChange.y).coerceIn(-maxY, maxY)
                )
            }

            // Blurred background
            Image(
                painter = displayPainter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(200.dp)
            )

            // Main zoomable image
            Image(
                painter = displayPainter,
                contentDescription = "Full Image",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .transformable(transformState)
                    .combinedClickable(
                        onDoubleClick = {
                            if (isImageZoomed) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scope.launch { transformState.animateZoomBy(zoomFactor = 3f) }
                            }
                        },
                        onClick = { showBars = !showBars },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )

            if (!isFullImageReady && thumbnailState is AsyncImagePainter.State.Loading) {
                CircularProgressIndicator()
            }
        }

        // Top bar: change top = 20.dp to move it up or down
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 20.dp)
        ) {
            FullScreenTopBar(
                modifier = Modifier.fillMaxWidth(),
                image = imageClass,
                isVisible = showBars,
                onBackButtonClick = onBackClick,
                onProfileClick = onPhotographerNameClick,
                onDownloadClick = { isDownloadBottomSheetOpen = true }
            )
        }
    }
}