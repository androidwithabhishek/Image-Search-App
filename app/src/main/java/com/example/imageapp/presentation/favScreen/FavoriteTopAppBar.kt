package com.example.imageapp.presentation.favScreen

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
import androidx.compose.ui.unit.sp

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
            val words = title.trim().split(" ")

            Text(
                text = buildAnnotatedString {

                    words.forEachIndexed { index, word ->

                        withStyle(
                            style = SpanStyle(
                                color = Color.White.copy(
                                    alpha = 0.8f
                                ),
                            )
                        ) {
                            append(word)
                        }

                        if (index < words.lastIndex) {
                            append(" ")
                        }
                    }
                },
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
        },

//        actions = {
//
//            Box(
//                modifier = Modifier
//                    .padding(end = 12.dp)
//                    .size(44.dp)
//                    .clip(CircleShape)
//                    .background(
//                        MaterialTheme.colorScheme.surface.copy(
//                            alpha = 0.65f
//                        )
//                    )
//                    .border(
//                        width = 1.dp,
//                        color = MaterialTheme.colorScheme.onSurface.copy(
//                            alpha = 0.08f
//                        ),
//                        shape = CircleShape
//                    )
//                    .clickable {
//                        onSearchClick()
//                    },
//                contentAlignment = Alignment.Center
//            ) {
//
//                Icon(
//                    imageVector = Icons.Default.Search,
//                    contentDescription = "Search",
//                    tint = MaterialTheme.colorScheme.onSurface,
//                    modifier = Modifier.size(22.dp)
//                )
//            }
//        },

        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        )
    )
}

