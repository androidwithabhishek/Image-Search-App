package com.example.imageapp.presentation.searchScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.paging.compose.LazyPagingItems
import com.example.imageapp.domain.model.DomainUnsplashImage
import com.example.imageapp.presentation.components.BlurredBackground
import com.example.imageapp.presentation.components.ImageVerticalGrid
import com.example.imageapp.presentation.components.ZoomedImageCard
import com.example.imageapp.utils.SnackBarEvent
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    snackBarHostState: SnackbarHostState,
    navHostController: NavHostController,
    snackBarEvent: Flow<SnackBarEvent>,
    scrollBehavior: TopAppBarScrollBehavior,
    images: LazyPagingItems<DomainUnsplashImage>,
    favoriteImageIDs: List<String>,
    onBackClick: () -> Unit = { navHostController.navigateUp() },
    onSearch: (String) -> Unit,
    onImageClick: (String, String) -> Unit,
    toggleFavoriteStatus: (DomainUnsplashImage) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val hazeState = rememberHazeState()

    // image preview on long press
    var showImagePreview by remember { mutableStateOf(false) }
    var activeImage by remember { mutableStateOf<DomainUnsplashImage?>(null) }

    var query by rememberSaveable { mutableStateOf("") }
    var isSuggestionVisible by remember { mutableStateOf(false) }

    // scrolling search section
    var headerHeight by remember { mutableIntStateOf(0) }
    var headerOffset by remember { mutableFloatStateOf(0f) }

    val headerScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val old = headerOffset
                headerOffset = (old + available.y).coerceIn(-headerHeight.toFloat(), 0f)
                return Offset(0f, headerOffset - old)
            }
        }
    }

    // background follows the first search result
    val backgroundUrl = if (images.itemCount > 0) images.peek(0)?.imageUrlSmall else null

    fun search(text: String) {
        if (text.isBlank()) return
        query = text
        headerOffset = 0f
        keyboardController?.hide()
        focusManager.clearFocus()
        onSearch(text)
    }

    LaunchedEffect(Unit) {
        snackBarEvent.collect { event ->
            snackBarHostState.showSnackbar(message = event.message, duration = event.duration)
        }
    }

    // open the keyboard only when there is nothing searched yet
    LaunchedEffect(Unit) {
        if (query.isEmpty()) {
            delay(300)
            focusRequester.requestFocus()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        BlurredBackground(
            imageUrl = backgroundUrl,
            modifier = Modifier.hazeSource(hazeState)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .nestedScroll(headerScroll)
        ) {
            // search section: moves up and down with scrolling
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        headerHeight = placeable.height
                        val offset = headerOffset.roundToInt()
                        val visibleHeight = (placeable.height + offset).coerceAtLeast(0)
                        layout(placeable.width, visibleHeight) {
                            placeable.place(0, offset)
                        }
                    }
            ) {
                // search bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .height(48.dp)
                        .glass(hazeState)
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f)
                    )

                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        cursorBrush = SolidColor(Color.White),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { search(query) }),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged {
                                isSuggestionVisible = it.isFocused
                                if (it.isFocused) headerOffset = 0f
                            },
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "Search",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 16.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    IconButton(
                        onClick = {
                            if (query.isNotEmpty()) {
                                query = ""
                                focusRequester.requestFocus()
                            } else {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                onBackClick()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // suggestion chips
                AnimatedVisibility(visible = isSuggestionVisible) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(searchKeywords) { keyword ->
                            Box(
                                modifier = Modifier
                                    .glass(hazeState)
                                    .clickable { search(keyword) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(text = keyword, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // results
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                ImageVerticalGrid(
                    images = images,
                    onImageClick = onImageClick,
                    favoriteImageIDs = favoriteImageIDs,
                    onImageDragStart = { image ->
                        activeImage = image
                        showImagePreview = true
                    },
                    onImageDragEnd = { showImagePreview = false },
                    onFavClick = { toggleFavoriteStatus(it) },
                    isFav = false,
                )
            }
        }

        ZoomedImageCard(image = activeImage, isVisibility = showImagePreview)
    }
}

// minimal glass: blur and a soft tint, no border or shine
private fun Modifier.glass(hazeState: HazeState): Modifier = this
    .clip(CircleShape)
    .hazeEffect(state = hazeState) {
        blurRadius = 20.dp
        backgroundColor = Color.Transparent
        tints = listOf(HazeTint(Color.White.copy(alpha = 0.14f)))
        noiseFactor = 0f
    }

val searchKeywords: List<String> = listOf(
    "Landscape", "Portrait", "Nature", "Architecture", "Travel",
    "Food", "Animals", "Abstract", "Technology", "Fashion",
    "Sports", "Fitness", "Music", "Art", "City",
    "Culture", "Vintage", "Wellness", "Education", "Business"
)