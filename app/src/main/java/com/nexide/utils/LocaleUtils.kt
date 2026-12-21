package com.nexide.utils

import java.util.Locale

object LocaleUtils {

    fun getCurrentLocale(): Locale = Locale.getDefault()

    fun isFrench(): Boolean = Locale.getDefault().language == "fr"

    fun getLanguageCode(): String = Locale.getDefault().language

    fun getString(french: String, english: String): String {
        return if (isFrench()) french else english
    }
}
