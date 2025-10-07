package com.ZouhairZApps.Save2Folder.preview

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ZouhairZApps.Save2Folder.PhotoCountManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class PhotoPreviewState(
    val isExpanded: Boolean = false,
    val thumbnails: List<Uri> = emptyList(),
    val isLoading: Boolean = false,
    val hasMore: Boolean = false,
    val currentPage: Int = 0,
    val isFullScreenMode: Boolean = false,
    val currentPhotoIndex: Int = 0,
    val totalCountInFolder: Int = 0
)

class PreviewViewModel(
    private val previewRepository: PreviewRepository,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoPreviewState())
    val uiState: StateFlow<PhotoPreviewState> = _uiState.asStateFlow()

    private val photoCountManager = PhotoCountManager(context)

    private val photoDeleteRepository = PhotoDeleteRepository(context)
    private val _editState = MutableStateFlow(PhotoEditState())
    val editState: StateFlow<PhotoEditState> = _editState.asStateFlow()

    private var loadingJob: Job? = null
    private var currentFolderUri: Uri? = null

    companion object {
        private const val PAGE_SIZE = 60
        private const val MAX_DISPLAY_COUNT = 500
    }

    fun enterFullScreenMode(photoIndex: Int) {
        _uiState.value = _uiState.value.copy(
            isFullScreenMode = true,
            currentPhotoIndex = photoIndex
        )
    }

    fun exitFullScreenMode() {
        _uiState.value = _uiState.value.copy(
            isFullScreenMode = false,
            currentPhotoIndex = 0
        )
    }

    // Select mode methods for full-screen viewer
    fun toggleSelectMode() {
        val currentEditState = _editState.value
        _editState.value = currentEditState.copy(
            isSelectModeActive = !currentEditState.isSelectModeActive
        )

        // Clear selection when exiting select mode
        if (currentEditState.isSelectModeActive) {
            clearSelection()
        }
    }

    fun toggleExpansion(folderUri: Uri) {
        val currentState = _uiState.value
        val isDifferentFolder = currentFolderUri != folderUri

        if (currentState.isExpanded && !isDifferentFolder) {
            // Same folder, just collapse
            collapse()
        } else {
            // Either expanding for first time or switching to different folder
            expand(folderUri)
        }
    }

    private fun expand(folderUri: Uri) {
        val isDifferentFolder = currentFolderUri != folderUri
        _uiState.value = _uiState.value.copy(isExpanded = true)

        // Load photos when expanding, especially for different folders
        if (isDifferentFolder || _uiState.value.thumbnails.isEmpty()) {
            loadPhotos(folderUri, refresh = false) // Initial load, not refresh
        } else {
            // NEW: Trigger silent pass for same folder expansion
            refreshPhotosWithSilentPass(folderUri)
        }
    }

    private fun collapse() {
        _uiState.value = _uiState.value.copy(isExpanded = false)
        loadingJob?.cancel()
    }

    fun refreshPhotos(folderUri: Uri) {
        // OPTIMIZED: Use incremental refresh instead of full rescan
        if (_uiState.value.isExpanded) {
            loadPhotos(folderUri, refresh = true) // This will be incremental
        }
    }

    /**
     * Triggers a two-step refresh for newly selected folders.
     * First pass shows the loading indicator, second pass runs silently
     * to ensure the preview strip is fully up to date.
     */
    fun refreshPhotosWithSilentPass(folderUri: Uri) {
        if (_uiState.value.isExpanded) {
            loadPhotos(folderUri, refresh = true, showLoading = true)
            loadingJob?.invokeOnCompletion {
                loadPhotos(folderUri, refresh = true, showLoading = false)
            }
        }
    }

    fun loadMorePhotos() {
        currentFolderUri?.let { uri ->
            val currentState = _uiState.value
            if (!currentState.isLoading && currentState.hasMore) {
                loadPhotos(uri, refresh = false)
            }
        }
    }

    fun onFolderResumed(folderUri: Uri) {
        viewModelScope.launch {
            // Only refresh if the strip is expanded; otherwise do nothing (matches refreshPhotos behavior)
            if (uiState.value.isExpanded) {
                val changed = try {
                    previewRepository.hasChangesInFolder(folderUri)
                } catch (_: Exception) {
                    true
                }
                if (changed) {
                    refreshPhotos(folderUri)
                }
            }
        }
    }

    private fun loadPhotos(folderUri: Uri, refresh: Boolean, showLoading: Boolean = true) {
        loadingJob?.cancel()
        currentFolderUri = folderUri

        if (showLoading) {
            if (refresh) {
                // For refresh, don't clear thumbnails - just show loading
                _uiState.value = _uiState.value.copy(isLoading = true)
            } else {
                // For initial load or folder change, clear and show loading
                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    thumbnails = if (currentFolderUri != folderUri) emptyList() else _uiState.value.thumbnails,
                    currentPage = 0,
                    hasMore = false
                )
            }
        }

        loadingJob = viewModelScope.launch {
            try {
                val currentState = _uiState.value
                val offset = if (refresh) 0 else currentState.thumbnails.size
                val limit = if (refresh) PAGE_SIZE + currentState.thumbnails.size else PAGE_SIZE

                // OPTIMIZED: Pass refresh flag to repository
                val result = previewRepository.loadPhotos(folderUri, offset, limit, refresh)

                if (refresh && result.newPhotosOnly.isNotEmpty()) {
                    val updatedThumbnails = (result.newPhotosOnly + currentState.thumbnails)
                        .distinct()
                        .take(MAX_DISPLAY_COUNT)

                    val cappedTotal = minOf(result.totalCount, MAX_DISPLAY_COUNT)

                    _uiState.value = currentState.copy(
                        thumbnails = updatedThumbnails,
                        isLoading = false,
                        hasMore = updatedThumbnails.size < cappedTotal,
                        totalCountInFolder = result.totalCount
                    )
                } else {
                    val newThumbnails = if (refresh || offset == 0) {
                        result.photos.take(MAX_DISPLAY_COUNT)
                    } else {
                        (currentState.thumbnails + result.photos).take(MAX_DISPLAY_COUNT)
                    }

                    val cappedTotal = minOf(result.totalCount, MAX_DISPLAY_COUNT)

                    _uiState.value = currentState.copy(
                        thumbnails = newThumbnails,
                        isLoading = false,
                        hasMore = newThumbnails.size < cappedTotal, // <- was using updatedThumbnails by mistake
                        currentPage = currentState.currentPage + if (refresh) 0 else 1,
                        totalCountInFolder = result.totalCount
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    hasMore = false
                )
            }
        }
    }


    fun toggleEditMode(folderUri: Uri?) {
        val currentEditState = _editState.value
        if (currentEditState.isEditMode) {
            exitEditMode()
        } else {
            enterEditMode(folderUri)
        }
    }

    private fun enterEditMode(folderUri: Uri?) {
        if (folderUri != null && photoDeleteRepository.isValidForDeletion(folderUri)) {
            _editState.value = _editState.value.copy(isEditMode = true)
        }
    }

    private fun exitEditMode() {
        _editState.value = PhotoEditState() // Reset to default
    }

    fun togglePhotoSelection(photoUri: Uri) {
        val currentEditState = _editState.value
        val selectedPhotos = currentEditState.selectedPhotos.toMutableSet()

        if (selectedPhotos.contains(photoUri)) {
            selectedPhotos.remove(photoUri)
        } else {
            selectedPhotos.add(photoUri)
        }

        _editState.value = currentEditState.copy(selectedPhotos = selectedPhotos)
    }

    fun clearSelection() {
        val currentEditState = _editState.value
        _editState.value = currentEditState.copy(selectedPhotos = emptySet())
    }

    fun deleteSelectedPhotos(folderUri: Uri): StateFlow<DeleteResult?> {
        val currentEditState = _editState.value
        val selectedPhotos = currentEditState.selectedPhotos

        val _deleteResult = MutableStateFlow<DeleteResult?>(null)

        if (selectedPhotos.isEmpty() || currentEditState.isDeleting) {
            return _deleteResult.asStateFlow()
        }

        _editState.value = currentEditState.copy(isDeleting = true)

        viewModelScope.launch {
            try {
                val result = photoDeleteRepository.deletePhotos(folderUri, selectedPhotos.toList())

                // IMMEDIATE UPDATES - Remove deleted photos from UI state
                val currentState = _uiState.value
                val updatedThumbnails = currentState.thumbnails.filterNot { uri ->
                    selectedPhotos.contains(uri)
                }
                _uiState.value = currentState.copy(
                    thumbnails = updatedThumbnails,
                    totalCountInFolder = maxOf(0, currentState.totalCountInFolder - result.deletedCount)

                )

                // Update photo count cache immediately
                photoCountManager.decrementCount(folderUri, result.deletedCount)

                // Clear repository cache for this folder
                previewRepository.clearFolderCache(folderUri)

                // Exit edit mode
                exitEditMode()

                _deleteResult.value = result

            } catch (e: Exception) {
                _editState.value = currentEditState.copy(isDeleting = false)
            }
        }

        return _deleteResult.asStateFlow()
    }

    override fun onCleared() {
        super.onCleared()
        loadingJob?.cancel()
    }
}