package com.ZouhairZApps.Save2Folder.composables

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ZouhairZApps.Save2Folder.preview.PhotoPreviewState
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.ZouhairZApps.Save2Folder.preview.PhotoEditState
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import com.ZouhairZApps.Save2Folder.R
import com.ZouhairZApps.Save2Folder.ui.theme.AccentGreen
import com.ZouhairZApps.Save2Folder.ui.theme.AccentPurple
import com.ZouhairZApps.Save2Folder.ui.theme.BorderLight
import com.ZouhairZApps.Save2Folder.ui.theme.BorderSubtle
import com.ZouhairZApps.Save2Folder.ui.theme.DangerRed
import com.ZouhairZApps.Save2Folder.ui.theme.NeutralGray
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripCancelChipBackground
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripCancelChipText
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripHeaderBackground
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripIcon
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripIconBackground
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripInactiveIcon
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripLoadingIndicator
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripSubtitleText
import com.ZouhairZApps.Save2Folder.ui.theme.PhotoPreviewStripTitleText
import com.ZouhairZApps.Save2Folder.ui.theme.PureWhite
import com.ZouhairZApps.Save2Folder.ui.theme.SurfaceBackground
import com.ZouhairZApps.Save2Folder.ui.theme.TextDisabled
import com.ZouhairZApps.Save2Folder.ui.theme.TextSecondary
import com.ZouhairZApps.Save2Folder.ui.theme.TextTertiary
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors



@Composable
fun PhotoPreviewStrip(
    state: PhotoPreviewState,
    editState: PhotoEditState,
    currentFolderUri: Uri?,
    onToggleExpansion: (Uri) -> Unit,
    onRefresh: (Uri) -> Unit,
    onLoadMore: () -> Unit,
    onReSelectFolder: () -> Unit,
    onToggleEditMode: (Uri?) -> Unit,
    onTogglePhotoSelection: (Uri) -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: (Uri) -> Unit,
    getFolderIcon: (Uri) -> Int,
    onPhotoTap: (Int) -> Unit = {},
    onExitFullScreen: () -> Unit = {},
    onToggleSelectMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // State for delete confirmation dialog - separate states for full-screen and edit mode


    val onPhotoTapWithRefresh: (Int) -> Unit = { idx ->

        onPhotoTap(idx)
    }

    if (state.isFullScreenMode) {
        val iconRes = currentFolderUri?.let { getFolderIcon(it) } ?: R.drawable.ic_folder
        FullScreenPhotoViewer(
            photos = state.thumbnails,
            initialIndex = state.currentPhotoIndex,
            editState = editState,
            onClose = onExitFullScreen,
            onToggleSelectMode = onToggleSelectMode,
            iconRes = iconRes,
            modifier = Modifier.fillMaxSize()
        )


    }

    // Material 3 styled elevated card with enhanced design
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 12.dp), // More generous padding like FolderHistoryBox
        shape = RoundedCornerShape(24.dp), // Matching FolderHistoryBox's 28dp for consistency
        backgroundColor = Color.White,
        elevation = when {
            editState.isEditMode -> 16.dp // Higher elevation in edit mode for emphasis
            state.isExpanded -> 20.dp // Match FolderHistoryBox normal state
            else -> 12.dp // Collapsed state gets medium elevation
        },
        border = if (editState.isEditMode) {
            BorderStroke(2.dp, Color.DarkGray.copy(alpha = 0.3f)) // Edit mode accent border
        } else {
            BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.6f)) // Subtle border with transparency
        }
    ) {
        Column {
            // Enhanced header with gradient background
            PhotoPreviewHeader(
                isExpanded = state.isExpanded,
                isEditMode = editState.isEditMode,
                isSelectModeActive = editState.isSelectModeActive,
                thumbnailCount = state.totalCountInFolder,
                selectedCount = editState.selectedPhotos.size,
                isLoading = state.isLoading,
                isDeleting = editState.isDeleting,
                currentFolderUri = currentFolderUri,
                onToggleExpansion = onToggleExpansion,
                onRefresh = onRefresh,
                onToggleEditMode = onToggleEditMode,
                onToggleSelectMode = onToggleSelectMode,
                onClearSelection = onClearSelection,
                onDeleteSelected = {
                    if (editState.selectedPhotos.isNotEmpty()) {
                        currentFolderUri?.let { onDeleteSelected(it) }
                    }
                }
            )

            // Content area with enhanced styling - expand to 3x height when in edit mode
            AnimatedVisibility(
                visible = state.isExpanded,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = 0.8f,
                        stiffness = 300f
                    )
                ) + fadeIn(animationSpec = tween(300)),
                exit = shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = 0.8f,
                        stiffness = 300f
                    )
                ) + fadeOut(animationSpec = tween(250))
            ) {
                // Enhanced height calculation for better proportions
                val targetHeight = if (editState.isEditMode) 410.dp else 140.dp // Taller for better content visibility
                val animatedHeight by animateDpAsState(
                    targetValue = targetHeight,
                    animationSpec = spring(
                        dampingRatio = 0.8f,
                        stiffness = 300f
                    ),
                    label = "PreviewStripHeight"
                )

                Box(
                    modifier = Modifier
                        .height(animatedHeight)
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = 0.8f,
                                stiffness = 300f
                            )
                        )
                        .background(
                            Color.Gray.copy(alpha = 0.03f), // Slightly more visible background
                            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp) // Match top corners
                        )
                        .padding(20.dp) // More generous padding for content
                ) {
                    if (editState.isEditMode) {
                        PhotoPreviewEditContent(
                            state = state,
                            editState = editState,
                            currentFolderUri = currentFolderUri,
                            onLoadMore = onLoadMore,
                            onReSelectFolder = onReSelectFolder,
                            onTogglePhotoSelection = onTogglePhotoSelection,
                            onPhotoTap = onPhotoTapWithRefresh
                        )
                    } else {
                        PhotoPreviewContent(
                            state = state,
                            currentFolderUri = currentFolderUri,
                            onLoadMore = onLoadMore,
                            onReSelectFolder = onReSelectFolder,
                            onPhotoTap = onPhotoTapWithRefresh
                        )
                    }
                }
            }
        }
    }
                }


    // Delete confirmation dialog for edit mode ONLY





