package com.nexide.utils

import com.nexide.BuildConfig

object Constants {

    const val APP_NAME = "NEX IDE"
    const val APP_VERSION = "0.1.0"

    const val BACKEND_URL = "https://nex-ide-backend.vercel.app"

    val SUPABASE_URL: String = BuildConfig.SUPABASE_URL
    val SUPABASE_ANON_KEY: String = BuildConfig.SUPABASE_ANON_KEY

    const val NETWORK_TIMEOUT_SECONDS = 30L
    const val BUILD_POLL_INTERVAL_MS = 3000L
    const val BUILD_MAX_POLL_ATTEMPTS = 200

    const val MAX_FILE_SIZE_BYTES = 50 * 1024 * 1024
    const val MAX_PROJECT_SIZE_BYTES = 50 * 1024 * 1024
    const val MAX_BUILDS_PER_HOUR = 3

    const val BUCKET_PROJECTS = "nex-projects"
    const val BUCKET_ARTIFACTS = "nex-artifacts"
    const val BUCKET_AVATARS = "nex-avatars"

    const val PREFS_NAME = "nex_ide_prefs"
    const val PREF_AUTH_TOKEN = "auth_token"
    const val PREF_REFRESH_TOKEN = "refresh_token"
    const val PREF_USER_ID = "user_id"
    const val PREF_THEME = "theme"
    const val PREF_FONT_SIZE = "font_size"
    const val PREF_AUTO_SAVE = "auto_save"
    const val PREF_LAST_PROJECT = "last_project"

    const val DATABASE_NAME = "nex_ide.db"
    const val DATABASE_VERSION = 1

    const val BUILD_TYPE_DEBUG = "DEBUG"
    const val BUILD_TYPE_RELEASE = "RELEASE"
    const val BUILD_TYPE_AAB = "AAB"

    const val PROJECT_TYPE_ANDROID_APP = "ANDROID_APP"
    const val PROJECT_TYPE_ANDROID_LIB = "ANDROID_LIB"
    const val PROJECT_TYPE_COMPOSE_APP = "COMPOSE_APP"
}
