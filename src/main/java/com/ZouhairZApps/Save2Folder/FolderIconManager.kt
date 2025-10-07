package com.ZouhairZApps.Save2Folder

import android.content.Context
import android.net.Uri

class FolderIconManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("Save2FolderSettings", Context.MODE_PRIVATE)

    val icons = listOf(
        R.drawable.ic_folder,
        R.drawable.ic_bulb,
        R.drawable.ic_car,
        R.drawable.ic_case,
        R.drawable.ic_case_2,
        R.drawable.ic_cat,
        R.drawable.ic_dog,
        R.drawable.ic_food,
        R.drawable.ic_hammer,
        R.drawable.ic_heart,
        R.drawable.ic_helmet,
        R.drawable.ic_grocery,
        R.drawable.ic_skull,
        R.drawable.ic_message,
        R.drawable.ic_warning,
        R.drawable.ic_wallet_copy,
        R.drawable.ic__home
        )

    fun getIconForFolder(uri: Uri): Int {
        val storedName = prefs.getString("icon_${uri}", null)
        if (storedName != null) {
            val resId = context.resources.getIdentifier(storedName, "drawable", context.packageName)
            if (resId != 0) return resId
        }
        return R.drawable.ic_folder
    }

    fun setIconForFolder(uri: Uri, resId: Int) {
        val entryName = context.resources.getResourceEntryName(resId)
        prefs.edit().putString("icon_${uri}", entryName).apply()
    }
}
