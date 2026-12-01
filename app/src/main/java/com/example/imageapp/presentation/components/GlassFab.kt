package com.example.imageapp.presentation.homeScreen

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.imageapp.R
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun GlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(20.dp)   // boxy: lower = sharper, higher = rounder

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "fabPress"
    )

    Box(
        modifier = modifier
            .size(62.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            // 1. blur of what's behind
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
            // 2. dense fill: raise toward 0.9f for even more solid
            .background(Color(0xFF1C1C1E).copy(alpha = 0.75f))
            // 3. soft shine
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.18f),
                    0.6f to Color.White.copy(alpha = 0.04f),
                    1f to Color.White.copy(alpha = 0.08f)
                )
            )
            // 4. very thin rim
            .border(
                width = 0.6.dp,
                brush = Brush.linearGradient(
                    0f to Color.White.copy(alpha = 0.35f),
                    0.5f to Color.White.copy(alpha = 0.05f),
                    1f to Color.White.copy(alpha = 0.18f)
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.baseline_save_24),
            contentDescription = "Favorites",
            tint = Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}