@Composable
private fun PhotoPreviewHeader(
    isExpanded: Boolean,
    isEditMode: Boolean,
    isSelectModeActive: Boolean,
    thumbnailCount: Int,
    selectedCount: Int,
    isLoading: Boolean,
    isDeleting: Boolean,
    currentFolderUri: Uri?,
    onToggleExpansion: (Uri) -> Unit,
    onRefresh: (Uri) -> Unit,
    onToggleEditMode: (Uri?) -> Unit,
    onToggleSelectMode: () -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)                 // fixed header height
            .background(ThemeColors.FolderHistoryBoxHeaderBackground) // Match FolderHistoryBox header color
            .clickable {
                if (!isEditMode) {
                    currentFolderUri?.let {
                        val willExpand = !isExpanded
                        onToggleExpansion(it)
                        if (willExpand) onRefresh(it) // silent refresh on enlarge
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Enhanced icon with background circle - matching FolderHistoryBox style
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        ThemeColors.PhotoPreviewIconBackground, // Subtle background like folder icons
                        shape = RoundedCornerShape(12.dp) // Rounded like folder icons
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = ThemeColors.AccentPurple // Match the theme color
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                if (isEditMode && isSelectModeActive) {
                    // Show selection count and cancel option
                    Text(
                        text = pluralStringResource(R.plurals.selected_photos, selectedCount, selectedCount),
                        style = MaterialTheme.typography.h6.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = ThemeColors.TextPrimary // Darker text like FolderHistoryBox
                    )

                    // Cancel selection button - redesigned as chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PhotoPreviewStripCancelChipBackground)
                            .clickable {
                                onClearSelection()
                                onToggleSelectMode()
                            }
                            .defaultMinSize(minHeight = 28.dp)              // or 32.dp if you want chunkier
                            .padding(horizontal = 12.dp, vertical = 6.dp),  // this will now actually take effect
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            style = MaterialTheme.typography.caption.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = PhotoPreviewStripCancelChipText
                        )
                    }
                } else {
                    // Normal display - count next to mode text in a Row
                    val countText = if (thumbnailCount > 0) stringResource(R.string.thumbnail_count, thumbnailCount, if (thumbnailCount >= 500) "+" else "") else ""
                    val modeText = when {
                        isEditMode && isSelectModeActive -> stringResource(R.string.select_mode)
                        isEditMode -> stringResource(R.string.edit_mode)
                        else -> stringResource(R.string.view_photos)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = modeText,
                            style = MaterialTheme.typography.h6.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = PhotoPreviewStripTitleText // Match FolderHistoryBox title color
                        )
                        if (countText.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = countText,
                                style = MaterialTheme.typography.body2.copy(
                                    fontSize = 14.sp
                                ),
                                color = ThemeColors.TextTertiary // Match FolderHistoryBox subtitle color
                            )
                        }
                    }

                    // Fixed height container for loading indicator to prevent layout shifts
                    Box(
                        modifier = Modifier.height(20.dp), // Fixed height container
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (isLoading || isDeleting) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.5.dp,
                                    color = ThemeColors.AccentPurple
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isDeleting) stringResource(R.string.deleting_ellipsis) else stringResource(R.string.loading_ellipsis),
                                    style = MaterialTheme.typography.caption.copy(
                                        fontSize = 12.sp
                                    ),
                                    color = PhotoPreviewStripSubtitleText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action buttons - redesigned to match FolderHistoryBox style
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isExpanded && currentFolderUri != null) {

                if (isEditMode && isSelectModeActive) {
                    // Delete button in select mode - enhanced design
                    // Delete button in select mode - unified style
                    Card(
                        modifier = Modifier
                            .size(width = 100.dp, height = 30.dp)
                            .clickable(enabled = selectedCount > 0 && !isDeleting) {
                                if (selectedCount > 0) onDeleteSelected()
                            }
                            .align(Alignment.Bottom)
                            .offset(y = (10).dp),
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = if (selectedCount > 0 && !isDeleting) DangerRed else ThemeColors.BorderLight,
                        elevation = if (selectedCount > 0 && !isDeleting) 8.dp else 4.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedCount > 0 && !isDeleting) ThemeColors.PureWhite else TextDisabled
                                )
                                Text(
                                    stringResource(R.string.delete),
                                    style = MaterialTheme.typography.button.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = if (selectedCount > 0 && !isDeleting) ThemeColors.PureWhite else TextDisabled
                                )
                            }
                        }
                    }
                } else if (isEditMode) {
                    // Select mode button in edit mode - match FolderHistoryBox plus button style
                    // Select mode button in edit mode - unified style
                    Card(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onToggleSelectMode() },
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = DangerRed,
                        elevation = 8.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_enable_select_mode),
                                tint = ThemeColors.PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }


                } else {
                    // Normal mode - refresh button - match FolderHistoryBox plus button style
                    Card(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onRefresh(currentFolderUri) },
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = ThemeColors.AccentGreen,
                        elevation = 8.dp // Enhanced shadow
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh_photos),
                                tint = ThemeColors.PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Edit/Exit button - always visible when expanded and not loading
                if (!isSelectModeActive) {
                    Card(
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onToggleEditMode(currentFolderUri) },
                        shape = RoundedCornerShape(12.dp),
                        backgroundColor = Color.Transparent,
                        elevation = if (isEditMode) 8.dp else 6.dp // More elevation when active
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (isEditMode) ThemeColors.AccentGreen else ThemeColors.SurfaceAltBackground,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Icon(
                                if (isEditMode) Icons.Default.Close else Icons.Default.Edit,
                                contentDescription = if (isEditMode) stringResource(R.string.cd_exit_edit_mode) else stringResource(R.string.cd_enter_edit_mode),
                                tint = if (isEditMode) ThemeColors.PureWhite else ThemeColors.TextTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Expand/Collapse indicator - only show when not in edit mode


        }
    }
}

