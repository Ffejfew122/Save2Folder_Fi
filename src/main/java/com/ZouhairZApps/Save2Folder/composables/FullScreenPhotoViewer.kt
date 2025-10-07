package com.ZouhairZApps.Save2Folder.composables

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import com.ZouhairZApps.Save2Folder.ui.theme.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ZouhairZApps.Save2Folder.preview.PhotoEditState
import com.ZouhairZApps.Save2Folder.R
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullScreenPhotoViewer(
    photos: List<Uri>,
    initialIndex: Int,
    editState: PhotoEditState,
    onClose: () -> Unit,
    onToggleSelectMode: () -> Unit,
    iconRes: Int,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { photos.size }
    )

    var showControls by remember { mutableStateOf(true) }
    var swipeCountWithoutTrash by remember { mutableStateOf(0) }
    var lastPageIndex by remember { mutableStateOf(initialIndex) }

    LaunchedEffect(pagerState.currentPage) {
        if (editState.isEditMode && !editState.isSelectModeActive && pagerState.currentPage != lastPageIndex) {
            swipeCountWithoutTrash++
            if (swipeCountWithoutTrash >= 2) {
                showControls = false
                swipeCountWithoutTrash = 0
            }
        }
        lastPageIndex = pagerState.currentPage
    }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(0)),
        exit = fadeOut(animationSpec = tween(0)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ThemeColors.Transparent)
                .pointerInput(Unit) {
                    detectTapGestures { showControls = !showControls }
                }
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val photoUri = photos[page]
                val context = LocalContext.current
                val isSelected = editState.selectedPhotos.contains(photoUri)

                // Zoom state for each photo
                var scale by remember { mutableStateOf(1f) }
                var offsetX by remember { mutableStateOf(0f) }
                var offsetY by remember { mutableStateOf(0f) }
                var containerSize by remember { mutableStateOf(IntSize.Zero) }

                // Reset zoom when page changes
                LaunchedEffect(page) {
                    scale = 1f
                    offsetX = 0f
                    offsetY = 0f
                }

                val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
                    val newScale = (scale * zoomChange).coerceIn(0.5f, 5f)

                    if (newScale > 1f && containerSize != IntSize.Zero) {
                        scale = newScale

                        // Calculate maximum allowed offset to stay within image bounds
                        val scaledWidth = containerSize.width * scale
                        val scaledHeight = containerSize.height * scale
                        val maxOffsetX = (scaledWidth - containerSize.width) / 2f
                        val maxOffsetY = (scaledHeight - containerSize.height) / 2f

                        // Apply pan with bounds checking
                        offsetX = (offsetX + panChange.x).coerceIn(-maxOffsetX, maxOffsetX)
                        offsetY = (offsetY + panChange.y).coerceIn(-maxOffsetY, maxOffsetY)
                    } else {
                        // Reset to normal when zooming out
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(photoUri).build(),
                        contentDescription = stringResource(R.string.cd_full_screen_photo),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .onSizeChanged { size ->
                                containerSize = size
                            }
                            .transformable(
                                state = transformableState,
                                canPan = { scale > 1f } // Only allow panning when zoomed
                            )
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY,
                                clip = true // This constrains zoom to image boundaries
                            ),
                        contentScale = ContentScale.Crop
                    )

                    if (editState.isSelectModeActive && isSelected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colors.primary.copy(alpha = 0.3f))
                        )
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.selected),
                            tint = ThemeColors.PureWhite,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .background(MaterialTheme.colors.primary, CircleShape)
                                .padding(8.dp)
                                .size(24.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(animationSpec = tween(200)),
                exit = fadeOut(animationSpec = tween(200)),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .background(ThemeColors.PureBlack.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                ) {
                    //  icon + counter
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = ThemeColors.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = stringResource(R.string.photo_index, pagerState.currentPage + 1, photos.size),
                            color = ThemeColors.PureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // X button on the right
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                        .background(ThemeColors.PureWhite.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = ThemeColors.PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}