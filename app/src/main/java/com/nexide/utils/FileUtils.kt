package com.nexide.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object FileUtils {

    fun formatFileSize(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        bytes < 1024 * 1024 * 1024 -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
        else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    }

    fun getExtension(fileName: String): String {
        return fileName.substringAfterLast('.', "")
    }

    fun getFileName(path: String): String {
        return path.substringAfterLast('/')
    }

    fun getParentPath(path: String): String {
        return path.substringBeforeLast('/', "")
    }

    fun copyUriToFile(context: Context, uri: Uri, destination: File): Boolean = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destination).use { output ->
                input.copyTo(output)
            }
        }
        true
    } catch (e: Exception) {
        false
    }

    fun getAppFilesDir(context: Context): File {
        val dir = File(context.filesDir, "nex_ide")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getProjectsDir(context: Context): File {
        val dir = File(getAppFilesDir(context), "projects")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getBuildsDir(context: Context): File {
        val dir = File(getAppFilesDir(context), "builds")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "nex_ide")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }
}
