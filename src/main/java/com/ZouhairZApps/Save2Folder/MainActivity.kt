package com.ZouhairZApps.Save2Folder
import android.app.Activity
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.lifecycleScope
import com.ZouhairZApps.Save2Folder.composables.MainScreenWithCameraRibbon
import com.ZouhairZApps.Save2Folder.ui.theme.Save2FolderTheme
import kotlinx.coroutines.launch
import com.ZouhairZApps.Save2Folder.preview.PreviewRepository
import com.ZouhairZApps.Save2Folder.preview.PreviewViewModel
import com.ZouhairZApps.Save2Folder.composables.DeletePhotosConfirmationDialog
import com.ZouhairZApps.Save2Folder.composables.WelcomeStep
import com.ZouhairZApps.Save2Folder.ui.performInitialSetup
import android.os.Build
import android.os.storage.StorageVolume
import com.ZouhairZApps.Save2Folder.ui.theme.AppTheme
import com.ZouhairZApps.Save2Folder.ui.theme.AppThemeProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf


private var showDeleteConfirmDialog by mutableStateOf(false)
private var pendingDeleteFolderUri by mutableStateOf<Uri?>(null)

class MainActivity : ComponentActivity() {
    private var selectedTheme by mutableStateOf(AppTheme.DEFAULT)
    private var iconRefreshTrigger by mutableStateOf(0)
    private var showHideFoldersDialog by mutableStateOf(false)
    private var showDeleteConfirmDialog by mutableStateOf(false)
    private lateinit var folderScanner: FolderScanner
    private var showUnhideFoldersDialog by mutableStateOf(false)
    private var rootFolderNameState by mutableStateOf("")
    private lateinit var folderHistoryManager: FolderHistoryManager
    private lateinit var photoCountManager: PhotoCountManager
    private lateinit var folderCreator: FolderCreator
    private lateinit var previewViewModel: PreviewViewModel
    private lateinit var folderIconManager: FolderIconManager
    private var setupSelectedIcon by mutableStateOf(R.drawable.ic_folder)

    private var rootFolderUri by mutableStateOf<Uri?>(null)
    private val prefs by lazy { getSharedPreferences("Save2FolderSettings", MODE_PRIVATE) }

    private var animateFolderBox by mutableStateOf(false)
    private var currentFolderUriState by mutableStateOf<Uri?>(null)
    private var selectedFolderPathState by mutableStateOf("")
    private var folderHistoryState by mutableStateOf<List<Triple<Uri, String, Int>>>(emptyList())
    private var showRemoveFoldersDialog by mutableStateOf(false)

    // --- Welcome setup state (Activity-level, not in composables) ---
    private var showSetup by mutableStateOf(false)
    private var setupStep by mutableStateOf(com.ZouhairZApps.Save2Folder.composables.WelcomeStep.NAME)
    private var setupName by mutableStateOf("")
    private var setupBusy by mutableStateOf(false)
    private var setupSuccess by mutableStateOf(false)


    private val setupFolderPickerIntentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
            val pickedUri = result.data?.data ?: return@registerForActivityResult

            // (Optional) keep this; performInitialSetup also takes persistable permission.
            val takeFlags = (result.data?.flags ?: 0) and
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            try {
                contentResolver.takePersistableUriPermission(pickedUri, takeFlags)
            } catch (_: Exception) {
                // ignore if already granted
            }

            // Drive your existing setup flow so the dialog can close
            performInitialSetup(
                context = this,
                pickedUri = pickedUri,
                firstFolderName = setupName.ifBlank { getString(R.string.default_folder_name) },
                onSuccess = { rootUri, firstFolderUri ->
                    rootFolderUri = rootUri
                    currentFolderUriState = firstFolderUri

                    val displayName = DocumentFile.fromTreeUri(this, firstFolderUri)?.name ?: setupName
                    selectedFolderPathState = getString(R.string.folder_prefix, displayName)
                    rootFolderNameState = getString(R.string.app_name)

                    // Set the selected icon for the first folder
                    folderIconManager.setIconForFolder(firstFolderUri, setupSelectedIcon)

                    prefs.edit()
                        .putString("rootFolderUri", rootUri.toString())
                        .putString("folderUri", firstFolderUri.toString())
                        .putBoolean("first_launch", false)
                        .apply()

                    folderHistoryState = folderHistoryManager.getFolderHistory()

                    setupBusy = false
                    setupSuccess = true
                    animateFolderBox = true

                    val hidden = folderScanner.findHiddenFolders(rootUri, folderHistoryState)
                    if (hidden.isNotEmpty()) {
                        showUnhideFoldersDialog = true
                    }
                },
                onError = { msg ->
                    setupBusy = false
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
            )
        }

    private fun isRootFolderValid(uri: Uri?): Boolean {
        if (uri == null) return false

        return try {
            val folder = DocumentFile.fromTreeUri(this, uri)
            folder != null && folder.exists() && folder.canRead()
        } catch (e: Exception) {
            Log.w("MainActivity", "Root folder validation failed", e)
            false
        }
    }