@Composable
private fun PhotoPreviewContent(
    state: PhotoPreviewState,
    currentFolderUri: Uri?,
    onLoadMore: () -> Unit,
    onReSelectFolder: () -> Unit,
    onPhotoTap: (Int) -> Unit = {}
) {
    if (currentFolderUri == null) {
        // No folder selected state with enhanced styling
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = ThemeColors.AccentPurple
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.no_folder_selected),
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onReSelectFolder,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeColors.AccentPurple
                    )
                ) {
                    Text(
                        stringResource(R.string.select_folder_button),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        return
    }

    if (state.thumbnails.isEmpty() && !state.isLoading) {
        // Empty state with enhanced styling
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.camera_emoji),
                    fontSize = 48.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = stringResource(R.string.no_photos_yet_take_one),
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.use_camera_ribbon),
                    style = MaterialTheme.typography.body2,
                    color = ThemeColors.TextTertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    // Enhanced photo grid
    val lazyListState = rememberLazyListState()

    // Load more trigger
    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.layoutInfo }
            .collect { layoutInfo ->
                val totalItems = layoutInfo.totalItemsCount
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

                if (totalItems > 0 && lastVisibleIndex >= totalItems - 5 && state.hasMore && !state.isLoading) {
                    onLoadMore()
                }
            }
    }

    LazyRow(
        state = lazyListState,
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp), // Increased spacing
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
    ) {
        itemsIndexed(state.thumbnails) { index, photoUri ->
            EnhancedPhotoThumbnail(
                uri = photoUri,
                modifier = Modifier
                    .size(96.dp) // Increased size
                    .clickable {
                        onPhotoTap(index) // Open full-screen viewer on tap
                    }
            )
        }

        // Enhanced loading indicator at the end

        // Enhanced load more indicator
        if (state.hasMore && !state.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clickable { onLoadMore() }
                        .background(
                            ThemeColors.NeutralGray.copy(alpha = 0.05f),
                            RoundedCornerShape(16.dp)
                        )
                        .border(
                            1.dp,
                            ThemeColors.AccentPurple.copy(alpha = 0.3f),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.ellipsis),
                        color = ThemeColors.AccentPurple,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoPreviewEditContent(
    state: PhotoPreviewState,
    editState: PhotoEditState,
    currentFolderUri: Uri?,
    onLoadMore: () -> Unit,
    onReSelectFolder: () -> Unit,
    onTogglePhotoSelection: (Uri) -> Unit,
    onPhotoTap: (Int) -> Unit = {}
) {
    if (currentFolderUri == null) {
        // No folder selected state with enhanced styling
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = ThemeColors.AccentPurple
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.no_folder_selected),
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onReSelectFolder,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeColors.AccentPurple
                    )
                ) {
                    Text(
                        stringResource(R.string.select_folder_button),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        return
    }

    if (state.thumbnails.isEmpty() && !state.isLoading) {
        // Empty state with enhanced styling
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.camera_emoji),
                    fontSize = 48.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = stringResource(R.string.no_photos_to_edit),
                    style = MaterialTheme.typography.h6.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = ThemeColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.take_some_photos_first),
                    style = MaterialTheme.typography.body2,
                    color = ThemeColors.TextTertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    // Grid layout - Modified for select mode behavior
    PhotoEditGrid(
        photos = state.thumbnails,
        selectedPhotos = editState.selectedPhotos,
        isLoading = state.isLoading,
        hasMore = state.hasMore,
        isSelectModeActive = editState.isSelectModeActive,
        onPhotoClick = { photoUri ->
            val photoIndex = state.thumbnails.indexOf(photoUri)
            if (editState.isSelectModeActive) {
                // In select mode: toggle selection
                onTogglePhotoSelection(photoUri)
            } else {
                // Not in select mode: open full-screen viewer
                if (photoIndex != -1) {
                    onPhotoTap(photoIndex)
                }
            }
        },
        onLoadMore = onLoadMore,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun EnhancedPhotoThumbnail(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp), // More rounded corners
        backgroundColor = ThemeColors.PureWhite,
        elevation = 4.dp, // Subtle elevation
        border = BorderStroke(1.dp, ThemeColors.SurfaceBackground)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(uri)
                .size(200, 200) // 2x the display size for better quality on high-DPI screens
                .build(),
            contentDescription = stringResource(R.string.cd_photo_thumbnail),
            modifier = Modifier
                .fillMaxSize()
                .background(ThemeColors.NeutralGray.copy(alpha = 0.05f)),
            contentScale = ContentScale.Crop
        )
    }
}