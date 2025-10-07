package com.ZouhairZApps.Save2Folder.preview

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PhotoDeleteRepository(private val context: Context) {

    suspend fun deletePhotos(
        folderUri: Uri,
        photoUris: List<Uri>
    ): DeleteResult = withContext(Dispatchers.IO) {

        var deletedCount = 0
        var failedCount = 0

        try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
            if (folder == null || !folder.exists() || !folder.isDirectory) {
                Log.e("PhotoDeleteRepository", "Invalid folder for deletion")
                return@withContext DeleteResult(0, photoUris.size)
            }

            photoUris.forEach { photoUri ->
                try {
                    val photoDocument = DocumentFile.fromSingleUri(context, photoUri)
                    if (photoDocument != null && photoDocument.exists()) {
                        val deleted = photoDocument.delete()
                        if (deleted) {
                            deletedCount++
                            Log.d("PhotoDeleteRepository", "Successfully deleted photo: $photoUri")
                        } else {
                            failedCount++
                            Log.w("PhotoDeleteRepository", "Failed to delete photo: $photoUri")
                        }
                    } else {
                        failedCount++
                        Log.w("PhotoDeleteRepository", "Photo document not found: $photoUri")
                    }
                } catch (e: Exception) {
                    failedCount++
                    Log.e("PhotoDeleteRepository", "Error deleting photo: $photoUri", e)
                }
            }

        } catch (e: Exception) {
            Log.e("PhotoDeleteRepository", "Error in deletePhotos", e)
            failedCount = photoUris.size
        }

        Log.i("PhotoDeleteRepository", "Deletion complete: $deletedCount deleted, $failedCount failed")
        DeleteResult(deletedCount, failedCount)
    }

    fun isValidForDeletion(folderUri: Uri?): Boolean {
        if (folderUri == null) return false

        try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
            return folder != null && folder.exists() && folder.isDirectory && folder.canWrite()
        } catch (e: Exception) {
            Log.e("PhotoDeleteRepository", "Error checking folder validity", e)
            return false
        }
    }
}