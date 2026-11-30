package com.example.imageapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.PhotoSizeSelectLarge
import androidx.compose.material.icons.outlined.PhotoSizeSelectSmall
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

private val SheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
private val CardShape = RoundedCornerShape(22.dp)
private val GlassFill = Color.White.copy(alpha = 0.12f)
private val GlassBorder = Color.White.copy(alpha = 0.18f)
private val SecondaryText = Color.White.copy(alpha = 0.70f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    isOpen: Boolean,
    onLabelClick: (ImageDownloadOption) -> Unit,
    option: List<ImageDownloadOption> = ImageDownloadOption.entries,
    backgroundImageUrl: Any? = null
) {
    if (!isOpen) return

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.40f),
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SheetShape)
                .background(Color(0xFF1C1C1E))
                .border(1.dp, GlassBorder, SheetShape)
        ) {
            // Blurred photo
            AsyncImage(
                model = backgroundImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .blur(50.dp)
            )

            // Dim layer so text stays readable
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.50f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 42.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.40f))
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassIcon(icon = Icons.Outlined.Download)

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = "Download Image",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Choose your preferred quality",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Options
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    option.forEach { item ->
                        DownloadOptionCard(
                            option = item,
                            onClick = { onLabelClick(item) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = null,
                        tint = SecondaryText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Image will be saved to your device",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
private fun DownloadOptionCard(
    option: ImageDownloadOption,
    onClick: () -> Unit
) {
    val icon = when (option) {
        ImageDownloadOption.SMALL -> Icons.Outlined.PhotoSizeSelectSmall
        ImageDownloadOption.MEDIUM -> Icons.Outlined.PhotoSizeSelectLarge
        ImageDownloadOption.ORIGINAL -> Icons.Outlined.HighQuality
    }

    val description = when (option) {
        ImageDownloadOption.SMALL -> "Quick download • Smaller file"
        ImageDownloadOption.MEDIUM -> "Balanced quality • Recommended"
        ImageDownloadOption.ORIGINAL -> "Maximum quality • Largest file"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(GlassFill)
            .border(1.dp, GlassBorder, CardShape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIcon(icon = icon)

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = SecondaryText
        )
    }
}

enum class ImageDownloadOption(val label: String) {
    SMALL(label = "Download Small Size"),
    MEDIUM(label = "Download Medium Size"),
    ORIGINAL(label = "Download Original Size"),
}