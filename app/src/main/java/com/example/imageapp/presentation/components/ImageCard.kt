package com.example.imageapp.presentation.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.imageapp.domain.model.DomainUnsplashImage
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.placeholder.shimmer

@Composable
fun ImageCard(
    modifier: Modifier = Modifier,
    image: DomainUnsplashImage?,
    onFevClick: () -> Unit,
    isFav: Boolean
) {
    val context = LocalContext.current

    // computed from the current image every time, and safe for 0 or missing sizes
    val width = image?.width ?: 0
    val height = image?.height ?: 0
    val aspectRatio = if (width > 0 && height > 0) width.toFloat() / height.toFloat() else 1f

    val imageRequest = remember(image?.id) {
        ImageRequest.Builder(context)
            .data(image?.imageUrlSmall)
            .crossfade(true)
            .build()
    }

    Card(
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .then(modifier)
    ) {
        Box {
            // keyed, so a reused slot starts fresh for a new image
            var isLoading by remember(image?.id) { mutableStateOf(true) }

            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                onState = { isLoading = it is AsyncImagePainter.State.Loading },
                modifier = Modifier
                    .fillMaxSize()
                    .placeholder(
                        visible = isLoading,
                        highlight = PlaceholderHighlight.shimmer(
                            highlightColor = Color.White.copy(alpha = 0.6f)
                        ),
                        color = Color.Gray.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentScale = ContentScale.Crop   // never stretches, even if a ratio is off
            )

            FavButton(
                isFav = isFav,
                onFavClick = onFevClick,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
fun FavButton(
    modifier: Modifier = Modifier,
    isFav: Boolean,
    onFavClick: () -> Unit
) {
    val transition = updateTransition(targetState = isFav, label = "favoriteTransition")

    val tint by transition.animateColor(label = "color") { isFavorite ->
        if (isFavorite) Color.Red else Color.Gray
    }
    val size by transition.animateDp(label = "size") { isFavorite ->
        if (isFavorite) 24.dp else 24.dp
    }

    IconButton(
        modifier = modifier,
        onClick = { onFavClick() }
    ) {
        Icon(
            imageVector = if (isFav) Icons.Outlined.FavoriteBorder else Icons.Default.FavoriteBorder,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size)
        )
    }
}