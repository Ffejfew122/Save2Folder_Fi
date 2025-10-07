package com.ZouhairZApps.Save2Folder.composables

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.ZouhairZApps.Save2Folder.ui.theme.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ZouhairZApps.Save2Folder.R
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors

@Composable
fun PhotoEditGrid(
    photos: List<Uri>,
    selectedPhotos: Set<Uri>,
    isLoading: Boolean,
    hasMore: Boolean,
    isSelectModeActive: Boolean = false, // NEW parameter
    onPhotoClick: (Uri) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()

    // Load more trigger
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo }
            .collect { layoutInfo ->
                val totalItems = layoutInfo.totalItemsCount
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

                if (totalItems > 0 && lastVisibleIndex >= totalItems - 9 && hasMore && !isLoading) {
                    onLoadMore()
                }
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(photos) { photoUri ->
            SelectablePhotoThumbnail(
                uri = photoUri,
                isSelected = selectedPhotos.contains(photoUri),
                isSelectModeActive = isSelectModeActive, // NEW parameter
                onPhotoClick = { onPhotoClick(photoUri) },
                modifier = Modifier.aspectRatio(1f)
            )
        }

        // Loading indicator
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .background(ThemeColors.NeutralGray.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(16.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectablePhotoThumbnail(
    uri: Uri,
    isSelected: Boolean,
    isSelectModeActive: Boolean = false, // NEW parameter
    onPhotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier.clickable { onPhotoClick() }
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(uri)
                .size(200, 200)
                .build(),
            contentDescription = stringResource(R.string.cd_photo_thumbnail),
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .then(
                    // Only show selection border when in select mode and selected
                    if (isSelectModeActive && isSelected) {
                        Modifier.border(
                            3.dp,
                            MaterialTheme.colors.primary,
                            RoundedCornerShape(8.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .background(ThemeColors.NeutralGray.copy(alpha = 0.1f)),
            contentScale = ContentScale.Crop
        )

        // Selection overlay - only visible in select mode
        if (isSelectModeActive && isSelected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colors.primary.copy(alpha = 0.3f),
                        RoundedCornerShape(8.dp)
                    )
            )

            // Check mark
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.selected),
                tint = ThemeColors.PureWhite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(
                        MaterialTheme.colors.primary,
                        RoundedCornerShape(50)
                    )
                    .padding(2.dp)
            )
        }
    }
}

