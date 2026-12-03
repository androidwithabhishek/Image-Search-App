package com.example.imageapp.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.example.imageapp.domain.model.DomainUnsplashImage

@Composable
fun ImageVerticalGrid(
    modifier: Modifier = Modifier,
    images: LazyPagingItems<DomainUnsplashImage>,
    onImageClick: (imageId: String,imageUrl: String ) -> Unit,
    onImageDragStart: (DomainUnsplashImage?) -> Unit,
    onImageDragEnd: () -> Unit,
    onFavClick: (DomainUnsplashImage) -> Unit,
    isFav: Boolean = true,
    favoriteImageIDs: List<String>,
    state: LazyStaggeredGridState = rememberLazyStaggeredGridState()
) {
    // a set makes each "is favorite?" check instant
    val favoriteIdSet = remember(favoriteImageIDs) { favoriteImageIDs.toSet() }

    Box(modifier = modifier.fillMaxSize()) {
        LazyVerticalStaggeredGrid(
            modifier = Modifier,
            state = state,
            columns = StaggeredGridCells.Adaptive(120.dp),
            contentPadding = PaddingValues(10.dp),
            verticalItemSpacing = 10.dp,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                count = images.itemCount,
                key = images.itemKey { it.id }   // each item keeps its own state
            ) { index: Int ->

                val image = images[index]

                ImageCard(
                    image = image,
                    modifier = Modifier
                        .clickable {
                            image?.id?.let { imageId -> onImageClick(imageId, image.imageUrlRaw) }
                        }
                        // keyed by image, so long press never uses an old image
                        .pointerInput(image?.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { onImageDragStart(image) },
                                onDragCancel = { onImageDragEnd() },
                                onDragEnd = { onImageDragEnd() },
                                onDrag = { _, _ -> }
                            )
                        },
                    onFevClick = { image?.let { onFavClick(it) } },
                    isFav = image?.id in favoriteIdSet
                )
            }
        }
    }
}