package com.ZouhairZApps.Save2Folder.preview

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PhotoLoadResult(
    val photos: List<Uri>,
    val totalCount: Int,
    val newPhotosOnly: List<Uri> = emptyList()
)

class PreviewRepository(private val context: Context) {

    // Cache to store last known photos for each folder
    private val folderPhotoCache = mutableMapOf<String, MutableList<Uri>>()
    private val folderLastModified = mutableMapOf<String, Long>()

    suspend fun loadPhotos(
        folderUri: Uri,
        offset: Int,
        limit: Int,
        isRefresh: Boolean = false
    ): PhotoLoadResult = withContext(Dispatchers.IO) {
        try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
                ?: return@withContext PhotoLoadResult(emptyList(), 0)

            if (!folder.exists() || !folder.isDirectory) {
                return@withContext PhotoLoadResult(emptyList(), 0)
            }

            val folderKey = folderUri.toString()
            val cachedPhotos = folderPhotoCache[folderKey] ?: mutableListOf()

            if (isRefresh) {
                // INCREMENTAL REFRESH: Only scan for new photos
                return@withContext performIncrementalRefresh(folder, folderKey, cachedPhotos, offset, limit)
            } else {
                // INITIAL LOAD: Full scan but optimized
                return@withContext performInitialLoad(folder, folderKey, offset, limit)
            }

        } catch (e: Exception) {
            Log.e("PreviewRepository", "Error loading photos", e)
            PhotoLoadResult(emptyList(), 0)
        }
    }
    suspend fun hasChangesInFolder(folderUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val folder = DocumentFile.fromTreeUri(context, folderUri) ?: return@withContext false
            val folderKey = folderUri.toString()
            val cachedPhotos = folderPhotoCache[folderKey] ?: return@withContext true

            // Quick check: count current files vs cached count
            val currentFiles = folder.listFiles().filter { file ->
                file.isFile && file.type?.startsWith("image/") == true
            }

            // If count changed, there are definitely changes
            return@withContext currentFiles.size != cachedPhotos.size

        } catch (e: Exception) {
            true // Assume changes on error
        }
    }

    private suspend fun performIncrementalRefresh(
        folder: DocumentFile,
        folderKey: String,
        cachedPhotos: MutableList<Uri>,
        offset: Int,
        limit: Int
    ): PhotoLoadResult = withContext(Dispatchers.IO) {

        // Get all current files
        val allFiles = folder.listFiles()
        val currentImageFiles = allFiles.filter { file ->
            file.isFile && file.type?.startsWith("image/") == true
        }

        val currentUris = currentImageFiles.map { it.uri }.toSet()

        // Find photos that were deleted (in cache but not on disk anymore)
        val deletedPhotos = cachedPhotos.filter { cachedUri ->
            cachedUri !in currentUris
        }

        // Find new photos (on disk but not in cache)
        val cachedUriSet = cachedPhotos.toSet()
        val newPhotos = currentImageFiles
            .filter { it.uri !in cachedUriSet }
            .sortedByDescending { it.lastModified() }
            .map { it.uri }

        Log.d("PreviewRepository", "Incremental refresh: Found ${newPhotos.size} new photos, ${deletedPhotos.size} deleted photos")

        // Update cache: remove deleted, add new
        val updatedPhotos = (cachedPhotos - deletedPhotos.toSet() + newPhotos).distinct().toMutableList()

        // Sort by most recent first (if we can determine modification time)
        val sortedPhotos = try {
            updatedPhotos.sortedByDescending { uri ->
                DocumentFile.fromSingleUri(context, uri)?.lastModified() ?: 0L
            }.toMutableList()
        } catch (e: Exception) {
            updatedPhotos // Keep original order if sorting fails
        }

        folderPhotoCache[folderKey] = sortedPhotos
        folderLastModified[folderKey] = System.currentTimeMillis()

        // Return the requested page
        val totalCount = sortedPhotos.size
        val requestedPhotos = sortedPhotos.drop(offset).take(limit)

        PhotoLoadResult(
            photos = requestedPhotos,
            totalCount = totalCount,
            newPhotosOnly = newPhotos
        )
    }
    private suspend fun performInitialLoad(
        folder: DocumentFile,
        folderKey: String,
        offset: Int,
        limit: Int
    ): PhotoLoadResult = withContext(Dispatchers.IO) {

        // FIXED: Clear cache when switching folders
        if (offset == 0) {
            folderPhotoCache.remove(folderKey)
            folderLastModified.remove(folderKey)
        }

        // Check if we already have cached data AFTER clearing
        val cachedPhotos = folderPhotoCache[folderKey]
        if (cachedPhotos != null && cachedPhotos.isNotEmpty()) {
            Log.d("PreviewRepository", "Using cached photos for initial load: ${cachedPhotos.size} photos")
            val requestedPhotos = cachedPhotos.drop(offset).take(limit)
            return@withContext PhotoLoadResult(requestedPhotos, cachedPhotos.size)
        }

        // First time loading this folder - optimized scan
        Log.d("PreviewRepository", "Performing optimized initial scan...")

        val startTime = System.currentTimeMillis()
        val allFiles = folder.listFiles()
        val imageFiles = allFiles.filter { file ->
            file.isFile && file.type?.startsWith("image/") == true
        }

        // Sort by last modified (newest first) for better user experience
        val sortedPhotos = imageFiles
            .sortedByDescending { it.lastModified() }
            .map { it.uri }

        val endTime = System.currentTimeMillis()
        Log.d("PreviewRepository", "Initial scan completed in ${endTime - startTime}ms. Found ${sortedPhotos.size} photos")

        // Cache the results
        folderPhotoCache[folderKey] = sortedPhotos.toMutableList()
        folderLastModified[folderKey] = System.currentTimeMillis()

        // Return the requested page
        val totalCount = sortedPhotos.size
        val requestedPhotos = sortedPhotos.drop(offset).take(limit)

        PhotoLoadResult(requestedPhotos, totalCount)
    }

    fun addNewPhoto(folderUri: Uri, photoUri: Uri) {
        val folderKey = folderUri.toString()
        val cachedPhotos = folderPhotoCache[folderKey] ?: mutableListOf()


        if (!cachedPhotos.contains(photoUri)) {
            cachedPhotos.add(0, photoUri)
            folderPhotoCache[folderKey] = cachedPhotos
            Log.d("PreviewRepository", "Added new photo to cache. Total: ${cachedPhotos.size}")
        }
    }

    fun clearFolderCache(folderUri: Uri) {
        val folderKey = folderUri.toString()
        folderPhotoCache.remove(folderKey)
        folderLastModified.remove(folderKey)
        Log.d("PreviewRepository", "Cache cleared for folder: $folderKey")
    }
}