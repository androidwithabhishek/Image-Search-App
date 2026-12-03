package com.example.imageapp.presentation.homeScreen


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems

import com.example.imageapp.presentation.components.ImageVerticalGrid
import com.example.imageapp.presentation.components.ZoomedImageCard
import com.example.imageapp.presentation.components.blurred.BlurredImageVerticalGrid
import com.example.imageapp.R
import com.example.imageapp.domain.model.DomainUnsplashImage
import com.example.imageapp.presentation.components.BlurredBackground
import com.example.imageapp.presentation.components.HideStatusBar
import com.example.imageapp.presentation.components.rememberBackgroundUrl
import com.example.imageapp.utils.SnackBarEvent
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.Flow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    snackBarHostState: SnackbarHostState,
    snackBarEvent: Flow<SnackBarEvent>,
    scrollBehavior: TopAppBarScrollBehavior,
    images: LazyPagingItems<DomainUnsplashImage>,
    favoriteImageIDs: List<String>,
    onImageClick: (String, imageUrl: String) -> Unit,
    toggleFavoriteStatus: (DomainUnsplashImage) -> Unit,
    onSearchClick: () -> Unit,
    onFABClick: () -> Unit,
) {

    var showImagePreview by remember { mutableStateOf(false) }
    var activeImage by remember { mutableStateOf<DomainUnsplashImage?>(null) }
    val gridState = rememberLazyStaggeredGridState()
    val backgroundUrl = rememberBackgroundUrl(images, gridState)
    val hazeState = rememberHazeState()

    LaunchedEffect(key1 = true) {
        snackBarEvent.collect { event ->
            snackBarHostState.showSnackbar(message = event.message, duration = event.duration)
        }
    }



    Box(modifier = Modifier.fillMaxSize()) {



        BlurredBackground(imageUrl = backgroundUrl)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HomeTopAppBar(
                topAppBarScrollBehavior = scrollBehavior,
                title = "Imagelary",
                onSearchClick = onSearchClick,
                hazeState = hazeState
            )

            // moves the grid up by `pull` and makes it taller by the same amount,
            // so there is no empty gap at the bottom
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        val pull = 8.dp.roundToPx()
                        val height = constraints.maxHeight + pull
                        val placeable = measurable.measure(
                            constraints.copy(minHeight = height, maxHeight = height)
                        )
                        layout(placeable.width, constraints.maxHeight) {
                            placeable.place(0, -pull)
                        }
                    }
            ) {
                ImageVerticalGrid(
                    modifier = Modifier.fillMaxSize(),
                    images = images,
                    onImageClick = onImageClick,
                    favoriteImageIDs = favoriteImageIDs,
                    onImageDragStart = { image ->
                        activeImage = image
                        showImagePreview = true
                    },
                    onImageDragEnd = { showImagePreview = false },
                    isFav = false,
                    onFavClick = { toggleFavoriteStatus(it) },
                    state = gridState
                )
            }
        }


        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 25.dp)
                .padding(24.dp),
            onClick = { onFABClick() },
            containerColor = Color.White.copy(alpha = 0.55f),
            contentColor = Color.White.copy(alpha = 0.55f),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 0.dp,
                pressedElevation = 2.dp
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.baseline_save_24),
                contentDescription = "Favorites",
                tint = Color.Black
            )
        }

        ZoomedImageCard(image = activeImage, isVisibility = showImagePreview)
    }
}