package com.ZouhairZApps.Save2Folder.preview

import android.net.Uri

data class PhotoEditState(
    val isEditMode: Boolean = false,
    val selectedPhotos: Set<Uri> = emptySet(),
    val isDeleting: Boolean = false,
    val isFullScreenMode: Boolean = false,
    val currentPhotoIndex: Int = 0,
    val isSelectModeActive: Boolean = false
)

data class DeleteResult(
    val deletedCount: Int,
    val failedCount: Int,

)