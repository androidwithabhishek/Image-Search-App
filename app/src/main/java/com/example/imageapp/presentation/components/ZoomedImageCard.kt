package com.example.imageapp.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.imageapp.domain.model.DomainUnsplashImage
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.placeholder
import com.google.accompanist.placeholder.shimmer
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun ZoomedImageCard(
    image: DomainUnsplashImage?,
    isVisibility: Boolean,
    hazeState: HazeState? = null   // optional: adds real blur behind the card
) {
    val context = LocalContext.current
    val cardShape = RoundedCornerShape(24.dp)

    val imageRequest = remember(image) {
        ImageRequest.Builder(context)
            .data(image?.imageUrlSmall)
            .crossfade(true)
            .build()
    }

    val photographerRequest = remember(image) {
        ImageRequest.Builder(context)
            .data(image?.photographerImageUrl?.substringBefore("?"))
            .crossfade(true)
            .build()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

        // dim layer behind the card
        AnimatedVisibility(
            visible = isVisibility,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        }

        AnimatedVisibility(
            visible = isVisibility,
            enter = scaleIn(initialScale = 0.9f) + fadeIn(),
            exit = scaleOut(targetScale = 0.9f) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(cardShape)
                    .then(
                        if (hazeState != null) {
                            Modifier.hazeEffect(state = hazeState) {
                                blurRadius = 40.dp
                                backgroundColor = Color.Transparent
                                tints = listOf(HazeTint(Color.Black.copy(alpha = 0.30f)))
                                noiseFactor = 0.05f
                            }
                        } else Modifier
                    )
                    .background(Color(0xFF1C1C1E).copy(alpha = 0.80f))
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.14f),
                            0.5f to Color.White.copy(alpha = 0.03f),
                            1f to Color.White.copy(alpha = 0.06f)
                        )
                    )
                    .border(
                        width = 0.6.dp,
                        brush = Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.30f),
                            0.5f to Color.White.copy(alpha = 0.04f),
                            1f to Color.White.copy(alpha = 0.16f)
                        ),
                        shape = cardShape
                    )
            ) {
                // photographer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        // placeholder: visible until the photo covers it,
                        // and stays if the photo fails or the URL is empty
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )

                        AsyncImage(
                            model = photographerRequest,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = image?.photographerName ?: "No Name",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // photo
                var isLoading by remember(image) { mutableStateOf(true) }

                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    onState = { isLoading = it is AsyncImagePainter.State.Loading },
                    modifier = Modifier
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                        .fillMaxWidth()
                        .then(if (isLoading) Modifier.height(260.dp) else Modifier)
                        .clip(RoundedCornerShape(16.dp))
                        .placeholder(
                            visible = isLoading,
                            highlight = PlaceholderHighlight.shimmer(
                                highlightColor = Color.White.copy(alpha = 0.6f)
                            ),
                            color = Color.Gray.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp)
                        )
                )
            }
        }
    }
}