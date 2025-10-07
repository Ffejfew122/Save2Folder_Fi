package com.ZouhairZApps.Save2Folder.composables

import androidx.compose.runtime.saveable.Saver
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import HideFoldersDialog
import androidx.compose.material.icons.filled.CameraAlt
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource


import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ZouhairZApps.Save2Folder.FolderScanner
import com.ZouhairZApps.Save2Folder.R
import com.ZouhairZApps.Save2Folder.preview.PreviewViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.runtime.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.geometry.Offset
import android.net.Uri
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.consumePositionChange
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import androidx.compose.ui.window.Dialog
import androidx.compose.material.Divider
import com.ZouhairZApps.Save2Folder.composables.animations.rememberContentAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberDialogAnimation
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors
import com.ZouhairZApps.Save2Folder.ui.theme.AppTheme
import com.ZouhairZApps.Save2Folder.ui.theme.AppThemeProvider
import com.ZouhairZApps.Save2Folder.ui.theme.LocalAppTheme
import com.ZouhairZApps.Save2Folder.composables.animations.contentAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.dialogAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberContentAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberDialogAnimation
import com.ZouhairZApps.Save2Folder.composables.animations.rememberStaggeredItemAnimation


private val SignatureFont: FontFamily = FontFamily.SansSerif
val UriSaver = Saver<Uri?, String>(
    save = { it?.toString() ?: "" },
    restore = { if (it.isNotEmpty()) Uri.parse(it) else null }
)


@Composable
fun FolderHistoryItem(
    uri: Uri,
    name: String,
    photoCount: Int,
    onSwitch: () -> Unit,
    onRemove: () -> Unit,
    onOpenFolderClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clickable { onSwitch() },
        backgroundColor = ThemeColors.PureWhite,
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = photoCount.toString(),
                modifier = Modifier.width(30.dp),
                fontSize = 12.sp,
                color = ThemeColors.NeutralGray
            )
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp
            )

        }
    }
}

@Composable
fun RemoveFolderDialog(
    visibleFolders: List<Triple<Uri, String, Int>>,
    rootFolderUri: Uri?,
    onDismiss: () -> Unit,
    onRemoveFolders: (List<Pair<Uri, String>>) -> Unit,
    getFolderIcon: (Uri) -> Int
) {
    val selectableFolders = if (rootFolderUri != null) {
        visibleFolders.filter { it.first != rootFolderUri }
    } else visibleFolders

    var selectedFolders by remember { mutableStateOf<Set<Uri>>(emptySet()) }
    val dialogAnim = rememberDialogAnimation()
    val contentAnim = rememberContentAnimation(
        trigger = true,      // runs on first composition; flip a token later if you want to re-run
        delayMillis = 100L
    )


    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.dialogAnimation(dialogAnim), shape = RoundedCornerShape(16.dp), color = ThemeColors.PureWhite, elevation = 8.dp) {
            Column {
                // Edge-to-edge header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ThemeColors.AppBackground)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(ThemeColors.AccentOrange.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = ThemeColors.AccentOrange
                        )
                    }
                    Text(
                        text = stringResource(R.string.delete_folders_title),
                        style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                        color = ThemeColors.TextPrimary
                    )
                }
                Divider(color = ThemeColors.BorderLight, thickness = 1.dp)

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    .contentAnimation(contentAnim)) {

                    if (selectableFolders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(ThemeColors.SurfaceBackground, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FolderOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                        tint = ThemeColors.TextTertiary
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.delete_folders_none),
                                    style = MaterialTheme.typography.subtitle1.copy(fontWeight = FontWeight.Medium),
                                    color = ThemeColors.TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.delete_folders_instructions),
                            style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Medium),
                            color = ThemeColors.TextSecondary
                        )
                        Spacer(Modifier.height(12.dp))

                        // Warning box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = ThemeColors.WarningBackground,
                            shape = RoundedCornerShape(10.dp),
                            elevation = 0.dp,
                            border = BorderStroke(1.dp, ThemeColors.AccentOrange.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.action_cannot_be_undone),
                                        style = MaterialTheme.typography.caption.copy(fontWeight = FontWeight.SemiBold),
                                        color = ThemeColors.AccentOrange
                                    )
                                    Text(
                                        text = stringResource(R.string.delete_folders_warning),
                                        style = MaterialTheme.typography.caption,
                                        color = ThemeColors.WarningText
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        LazyColumn(
                            modifier = Modifier.height(180.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(
                                items = selectableFolders,
                                key = { _, triple -> triple.first } // stable key by Uri
                            ) { index, (uri, name, count) ->

                                val isSelected = uri in selectedFolders

                                // ADDED: per-row stagger

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedFolders =
                                                if (isSelected) selectedFolders - uri
                                                else selectedFolders + uri
                                        },
                                    backgroundColor = if (isSelected)
                                        ThemeColors.AccentOrange.copy(alpha = 0.08f) else ThemeColors.SurfaceAltBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = 0.dp,
                                    border = if (isSelected)
                                        BorderStroke(1.dp, ThemeColors.AccentOrange.copy(alpha = 0.3f))
                                    else BorderStroke(1.dp, ThemeColors.BorderLight)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(
                                                    if (isSelected) ThemeColors.AccentOrange.copy(alpha = 0.15f)
                                                    else ThemeColors.SurfaceBackground,
                                                    RoundedCornerShape(11.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = getFolderIcon(uri)),
                                                contentDescription = null,
                                                modifier = Modifier.size(22.dp),
                                                tint = ThemeColors.Unspecified
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.subtitle2.copy(fontWeight = FontWeight.Medium),
                                                color = ThemeColors.TextPrimary
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = pluralStringResource(R.plurals.photo_count, count, count),
                                                style = MaterialTheme.typography.caption,
                                                color = ThemeColors.TextTertiary
                                            )
                                        }
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier.size(24.dp).background(ThemeColors.AccentOrange, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = stringResource(R.string.selected),
                                                    tint = ThemeColors.PureWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(backgroundColor = ThemeColors.NeutralGray, contentColor = ThemeColors.PureWhite),
                        shape = RoundedCornerShape(8.dp),
                        elevation = null
                    ) { Text(stringResource(R.string.cancel)) }

                    Spacer(Modifier.weight(1f))

                      Button(
                          onClick = {
                              val foldersToRemove = selectableFolders
                                  .filter { it.first in selectedFolders }
                                  .map { it.first to it.second }
                              onRemoveFolders(foldersToRemove)
                          },
                          enabled = selectedFolders.isNotEmpty(),
                          colors = ButtonDefaults.buttonColors(backgroundColor = ThemeColors.AccentOrange, contentColor = ThemeColors.PureWhite),
                          shape = RoundedCornerShape(8.dp),
                          elevation = ButtonDefaults.elevation()
                      ) {
                          Text(pluralStringResource(R.plurals.delete_folders_button, selectedFolders.size, selectedFolders.size))
                      }
                }
            }
        }
    }
}