    private fun validateAndCleanupRootFolder() {
        if (!isRootFolderValid(rootFolderUri)) {
            // Root folder is invalid - clear it and reset state
            rootFolderUri = null
            rootFolderNameState = getString(R.string.main_folders)

            // Clear current folder selection
            currentFolderUriState = null
            selectedFolderPathState = getString(R.string.current_folder_not_selected)

            // Clear saved preferences
            prefs.edit()
                .remove("rootFolderUri")
                .remove("folderUri")
                .apply()

            Log.d("MainActivity", "Root folder was invalid - cleared all selections")
        }
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun launchSetupFolderPickerToDcim() {
        val storageManager = getSystemService(Context.STORAGE_SERVICE) as StorageManager
        val volume: StorageVolume = storageManager.primaryStorageVolume
        val intent = volume.createOpenDocumentTreeIntent()

        // Strong hint: single-document URI pointing at DCIM
        val dcimDocumentUri = DocumentsContract.buildDocumentUri(
            "com.android.externalstorage.documents",
            "primary:DCIM"
        )
        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, dcimDocumentUri)

        setupFolderPickerIntentLauncher.launch(intent)
    }

    private fun handleFolderReorder(newOrder: List<Triple<Uri, String, Int>>) {
        // Save the new order using your FolderHistoryManager
        folderHistoryManager.reorderFolders(newOrder)

    }

