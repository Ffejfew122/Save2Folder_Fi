package com.ZouhairZApps.Save2Folder

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.concurrent.ConcurrentHashMap



/**
 * Manages the history of selected folders using SharedPreferences
 * Handles saving, retrieving, and removing folder entries
 */
class FolderHistoryManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("Save2FolderSettings", Context.MODE_PRIVATE)
    private val maxFolders = 20 // Maximum number of folders to keep in history
    private lateinit var photoCountManager: PhotoCountManager
    private val HISTORY_KEY = "folder_history_list" // ordered storage

    // --- Properties required for the new asynchronous methods ---
    private val photoCountCache = ConcurrentHashMap<String, Int>()
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val _folderUpdates = MutableSharedFlow<Triple<Uri, String, Int>>()

    init {
        photoCountManager = PhotoCountManager(context)
    }
    fun reorderFolders(newOrder: List<Triple<Uri, String, Int>>) {
        // Save the new order directly to SharedPreferences
        saveHistoryList(newOrder)

        clearPhotoCountCache()
    }

    private fun saveHistory(history: List<Triple<Uri, String, Int>>) {

        saveHistoryList(history)
    }


    /**
     * Retrieves all folders from history
     * Returns List of Pairs: (Uri, FolderName)
     * Filters out any corrupted or invalid entries
     */
    fun getFolderHistory(): List<Triple<Uri, String, Int>> {
        // New ordered storage
        val blob = prefs.getString(HISTORY_KEY, null)
        if (!blob.isNullOrBlank()) {
            return blob.split('\n').mapNotNull { line ->
                val parts = line.split("|", limit = 3)
                if (parts.size == 3) {
                    try {
                        val uri = Uri.parse(parts[0])
                        val name = parts[1]
                        val count = parts[2].toIntOrNull() ?: 0
                        Triple(uri, name, count)
                    } catch (_: Exception) { null }
                } else null
            }
        }

        val legacy = prefs.getStringSet("folder_history", null) ?: return emptyList()
        val migrated = legacy.mapNotNull { entry ->
            val parts = entry.split("|", limit = 3)
            if (parts.size == 3) {
                try {
                    val uri = Uri.parse(parts[0])
                    val name = parts[1]
                    val count = parts[2].toIntOrNull() ?: 0
                    Triple(uri, name, count)
                } catch (_: Exception) { null }
            } else null
        }
        saveHistoryList(migrated)                    // save once in ordered form
        prefs.edit().remove("folder_history").apply()// clean up old key
        return migrated
    }


    /**
     * Removes a specific folder from the history
     * Useful when user wants to "forget" a folder or if folder becomes inaccessible
     */
    fun removeFolderFromHistory(uri: Uri) {
        val history = getFolderHistory().toMutableList()
        history.removeAll { it.first == uri }
        saveHistoryList(history)
    }

    /**
     * UPDATED: Ensure the folder exists in history without changing its position UNLESS it's new.
     * If it's new, append to the bottom. If it exists, keep its exact spot (preserving reorder).
     * This prevents taking photos from affecting the reordered position.
     */
    fun ensureFolderPreserveOrder(uri: Uri, folderName: String) {
        val history = getFolderHistory().toMutableList()
        val idx = history.indexOfFirst { it.first == uri }

        if (idx == -1) {

            history.add(Triple(uri, folderName, 0))
            saveHistoryList(history)
        } else {
            // Present: keep EXACT position, but refresh name if it changed
            val (u, oldName, count) = history[idx]
            if (oldName != folderName) {
                history[idx] = Triple(u, folderName, count)
                saveHistoryList(history)
            }
            // DO NOT MOVE the folder to top - this preserves reorder!
        }
    }


    // NEW: Synchronous save method (renamed from original)


    // NEW: Batch update photo counts for multiple folders
    // PASTE THIS ENTIRE BLOCK INTO YOUR FILE

// --- Two-Phase Commit Pattern Implementation ---

    /**
     * UPDATED: PHASE 1: Instantly adds a folder to the history preserving existing order.
     * For NEW folders only, add to bottom. For existing folders, DON'T MOVE THEM.
     */
    fun addFolderToHistoryImmediately(uri: Uri, folderName: String) {
        val history = getFolderHistory().toMutableList()

        // 1. Check if folder already exists
        val existingIndex = history.indexOfFirst { it.first == uri }

        if (existingIndex != -1) {
            // Folder exists - preserve its current position, just update name if needed
            val (existingUri, existingName, existingCount) = history[existingIndex]
            if (existingName != folderName) {
                history[existingIndex] = Triple(existingUri, folderName, existingCount)
                saveHistory(history)
            }
        } else {
            // New folder - add to bottom
            history.add(Triple(uri, folderName, 0))
            saveHistory(history)
        }
    }

    /**
     * PHASE 2: Starts a background job to get the real photo count
     * and then updates the existing entry in the history.
     */
    /**
     * PHASE 2: Starts a background job to get the real photo count
     * and then updates the existing entry in the history.
     */
    fun updateFolderCountInBackground(uri: Uri) {
        coroutineScope.launch {
            try {
                // FIXED: Always force refresh to get accurate count
                val photoCount = photoCountManager.refreshCount(uri)
                updateCountInHistory(uri, photoCount)
            } catch (e: Exception) {
                // If counting fails, ensure the count is 0.
                updateCountInHistory(uri, 0)
            }
        }
    }

    /**
     * ADDED: Synchronous version for immediate updates (like after photo taken)
     */
    fun updateFolderCountImmediately(uri: Uri) {
        coroutineScope.launch {
            try {
                val photoCount = photoCountManager.refreshCount(uri)
                updateCountInHistory(uri, photoCount)
            } catch (e: Exception) {
                updateCountInHistory(uri, 0)
            }
        }
    }
    /**
     * Adds a folder to the BOTTOM of the history list (for unhiding folders)
     */
    fun addFolderToHistoryBottom(uri: Uri, folderName: String) {
        val history = getFolderHistory().toMutableList()

        // Remove if already exists
        history.removeAll { it.first == uri }

        history.add(Triple(uri, folderName, 0))

        // Save the updated list
        saveHistoryList(history)
    }

    /**
     * HELPER: Finds a folder in the list and updates its count.
     */
    fun updateCountInHistory(uri: Uri, count: Int) {
        val history = getFolderHistory().toMutableList()
        val index = history.indexOfFirst { it.first == uri }

        if (index != -1) {
            val (foundUri, name, _) = history[index]
            history[index] = Triple(foundUri, name, count)
            saveHistoryList(history)
        }
    }

    /**
     * HELPER: The single source of truth for saving the history list
     * to SharedPreferences.
     */
    private fun saveHistoryList(history: List<Triple<Uri, String, Int>>) {
        val final = history
            .take(maxFolders)
            .joinToString("\n") { (uri, name, count) -> "${uri}|${name}|${count}" }
        prefs.edit().putString(HISTORY_KEY, final).apply()
    }


    // NEW: Clear cache when needed
    fun clearPhotoCountCache() {
        photoCountCache.clear()
    }

}