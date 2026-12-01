package com.example.imageapp.presentation.homeScreen

import android.R.attr.fontFamily
import android.R.attr.fontWeight
import android.R.attr.letterSpacing
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imageapp.presentation.components.font.Baltime
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopAppBar(
    modifier: Modifier = Modifier,
    topAppBarScrollBehavior: TopAppBarScrollBehavior,
    title: String,
    hazeState: HazeState,
    onSearchClick: () -> Unit
) {
    TopAppBar(
        modifier = modifier.padding(start = 6.dp, end = 12.dp, top = 0.dp, bottom = 0.dp).offset(y = -8.dp),
        scrollBehavior = topAppBarScrollBehavior,
        title = {
            Text(
                text = title,
                modifier.padding(start = 2.dp),
                fontFamily = Baltime,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (2).sp
            )
        },
        actions = {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)          // must come before hazeEffect
                    .hazeEffect(state = hazeState) {
                        blurRadius = 0.dp
                        backgroundColor = Color.Transparent
                        tints = listOf(HazeTint(Color.White.copy(alpha = 0.18f)))
                    }
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable { onSearchClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        )

    )
}