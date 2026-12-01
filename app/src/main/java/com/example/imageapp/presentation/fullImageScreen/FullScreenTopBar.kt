package com.example.imageapp.presentation.fullImageScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.imageapp.R
import com.example.imageapp.domain.model.DomainUnsplashImage
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

// Change these two to resize the buttons
private val CircleSize = 42.dp
private val IconSize = 18.dp

@Composable
fun FullScreenTopBar(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    onBackButtonClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onDownloadClick: () -> Unit,
    image: DomainUnsplashImage?,
    hazeState: HazeState? = null,
) {
    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 4.dp),   // top gap
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                painter = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowBack),
                contentDescription = "Back",
                hazeState = hazeState,
                onClick = onBackButtonClick
            )

            Spacer(modifier = Modifier.width(20.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (image != null) {
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .glass(hazeState)
                            .clickable { onProfileClick(image.photographerProfileFileLink) }
                            .padding(start = 6.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = image.photographerImageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = image.photographerName,
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = image.photographerUsername,
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(30.dp))

            GlassIconButton(
                painter = painterResource(R.drawable.baseline_download_24),
                contentDescription = "Download",
                hazeState = hazeState,
                onClick = onDownloadClick
            )
        }
    }
}

@Composable
private fun GlassIconButton(
    painter: Painter,
    contentDescription: String,
    hazeState: HazeState?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(CircleSize)
            .glass(hazeState)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(IconSize)
        )
    }
}

private fun Modifier.glass(hazeState: HazeState?): Modifier {
    val shaped = clip(CircleShape)
    return if (hazeState == null) {
        shaped.background(Color.Black.copy(alpha = 0.35f))
    } else {
        shaped.hazeEffect(state = hazeState) {
            blurRadius = 20.dp
            backgroundColor = Color.Transparent
            tints = listOf(HazeTint(Color.Black.copy(alpha = 0.25f)))
            noiseFactor = 1f
        }
    }
}