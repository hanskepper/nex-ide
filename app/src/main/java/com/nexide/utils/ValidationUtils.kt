package com.nexide.utils

object ValidationUtils {

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val packageRegex = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
    private val fileNameRegex = Regex("^[a-zA-Z0-9._-]+$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= 8

    fun isValidUsername(username: String): Boolean = username.length in 3..30

    fun isValidPackageName(packageName: String): Boolean = packageRegex.matches(packageName)

    fun isValidProjectName(name: String): Boolean = name.isNotBlank() && name.length <= 100

    fun isValidFileName(name: String): Boolean = fileNameRegex.matches(name)

    fun isValidUrl(url: String): Boolean {
        return try {
            val uri = java.net.URI(url)
            uri.scheme == "http" || uri.scheme == "https"
        } catch (e: Exception) {
            false
        }
    }

    fun getEmailError(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !isValidEmail(email) -> "Invalid email format"
        else -> null
    }

    fun getPasswordError(password: String): String? = when {
        password.isBlank() -> "Password is required"
        !isValidPassword(password) -> "Password must be at least 8 characters"
        else -> null
    }

    fun getProjectNameError(name: String): String? = when {
        name.isBlank() -> "Project name is required"
        name.length > 100 -> "Project name is too long (max 100)"
        else -> null
    }

    fun getPackageNameError(pkg: String): String? = when {
        pkg.isBlank() -> "Package name is required"
        !isValidPackageName(pkg) -> "Invalid package name"
        else -> null
    }
}
