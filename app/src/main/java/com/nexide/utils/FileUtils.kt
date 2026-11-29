package com.nexide.utils

object FileUtils {
    fun getExtension(path: String): String = path.substringAfterLast(".")
}