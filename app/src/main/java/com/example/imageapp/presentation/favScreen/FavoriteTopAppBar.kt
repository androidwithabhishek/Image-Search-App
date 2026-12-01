package com.example.imageapp.presentation.favScreen

import android.R.attr.fontWeight
import android.R.attr.letterSpacing
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imageapp.presentation.components.font.Baltime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteTopAppBar(
    modifier: Modifier = Modifier,
    topAppBarScrollBehavior: TopAppBarScrollBehavior,
    title: String,
    onSearchClick: () -> Unit,
) {
    TopAppBar(
        modifier = modifier,
        scrollBehavior = topAppBarScrollBehavior,

        title = {
            Text(
                text = title,
                modifier.padding(start = 8.dp),
                fontFamily = Baltime,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 35.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (2).sp
            )
        },


        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        )
    )
}