@Composable
fun AddFolderDialog(
    onDismiss: () -> Unit,
    onConfirm: (folderName: String) -> Unit
) {
    // Holds the text the user types into the text field.
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_new_folder_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.folder_name_label)) },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                // The "Create" button is only clickable if the text field is not empty.
                enabled = text.isNotBlank(),
                onClick = {
                    onConfirm(text.trim()) // Pass the entered text back
                }
            ) {
                Text(stringResource(R.string.create))
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
fun LineArtButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    text: String,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .border(width = 0.5.dp, color = ThemeColors.PureBlack, shape = RoundedCornerShape(12.dp)),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = ThemeColors.PureWhite,
            contentColor = ThemeColors.PureBlack
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp
            )
        }
    }
}




@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MainScreenWithCameraRibbon(
    selectedFolderPath: String,
    onShowHideFolders: () -> Unit,
    onSelectFolderClick: () -> Unit,
    triggerAnimation: Boolean = false,
    showHideFoldersDialog: Boolean,
    onDismissHideDialog: () -> Unit,
    onFolderReorder: (List<Triple<Uri, String, Int>>) -> Unit,
    showDeleteConfirmDialog: Boolean = false,
    onDismissDeleteDialog: () -> Unit = {},


    onAnimationDone: () -> Unit = {},
    folderHistory: List<Triple<Uri, String, Int>>,
    onHideFolders: (List<Pair<Uri, String>>) -> Unit,
    onRemoveFolder: (Uri) -> Unit,
    onSwitchToFolder: (Uri, String) -> Unit,
    onOpenThisFolder: (Uri, String) -> Unit,
    getFolderIcon: (Uri) -> Int = { R.drawable.ic_folder },
    onIconChange: (Uri, Int) -> Unit = { _, _ -> },
    availableIcons: List<Int> = emptyList(),


    onAddFolder: () -> Unit = {},
    onCreateFolder: (String) -> Unit = {},
    rootFolderName: String = "",
    onRootFolderClick: () -> Unit = {},
    rootFolderUri: Uri? = null,
    currentFolderUri: Uri? = null,
    onPhotoTaken: (Uri) -> Unit = {},
    onShowUnhideFolders: () -> Unit = {},
    showUnhideFoldersDialog: Boolean = false,
    onDismissUnhideDialog: () -> Unit = {},
    onUnhideFolders: (List<Pair<Uri, String>>) -> Unit = {},


    previewViewModel: PreviewViewModel,

    onToggleEditMode: (Uri?) -> Unit,
    onTogglePhotoSelection: (Uri) -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: (Uri) -> Unit,

    folderScanner: FolderScanner? = null,

    onPhotoTap: (Int) -> Unit,
    onExitFullScreen: () -> Unit,
    onToggleSelectMode: () -> Unit,
    onRearrangeFolders: () -> Unit = {},
            showSetupDialog: Boolean,
    setupStep: WelcomeStep,
    setupFirstFolderName: String,
    setupSelectedIcon: Int = R.drawable.ic_folder,
    setupAvailableIcons: List<Int> = emptyList(),
    isSetupBusy: Boolean,
    showSetupSuccess: Boolean,
    onSetupNameChange: (String) -> Unit,
    onSetupIconSelected: (Int) -> Unit = {},
    onSetupContinueFromName: () -> Unit,
    onSetupContinueFromIcon: () -> Unit = {},
    onSetupBackToName: () -> Unit,
    onSetupBackToIcon: () -> Unit = {},
    onSetupAllowAccessClick: () -> Unit,
    onSetupDone: () -> Unit,
    onSetupDismiss: () -> Unit,
    onSetupSkip: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var addIconNudgeKey by remember { mutableStateOf(0) }

    // Bottom sheet state

    val canShoot = currentFolderUri != null && currentFolderUri != rootFolderUri
    val previewState by previewViewModel.uiState.collectAsState()
    val editState by previewViewModel.editState.collectAsState()
    val hasSubfolders = remember(folderHistory, rootFolderUri) {
        folderHistory.any { it.first != rootFolderUri }
    }
    val cameraAllowed =
        hasSubfolders && currentFolderUri != null && currentFolderUri != rootFolderUri

    if (previewState.isFullScreenMode) {
        var showDeleteDialog by remember { mutableStateOf(false) }

        FullScreenPhotoViewer(
            photos = previewState.thumbnails,
            initialIndex = previewState.currentPhotoIndex,
            editState = editState,
            onClose = onExitFullScreen,
            onToggleSelectMode = onToggleSelectMode,
            iconRes = currentFolderUri?.let { getFolderIcon(it) } ?: R.drawable.ic_folder,
            modifier = Modifier.fillMaxSize()
        )

        // Delete confirmation dialog for full-screen mode
        if (showDeleteDialog) {
            DeletePhotosConfirmationDialog(
                photoCount = editState.selectedPhotos.size,
                onConfirm = {
                    showDeleteDialog = false
                    currentFolderUri?.let { onDeleteSelected(it) }
                },
                onDismiss = { showDeleteDialog = false }
            )
        }
        return  // Return here to skip rendering the rest of the UI
    }

    val bottomSheetScaffoldState = rememberBottomSheetScaffoldState()
    // Refresh the preview strip whenever the current folder changes
    // Refresh the preview strip whenever the current folder changes
    LaunchedEffect(currentFolderUri) {
        if (currentFolderUri != null && !previewState.isFullScreenMode) {
            previewViewModel.refreshPhotosWithSilentPass(currentFolderUri)
        }
    }

// Track previous full screen state to avoid refresh on exit
    var wasInFullScreen by remember { mutableStateOf(false) }
    LaunchedEffect(previewState.isFullScreenMode) {
        if (wasInFullScreen && !previewState.isFullScreenMode) {
            // Just exited full screen - don't refresh
            wasInFullScreen = false
        } else if (previewState.isFullScreenMode) {
            wasInFullScreen = true
        }
    }

    LaunchedEffect(Unit) {
        // Refresh when the composable becomes visible again
        currentFolderUri?.let { folderUri ->
            if (!previewState.isFullScreenMode && !wasInFullScreen) {
                previewViewModel.refreshPhotos(folderUri)
            }
        }
    }


    val prefs =
        remember { context.getSharedPreferences("Save2FolderSettings", Context.MODE_PRIVATE) }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var folderNameInput by remember { mutableStateOf("") }
    var showRemoveDialog by remember { mutableStateOf(false) } // Moved up here

// Now this line will work correctly
    val isAnyDialogShowing = showHideFoldersDialog || showUnhideFoldersDialog || showCreateFolderDialog || showSetupDialog || showRemoveDialog || showDeleteConfirmDialog

    // Handle camera ribbon photo taken
    fun handleRibbonPhotoTaken(photoUri: Uri) {
        onPhotoTaken(photoUri)
        // Refresh preview after taking photo
        currentFolderUri?.let { folderUri ->
            previewViewModel.refreshPhotos(folderUri)
        }
        // Optionally collapse the bottom sheet

    }
    if (showSetupDialog) {
        SetupWelcomeDialog(
            step = setupStep,
            firstFolderName = setupFirstFolderName,
            selectedIconRes = setupSelectedIcon,
            availableIcons = setupAvailableIcons,
            isBusy = isSetupBusy,
            showSuccess = showSetupSuccess,
            onNameChange = onSetupNameChange,
            onIconSelected = onSetupIconSelected,
            onContinueFromName = onSetupContinueFromName,
            onContinueFromIcon = onSetupContinueFromIcon,
            onBackToName = onSetupBackToName,
            onBackToIcon = onSetupBackToIcon,
            onAllowAccessClick = onSetupAllowAccessClick,
            onDone = onSetupDone,
            onDismiss = onSetupDismiss,
            onSkip = onSetupSkip
        )
    }
    if (showHideFoldersDialog) {
        HideFoldersDialog(
            visibleFolders = folderHistory,
            onDismiss = onDismissHideDialog,
            onHideFolders = onHideFolders,
            getFolderIcon = getFolderIcon
        )


    }

    if (showUnhideFoldersDialog && folderScanner != null) {
        UnhideFoldersDialog(
            rootFolderUri = rootFolderUri,
            currentHistory = folderHistory,
            folderScanner = folderScanner,
            onDismiss = onDismissUnhideDialog,
            onUnhideFolders = onUnhideFolders,
            getFolderIcon = getFolderIcon
        )
    }

    BottomSheetScaffold(
        scaffoldState = bottomSheetScaffoldState,
        sheetContent = {
            // Camera ribbon content
            if (currentFolderUri != null) {
                CameraRibbonContent(
                    folderUri = currentFolderUri,
                    onPhotoTaken = { photoUri -> handleRibbonPhotoTaken(photoUri) },
                    onClose = {
                        scope.launch {
                            bottomSheetScaffoldState.bottomSheetState.collapse()
                        }
                    },
                    isVisible = bottomSheetScaffoldState.bottomSheetState.targetValue == BottomSheetValue.Expanded
                )
            } else {
                // Fallback when no folder is selected
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = ThemeColors.NeutralGray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.please_select_folder_first),
                            color = ThemeColors.NeutralGray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onSelectFolderClick) {
                            Text(stringResource(R.string.select_folder_button))
                        }
                    }
                }
            }
        },
        sheetPeekHeight = if (currentFolderUri != null) 0.dp else 0.dp,
        sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .then(
                    if (isAnyDialogShowing) {
                        Modifier.graphicsLayer {
                            renderEffect = androidx.compose.ui.graphics.BlurEffect(
                                radiusX = 8.dp.toPx(),
                                radiusY = 8.dp.toPx(),
                                edgeTreatment = androidx.compose.ui.graphics.TileMode.Clamp
                            )
                            alpha = 0.7f
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(48.dp))
                    Text(
                        text = stringResource(id = R.string.app_name),
                        style = MaterialTheme.typography.h5,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // NEW: Camera ribbon toggle button
                }

                FolderHistoryBox(
                    folderHistory = folderHistory,
                    onSwitchToFolder = onSwitchToFolder,
                    onAddFolder = { showCreateFolderDialog = true },
                    onShowRemoveDialog = { showRemoveDialog = true },
                    onRemoveFolder = onRemoveFolder,
                    onQuickCameraClick = { uri, name ->
                        onSwitchToFolder(uri, name)
                        scope.launch { bottomSheetScaffoldState.bottomSheetState.expand() }
                    },
                    rootFolderName = rootFolderName,
                    onRootFolderClick = onRootFolderClick,
                    rootFolderUri = rootFolderUri,
                    onShowUnhideFolders = onShowUnhideFolders,
                    onShowHideFolders = onShowHideFolders,
                    onOpenThisFolder = onOpenThisFolder,
                    onChangeRootFolder = onSelectFolderClick,
                    onRearrange = onRearrangeFolders,
                    getFolderIcon = getFolderIcon,
                    onIconChange = onIconChange,
                    availableIcons = availableIcons,
                    modifier = Modifier.weight(1f),
                    wiggleAddIconKey = addIconNudgeKey,
                    onFolderReorder = onFolderReorder,
                    isSetupDialogShowing = showSetupDialog
                )

                PhotoPreviewStrip(
                    state = previewState,
                    editState = editState,
                    currentFolderUri = currentFolderUri,
                    onToggleExpansion = { uri ->
                        previewViewModel.toggleExpansion(uri)
                    },
                    onRefresh = { uri ->
                        previewViewModel.refreshPhotos(uri)
                    },
                    onLoadMore = {
                        previewViewModel.loadMorePhotos()
                    },
                    onReSelectFolder = onSelectFolderClick,
                    onToggleEditMode = onToggleEditMode,
                    onTogglePhotoSelection = onTogglePhotoSelection,
                    onClearSelection = onClearSelection,
                    onDeleteSelected = onDeleteSelected,
                    onPhotoTap = onPhotoTap,
                    onExitFullScreen = onExitFullScreen,
                    onToggleSelectMode = onToggleSelectMode,
                    getFolderIcon = getFolderIcon,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = {
                showCreateFolderDialog = false
                folderNameInput = ""
            },
            title = { Text(stringResource(R.string.create_new_folder_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.enter_folder_name_prompt))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = folderNameInput,
                        onValueChange = { folderNameInput = it },
                        placeholder = { Text(stringResource(R.string.folder_name_placeholder)) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (folderNameInput.isNotBlank()) {
                            onCreateFolder(folderNameInput.trim())
                            showCreateFolderDialog = false
                            folderNameInput = ""
                        }
                    }
                ) {
                    Text(stringResource(R.string.create))
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showCreateFolderDialog = false
                        folderNameInput = ""
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
    if (showRemoveDialog) {
        RemoveFolderDialog(
            visibleFolders = folderHistory.filter { it.first != rootFolderUri },
            rootFolderUri = rootFolderUri,
            onDismiss = { showRemoveDialog = false },
            onRemoveFolders = { foldersToRemove ->
                foldersToRemove.forEach { (uri, _) ->
                    onRemoveFolder(uri)
                }
                showRemoveDialog = false
            },
                    getFolderIcon = getFolderIcon
        )
    }
}


// Updated FolderHistoryBox with drag-and-drop functionality
@Composable
fun FolderHistoryBox(
    folderHistory: List<Triple<Uri, String, Int>>,
    onSwitchToFolder: (Uri, String) -> Unit,
    onAddFolder: () -> Unit,
    onShowRemoveDialog: () -> Unit,
    onRemoveFolder: (Uri) -> Unit,
    onQuickCameraClick: (Uri, String) -> Unit,
    rootFolderUri: Uri?,
    rootFolderName: String,
    onRootFolderClick: () -> Unit,
    onShowUnhideFolders: () -> Unit = {},
    onShowHideFolders: () -> Unit = {},
    onOpenFolderClick: () -> Unit = {},
    onOpenThisFolder: (Uri, String) -> Unit = { _, _ -> },
    onChangeRootFolder: () -> Unit = {},
    onRearrange: () -> Unit = {},
    onFolderReorder: (List<Triple<Uri, String, Int>>) -> Unit = {},
    getFolderIcon: (Uri) -> Int = { R.drawable.ic_folder },
    onIconChange: (Uri, Int) -> Unit = { _, _ -> },
    availableIcons: List<Int> = emptyList(),
    modifier: Modifier = Modifier,
    wiggleAddIconKey: Int = 0,
    isSetupDialogShowing: Boolean = false,
) {

    val scope = rememberCoroutineScope()
    var selectedFolderUri by rememberSaveable(stateSaver = UriSaver) { mutableStateOf<Uri?>(null) }
    var isRearrangeMode by remember { mutableStateOf(false) }
    val wiggleX = remember { androidx.compose.animation.core.Animatable(0f) }

    //  Animation for Select Root Folder button
    val rootFolderButtonWiggle = remember { androidx.compose.animation.core.Animatable(0f) }
    val isRootFolderSelected = rootFolderUri != null

    LaunchedEffect(wiggleAddIconKey) {
        if (wiggleAddIconKey > 0) {
            val seq = listOf(-10f, 10f, -8f, 8f, -5f, 5f, 0f)
            for (x in seq) {
                wiggleX.animateTo(
                    x,
                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 60)
                )
            }
        }
    }

    // Continuous wiggle animation for root folder button when not selected
    LaunchedEffect(isRootFolderSelected, isSetupDialogShowing) {
        if (!isRootFolderSelected && !isSetupDialogShowing) {
            while (!isRootFolderSelected && !isSetupDialogShowing) {
                // Wiggle sequence
                val wiggleSequence = listOf(-8f, 8f, -6f, 6f, -4f, 4f, 0f)
                for (offset in wiggleSequence) {
                    rootFolderButtonWiggle.animateTo(
                        offset,
                        animationSpec = androidx.compose.animation.core.tween(durationMillis = 80)
                    )
                }

                // Wait 5 seconds before next wiggle
                kotlinx.coroutines.delay(5000)
            }
        } else {
            // Reset animation when root folder is selected
            rootFolderButtonWiggle.snapTo(0f)
        }
    }

    val filteredHistory = if (rootFolderUri != null) {
        folderHistory.filter { it.first != rootFolderUri }
    } else {
        folderHistory
    }

    // Check if root folder is selected
    val folderBoxElevation by animateDpAsState(
        targetValue = if (isRearrangeMode) 8.dp else 12.dp,
        label = "FolderHistoryElevation"
    )

    Card(
        modifier = modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .height(300.dp),
        shape = RoundedCornerShape(24.dp),
        backgroundColor = ThemeColors.FolderHistoryBoxBackground,
        elevation = folderBoxElevation,
        border = BorderStroke(1.dp, ThemeColors.FolderHistoryBoxBorder)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header - UPDATED to show select root folder button when needed
            Row(
                modifier = Modifier
                    .height(70.dp)
                    .fillMaxWidth()
                    .background(ThemeColors.FolderHistoryBoxHeaderBackground)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT SIDE: Title or Select Root Folder Button
                if (!isRootFolderSelected) {
                    // Show clickable button to select root folder with wiggle animation
                    Button(
                        onClick = onChangeRootFolder,
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = ThemeColors.SelectRootFolderButtonBackground,
                            contentColor = ThemeColors.SelectRootFolderButtonContent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .graphicsLayer {
                                translationX = rootFolderButtonWiggle.value
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Outlined.FolderSpecial,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = ThemeColors.SelectRootFolderButtonContent
                            )
                            Text(
                                text = stringResource(R.string.select_root_folder),
                                style = MaterialTheme.typography.button.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                } else {
                    // Show normal title when root folder is selected
                    Text(
                        text = if (isRearrangeMode) stringResource(R.string.drag_to_reorder) else stringResource(R.string.your_folders),
                        style = MaterialTheme.typography.h6.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = ThemeColors.TextPrimary
                    )
                }

                // RIGHT SIDE: Action buttons (only show when root folder is selected)
                if (isRootFolderSelected) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isRearrangeMode) {
                            // Done button
                            IconButton(
                                onClick = { isRearrangeMode = false },
                                modifier = Modifier
                                    .background(
                                        ThemeColors.AccentGreen,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = stringResource(R.string.cd_done),
                                    tint = ThemeColors.PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Card(
                                modifier = Modifier
                                    .offset { IntOffset(wiggleX.value.roundToInt(), 0) }
                                    .size(40.dp)
                                    .clickable { onAddFolder() },
                                shape = RoundedCornerShape(12.dp),
                                backgroundColor = ThemeColors.AccentGreen,
                                elevation = 8.dp // Enhanced shadow
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.cd_add_folder),
                                        tint = ThemeColors.AddFolderButtonIcon,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            var menuExpanded by remember { mutableStateOf(false) }
                            Box {
                                Card(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clickable { menuExpanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    backgroundColor = ThemeColors.FolderHistoryMenuButtonBackground,
                                    elevation = 4.dp // Enhanced shadow
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = stringResource(R.string.cd_menu),
                                            tint = ThemeColors.FolderHistoryMenuButtonIcon,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {


                                DropdownMenuItem(onClick = {
                                    menuExpanded = false
                                    onShowUnhideFolders()
                                }) { Text(stringResource(R.string.unhide)) }

                                DropdownMenuItem(
                                    onClick = {
                                        menuExpanded = false
                                        onShowHideFolders()
                                    },
                                    enabled = filteredHistory.isNotEmpty()
                                ) { Text(stringResource(R.string.hide)) }

                                DropdownMenuItem(
                                    onClick = {
                                        menuExpanded = false
                                        onShowRemoveDialog() //
                                    },
                                    enabled = filteredHistory.isNotEmpty()
                                ) { Text(stringResource(R.string.delete)) }

                                DropdownMenuItem(
                                    onClick = {
                                        menuExpanded = false
                                        isRearrangeMode = true
                                    },
                                    enabled = filteredHistory.size > 1
                                ) { Text(stringResource(R.string.rearrange)) }
                            }
                            }
                        }
                    }
                }
            }

            // Content - UPDATED to show different states
            if (!isRootFolderSelected) {
                // Show "No Root Folder Selected" state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Outlined.FolderSpecial,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = ThemeColors.AccentPurple
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.no_root_folder_selected),
                            style = MaterialTheme.typography.h6.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = ThemeColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.select_root_folder_message),
                            style = MaterialTheme.typography.body2,
                            color = ThemeColors.TextTertiary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (filteredHistory.isEmpty()) {
                // Show "No folders yet" state (when root is selected but no subfolders)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = ThemeColors.TextTertiary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.no_folders_yet),
                            style = MaterialTheme.typography.h6.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = ThemeColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.create_first_folder_hint),
                            style = MaterialTheme.typography.body2,
                            color = ThemeColors.TextTertiary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Show folder list (normal state with folders)
                DraggableFolderList(
                    folders = filteredHistory,
                    isRearrangeMode = isRearrangeMode,
                    selectedFolderUri = selectedFolderUri,
                    onSwitchToFolder = { uri, name ->
                        selectedFolderUri = uri
                        onSwitchToFolder(uri, name)
                    },
                    onRemove = { onShowRemoveDialog() },
                    onOpenThisFolder = onOpenThisFolder,
                    onQuickCameraClick = { uri, name ->
                        onQuickCameraClick(uri, name)
                        scope.launch {
                            kotlinx.coroutines.delay(2000)
                            selectedFolderUri = uri
                        }
                    },
                    getFolderIcon = getFolderIcon,
                    onIconChange = onIconChange,
                    availableIcons = availableIcons,
                    onFolderReorder = onFolderReorder
                )
            }
        }
    }

}

// Show the remove dialog (only when root folder exists

private const val USE_EDGE_WORKAROUND = true
@Composable
fun DraggableFolderList(
    folders: List<Triple<Uri, String, Int>>,
    isRearrangeMode: Boolean,
    selectedFolderUri: Uri?,
    onSwitchToFolder: (Uri, String) -> Unit,
    onRemove: () -> Unit,
    onOpenThisFolder: (Uri, String) -> Unit,
    onQuickCameraClick: (Uri, String) -> Unit,
    getFolderIcon: (Uri) -> Int,
    onIconChange: (Uri, Int) -> Unit,
    availableIcons: List<Int>,
    onFolderReorder: (List<Triple<Uri, String, Int>>) -> Unit
) {
    var reordered by remember { mutableStateOf(folders) }

    // Drag state
    var draggedIndex by remember { mutableIntStateOf(-1) }   // index of placeholder in 'reordered'
    var dragOffset by remember { mutableFloatStateOf(0f) }   // residual offset within placeholder cell
    var isDragging by remember { mutableStateOf(false) }
    var autoScrollJob by remember { mutableStateOf<Job?>(null) }
    var fingerYInViewport by remember { mutableStateOf<Float?>(null) }
    var touchOffsetInItem by remember { mutableStateOf(0f) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Tuning
    val itemHeightPx = with(density) { 72.dp.toPx() }           // set to your real row height if different
    val edgeInsidePx = with(density) { 96.dp.toPx() }           // inside the list
    val edgeOutsidePx = with(density) { 120.dp.toPx() }         // beyond the border
    val maxStep = with(density) { 28.dp.toPx() }                // px per loop
    val hysteresisPx = with(density) { 10.dp.toPx() }           // midpoint hysteresis to avoid “escape”
    val frameDelayMs = 16L
    val compensate = 1f

    fun isEdgeItem(index: Int, size: Int) =
        index == 0 || index == size - 1 || index == 1 || index == size - 2

    fun moveItem(list: MutableList<Triple<Uri, String, Int>>, from: Int, toRaw: Int): Int {
        val to = toRaw.coerceIn(0, list.size - 1)
        if (from == to) return from
        val item = list.removeAt(from)
        list.add(to, item)
        return to
    }

    // Insertion index from finger Y vs visible item midpoints (excluding the dragged row) with hysteresis
    fun computeTargetIndexFromFinger(layout: LazyListLayoutInfo, y: Float, excludeIndex: Int): Int {
        val items = layout.visibleItemsInfo
            .filter { it.index != excludeIndex }
            .sortedBy { it.index }
        if (items.isEmpty()) return excludeIndex
        for (info in items) {
            val mid = info.offset + info.size / 2f
            if (y < mid - hysteresisPx) return info.index
        }
        return items.last().index + 1
    }

    fun liveReorderIfNeeded() {
        val y = fingerYInViewport ?: return
        val layout = listState.layoutInfo
        val from = draggedIndex
        if (from !in 0..reordered.lastIndex) return

        var desired = computeTargetIndexFromFinger(layout, y, from)
        if (desired > from) desired -= 1
        desired = desired.coerceIn(0, reordered.lastIndex)

        if (desired != from) {
            val list = reordered.toMutableList()
            draggedIndex = moveItem(list, from, desired)
            reordered = list
            // keep motion continuous after discrete move
            dragOffset -= (desired - from) * itemHeightPx
            onFolderReorder(list)
        }
    }

    fun resetDrag() {
        isDragging = false
        autoScrollJob?.cancel()
        autoScrollJob = null
        draggedIndex = -1
        dragOffset = 0f
        fingerYInViewport = null
        touchOffsetInItem = 0f
    }

    // Keep local order in sync with prop
    LaunchedEffect(folders) {
        val byKey = folders.associateBy { it.first }
        val kept = reordered.mapNotNull { byKey[it.first] }
        val added = folders.filter { f -> reordered.none { it.first == f.first } }
        reordered = kept + added
        if (draggedIndex >= reordered.size) draggedIndex = reordered.lastIndex
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            userScrollEnabled = !isDragging
        ) {
            itemsIndexed(
                items = reordered,
                key = { _, t -> t.first.toString() }
            ) { index, (uri, name, count) ->
                val isDraggedItem = isDragging && draggedIndex == index

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Placeholder keeps height; content hidden while dragging this row
                        .graphicsLayer { alpha = if (isDraggedItem) 0f else 1f }
                        .pointerInput(isRearrangeMode) {
                            if (!isRearrangeMode) return@pointerInput
                            detectDragGestures(
                                onDragStart = { offset: Offset ->
                                    val layout = listState.layoutInfo
                                    val info = layout.visibleItemsInfo.firstOrNull { it.index == index }
                                    val itemTop = info?.offset?.toFloat() ?: 0f

                                    fingerYInViewport = itemTop + offset.y
                                    touchOffsetInItem = offset.y
                                    dragOffset = 0f

                                    if (USE_EDGE_WORKAROUND && reordered.size > 4 && isEdgeItem(index, reordered.size)) {
                                        val middle = reordered.size / 2
                                        val list = reordered.toMutableList()
                                        draggedIndex = moveItem(list, index, middle.coerceIn(0, reordered.lastIndex))
                                        reordered = list
                                    } else {
                                        draggedIndex = index
                                    }

                                    isDragging = true

                                    // Continuous autoscroll with enlarged edge bands
                                    autoScrollJob?.cancel()
                                    autoScrollJob = scope.launch {
                                        while (isActive && isDragging && draggedIndex != -1) {
                                            val li = listState.layoutInfo
                                            val vpStart = li.viewportStartOffset.toFloat()
                                            val vpEnd = li.viewportEndOffset.toFloat()
                                            val y = fingerYInViewport

                                            var delta = 0f
                                            if (y != null) {
                                                val canUp = listState.firstVisibleItemIndex > 0 ||
                                                        listState.firstVisibleItemScrollOffset > 0
                                                val last = li.visibleItemsInfo.lastOrNull()
                                                val canDown = last != null && last.index < li.totalItemsCount - 1

                                                val topRef = vpStart + edgeInsidePx
                                                val bottomRef = vpEnd - edgeInsidePx
                                                val topBand = edgeInsidePx + edgeOutsidePx
                                                val bottomBand = edgeInsidePx + edgeOutsidePx

                                                if (canUp && y < topRef) {
                                                    val dist = (topRef - y).coerceIn(0f, topBand)
                                                    val t = dist / topBand
                                                    delta = -maxStep * (t * t)
                                                } else if (canDown && y > bottomRef) {
                                                    val dist = (y - bottomRef).coerceIn(0f, bottomBand)
                                                    val t = dist / bottomBand
                                                    delta = maxStep * (t * t)
                                                }
                                            }

                                            if (delta != 0f) {
                                                val consumed = listState.scrollBy(delta)
                                                if (consumed != 0f) {
                                                    // keep overlay pinned to finger while list scrolls
                                                    dragOffset += consumed * compensate
                                                }
                                            }

                                            // Live reordering based on finger position with hysteresis
                                            liveReorderIfNeeded()

                                            delay(frameDelayMs)
                                        }
                                    }
                                },
                                onDragCancel = { resetDrag() },
                                onDragEnd = {
                                    // Already committed via live reordering
                                    onFolderReorder(reordered)
                                    resetDrag()
                                }
                            ) { change, drag: Offset ->
                                if (!isDragging || draggedIndex == -1) return@detectDragGestures
                                dragOffset += drag.y
                                fingerYInViewport = (fingerYInViewport ?: 0f) + drag.y
                                liveReorderIfNeeded()
                                change.consumePositionChange()
                            }
                        }
                ) {
                    FlatFolderHistoryItem(
                        uri = uri,
                        name = name,
                        photoCount = count,
                        isSelected = selectedFolderUri == uri,
                        onSwitch = { if (!isRearrangeMode) onSwitchToFolder(uri, name) },
                        onRemove = { if (!isRearrangeMode) onRemove() },
                        onFolderIconClick = { if (!isRearrangeMode) onOpenThisFolder(uri, name) },
                        onCameraClick = { if (!isRearrangeMode) onQuickCameraClick(uri, name) },
                        iconRes = getFolderIcon(uri),
                        availableIcons = availableIcons,
                        onIconSelected = { r -> if (!isRearrangeMode) onIconChange(uri, r) },
                        isDragMode = isRearrangeMode,
                        isDragged = isDraggedItem
                    )
                }
            }
        }

        // Floating overlay pinned to the finger
        if (isDragging && draggedIndex in reordered.indices) {
            val (uri, name, count) = reordered[draggedIndex]
            val overlayY = (fingerYInViewport ?: 0f) - touchOffsetInItem

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(1f)
                    .offset { IntOffset(0, overlayY.roundToInt()) }
            ) {
                FlatFolderHistoryItem(
                    uri = uri,
                    name = name,
                    photoCount = count,
                    isSelected = selectedFolderUri == uri,
                    onSwitch = {},
                    onRemove = {},
                    onFolderIconClick = {},
                    onCameraClick = {},
                    iconRes = getFolderIcon(uri),
                    availableIcons = availableIcons,
                    onIconSelected = {},
                    isDragMode = true,
                    isDragged = true
                )
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
// Updated FlatFolderHistoryItem with drag mode support

@Composable
fun FlatFolderHistoryItem(
    uri: Uri,
    name: String,
    photoCount: Int,
    isSelected: Boolean,
    onSwitch: () -> Unit,
    onRemove: () -> Unit,
    onFolderIconClick: () -> Unit,
    onCameraClick: () -> Unit,
    iconRes: Int,
    availableIcons: List<Int>,
    onIconSelected: (Int) -> Unit,
    isDragMode: Boolean = false,
    isDragged: Boolean = false
) {
    var showMenu by remember { mutableStateOf(false) }
    val animatedBackground by animateColorAsState(
        targetValue = when {
            isDragged -> ThemeColors.AccentPurple.copy(alpha = 0.3f)
            isSelected -> ThemeColors.AccentPurple.copy(alpha = 0.20f)
            else -> ThemeColors.Transparent
        },
        animationSpec = tween(300)
    )
    val animatedElevation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isDragged) 8f else 0f,
        animationSpec = tween(300)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(animatedBackground)
            .graphicsLayer { shadowElevation = animatedElevation }
            .then(
                if (!isDragMode) {
                    Modifier.combinedClickable(
                        onClick = { onSwitch() },
                        onLongClick = { onRemove() }
                    )
                } else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Selection indicator (blue bar on left like in design)
            if (isSelected && !isDragMode) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(56.dp)
                        .background(
                            ThemeColors.AccentPurple,
                            RoundedCornerShape(2.dp)
                        )
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Drag handle in drag mode
            if (isDragMode) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(40.dp)
                        .background(
                            ThemeColors.TextTertiary,
                            RoundedCornerShape(2.dp)
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = stringResource(R.string.cd_drag_handle),
                    tint = ThemeColors.TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Folder icon
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(
                        when {
                            isDragged -> ThemeColors.AccentPurple.copy(alpha = 0.3f)
                            isSelected -> ThemeColors.AccentPurple.copy(alpha = 0.2f)
                            else -> ThemeColors.SurfaceBackground
                        },
                        RoundedCornerShape(12.dp)
                    )
                    .then(
                        if (!isDragMode) {
                            Modifier.combinedClickable(
                                onClick = {},
                                onLongClick = { showMenu = true }
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = stringResource(R.string.cd_folder_options),
                    modifier = Modifier.size(60.dp),
                    tint = ThemeColors.Unspecified
                )

                if (!isDragMode) {
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(onClick = {
                            showMenu = false
                            onFolderIconClick()
                        }) {
                            Text(stringResource(R.string.go_to_folder))
                        }
                        LazyRow(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .width(280.dp)
                                .height(56.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(availableIcons) { res ->
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            if (res == iconRes) ThemeColors.AccentPurple.copy(alpha = 0.3f)
                                            else ThemeColors.NeutralGray.copy(alpha = 0.1f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            showMenu = false
                                            onIconSelected(res)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = res),
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = ThemeColors.Unspecified
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Folder info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 1) Folder Name (Primary Text)
                Text(
                    text = name,
                    style = MaterialTheme.typography.subtitle1.copy(
                        fontSize = 18.sp, // was 16.sp
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold // anchor the row
                    ),
                    color = ThemeColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                // 2) Photo Count (Secondary Text) + 3) Selected slight accent tint
                // Slight greenish tint when selected to connect the row visually (subtle!)
                val countBase = ThemeColors.TextSecondary
                val countColor = if (isSelected)
                    androidx.compose.ui.graphics.lerp(countBase, ThemeColors.AccentGreen, 0.25f) // 25% toward accent
                else
                    countBase

                Text(
                    text = pluralStringResource(R.plurals.photo_count, photoCount, photoCount),
                    style = MaterialTheme.typography.body2.copy(
                        fontSize = 13.sp,           // was 12.sp
                        fontWeight = FontWeight.Normal // Regular (400)
                    ),
                    color = countColor
                )
            }

            // Camera button (hide in drag mode)
            if (!isDragMode && isSelected) {
                Card(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onCameraClick() },
                    shape = RoundedCornerShape(12.dp),
                    backgroundColor = ThemeColors.AccentGreen,
                    elevation = 8.dp
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = stringResource(R.string.cd_quick_camera),
                            tint = ThemeColors.PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

