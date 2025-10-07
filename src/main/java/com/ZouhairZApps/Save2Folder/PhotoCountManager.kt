package com.ZouhairZApps.Save2Folder

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.*
import java.util.concurrent.ConcurrentHashMap

/**
 * Simple and efficient photo count manager with basic caching
 */
/**
 * Simple and efficient photo count manager with basic caching
 */
class PhotoCountManager(private val context: Context) {

    // Simple cache with URI -> count mapping
    private val countCache = ConcurrentHashMap<String, Int>()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Get photo count with simple caching
     */
    suspend fun getPhotoCount(uri: Uri): Int = withContext(Dispatchers.IO) {
        val cacheKey = uri.toString()

        // Return cached value if exists
        countCache[cacheKey]?.let { return@withContext it }

        // Calculate new count
        val count = calculatePhotoCount(uri)

        // Cache the result
        countCache[cacheKey] = count

        return@withContext count
    }

    /**
     * Force refresh a folder's count (clears cache first)
     */
    suspend fun refreshCount(uri: Uri): Int {
        val cacheKey = uri.toString()
        countCache.remove(cacheKey) // Clear cache
        return getPhotoCount(uri)
    }

    /**
     * ADDED: Increment cached count when a new photo is added
     */
    fun incrementCount(uri: Uri) {
        val cacheKey = uri.toString()
        val currentCount = countCache[cacheKey] ?: 0
        countCache[cacheKey] = currentCount + 1
    }

    /**
     * ADDED: Force update cache with specific count
     */
    fun updateCachedCount(uri: Uri, count: Int) {
        val cacheKey = uri.toString()
        countCache[cacheKey] = count
    }

    /**
     * Calculate photo count using MediaStore (fast) with DocumentFile fallback
     */
    private suspend fun calculatePhotoCount(uri: Uri): Int = withContext(Dispatchers.IO) {
        try {
            // Try MediaStore first (much faster)
            getCountFromMediaStore(uri).takeIf { it > 0 }
                ?: getCountFromDocumentFile(uri)
        } catch (e: Exception) {
            0
        }
    }

    //ADDED: Decrement cached count when photos are deleted

    fun decrementCount(uri: Uri, deleteCount: Int) {
        val cacheKey = uri.toString()
        val currentCount = countCache[cacheKey] ?: 0
        countCache[cacheKey] = maxOf(0, currentCount - deleteCount)
    }
    /**
     * Fast counting using MediaStore
     */
    private fun getCountFromMediaStore(uri: Uri): Int {
        return try {
            val folder = DocumentFile.fromTreeUri(context, uri) ?: return 0
            val folderName = folder.name ?: return 0

            val projection = arrayOf(MediaStore.Images.Media._ID)
            val selection = "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ? OR ${MediaStore.Images.Media.DATA} LIKE ?"
            val selectionArgs = arrayOf("%$folderName%", "%$folderName%")

            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                cursor.count
            } ?: 0
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Fallback counting using DocumentFile
     */
    private fun getCountFromDocumentFile(uri: Uri): Int {
        return try {
            val folder = DocumentFile.fromTreeUri(context, uri) ?: return 0
            folder.listFiles().count { file ->
                file.isFile && file.type?.startsWith("image/") == true
            }
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Clear all cached counts
     */
    fun clearCache() {
        countCache.clear()
    }

    /**
     * Clean up resources
     */
    fun cleanup() {
        scope.cancel()
        countCache.clear()
    }
}