    // 3) Pre-Android 10 fallback: standard ACTION_OPEN_DOCUMENT_TREE with the same hint
    @Suppress("DEPRECATION")
    private fun launchSetupFolderPickerToDcimPreQ() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            val dcimDocumentUri = DocumentsContract.buildDocumentUri(
                "com.android.externalstorage.documents",
                "primary:DCIM"
            )
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, dcimDocumentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }
        setupFolderPickerIntentLauncher.launch(intent)
    }


    private fun coerceToExistingSave2FolderIfPresent(selectedTree: Uri): Uri {
        val parent = DocumentFile.fromTreeUri(this, selectedTree) ?: return selectedTree
        val child = parent.findFile("Save2Folder")
        return if (child != null && child.isDirectory) {
            Toast.makeText(this, getString(R.string.using_existing_save2folder), Toast.LENGTH_SHORT).show()
            child.uri
        } else {
            selectedTree
        }
    }

    // 4) Convenience wrapper you can call from your UI
    private fun launchSetupFolderPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            launchSetupFolderPickerToDcim()
        } else {
            launchSetupFolderPickerToDcimPreQ()
        }
    }
    private fun handlePhotoTap(photoIndex: Int) {
        previewViewModel.enterFullScreenMode(photoIndex)
    }

    private fun exitFullScreenMode() {
        previewViewModel.exitFullScreenMode()
    }

    private fun toggleSelectMode() {
        previewViewModel.toggleSelectMode()
    }

    // Update your existing toggleEditMode method to handle select mode:
    private fun exitEditMode() {
        // If currently in edit, this will exit; otherwise it enters (so guard it)
        if (previewViewModel.editState.value.isEditMode) {
            previewViewModel.toggleEditMode(null)
        }
        if (previewViewModel.editState.value.isSelectModeActive) {
            previewViewModel.toggleSelectMode()
        }
    }



    private val folderPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            // keep your persistable permission code...
            applicationContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )

            val effectiveRoot = coerceToExistingSave2FolderIfPresent(uri)   // 👈 NEW

            rootFolderUri = effectiveRoot
            currentFolderUriState = effectiveRoot

            prefs.edit()
                .putString("folderUri", effectiveRoot.toString())
                .putString("rootFolderUri", effectiveRoot.toString())
                .apply()

            createNoMediaFileIfNeeded(effectiveRoot)
            val folderName = DocumentFile.fromTreeUri(this, effectiveRoot)?.name ?: getString(R.string.unknown_folder)
            selectedFolderPathState = getString(R.string.folder_prefix, folderName)
            if (rootFolderUri != null) {
                val hidden = folderScanner.findHiddenFolders(rootFolderUri!!, folderHistoryState)
                if (hidden.isNotEmpty()) {
                    showUnhideFoldersDialog = true
                }
            }
            animateFolderBox = true
            rootFolderNameState = folderName
        }
    }
    private val setupFolderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { pickedUri ->
        setupBusy = true
        performInitialSetup(
            context = this,
            pickedUri = pickedUri, // <- CORRECT: Now matches the function definition
            firstFolderName = setupName.ifBlank { getString(R.string.default_folder_name) },
            onSuccess = { rootUri, firstFolderUri ->
                // ✅ Reuse your existing fields (adjust names if needed)
                rootFolderUri = rootUri
                currentFolderUriState = firstFolderUri

                val displayName = DocumentFile.fromTreeUri(this, firstFolderUri)?.name
                    ?: setupName
                selectedFolderPathState = getString(R.string.folder_prefix, displayName)
                rootFolderNameState = getString(R.string.app_name)

                // Persist root and first folder URIs and mark setup complete
                prefs.edit()
                    .putString("rootFolderUri", rootUri.toString())
                    .putString("folderUri", firstFolderUri.toString())
                    .putBoolean("first_launch", false)
                    .apply()

                // If you keep a cached list:
                folderHistoryState = folderHistoryManager.getFolderHistory()

                setupBusy = false
                setupSuccess = true
                // If you have this animation flag:
                animateFolderBox = true
            },
            onError = { msg ->
                setupBusy = false
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                showSetup = false
                getSharedPreferences("Save2FolderSettings", Context.MODE_PRIVATE)
                    .edit().putBoolean("first_launch", false).apply()
            }
        )
    }


    override fun onResume() {
        super.onResume()

        // FIRST: Validate root folder before doing anything else
        validateAndCleanupRootFolder()

        // Only proceed with other operations if root folder is valid
        if (rootFolderUri != null) {
            syncFolderHistoryWithRoot()
            updateFolderCounts()
        }

        // Refresh photo preview when returning to app
        currentFolderUriState?.let { folderUri ->
            previewViewModel.onFolderResumed(folderUri)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
    }
    @SuppressLint("StateFlowValueCalledInComposition")
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d("MainActivity", "onCreate called")
        super.onCreate(savedInstanceState)

        folderHistoryManager = FolderHistoryManager(this)
        folderHistoryState = folderHistoryManager.getFolderHistory()
        photoCountManager = PhotoCountManager(this)
        folderCreator = FolderCreator()
        folderScanner = FolderScanner(this)
        folderIconManager = FolderIconManager(this)
        val previewRepository = PreviewRepository(this)
        previewViewModel = PreviewViewModel(previewRepository, this)  // Pass 'this' as context

        val savedTheme = prefs.getString("selected_theme", AppTheme.DEFAULT.name)
        selectedTheme = try {
            AppTheme.valueOf(savedTheme ?: AppTheme.DEFAULT.name)
        } catch (e: IllegalArgumentException) {
            AppTheme.DEFAULT
        }

        val prefs = getSharedPreferences("Save2FolderSettings", MODE_PRIVATE)
        val savedUriString = prefs.getString("folderUri", null)
        val savedRootUriString = prefs.getString("rootFolderUri", null)
        showSetup = prefs.getBoolean("first_launch", true)

        rootFolderNameState = getString(R.string.main_folders)
        selectedFolderPathState = getString(R.string.current_folder_not_selected)

        // RESTORE ROOT FOLDER URI
        if (savedRootUriString != null) {
            try {
                rootFolderUri = Uri.parse(savedRootUriString)
                val rootFolderName = DocumentFile.fromTreeUri(this, rootFolderUri!!)?.name ?: getString(R.string.unknown_folder)
                rootFolderNameState = rootFolderName
            } catch (e: Exception) {
                Log.e("MainActivity", "Error parsing saved root URI", e)
                rootFolderUri = null
                rootFolderNameState = getString(R.string.main_folders)
            }
        } else {
            setInitialRootFolderName()
        }

        if (savedRootUriString != null) {
            try {
                val tempUri = Uri.parse(savedRootUriString)
                if (isRootFolderValid(tempUri)) {
                    rootFolderUri = tempUri
                    val rootFolderName = DocumentFile.fromTreeUri(this, rootFolderUri!!)?.name ?: getString(R.string.unknown_folder)
                    rootFolderNameState = rootFolderName
                } else {
                    // Invalid root folder - clear it
                    prefs.edit().remove("rootFolderUri").remove("folderUri").apply()
                    rootFolderUri = null
                    rootFolderNameState = getString(R.string.main_folders)
                    currentFolderUriState = null
                    selectedFolderPathState = getString(R.string.current_folder_not_selected)
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error parsing saved root URI", e)
                rootFolderUri = null
                rootFolderNameState = getString(R.string.main_folders)
            }
        } else {
            setInitialRootFolderName()
        }
        if (savedUriString != null) {
            try {
                val savedUri = Uri.parse(savedUriString)
                currentFolderUriState = savedUri
                if (savedUri.scheme == "content" && savedUri.authority?.contains("documents") == true) {
                    val folderName = DocumentFile.fromTreeUri(this, savedUri)?.name ?: getString(R.string.unknown_folder)
                    selectedFolderPathState = getString(R.string.folder_prefix, folderName)
                } else {
                    Log.w("MainActivity", "Invalid folder URI format: $savedUriString")
                    prefs.edit().remove("folderUri").apply()
                    selectedFolderPathState = getString(R.string.current_folder_not_selected)
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error parsing saved URI", e)
                selectedFolderPathState = getString(R.string.error_invalid_folder)
            }
        }

        setContent {
            AppThemeProvider(theme = AppTheme.DEFAULT) {

                    if (showDeleteConfirmDialog) {
                        DeletePhotosConfirmationDialog(
                            photoCount = previewViewModel.editState.value.selectedPhotos.size,
                            onConfirm = {
                                showDeleteConfirmDialog = false
                                // Trigger the actual delete by calling onDeleteSelected again
                                pendingDeleteFolderUri?.let { folderUri ->
                                    // This will now execute the delete logic
                                    lifecycleScope.launch {
                                        // Directly execute your existing logic here or call a function
                                        val actualFolderUri = pendingDeleteFolderUri!!
                                        pendingDeleteFolderUri = null

                                        // YOUR EXISTING LOGIC BLOCK AGAIN
                                        val selectedCount =
                                            previewViewModel.editState.value.selectedPhotos.size

                                        val folderIndex =
                                            folderHistoryState.indexOfFirst { it.first == actualFolderUri }
                                        if (folderIndex != -1 && selectedCount > 0) {
                                            val updatedList = folderHistoryState.toMutableList()
                                            val oldFolderData = updatedList[folderIndex]
                                            val newCount = maxOf(0, oldFolderData.third - selectedCount)
                                            updatedList[folderIndex] = Triple(
                                                oldFolderData.first,
                                                oldFolderData.second,
                                                newCount
                                            )
                                            folderHistoryState = updatedList
                                            folderHistoryManager.updateCountInHistory(
                                                actualFolderUri,
                                                newCount
                                            )
                                        }

                                        val resultFlow =
                                            previewViewModel.deleteSelectedPhotos(actualFolderUri)
                                        resultFlow.collect { result ->
                                            result?.let {
                                                val message = when {
                                                    it.deletedCount > 0 && it.failedCount == 0 ->
                                                        resources.getQuantityString(
                                                            R.plurals.photos_deleted,
                                                            it.deletedCount,
                                                            it.deletedCount
                                                        )

                                                    it.deletedCount > 0 && it.failedCount > 0 ->
                                                        getString(
                                                            R.string.photos_deleted_failed,
                                                            it.deletedCount,
                                                            it.failedCount
                                                        )

                                                    else -> getString(R.string.failed_to_delete_photos)
                                                }
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    message,
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                }
                            },
                            onDismiss = {
                                showDeleteConfirmDialog = false
                                pendingDeleteFolderUri = null
                            }
                        )
                    }
                    MainScreenWithCameraRibbon(
                        selectedFolderPath = selectedFolderPathState,
                        onShowHideFolders = { showHideFoldersDialog = true },
                        onSelectFolderClick = { launchSetupFolderPicker() },
                        // ⛔ remove this if your composable signature no longer has it:
                        // onOpenFolderClick = { openSelectedFolder() },

                        triggerAnimation = animateFolderBox,
                        onFolderReorder = { newOrder -> handleFolderReorder(newOrder) },

                        // --- dialogs (make sure each appears ONCE) ---
                        showHideFoldersDialog = showHideFoldersDialog,
                        onDismissHideDialog = { showHideFoldersDialog = false },

                        onAnimationDone = { animateFolderBox = false },

                        folderHistory = folderHistoryState,
                        onHideFolders = { foldersToHide ->
                            hideFolders(foldersToHide)
                            showHideFoldersDialog = false
                        },

                        onRemoveFolder = { uri ->
                            lifecycleScope.launch {
                                val success = folderScanner.removeFolder(uri)
                                if (success) {
                                    folderHistoryManager.removeFolderFromHistory(uri)
                                    folderHistoryState = folderHistoryManager.getFolderHistory()
                                    if (uri == currentFolderUriState) {
                                        if (rootFolderUri != null) switchToFolder(
                                            rootFolderUri!!,
                                            rootFolderNameState
                                        )
                                        else {
                                            prefs.edit().remove("folderUri").apply()
                                            selectedFolderPathState =
                                                getString(R.string.current_folder_not_selected)
                                            currentFolderUriState = null
                                        }
                                    }
                                    Toast.makeText(
                                        this@MainActivity,
                                        getString(R.string.folder_deleted_success),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        this@MainActivity,
                                        getString(R.string.failed_to_delete_folder),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onSwitchToFolder = { uri: Uri, name: String -> switchToFolder(uri, name) },

                        // ✅ NEW: do switch → then open, reusing your existing logic.
                        onOpenThisFolder = { uri: Uri, name: String ->
                            switchToFolder(uri, name)
                            openSelectedFolder()
                        },
                        getFolderIcon = { uri ->
                            // Use the trigger to force recomposition when icons change
                            iconRefreshTrigger // This ensures the composable recomposes when trigger changes
                            folderIconManager.getIconForFolder(uri)
                        },
                        onIconChange = { uri, resId ->
                            folderIconManager.setIconForFolder(uri, resId)
                            // Trigger UI refresh by changing the trigger value
                            iconRefreshTrigger++
                        },
                        availableIcons = folderIconManager.icons,

                        onAddFolder = {},
                        onCreateFolder = { folderName -> createNewFolder(folderName) },
                        rootFolderName = rootFolderNameState,
                        onRootFolderClick = { switchToRootFolder() },
                        rootFolderUri = rootFolderUri,
                        currentFolderUri = currentFolderUriState,

                        // keep if your composable still has it; otherwise remove this arg
                        onPhotoTaken = { photoUri: Uri -> handlePhotoTaken(photoUri) },

                        // --- UNHIDE dialog set (each only once) ---
                        onShowUnhideFolders = { showUnhideFoldersDialog = true },
                        showUnhideFoldersDialog = showUnhideFoldersDialog,
                        onDismissUnhideDialog = { showUnhideFoldersDialog = false },
                        onUnhideFolders = { foldersToUnhide ->
                            unhideFolders(foldersToUnhide)
                            showUnhideFoldersDialog = false
                        },

                        onRearrangeFolders = { /* rearrange logic placeholder */ },

                        // --- ViewModel & edit actions ---
                        previewViewModel = previewViewModel,
                        onToggleEditMode = { folderUri: Uri? ->
                            if (folderUri == null) {
                                Toast.makeText(
                                    this@MainActivity,
                                    getString(R.string.please_select_folder_first),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                previewViewModel.toggleEditMode(folderUri)
                            }
                        },
                        onTogglePhotoSelection = { photoUri: Uri ->
                            previewViewModel.togglePhotoSelection(photoUri)
                        },
                        onClearSelection = { previewViewModel.clearSelection() },
                        onDeleteSelected = { folderUri: Uri ->
                            if (pendingDeleteFolderUri != null && !showDeleteConfirmDialog) {
                                val actualFolderUri = pendingDeleteFolderUri!!
                                pendingDeleteFolderUri = null
                                lifecycleScope.launch {
                                    val selectedCount =
                                        previewViewModel.editState.value.selectedPhotos.size
                                    val folderIndex =
                                        folderHistoryState.indexOfFirst { it.first == actualFolderUri }
                                    if (folderIndex != -1 && selectedCount > 0) {
                                        val updatedList = folderHistoryState.toMutableList()
                                        val oldFolderData = updatedList[folderIndex]
                                        val newCount = maxOf(0, oldFolderData.third - selectedCount)
                                        updatedList[folderIndex] = Triple(
                                            oldFolderData.first,
                                            oldFolderData.second,
                                            newCount
                                        )
                                        folderHistoryState = updatedList
                                        folderHistoryManager.updateCountInHistory(
                                            actualFolderUri,
                                            newCount
                                        )
                                    }
                                    val resultFlow =
                                        previewViewModel.deleteSelectedPhotos(actualFolderUri)
                                    resultFlow.collect { result ->
                                        result?.let {
                                            val msg = when {
                                                it.deletedCount > 0 && it.failedCount == 0 -> resources.getQuantityString(
                                                    R.plurals.photos_deleted,
                                                    it.deletedCount,
                                                    it.deletedCount
                                                )

                                                it.deletedCount > 0 && it.failedCount > 0 -> getString(
                                                    R.string.photos_deleted_failed,
                                                    it.deletedCount,
                                                    it.failedCount
                                                )

                                                else -> getString(R.string.failed_to_delete_photos)
                                            }
                                            Toast.makeText(
                                                this@MainActivity,
                                                msg,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            } else {
                                if (previewViewModel.editState.value.selectedPhotos.isNotEmpty()) {
                                    pendingDeleteFolderUri = folderUri
                                    showDeleteConfirmDialog = true
                                }
                            }
                        },


                        // --- full-screen viewer ---
                        onPhotoTap = { index: Int -> handlePhotoTap(index) },
                        onExitFullScreen = { exitFullScreenMode() },
                        onToggleSelectMode = { toggleSelectMode() },


                        // keep at end to avoid argument shifts
                        folderScanner = folderScanner,
                        showSetupDialog = showSetup,
                        setupStep = setupStep,
                        setupFirstFolderName = setupName,
                        setupSelectedIcon = setupSelectedIcon,
                        setupAvailableIcons = folderIconManager.icons,
                        isSetupBusy = setupBusy,
                        showSetupSuccess = setupSuccess,
                        onSetupNameChange = { setupName = it },
                        onSetupIconSelected = { setupSelectedIcon = it },
                        onSetupContinueFromName = { setupStep = WelcomeStep.ICON },
                        onSetupContinueFromIcon = { setupStep = WelcomeStep.PERMISSION },
                        onSetupBackToName = { setupStep = WelcomeStep.NAME },
                        onSetupBackToIcon = { setupStep = WelcomeStep.ICON },
                        onSetupAllowAccessClick = { launchSetupFolderPicker() },
                        onSetupDone = {
                            showSetup = false
                            prefs.edit().putBoolean("first_launch", false).apply()
                            Toast.makeText(
                                this,
                                getString(
                                    R.string.save2folder_ready,
                                    setupName.ifBlank { getString(R.string.default_folder_name) }),
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        onSetupDismiss = {
                            showSetup = false
                            getSharedPreferences("Save2FolderSettings", Context.MODE_PRIVATE)
                                .edit().putBoolean("first_launch", false).apply()
                        },
                        onSetupSkip = {
                            when (setupStep) {
                                WelcomeStep.NAME -> setupStep = WelcomeStep.ICON
                                WelcomeStep.ICON -> setupStep = WelcomeStep.PERMISSION
                                else -> {
                                    showSetup = false
                                    prefs.edit().putBoolean("first_launch", false).apply()
                                    Toast.makeText(
                                        this,
                                        getString(R.string.setup_skipped_message),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        showDeleteConfirmDialog = showDeleteConfirmDialog,
                        onDismissDeleteDialog = {
                            showDeleteConfirmDialog = false
                            pendingDeleteFolderUri = null
                        }

                    )


                }

            
        }
    }
    private fun changeTheme(newTheme: AppTheme) {
        selectedTheme = newTheme
        // Save the preference
        prefs.edit().putString("selected_theme", newTheme.name).apply()
    }
    private fun syncFolderHistoryWithRoot() {
        if (rootFolderUri == null) return

        lifecycleScope.launch {
            try {
                val (syncedHistory, removedFolders) = folderScanner.syncFolderHistory(
                    rootFolderUri!!,
                    folderHistoryState
                )

                if (removedFolders.isNotEmpty()) {
                    Log.d("MainActivity", "Found ${removedFolders.size} orphaned folders in history")

                    // Remove orphaned folders from history
                    removedFolders.forEach { (uri, name, _) ->
                        folderHistoryManager.removeFolderFromHistory(uri)
                        Log.d("MainActivity", "Removed orphaned folder from history: $name")
                    }

                    // Update UI state
                    folderHistoryState = folderHistoryManager.getFolderHistory()

                    // Check if current folder was removed
                    val currentFolderUriString = prefs.getString("folderUri", null)
                    if (currentFolderUriString != null) {
                        val currentUri = Uri.parse(currentFolderUriString)
                        val wasCurrentFolderRemoved = removedFolders.any { it.first == currentUri }

                        if (wasCurrentFolderRemoved) {
                            // Switch to root folder or clear selection
                            if (rootFolderUri != null) {
                                switchToFolder(rootFolderUri!!, rootFolderNameState)
                            } else {
                                prefs.edit().remove("folderUri").apply()
                                selectedFolderPathState = getString(R.string.current_folder_not_selected)
                                currentFolderUriState = null
                            }
                        }
                    }

                    if (removedFolders.size == 1) {
                        Toast.makeText(
                            this@MainActivity,
                            getString(R.string.removed_deleted_folder, removedFolders.first().second),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            getString(R.string.removed_deleted_folders, removedFolders.size),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error syncing folder history", e)
            }
        }
    }

    private fun removeFoldersFromStorage(foldersToRemove: List<Pair<Uri, String>>) {
        lifecycleScope.launch {
            var successCount = 0
            var failCount = 0

            foldersToRemove.forEach { (uri, name) ->
                try {
                    val success = folderScanner.removeFolder(uri)
                    if (success) {
                        // Remove from history
                        folderHistoryManager.removeFolderFromHistory(uri)
                        successCount++

                        // Check if we removed the currently selected folder
                        if (uri == currentFolderUriState) {
                            // Switch to root folder
                            if (rootFolderUri != null) {
                                switchToFolder(rootFolderUri!!, rootFolderNameState)
                            } else {
                                prefs.edit().remove("folderUri").apply()
                                selectedFolderPathState = getString(R.string.current_folder_not_selected)
                                currentFolderUriState = null
                            }
                        }
                    } else {
                        failCount++
                    }
                } catch (e: Exception) {
                    Log.e("MainActivity", "Error removing folder: $name", e)
                    failCount++
                }
            }

            folderHistoryState = folderHistoryManager.getFolderHistory()

            // Show result toast
            if (successCount > 0) {
                Toast.makeText(
                    this@MainActivity,
                    resources.getQuantityString(R.plurals.folders_deleted_success, successCount, successCount),
                    Toast.LENGTH_SHORT
                ).show()
            }
            if (failCount > 0) {
                Toast.makeText(
                    this@MainActivity,
                    resources.getQuantityString(R.plurals.folders_deleted_failed, failCount, failCount),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    private fun hideFolders(foldersToHide: List<Pair<Uri, String>>) {
        foldersToHide.forEach { (uri, name) ->
            // Remove each folder from the history
            folderHistoryManager.removeFolderFromHistory(uri)
        }

        // Refresh the UI state
        folderHistoryState = folderHistoryManager.getFolderHistory()

        // If we hid the currently selected folder, reset selection
        val prefs = getSharedPreferences("Save2FolderSettings", MODE_PRIVATE)
        val currentFolderUriString = prefs.getString("folderUri", null)
        if (currentFolderUriString != null) {
            val currentUri = Uri.parse(currentFolderUriString)
            val wasCurrentFolderHidden = foldersToHide.any { it.first == currentUri }

            if (wasCurrentFolderHidden) {
                // Clear the current folder selection
                prefs.edit().remove("folderUri").apply()
                selectedFolderPathState = getString(R.string.current_folder_not_selected)
                currentFolderUriState = null

                // If there are other folders in history, we could optionally switch to the first one
                if (folderHistoryState.isNotEmpty()) {
                    val firstFolder = folderHistoryState.first()
                    switchToFolder(firstFolder.first, firstFolder.second)
                }
            }
        }

        Toast.makeText(
            this,
            resources.getQuantityString(R.plurals.folders_hidden, foldersToHide.size, foldersToHide.size),
            Toast.LENGTH_SHORT
        ).show()
    }
    private fun unhideFolders(foldersToUnhide: List<Pair<Uri, String>>) {
        lifecycleScope.launch {
            // Process folders in the order they were selected
            for ((uri, name) in foldersToUnhide) {

                folderHistoryManager.addFolderToHistoryBottom(uri, name)
                // Get actual photo count immediately
                val photoCount = photoCountManager.refreshCount(uri)
                folderHistoryManager.updateCountInHistory(uri, photoCount)
            }
            // Refresh the UI state once at the end
            folderHistoryState = folderHistoryManager.getFolderHistory()
            iconRefreshTrigger++
        }
    }




    private fun setInitialRootFolderName() {
        val history = folderHistoryManager.getFolderHistory()
        if (history.isNotEmpty()) {
            rootFolderNameState = history.last().second // Set once and never change
        }
    }

    private fun handlePhotoTaken(photoUri: Uri) {
        // Update photo count immediately
        currentFolderUriState?.let { folderUri ->
            photoCountManager.incrementCount(folderUri)
            folderHistoryManager.updateFolderCountImmediately(folderUri)

            // Update UI state immediately
            val folderIndex = folderHistoryState.indexOfFirst { it.first == folderUri }
            if (folderIndex != -1) {
                val updatedList = folderHistoryState.toMutableList()
                val oldFolderData = updatedList[folderIndex]
                updatedList[folderIndex] = Triple(
                    oldFolderData.first,
                    oldFolderData.second,
                    oldFolderData.third + 1
                )
                folderHistoryState = updatedList
            }
        }
    }

    private fun switchToFolder(uri: Uri, folderName: String) {
        if (rootFolderUri != null && uri == rootFolderUri) {
            Toast.makeText(this, getString(R.string.pick_subfolder), Toast.LENGTH_SHORT).show()
            return
        }
        val prefs = getSharedPreferences("Save2FolderSettings", MODE_PRIVATE)
        val newFolderPathState = getString(R.string.folder_prefix, folderName)
        if (rootFolderUri != null && !folderScanner.folderExists(uri)) {
            Toast.makeText(this, getString(R.string.folder_no_longer_exists), Toast.LENGTH_SHORT).show()

            // Remove it from history so it disappears immediately
            folderHistoryManager.removeFolderFromHistory(uri)
            folderHistoryState = folderHistoryManager.getFolderHistory()

            // If it was the current folder, clear selection
            if (currentFolderUriState == uri) {
                prefs.edit().remove("folderUri").apply()
                selectedFolderPathState = getString(R.string.current_folder_not_selected)
                currentFolderUriState = null
            }
            return
        }
        if (selectedFolderPathState != newFolderPathState) {
            prefs.edit().putString("folderUri", uri.toString()).apply()
            selectedFolderPathState = newFolderPathState
            animateFolderBox = true


            // STEP 1: Keep list order — do not move the item
            folderHistoryManager.ensureFolderPreserveOrder(uri, folderName)
            folderHistoryState = folderHistoryManager.getFolderHistory()

            // STEP 2: Background Count Refinement
            folderHistoryManager.updateFolderCountInBackground(uri)
            currentFolderUriState = uri
        }
    }

    private fun switchToRootFolder() {
        // Debugging Line: Confirm the function is being called
        Log.d("SwitchToRootFolder", "Function called.")

        if (rootFolderUri != null) {
            // Debugging Line: Show the original URI we are trying to open
            Log.d("SwitchToRootFolder", "Attempting to open root URI: $rootFolderUri")

            try {
                // THE FIX: Convert the general tree URI into a specific document URI.
                // This is what file manager apps need to open the correct folder.
                val documentUri = DocumentsContract.buildDocumentUriUsingTree(
                    rootFolderUri,
                    DocumentsContract.getTreeDocumentId(rootFolderUri)
                )
                // Debugging Line: Show the newly converted, specific URI
                Log.d("SwitchToRootFolder", "Converted to Document URI: $documentUri")

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    // Use the corrected document URI here
                    setDataAndType(documentUri, "vnd.android.document/directory")
                    // Grant permissions for the file manager to access it
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                }

                // Debugging Line: Show the final intent being sent
                Log.d("SwitchToRootFolder", "Starting activity with intent: $intent")
                startActivity(intent)

            } catch (e: ActivityNotFoundException) {
                // This error means no app on the phone can handle this request.
                Log.e("SwitchToRootFolder", "No file manager app found to open the folder.", e)
                Toast.makeText(this, getString(R.string.install_file_manager), Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                // This is a catch-all for other potential issues (e.g., permission problems).
                Log.e("SwitchToRootFolder", "An unexpected error occurred when opening the root folder.", e)
                Toast.makeText(this, getString(R.string.error_opening_folder), Toast.LENGTH_SHORT).show()
            }
        } else {
            // This part of your logic was correct and handles when no root is selected.
            Log.w("SwitchToRootFolder", "rootFolderUri is null. Prompting user to select a folder.")
            Toast.makeText(this, getString(R.string.no_root_folder_selected_message), Toast.LENGTH_SHORT).show()
            folderPickerLauncher.launch(null)
        }
    }


    private fun openSelectedFolder() {
        val prefs = getSharedPreferences("Save2FolderSettings", MODE_PRIVATE)
        val folderUriString = prefs.getString("folderUri", null)

        if (folderUriString != null) {
            try {
                val folderUri = Uri.parse(folderUriString)
                val intent = Intent(Intent.ACTION_VIEW)
                intent.setDataAndType(folderUri, "vnd.android.document/directory")
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, getString(R.string.no_app_to_open_folder), Toast.LENGTH_SHORT).show()
                Log.e("MainActivity", "Failed to find activity to open folder", e)
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.error_opening_folder), Toast.LENGTH_SHORT).show()
                Log.e("MainActivity", "Error opening folder", e)
            }
        } else {
            // If no current folder is selected, open the root folder instead
            switchToRootFolder()
        }
    }


    private fun createNewFolder(folderName: String) {
        // Check if we have a root folder URI
        if (rootFolderUri == null) {
            Toast.makeText(this, getString(R.string.select_main_directory_first), Toast.LENGTH_LONG).show()
            folderPickerLauncher.launch(null)
            return
        }
        try {
            // Use the ACTUAL root folder URI, not from history
            val parentFolder = DocumentFile.fromTreeUri(this, rootFolderUri!!)

            if (parentFolder == null || !parentFolder.canWrite()) {
                Toast.makeText(this, getString(R.string.cannot_write_root_folder), Toast.LENGTH_SHORT).show()
                return
            }
            // Create the subfolder inside the ROOT folder
            val newSubFolder = folderCreator.createFolder(folderName, parentFolder)

            if (newSubFolder != null) {
                // SUCCESS! Now properly select the new folder
                val newFolderUri = newSubFolder.uri

                // ✅ FIX 1: Actually update currentFolderUriState
                currentFolderUriState = newFolderUri

                // ✅ FIX 2: Update SharedPreferences immediately
                val prefs = getSharedPreferences("Save2FolderSettings", MODE_PRIVATE)
                prefs.edit().putString("folderUri", newFolderUri.toString()).apply()

                // ✅ FIX 3: Update the selected folder path display
                selectedFolderPathState = getString(R.string.folder_prefix, folderName)

                // Create .nomedia file
                createNoMediaFileIfNeeded(newFolderUri)

                folderHistoryManager.addFolderToHistoryImmediately(newFolderUri, folderName)
                folderHistoryState = folderHistoryManager.getFolderHistory()

                // Trigger animation
                animateFolderBox = true

                // Update count in background
                folderHistoryManager.updateFolderCountInBackground(newFolderUri)

                // ✅ FIX 4: Update toast message to be accurate
                Toast.makeText(this, getString(R.string.folder_created_selected, folderName), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.failed_to_create_folder), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in createNewFolder", e)
            Toast.makeText(this, getString(R.string.an_error_occurred), Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFolderCounts() {
        lifecycleScope.launch {
            // Create a new list to hold the updated items
            val refreshedHistory = folderHistoryManager.getFolderHistory().map { (uri, name, _) ->
                // For each item, get a fresh count
                val newCount = photoCountManager.refreshCount(uri)
                // Persist this new count individually using our new function
                folderHistoryManager.updateCountInHistory(uri, newCount)
                // Return the new Triple for our UI list
                Triple(uri, name, newCount)
            }
            // Update the UI state with the fully refreshed list
            folderHistoryState = refreshedHistory
            Log.d("MainActivity", "All folder counts have been refreshed.")
        }
    }

    /**
     * A helper function that performs a deep, recursive search for a ".nomedia" file.
     * Returns true if the file is found in the current folder or any subfolder.
     */
    private fun createNoMediaFileIfNeeded(folderUri: Uri) {
        try {
            val selectedFolder = DocumentFile.fromTreeUri(this, folderUri)
            if (selectedFolder != null && selectedFolder.exists() && selectedFolder.isDirectory) {

                // Perform a simple, direct check ONLY in the selected folder.
                val noMediaFile = selectedFolder.findFile(".nomedia")

                // If the file is not found directly in this folder...
                if (noMediaFile == null) {
                    // ...try to create it.
                    val newFile = selectedFolder.createFile("application/octet-stream", ".nomedia")

                    if (newFile != null && newFile.exists()) {
                        Log.d("MainActivity", ".nomedia file created in selected folder: ${selectedFolder.name}")
                    } else {
                        // File creation failed, likely a restricted system folder.
                        Log.w("MainActivity", "Failed to create .nomedia file in ${selectedFolder.name}.")
                        val toastMessage = getString(R.string.nomedia_warning)
                        Toast.makeText(this, toastMessage, Toast.LENGTH_LONG).show()
                    }
                } else {
                    // The file already exists in this specific folder, so we do nothing.
                    Log.d("MainActivity", ".nomedia file already exists in the selected folder. No action taken.")
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error during .nomedia check", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        photoCountManager.cleanup()
    }
}