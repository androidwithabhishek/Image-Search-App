package com.example.imageapp.presentation.fullImageScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.imageapp.R
import com.example.imageapp.domain.model.DomainUnsplashImage

@Composable
fun FullScreenTopBar(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    onBackButtonClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onDownloadClick: () -> Unit,
    image: DomainUnsplashImage?,
) {
    Box() {

        AnimatedVisibility(
            isVisible,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 35.dp)
            ) {
                IconButton(onClick = {
                    onBackButtonClick()
                }) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null, modifier = Modifier.padding(start = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.width(5.dp))
                AsyncImage(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape),
                    model = image?.photographerImageUrl,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(20.dp))


                Column(modifier = Modifier.clickable {
                    image?.let {
                        onProfileClick(it.photographerProfileFileLink)
                    }

                }) {

                    Text(
                        text = image?.photographerName ?: "",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = image?.photographerUsername ?: "",
                        style = MaterialTheme.typography.bodySmall
                    )

                }



                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = { onDownloadClick() }) {

                    Icon(
                        painter = painterResource(R.drawable.baseline_download_24),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground
                    )


                }
                Spacer(modifier = Modifier.width(20.dp))


            }


        }

    }
}