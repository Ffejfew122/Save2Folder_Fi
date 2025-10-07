package com.ZouhairZApps.Save2Folder

import android.util.Log
import androidx.documentfile.provider.DocumentFile

class FolderCreator {

    /**
     * Creates a new folder in the app's documents directory
     * @param folderName The name of the folder to create
     * @return Uri of the created folder, or null if creation failed
     */
    fun createFolder(folderName: String, parentDocumentFile: DocumentFile): DocumentFile? {
        return try {
            if (!isValidFolderName(folderName)) {
                Log.e("FolderCreator", "Invalid folder name: $folderName")
                return null
            }

            // Check if a file/folder with that name already exists
            if (parentDocumentFile.findFile(folderName) != null) {
                Log.w("FolderCreator", "Folder '$folderName' already exists.")
                return null
            }

            // Simply use DocumentFile.createDirectory() - it inherits permissions!
            val newFolder = parentDocumentFile.createDirectory(folderName)
            Log.d("FolderCreator", "Created folder: ${newFolder?.name}")

            newFolder
        } catch (e: Exception) {
            Log.e("FolderCreator", "Error creating sub-folder: $folderName", e)
            null
        }
    }

    /**
     * Gets a URI for the created folder using FileProvider
     */


    /**
     * Validates folder name to ensure it's safe for file system
     */
    private fun isValidFolderName(name: String): Boolean {
        if (name.isBlank() || name.length > 255) return false

        // Check for invalid characters
        val invalidChars = arrayOf("/", "\\", ":", "*", "?", "\"", "<", ">", "|")
        return invalidChars.none { name.contains(it) }
    }

}