package com.ZouhairZApps.Save2Folder

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile

/**
 * Utility class to scan root folder and find all available subfolders
 */
class FolderScanner(private val context: Context) {

    /**
     * Scans the root folder and returns all subfolders that exist
     * @param rootFolderUri The root folder URI to scan
     * @return List of pairs containing (Uri, FolderName) for all subfolders found
     */
    fun scanRootFolderForSubfolders(rootFolderUri: Uri): List<Pair<Uri, String>> {
        return try {
            val rootFolder = DocumentFile.fromTreeUri(context, rootFolderUri)
            if (rootFolder == null || !rootFolder.exists() || !rootFolder.isDirectory) {
                Log.w("FolderScanner", "Root folder is null, doesn't exist, or is not a directory")
                return emptyList()
            }

            val subfolders = mutableListOf<Pair<Uri, String>>()

            // List all files/folders in the root directory
            rootFolder.listFiles().forEach { documentFile ->
                if (documentFile.isDirectory && documentFile.name != null) {
                    subfolders.add(Pair(documentFile.uri, documentFile.name!!))
                }
            }

            Log.d("FolderScanner", "Found ${subfolders.size} subfolders in root")
            subfolders
        } catch (e: Exception) {
            Log.e("FolderScanner", "Error scanning root folder", e)
            emptyList()
        }
    }

    /**
     * Finds folders that exist in root but are not in the current history
     * @param rootFolderUri The root folder URI
     * @param currentHistory Current folder history list
     * @return List of hidden folders (not in history)
     */
    fun findHiddenFolders(
        rootFolderUri: Uri,
        currentHistory: List<Triple<Uri, String, Int>>
    ): List<Pair<Uri, String>> {
        val allSubfolders = scanRootFolderForSubfolders(rootFolderUri)
        val historyUris = currentHistory.map { it.first }.toSet()

        return allSubfolders.filter { (uri, _) ->
            uri !in historyUris && uri != rootFolderUri
        }
    }

    /**
     * Syncs the folder history with actual folders in the root directory
     * @param rootFolderUri The root folder URI
     * @param currentHistory Current folder history list
     * @return Pair of (syncedHistory, removedFolders)
     */
    fun syncFolderHistory(
        rootFolderUri: Uri,
        currentHistory: List<Triple<Uri, String, Int>>
    ): Pair<List<Triple<Uri, String, Int>>, List<Triple<Uri, String, Int>>> {
        val actualSubfolders = scanRootFolderForSubfolders(rootFolderUri)
        val actualUris = actualSubfolders.map { it.first }.toSet()

        // Filter out folders that no longer exist in the root
        val syncedHistory = currentHistory.filter { (uri, _, _) ->
            uri == rootFolderUri || uri in actualUris
        }

        // Find folders that were removed
        val removedFolders = currentHistory.filter { (uri, _, _) ->
            uri != rootFolderUri && uri !in actualUris
        }

        Log.d("FolderScanner", "Synced history: ${syncedHistory.size} folders, removed: ${removedFolders.size} folders")

        return Pair(syncedHistory, removedFolders)
    }

    /**
     * Removes a folder from the root directory
     * @param folderUri The URI of the folder to remove
     * @return True if the folder was successfully removed, false otherwise
     */
    fun removeFolder(folderUri: Uri): Boolean {
        return try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
            if (folder != null && folder.exists() && folder.isDirectory) {
                val folderName = folder.name
                val success = folder.delete()
                if (success) {
                    Log.d("FolderScanner", "Successfully removed folder: $folderName")
                } else {
                    Log.w("FolderScanner", "Failed to remove folder: $folderName")
                }
                success
            } else {
                Log.w("FolderScanner", "Folder does not exist or is not a directory")
                false
            }
        } catch (e: Exception) {
            Log.e("FolderScanner", "Error removing folder", e)
            false
        }
    }

    /**
     * Checks if a folder exists in the root directory
     * @param rootFolderUri The root folder URI
     * @param folderUri The folder URI to check
     * @return True if the folder exists, false otherwise
     */
    fun folderExists(folderUri: Uri): Boolean {
        return try {
            val folder = DocumentFile.fromTreeUri(context, folderUri)
            folder != null && folder.exists() && folder.isDirectory
        } catch (e: Exception) {
            Log.e("FolderScanner", "Error checking if folder exists", e)
            false
        }
    }
}