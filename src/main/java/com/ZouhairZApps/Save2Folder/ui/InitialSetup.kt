package com.ZouhairZApps.Save2Folder.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.ZouhairZApps.Save2Folder.FolderHistoryManager
import com.ZouhairZApps.Save2Folder.R

/**
 * Ensures your root is DCIM/Save2Folder (or an existing Save2Folder if the user chose it),
 * creates the first subfolder, and makes .nomedia files.
 *
 * Calls onSuccess(rootFolderUri, firstFolderUri) when done.
 */
fun performInitialSetup(
    context: Context,
    pickedUri: Uri?,
    firstFolderName: String,
    onSuccess: (rootFolderUri: Uri, firstFolderUri: Uri) -> Unit,
    onError: (String) -> Unit
) {
    val TAG = "InitialSetup"
    if (pickedUri == null) {
        onError(context.getString(R.string.permission_not_granted))
        return
    }

    try {
        // Persist access (ok if already granted)
        context.contentResolver.takePersistableUriPermission(
            pickedUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )

        val pickedDir = DocumentFile.fromTreeUri(context, pickedUri)
        if (pickedDir == null) {
            onError(context.getString(R.string.failed_access_selected_folder))
            return
        }

        val treeId = DocumentsContract.getTreeDocumentId(pickedUri)
        Log.d(TAG, "User picked: treeId=$treeId name=${pickedDir.name}")

        val effectiveName = firstFolderName.ifBlank { context.getString(R.string.default_folder_name) }

        // Accept either DCIM, or an existing DCIM/Save2Folder
        val isDcim = treeId.equals("primary:DCIM", ignoreCase = true)
        val isExistingSave2Folder = treeId.equals("primary:DCIM/Save2Folder", ignoreCase = true)

        // Resolve/create Save2Folder
        val save2Folder: DocumentFile = when {
            isDcim -> {
                pickedDir.findFile("Save2Folder")
                    ?: pickedDir.createDirectory("Save2Folder")
                        ?: run {
                            onError(context.getString(R.string.could_not_create_save2folder_dir))
                            return
                        }
            }
            isExistingSave2Folder -> pickedDir // Use it directly; don't nest Save2Folder/Save2Folder
                else -> {
                    onError(context.getString(R.string.please_choose_dcim))
                    return
                }
        }

        // Ensure .nomedia inside Save2Folder
        ensureNoMedia(save2Folder)

        // Create/reuse the first subfolder and .nomedia inside it
        val firstFolder = save2Folder.findFile(effectiveName)
            ?: save2Folder.createDirectory(effectiveName)
              ?: run {
                  onError(context.getString(R.string.could_not_create_first_folder))
                  return
              }
        ensureNoMedia(firstFolder)

        // Add to history and kick background count
        val history = FolderHistoryManager(context)
        history.addFolderToHistoryImmediately(firstFolder.uri, effectiveName)
        history.updateFolderCountInBackground(firstFolder.uri)

        onSuccess(save2Folder.uri, firstFolder.uri)

    } catch (e: Exception) {
        Log.e(TAG, "performInitialSetup failed", e)
        onError(context.getString(R.string.unexpected_error_setup))
    }
}

/** Best-effort .nomedia creation in a directory */
private fun ensureNoMedia(dir: DocumentFile) {
    try {
        if (dir.findFile(".nomedia") == null) {
            dir.createFile("application/octet-stream", ".nomedia")
        }
    } catch (_: Exception) {
        // ignore
    }
}

/** Optional helper if you want a DCIM hint somewhere else */
fun dcimTreeUriHint(): Uri =
    DocumentsContract.buildTreeDocumentUri(
        "com.android.externalstorage.documents",
        "primary:DCIM"
    )
